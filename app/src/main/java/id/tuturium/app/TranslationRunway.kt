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
