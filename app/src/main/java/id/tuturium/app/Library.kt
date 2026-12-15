package id.tuturium.app

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.AtomicFile
import java.io.File
import java.util.UUID

data class Book(
    val id: String,
    val title: String,
    val format: String,
    val count: Int,
    val position: Int,
    val updated: Long,
    val words: Int = 0,
    val created: Long = updated,
    val wordOffset: Int = 0
)

data class Bookmark(val index: Int, val excerpt: String)

class Library private constructor(context: Context) :
    SQLiteOpenHelper(context, "library.db", null, 6) {
    private val appContext = context.applicationContext
    private val folder = File(context.filesDir, "books").apply { mkdirs() }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """CREATE TABLE books (id TEXT PRIMARY KEY, title TEXT NOT NULL, format TEXT NOT NULL,
                count INTEGER NOT NULL, position INTEGER NOT NULL DEFAULT 0, updated INTEGER NOT NULL,
                deleted_at INTEGER NOT NULL DEFAULT 0, words INTEGER NOT NULL DEFAULT 0,
                created INTEGER NOT NULL DEFAULT 0, word_offset INTEGER NOT NULL DEFAULT 0, marks_updated INTEGER NOT NULL DEFAULT 0)"""
        )
        db.execSQL(
            """CREATE TABLE bookmarks (book TEXT REFERENCES books(id) ON DELETE CASCADE,
                position INTEGER NOT NULL, excerpt TEXT NOT NULL, PRIMARY KEY(book, position))"""
        )
        createTombstones(db)
    }

    private fun createTombstones(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE book_tombstones (id TEXT PRIMARY KEY NOT NULL)")
    }

    override fun onConfigure(db: SQLiteDatabase) = db.setForeignKeyConstraintsEnabled(true)
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 5) createTombstones(db)
        if (oldVersion < 6) db.execSQL("ALTER TABLE books ADD COLUMN marks_updated INTEGER NOT NULL DEFAULT 0")
        if (oldVersion < 2) db.execSQL("ALTER TABLE books ADD COLUMN deleted_at INTEGER NOT NULL DEFAULT 0")
        if (oldVersion < 4) db.execSQL("ALTER TABLE books ADD COLUMN word_offset INTEGER NOT NULL DEFAULT 0")
        if (oldVersion < 3) {
            db.execSQL("ALTER TABLE books ADD COLUMN words INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE books ADD COLUMN created INTEGER NOT NULL DEFAULT 0")
            db.execSQL("UPDATE books SET created = updated")
        }
    }

    /** Backfill imported books from 1.1.x once; do this on Dispatchers.IO, not the UI thread. */
    fun fillMissingWordCounts() {
        val missing = readableDatabase.query("books", arrayOf("id"), "words = 0",
            null, null, null, null).use { cursor ->
            buildList { while (cursor.moveToNext()) add(cursor.getString(0)) }
        }
        missing.forEach { id ->
            runCatching {
                val count = document(id).passes.sumOf { countDocumentWords(it.text) }.coerceAtLeast(1)
                writableDatabase.update("books", ContentValues().apply { put("words", count) },
                    "id = ?", arrayOf(id))
            }
        }
    }

    /** The original PDF is optional: imports predating 1.3.1 have text-only archives. */
    fun originalPdf(id: String): File? = File(folder, "$id.pdf").takeIf { it.isFile }

    @Synchronized
    fun saveOriginalPdf(id: String, source: File) {
        require(book(id)?.format == "PDF") { "Dokumen ini bukan PDF." }
        require(source.isFile && source.length() in 1L..(100L * 1024 * 1024))
        val atomic = AtomicFile(File(folder, "$id.pdf"))
        val stream = atomic.startWrite()
        try {
            source.inputStream().use { it.copyTo(stream, 65536) }
            atomic.finishWrite(stream)
            TuturiumCloud.markDirty(appContext)
        } catch (error: Exception) {
            atomic.failWrite(stream)
            throw error
        }
    }

    fun documentBytes(id: String): Long =
        File(folder, "$id.json").takeIf { it.isFile }?.length() ?: 0L

    fun books(): List<Book> = readableDatabase.query(
        "books", null, "deleted_at = 0", null, null, null, "updated DESC, title COLLATE NOCASE"
    ).use { cursor -> buildList { while (cursor.moveToNext()) add(cursor.book()) } }

    fun book(id: String): Book? = readableDatabase.query(
        "books", null, "id = ? AND deleted_at = 0", arrayOf(id), null, null, null
    ).use { if (it.moveToFirst()) it.book() else null }

    fun add(title: String, format: String, document: ReadingDocument): Book {
        require(document.passes.isNotEmpty()) { "Tidak ada teks yang dapat dibaca." }
        val id = UUID.randomUUID().toString()
        val file = documentFile(id)
        val output = file.startWrite()
        try {
            val writer = android.util.JsonWriter(output.writer(Charsets.UTF_8).buffered())
            writer.beginArray()
            for (section in document.sections) {
                writer.beginObject().name("title").value(section.title).name("text").value(section.text).endObject()
            }
            writer.endArray()
            writer.flush() // AtomicFile, not the writer, closes the underlying stream.
            file.finishWrite(output)
        } catch (error: Exception) {
            file.failWrite(output)
            throw error
        }
        val now = System.currentTimeMillis()
        val words = document.passes.sumOf { countDocumentWords(it.text) }.coerceAtLeast(1)
        val book = Book(id, title.take(200), format, document.passes.size, 0, now, words, now)
        try {
            writableDatabase.insertOrThrow("books", null, ContentValues().apply {
                put("id", id)
                put("title", book.title)
                put("format", format)
                put("count", book.count)
                put("updated", book.updated)
                put("created", book.created)
                put("words", book.words)
            })
        } catch (error: Exception) {
            file.delete()
            throw error
        }
        TuturiumCloud.markDirty(appContext)
        return book
    }

    internal fun openDocumentJson(id: String): java.io.InputStream {
        require(UUID.fromString(id).toString() == id)
        return documentFile(id).openRead()
    }

    internal fun documentModifiedAt(id: String): Long = documentFile(id).baseFile.lastModified()

    private val indexLock = Any()
    private val textIndexes = object : LinkedHashMap<Pair<String, Long>, java.lang.ref.WeakReference<DocumentTextIndex>>() {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<Pair<String, Long>, java.lang.ref.WeakReference<DocumentTextIndex>>) = size > 8
    }

    fun document(id: String): ReadingDocument = synchronized(indexLock) {
        require(UUID.fromString(id).toString() == id)
        val key = id to documentModifiedAt(id)
        textIndexes[key]?.get()?.let { return@synchronized ReadingDocument(it) }
        val sections = documentFile(id).openRead().use { input ->
            android.util.JsonReader(input.reader(Charsets.UTF_8).buffered()).use { reader ->
                buildList {
                    reader.beginArray()
                    while (reader.hasNext()) {
                        var title: String? = null
                        var text: String? = null
                        reader.beginObject()
                        while (reader.hasNext()) when (reader.nextName()) {
                            "title" -> title = reader.nextString()
                            "text" -> text = reader.nextString()
                            else -> reader.skipValue()
                        }
                        reader.endObject()
                        add(Section(requireNotNull(title), requireNotNull(text)))
                    }
                    reader.endArray()
                }
            }
        }
        val index = DocumentTextIndex(sections)
        textIndexes[key] = java.lang.ref.WeakReference(index)
        ReadingDocument(index)
    }

    internal suspend fun narrationDocument(id: String, detectLayout: Boolean, cachedOnly: Boolean = false): ReadingDocument {
        val document = document(id)
        val source = originalPdf(id) ?: return document
        document.hasPdfTextGeometry = true
        val margins = PdfMarginStore.read(appContext, id)
        if (detectLayout || !margins.empty) {
            val revision = documentModifiedAt(id)
            val plan = if (cachedOnly) PdfNarrationStore.cached(appContext, source, revision, document, margins, detectLayout)
                else PdfNarrationStore.load(appContext, source, revision, document, margins, detectLayout)
            document.layoutPending = plan == null
            if (plan != null) document.narrationLayout = plan
        }
        return document
    }

    fun position(id: String, index: Int, wordOffset: Int = 0) {
        val changed = writableDatabase.update("books", ContentValues().apply {
            put("position", index.coerceAtLeast(0))
            put("word_offset", wordOffset.coerceAtLeast(0))
            put("updated", System.currentTimeMillis())
        }, "id = ? AND deleted_at = 0 AND count >= ?", arrayOf(id, index.toString()))
        if (changed != 0) TuturiumCloud.markDirty(appContext)
    }

    fun rename(id: String, title: String) {
        require(title.isNotBlank())
        writableDatabase.update("books", ContentValues().apply {
            put("title", title.trim().take(200))
            put("updated", System.currentTimeMillis())
        }, "id = ?", arrayOf(id))
        TuturiumCloud.markDirty(appContext)
    }

    fun trashed(): List<Book> = readableDatabase.query(
        "books", null, "deleted_at > 0", null, null, null, "deleted_at DESC"
    ).use { cursor -> buildList { while (cursor.moveToNext()) add(cursor.book()) } }

    fun delete(id: String) {
        writableDatabase.update("books", ContentValues().apply {
            put("deleted_at", System.currentTimeMillis().coerceAtLeast(1L))
            put("updated", System.currentTimeMillis())
        }, "id = ?", arrayOf(id))
        TuturiumCloud.markDirty(appContext)
    }

    fun restore(id: String) {
        writableDatabase.update("books", ContentValues().apply {
            put("deleted_at", 0)
            put("updated", System.currentTimeMillis())
        }, "id = ?", arrayOf(id))
        TuturiumCloud.markDirty(appContext)
    }

    @Synchronized
    fun deletePermanently(id: String) {
        if (eraseBook(id, trashOnly = true)) TuturiumCloud.markDirty(appContext)
    }

    internal fun tombstones(): List<String> = readableDatabase.query(
        "book_tombstones", arrayOf("id"), null, null, null, null, "id"
    ).use { cursor -> buildList { while (cursor.moveToNext()) add(cursor.getString(0)) } }

    @Synchronized
    internal fun restoreTombstone(id: String) {
        require(UUID.fromString(id).toString() == id)
        eraseBook(id, trashOnly = false)
    }

    @Synchronized
    internal fun setCover(id: String, bitmap: android.graphics.Bitmap?) {
        check(book(id) != null) { "Dokumen tidak ditemukan." }
        BookCovers.write(appContext, id, bitmap)
        TuturiumCloud.markDirty(appContext)
    }

    private fun eraseBook(id: String, trashOnly: Boolean): Boolean {
        val db = writableDatabase
        val removed: Boolean
        db.beginTransaction()
        try {
            val where = if (trashOnly) "id = ? AND deleted_at > 0" else "id = ?"
            removed = db.delete("books", where, arrayOf(id)) != 0
            if (removed || !trashOnly) {
                db.insertWithOnConflict("book_tombstones", null,
                    ContentValues().apply { put("id", id) }, SQLiteDatabase.CONFLICT_IGNORE)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        if (removed) {
            documentFile(id).delete()
            runCatching { BookCovers.purge(appContext, id) }
            File(folder, "$id.pdf").delete()
            File(appContext.cacheDir, "shared/Tuturium-$id.txt").delete()
            PdfMarginStore.write(appContext, id, PdfMarginSettings())
            val prefs = notePreferences()
            val keys = prefs.all.keys.filter { it.startsWith("$id:") }
            if (keys.isNotEmpty()) prefs.edit().apply { keys.forEach { remove(it) } }.apply()
        }
        return removed
    }

    private fun notePreferences() = appContext.getSharedPreferences("book_notes", Context.MODE_PRIVATE)

    internal fun note(id: String, index: Int): String =
        notePreferences().getString("$id:$index", "").orEmpty()

    @Synchronized
    internal fun saveNote(id: String, index: Int, text: String): Boolean {
        if (book(id) == null) return false
        return notePreferences().edit().putString("$id:$index", text.take(3000)).commit()
    }

    fun bookmarks(id: String): List<Bookmark> = readableDatabase.query(
        "bookmarks", arrayOf("position", "excerpt"), "book = ?", arrayOf(id), null, null, "position"
    ).use { cursor -> buildList {
        while (cursor.moveToNext()) add(Bookmark(cursor.getInt(0), cursor.getString(1)))
    } }

    fun toggleBookmark(id: String, index: Int, text: String) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            if (db.delete("bookmarks", "book = ? AND position = ?", arrayOf(id, index.toString())) == 0) {
                db.insertOrThrow("bookmarks", null, ContentValues().apply {
                    put("book", id)
                    put("position", index)
                    put("excerpt", text.take(180))
                })
            }
            db.update("books", ContentValues().apply {
                put("marks_updated", System.currentTimeMillis())
            }, "id = ?", arrayOf(id))
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        TuturiumCloud.markDirty(appContext)
    }


    internal fun bookmarkRevision(id: String): Long = readableDatabase.query(
        "books", arrayOf("marks_updated"), "id = ?", arrayOf(id), null, null, null
    ).use { if (it.moveToFirst()) it.getLong(0) else 0 }

    /** Source files are immutable for a book ID. Restore missing files even
     * when the device already has newer progress, title or bookmarks. */
    @Synchronized
    internal fun restoreCloudBook(
        incoming: Book, deleted: Boolean, sections: File,
        marks: List<Bookmark>, originalPdf: File?,
        coverRevision: Long? = null, coverJpeg: File? = null, marksRevision: Long = 0
    ): Boolean {
        require(UUID.fromString(incoming.id).toString() == incoming.id)
        val db = writableDatabase
        if (db.query("book_tombstones", arrayOf("id"), "id = ?",
                arrayOf(incoming.id), null, null, null).use { it.moveToFirst() }) return false
        val document = documentFile(incoming.id)
        val pdf = File(folder, "${incoming.id}.pdf")
        if (originalPdf != null && incoming.format == "PDF" && !pdf.isFile) {
            copyCloudFile(originalPdf, AtomicFile(pdf))
        }
        if (!document.baseFile.isFile) copyCloudFile(sections, document)
        // A cover has its own revision; newer progress must not block cover recovery.
        if (coverRevision != null) BookCovers.restore(appContext, incoming.id, coverRevision, coverJpeg)

        // Compare and write metadata in one transaction. Progress and mark
        // changes can be committed while immutable contents are being copied.
        db.beginTransaction()
        try {
            val old = db.query("books", arrayOf("updated", "marks_updated"), "id = ?",
                arrayOf(incoming.id), null, null, null).use {
                if (it.moveToFirst()) it.getLong(0) to it.getLong(1) else null
            }
            val newBookMetadata = old == null || incoming.updated > old.first
            val newMarks = old == null || marksRevision > old.second ||
                (marksRevision == 0L && old.second == 0L && newBookMetadata)
            if (!newBookMetadata && !newMarks) return false
            if (newBookMetadata) {
                val values = ContentValues().apply {
                    put("id", incoming.id)
                    put("title", incoming.title.take(200))
                    put("format", incoming.format)
                    put("count", incoming.count)
                    put("position", incoming.position.coerceIn(0, incoming.count))
                    put("word_offset", incoming.wordOffset.coerceAtLeast(0))
                    put("words", incoming.words)
                    put("created", incoming.created)
                    put("updated", incoming.updated)
                    put("deleted_at", if (deleted) incoming.updated.coerceAtLeast(1L) else 0L)
                }
                if (old == null) db.insertOrThrow("books", null, values)
                else db.update("books", values, "id = ?", arrayOf(incoming.id))
            }
            if (newMarks) {
                db.update("books", ContentValues().apply { put("marks_updated", marksRevision) },
                    "id = ?", arrayOf(incoming.id))
                db.delete("bookmarks", "book = ?", arrayOf(incoming.id))
                marks.forEach { mark ->
                    db.insertWithOnConflict("bookmarks", null, ContentValues().apply {
                        put("book", incoming.id)
                        put("position", mark.index)
                        put("excerpt", mark.excerpt.take(180))
                    }, SQLiteDatabase.CONFLICT_REPLACE)
                }
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        return true
    }

    private fun copyCloudFile(source: File, target: AtomicFile) {
        val stream = target.startWrite()
        try {
            source.inputStream().use { it.copyTo(stream, 65536) }
            target.finishWrite(stream)
        } catch (error: Exception) {
            target.failWrite(stream)
            throw error
        }
    }

    private fun documentFile(id: String) = AtomicFile(File(folder, "$id.json"))

    private fun Cursor.book() = Book(
        getString(getColumnIndexOrThrow("id")), getString(getColumnIndexOrThrow("title")),
        getString(getColumnIndexOrThrow("format")), getInt(getColumnIndexOrThrow("count")),
        getInt(getColumnIndexOrThrow("position")), getLong(getColumnIndexOrThrow("updated")),
        getInt(getColumnIndexOrThrow("words")), getLong(getColumnIndexOrThrow("created")),
        getInt(getColumnIndexOrThrow("word_offset"))
    )

    companion object {
        @Volatile private var instance: Library? = null
        fun get(context: Context): Library = instance ?: synchronized(this) {
            instance ?: Library(context.applicationContext).also { instance = it }
        }
    }
}
