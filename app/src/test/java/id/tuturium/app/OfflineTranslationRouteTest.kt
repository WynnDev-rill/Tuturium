package id.tuturium.app

import org.junit.Assert.assertEquals
import org.junit.Test

class OfflineTranslationRouteTest {
    @Test fun simpleBlocksUseMlKitAndContextualBlocksUseGemma() {
        assertEquals(OfflineTranslationRoute.ML_KIT, route("The door was open."))
        assertEquals(OfflineTranslationRoute.GEMMA, route("He waited. Then someone knocked."))
        assertEquals(OfflineTranslationRoute.GEMMA, route("“It is complicated,” she said."))
    }

    @Test fun lowAudioCanAssignAContextualBlockToMlKitOnce() {
        val text = "She left. Nobody knew why."
        assertEquals(OfflineTranslationRoute.ML_KIT, route(text, urgent = true))
        assertEquals(OfflineTranslationRoute.GEMMA, route(text, urgent = true, mlKit = false))
    }

    @Test fun engineAvailabilityAndUntranslatedTextAreHandled() {
        assertEquals(OfflineTranslationRoute.ML_KIT, route("First sentence. Second sentence.", gemma = false))
        assertEquals(OfflineTranslationRoute.MISSING, route("The door was open.", gemma = false, mlKit = false))
        assertEquals(OfflineTranslationRoute.ORIGINAL, route("123.", gemma = false, mlKit = false))
        assertEquals(OfflineTranslationRoute.ORIGINAL,
            offlineTranslationRoute("The door was open.", true, false, false, false))
    }

    private fun route(text: String, urgent: Boolean = false, gemma: Boolean = true, mlKit: Boolean = true) =
        offlineTranslationRoute(text, false, gemma, mlKit, urgent)
}
