package id.tuturium.app

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.OutputStream
import java.util.UUID
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/** Versioned, per-account archive stored inside Google Drive's hidden appDataFolder.
 * No service credentials or OAuth access tokens are written into this archive. */
internal class DriveArchive(private val context: Context) {
    private val library = Library.get(context)
    private val preferences = listOf(
        "settings", "listening_options", "listening_stats", "library_actions", "library_folders"
    )
    private val validName = Regex("""books/[0-9a-fA-F-]{36}\.(json|pdf|jpg)""")

    private data class RestoreBook(
        val book: Book,
        val deleted: Boolean,
        val content: File,
        val bookmarks: List<Bookmark>,
        val pdf: File?,
        val coverRevision: Long?,
        val coverJpeg: File?,
        val marksRevision: Long
    )

    fun export(destination: File, local: Boolean = false) {
        writeArchive(local, {}) {
            destination.parentFile?.mkdirs()
            destination.outputStream()
        }
    }

    fun exportLocal(progress: (Int) -> Unit, open: (Long) -> OutputStream) =
        writeArchive(true, progress, open)

    // A single stable snapshot feeds ZIP export or staged Drive assets. Drive no longer
    // needs to compress the whole library and immediately extract it again.
    private fun snapshot(local: Boolean, progress: (Int) -> Unit, write: (ByteArray, Long, List<Book>) -> Unit) = synchronized(library) {
        val active = library.books()
        val deleted = library.trashed()
        val deletedIds = deleted.mapTo(HashSet()) { it.id }
        val books = (active + deleted).distinctBy { it.id }.sortedBy { it.id }
        val index = JSONObject().put("schema", 1)
            .put("tombstones", JSONArray(library.tombstones()))
            .put("books", JSONArray())
            .put("preferences", JSONObject())
        if (local) index.put("localVersion", 1)
        val items = index.getJSONArray("books")
        var coverBytes = 0L
        books.forEach { book ->
            if (local) progress(0)
            val item = JSONObject()
                .put("id", book.id)
                .put("title", book.title)
                .put("format", book.format)
                .put("count", book.count)
                .put("position", book.position)
                .put("wordOffset", book.wordOffset)
                .put("updated", book.updated)
                .put("created", book.created)
                .put("words", book.words)
                .put("deleted", book.id in deletedIds)
                .put("marksRevision", library.bookmarkRevision(book.id))
                .put("marks", JSONArray().apply {
                    library.bookmarks(book.id).forEach { mark ->
                        put(JSONObject().put("position", mark.index).put("excerpt", mark.excerpt))
                    }
                })
            if (local) item.put("pdfBytes", library.originalPdf(book.id)?.length() ?: -1L)
            BookCovers.snapshot(context, book.id)?.let { cover ->
                index.put("schema", 2)
                item.put("coverRevision", cover.revision).put("coverRemoved", cover.jpeg == null)
                cover.jpeg?.let {
                    coverBytes += it.size
                }
            }
            items.put(item)
        }
        val prefObject = index.getJSONObject("preferences")
        (if (local) preferences + "book_notes" else preferences).forEach { file ->
            val values = JSONObject()
            context.getSharedPreferences(file, Context.MODE_PRIVATE).all.toSortedMap().forEach { (key, value) ->
                val tag = when (value) {
                    is Boolean -> "boolean"
                    is Int -> "integer"
                    is Long -> "long"
                    is Float -> "float"
                    is String -> "string"
                    is Set<*> -> "stringSet"
                    else -> null
                }
                if (tag != null) {
                    values.put(key, JSONObject().put("type", tag).put("value",
                        if (value is Set<*>) JSONArray(value.filterIsInstance<String>().sorted()) else value))
                }
            }
            prefObject.put(file, values)
        }
        val manifest = index.toString().toByteArray(Charsets.UTF_8)
        require(manifest.size <= MAX_JSON_BYTES) { "Metadata cadangan terlalu besar." }
        var uncompressed = manifest.size.toLong() + coverBytes
        books.forEach { book ->
            val bytes = library.documentBytes(book.id)
            require(bytes <= MAX_JSON_BYTES) { "Teks dokumen terlalu besar." }
            uncompressed = Math.addExact(uncompressed, bytes)
            library.originalPdf(book.id)?.let {
                uncompressed = Math.addExact(uncompressed, it.length())
            }
        }
        write(manifest, uncompressed, books)
    }

