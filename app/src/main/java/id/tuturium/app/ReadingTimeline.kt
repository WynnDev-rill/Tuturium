package id.tuturium.app

import kotlin.math.ceil

internal const val INITIAL_MILLIS_PER_WORD = 400.0

/** Document position uses source words. Time uses only the words sent to the engine. */
internal class ReadingTimeline(document: ReadingDocument, options: ListeningOptions, checkActive: () -> Unit = {}) {
    private val sourceEnds = Array(document.passes.size) { index ->
        if (index % 256 == 0) checkActive()
        documentWordEnds(document.passes[index].text)
    }
    private val spokenEnds = sourceEnds.copyOf()
    private val sourceWords = IntArray(sourceEnds.size + 1)
    private val spokenWords = IntArray(sourceEnds.size + 1)
    private val extraPauses = LongArray(sourceEnds.size + 1)

    init {
        val pipeline = NarrationPipeline(document, options)
        document.passes.indices.forEach { index ->
            if (index % 64 == 0) checkActive()
            val speech = pipeline.prepare(index)
            if (speech.text !== document.passes[index].text || options.skipEnabled ||
                document.narrationLayout !== PdfNarrationPlan.EMPTY) {
                spokenEnds[index] = documentWordEnds(speech.text).apply {
                    for (word in indices) this[word] = speech.ends[this[word] - 1] + 1
                }
                if (spokenEnds[index].contentEquals(sourceEnds[index])) spokenEnds[index] = sourceEnds[index]
            }
            sourceWords[index + 1] = sourceWords[index] + sourceEnds[index].size
            spokenWords[index + 1] = spokenWords[index] + spokenEnds[index].size
            extraPauses[index + 1] = extraPauses[index] +
                if (spokenEnds[index].isNotEmpty() &&
                    (options.sentencePauseMs > 0 || options.paragraphPauseMs > 0)) {
                    document.pauseAfter(index, options).extraMs
                } else 0
        }
    }

    // The arrays encode positions per word, without retaining the document's text in the cache.
    val sizeBytes: Int get() = 1 + sourceWords.last() * 4 +
        spokenWords.last() * 4 + (sourceWords.size * 48)

    fun position(index: Int, offset: Int): ReadingPosition {
        val pass = index.coerceIn(0, sourceEnds.size)
        val read = sourceWords[pass] + (sourceEnds.getOrNull(pass)?.wordsBefore(offset) ?: 0)
        val spoken = spokenWords[pass] + (spokenEnds.getOrNull(pass)?.wordsBefore(offset) ?: 0)
        if (pass == sourceEnds.size && pass > 0) return ReadingPosition(1f, 0, 0, spokenWords.last(), extraPauses.last())
        val progress = (read.toFloat() / sourceWords.last().coerceAtLeast(1)).coerceAtMost(0.999999f)
        return ReadingPosition(progress, spokenWords.last() - spoken, extraPauses.last() - extraPauses[pass],
            spokenWords.last(), extraPauses.last())
    }

    private fun IntArray.wordsBefore(offset: Int): Int {
        // Several mapped words can end at the same source character.
        var low = 0
        var high = size
        while (low < high) {
            val middle = (low + high) ushr 1
            if (this[middle] <= offset) low = middle + 1 else high = middle
        }
        return low
    }
}

internal data class ReadingPosition(
    val fraction: Float,
    val remainingWords: Int,
    val remainingPauseMs: Long = 0,
    val totalWords: Int = remainingWords,
    val totalPauseMs: Long = remainingPauseMs
) {
    val percent: Int get() = (fraction * 100).toInt().coerceIn(0, 100)

    fun remainingSeconds(millisPerWord: Double, speed: Float): Int =
        ceil((remainingWords * millisPerWord + remainingPauseMs) /
            (1_000.0 * speed.coerceIn(PLAYBACK_SPEED_RANGE))).toInt()

    fun totalSeconds(millisPerWord: Double, speed: Float): Int =
        ceil((totalWords * millisPerWord + totalPauseMs) /
            (1_000.0 * speed.coerceIn(PLAYBACK_SPEED_RANGE))).toInt()

    fun remainingMinutes(millisPerWord: Double, speed: Float): Int =
        ceil(remainingSeconds(millisPerWord, speed) / 60.0).toInt()
}

/** Strip fields that have no effect on the document's narration plan. */
internal fun ListeningOptions.timelineOptions(): ListeningOptions = copy(
    autoplay = false, hideAutoplay = false, autoScroll = true, matchLanguage = true,
    mixWithMusic = false, autoRamp = false
)
