package id.tuturium.app

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import android.os.StatFs
import android.util.AtomicFile
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.concurrent.atomic.AtomicReference
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.withContext
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONArray

internal object NativeTranslation {
    init { System.loadLibrary("tuturium_translation") }
    external fun epoch(): Long
    external fun cancel()
    external fun supportsChatTemplate(format: ByteArray): Boolean
    external fun chatPrompt(handle: Long, message: ByteArray): ByteArray?
    external fun generatedTokens(): Int
    external fun open(path: String, threads: Int, ticket: Long, engine: Int, backendDirectory: String?): Long
    external fun close(handle: Long)
    external fun timings(handle: Long): LongArray
    external fun translate(handle: Long, prefix: ByteArray, source: ByteArray, suffix: ByteArray,
        threads: Int, ticket: Long): ByteArray?
}

internal object NativeVox {
    init { System.loadLibrary("tuturium_vox") }
    external fun open(path: String, threads: Int): Long
    external fun close(handle: Long)
    external fun epoch(): Long
    external fun cancel()
    external fun generatedTokens(): Int
    external fun translate(handle: Long, input: ByteArray, from: ByteArray, to: ByteArray, ticket: Long): ByteArray?
}

internal const val TRANSLATION_MODEL_BYTES = 2_377_945_152L
private const val MODEL_REPO = "bullerwins/translategemma-4b-it-GGUF"
private const val MODEL_FILE = "translategemma-4b-it-Q4_K_S.gguf"
private const val MODEL_HOST = "https://huggingface.co"
private val sha256Pattern = Regex("[a-f0-9]{64}")
private val commitPattern = Regex("[a-f0-9]{40}")

internal data class TranslationDownload(
    val digest: String? = null,
    val received: Long? = null,
    val error: String? = null,
    val deleting: Boolean = false,
    val paused: Boolean = false,
    val status: String? = null
)

