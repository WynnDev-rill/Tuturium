package id.tuturium.app

/** Cap speculative pages and scale the reserve with the actual playback speed. */
internal fun translationLookaheadPages(speed: Float): Int = when {
    speed >= 2.75f -> 4
    speed >= 1.75f -> 3
    else -> 2
}

internal fun shouldPrefetchTranslation(
    readyAudioMs: Double, inferenceMsPerChar: Double?, sourceChars: Int, ahead: Int
): Boolean {
    // A disk cache hit at startup doesn't provide a throughput sample.
    val estimate = inferenceMsPerChar ?: return ahead == 1
    val targetMs = (2.5 * sourceChars * estimate).coerceIn(12_000.0, 120_000.0)
    return readyAudioMs < targetMs
}

/** Thresholds are in wall-clock listening time, including at playback rates above 1x. */
internal class TranslatedAudioReserve {
    private var preparationMs = 0.0

    fun prepared(elapsedMs: Long) {
        preparationMs = if (preparationMs == 0.0) elapsedMs.toDouble()
            else preparationMs * .75 + elapsedMs * .25
    }

    fun startMs(): Long = (preparationMs * 1.5).toLong().coerceIn(12_000, 40_000)

    fun refillMs(): Long = (preparationMs * 2.5).toLong().coerceIn(22_000, 65_000)
}
