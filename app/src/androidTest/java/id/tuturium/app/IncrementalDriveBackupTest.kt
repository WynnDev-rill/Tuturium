package id.tuturium.app

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class IncrementalDriveBackupTest {
    @Test fun oneStoredAssetCanRestoreTwoSeparateBookEntries() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val dir = kotlin.io.path.createTempDirectory(context.cacheDir.toPath(), "incremental-test-").toFile()
        val oneId = UUID.randomUUID().toString()
        val secondId = UUID.randomUUID().toString()
        val source = File(dir, "source").apply { writeText("identical PDF bytes") }
        val sha = DriveAppDataClient.checksum(source, "SHA-256")
        val md5 = DriveAppDataClient.checksum(source)
        val first = IncrementalDriveArchive.Asset("books/$oneId.pdf", sha, md5, source.length(), "file-one")
        val second = first.copy(path = "books/$secondId.pdf")
        val index = IncrementalDriveArchive.Index(JSONObject().put("schema", 1), listOf(first, second))
        try {
            val data = File(dir, "data.json")
            IncrementalDriveArchive.writeIndex(data, index)
            val parsed = IncrementalDriveArchive.readIndex(data)
            assertEquals(source.length(), parsed.assetBytes)
            assertEquals(setOf(first.path, second.path), parsed.assets.map { it.path }.toSet())
            assertEquals(setOf("file-one"), parsed.assets.map { it.id }.toSet())
            val restored = File(dir, "restore.zip")
            IncrementalDriveArchive.writeRestore(restored, parsed) { source }
            java.util.zip.ZipFile(restored).use { zip ->
                assertArrayEquals(source.readBytes(), zip.getInputStream(zip.getEntry(first.path)).use { it.readBytes() })
                assertArrayEquals(source.readBytes(), zip.getInputStream(zip.getEntry(second.path)).use { it.readBytes() })
            }
            IncrementalDriveArchive.writeIndex(data, index.copy(assets = listOf(first, first)))
            assertThrows(IllegalArgumentException::class.java) { IncrementalDriveArchive.readIndex(data) }
        } finally { dir.deleteRecursively() }
    }

    @Test fun progressOnlyUploadsTheIndexAndFreshRestoreRecoversPdfCoverAndProgress() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val library = Library.get(context)
        val book = library.add("Paket uji", "PDF",
            ReadingDocument(listOf(Section("Bab", "Cadangkan buku, sampul, dan posisi baca."))))
        val pdf = File.createTempFile("drive-source-", ".pdf", context.cacheDir)
        pdf.writeText("%PDF-1.4\n%%EOF")
        val legacyCover = File(context.noBackupFilesDir, "book-covers/${book.id}.jpg")
        val bitmap = android.graphics.Bitmap.createBitmap(48, 64, android.graphics.Bitmap.Config.ARGB_8888)
        bitmap.eraseColor(android.graphics.Color.RED)
        legacyCover.parentFile?.mkdirs()
        legacyCover.outputStream().use { assertTrue(bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 85, it)) }
        bitmap.recycle()
        val jpeg = legacyCover.readBytes()
        val fake = MemoryDrive()
        val zipped = File.createTempFile("drive-old-", ".zip", context.cacheDir)
        val archive = IncrementalDriveArchive(context, fake)
        try {
            library.saveOriginalPdf(book.id, pdf)
            DriveArchive(context).export(zipped)
            val legacy = fake.upload(zipped, null)
            fake.sent.clear()
            val first = archive.sync(null, legacy.md5, true) {}
            assertNotNull(first.digest)
            assertTrue(fake.sent.any { it.startsWith("tuturium-asset-") })
            fake.sent.clear()
            library.position(book.id, 0, 5)
            val moved = archive.sync(first.digest, legacy.md5, true) {}
            assertEquals(listOf(IncrementalDriveArchive.INDEX), fake.sent)
            assertNotEquals(first.digest, moved.digest)
            fake.sent.clear()
            archive.sync(moved.digest, legacy.md5, true) {}
            assertTrue(fake.sent.isEmpty())
            assertEquals(legacy, fake.findArchive())
            // Remove the local rows and actual files, as after a fresh installation.
            library.writableDatabase.delete("books", "id = ?", arrayOf(book.id))
            library.originalPdf(book.id)?.delete()
            File(context.filesDir, "books/${book.id}.json").delete()
            BookCovers.purge(context, book.id)
            archive.sync(null, null, false) {}
            assertTrue(fake.sent.isEmpty())
            assertEquals(5, library.book(book.id)?.wordOffset)
            assertArrayEquals(pdf.readBytes(), library.originalPdf(book.id)?.readBytes())
            assertArrayEquals(jpeg, BookCovers.snapshot(context, book.id)?.jpeg)
        } finally {
            pdf.delete()
            zipped.delete()
            library.delete(book.id)
            library.deletePermanently(book.id)
        }
    }

    @Test fun quotaFailureKeepsPreviousIndexAndRetryPublishes() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val library = Library.get(context)
        val fake = MemoryDrive()
        val archive = IncrementalDriveArchive(context, fake)
        val first = library.add("Uji kuota awal", "TXT",
            ReadingDocument(listOf(Section("Bab", "Cadangan pertama."))))
        var second: Book? = null
        try {
            val result = archive.sync(null, null, true) {}
            val previous = fake.findArchive(IncrementalDriveArchive.INDEX)
            second = library.add("Uji kuota baru", "TXT",
                ReadingDocument(listOf(Section("Bab", "Isi unik ${UUID.randomUUID()}."))))
            fake.sent.clear()
            fake.remaining = 0L
            assertThrows(CloudAccessException::class.java) { archive.sync(result.digest, null, true) {} }
            assertTrue(fake.sent.isEmpty())
            assertEquals(previous, fake.findArchive(IncrementalDriveArchive.INDEX))
            fake.remaining = Long.MAX_VALUE
            assertTrue(archive.sync(result.digest, null, true) {}.wrote)
            assertNotEquals(previous, fake.findArchive(IncrementalDriveArchive.INDEX))
        } finally {
            (listOf(first) + listOfNotNull(second)).forEach {
                library.delete(it.id)
                library.deletePermanently(it.id)
            }
        }
    }

    private class MemoryDrive : DriveBackupTransport {
        private data class Stored(val remote: DriveAppDataClient.RemoteFile, val data: ByteArray)
        private val files = mutableMapOf<String, Stored>()
        val sent = mutableListOf<String>()
        var remaining: Long? = null
        override fun availableBytes() = remaining
        override fun findArchive(name: String) = files[name]?.remote
        override fun upload(source: File, existing: DriveAppDataClient.RemoteFile?, name: String,
            mime: String, onBytes: (Long) -> Unit): DriveAppDataClient.RemoteFile {
            val value = DriveAppDataClient.RemoteFile(existing?.id ?: "file-${files.size}",
                DriveAppDataClient.checksum(source), source.length(), System.currentTimeMillis())
            files[name] = Stored(value, source.readBytes())
            sent.add(name)
            onBytes(source.length())
            return value
        }
        override fun download(remote: DriveAppDataClient.RemoteFile, destination: File, maxBytes: Long) {
            val bytes = files.values.single { it.remote.id == remote.id }.data
            require(bytes.size <= maxBytes)
            destination.writeBytes(bytes)
        }
    }

    @Test fun newerBookmarkCanBeRestoredWithoutReplacingNewerReadingPosition() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val library = Library.get(context)
        val book = library.add("Pemisahan revisi", "TXT",
            ReadingDocument(listOf(Section("Bab", "Progres dan markah diperbarui secara terpisah."))))
        val body = File.createTempFile("drive-body-", ".json", context.cacheDir)
        try {
            library.openDocumentJson(book.id).use { from -> body.outputStream().use { from.copyTo(it) } }
            library.position(book.id, 0, 5)
            val old = book.copy(updated = 1L)
            assertTrue(library.restoreCloudBook(old, false, body, listOf(Bookmark(0, "A")), null, marksRevision = 42L))
            assertEquals(5, library.book(book.id)?.wordOffset)
            assertEquals(listOf(Bookmark(0, "A")), library.bookmarks(book.id))
            val progress = checkNotNull(library.book(book.id)).copy(updated = System.currentTimeMillis() + 2000, wordOffset = 6)
            assertTrue(library.restoreCloudBook(progress, false, body, emptyList(), null))
            assertEquals(6, library.book(book.id)?.wordOffset)
            assertEquals(listOf(Bookmark(0, "A")), library.bookmarks(book.id))
        } finally {
            body.delete()
            library.delete(book.id)
            library.deletePermanently(book.id)
        }
    }
}
