package id.tuturium.app

import android.content.Context
import android.os.SystemClock
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import java.io.File
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

internal data class OfflinePass(
    val index: Int, val speech: PreparedSpeech, val pauseAfterMs: Int = 0, val extraPauseMs: Int = 0,
    val translation: TranslationCursor? = null, val sourceOffset: Int = 0, val styleContext: String? = null
)

internal class SupertonicBuffer(private val accelerated: Boolean = false, private val libra: Boolean = false) {
    private var inferenceRatio = 0.0
    private var measuredSteps = 8
    private var libraRecoveries = 0

    fun underrun() {
        if (libra) libraRecoveries = (libraRecoveries + 1).coerceAtMost(3)
    }

    // Stream only when waiting for a full WAV would risk draining the playlist.
    // In steady state larger items reduce Media3 transitions and decoder overhead.
    fun needsChunks(rate: Float, remainingMs: Long, filling: Boolean): Boolean =
        libra && (filling || remainingMs < rate * 8_000)

    private var firstReadyAt = -1L
    private var previousSteps = 8
    private val adaptiveVoice = AdaptiveVoice()

    fun playbackSteps(context: Context, rate: Float, remaining: Long, filling: Boolean, thermal: Int): Int {
        if (libra) return 7 // Libra has fixed quality; never lower its generation settings to catch up.
        val quality = VoicePerformance.quality(context)
        if (quality != VoiceQuality.AUTO) return quality.choose(0, thermal)
        val cost = VoicePerformance.cost(context)
        if (cost > 0f) return adaptiveVoice.select(cost, rate, remaining, filling, thermal)
        return if (inferenceSteps(rate, remaining, filling, thermal) >= 8) 10 else 7
    }

    fun generated(durationMs: Long, elapsedMs: Long, nowMs: Long, cacheHit: Boolean = false,
        steps: Int = 8) {
        if (firstReadyAt < 0) firstReadyAt = nowMs
        if (cacheHit) return
        val sample = elapsedMs.toDouble() / durationMs.coerceAtLeast(1L)
        val expected = if (libra) inferenceRatio else estimate(steps)
        inferenceRatio = if (expected == 0.0) sample else expected * 0.70 + sample * 0.30
        measuredSteps = steps
    }

    // The duration predictor, encoder and vocoder also run at lower step counts.
    private fun estimate(steps: Int): Double =
        inferenceRatio * (0.25 + 0.75 * steps / 8.0) / (0.25 + 0.75 * measuredSteps / 8.0)

    fun inferenceSteps(playbackRate: Float, remainingMs: Long, filling: Boolean, thermal: Int): Int {
        val runway = remainingMs / playbackRate
        val sixStepDemand = estimate(6) * playbackRate
        val eightStepDemand = estimate(8) * playbackRate
        val fastPlayback = playbackRate >= 2f
        previousSteps = when {
            thermal >= android.os.PowerManager.THERMAL_STATUS_SEVERE -> 5
            fastPlayback && accelerated && inferenceRatio == 0.0 && filling -> 6
            fastPlayback && (!accelerated || sixStepDemand >= 0.9) &&
                (filling || runway < if (previousSteps == 5) 16_000 else 8_000) -> 5
            fastPlayback && sixStepDemand >= if (previousSteps == 5) 0.86 else 1.0 -> 5
            thermal >= android.os.PowerManager.THERMAL_STATUS_MODERATE -> 6
            fastPlayback && (runway < if (previousSteps < 8) 36_000 else 20_000) -> 6
            eightStepDemand >= if (previousSteps < 8) 0.74 else 0.88 -> 6
            else -> 8
        }
        return previousSteps
    }

