package id.tuturium.app

import android.view.KeyEvent
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPage
import com.tom_roush.pdfbox.pdmodel.PDPageContentStream
import com.tom_roush.pdfbox.pdmodel.font.PDType1Font
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TranslationReaderTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test fun translationMenuPrecedesBookmarkAndSharesPhysicalPageWithText() {
        val context = compose.activity
        val library = Library.get(context)
        val translator = Translation.get(context)
        val sentence = "Perpustakaan menyimpan semua buku yang dapat dibaca setiap hari."
        val second = "Halaman terakhir menerangkan cara menyimpan dan menemukan dokumen."
        val document = ReadingDocument(listOf(
            Section("Halaman 1", sentence), Section("Halaman 2", second)
        ))
        val book = library.add("Uji PDF terjemahan", "PDF", document)
        val file = File.createTempFile("translation-test-", ".pdf", context.cacheDir)
        try {
            PDFBoxResourceLoader.init(context)
            PDDocument().use { pdf ->
                for (line in listOf(sentence, second)) {
                    val page = PDPage().also(pdf::addPage)
                    PDPageContentStream(pdf, page).use {
                        it.beginText()
                        it.setFont(PDType1Font.HELVETICA, 12f)
                        it.newLineAtOffset(35f, 700f)
                        it.showText(line)
                        it.endText()
                    }
                }
                pdf.save(file)
            }
            library.saveOriginalPdf(book.id, file)
            library.position(book.id, 1)
            compose.onNodeWithText("Perpustakaan").performClick()
            waitForText(book.title)
            compose.onNodeWithText(book.title).performClick()
            compose.onNodeWithTag("reader-translation-toggle").performTouchInput { longClick() }
            compose.onNodeWithText("Model Offline Terjemahan").performScrollTo().assertIsDisplayed()
            compose.runOnIdle { assertTrue(!translator.read(book.id).enabled) }
            InstrumentationRegistry.getInstrumentation().sendKeyDownUpSync(KeyEvent.KEYCODE_BACK)
            compose.onNodeWithContentDescription("Aktifkan terjemahan").performClick()
            compose.onNodeWithText("Bahasa sumber").assertIsDisplayed()
            assertTrue(compose.onAllNodesWithText("Deteksi otomatis").fetchSemanticsNodes().isEmpty())
            compose.runOnIdle { assertTrue(!translator.read(book.id).enabled) }
            val firstSource = translator.languages.keys.sortedBy(translator::name).first()
            compose.onNodeWithText(translator.name(firstSource)).performClick()
            compose.runOnIdle { assertEquals(firstSource, translator.read(book.id).sourceOverride) }
            compose.runOnIdle { assertTrue(translator.read(book.id).enabled) }
            compose.onNodeWithContentDescription("Nonaktifkan terjemahan").performClick()
            compose.runOnIdle {
                assertTrue(!translator.read(book.id).enabled)
                translator.write(book.id, TranslationSettings(sourceOverride = "id"))
            }
            compose.onNodeWithContentDescription("Opsi pembaca").performClick()
            val translation = compose.onNodeWithText("Terjemahan")
            val bookmark = compose.onNodeWithText("Buat bookmark")
            translation.assertIsDisplayed()
            assertTrue(translation.fetchSemanticsNode().boundsInWindow.top <
                bookmark.fetchSemanticsNode().boundsInWindow.top)
            translation.performClick()
            compose.onNodeWithText("Unduh model").performScrollTo().assertIsDisplayed()
            compose.onNodeWithText("Model Offline Terjemahan").performScrollTo().assertIsDisplayed()
            compose.onNodeWithContentDescription("Aktifkan terjemahan dokumen").performScrollTo().performClick()
            InstrumentationRegistry.getInstrumentation().sendKeyDownUpSync(KeyEvent.KEYCODE_BACK)
            compose.onNodeWithContentDescription("Nonaktifkan terjemahan").assertIsDisplayed()
            compose.waitUntil(30_000) {
                compose.onAllNodesWithContentDescription("Halaman PDF 2").fetchSemanticsNodes().isNotEmpty()
            }
            compose.onNodeWithContentDescription("Halaman PDF 2").assertIsDisplayed()
            compose.onNodeWithText(second).assertDoesNotExist()
            compose.onNodeWithText("Teks").performClick()
            waitForText("Terjemahan · Halaman 2")
            compose.onNodeWithText(second).assertIsDisplayed()
            compose.onNodeWithText("PDF").performClick()
            compose.onNodeWithContentDescription("Dokumen PDF").assertIsDisplayed()
            compose.onNodeWithText(second).assertDoesNotExist()
            assertEquals(1, library.book(book.id)?.position)
            assertNull(translator.model.state.value.digest)
        } finally {
            compose.runOnIdle { translator.write(book.id, TranslationSettings()) }
            library.delete(book.id)
            library.deletePermanently(book.id)
            file.delete()
        }
    }

    @Test fun changingEitherLanguageRequestsOnlyMlKitPacks() {
        val translator = Translation.get(compose.activity)
        val id = "automatic-language-packs-test"
        compose.runOnIdle {
            val modelBefore = translator.model.state.value
            try {
                val initial = TranslationSettings(target = "fr", sourceOverride = "fr")
                translator.write(id, initial)
                assertNull(translator.languagePackDownloads.value["fr" to "fr"])

                val newTarget = initial.copy(target = "de")
                translator.write(id, newTarget)
                assertTrue(("fr" to "de") in translator.languagePackDownloads.value)

                translator.write(id, newTarget.copy(sourceOverride = "es"))
                assertTrue(("es" to "de") in translator.languagePackDownloads.value)
                assertEquals(modelBefore, translator.model.state.value)
            } finally {
                translator.write(id, TranslationSettings())
            }
        }
    }

    @Test fun manualSourceAndNativeAbiLoadWithoutModelDownload() = runBlocking {
        val context = compose.activity
        val translator = Translation.get(context)
        val text = "Throughout the winter they returned to the library. Every morning the teacher " +
            "opened the front door and invited the children inside to discover another story."
        val doc = ReadingDocument(listOf(Section("One", text)))
        val pages = TranslationPages(doc)
        val request = TranslationRequest("manual-source-test", 1, 0,
            TranslationSettings(enabled = true, target = "id", sourceOverride = "en"), ListeningOptions(), 0)
        val unavailable = runCatching { translator.observePage(request, doc, pages, retry = false, onUpdate = {}) }.exceptionOrNull()
        assertTrue(unavailable is TranslationUnavailable)
        assertTrue(unavailable?.message.orEmpty().contains("Unduh Model Offline Terjemahan"))
        val missingSource = runCatching {
            translator.observePage(request.copy(settings = request.settings.copy(sourceOverride = null)),
                doc, pages, retry = false, onUpdate = {})
        }.exceptionOrNull()
        assertEquals("Pilih bahasa sumber.", missingSource?.message)
        val before = NativeTranslation.epoch()
        NativeTranslation.cancel()
        assertTrue(NativeTranslation.epoch() > before)
    }

    private fun waitForText(value: String) {
        compose.waitUntil(30_000) { compose.onAllNodesWithText(value).fetchSemanticsNodes().isNotEmpty() }
    }
}