    fun stageCloudSnapshot(directory: File) {
        check(directory.isDirectory)
        snapshot(false, {}) { manifest, bytes, books ->
            checkSpace(directory, bytes)
            File(directory, "manifest.json").writeBytes(manifest)
            books.forEach { book ->
                library.openDocumentJson(book.id).use { input ->
                    File(directory, "${book.id}.json").outputStream().buffered().use { input.copyTo(it, 65536) }
                }
                library.originalPdf(book.id)?.copyTo(File(directory, "${book.id}.pdf"))
                BookCovers.snapshot(context, book.id)?.jpeg?.let { jpeg ->
                    File(directory, "${book.id}.jpg").writeBytes(jpeg)
                }
            }
        }
    }

    private fun writeArchive(local: Boolean, progress: (Int) -> Unit, open: (Long) -> OutputStream) =
        snapshot(local, progress) { manifest, uncompressed, books ->
            var written = 0L
            ZipOutputStream(open(uncompressed).buffered(65536)).use { out ->
                val buffer = ByteArray(65536)
                fun copy(input: java.io.InputStream) {
                    if (!local) {
                        input.copyTo(out, 65536)
                        return
                    }
                    while (true) {
                        val n = input.read(buffer)
                        if (n < 0) break
                        out.write(buffer, 0, n)
                        written += n
                        progress(percent(written, uncompressed, 99))
                    }
                }
                fun addEntry(path: String, write: () -> Unit) {
                    out.putNextEntry(ZipEntry(path).apply { time = 315_532_800_000L })
                    write()
                    out.closeEntry()
                }
                addEntry("manifest.json") { out.write(manifest) }
                written += manifest.size
                books.forEach { book ->
                    addEntry("books/${book.id}.json") {
                        library.openDocumentJson(book.id).use { copy(it) }
                    }
                    library.originalPdf(book.id)?.let { pdf ->
                        addEntry("books/${book.id}.pdf") {
                            pdf.inputStream().buffered().use { copy(it) }
                        }
                    }
                    BookCovers.snapshot(context, book.id)?.jpeg?.let { jpeg ->
                        addEntry("books/${book.id}.jpg") { out.write(jpeg) }
                        written += jpeg.size
                    }
                }
                if (local) progress(100)
            }
        }

    private fun percent(done: Long, total: Long, scale: Int) =
        (done.toDouble() / total.coerceAtLeast(1) * scale).toInt().coerceIn(0, scale)

    /** Validate the complete archive before applying records individually.
     * An interrupted local write can be retried from the same snapshot. */
    fun restore(archive: File, local: Boolean = false, progress: (Int) -> Unit = {}): Int {
        // ZipInputStream alone can accept a truncated archive without a central directory.
        var expectedBytes = 0L
        var largestBookFile = 0L
        require(archive.isFile) { "Arsip tidak ditemukan." }
        val expectedEntries = java.util.zip.ZipFile(archive).use {
            require(it.size() > 0)
            val entries = it.entries()
            while (entries.hasMoreElements()) {
                if (local) progress(20)
                val size = entries.nextElement().size
                require(size >= 0)
                expectedBytes = Math.addExact(expectedBytes, size)
                largestBookFile = maxOf(largestBookFile, size)
            }
            // Staged files are released per book once their atomic copies are committed.
            // Cloud ZIP imports also stage and validate the full archive before merge.
            checkSpace(context.cacheDir, Math.addExact(expectedBytes, Math.addExact(largestBookFile, BookCovers.MAX_BYTES.toLong())))
            it.size()
        }
        val temporary = File(context.cacheDir, "drive-restore-${UUID.randomUUID()}")
        require(temporary.mkdir())
        try {
            var entries = 0
            var uncompressed = 0L
            ZipInputStream(archive.inputStream().buffered()).use { zip ->
                while (true) {
                    val entry = zip.nextEntry ?: break
                    require(entry.name == "manifest.json" || validName.matches(entry.name)) {
                        "Nama berkas arsip tidak dikenali."
                    }
                    require(!entry.isDirectory) { "Direktori tidak diizinkan." }
                    entries++
                    require(entries <= expectedEntries) { "Terlalu banyak berkas." }
                    val dst = File(temporary, entry.name.substringAfterLast('/'))
                    require(!dst.exists()) { "Berkas arsip duplikat." }
                    var entryBytes = 0L
                    dst.outputStream().buffered().use { output ->
                        val buffer = ByteArray(65536)
                        while (true) {
                            val n = zip.read(buffer)
                            if (n < 0) break
                            entryBytes += n
                            if (entry.name.endsWith(".json")) require(entryBytes <= MAX_JSON_BYTES)
                            if (entry.name.endsWith(".jpg")) require(entryBytes <= BookCovers.MAX_BYTES) {
                                "Sampul arsip terlalu besar."
                            }
                            uncompressed += n
                            if (local) progress(20 + percent(uncompressed, expectedBytes, 60))
                            require(uncompressed <= expectedBytes) { "Arsip terlalu besar." }
                            output.write(buffer, 0, n)
                        }
                    }
                    zip.closeEntry()
                }
            }
            require(entries == expectedEntries && uncompressed == expectedBytes)
            val manifestFile = File(temporary, "manifest.json")
            require(manifestFile.isFile) { "Manifest arsip tidak ditemukan." }
            val root = JSONObject(manifestFile.readText())
            return applySnapshot(root, local, expectedEntries, progress) { path ->
                File(temporary, path.substringAfterLast('/')).takeIf { it.isFile }
            }
        } finally {
            temporary.deleteRecursively()
        }
    }