    fun ready(playbackRate: Float, bufferedMs: Long, count: Int, endOfInput: Boolean, nowMs: Long): Boolean {
        if (count == 0) return false
        val demand = inferenceRatio * playbackRate
        if (libra) {
            // Keep the selected speed and BF16 weights. Spend less time waiting
            // when the generator is faster than playback or a cache hit is available.
            val reserveMs = when {
                demand >= 1.0 -> if (playbackRate >= 2f) 12_000 else 6_000
                demand >= 0.85 -> 6_000
                demand >= 0.60 -> 3_000
                else -> 1_500
            }
            return endOfInput || bufferedMs >= playbackRate * reserveMs || count >= 384
        }
        val targetSeconds = when {
            demand >= 1.12 -> 12
            demand >= 1.0 -> 7
            demand >= 0.65 || playbackRate >= 2f -> 5
            else -> 3
        }
        val minimumClips = if (playbackRate >= 2f) 4 else 2
        return endOfInput || bufferedMs >= playbackRate * targetSeconds * 1_000 ||
            (count >= minimumClips && demand < 0.45) ||
            count >= 12 || (playbackRate < 2f && nowMs - firstReadyAt >= 8_000)
    }

    fun capacityMs(playbackRate: Float, thermal: Int): Long {
        val demand = inferenceRatio * playbackRate
        val target = when {
            thermal >= android.os.PowerManager.THERMAL_STATUS_SEVERE -> 45_000L
            thermal >= android.os.PowerManager.THERMAL_STATUS_MODERATE -> 90_000L
            demand >= 0.85 -> 300_000L
            demand >= 0.55 -> 180_000L
            else -> 90_000L
        }
        // The current model outputs 44.1 kHz PCM. Bound disk lookahead to about 63 MiB plus one clip.
        return minOf((playbackRate * target).toLong(), 750_000L)
    }

    fun atCapacity(playbackRate: Float, remainingMs: Long, count: Int, thermal: Int = 0): Boolean =
        count >= 384 || (count > 1 && remainingMs >= capacityMs(playbackRate, thermal))

    fun compressionFits(playbackRate: Float, remainingMs: Long, thermal: Int): Boolean =
        thermal < android.os.PowerManager.THERMAL_STATUS_MODERATE &&
            remainingMs >= playbackRate * 18_000 && inferenceRatio * playbackRate < 0.8

    fun recoveryReady(playbackRate: Float, bufferedMs: Long, count: Int, finished: Boolean): Boolean {
        val reserve = if (libra) {
            val base = when {
                inferenceRatio * playbackRate >= 0.9 -> 12_000
                inferenceRatio * playbackRate >= 0.6 -> 6_000
                else -> 3_000
            }
            base + libraRecoveries * 4_000
        } else if (inferenceRatio * playbackRate >= 0.9) 12_000 else 6_000
        return count > 0 && (finished || bufferedMs >= playbackRate * reserve || count >= if (libra) 384 else 10)
    }
}