internal class TranslationModel(private val context: Context, private val unload: suspend () -> Unit) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val dir = File(context.noBackupFilesDir, "translation-model")
    val file = File(dir, MODEL_FILE)
    private val part = File(dir, "$MODEL_FILE.part")
    private val metadata = AtomicFile(File(dir, "sha256"))
    private val transferMetadata = AtomicFile(File(dir, "transfer.json"))
    private val stateMutable = MutableStateFlow(snapshot())
    val state = stateMutable.asStateFlow()
    private var operation: Job? = null
    private var discard = false
    private var launching = false
    private val activeConnection = AtomicReference<HttpURLConnection?>(null)

    private data class Transfer(val revision: String, val digest: String, val etag: String? = null) {
        val address get() = "$MODEL_HOST/$MODEL_REPO/resolve/$revision/$MODEL_FILE"
    }

    private fun installedDigest(): String? = if (file.length() == TRANSLATION_MODEL_BYTES) {
        runCatching { metadata.readFully().decodeToString() }.getOrNull()?.takeIf(sha256Pattern::matches)
    } else null

    private fun snapshot(error: String? = null): TranslationDownload {
        val digest = installedDigest()
        return if (digest == null && readTransfer() != null) {
            val count = part.length().coerceIn(0, TRANSLATION_MODEL_BYTES)
            TranslationDownload(received = count, error = error, paused = true,
                status = "Unduhan dijeda. Data yang sudah diunduh tetap tersimpan.")
        } else TranslationDownload(digest = digest, error = error)
    }

    fun download() {
        if (launching || operation?.isCompleted == false || state.value.digest != null) return
        launching = true
        stateMutable.value = TranslationDownload(received = part.length(), status = "Menyiapkan unduhan…")
        try {
            ContextCompat.startForegroundService(context, Intent(context, TranslationDownloadService::class.java))
        } catch (_: Exception) {
            serviceUnavailable()
        }
    }

    internal fun serviceUnavailable() {
        launching = false
        stateMutable.value = snapshot("Unduhan latar belakang tidak dapat dimulai. Buka Tuturium lalu coba lagi.")
    }

    internal fun startTransfer(): Job? {
        launching = false
        if (operation?.isCompleted == false) return operation
        if (state.value.digest != null) return null
        discard = false
        stateMutable.value = TranslationDownload(received = part.length(), status = "Menyiapkan unduhan…")
        return scope.launch {
            try {
                val result = withContext(Dispatchers.IO) { transfer() }
                stateMutable.value = TranslationDownload(digest = result)
            } catch (cancelled: CancellationException) {
                if (discard) discardPartial()
                stateMutable.value = snapshot()
                throw cancelled
            } catch (error: Exception) {
                // Closing a blocked read during explicit pause/cancel may report an I/O error
                // before coroutine cancellation is observed.
                if (currentCoroutineContext()[Job]?.isActive == false) {
                    if (discard) discardPartial()
                    stateMutable.value = snapshot()
                    throw CancellationException("Unduhan dihentikan.", error)
                }
                val message = (error as? ModelDownloadError)?.message
                    ?: "Unduhan model gagal. Periksa koneksi dan penyimpanan, lalu coba lagi."
                stateMutable.value = snapshot(message)
            }
        }.also { operation = it }
    }

    private fun interruptTransfer() {
        operation?.cancel()
        activeConnection.get()?.let { connection ->
            scope.launch(Dispatchers.IO) { runCatching { connection.disconnect() } }
        }
    }

    fun pause() {
        if (operation?.isActive == true) {
            stateMutable.value = state.value.copy(status = "Menjeda unduhan…")
            interruptTransfer()
        }
    }

    fun cancel() {
        if (launching) return
        if (operation?.isCompleted == false) {
            discard = true
            interruptTransfer()
        } else if (state.value.paused) {
            TranslationDownloadService.clearPausedNotification(context)
            operation = scope.launch {
                discardPartial()
                stateMutable.value = snapshot()
            }
        }
    }

    private suspend fun discardPartial() = withContext(NonCancellable + Dispatchers.IO) {
        if (installedDigest() == null && readTransfer() != null && !part.exists()) file.delete()
        transferMetadata.delete()
        part.delete()
    }

    private fun readTransfer(): Transfer? = runCatching {
        val saved = org.json.JSONObject(transferMetadata.readFully().decodeToString())
        Transfer(saved.getString("revision"), saved.getString("digest"),
            saved.optString("etag").takeIf(::strongModelEtag)).also {
            check(commitPattern.matches(it.revision) && sha256Pattern.matches(it.digest))
        }
    }.getOrNull()

    private fun saveTransfer(transfer: Transfer) {
        val data = org.json.JSONObject().put("revision", transfer.revision)
            .put("digest", transfer.digest).put("etag", transfer.etag.orEmpty()).toString()
        transferMetadata.writeBytesSafely(data.toByteArray())
    }

    private fun catalogEntry(): Transfer {
        val revision = connection("$MODEL_HOST/api/models/$MODEL_REPO").useHttp { api ->
            val json = api.inputStream.bufferedReader().use { org.json.JSONObject(it.readText()) }
            json.getString("sha").also { check(commitPattern.matches(it)) }
        }
        val expected = connection("$MODEL_HOST/api/models/$MODEL_REPO/tree/$revision").useHttp { api ->
            val files = api.inputStream.bufferedReader().use { JSONArray(it.readText()) }
            (0 until files.length()).asSequence().map(files::getJSONObject)
                .first { it.optString("path") == MODEL_FILE }.getJSONObject("lfs").let { lfs ->
                    check(lfs.getLong("size") == TRANSLATION_MODEL_BYTES)
                    lfs.getString("oid").also { check(sha256Pattern.matches(it)) }
                }
        }
        return Transfer(revision, expected)
    }

    private suspend fun transfer(): String {
        val job = currentCoroutineContext()
        check(dir.isDirectory || dir.mkdirs())
        val pinned = readTransfer() ?: run {
            if (part.exists()) check(part.delete())
            if (file.exists() && installedDigest() == null) check(file.delete())
            catalogEntry().also { saveTransfer(it) }
        }
        job.ensureActive()
        // Recover a process death between the atomic model rename and the ready marker.
        val candidate = if (!part.exists() && file.length() == TRANSLATION_MODEL_BYTES) file else part
        var total = candidate.length()
        if (total < TRANSLATION_MODEL_BYTES) {
            if (StatFs(dir.path).availableBytes < TRANSLATION_MODEL_BYTES - total + 100_000_000L)
                throw ModelDownloadError("Penyimpanan tidak cukup untuk menyelesaikan unduhan.")
            val start = total
            val download = connection(pinned.address)
            download.setRequestProperty("Accept-Encoding", "identity")
            if (start > 0L) {
                download.setRequestProperty("Range", "bytes=$start-")
                pinned.etag?.let { download.setRequestProperty("If-Range", it) }
            }
            activeConnection.set(download)
            try {
                job.ensureActive()
                val code = download.responseCode
                check(download.url.protocol == "https")
                val etag = download.getHeaderField("ETag")?.takeIf(::strongModelEtag)
                if (start > 0L) {
                    if (code != HttpURLConnection.HTTP_PARTIAL ||
                        !modelContentRangeMatches(download.getHeaderField("Content-Range"), start, TRANSLATION_MODEL_BYTES) ||
                        (pinned.etag != null && etag != null && pinned.etag != etag)) {
                        throw ModelDownloadError("Server tidak dapat melanjutkan potongan ini. Data masih tersimpan; batalkan jika ingin mengunduh ulang.")
                    }
                } else check(code == HttpURLConnection.HTTP_OK)
                if (pinned.etag == null && etag != null) saveTransfer(pinned.copy(etag = etag))
                stateMutable.value = TranslationDownload(received = total, status = "Mengunduh di latar belakang…")
                download.inputStream.buffered().use { input ->
                    java.io.FileOutputStream(part, start > 0L).buffered().use { output ->
                        val buffer = ByteArray(128 * 1024)
                        var reported = total
                        while (true) {
                            job.ensureActive()
                            val count = input.read(buffer)
                            if (count < 0) break
                            if (total + count > TRANSLATION_MODEL_BYTES)
                                throw ModelDownloadError("Ukuran data dari server melebihi ukuran model.")
                            output.write(buffer, 0, count)
                            total += count
                            if (total - reported >= 2 * 1024 * 1024) {
                                stateMutable.value = TranslationDownload(received = total, status = "Mengunduh di latar belakang…")
                                reported = total
                            }
                        }
                    }
                }
                if (total != TRANSLATION_MODEL_BYTES)
                    throw ModelDownloadError("Koneksi terputus sebelum selesai. Lanjutkan untuk memakai data yang sudah ada.")
            } finally {
                activeConnection.compareAndSet(download, null)
                download.disconnect()
            }
        }
        job.ensureActive()
        stateMutable.value = TranslationDownload(received = TRANSLATION_MODEL_BYTES, status = "Memeriksa checksum model…")
        check(candidate.length() == TRANSLATION_MODEL_BYTES)
        val sha = MessageDigest.getInstance("SHA-256")
        candidate.inputStream().buffered().use { input ->
            val buffer = ByteArray(256 * 1024)
            while (true) {
                job.ensureActive()
                val count = input.read(buffer)
                if (count < 0) break
                sha.update(buffer, 0, count)
            }
        }
        if (sha.digest().hex() != pinned.digest) {
            transferMetadata.delete()
            candidate.delete()
            throw ModelDownloadError("Checksum tidak cocok. File tidak dipasang; unduh ulang model.")
        }
        job.ensureActive()
        if (candidate != file) check(candidate.renameTo(file))
        metadata.writeBytesSafely(pinned.digest.toByteArray())
        transferMetadata.delete()
        return pinned.digest
    }

    fun delete() {
        if (launching || operation?.isCompleted == false || state.value.digest == null) return
        stateMutable.value = TranslationDownload(deleting = true)
        operation = scope.launch {
            try {
                unload()
                withContext(Dispatchers.IO) {
                    if (file.exists()) check(file.delete())
                    metadata.delete()
                }
                stateMutable.value = TranslationDownload()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                stateMutable.value = TranslationDownload(digest = installedDigest(),
                    error = "Model tidak dapat dihapus. Coba lagi.")
            }
        }
    }

    private fun connection(url: String) = (URL(url).openConnection() as HttpURLConnection).apply {
        connectTimeout = 15_000
        readTimeout = 20_000
        instanceFollowRedirects = true
    }

    private inline fun <T> HttpURLConnection.useHttp(block: (HttpURLConnection) -> T): T =
        try {
            check(responseCode == HttpURLConnection.HTTP_OK)
            check(url.protocol == "https")
            block(this)
        } finally { disconnect() }
}

private class ModelDownloadError(message: String) : Exception(message)

private fun AtomicFile.writeBytesSafely(data: ByteArray) {
    val output = startWrite()
    try {
        output.write(data)
        finishWrite(output)
    } catch (error: Exception) {
        failWrite(output)
        throw error
    }
}

internal fun strongModelEtag(tag: String): Boolean =
    tag.length in 3..256 && tag.first() == '"' && tag.last() == '"' &&
        tag.substring(1, tag.lastIndex).all { it.code in 0x21..0x7e && it != '"' }

internal fun modelContentRangeMatches(value: String?, start: Long, total: Long): Boolean {
    // Our open-ended Range request expects the server to send through the end of the pinned file.
    val match = Regex("bytes ([0-9]+)-([0-9]+)/([0-9]+)").matchEntire(value.orEmpty()) ?: return false
    return start in 1 until total && match.groupValues[1].toLongOrNull() == start &&
        match.groupValues[2].toLongOrNull() == total - 1L && match.groupValues[3].toLongOrNull() == total
}

internal fun ByteArray.hex(): String = joinToString("") { "%02x".format(it.toInt() and 0xff) }
