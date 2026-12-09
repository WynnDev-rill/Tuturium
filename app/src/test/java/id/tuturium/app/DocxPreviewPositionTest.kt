package id.tuturium.app

import org.junit.Assert.assertEquals
import org.junit.Test

class DocxPreviewPositionTest {
    @Test fun theSameSpeechPassCanContinueOnTheNextPage() {
        val pages = listOf(
            DocxPageIndex(WordSelection(0, 0), 0),
            DocxPageIndex(WordSelection(12, 168), 512),
            DocxPageIndex(WordSelection(12, 790), 1024),
            DocxPageIndex(WordSelection(25, 0), 2048)
        )
        assertEquals(0, docxPageForPosition(pages, 12, 167))
        assertEquals(1, docxPageForPosition(pages, 12, 168))
        assertEquals(1, docxPageForPosition(pages, 12, 789))
        assertEquals(2, docxPageForPosition(pages, 12, 790))
        assertEquals(2, docxPageForPosition(pages, 24, 20))
        assertEquals(3, docxPageForPosition(pages, 25, 0))
    }
}
