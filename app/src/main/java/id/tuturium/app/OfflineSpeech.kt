package id.tuturium.app

import android.content.Context
import com.k2fsa.sherpa.onnx.*
import kotlinx.coroutines.*
import java.io.File
import java.io.IOException
import java.nio.ByteBuffer
import java.nio.ByteOrder

/** Sherpa has its own statically linked ONNX runtime. Inference stays on one worker. */
internal object OfflineSynth {
    private val dispatcher = Dispatchers.IO.limitedParallelism(1)
    private var sherpa: OfflineTts? = null
    private var connection: LibraConnection? = null
    private var usingVulkan = false
    private var vulkanFailed = false
    private var streamFailed = false
    private var libraStyleClassifier: LibraStyleClassifier? = null

    private fun releaseLibra() {
        connection?.close()
        connection = null
        libraStyleClassifier = null
    }

    private fun libraRequest(context: Context, raw: String, speaker: String, style: String?, stream: Boolean): android.os.Bundle {
        val model = OfflineCatalog.model(OfflineCatalog.LIBRA)
        val weights = File(OfflineModelStore.directory(context, model), model.files.first().name)
        val power = context.getSystemService(android.os.PowerManager::class.java)
        val thermal = if (android.os.Build.VERSION.SDK_INT >= 29) power.currentThermalStatus else 0
        val threads = libraThreadCount(Runtime.getRuntime().availableProcessors(), thermal, power.isPowerSaveMode)
        // POCO F6 (peridot): keep the driver off the startup path until device validation.
        usingVulkan = !android.os.Build.DEVICE.equals("peridot", ignoreCase = true) &&
            android.os.Build.VERSION.SDK_INT >= 28 && !vulkanFailed && !streamFailed &&
            !power.isPowerSaveMode && thermal < 2 &&
            android.os.Build.SUPPORTED_ABIS.firstOrNull() == "arm64-v8a" &&
            context.packageManager.hasSystemFeature(android.content.pm.PackageManager.FEATURE_VULKAN_HARDWARE_VERSION)
        return android.os.Bundle().apply {
            putString("path", weights.absolutePath)
            putInt("threads", threads)
            putString("backend", when {
                streamFailed -> "cpu-offline"
                usingVulkan -> "vulkan"
                else -> "cpu"
            })
            putBoolean("stream", stream && !streamFailed)
            putString("text", raw)
            putString("voice", speaker)
            putString("style", style)
        }
    }

    private fun generateLibra(
        context: Context, voice: OfflineVoice, style: String?, text: String, target: File, pauseAfterMs: Int,
        onChunk: (suspend (File, SynthesizedAudio) -> Unit)?, job: Job
    ): SynthesizedAudio = LibraPcm(target, text, onChunk) { job.ensureActive() }.use { writer ->
        sherpa?.release()
        sherpa = null
        val speaker = OfflineCatalog.libraVoices[voice.speaker]
        val ranges = libraRanges(text)
        for ((index, range) in ranges.withIndex()) {
            val raw = text.substring(range)
            val last = index == ranges.lastIndex
            val pause = if (last) pauseAfterMs else clausePause(raw)
            while (true) {
                job.ensureActive()
                val request = libraRequest(context, raw, speaker, style, onChunk != null)
                val worker = connection ?: LibraConnection(context.applicationContext).also { connection = it }
                val part = writer.Range(range, pause, last)
                val started = android.os.SystemClock.elapsedRealtime()
                var first = true
                try {
                    worker.generate(request) { samples ->
                        job.ensureActive()
                        if (first) {
                            first = false
                            val elapsed = android.os.SystemClock.elapsedRealtime() - started
                            android.util.Log.i("TuturiumLibra", "first_pcm_ms=$elapsed")
                        }
                        part.accept(samples)
                    }
                    if (first) throw IOException("Libra tidak menghasilkan audio.")
                } catch (failure: IOException) {
                    releaseLibra()
                    job.ensureActive()
                    if (usingVulkan) vulkanFailed = true
                    else if (!streamFailed) streamFailed = true
                    else throw IOException("Mesin Libra berhenti saat membuat audio.", failure)
                    android.util.Log.w("TuturiumLibra", "Beralih ke CPU, offline=$streamFailed", failure)
                    // Replaying an audible prefix would duplicate words. Only
                    // restart an inference if none of its samples left the writer.
                    if (part.published) throw failure
                    continue
                }
                part.flush(true)
                break
            }
        }
        writer.finish()
    }

