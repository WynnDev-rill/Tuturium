package id.tuturium.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GgufProfileTest {
    @Test fun recognizeModelFamiliesFromMetadata() {
        assertEquals(GgufProfile.TRANSLATEGEMMA, translationProfile("gemma3", "TranslateGemma 4B", false))
        assertEquals(GgufProfile.HUNYUAN, translationProfile("hunyuan-dense", "HY-MT1.5-1.8B", true))
        assertEquals(GgufProfile.INSTRUCT, translationProfile("nemotron_h", "NVIDIA Nemotron Nano", true))
        assertEquals(GgufProfile.INSTRUCT, translationProfile("qwen3", "Qwen3 Instruct", true))
    }

    @Test fun rejectUnknownArchitecturesAndUnsupportedTemplates() {
        assertNull(translationProfile("whisper", "Nemotron Instruct", true))
        assertNull(translationProfile("nemotron_h", "Nemotron Nano", false))
        assertNull(translationProfile("gemma3", "Gemma 3 Base", true))
        assertNull(translationProfile("hunyuan-dense", "HY-MT1.5", false))
    }
}