/** Maintains one Media3 playlist for narration, with bounded PCM lookahead. */
internal class OfflineAudio(
    private val context: Context,
    private val synthesize: (suspend (Context, OfflineVoice, String, File, Int, Boolean, Int) -> SynthesizedAudio)? = null
) {
    private var player: ExoPlayer? = null
    private var enhancer: android.media.audiofx.LoudnessEnhancer? = null
    private var effectSession = 0
    private var narrationVolume = 1f
    private var producer: Job? = null
    private var progress: Job? = null
    private var rebuffering: Job? = null
    private var bufferChanged: (() -> Unit)? = null
    private var reportPerformance: (() -> Unit)? = null
    private val clips = linkedMapOf<String, Clip>()
    private var active: Clip? = null

    private data class Clip(val id: String, val pass: OfflinePass, val file: File, val audio: SynthesizedAudio)

    fun setRate(speed: Float, pitch: Float) {
        val player = player ?: return
        val parameters = PlaybackParameters(speed.coerceIn(0.5f, 4f), pitch.coerceIn(0.5f, 2f))
        if (player.playbackParameters != parameters) {
            player.playbackParameters = parameters
            bufferChanged?.invoke()
        }
    }

    fun setVolume(volume: Float) {
        narrationVolume = volume.coerceIn(0f, 1f)
        player?.volume = narrationVolume
        runCatching { enhancer?.setTargetGain(narrationBoostMb(narrationVolume)) }
    }

    private fun attachEnhancer(id: Int) {
        if (id == effectSession) return
        enhancer?.release()
        enhancer = null
        effectSession = id
        if (id <= 0) return
        runCatching {
            val effect = android.media.audiofx.LoudnessEnhancer(id)
            try {
                effect.setTargetGain(narrationBoostMb(narrationVolume))
                check(effect.setEnabled(true) == android.media.audiofx.AudioEffect.SUCCESS)
                enhancer = effect
            } catch (error: Exception) {
                effect.release()
                throw error
            }
        }
    }

    fun stop() {
        val old = player
        player = null
        reportPerformance?.invoke()
        reportPerformance = null
        producer?.cancel()
        progress?.cancel()
        rebuffering?.cancel()
        rebuffering = null
        bufferChanged = null
        producer = null
        progress = null
        active = null
        enhancer?.release()
        enhancer = null
        effectSession = 0
        old?.release()
        clips.values.forEach { it.file.delete() }
        clips.clear()
    }

    @androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
    fun play(
        scope: CoroutineScope, voice: OfflineVoice, passages: Sequence<OfflinePass>, speed: Float, pitch: Float,
        volume: Float = 1f, onPass: (OfflinePass) -> Unit, onSpoken: (OfflinePass, Long) -> Unit,
        onRange: (IntRange) -> Unit, onRendering: (Boolean) -> Unit,
        onDone: () -> Unit, onError: (Throwable) -> Unit,
        nextTranslatedPass: (suspend (Boolean) -> OfflinePass?)? = null,
        onTranslationLookahead: (OfflinePass, Double, Float) -> Unit = { _, _, _ -> }
    ) {
        stop()
        val engine = ExoPlayer.Builder(context).build()
        player = engine
        // Hold CPU while Media3 renders or buffers, including when the display sleeps.
        engine.setWakeMode(C.WAKE_MODE_LOCAL)
        val room = Channel<Unit>(Channel.CONFLATED)
        val libra = voice.model == OfflineCatalog.LIBRA
        var buffer = SupertonicBuffer(libra = libra)
        bufferChanged = { room.trySend(Unit) }
        var sourceDone = false
        val translatedReserve = nextTranslatedPass?.let { TranslatedAudioReserve() }
        var translationCoasting = false
        var warmUntil = 0L
        var sourceError: Exception? = null
        var started = false
        var queuedMs = 0L
        var recoveryStart: String? = null
        var recovering = false
        var lastThermalSample = -2_000L
        var thermal = 0
        val power = context.getSystemService(android.os.PowerManager::class.java)
        var rendering = false
        fun translatedAudioReady(remainingMs: Long, count: Int): Boolean {
            val reserve = translatedReserve ?: return true
            val rate = engine.playbackParameters.speed
            return sourceDone || remainingMs >= rate * reserve.startMs() ||
                buffer.atCapacity(rate, remainingMs, count, thermal)
        }
        val metrics = PlaybackMetrics(SystemClock.elapsedRealtime(), libra)
        reportPerformance = { metrics.report(engine.playbackParameters.speed, SystemClock.elapsedRealtime()) }
        engine.setAudioAttributes(AudioAttributes.Builder().setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_SPEECH).build(), false)
        setRate(speed, pitch)
        setVolume(volume)
        attachEnhancer(engine.audioSessionId)

        // A streamed passage can span multiple WAVs, including across a queue
        // underrun. Only the final piece commits reading pace and word counts.
        var audiblePass: OfflinePass? = null
        var spokenMs = 0L
        fun finishPass() {
            val previous = active ?: return
            active = null
            spokenMs += previous.audio.durationMs
            if (previous.audio.isFinal) {
                audiblePass = null
                onSpoken(previous.pass, spokenMs)
                spokenMs = 0L
            }
        }

        fun fail(error: Throwable) {
            if (player !== engine) return
            stop()
            onError(error)
        }

        fun done() {
            if (player !== engine) return
            stop()
            sourceError?.let(onError) ?: onDone()
        }

        fun startPass(id: String?) {
            val next = clips[id] ?: return
            if (next === active) return
            finishPass()
            active = next
            if (audiblePass !== next.pass) {
                audiblePass = next.pass
                onPass(next.pass)
            }
        }

        engine.addListener(object : Player.Listener {
            override fun onAudioSessionIdChanged(audioSessionId: Int) { attachEnhancer(audioSessionId) }
            override fun onPlayerError(error: PlaybackException) = fail(error)

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                if (player === engine && active != null && reason == Player.MEDIA_ITEM_TRANSITION_REASON_AUTO) {
                    startPass(mediaItem?.mediaId)
                }
            }

            override fun onEvents(player: Player, events: Player.Events) {
                if (this@OfflineAudio.player !== engine) return
                if (engine.playbackState == Player.STATE_ENDED) {
                    finishPass()
                    if (sourceDone && recoveryStart == null) {
                        done()
                        return
                    }
                    if (!recovering) {
                        buffer.underrun()
                        recovering = true
                        engine.pause()
                    }
                } else if (engine.isPlaying) {
                    startPass(engine.currentMediaItem?.mediaId)
                }
                if (engine.isPlaying) {
                    rebuffering?.cancel()
                    rebuffering = null
                    if (!rendering) {
                        metrics.playing(SystemClock.elapsedRealtime())
                        rendering = true
                        onRendering(true)
                    }
                } else if (rendering && rebuffering == null) {
                    val interruptedAt = SystemClock.elapsedRealtime()
                    rebuffering = scope.launch {
                        delay(200)
                        rebuffering = null
                        if (this@OfflineAudio.player === engine && !engine.isPlaying) {
                            metrics.buffering(interruptedAt)
                            rendering = false
                            onRendering(false)
                        }
                    }
                }
                val consumed = engine.currentMediaItemIndex
                if (consumed > 0) {
                    // The decoder has moved ahead. Remove the consumed prefix and wake the producer.
                    val ids = List(consumed) { engine.getMediaItemAt(it).mediaId }
                    engine.removeMediaItems(0, consumed)
                    ids.forEach { id ->
                        clips.remove(id)?.let {
                            queuedMs -= it.audio.durationMs
                            it.file.delete()
                        }
                    }
                    room.trySend(Unit)
                }
            }
        })
        fun prepareWhenBuffered() {
            val pending = recoveryStart
            if (recovering && pending != null) {
                val position = (0 until engine.mediaItemCount).firstOrNull { engine.getMediaItemAt(it).mediaId == pending }
                    ?: return
                val count = engine.mediaItemCount - position
                val remaining = clips.values.drop(position).sumOf { it.audio.durationMs }
                if (translatedAudioReady(remaining, count) &&
                    buffer.recoveryReady(engine.playbackParameters.speed, remaining, count, sourceDone)) {
                    recoveryStart = null
                    recovering = false
                    engine.seekToDefaultPosition(position)
                    engine.play()
                }
                return
            }
            if (!started && translatedAudioReady(queuedMs, clips.size) &&
                buffer.ready(engine.playbackParameters.speed,
                    queuedMs, clips.size, sourceDone,
                    SystemClock.elapsedRealtime())
            ) {
                started = true
                engine.prepare()
            }
        }

        engine.playWhenReady = true
        progress = scope.launch {
            var lastClip: Clip? = null
            var lastRange: IntRange? = null
            var lastCue = -1
            while (player === engine) {
                if (!started || recovering) prepareWhenBuffered()
                val clip = active
                if (clip != lastClip) {
                    lastClip = clip
                    lastCue = -1
                    lastRange = null
                }
                var waitMs = 40L
                if (clip != null && engine.isPlaying && engine.currentMediaItem?.mediaId == clip.id) {
                    val position = engine.currentPosition
                    val index = clip.audio.cues.indexAt(position)
                    val range = if (index == lastCue) lastRange else {
                        lastCue = index
                        clip.audio.cues.getOrNull(index)?.range?.let(clip.pass.speech::sourceRange)
                    }
                    clip.audio.cues.getOrNull(index + 1)?.let { next ->
                        waitMs = ((next.startMs - position) / engine.playbackParameters.speed)
                            .toLong().coerceIn(12L, 40L)
                    }
                    if (range != null && range != lastRange) {
                        lastRange = range
                        onRange(range)
                    }
                }
                delay(waitMs)
            }
        }
        fun bufferAtCapacity(): Boolean {
            val now = SystemClock.elapsedRealtime()
            if (android.os.Build.VERSION.SDK_INT >= 29 && now - lastThermalSample >= 2_000L) {
                thermal = power.currentThermalStatus
                if (thermal >= android.os.PowerManager.THERMAL_STATUS_MODERATE) warmUntil = now + 15_000
                metrics.peakThermal = maxOf(metrics.peakThermal, thermal)
                lastThermalSample = now
            }
            return buffer.atCapacity(engine.playbackParameters.speed, queuedMs - engine.currentPosition,
                clips.size, thermal)
        }

        producer = scope.launch {
            try {
                OfflineSynth.withWarmModel(context, voice) { accelerated ->
                    buffer = SupertonicBuffer(accelerated, libra)
                    metrics.accelerated = accelerated
                    val initial = passages.iterator()
                    var clipNumber = 0L
                    fun enqueue(pass: OfflinePass, file: File, audio: SynthesizedAudio) {
                        val id = (clipNumber++).toString()
                        clips[id] = Clip(id, pass, file, audio)
                        queuedMs += audio.durationMs
                        if (engine.playbackState == Player.STATE_ENDED && !recovering) {
                            finishPass()
                            buffer.underrun()
                            recovering = true
                            engine.pause()
                        }
                        if (recovering && recoveryStart == null) recoveryStart = id
                        val item = MediaItem.Builder().setMediaId(id).setUri(android.net.Uri.fromFile(file))
                        if (audio.opus) item.setMimeType("audio/ogg")
                        engine.addMediaItem(item.build())
                        prepareWhenBuffered()
                    }
                    var previousSpeech: String? = null
                    while (true) {
                        while (true) {
                            val full = bufferAtCapacity()
                            val rate = engine.playbackParameters.speed
                            val remaining = (queuedMs - engine.currentPosition).coerceAtLeast(0)
                            if (translatedReserve != null) {
                                if (full) translationCoasting = true
                                val refillAt = minOf(translatedReserve.refillMs() * rate.toDouble(),
                                    buffer.capacityMs(rate, thermal) * .8)
                                if (remaining <= refillAt && !full) translationCoasting = false
                            }
                            if (!full && !translationCoasting) break
                            prepareWhenBuffered()
                            withTimeoutOrNull(2_000L) { room.receive() }
                        }
                        val preparationStarted = SystemClock.elapsedRealtime()
                        val pass = if (initial.hasNext()) initial.next() else {
                            if (nextTranslatedPass == null) break
                            val waitingSince = SystemClock.elapsedRealtime()
                            try {
                                val rate = engine.playbackParameters.speed
                                val remaining = (queuedMs - engine.currentPosition).coerceAtLeast(0)
                                nextTranslatedPass(remaining / rate < 12_000) ?: break
                            } catch (cancelled: CancellationException) {
                                throw cancelled
                            } catch (error: Exception) {
                                sourceError = error
                                break
                            } finally {
                                val waited = SystemClock.elapsedRealtime() - waitingSince
                                if (waited >= 200) android.util.Log.d("TuturiumTranslate",
                                    "audioQueueWaitMs=$waited")
                            }
                        }
                        var handedOff = false
                        val file = File.createTempFile("offline-voice-", ".wav", context.cacheDir)
                        try {
                            val startMs = SystemClock.elapsedRealtime()
                            val rate = engine.playbackParameters.speed
                            val remaining = (queuedMs - engine.currentPosition).coerceAtLeast(0)
                            if (translatedReserve != null && remaining > 0 &&
                                startMs >= warmUntil && remaining / rate < translatedReserve.refillMs()) {
                                onTranslationLookahead(pass, (remaining / rate).toDouble(), rate)
                            }
                            val steps = buffer.playbackSteps(context, rate, remaining, !started || recovering, thermal)
                            val compress = started && !recovering && buffer.compressionFits(rate, remaining, thermal)
                            var streamed = false
                            var chunkStart = startMs
                            var finalChunk = false
                            val onChunk: (suspend (File, SynthesizedAudio) -> Unit)? =
                                if (!buffer.needsChunks(rate, remaining, !started || recovering)) null
                                else ({ chunkFile: File, chunk: SynthesizedAudio ->
                                    var accepted = false
                                    try {
                                        withContext(Dispatchers.Main.immediate) {
                                            if (player !== engine) throw CancellationException("Playback replaced")
                                            check(!finalChunk && chunk.durationMs > 0)
                                            val now = SystemClock.elapsedRealtime()
                                            buffer.generated(chunk.durationMs, now - chunkStart, now, steps = steps)
                                            chunkStart = now
                                            streamed = true
                                            finalChunk = chunk.isFinal
                                            enqueue(pass, chunkFile, chunk)
                                            accepted = true
                                        }
                                    } finally {
                                        if (!accepted) chunkFile.delete()
                                    }
                                })
                            val audio = synthesize?.invoke(context, voice, pass.speech.text, file, steps, compress, pass.pauseAfterMs)
                                ?: OfflineSynth.write(context, voice, pass.speech.text, file, steps, compress,
                                    pass.pauseAfterMs, pass.styleContext ?: previousSpeech.takeIf { libra && pass.translation != null },
                                    onChunk = onChunk)
                            previousSpeech = if (libra) pass.speech.text.takeLast(300) else null
                            ensureActive()
                            val finishedMs = SystemClock.elapsedRealtime()
                            if (!audio.cacheHit || startMs - preparationStarted >= 200) {
                                translatedReserve?.prepared(finishedMs - preparationStarted)
                            }
                            metrics.generated(audio, finishedMs - startMs, steps)
                            if (!streamed) {
                                buffer.generated(audio.durationMs, finishedMs - startMs, finishedMs, audio.cacheHit, steps)
                                enqueue(pass, file, audio)
                                handedOff = true
                            } else {
                                check(finalChunk) { "Libra tidak mengirim potongan akhir." }
                            }
                        } finally {
                            if (!handedOff) file.delete()
                        }
                    }
                    sourceDone = true
                    prepareWhenBuffered()
                    if (clips.isEmpty() || (recovering && recoveryStart == null)) {
                        finishPass()
                        done()
                    }
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                fail(error)
            }
        }
    }
}

