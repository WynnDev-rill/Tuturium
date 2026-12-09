package id.tuturium.app

import org.junit.Assert.*
import org.junit.Test

class TranslationRunwayTest {
    @Test fun fasterPlaybackRaisesTheBoundedReserve() {
        assertEquals(2, translationLookaheadPages(1f))
        assertEquals(3, translationLookaheadPages(2f))
        assertEquals(4, translationLookaheadPages(3f))
        assertEquals(4, translationLookaheadPages(4f))
    }

    @Test fun diskCacheWithoutTimingsStillWarmsOnePage() {
        assertTrue(shouldPrefetchTranslation(20_000.0, null, 800, 1))
        assertFalse(shouldPrefetchTranslation(20_000.0, null, 800, 2))
    }

    @Test fun slowInferenceStartsSoonerAndReserveHasAnUpperBound() {
        assertFalse(shouldPrefetchTranslation(20_000.0, 5.0, 800, 1))
        assertTrue(shouldPrefetchTranslation(20_000.0, 25.0, 800, 1))
        assertFalse(shouldPrefetchTranslation(121_000.0, 100.0, 2500, 1))
    }
}