    private fun style(context: Context, text: String, surrounding: String?): String? {
        val selected = LibraStylePreferences.read(context)
        if (selected != LibraStyle.AUTO) return selected.id?.takeUnless { it == "none" }
        val classifier = libraStyleClassifier ?: LibraStyleClassifier(
            File(OfflineModelStore.directory(context, OfflineCatalog.model(OfflineCatalog.LIBRA)), "style-v1.txt")
        ).also { libraStyleClassifier = it }
        val predicted = classifier.classify(text, surrounding)
        return predicted?.takeIf { id -> LibraStyle.entries.any { it.id == id && it != LibraStyle.NONE } }
    }

    private var vectorOverride: File? = null
    private var failedOverride: File? = null
    private var retryOpusAfter = 0L

    private fun selectGraph(context: Context) {
        if (sessions != 0) return
        val vector = OfflineModelStore.acceleratedVector(context, OfflineCatalog.model(OfflineCatalog.SUPER_TONIC))
            ?.takeUnless { it == failedOverride }
        if (vector == vectorOverride) return
        sherpa?.release()
        sherpa = null
        vectorOverride = vector
    }

    private fun load(context: Context): OfflineTts {
        sherpa?.let { return it }
        releaseLibra()
        val model = OfflineCatalog.model(OfflineCatalog.SUPER_TONIC)
        check(OfflineModelStore.installed(context, model)) { "Unduh model Supertonic terlebih dahulu." }
        val dir = OfflineModelStore.directory(context, model)
        fun path(file: String) = File(dir, file).absolutePath
        fun initialize(vector: String) = OfflineTts(config = OfflineTtsConfig(model = OfflineTtsModelConfig(
            supertonic = OfflineTtsSupertonicModelConfig(
                durationPredictor = path("duration_predictor.int8.onnx"),
                textEncoder = path("text_encoder.int8.onnx"),
                vectorEstimator = vector,
                vocoder = path("vocoder.int8.onnx"), ttsJson = path("tts.json"),
                unicodeIndexer = path("unicode_indexer.bin"), voiceStyle = path("voice.bin")),
            numThreads = synthesisThreadCount(Runtime.getRuntime().availableProcessors()))))
        val fallback = path("vector_estimator.int8.onnx")
        val accelerated = vectorOverride
        val engine = if (accelerated == null) initialize(fallback) else try {
            initialize(accelerated.absolutePath)
        } catch (error: Exception) {
            failedOverride = accelerated
            vectorOverride = null
            android.util.Log.w("TuturiumVoice", "Akselerasi Supertonic kembali ke graf bawaan", error)
            initialize(fallback)
        }
        sherpa = engine
        return engine
    }

    private val lifetime = CoroutineScope(SupervisorJob() + dispatcher)
    private var releaseJob: Job? = null
    private var sessions = 0

    suspend fun withWarmModel(context: Context, voice: OfflineVoice? = null, block: suspend (Boolean) -> Unit) {
        var retained = false
        try {
            val accelerated = withContext(dispatcher) {
                if (voice?.model != OfflineCatalog.LIBRA) selectGraph(context)
                sessions++
                retained = true
                releaseJob?.cancel()
                voice?.model != OfflineCatalog.LIBRA && vectorOverride != null
            }
            block(accelerated)
        } finally {
            if (retained) withContext(NonCancellable) {
                withContext(dispatcher) {
                    sessions--
                    releaseWhenIdle()
                }
            }
        }
    }