/** End-of-session diagnostics omit text, document IDs and file paths. All timings are monotonic. */
private class PlaybackMetrics(private val startedAt: Long, private val libra: Boolean) {
    var accelerated = false
    var peakThermal = 0
    private var firstAudioAt = -1L
    private var bufferingAt = -1L
    private var bufferedMs = 0L
    private var interruptions = 0
    private var cached = 0
    private var coldMs = -1L
    private var synthMs = 0L
    private var audioMs = 0L
    private val stepCount = IntArray(VoiceQuality.ULTRA.steps + 1)

    fun generated(audio: SynthesizedAudio, elapsedMs: Long, steps: Int) {
        if (audio.cacheHit) {
            cached++
        } else {
            stepCount[steps]++
            if (coldMs < 0L) {
                coldMs = elapsedMs
            } else {
                synthMs += elapsedMs
                audioMs += audio.durationMs
            }
        }
    }

    fun playing(now: Long) {
        if (firstAudioAt < 0L) firstAudioAt = now
        if (bufferingAt >= 0L) {
            bufferedMs += now - bufferingAt
            bufferingAt = -1L
        }
    }

    fun buffering(now: Long) {
        interruptions++
        bufferingAt = now
    }

    fun report(speed: Float, now: Long) {
        if (firstAudioAt < 0L && coldMs < 0L) return
        val stallMs = bufferedMs + if (bufferingAt < 0L) 0 else now - bufferingAt
        val startupMs = if (firstAudioAt < 0L) -1 else firstAudioAt - startedAt
        android.util.Log.i(if (libra) "TuturiumLibra" else "TuturiumSupertonic",
            "mobile_graph_selected=$accelerated speed=$speed startup_ms=$startupMs cold_clip_ms=$coldMs " +
                "warm_synth_ms=$synthMs warm_source_ms=$audioMs cached_clips=$cached " +
                stepCount.indices.filter { stepCount[it] > 0 }.joinToString(" ", postfix = " ") { "steps_$it=${stepCount[it]}" } +
                "stalls_over_200ms=$interruptions stall_ms=$stallMs thermal_peak=$peakThermal")
    }
}
