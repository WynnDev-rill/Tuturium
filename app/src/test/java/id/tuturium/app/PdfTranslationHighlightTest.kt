package id.tuturium.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PdfTranslationHighlightTest {
    @Test fun spokenOffsetsMoveThroughOriginalWordBoxes() {
        val starts = pdfTranslatedWordStarts("Satu, dua tiga.")
        assertEquals(listOf(0, 6, 10), starts)
        assertEquals(listOf(0, 2, 2, 4), listOf(0, 6, 8, 10).map { pdfTranslatedWordIndex(starts, it, 5) })
        assertEquals(listOf(0, 1, 1), starts.map { pdfTranslatedWordIndex(starts, it, 2) })
    }

    @Test fun impossibleMappingDoesNotInventAWordBox() {
        assertNull(pdfTranslatedWordIndex(pdfTranslatedWordStarts("…"), 0, 10))
        assertNull(pdfTranslatedWordIndex(listOf(0), 0, 0))
        assertEquals(0, pdfTranslatedWordIndex(listOf(0), 0, 5))
    }
}
