package id.tuturium.app

import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class LongPdfImportTest {
    @Test fun importsPdfBeyondPreviousPageLimit() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val directory = File(context.cacheDir, "shared").apply { mkdirs() }
        val file = File.createTempFile("long-document-", ".pdf", directory)
        val library = Library.get(context)
        var imported: Book? = null
        try {
            val pdf = PdfDocument()
            try {
                val paint = Paint().apply { textSize = 16f }
                repeat(6101) { index ->
                    val page = pdf.startPage(PdfDocument.PageInfo.Builder(300, 100, index + 1).create())
                    page.canvas.drawText("Halaman ${index + 1} berisi teks.", 10f, 30f, paint)
                    pdf.finishPage(page)
                }
                file.outputStream().use(pdf::writeTo)
            } finally { pdf.close() }
            val uri = FileProvider.getUriForFile(context, context.packageName + ".updates", file)
            val book = DocumentImporter(context).import(uri) {}
            imported = book
            val result = library.document(book.id)
            assertEquals(6101, result.sections.size)
            assertTrue(result.sections.first().text.contains("Halaman 1"))
            assertTrue(result.sections.last().text.contains("6101"))
            result.hasPdfTextGeometry = true
            val layout = result.readerLayout
            val timeline = ReadingTimeline(result, ListeningOptions())
            val viewer = PdfPageSession(file)
            try {
                assertEquals(6101, viewer.pageCount())
                for (page in (0..17) + listOf(3050, 6100, 0)) {
                    val pass = layout.firstPassByPdfPage.getValue(page)
                    assertTrue(timeline.position(pass, 0).remainingWords > 0)
                    assertTrue(viewer.render(page, 600).width > 0)
                    val hits = viewer.text.words(context, page, layout.pdfWords.getValue(page))
                    assertTrue("Page $page", hits.any { it.text == (page + 1).toString() && it.selection != null })
                }
            } finally { viewer.close() }
        } finally {
            imported?.let { library.delete(it.id); library.deletePermanently(it.id) }
            file.delete()
        }
        Unit
    }
}