    /** All v2 asset bytes have been downloaded/verified before this method is called.
     * Do not reconstruct a second full-size ZIP just to extract the same bytes again. */
    fun restoreCloudSnapshot(root: JSONObject, assets: Map<String, File>): Int =
        applySnapshot(root, false, assets.size + 1, {}, assets::get)

    private fun applySnapshot(root: JSONObject, local: Boolean, entryCount: Int,
        progress: (Int) -> Unit, resolve: (String) -> File?): Int {
        if (local) require(root.getInt("localVersion") == 1)
        val schema = root.getInt("schema")
        require(schema in 1..2) { "Versi arsip tidak didukung." }
        val records = root.getJSONArray("books")
        val deletions = root.optJSONArray("tombstones") ?: JSONArray()
        require(deletions.length() <= 100_000) { "Terlalu banyak riwayat penghapusan." }
        val idsToErase = List(deletions.length()) { i ->
            UUID.fromString(deletions.getString(i)).toString()
        }
        require(records.length() < entryCount) { "Terlalu banyak buku." }
        val seen = HashSet<String>()
        val books = List(records.length()) { i ->
            if (local) progress(80 + percent(i.toLong(), records.length().toLong(), 10))
            val value = records.getJSONObject(i)
            val id = UUID.fromString(value.getString("id")).toString()
            require(seen.add(id)) { "Buku duplikat di manifest." }
            val content = requireNotNull(resolve("books/$id.json")?.takeIf { it.isFile }) { "Teks buku tidak lengkap di Google Drive." }
            val book = Book(
                id = id, title = value.getString("title"),
                format = value.getString("format"),
                count = value.getInt("count"),
                position = value.getInt("position"),
                updated = value.getLong("updated"),
                words = value.optInt("words", 1),
                created = value.optLong("created", value.getLong("updated")),
                wordOffset = value.optInt("wordOffset", 0).coerceAtLeast(0)
            )
            require(book.count > 0) { "Jumlah bagian buku tidak valid." }
            require(content.length() in 1..MAX_JSON_BYTES.toLong()) { "Teks dokumen tidak valid." }
            val sections = JSONArray(content.readText())
            require(sections.length() in 1..10_000)
            var hasText = false
            for (sectionIndex in 0 until sections.length()) {
                val section = sections.getJSONObject(sectionIndex)
                val text = section.opt("text")
                require(section.opt("title") is String && text is String) {
                    "Bagian buku tidak valid."
                }
                if (!hasText && text.isNotBlank()) hasText = true
            }
            require(hasText) { "Dokumen tidak memiliki teks yang dapat dibaca." }
            val marks = value.optJSONArray("marks") ?: JSONArray()
            val bookmarks = List(marks.length()) { n ->
                val item = marks.getJSONObject(n)
                Bookmark(item.getInt("position"), item.getString("excerpt"))
            }
            val pdf = resolve("books/$id.pdf")?.takeIf { it.isFile }
            if (local) require(value.getLong("pdfBytes") == (pdf?.length() ?: -1L))
            val coverRevision = if (schema >= 2 && value.has("coverRevision")) {
                value.getLong("coverRevision").also { require(it in 1..BookCovers.MAX_REVISION) }
            } else null
            val coverJpeg = resolve("books/$id.jpg")?.takeIf { it.isFile }
            if (coverRevision != null) {
                require(value.getBoolean("coverRemoved") == (coverJpeg == null)) { "Sampul arsip tidak lengkap." }
                coverJpeg?.let(BookCovers::validateArchiveImage)
            } else require(coverJpeg == null) { "Revisi sampul arsip tidak ditemukan." }
            RestoreBook(book, value.optBoolean("deleted"), content, bookmarks, pdf, coverRevision, coverJpeg,
                value.optLong("marksRevision", 0).coerceAtLeast(0))
        }
        val pendingPreferences = root.optJSONObject("preferences")?.let { preparePreferences(it, local) }.orEmpty()
        val erased = idsToErase.toHashSet()
        val existing = if (local) (library.books() + library.trashed()).mapTo(hashSetOf()) { it.id } else emptySet()
        if (!local) {
            // Only missing originals require additional permanent storage. Source
            // assets have already been staged; newer metadata is still preserved.
            val tombstones = library.tombstones().toHashSet()
            var needed = 0L
            books.filter { it.book.id !in erased && it.book.id !in tombstones }.forEach {
                if (library.documentBytes(it.book.id) == 0L) needed = Math.addExact(needed, it.content.length())
                if (it.book.format == "PDF" && library.originalPdf(it.book.id) == null) {
                    needed = Math.addExact(needed, it.pdf?.length() ?: 0L)
                }
                needed = Math.addExact(needed, it.coverJpeg?.length() ?: 0L)
            }
            checkSpace(context.cacheDir, needed)
        }
        if (local) progress(90)
        var processed = 0
        val restored = books.count {
            val added = it.book.id !in erased && it.book.id !in existing &&
                library.restoreCloudBook(it.book, it.deleted, it.content, it.bookmarks, it.pdf,
                    it.coverRevision, it.coverJpeg, it.marksRevision)
            if (local) {
                it.content.delete()
                it.pdf?.delete()
                it.coverJpeg?.delete()
                processed++
                progress(90 + percent(processed.toLong(), books.size.toLong(), 9))
            }
            added
        }
        if (!local) idsToErase.forEach(library::restoreTombstone)
        pendingPreferences.forEach { (prefs, values) ->
            val editor = prefs.edit()
            for ((key, value) in values) {
                if (local && key.startsWith("book:") && key.removePrefix("book:") in existing) continue
                if (prefs.contains(key)) {
                    if ((local || key == "names") && value is Set<*> && key in setOf("names", "pinned_folders", "pins", "later")) {
                        editor.putStringSet(key, prefs.getStringSet(key, null).orEmpty() + value.filterIsInstance<String>())
                    }
                    continue
                }
                when (value) {
                    is Boolean -> editor.putBoolean(key, value)
                    is Int -> editor.putInt(key, value)
                    is Long -> editor.putLong(key, value)
                    is Float -> editor.putFloat(key, value)
                    is String -> editor.putString(key, value)
                    is Set<*> -> editor.putStringSet(key, value.filterIsInstance<String>().toSet())
                }
            }
            check(editor.commit()) { "Preferensi Drive tidak dapat disimpan di perangkat." }
        }
        return restored
    }

