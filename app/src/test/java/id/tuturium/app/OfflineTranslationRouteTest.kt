package id.tuturium.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OfflineTranslationRouteTest {
    @Test fun warmPagesAssignMoreNewTextToMlKitWithoutReassigningCache() {
        val text = "First sentence. Second sentence."
        val page = listOf(null, text, text, text, text, text, "123")
        val cool = planOfflineTranslation(page, false, true, true, -1, mlKitMinimumPercent(0))
        val hot = planOfflineTranslation(page, false, true, true, -1, mlKitMinimumPercent(3))
        assertEquals(1, cool.count { it == OfflineTranslationRoute.ML_KIT })
        assertEquals(2, hot.count { it == OfflineTranslationRoute.ML_KIT })
        assertEquals(null, hot.first())
        assertEquals(OfflineTranslationRoute.ORIGINAL, hot.last())
        assertEquals(25, mlKitMinimumPercent(1))
        assertEquals(30, mlKitMinimumPercent(2))
    }

    @Test fun quotaCountsCharactersInsteadOfBlocks() {
        val long = "A long paragraph. ".repeat(8)
        val short = "One. Two."
        val texts = listOf(long, long, short, short, short)
        val routes = planOfflineTranslation(texts, false, true, true, -1, 20)
        val translated = texts.indices.filter { routes[it] == OfflineTranslationRoute.ML_KIT }
            .sumOf { index -> texts[index].count { !it.isWhitespace() } }
        assertTrue(translated * 100 >= texts.sumOf { text -> text.count { !it.isWhitespace() } } * 20)
        assertEquals(1, routes.count { it == OfflineTranslationRoute.GEMMA })
    }

    @Test fun quotaNeverUsesMlKitWithoutLanguagePacks() {
        val routes = planOfflineTranslation(listOf("One.", "Two."), false, true, false, 0, 40)
        assertEquals(listOf(OfflineTranslationRoute.GEMMA, OfflineTranslationRoute.GEMMA), routes)
    }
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
