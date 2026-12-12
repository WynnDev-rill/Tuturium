package id.tuturium.app

import org.junit.Assert.assertEquals
import org.junit.Test

class VoiceQualityTest {
    @Test fun presetsAndThermalLimits() {
        assertEquals(listOf(5, 6, 8, 10), VoiceQuality.entries.drop(1).map { it.choose(5, 0) })
        for (steps in listOf(5, 6, 8)) assertEquals(steps, VoiceQuality.AUTO.choose(steps, 0))
        assertEquals(6, VoiceQuality.ULTRA.choose(8, 2))
        assertEquals(5, VoiceQuality.HIGH.choose(8, 3))
        assertEquals(5, VoiceQuality.LOW.choose(6, 2))
    }
}