    private fun validLocalPreference(file: String, key: String, value: Any): Boolean = when (file) {
        "settings" -> when (key) {
            "speed", "pitch", "font_size", "tts_volume" -> value is Float && value.isFinite() && value in 0f..200f
            "reader_bold", "reader_highlight_sentence", "follow" -> value is Boolean
            "favorite_voices" -> value is Set<*>
            else -> value is String
        }
        "listening_options" -> if (key in setOf("sentencePauseMs", "paragraphPauseMs")) value is Int else value is Boolean
        "book_notes" -> value is String && value.length <= 3000
        "listening_stats" -> value is Long
        "library_actions" -> if (key == "queue") value is String else value is Set<*>
        "library_folders" -> if (key == "names" || key == "pinned_folders") value is Set<*> else value is String
        else -> false
    }

    private fun preparePreferences(saved: JSONObject, local: Boolean): List<Pair<SharedPreferences, Map<String, Any>>> =
        (if (local) preferences + "book_notes" else preferences).mapNotNull { file ->
            val source = saved.optJSONObject(file) ?: return@mapNotNull null
            val prefs = context.getSharedPreferences(file, Context.MODE_PRIVATE)
            val values = buildMap {
                for (key in source.keys()) {
                    val item = source.optJSONObject(key) ?: continue
                    val value = when (item.optString("type")) {
                        "boolean" -> item.getBoolean("value")
                        "integer" -> item.getInt("value")
                        "long" -> item.getLong("value")
                        "float" -> item.getDouble("value").toFloat()
                        "string" -> item.getString("value")
                        "stringSet" -> {
                            val strings = item.getJSONArray("value")
                            (0 until strings.length()).map(strings::getString).toSet()
                        }
                        else -> continue
                    }
                    if (!local || validLocalPreference(file, key, value)) put(key, value)
                }
            }
            prefs to values
        }

    companion object {
        // Individual JSON is materialized for validation; cap metadata memory, not library bytes.
        internal const val MAX_JSON_BYTES = 32 * 1024 * 1024
        class SpaceRequired : java.io.IOException()
        fun checkSpace(dir: File, bytes: Long) {
            val available = dir.usableSpace
            if (available > 0 && available < bytes) throw SpaceRequired()
        }

    }
}
