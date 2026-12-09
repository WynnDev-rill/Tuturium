package id.tuturium.app

import id.tuturium.app.TranslationEngine.AUTO
import id.tuturium.app.TranslationEngine.CPU
import id.tuturium.app.TranslationEngine.GPU
import id.tuturium.app.TranslationEngine.NPU
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TranslationEngineTest {
    @Test fun onlyAutomaticModeTriesTheOtherAcceleratorBeforeCpu() {
        assertEquals(listOf(GPU, NPU, CPU), AUTO.candidates())
        assertEquals(listOf(GPU, CPU), GPU.candidates())
        assertEquals(listOf(NPU, CPU), NPU.candidates())
        assertEquals(listOf(CPU), CPU.candidates())
    }

    @Test fun reportedTokenRateUsesDecodeTimeOnly() {
        val status = TranslationEngineStatus(TranslationEngine.NPU, 5_000, null, null)
        assertNull(status.tokensPerSecond)
        assertEquals(40.0, status.copy(prefillMs = 120, decodeMs = 500, generatedTokens = 20)
            .tokensPerSecond!!, .001)
    }
}