    private fun releaseWhenIdle() {
        if (sessions != 0) return
        releaseJob?.cancel()
        releaseJob = lifetime.launch {
            delay(45_000)
            releaseLibra()
            runCatching { sherpa?.release() }
            sherpa = null
        }
    }

    suspend fun prewarm(context: Context) = withContext(dispatcher) {
        if (android.os.Build.VERSION.SDK_INT >= 29 &&
            context.getSystemService(android.os.PowerManager::class.java).currentThermalStatus >=
            android.os.PowerManager.THERMAL_STATUS_MODERATE
        ) return@withContext
        if (OfflineModelStore.installed(context, OfflineCatalog.model(OfflineCatalog.SUPER_TONIC))) {
            try {
                selectGraph(context)
                runCatching { load(context) }
            } finally {
                releaseWhenIdle()
            }
        }
    }

    /** Prepare only a small startup window while the reader is paused. The normal
     * playback pipeline reuses the exact same cache, without starting a player. */
    suspend fun prepareOpeningAudio(context: Context, voice: OfflineVoice, document: ReadingDocument,
        index: Int, offset: Int, options: ListeningOptions, playbackRate: Float) = withContext(Dispatchers.IO) {
        if (!OfflineModelStore.installed(context, OfflineCatalog.model(voice.model))) return@withContext
        if (android.os.Build.VERSION.SDK_INT >= 29 &&
            context.getSystemService(android.os.PowerManager::class.java).currentThermalStatus >=
            android.os.PowerManager.THERMAL_STATUS_MODERATE) return@withContext
        withWarmModel(context, voice) { accelerated ->
            val buffer = SupertonicBuffer(accelerated, libra = voice.model == OfflineCatalog.LIBRA)
            val pipeline = NarrationPipeline(document, options)
            val libra = voice.model == OfflineCatalog.LIBRA
            val limit = if (libra) (playbackRate * 2).toInt().coerceIn(2, 6) else 2
            var preparedMs = 0L
            for (i in index until minOf(index + limit, document.passes.size)) {
                if (libra && preparedMs >= 5_000L * playbackRate) break
                if (libra && android.os.Build.VERSION.SDK_INT >= 29 &&
                    context.getSystemService(android.os.PowerManager::class.java).currentThermalStatus >=
                    android.os.PowerManager.THERMAL_STATUS_MODERATE) break
                ensureActive()
                val prepared = pipeline.prepare(i)
                val start = prepared.startAt(if (i == index) offset else 0)
                if (start < 0 || start >= prepared.text.length) continue
                val text = prepared.text.substring(start)
                if (text.isBlank()) continue
                val temp = File.createTempFile("prefetch-", ".wav", context.cacheDir)
                try {
                    val steps = buffer.playbackSteps(context, playbackRate, 0, filling = true, thermal = 0)
                    suspend fun prepare() = write(context, voice, text, temp, steps,
                        pauseAfterMs = document.pauseAfter(i, options).totalMs,
                        surrounding = if (libra) libraContextForPass(document, i) else null)
                    // Finish one already-started short decode so Play can take it from cache.
                    val audio = if (libra && i == index && text.length <= 100) {
                        ensureActive()
                        withContext(NonCancellable) { prepare() }
                    } else prepare()
                    preparedMs += audio.durationMs
                } finally {
                    temp.delete()
                }
            }
        }
    }

