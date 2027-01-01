package id.tuturium.app

import java.io.File
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlinx.coroutines.runBlocking

private const val RATE = LibraNative.SAMPLE_RATE

internal fun libraThreadCount(available: Int, thermal: Int = 0, saving: Boolean = false): Int {
    // Reserve efficiency cores for the player and UI. Pick a new budget at session boundaries.
    val budget = when {
        thermal >= 3 -> 2
        saving || thermal >= 2 -> 3
        thermal == 1 -> 4
        else -> 5
    }
    return available.coerceIn(1, budget)
}

internal fun libraRanges(text: String): List<IntRange> {
    // Keep short sentences intact and avoid a second cold decode for a short tail.
    val limit = if (text.length <= 272) 272 else 240
    return synthesisRanges(text, limit)
}

private fun libraHeader(bytes: Int): ByteArray = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
    put("RIFF".toByteArray()).putInt(36 + bytes).put("WAVEfmt ".toByteArray())
    putInt(16).putShort(1).putShort(1).putInt(RATE).putInt(RATE * 2)
    putShort(2).putShort(16).put("data".toByteArray()).putInt(bytes)
}.array()

/**
 * A single continuous waveform is encoded once. Streaming clips contain exactly
 * the same samples as the cache. Never trim, insert pauses or reset gain at an
 * internal event boundary. Retain one tail event until the decoder finishes.
 */
internal class LibraPcm(
    private val target: File,
    private val text: String,
    private val onChunk: (suspend (File, SynthesizedAudio) -> Unit)?,
    private val checkActive: () -> Unit,
) : AutoCloseable {
    private val wav = RandomAccessFile(target, "rw")
    private val cues = mutableListOf<AudioCue>()
    private var frames = 0
    private var bytes = ByteArray(0)
    init {
        wav.setLength(0)
        wav.write(ByteArray(44))
    }

    // A range is a complete request to the decoder. Only publish it once.
    inner class Range(private val range: IntRange, private val pauseMs: Int, private val last: Boolean) {
        private val words = Regex("""\S+""").findAll(text.substring(range)).map {
            range.first + it.range.first..range.first + it.range.last
        }.toList()
        private var consumed = 0
        private var gain = 0f
        private var pending = ArrayList<FloatArray>()
        private var queued = 0
        var published = false
            private set

        fun accept(samples: FloatArray) {
            checkActive()
            if (samples.isEmpty()) return
            // Keep one decoder event for the final pause and word boundary.
            // Only shorten the opening batch, not every clause in a long pass.
            val threshold = when {
                published -> RATE * 4
                frames == 0 -> RATE * 4 / 5
                else -> RATE * 8 / 5
            }
            if (queued >= threshold) flush(false)
            pending.add(samples)
            queued += samples.size
        }

        fun flush(end: Boolean) {
            checkActive()
            check(queued > 0) { "Libra tidak menghasilkan audio." }
            val samples = if (pending.size == 1) pending.single() else FloatArray(queued).also { dest ->
                var i = 0
                for (chunk in pending) {
                    chunk.copyInto(dest, i)
                    i += chunk.size
                }
            }
            pending.clear()
            queued = 0
            val edges = spokenPcmRange(samples, RATE)
            val audible = (if (published) 0 else edges.first)..(if (end) edges.last else samples.lastIndex)
            if (!published) gain = narrationGain(samples)
            val count = audible.count()
            val pauseFrames = if (end) RATE * pauseMs / 1000 else 0
            val n = count + pauseFrames
            check(n > 0 && n < Int.MAX_VALUE / 2 - 44 - frames)
            if (bytes.size < n * 2) bytes = ByteArray(n * 2)
            var pos = 0
            for (frame in audible) {
                val value = (amplifyNarration(samples[frame], gain) * 32767f).toInt()
                bytes[pos++] = value.toByte()
                bytes[pos++] = (value shr 8).toByte()
            }
            bytes.fill(0, pos, 2 * n)
            // Libra has no timestamps. Use the local speech envelope and leave
            // at least one word for the final event when duration is unknown.
            val piece = if (words.isEmpty()) range else {
                val start = consumed.coerceAtMost(words.lastIndex)
                val stop = if (end) words.size else
                    (start + ((count * 2.5 / RATE) + .5).toInt().coerceAtLeast(1))
                        .coerceAtMost(words.lastIndex.coerceAtLeast(start + 1))
                consumed = stop
                words[start].first..words[stop - 1].last
            }
            val local = offlineWordCues(text, piece, samples, audible, RATE, 0L)
            val offset = frames * 1000L / RATE
            cues += local.map { it.copy(startMs = it.startMs + offset) }
            wav.write(bytes, 0, n * 2)
            frames += n
            published = true
            if (onChunk != null) {
                val part = File.createTempFile("offline-voice-", ".wav", target.parentFile)
                var handedOff = false
                try {
                    part.outputStream().use {
                        it.write(libraHeader(n * 2))
                        it.write(bytes, 0, n * 2)
                    }
                    checkActive()
                    runBlocking {
                        handedOff = true
                        onChunk.invoke(part, SynthesizedAudio(local, n * 1000L / RATE, isFinal = end && last))
                    }
                } finally {
                    if (!handedOff) part.delete()
                }
            }
        }
    }

    fun finish(): SynthesizedAudio {
        checkActive()
        check(frames > 0)
        wav.seek(0)
        wav.write(libraHeader(frames * 2))
        return SynthesizedAudio(cues, frames * 1000L / RATE)
    }

    override fun close() = wav.close()
}
