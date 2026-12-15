package id.tuturium.app

import org.junit.Assert.*
import org.junit.Test

class LargeBookTest {
    @Test fun sharedSnapshotsPreservePositionsAcross6500Pages() {
        val text = "Satu dua tiga empat lima. ".repeat(10)
        val book = ReadingDocument(List(6500) { Section("Halaman ${it + 1}", text) })
        book.hasPdfTextGeometry = true
        val second = ReadingDocument(book.textIndex).apply { hasPdfTextGeometry = true; layoutPending = true }
        assertSame(book.passes, second.passes)
        assertSame(book.readerLayout, second.readerLayout)
        assertFalse(book.layoutPending)
        val times = ReadingTimeline(book, ListeningOptions())
        for (page in listOf(0, 63, 64, 3250, 6499)) {
            val pass = book.readerLayout.firstPassByPdfPage.getValue(page)
            assertEquals(page, second.pdfPageForPass(pass))
            assertEquals((6500 - page) * 50, times.position(pass, 0).remainingWords)
        }
        assertEquals(100, times.position(book.passes.size, 0).percent)
    }
}