    suspend fun write(context: Context, voice: OfflineVoice, text: String, target: File,
        steps: Int = 8, compressCache: Boolean = false, pauseAfterMs: Int = 0, surrounding: String? = null,
        onChunk: (suspend (File, SynthesizedAudio) -> Unit)? = null): SynthesizedAudio =
        withContext(dispatcher) {
            releaseJob?.cancel()
            try {
                val model = OfflineCatalog.model(voice.model)
                check(OfflineModelStore.installed(context, model)) { "Unduh paket suara terlebih dahulu." }
                val libra = voice.model == OfflineCatalog.LIBRA
                // The same cache directory is cleared by the existing storage screen.
                val cache = NarrationAudioCache(File(context.cacheDir, "supertonic-audio"))
                val style = if (libra) style(context, text, surrounding) else null
                if (!libra) selectGraph(context)
                fun key(quality: Int, accelerated: Boolean): String {
                    if (libra) return "libra-v1/${model.files.joinToString("/") { it.sha256 }}/${voice.id}/id/${style ?: "none"}/seed0/gain-v2/word-cues/$pauseAfterMs"
                    val graph = if (accelerated) OfflineCatalog.acceleratedVector.sha256 else model.files.single().sha256
                    return "$graph/${voice.id}/id/$quality/gain-v2/flow-v3-word-cues/$pauseAfterMs"
                }
                if (libra) {
                    val config = key(steps, false)
                    cache.restore(text, config, target)?.let { return@withContext it }
                    val audio = generateLibra(context, voice, style, text, target, pauseAfterMs,
                        onChunk, currentCoroutineContext().job)
                    ensureActive()
                    // Store PCM directly. Avoid Opus encoding on the serial inference worker.
                    cache.save(text, config, target, audio)
                    return@withContext audio
                } else {
                    val accelerated = vectorOverride != null
                    val candidates = if (VoicePerformance.quality(context) == VoiceQuality.AUTO)
                        listOf(22, 18, 14, 10, 8, 7) else listOf(steps)
                    for (candidate in candidates) {
                        if (candidate < steps) break
                        if (accelerated) {
                            cache.restore(text, key(candidate, true), target)?.let { return@withContext it }
                        }
                        cache.restore(text, key(candidate, false), target)?.let { return@withContext it }
                    }
                }
                val started = android.os.SystemClock.elapsedRealtime()
                var rate = 0
                var bytes = 0L
                val cues = mutableListOf<AudioCue>()
                val buffer = ByteBuffer.allocate(16384).order(ByteOrder.LITTLE_ENDIAN)
                java.io.RandomAccessFile(target, "rw").use { wav ->
                    wav.setLength(0)
                    wav.write(ByteArray(44))
                    fun cpu(raw: String): GeneratedAudio {
                        val engine = load(context)
                        check(voice.speaker in 0 until engine.numSpeakers())
                        return engine.generateWithConfig(raw, GenerationConfig(
                            sid = voice.speaker, speed = 1f, numSteps = steps, extra = mapOf("lang" to "id")))
                    }
                    val ranges = synthesisRanges(text)
                    for ((index, range) in ranges.withIndex()) {
                        ensureActive()
                        val raw = text.substring(range)
                        val pcm = cpu(raw)
                        ensureActive()
                        check(pcm.samples.isNotEmpty() && pcm.sampleRate > 0)
                        if (rate == 0) rate = pcm.sampleRate
                        check(rate == pcm.sampleRate)
                        buffer.clear()
                        val gain = narrationGain(pcm.samples)
                        val audible = spokenPcmRange(pcm.samples, rate)
                        cues += offlineWordCues(text, range, pcm.samples, audible, rate, bytes * 500L / rate)
                        for (frame in audible) {
                            val sample = pcm.samples[frame]
                            if (!buffer.hasRemaining()) {
                                wav.write(buffer.array(), 0, buffer.position())
                                buffer.clear()
                                ensureActive()
                            }
                            buffer.putShort((amplifyNarration(sample, gain) * 32767f).toInt().toShort())
                        }
                        if (buffer.position() > 0) wav.write(buffer.array(), 0, buffer.position())
                        val pauseMs = if (index == ranges.lastIndex) pauseAfterMs else clausePause(raw)
                        val silenceBytes = rate * pauseMs / 1000 * 2
                        var pending = silenceBytes
                        if (pending > 0) buffer.array().fill(0)
                        while (pending > 0) {
                            val length = minOf(pending, buffer.capacity())
                            wav.write(buffer.array(), 0, length)
                            pending -= length
                        }
                        bytes += audible.count() * 2L + silenceBytes
                        check(bytes < Int.MAX_VALUE - 44L)
                    }
                    check(bytes > 0)
                    val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN)
                    header.put("RIFF".toByteArray()).putInt(36 + bytes.toInt()).put("WAVEfmt ".toByteArray())
                        .putInt(16).putShort(1.toShort()).putShort(1.toShort()).putInt(rate).putInt(rate * 2)
                        .putShort(2.toShort()).putShort(16.toShort()).put("data".toByteArray()).putInt(bytes.toInt())
                    wav.seek(0)
                    wav.write(header.array())
                }
                SynthesizedAudio(cues, bytes * 500L / rate).also {
                    ensureActive()
                    val elapsed = android.os.SystemClock.elapsedRealtime() - started
                    VoicePerformance.record(context, false, steps, it.durationMs, elapsed.coerceAtLeast(1))
                    val config = key(steps, vectorOverride != null)
                    if (!compressCache || it.durationMs !in 2_000L..30_000L ||
                        !saveOpus(context, cache, config, text, target, rate, it) { ensureActive() }) {
                        cache.save(text, config, target, it)
                    }
                }
            } finally {
                releaseWhenIdle()
            }
        }
    private fun saveOpus(context: Context, cache: NarrationAudioCache, key: String, text: String,
        wav: File, rate: Int, audio: SynthesizedAudio, checkActive: () -> Unit): Boolean {
        if (android.os.Build.VERSION.SDK_INT < 29 ||
            android.os.SystemClock.elapsedRealtime() < retryOpusAfter) return false
        var temporary: File? = null
        return try {
            val opus = File.createTempFile("narration-", ".ogg", context.cacheDir)
            temporary = opus
            encodeNarrationOpus(wav, opus, rate, checkActive)
            checkActive()
            check(opus.length() in 45 until wav.length())
            cache.save(text, key, opus, audio.copy(opus = true))
            true
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            retryOpusAfter = android.os.SystemClock.elapsedRealtime() + 600_000L
            android.util.Log.w("TuturiumVoice", "Cache Opus sementara memakai PCM", error)
            false
        } finally {
            temporary?.delete()
        }
    }

}


