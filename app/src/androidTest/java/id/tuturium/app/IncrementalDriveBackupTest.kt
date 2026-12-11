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
