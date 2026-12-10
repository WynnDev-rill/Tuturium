package id.tuturium.app

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class LibraryV2FlowTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()
    private val folderName = "Uji " + UUID.randomUUID().toString().take(8)

    @After fun cleanup() {
        FolderStore.remove(compose.activity, folderName)
    }

    @Test fun holdingADocumentOpensItsOptionsAndRenamesIt() {
        val library = Library.get(compose.activity)
        val book = library.add("Dokumen tekan lama", "TXT",
            ReadingDocument(listOf(Section("Bab", "Teks uji tekan lama."))))
        try {
            compose.onNodeWithText("Perpustakaan").performClick()
            compose.waitUntil(15_000) {
                compose.onAllNodesWithText(book.title).fetchSemanticsNodes().isNotEmpty()
            }
            compose.onNodeWithText(book.title).performTouchInput { longClick() }
            compose.onNodeWithText("Ubah nama").performScrollTo().performClick()
            compose.onNode(hasSetTextAction()).performTextReplacement("Dokumen sudah berganti nama")
            compose.onNodeWithText("Simpan").performClick()
            compose.waitUntil(15_000) {
                compose.onAllNodesWithText("Dokumen sudah berganti nama").fetchSemanticsNodes().isNotEmpty()
            }
        } finally {
            library.delete(book.id)
            library.deletePermanently(book.id)
        }
    }

    @Test fun markDocumentCompleteFromLibraryPersistsAndKeepsTheBookmark() {
        val library = Library.get(compose.activity)
        val title = "Bacaan ditandai selesai"
        val book = library.add(title, "TXT",
            ReadingDocument(listOf(Section("Bab", "Kalimat pertama. Kalimat kedua. Kalimat terakhir."))))
        try {
            library.position(book.id, 1, 4)
            library.toggleBookmark(book.id, 1, "Kalimat kedua.")
            compose.onNodeWithText("Perpustakaan").performClick()
            compose.waitUntil(15_000) {
                compose.onAllNodesWithText(title).fetchSemanticsNodes().isNotEmpty()
            }
            compose.onNodeWithContentDescription("Opsi $title").performClick()
            compose.onNodeWithText("Tandai selesai").performScrollTo().performClick()
            compose.waitUntil(15_000) {
                compose.onAllNodesWithText("100% · Selesai · TXT").fetchSemanticsNodes().size == 1
            }
            org.junit.Assert.assertEquals(book.count, library.book(book.id)?.position)
            org.junit.Assert.assertEquals(0, library.book(book.id)?.wordOffset)
            org.junit.Assert.assertEquals(listOf(Bookmark(1, "Kalimat kedua.")), library.bookmarks(book.id))
            compose.onNodeWithText(title).performTouchInput { longClick() }
            compose.onNodeWithText("Tandai selesai").assertDoesNotExist()
        } finally {
            library.delete(book.id)
            library.deletePermanently(book.id)
        }
    }

    @Test fun libraryHeaderRemainsFixedWhileFoldersScroll() {
        val context = compose.activity
        val folders = (0..24).map { "$folderName %02d".format(java.util.Locale.ROOT, it) }
        try {
            folders.forEach { FolderStore.add(context, it) }
            compose.onNodeWithText("Perpustakaan").performClick()
            val list = compose.onNodeWithTag("library-document-list")
            val search = compose.onNodeWithContentDescription("Cari dokumen")
            val filter = compose.onNodeWithContentDescription("Filter perpustakaan")
            fun libraryBooksBounds() = compose.onAllNodesWithText("Buku").fetchSemanticsNodes()
                .map { it.boundsInRoot }
                .filter { it.width > 0 && it.height > 0 }
                .minBy { it.top }
            val booksBefore = libraryBooksBounds()
            val before = search.fetchSemanticsNode().boundsInRoot
            val filterBefore = filter.fetchSemanticsNode().boundsInRoot
            list.performScrollToKey("folder:${folders.last()}")
            compose.onNodeWithText(folders.last()).assertIsDisplayed()
            compose.onNodeWithText(folders.first()).assertIsNotDisplayed()
            search.assertIsDisplayed()
            filter.assertIsDisplayed()
            compose.onNodeWithContentDescription("Buat folder").assertIsDisplayed()
            compose.onNodeWithContentDescription("Opsi perpustakaan").assertIsDisplayed()
            org.junit.Assert.assertEquals(booksBefore, libraryBooksBounds())
            compose.onNodeWithText("Folder").assertIsDisplayed()
            org.junit.Assert.assertEquals(before, search.fetchSemanticsNode().boundsInRoot)
            org.junit.Assert.assertEquals(filterBefore, filter.fetchSemanticsNode().boundsInRoot)
            search.performClick()
            compose.onNodeWithContentDescription("Tutup pencarian").assertIsDisplayed()
        } finally {
            folders.forEach { FolderStore.remove(context, it) }
        }
    }

    @Test fun menuChangesLayoutAndSearchKeepsLibraryVisible() {
        compose.onNodeWithText("Perpustakaan").performClick()
        compose.onNodeWithContentDescription("Opsi perpustakaan").performClick()
        compose.onNodeWithText("Kotak Kecil").performScrollTo().performClick()
        compose.onNodeWithContentDescription("Cari dokumen").performClick()
        compose.onNodeWithContentDescription("Tutup pencarian").assertIsDisplayed()
        compose.onNode(hasSetTextAction()).performTextInput("tidak ditemukan 123 xyz")
        compose.onNodeWithText("Tidak ada hasil pencarian.").assertIsDisplayed()
        compose.onNodeWithContentDescription("Tutup pencarian").performClick()
        compose.onAllNodesWithText("Perpustakaan").onFirst().assertIsDisplayed()
    }

    @Test fun podcastIsRemovedAndLaterFilterCanBeCleared() {
        compose.onNodeWithText("Perpustakaan").performClick()
        compose.onNodeWithText("Podcast").assertDoesNotExist()
        compose.onNodeWithContentDescription("Opsi perpustakaan").performClick()
        compose.onNodeWithText("Baca nanti").assertDoesNotExist()
        compose.onNodeWithText("Pilih beberapa").assertIsDisplayed()
        compose.onNodeWithText("Pilih beberapa").performClick()
        compose.onNodeWithContentDescription("Batal pilih").performClick()
        compose.onNodeWithContentDescription("Filter perpustakaan").performClick()
        compose.onNodeWithText("Baca nanti").performClick()
        compose.onNodeWithContentDescription("Hapus filter").assertIsDisplayed()
        compose.onNodeWithContentDescription("Hapus filter").performClick()
        compose.onNodeWithText("Baca nanti").assertDoesNotExist()
    }

    @Test fun createFolderThroughSheetAndSeeEmptyFolder() {
        compose.onNodeWithText("Perpustakaan").performClick()
        compose.onNodeWithContentDescription("Buat folder").performClick()
        compose.onNodeWithText("Buat Folder").assertIsDisplayed()
        compose.onNode(hasSetTextAction()).performTextInput(folderName)
        compose.onNodeWithText("Simpan").performClick()
        compose.onNodeWithText("Folder ini kosong. Impor atau pindahkan file ke sini.").assertIsDisplayed()
    }

    @Test fun folderPinAndFolderMenuAreVisible() {
        compose.onNodeWithText("Perpustakaan").performClick()
        compose.onNodeWithContentDescription("Buat folder").performClick()
        compose.onNode(hasSetTextAction()).performTextInput(folderName)
        compose.onNodeWithText("Simpan").performClick()
        compose.onNodeWithContentDescription("Opsi perpustakaan").performClick()
        compose.onNodeWithText("Ubah Nama Folder").assertIsDisplayed()
        compose.onNodeWithText("Kelompokkan berdasarkan tanggal").performScrollTo().assertIsDisplayed()
        androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().sendKeyDownUpSync(android.view.KeyEvent.KEYCODE_BACK)
        compose.waitForIdle()
        compose.onNodeWithContentDescription("Daftar folder").performClick()
        compose.onNodeWithContentDescription("Opsi folder $folderName").performClick()
        compose.onNodeWithText("Sematkan di atas").performClick()
        compose.onAllNodesWithContentDescription("Disematkan").onFirst().assertIsDisplayed()
    }

    @Test fun folderMenuMovesFolderAndKeepsItsDocuments() {
        val context = compose.activity
        val library = Library.get(context)
        val destination = "$folderName tujuan"
        val book = library.add("Isi yang dipindahkan", "TXT", ReadingDocument(listOf(Section("Bab", "Baca."))))
        try {
            FolderStore.add(context, folderName)
            FolderStore.add(context, destination)
            FolderStore.assign(context, book.id, folderName)
            compose.onNodeWithText("Perpustakaan").performClick()
            compose.onNodeWithContentDescription("Opsi folder $folderName").performClick()
            compose.onNodeWithText("Pilih isi").assertIsDisplayed()
            compose.onNodeWithText("Pindahkan ke folder").performClick()
            compose.onAllNodesWithText(destination).onLast().performClick()
            compose.onNodeWithText("Pindahkan").performClick()
            compose.waitUntil(10_000) { FolderStore.parentOf(context, folderName) == destination }
            compose.onNodeWithText(folderName).assertDoesNotExist()
            compose.onNodeWithText(destination).performClick()
            compose.onNodeWithText(folderName).performClick()
            compose.onNodeWithText(book.title).assertIsDisplayed()
            org.junit.Assert.assertFalse(FolderStore.canMove(context, destination, folderName))
        } finally {
            FolderStore.remove(context, destination)
            library.delete(book.id)
            library.deletePermanently(book.id)
        }
    }

    @Test fun deletedScreenRestoresSelectedItems() {
        val library = Library.get(compose.activity)
        val title = "Dokumen untuk dipulihkan"
        val book = library.add(title, "TXT", ReadingDocument(listOf(Section("Bab", "Teks uji."))))
        try {
            library.delete(book.id)
            compose.onNodeWithContentDescription("Buka profil").performClick()
            compose.onNodeWithText("File yang Dihapus").performScrollTo().performClick()
            compose.onNodeWithText("Dihapus").assertIsDisplayed()
            compose.onNodeWithText("Pulihkan").assertIsNotEnabled()
            compose.onNodeWithText(title).performClick()
            compose.onNodeWithText("Pulihkan").performClick()
            compose.waitUntil(15_000) { library.book(book.id) != null }
            compose.onNodeWithText(title).assertDoesNotExist()
        } finally {
            library.delete(book.id)
            library.deletePermanently(book.id)
        }
    }

    @Test fun aboutOpensDedicatedPage() {
        compose.onNodeWithContentDescription("Buka profil").performClick()
        compose.onNode(hasScrollToIndexAction()).performScrollToNode(hasText("Tentang Tuturium"))
        compose.onNodeWithText("Tentang Tuturium").performClick()
        compose.onNodeWithText("Tentang Tuturium").assertIsDisplayed()
        compose.onNodeWithText("Versi ${BuildConfig.VERSION_NAME}").assertIsDisplayed()
    }

    @Test fun filedBookIsHiddenFromRootAndCanReturn() {
        val library = Library.get(compose.activity)
        val book = library.add("Bacaan pindah folder", "TXT",
            ReadingDocument(listOf(Section("Bab", "Contoh buku."))))
        try {
            FolderStore.add(compose.activity, folderName)
            FolderStore.assign(compose.activity, book.id, folderName)
            compose.onNodeWithText("Perpustakaan").performClick()
            compose.onNodeWithText(book.title).assertDoesNotExist()
            compose.onNodeWithText(folderName).performClick()
            compose.waitUntil(15_000) { compose.onAllNodesWithText(book.title).fetchSemanticsNodes().isNotEmpty() }
            compose.onNodeWithText(book.title).performTouchInput { longClick() }
            compose.onNodeWithText("Pindahkan ke folder").performScrollTo().performClick()
            compose.onNodeWithText("Pindahkan").performClick()
            compose.onNodeWithText(book.title).assertDoesNotExist()
            compose.onNodeWithContentDescription("Daftar folder").performClick()
            compose.onNodeWithText(book.title).assertIsDisplayed()
        } finally {
            FolderStore.assign(compose.activity, book.id, null)
            library.delete(book.id)
            library.deletePermanently(book.id)
        }
    }

    @Test fun closingReaderRestoresNestedFolderAndReadingPosition() {
        val context = compose.activity
        val library = Library.get(context)
        val nested = "$folderName subfolder"
        val book = library.add("Dokumen di dalam subfolder", "TXT",
            ReadingDocument(listOf(Section("Bab", "Kalimat pertama. Kalimat kedua. Kalimat terakhir."))))
        try {
            FolderStore.add(context, folderName)
            FolderStore.add(context, nested, folderName)
            FolderStore.assign(context, book.id, nested)
            library.position(book.id, 1, 4)
            compose.onNodeWithText("Perpustakaan").performClick()
            compose.onNodeWithText(folderName).performClick()
            compose.onNodeWithText(nested).performClick()
            compose.onNodeWithText(book.title).performClick()
            compose.waitUntil(15_000) {
                compose.onAllNodesWithContentDescription("Kembali ke pustaka").fetchSemanticsNodes().size == 1
            }
            compose.onNodeWithContentDescription("Kembali ke pustaka").performClick()
            compose.waitUntil(15_000) {
                compose.onAllNodesWithContentDescription("Opsi ${book.title}").fetchSemanticsNodes().size == 1
            }
            compose.onNodeWithText(nested).assertIsDisplayed()
            compose.onNodeWithText(book.title).assertIsDisplayed()
            org.junit.Assert.assertEquals(1, library.book(book.id)?.position)
            org.junit.Assert.assertEquals(4, library.book(book.id)?.wordOffset)
            compose.onNodeWithText("Beranda").performClick()
            compose.onNodeWithText(book.title).performClick()
            compose.waitUntil(15_000) {
                compose.onAllNodesWithContentDescription("Kembali ke pustaka").fetchSemanticsNodes().size == 1
            }
            androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().sendKeyDownUpSync(android.view.KeyEvent.KEYCODE_BACK)
            compose.waitUntil(15_000) {
                compose.onAllNodesWithContentDescription("Opsi ${book.title}").fetchSemanticsNodes().size == 1
            }
            compose.onNodeWithText(nested).assertIsDisplayed()
        } finally {
            FolderStore.remove(context, nested)
            library.delete(book.id)
            library.deletePermanently(book.id)
        }
    }

    @Test fun customCoverKeepsPdfBadgeAndCanBeRemovedWithoutChangingDocument() {
        val context = compose.activity
        val library = Library.get(context)
        val book = library.add("Dokumen dengan sampul uji", "PDF",
            ReadingDocument(listOf(Section("Bab", "Isi asli tetap ada."))))
        val image = java.io.File.createTempFile("cover", ".png", context.cacheDir)
        try {
            val bitmap = android.graphics.Bitmap.createBitmap(800, 1000, android.graphics.Bitmap.Config.ARGB_8888)
            bitmap.eraseColor(android.graphics.Color.MAGENTA)
            image.outputStream().use { bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
            bitmap.recycle()
            compose.onNodeWithText("Perpustakaan").performClick()
            compose.waitUntil(15_000) { compose.onAllNodesWithText(book.title).fetchSemanticsNodes().isNotEmpty() }
            compose.onNodeWithContentDescription("Opsi ${book.title}").performClick()
            val coverAction = compose.onNodeWithText("Tambahkan sampul").assertIsDisplayed()
            val pin = compose.onNodeWithText("Sematkan di atas").assertIsDisplayed()
            val later = compose.onNodeWithText("Baca nanti").assertIsDisplayed()
            val coverY = coverAction.fetchSemanticsNode().boundsInRoot.top
            org.junit.Assert.assertTrue(pin.fetchSemanticsNode().boundsInRoot.top < coverY &&
                coverY < later.fetchSemanticsNode().boundsInRoot.top)
            androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().sendKeyDownUpSync(android.view.KeyEvent.KEYCODE_BACK)
            compose.runOnIdle {
                androidx.lifecycle.ViewModelProvider(context)[TuturiumModel::class.java]
                    .changeCover(book.id, android.net.Uri.fromFile(image))
            }
            val coverTag = "custom-book-cover:${book.id}"
            compose.waitUntil(15_000) {
                compose.onAllNodesWithTag(coverTag, useUnmergedTree = true).fetchSemanticsNodes().size == 1
            }
            compose.onNodeWithText("PDF", useUnmergedTree = true).assertIsDisplayed()
            val stored = checkNotNull(BookCovers.read(context, book.id))
            org.junit.Assert.assertEquals(480, stored.height)
            stored.recycle()
            compose.onNodeWithContentDescription("Opsi ${book.title}").performClick()
            compose.onNodeWithText("Ganti sampul").performScrollTo().assertIsDisplayed()
            compose.onNodeWithText("Hapus sampul").performScrollTo().performClick()
            compose.waitUntil(15_000) { BookCovers.read(context, book.id) == null }
            compose.waitUntil(15_000) {
                compose.onAllNodesWithTag(coverTag, useUnmergedTree = true).fetchSemanticsNodes().isEmpty()
            }
            compose.onNodeWithText("PDF", useUnmergedTree = true).assertIsDisplayed()
            org.junit.Assert.assertEquals("Isi asli tetap ada.", library.document(book.id).sections.single().text)
        } finally {
            image.delete()
            library.delete(book.id)
            library.deletePermanently(book.id)
        }
    }

    @Test fun guestStartsWithoutGoogleAndSignInIsOptionalInProfile() {
        compose.onNodeWithText("Beranda").assertIsDisplayed()
        compose.onNodeWithContentDescription("Buka profil").performClick()
        compose.onNodeWithText("Akun tamu").assertIsDisplayed()
        compose.onNodeWithText("Akun").performClick()
        compose.onNodeWithText("Masuk dengan Google").assertIsDisplayed()
        compose.onNodeWithContentDescription("Kembali").performClick()
        compose.onNodeWithText("Penyimpanan & Data").performClick()
        compose.onNodeWithText("Penyimpanan lokal").assertIsDisplayed()
    }

    @Test fun guestAccountMenuIsAboveStatisticsAndCloudIsNotMandatory() {
        compose.onNodeWithContentDescription("Buka profil").performClick()
        compose.onNodeWithText("Akun").assertIsDisplayed()
        compose.onNodeWithText("Statistik").assertIsDisplayed()
        compose.onNodeWithText("Akun").performClick()
        compose.onNodeWithText("Akun tamu").assertIsDisplayed()
        compose.onNodeWithText("Masuk dengan Google").assertIsDisplayed()
        compose.onNodeWithText("Penyimpanan Google Drive").assertIsDisplayed()
        compose.onNodeWithContentDescription("Kembali").performClick()
        compose.onNodeWithText("Statistik").assertIsDisplayed()
    }

    @Test fun onlineCatalogIsRemovedButLocalLibraryAndImportRemain() {
        compose.onNodeWithText("Beranda").assertIsDisplayed()
        compose.onNodeWithText("Buku").assertDoesNotExist()
        compose.onNodeWithContentDescription("Tambahkan bacaan").assertIsDisplayed()
        compose.onNodeWithText("Perpustakaan").performClick()
        compose.onNodeWithTag("library-document-list").assertIsDisplayed()
        compose.onNodeWithText("Beranda").performClick()
        compose.onNodeWithContentDescription("Buka profil").performClick()
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Penyimpanan & Data"))
        compose.onNodeWithText("Pustaka Suara").assertIsDisplayed()
        compose.onNodeWithText("Penyimpanan & Data").assertIsDisplayed()
        compose.onNodeWithText("Sumber buku").assertDoesNotExist()
    }

    @Test fun storageDashboardExplainsLocalStorage() {
        compose.onNodeWithContentDescription("Buka profil").performClick()
        compose.onNodeWithText("Penyimpanan & Data").performClick()
        compose.onNodeWithText("Penyimpanan lokal").assertIsDisplayed()
        compose.onNodeWithText("File bacaan").assertIsDisplayed()
        compose.onNodeWithText("Database & progres").assertIsDisplayed()
    }
    @Test fun signedInProfileSurvivesDriveAuthorizationLoss() {
        val context = compose.activity
        val photo = "https://example.invalid/avatar"
        try {
            compose.runOnIdle {
                TuturiumCloud.signIn(context, "example@example.invalid", "Pembaca", photo)
                TuturiumCloud.driveFailure("Google Drive memerlukan izin.")
                TuturiumCloud.signIn(context, "example@example.invalid", null, null)
                TuturiumCloud.driveFailure("Google Drive memerlukan izin.")
            }
            org.junit.Assert.assertEquals(photo, TuturiumCloud.state.value.photoUrl)
            compose.onNodeWithContentDescription("Buka profil").performClick()
            compose.onNodeWithText("Pembaca").assertIsDisplayed()
            compose.onNodeWithContentDescription("Foto profil Google").assertIsDisplayed()
            compose.onNodeWithText("Akun").performClick()
            compose.onNodeWithText("Gagal").assertIsDisplayed()
            compose.onNodeWithText("Hubungkan Google Drive").assertDoesNotExist()
            compose.onNodeWithText("Penyimpanan Google Drive").performClick()
            compose.onNodeWithText("Google Drive memerlukan izin.", substring = true).assertIsDisplayed()
            compose.onNodeWithText("Coba lagi").assertIsDisplayed()
        } finally {
            kotlinx.coroutines.runBlocking { TuturiumCloud.disconnect(context) }
        }
    }
}
