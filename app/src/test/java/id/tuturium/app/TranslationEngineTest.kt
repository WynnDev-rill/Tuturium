package id.tuturium.app

import org.junit.Assert.assertEquals
import org.junit.Test

class TranslationEngineTest {
    @Test fun automaticLoadingStartsWithNpuThenTriesCpuAndGpu() {
        assertEquals(listOf(TranslationEngine.NPU, TranslationEngine.CPU, TranslationEngine.GPU),
            TranslationEngine.loadOrder)
    }

    @Test fun failedInferenceContinuesOnlyWithLaterEngines() {
        assertEquals(listOf(TranslationEngine.CPU, TranslationEngine.GPU), TranslationEngine.NPU.nextCandidates())
        assertEquals(listOf(TranslationEngine.GPU), TranslationEngine.CPU.nextCandidates())
        assertEquals(emptyList<TranslationEngine>(), TranslationEngine.GPU.nextCandidates())
    }
}
