package id.tuturium.app

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/** Immutable content objects are shared even when two independent books contain identical bytes.
 * A small index is published only after all referenced uploads were verified by Drive. */
internal class IncrementalDriveArchive(private val context: Context, private val api: DriveBackupTransport) {
    data class Asset(val path: String, val sha: String, val md5: String, val length: Long, val id: String)
    data class Index(val manifest: JSONObject, val assets: List<Asset>) {
        val assetBytes: Long get() = assets.distinctBy { it.sha }.sumOf { it.length }
    }
    data class Result(val digest: String?, val bytes: Long, val wrote: Boolean, val restored: Boolean, val time: Long, val legacyDigest: String? = null)
    private data class LocalAsset(val path: String, val file: File, val hash: String)
    private data class Packed(val manifest: JSONObject, val assets: List<LocalAsset>)
    private val archive = DriveArchive(context)

    fun sync(previous: String?, lastLegacy: String?, publish: Boolean,
        onProgress: (Long, Long) -> Unit = { _, _ -> }, onRestored: () -> Unit): Result {
        val work = kotlin.io.path.createTempDirectory(context.cacheDir.toPath(), "cloud-v2-").toFile()
        try {
            val remote = api.findArchive(INDEX)
            var remoteIndex: Index? = null
            var legacy: DriveAppDataClient.RemoteFile? = null
            var restored = false
            val indexFile = File(work, "remote.index")
            if (remote != null) {
                api.download(remote, indexFile, MAX_INDEX_BYTES)
                remoteIndex = readIndex(indexFile)
                if (remote.md5 == null || remote.md5 != previous) {
                    val local = pack(work, "before")
                    val localBySha = local.assets.associateBy { it.hash }
                    val downloaded = mutableMapOf<String, File>()
                    val staged = remoteIndex.assets.associate { asset ->
                        val file = localBySha[asset.sha]?.file ?: downloaded.getOrPut(asset.sha) {
                            File(work, asset.sha).also {
                                DriveArchive.checkSpace(work, asset.length)
                                api.download(DriveAppDataClient.RemoteFile(asset.id, asset.md5, asset.length), it, asset.length)
                                require(it.length() == asset.length &&
                                    DriveAppDataClient.checksum(it, "SHA-256") == asset.sha) { "Isi cadangan Drive tidak cocok." }
                            }
                        }
                        require(file.length() == asset.length)
                        asset.path to file
                    }
                    archive.restoreCloudSnapshot(remoteIndex.manifest, staged)
                    File(work, "before").deleteRecursively()
                    downloaded.values.forEach { it.delete() }
                    restored = true
                    onRestored()
                }
            } else {
                // Keep the old ZIP intact, so this upgrade never discards the only usable backup.
                legacy = api.findArchive()
                if (legacy != null && (legacy.md5 == null || legacy.md5 != lastLegacy)) {
                    val restoreFile = File(work, "legacy.zip")
                    api.download(legacy, restoreFile)
                    archive.restore(restoreFile)
                    restored = true
                    onRestored()
                    restoreFile.delete()
                }
            }
            if (!publish) return Result(remote?.md5, remoteIndex?.let { it.assetBytes + indexFile.length() } ?: legacy?.bytes ?: 0, false, restored,
                remote?.modifiedAt ?: legacy?.modifiedAt ?: 0, legacy?.md5)
            val local = pack(work, "after")
            val known = remoteIndex?.assets.orEmpty().associateBy { it.sha }.toMutableMap()
            val pending = local.assets.distinctBy { it.hash }.mapNotNull { value ->
                if (known.containsKey(value.hash)) return@mapNotNull null
                val name = "tuturium-asset-${value.hash}.bin"
                val md5 = DriveAppDataClient.checksum(value.file)
                val found = api.findArchive(name)
                if (found == null) Triple(value, name, md5)
                else {
                    require(found.md5 == md5) { "Isi berkas cadangan Drive tidak cocok." }
                    known[value.hash] = Asset(value.path, value.hash, md5, value.file.length(), found.id)
                    null
                }
            }
            val total = pending.fold(0L) { bytes, (asset, _, _) -> Math.addExact(bytes, asset.file.length()) }
            if (total > 0L) {
                val candidates = pending.associate { (value, _, md5) ->
                    value.hash to Asset(value.path, value.hash, md5, value.file.length(), "pending")
                }
                val preview = Index(local.manifest, local.assets.map {
                    (known[it.hash] ?: candidates.getValue(it.hash)).copy(path = it.path)
                })
                val probe = File(work, "preview.index")
                writeIndex(probe, preview)
                readIndex(probe)
                probe.delete()
                requireDriveSpace(api.availableBytes(), total)
            }
            var sent = 0L
            if (total > 0) onProgress(0, total)
            pending.forEach { (value, name, md5) ->
                val confirmed = api.upload(value.file, null, name, "application/octet-stream") {
                    onProgress(sent + it, total)
                }
                require(confirmed.md5 == md5) { "Drive belum memverifikasi berkas cadangan." }
                known[value.hash] = Asset(value.path, value.hash, md5, value.file.length(), confirmed.id)
                sent += value.file.length()
            }
            val assets = local.assets.map { known.getValue(it.hash).copy(path = it.path) }
            val next = Index(local.manifest, assets)
            val newIndex = File(work, "new.index")
            writeIndex(newIndex, next)
            // Never publish an index that the restore path would reject.
            readIndex(newIndex)
            val digest = DriveAppDataClient.checksum(newIndex)
            if (remote?.md5 != digest) {
                val latest = api.findArchive(INDEX)
                if (latest != remote) throw CloudAccessException("Cadangan berubah di perangkat lain. Coba cadangkan lagi.")
                requireDriveSpace(api.availableBytes(), (newIndex.length() - (remote?.bytes ?: 0L)).coerceAtLeast(0))
                if (total > 0) onProgress(0, 0) else onProgress(0, newIndex.length())
                require(api.upload(newIndex, remote, INDEX, "application/json") {
                    if (total == 0L) onProgress(it, newIndex.length())
                }.md5 == digest) {
                    "Drive belum memverifikasi indeks cadangan."
                }
                return Result(digest, next.assetBytes + newIndex.length(), true, restored, System.currentTimeMillis(), legacy?.md5)
            }
            return Result(digest, next.assetBytes + newIndex.length(), false, restored, remote?.modifiedAt ?: 0, legacy?.md5)
        } finally {
            work.deleteRecursively()
        }
    }

