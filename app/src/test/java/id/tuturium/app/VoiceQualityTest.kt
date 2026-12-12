package id.tuturium.app

import org.junit.Assert.*
import org.junit.Test

class VoiceQualityTest {
    @Test fun presetsAndThermalLimits() {
        assertEquals(listOf(7, 10, 14, 18, 22), VoiceQuality.entries.drop(1).map { it.choose(7, 0) })
        assertEquals(10, VoiceQuality.ULTRA.choose(22, 2))
        assertEquals(7, VoiceQuality.HIGH.choose(14, 3))
        assertEquals(7, VoiceQuality.LOW.choose(7, 2))
    }

    @Test fun adaptsToChangingConditionsWithoutRestart() {
        val mode = AdaptiveVoice()
        fun next(cost: Float = .12f, rate: Float = 2.1f, heat: Int = 0) =
            mode.select(cost, rate, 90000, false, heat)
        assertEquals(listOf(10, 14, 18, 22), List(4) { next() })
        assertTrue(next(rate = 4f) < 22)
        assertEquals(7, next(cost = .7f))
        repeat(4) { next() }
        assertEquals(10, next(heat = 2))
        assertEquals(7, next(heat = 3))
        assertEquals(10, mode.select(.12f, 2.1f, 1000, true, 0))
    }

    @Test fun samplesAtDifferentStepsShareOneMovingEstimate() {
        val cost = updatedCost(0f, 10, 10000, 2000)
        assertEquals(cost, updatedCost(cost, 22, 10000, 3895), .001f)
        val slower = updatedCost(cost, 7, 10000, 4500)
        assertTrue(slower > cost)
        assertTrue(updatedCost(slower, 14, 10000, 1000) < slower)
    }
}