internal fun libraContextForPass(document: ReadingDocument, index: Int): String? {
    val current = document.passes.getOrNull(index) ?: return null
    val neighbors = listOfNotNull(document.passes.getOrNull(index - 2), document.passes.getOrNull(index - 1))
        .filter { it.section == current.section && it.paragraph == current.paragraph }
    return neighbors.joinToString(" ") { it.text.take(300) }.takeIf { it.isNotBlank() }
}

internal fun synthesisThreadCount(available: Int): Int = when {
    available <= 1 -> 1
    available <= 3 -> 2
    else -> 3
}

internal data class SynthesizedAudio(val cues: List<AudioCue>, val durationMs: Long, val cacheHit: Boolean = false, val opus: Boolean = false, val isFinal: Boolean = true)

internal data class AudioCue(val startMs: Long, val range: IntRange)

internal fun synthesisRanges(text: String, limit: Int = 220): List<IntRange> {
    require(limit >= 2)
    return buildList {
        var start = 0
        while (start < text.length) {
            if (text[start].isWhitespace()) {
                start++
                continue
            }
            var end = minOf(start + limit, text.length)
            if (end < text.length) {
                val middle = start + limit * 3 / 5
                val clause = (middle until end).lastOrNull { i ->
                    text[i] in ",;:!?—" && text[i + 1].isWhitespace()
                }
                val space = (end downTo start + 1).firstOrNull { text[it].isWhitespace() }
                end = clause?.plus(1) ?: space ?: end
                if (text[end].isLowSurrogate() && text[end - 1].isHighSurrogate()) end--
            }
            var trimmed = end
            while (trimmed > start && text[trimmed - 1].isWhitespace()) trimmed--
            add(start until trimmed)
            start = end
        }
    }
}