    private fun pack(work: File, name: String): Packed {
        val dir = File(work, name).apply { check(mkdir()) }
        archive.stageCloudSnapshot(dir)
        val manifest = JSONObject(File(dir, "manifest.json").readText())
        val assets = dir.listFiles().orEmpty().filter { it.name != "manifest.json" }.map { file ->
            val path = "books/${file.name}"
            require(PATH.matches(path))
            LocalAsset(path, file, DriveAppDataClient.checksum(file, "SHA-256"))
        }
        return Packed(manifest, assets)
    }

    companion object {
        internal const val INDEX = "tuturium-cloud-v2-index.json"
        private const val MAX_INDEX_BYTES = 16L * 1024 * 1024
        private val PATH = Regex("books/[0-9a-f-]{36}\\.(json|pdf|jpg)")
        private val ID = Regex("[a-zA-Z0-9_-]{1,200}")
        private val SHA = Regex("[0-9a-f]{64}")
        private val MD5 = Regex("[0-9a-f]{32}")

        fun writeIndex(file: File, index: Index) {
            val list = JSONArray()
            index.assets.sortedBy { it.path }.forEach {
                list.put(JSONObject().put("path", it.path).put("sha", it.sha).put("md5", it.md5)
                    .put("bytes", it.length).put("id", it.id))
            }
            file.writeText(JSONObject().put("schema", 1).put("manifest", index.manifest)
                .put("assets", list).toString())
            require(file.length() <= MAX_INDEX_BYTES) { "Indeks cadangan terlalu besar." }
        }

        fun readIndex(file: File): Index {
            require(file.length() in 1..MAX_INDEX_BYTES)
            val value = JSONObject(file.readText())
            require(value.getInt("schema") == 1)
            val list = value.getJSONArray("assets")
            val used = mutableSetOf<String>()
            var total = 0L
            val known = mutableMapOf<String, Asset>()
            val assets = (0 until list.length()).map { i ->
                val item = list.getJSONObject(i)
                val entry = Asset(item.getString("path"), item.getString("sha"), item.getString("md5"),
                    item.getLong("bytes"), item.getString("id"))
                require(PATH.matches(entry.path) && used.add(entry.path) && ID.matches(entry.id) &&
                    SHA.matches(entry.sha) && MD5.matches(entry.md5) && entry.length > 0)
                if (entry.path.endsWith(".json")) require(entry.length <= DriveArchive.MAX_JSON_BYTES)
                if (entry.path.endsWith(".jpg")) require(entry.length <= BookCovers.MAX_BYTES)
                // Checked Long arithmetic, not a cap on aggregate library size.
                total = Math.addExact(total, entry.length)
                val previous = known.putIfAbsent(entry.sha, entry)
                require(previous == null || (previous.length == entry.length && previous.md5 == entry.md5))
                entry
            }
            return Index(value.getJSONObject("manifest"), assets)
        }

        fun writeRestore(file: File, index: Index, resolve: (Asset) -> File) {
            ZipOutputStream(file.outputStream().buffered()).use { zip ->
                fun entry(path: String, add: () -> Unit) {
                    zip.putNextEntry(ZipEntry(path))
                    add()
                    zip.closeEntry()
                }
                entry("manifest.json") { zip.write(index.manifest.toString().toByteArray(Charsets.UTF_8)) }
                index.assets.forEach { asset ->
                    entry(asset.path) { resolve(asset).inputStream().buffered().use { it.copyTo(zip) } }
                }
            }
        }
    }
}
