package id.tuturium.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TranslationDownloadProtocolTest {
    @Test fun resumeRangeMustBeginAtSavedOffsetAndEndAtExactModelSize() {
        val total = TRANSLATION_MODEL_BYTES
        assertTrue(modelContentRangeMatches("bytes 120-${total - 1}/$total", 120, total))
        assertFalse(modelContentRangeMatches("bytes 119-${total - 1}/$total", 120, total))
        assertFalse(modelContentRangeMatches("bytes 120-${total - 2}/$total", 120, total))
        assertFalse(modelContentRangeMatches("bytes 120-${total - 1}/*", 120, total))
        assertFalse(modelContentRangeMatches("bytes 120-99/100", 120, 100))
        assertFalse(modelContentRangeMatches(null, 120, total))
    }

    @Test fun ifRangeOnlyUsesStrongEtags() {
        assertTrue(strongModelEtag("\"abcdef\""))
        assertFalse(strongModelEtag("W/\"abcdef\""))
        assertFalse(strongModelEtag("abcdef"))
        assertFalse(strongModelEtag("\"bad\r\ntag\""))
    }

    @Test fun percentUsesLongForModelLargerThanTwoGiB() {
        assertEquals(0, modelDownloadPercent(-15))
        assertEquals(50, modelDownloadPercent(TRANSLATION_MODEL_BYTES / 2))
        assertEquals(99, modelDownloadPercent(TRANSLATION_MODEL_BYTES - 1))
        assertEquals(100, modelDownloadPercent(Long.MAX_VALUE))
    }
}
