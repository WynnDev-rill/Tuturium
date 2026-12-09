package id.tuturium.app

import kotlin.math.abs
import kotlin.math.roundToInt

private val audibleWord = Regex("""[\p{L}\p{N}\p{M}]+(?:[-'’][\p{L}\p{N}\p{M}]+)*""")

/**
 * Supertonic produces PCM, not word timestamps. Estimate word starts inside the
 * actual voiced interval and prefer a nearby low-energy boundary. This never
 * splits inference into separate words or alters the audio.
 */
internal fun offlineWordCues(
    text: String, range: IntRange, samples: FloatArray, voiced: IntRange, rate: Int, clipStartMs: Long,
): List<AudioCue> {
    val raw = text.substring(range)
    val tokens = audibleWord.findAll(raw).toList()
    if (tokens.isEmpty() || voiced.isEmpty() || rate <= 0) return listOf(AudioCue(clipStartMs, range))
    fun wordRange(token: MatchResult) =
        (range.first + token.range.first)..(range.first + token.range.last)
    if (tokens.size == 1) return listOf(AudioCue(clipStartMs, wordRange(tokens.single())))
    val weights = tokens.mapIndexed { index, word ->
        val letters = word.value.lowercase(java.util.Locale.ROOT)
        val vowelCount = letters.count { it in "aiueoáàéèêíóú" }
        val following = tokens.getOrNull(index + 1)?.let { raw.substring(word.range.last + 1, it.range.first) }
        0.65f + (vowelCount * .66f).coerceAtLeast(.56f) + (letters.length * .10f) +
            if (following.orEmpty().any { it in ",;:—" }) .75f else 0f
    }
    val weightTotal = weights.sum()
    val count = voiced.count()
    val frameStep = (rate / 100).coerceAtLeast(1)
    val envelope = FloatArray((count + frameStep - 1) / frameStep) { i ->
        val from = voiced.first + i * frameStep
        val end = minOf(voiced.last + 1, from + frameStep)
        var square = 0f
        for (sampleIndex in from until end) {
            val sample = samples[sampleIndex]
            square += sample * sample
        }
        square / (end - from).coerceAtLeast(1)
    }
    val typical = envelope.average().toFloat().coerceAtLeast(.000001f)
    var accumulated = 0f
    var previousMs = clipStartMs
    val endMs = clipStartMs + (count - 1) * 1000L / rate
    return tokens.mapIndexed { index, token ->
        val expected = (accumulated / weightTotal * count / frameStep).roundToInt()
            .coerceIn(0, envelope.lastIndex)
        val previousWeight = weights.getOrElse(index - 1) { 0f }
        val search = (minOf(previousWeight, weights[index]) / weightTotal * envelope.size * .27f)
            .roundToInt().coerceIn(0, 6)
        val boundary = if (index == 0 || search == 0) expected else {
            ((expected - search).coerceAtLeast(0)..(expected + search).coerceAtMost(envelope.lastIndex))
                .minByOrNull { envelope[it] / typical + abs(it - expected) * .11f } ?: expected
        }
        val desiredMs = clipStartMs + boundary * frameStep * 1000L / rate
        // Keep anchors monotonic and leave time for the remaining tokens.
        val available = (endMs - previousMs).coerceAtLeast(0L)
        val stepMs = if (index == 0) 0L else minOf(20L, available / (tokens.size - index))
        val latest = (endMs - (tokens.lastIndex - index) * stepMs).coerceAtLeast(previousMs)
        val start = if (index == 0) clipStartMs else desiredMs.coerceIn(
            (previousMs + stepMs).coerceAtMost(latest), latest)
        accumulated += weights[index]
        previousMs = start
        AudioCue(start, wordRange(token))
    }
}

internal fun List<AudioCue>.indexAt(positionMs: Long): Int {
    var first = 0
    var last = size
    while (first < last) {
        val mid = (first + last) ushr 1
        if (this[mid].startMs <= positionMs) first = mid + 1 else last = mid
    }
    return first - 1
}
