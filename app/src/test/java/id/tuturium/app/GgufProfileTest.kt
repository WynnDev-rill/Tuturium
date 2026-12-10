package id.tuturium.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GgufProfileTest {
    @Test fun officialVoxFileBypassesTheGeneralGgufParser() {
        for (useVoxButton in listOf(false, true)) {
            assertEquals(GgufProfile.VOXNEXUS, localGgufProfile(true, useVoxButton) {
                error("The verified VoxNexus file reached the general parser")
            })
        }
    }

    @Test(expected = TranslationUnavailable::class)
    fun incorrectFileInVoxPickerIsRejectedBeforeTheGeneralParser() {
        localGgufProfile(false, true) { error("The VoxNexus picker reached the general parser") }
    }

    @Test fun recognizeModelFamiliesFromMetadata() {
        assertEquals(GgufProfile.TRANSLATEGEMMA, translationProfile("gemma3", "TranslateGemma 4B", false))
        assertEquals(GgufProfile.HUNYUAN, translationProfile("hunyuan-dense", "HY-MT1.5-1.8B", true))
        assertEquals(GgufProfile.INSTRUCT, translationProfile("nemotron_h", "NVIDIA Nemotron Nano", true))
        assertEquals(GgufProfile.INSTRUCT, translationProfile("qwen3", "Qwen3 Instruct", true))
        assertEquals(GgufProfile.VOXNEXUS, translationProfile("t5gemma2", "VoxNexus-MT-0.6B", false))
        assertNull(translationProfile("t5gemma2", "T5Gemma 2 Base", false))
    }

    @Test fun rejectUnknownArchitecturesAndUnsupportedTemplates() {
        assertNull(translationProfile("whisper", "Nemotron Instruct", true))
        assertNull(translationProfile("nemotron_h", "Nemotron Nano", false))
        assertNull(translationProfile("gemma3", "Gemma 3 Base", true))
        assertNull(translationProfile("hunyuan-dense", "HY-MT1.5", false))
    }
}
