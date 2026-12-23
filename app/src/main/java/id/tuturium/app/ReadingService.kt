package id.tuturium.app

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaMetadata
import android.media.session.MediaSession
import android.media.session.PlaybackState
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import android.os.SystemClock
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class Playback(
    val bookId: String? = null,
    val title: String = "",
    val index: Int = 0,
    val total: Int = 0,
    val playing: Boolean = false,
    val loading: Boolean = false,
    val completed: Boolean = false,
    val range: IntRange? = null,
    val timerUntil: Long = 0,
    val effectiveSpeed: Float = 1f,
    val error: String? = null,
    val offset: Int = 0,
    val narrationSpeed: Float? = null,
    val translationBlock: Int? = null,
    val translationRange: IntRange? = null,
    val translationStatus: String? = null
)

data class ReadingSettings(val voice: String?, val speed: Float, val pitch: Float, val volume: Float = 1f) {
    companion object {
        fun read(context: Context): ReadingSettings = context.getSharedPreferences("settings", 0).let {
            ReadingSettings(OfflineCatalog.supportedSelection(it.getString("voice", null)),
                it.getFloat("speed", 1f), it.getFloat("pitch", 1f), it.getFloat("tts_volume", 1f).coerceIn(0f, 1f))
        }
    }
    fun save(context: Context) {
        val previous = read(context)
        context.getSharedPreferences("settings", 0).edit()
            .putString("voice", voice).putFloat("speed", speed).putFloat("pitch", pitch)
            .putFloat("tts_volume", volume.coerceIn(0f, 1f)).apply()
        if (ReadingService.state.value.bookId != null && this != previous) {
            val action = if (previous.copy(volume = volume) == this) ReadingService.VOLUME else ReadingService.SETTINGS
            ReadingService.command(context, action)
        }
    }
}

fun TextToSpeech.availableVoices(): List<Voice> =
    runCatching { voices.orEmpty() }.getOrDefault(emptySet())
        .filter { voice -> voice.isNetworkConnectionRequired ||
            TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED !in voice.features.orEmpty() }
        .sortedWith(compareBy<Voice> { it.isNetworkConnectionRequired }.thenByDescending { it.quality })

fun TextToSpeech.offlineVoices(): List<Voice> = availableVoices()
    .filter { !it.isNetworkConnectionRequired }

fun Voice.choice() = VoiceChoice(name, locale.toLanguageTag().substringBefore('-'),
    locale.getDisplayName(Locale.forLanguageTag("id")), quality, isNetworkConnectionRequired)

/** Enumerate both local and network voices; offer Android's Indonesian-language
 *  route when the Google engine exposes language support but no specific voice. */
fun TextToSpeech.indonesianCandidates(): List<VoiceChoice> {
    val available = googleIndonesianVoices(availableVoices().map { it.choice() })
    val locale = Locale.forLanguageTag("id-ID")
    val supportsIndonesian = runCatching {
        isLanguageAvailable(locale) >= TextToSpeech.LANG_AVAILABLE
    }.getOrDefault(false)
    return if (supportsIndonesian) available + VoiceChoice(
        GOOGLE_ID_AUTO, "id", "Indonesia", 0, network = true
    ) else available
}

/** Never silently synthesize with an English voice or a different TTS engine. */
fun TextToSpeech.activateIndonesianVoice(choice: VoiceChoice): Boolean {
    if (!isIndonesian(choice.language)) return false
    if (choice.name == GOOGLE_ID_AUTO) {
        val locale = Locale.forLanguageTag("id-ID")
        val result = runCatching { setLanguage(locale) }.getOrDefault(TextToSpeech.ERROR)
        return result >= TextToSpeech.LANG_AVAILABLE &&
            runCatching { isIndonesian(language?.language.orEmpty()) }.getOrDefault(false)
    }
    val voice = availableVoices().firstOrNull {
        it.name == choice.name && isIndonesian(it.locale.language)
    } ?: return false
    return runCatching { setVoice(voice) == TextToSpeech.SUCCESS }.getOrDefault(false)
}

class ReadingService : Service() {
    private val handler = Handler(Looper.getMainLooper())
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private lateinit var session: MediaSession
    private lateinit var audio: AudioManager
    private lateinit var focus: AudioFocusRequest
    private lateinit var exclusiveFocus: AudioFocusRequest
    private lateinit var duckingFocus: AudioFocusRequest
    private lateinit var lock: PowerManager.WakeLock
    private var tts: TextToSpeech? = null
    private var narrationEnhancer: android.media.audiofx.LoudnessEnhancer? = null
    private val narrationSessionId by lazy {
        val id = audio.generateAudioSessionId()
        if (id <= 0) null else runCatching {
            val effect = android.media.audiofx.LoudnessEnhancer(id)
            try {
                effect.setTargetGain(narrationBoostMb(ReadingSettings.read(this).volume))
                check(effect.setEnabled(true) == android.media.audiofx.AudioEffect.SUCCESS)
                narrationEnhancer = effect
                id
            } catch (error: Exception) {
                effect.release()
                throw error
            }
        }.getOrNull()
    }
    private val offlineAudio by lazy { OfflineAudio(applicationContext) }
    private var ready = false
    private var initializationFailed = false
    // A stable voice configuration is reused across consecutive sentences.
    // Re-enumerating and re-selecting network voices on each onDone can disrupt
    // a working Google TTS session mid-book.
    private var cachedVoices: List<VoiceChoice> = emptyList()
    private var appliedVoiceName: String? = null
    private var startupStage = "persiapan"
    private var normalSpeedRetryPass = -1
    private var document: ReadingDocument? = null
    private val translator by lazy { Translation.get(this) }
    private var translationBook: Book? = null
    private var translationStamp = 0L
    private var translationPaging: TranslationPages? = null
    private var translated: TranslationCursor? = null
    private var translationJob: Job? = null
    private var translationOffset = 0
    private var translationCheckpointAt = 0L
    private var translationRangeAt = 0L
    private var translationLookahead: Job? = null
    private var request = 0
    private var layoutReloadPending = false
    private var utterance = 0
    private val utteranceAudio = UtteranceAudioLength()
    private var googlePaceProfile: PaceProfile? = null
    private var activeUtterance: String? = null
    private var offlineSession: OfflineSession? = null

    private data class OfflineSession(var settings: ReadingSettings, var options: ListeningOptions)
    private var speechOffset = 0
    private var lastCheckpoint = 0L
    private var resumeOnFocus = false
    private var hasFocus = false
    private var foreground = false
    private var activePrepared = PreparedSpeech("", IntArray(0))
    private var preparedStart = 0
    private var preparedEnd = 0
    private var pipeline: NarrationPipeline? = null
    private var pipelineOptions: ListeningOptions? = null
    private var continuation: Job? = null
    private val automaticSpeed = AutomaticSpeed()
    private var listeningStart = 0L
    private var listeningSpeed = 1f
    private var captionIndex = -1
    private var readingCaption: MediaReadingCaption? = null
    private var lastMediaMetadata: Pair<String, String>? = null
    private var current = Playback()
        set(value) {
            if (field.playing && !value.playing && listeningStart > 0L) {
                recordListeningTime()
                listeningStart = 0L
            } else if (!field.playing && value.playing) {
                listeningStart = SystemClock.elapsedRealtime()
                listeningSpeed = value.effectiveSpeed
            }
            if (value.playing) listeningSpeed = value.effectiveSpeed
            field = value
            mutable.value = value
        }
    private val leaveForeground = Runnable {
        if (foreground && !current.playing && !current.loading) {
            stopForeground(STOP_FOREGROUND_DETACH)
            foreground = false
        }
    }
    private val timer = Runnable {
        current = current.copy(timerUntil = 0)
        pause()
    }
    private val initTimeout = Runnable {
        if (!ready) {
            initializationFailed = true
            if (current.loading && activeUtterance == null &&
                needsGoogleVoice())
                fail("Mesin TTS Android tidak merespons.")
        }
    }
    private val noisy = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) = pause()
    }

    override fun onCreate() {
        super.onCreate()
        audio = getSystemService(AudioManager::class.java)
        lock = getSystemService(PowerManager::class.java)
            .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "$packageName:reading")
            .apply { setReferenceCounted(false) }
        val attributes = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build()
        fun requestFor(gain: Int) = AudioFocusRequest.Builder(gain)
            .setAudioAttributes(attributes).setWillPauseWhenDucked(true)
            .setOnAudioFocusChangeListener({ change ->
                when (change) {
                    AudioManager.AUDIOFOCUS_LOSS_TRANSIENT, AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                        if (current.playing || current.loading) {
                            resumeOnFocus = true
                            pause(keepFocus = true)
                        }
                    }
                    AudioManager.AUDIOFOCUS_LOSS -> pause()
                    AudioManager.AUDIOFOCUS_GAIN -> if (resumeOnFocus) {
                        resumeOnFocus = false
                        startCurrent()
                    }
                }
            }, handler).build()
        exclusiveFocus = requestFor(AudioManager.AUDIOFOCUS_GAIN)
        duckingFocus = requestFor(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
        focus = exclusiveFocus
        ContextCompat.registerReceiver(this, noisy, IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY),
            ContextCompat.RECEIVER_NOT_EXPORTED)
        getSystemService(NotificationManager::class.java).createNotificationChannel(
            NotificationChannel(CHANNEL, "Pemutar Tuturium", NotificationManager.IMPORTANCE_LOW)
        )
        session = MediaSession(this, "Tuturium").apply {
            setSessionActivity(openApp())
            setCallback(object : MediaSession.Callback() {
                override fun onPlay() = startCurrent()
                override fun onPause() = pause()
                override fun onStop() = finish()
                override fun onSkipToPrevious() = seek(current.index - 1)
                override fun onSkipToNext() = seek(current.index + 1)
            }, handler)
            isActive = true
        }
        tts = TextToSpeech(this, { result ->
            handler.post {
                handler.removeCallbacks(initTimeout)
                ready = result == TextToSpeech.SUCCESS &&
                    runCatching { tts?.engines.orEmpty().any { it.name == GOOGLE_TTS_ENGINE } }
                        .getOrDefault(false)
                initializationFailed = !ready
                if (ready) {
                    runCatching { tts?.setAudioAttributes(attributes) }
                        .onFailure { android.util.Log.w("TuturiumPlayback", "TTS audio attributes unavailable", it) }
                    tts?.setOnUtteranceProgressListener(listener)
                    if (current.loading && document != null &&
                        needsGoogleVoice()) startCurrent()
                } else if (current.loading && needsGoogleVoice()) {
                    fail("Google TTS belum tersedia. Buka Pustaka Suara untuk memasangnya.")
                }
            }
        }, GOOGLE_TTS_ENGINE)
        handler.postDelayed(initTimeout, 15_000)
    }

    private fun needsGoogleVoice(): Boolean =
        OfflineCatalog.voice(ReadingSettings.read(this).voice) == null ||
            current.bookId?.let(translator::read)?.let { it.enabled && it.target != "id" } == true

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            PLAY -> {
                val id = intent.getStringExtra("book")
                if (id != null) open(id, intent.getIntExtra("index", -1), intent.getIntExtra("offset", -1))
                else if (document != null) startCurrent()
                else {
                    promote()
                    finish()
                }
            }
            PAUSE -> pause()
            STOP -> {
                val target = intent.getStringExtra("book")
                if (target == null || target == current.bookId) finish()
            }
            NEXT -> seek(current.index + 1)
            PREVIOUS -> seek(current.index - 1)
            SEEK -> seek(intent.getIntExtra("index", 0), offset = intent.getIntExtra("offset", 0).coerceAtLeast(0))
            VOLUME -> {
                val volume = ReadingSettings.read(this).volume
                runCatching { narrationEnhancer?.setTargetGain(narrationBoostMb(volume)) }
                offlineSession?.let {
                    it.settings = it.settings.copy(volume = volume)
                    offlineAudio.setVolume(volume)
                }
            }
            SETTINGS, RESET_SPEED_RAMP -> {
                val nextSettings = ReadingSettings.read(this)
                val nextOptions = ListeningOptions.read(this)
                automaticSpeed.configure(nextSettings.speed, nextOptions.autoRamp)
                if (intent.action == RESET_SPEED_RAMP) automaticSpeed.reset()
                val session = offlineSession
                current = current.copy(narrationSpeed = automaticSpeed.rate)
                if (!current.playing && !current.loading) {
                    if (current.bookId != null) current = current.copy(effectiveSpeed = automaticSpeed.rate)
                } else if (session != null && session.settings.voice == nextSettings.voice &&
                    session.options.copy(autoRamp = nextOptions.autoRamp) == nextOptions
                ) {
                    session.settings = nextSettings
                    session.options = nextOptions
                    applyOfflineRate(session)
                    offlineAudio.setVolume(nextSettings.volume)
                } else {
                    speechOffset = current.range?.first ?: speechOffset
                    stopUtterance()
                    startCurrent()
                }
            }
            TRANSLATION_CHANGED -> if (intent.getStringExtra("book") == current.bookId) {
                val resume = current.playing || current.loading
                stopUtterance()
                current.bookId?.let(translator::clearCheckpoint)
                translationOffset = 0
                current = current.copy(playing = false, loading = resume, translationStatus = null)
                if (resume) startCurrent() else publish()
            }
            RELOAD_LAYOUT -> if (intent.getStringExtra("book") == current.bookId) reloadLayout()
            TIMER -> setTimer(intent.getIntExtra("minutes", 0))
        }
        return START_NOT_STICKY
    }

    private fun open(id: String, index: Int, offset: Int = -1) {
        if (current.bookId == id && document != null) {
            if (index >= 0 && (index != current.index || offset >= 0 || current.completed))
                seek(index, keepPlaying = false, offset = offset.coerceAtLeast(0))
            startCurrent()
            return
        }
        if (current.total > 0 && !current.completed)
            persist(current.index, current.range?.first ?: speechOffset)
        stopUtterance()
        normalSpeedRetryPass = -1
        cachedVoices = emptyList()
        appliedVoiceName = null
        speechOffset = offset.coerceAtLeast(0)
        automaticSpeed.reset()
        layoutReloadPending = false
        document = null
        translationBook = null
        translationPaging = null
        translationOffset = 0
        captionIndex = -1
        readingCaption = null
        pipeline = null
        val ticket = ++request
        current = Playback(bookId = id, title = "Tuturium", loading = true, timerUntil = current.timerUntil)
        if (!promote()) return
        scope.launch {
            try {
                val (book, content, stamp) = withContext(Dispatchers.IO) {
                    val library = Library.get(this@ReadingService)
                    val book = library.book(id) ?: error("Dokumen sudah dihapus.")
                    Triple(book, library.narrationDocument(id, ListeningOptions.read(this@ReadingService).skipEnabled),
                        library.documentModifiedAt(id))
                }
                if (ticket != request) return@launch
                document = content
                translationBook = book
                translationStamp = stamp
                if (index >= 0 || book.position >= book.count) translator.clearCheckpoint(id)
                val start = (if (index >= 0) index else book.position.takeIf { it < book.count } ?: 0)
                    .coerceIn(0, content.passes.lastIndex)
                speechOffset = (if (offset >= 0) offset else if (start == book.position) book.wordOffset else 0)
                    .coerceIn(0, content.passes[start].text.lastIndex.coerceAtLeast(0))
                current = current.copy(title = book.title, index = start, offset = speechOffset,
                    total = content.passes.size, narrationSpeed = ReadingSettings.read(this@ReadingService).speed)
                persist(start, speechOffset)
                if (current.loading) startCurrent() else publish()
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                android.util.Log.e("TuturiumPlayback", "Document read failed", error)
                if (ticket == request) fail("Dokumen gagal dibuka. Coba impor ulang jika berkas rusak.")
            }
        }
    }

    /** Errors in a TTS engine must not crash the app or look like damaged PDF files. */
    private fun startCurrent() {
        try {
            startCurrentInternal()
        } catch (error: Exception) {
            android.util.Log.e("TuturiumPlayback", "Cannot start speech", error)
            val kind = error.javaClass.simpleName.take(45)
            fail("Gagal pada tahap $startupStage ($kind). Coba ulangi atau kirim pesan ini.")
        }
    }

    private fun startCurrentInternal() {
        if (offlineSession != null || layoutReloadPending || translationJob?.isActive == true) return
        startupStage = "menyiapkan dokumen"
        val document = document ?: return
        if (current.index !in document.passes.indices) return
        startupStage = "layanan audio"
        if (!promote()) return
        val settings = ReadingSettings.read(this)
        val translation = current.bookId?.let(translator::read)?.takeIf { it.enabled }
        val offline = OfflineCatalog.voice(settings.voice).takeIf {
            translation == null || translation.target == "id"
        }
        if (offline == null && initializationFailed) {
            fail("Google TTS belum siap. Buka Pustaka Suara dan periksa suara Indonesia.")
            return
        }
        if (offline == null && !ready) {
            current = current.copy(loading = true, error = null)
            publish()
            return
        }
        startupStage = "membaca pengaturan"
        val options = ListeningOptions.read(this)
        automaticSpeed.configure(settings.speed, options.autoRamp)
        startupStage = "menyiapkan teks"
        if (translation != null) {
            prepareTranslation(document, translation, settings, options, offline)
        } else {
            speakPrepared(document, settings, options, offline, preparePass(document, current.index, options))
        }
    }

    private fun prepareTranslation(document: ReadingDocument, translation: TranslationSettings,
        settings: ReadingSettings, options: ListeningOptions, offline: OfflineVoice?) {
        val book = translationBook ?: return
        val index = current.index
        val sourceWord = WordSelection(index, speechOffset)
        val retry = current.error != null
        current = current.copy(playing = false, loading = true, range = null, translationRange = null,
            translationStatus = "Menyiapkan bagian terjemahan…", error = null)
        publish()
        translationJob = scope.launch {
            try {
                val pages = translationPaging ?: translationPaging(this@ReadingService, book, document).also {
                    translationPaging = it
                }
                val page = pages.page(index, speechOffset)
                current = current.copy(translationStatus = "Menunggu terjemahan halaman ${page + 1}…")
                publish()
                val query = TranslationRequest(book.id, translationStamp, page, translation, options.translationFilters(),
                    PdfMarginStore.read(this@ReadingService, book.id).hashCode())
                val cursor = translator.audioBlock(query, document, pages, sourceWord, retry)
                val block = cursor.block
                translated = cursor
                val offset = maxOf(translationOffset, translator.resume(cursor, index)).coerceAtMost(block.text.length)
                translationOffset = offset
                current = current.copy(translationBlock = block.passes.first, translationStatus = null)
                translationJob = null
                val speech = prepareTranslatedNarration(block.text, translation.target)
                if (speech.text.isBlank() || speech.startAt(offset) < 0 || offset == block.text.length) {
                    advanceTranslation(cursor, current.effectiveSpeed)
                } else {
                    speakPrepared(document, settings, options, offline, speech)
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                translationJob = null
                fail((error as? TranslationUnavailable)?.message ?: "Terjemahan gagal. Ketuk putar untuk mencoba lagi.")
            }
        }
    }

    private fun speakPrepared(document: ReadingDocument, settings: ReadingSettings, options: ListeningOptions,
        offline: OfflineVoice?, prepared: PreparedSpeech) {
        val cursor = translated
        val from = prepared.startAt(if (cursor == null) speechOffset else translationOffset)
        if (prepared.text.isBlank() || from < 0) {
            speechOffset = 0
            if (current.index < current.total - 1) {
                val next = current.index + 1
                current = current.copy(index = next, offset = 0, range = null, playing = false, loading = true)
                val skipped = current
                handler.post { if (current === skipped) startCurrent() }
            } else completeBook()
            return
        }
        setCaptionSpeech(current.index, prepared)
        activePrepared = prepared
        preparedStart = from.coerceAtLeast(0)
        startupStage = "memilih suara Indonesia"
        if (offline == null) {
            val engine = tts ?: return
            if (cursor != null) {
                val language = cursor.request.settings.target
                val voices = engine.offlineVoices().filter {
                    it.locale.language == language || language == "id" && isIndonesian(it.locale.language)
                }
                val voice = voices.firstOrNull { it.name == settings.voice } ?: voices.firstOrNull()
                if (voice == null || appliedVoiceName != voice.name &&
                    runCatching { engine.setVoice(voice) }.getOrNull() != TextToSpeech.SUCCESS) {
                    fail("Suara ${translator.name(language)} offline belum tersedia di Google TTS.")
                    return
                }
                appliedVoiceName = voice.name
            } else {
                if (cachedVoices.isEmpty() || (settings.voice != null &&
                        cachedVoices.none { it.name == settings.voice })) {
                    cachedVoices = engine.indonesianCandidates()
                }
                val choice = resolveIndonesianVoice(cachedVoices, settings.voice)
                val defaultVoice = if (settings.voice == null && !options.matchLanguage) {
                    val language = java.util.Locale.getDefault().language
                    engine.voice?.takeIf { it.locale.language == language && !it.isNetworkConnectionRequired }
                        ?: engine.availableVoices().firstOrNull {
                            it.locale.language == language && !it.isNetworkConnectionRequired
                        }
                } else null
                val name = defaultVoice?.name ?: choice?.name
                if (name == null) {
                    fail("Google TTS tidak menyediakan suara Indonesia. Periksa Pustaka Suara.")
                    return
                }
                if (appliedVoiceName != name) {
                    val activated = if (defaultVoice != null) {
                        runCatching { engine.setVoice(defaultVoice) == TextToSpeech.SUCCESS }.getOrDefault(false)
                    } else engine.activateIndonesianVoice(checkNotNull(choice))
                    if (!activated) {
                        fail("Suara tidak dapat dipakai. Periksa data Google TTS.")
                        return
                    }
                    appliedVoiceName = name
                }
            }
        }
        // Unlike preview, the reader owns audio focus, a media notification and
        // a wakelock. An OEM exception in these optional components must not
        // prevent the same successfully previewed voice from speaking.
        startupStage = "fokus audio"
        val desiredFocus = if (options.mixWithMusic) duckingFocus else exclusiveFocus
        if (focus !== desiredFocus) {
            if (hasFocus) runCatching { audio.abandonAudioFocusRequest(focus) }
                .onFailure { android.util.Log.w("TuturiumPlayback", "Abandon focus failed", it) }
            hasFocus = false
            focus = desiredFocus
        }
        if (!hasFocus) {
            val focusResult = runCatching { audio.requestAudioFocus(focus) }
                .onFailure { android.util.Log.w("TuturiumPlayback", "Audio focus request failed", it) }
                .getOrNull()
            when (focusResult) {
                AudioManager.AUDIOFOCUS_REQUEST_GRANTED -> hasFocus = true
                AudioManager.AUDIOFOCUS_REQUEST_FAILED -> {
                    fail("Audio sedang dipakai aplikasi lain. Coba tutup audio lain atau aktifkan Padukan dengan Musik.")
                    return
                }
                null -> {
                    // Some OEM audio services throw instead of returning a
                    // result. Google TTS can still speak without owning focus.
                    hasFocus = false
                }
            }
        }
        startupStage = "mengatur suara"
        val requestedSpeed = if (normalSpeedRetryPass == current.index) 1f
            else automaticSpeed.rate
        if (offline != null) {
            startOffline(document, offline, settings, options, prepared, from)
            return
        }
        val engine = tts ?: return
        val usableSpeed = runCatching {
            if (engine.setSpeechRate(requestedSpeed) == TextToSpeech.SUCCESS) requestedSpeed
            else if (engine.setSpeechRate(1f) == TextToSpeech.SUCCESS) 1f else requestedSpeed
        }.onFailure { android.util.Log.w("TuturiumPlayback", "Set speech rate failed", it) }
            .getOrDefault(1f)
        runCatching { engine.setPitch(settings.pitch) }
            .onFailure { android.util.Log.w("TuturiumPlayback", "Set TTS pitch failed", it) }
        googlePaceProfile = if (cursor == null) PaceProfile.forPlayback(settings, options, usableSpeed)
            else PaceProfile("translation:${cursor.request.settings.target}:$appliedVoiceName:$usableSpeed")
        current = current.copy(playing = false, loading = true, completed = false,
            effectiveSpeed = usableSpeed, narrationSpeed = automaticSpeed.rate, range = null, error = null)
        enqueueGoogleSegment(engine, settings.volume)
    }

    private fun enqueueGoogleSegment(engine: TextToSpeech, volume: Float) {
        startupStage = "mengaktifkan pemutar"
        val token = (++utterance).toString()
        activeUtterance = token
        utteranceAudio.reset(token)
        preparedEnd = activePrepared.endWithin(preparedStart, TextToSpeech.getMaxSpeechInputLength())
        runCatching { lock.acquire(300_000) }
            .onFailure { android.util.Log.w("TuturiumPlayback", "WakeLock unavailable", it) }
        startupStage = "mengirim teks ke Google TTS"
        val sessionId = narrationSessionId
        runCatching { narrationEnhancer?.setTargetGain(narrationBoostMb(volume)) }
        val result = runCatching {
            engine.speak(activePrepared.text.substring(preparedStart, preparedEnd),
                TextToSpeech.QUEUE_FLUSH, android.os.Bundle().apply {
                    putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, volume)
                    if (sessionId != null) putInt(TextToSpeech.Engine.KEY_PARAM_SESSION_ID, sessionId)
                }, token)
        }.onFailure { android.util.Log.e("TuturiumPlayback", "Google TTS speak exception", it) }
            .getOrDefault(TextToSpeech.ERROR)
        if (result == TextToSpeech.ERROR) {
            if (!retryAtNormalSpeed(TextToSpeech.ERROR)) {
                fail("Google TTS menolak pembacaan. Periksa koneksi dan coba pratinjau suara lainnya.")
            }
        } else {
            startupStage = "memperbarui pemutar"
            publish()
        }
    }

    private fun preparePass(document: ReadingDocument, index: Int, options: ListeningOptions): PreparedSpeech {
        if (pipelineOptions != options || pipeline == null) {
            pipeline = NarrationPipeline(document, options)
            pipelineOptions = options
        }
        return checkNotNull(pipeline).prepare(index)
    }

    private fun prefetchTranslation() {
        val cursor = translated ?: return
        val pages = translationPaging ?: return
        val profile = googlePaceProfile ?: return
        val prepared = translator.latestPage(cursor.request) ?: cursor.page
        if (!prepared.complete) return // Finish the current page before speculative work.
        val words = countDocumentWords(cursor.block.text.drop(translationOffset)) +
            prepared.readyAfter(cursor.block).sumOf { countDocumentWords(it.text) }
        val elapsed = (SystemClock.elapsedRealtime() - translationRangeAt).coerceAtLeast(0L)
        val speed = current.effectiveSpeed.coerceAtLeast(.5f)
        val wordMs = ReadingPace.millisPerWord(this, profile) / speed
        val remaining = (words * wordMs - elapsed).coerceAtLeast(0.0)
        document?.let { translator.prefetchForAudio(cursor, it, pages, remaining, wordMs, speed) }
    }

    private fun monitorTranslationRunway() {
        if (translated == null) return
        translationRangeAt = SystemClock.elapsedRealtime()
        prefetchTranslation()
        if (translationLookahead?.isActive == true) return
        translationLookahead = scope.launch {
            while (translated != null && current.playing) {
                kotlinx.coroutines.delay(900)
                if (current.playing) prefetchTranslation()
            }
        }
    }

    private fun advanceTranslation(cursor: TranslationCursor, speed: Float, utteranceId: String? = null) {
        val next = cursor.page.nextAfter(cursor.block)
            ?: translationPaging?.let { pages -> pages.next(cursor.request.page)?.let(pages::firstWord) }
            ?: WordSelection(cursor.block.passes.last + 1, 0)
        val finished = current.index
        translationOffset = cursor.block.text.length
        translator.checkpoint(cursor, finished, translationOffset)
        current = current.copy(translationRange = null)
        val advance = Runnable {
            if (current.index != finished || translated !== cursor ||
                utteranceId != null && activeUtterance != utteranceId) return@Runnable
            translated = null
            translationOffset = 0
            if (next.passIndex >= current.total) {
                completeBook()
                return@Runnable
            }
            speechOffset = next.offset
            normalSpeedRetryPass = -1
            current = current.copy(index = next.passIndex, offset = next.offset, range = null, translationBlock = null)
            persist(next.passIndex, next.offset)
            startCurrent()
        }
        val extra = if (cursor.block.text.isBlank() || utteranceId == null) 0 else document
            ?.pauseAfter(cursor.block.passes.last, ListeningOptions.read(this))?.extraMs ?: 0
        if (extra > 0) handler.postDelayed(advance, (extra / speed.coerceAtLeast(.5f)).toLong())
        else handler.post(advance)
    }

    private fun reloadLayout() {
        val id = current.bookId ?: return
        if (document == null) return
        speechOffset = current.range?.first ?: speechOffset
        val resume = current.playing || current.loading
        stopUtterance()
        val ticket = ++request
        layoutReloadPending = true
        translationOffset = 0
        current = current.copy(playing = false, loading = resume)
        scope.launch {
            try {
                val updated = withContext(Dispatchers.IO) {
                    Library.get(this@ReadingService).narrationDocument(id,
                        ListeningOptions.read(this@ReadingService).skipEnabled)
                }
                if (ticket != request) return@launch
                document = updated
                layoutReloadPending = false
                pipeline = null
                translationPaging = null
                if (current.loading) startCurrent()
                else if (!current.completed) seek(current.index, keepPlaying = false, offset = speechOffset)
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                if (ticket == request) {
                    layoutReloadPending = false
                    fail("Area bacaan PDF belum dapat dimuat.")
                }
            }
        }
    }

    private fun applyOfflineRate(session: OfflineSession) {
        val speed = automaticSpeed.rate
        if (current.playing && current.effectiveSpeed != speed) recordListeningTime()
        offlineAudio.setRate(speed, session.settings.pitch)
        current = current.copy(effectiveSpeed = speed, narrationSpeed = speed)
    }

    private fun startOffline(
        document: ReadingDocument, voice: OfflineVoice, settings: ReadingSettings, options: ListeningOptions,
        initial: PreparedSpeech, offset: Int
    ) {
        val session = OfflineSession(settings, options)
        offlineSession = session
        val startIndex = current.index
        val paceProfile = PaceProfile.forPlayback(settings, options, 1f)
        val first = initial.from(offset)
        val passagesPipeline = NarrationPipeline(document, options)
        val cursor = translated
        val firstSourceOffset = speechOffset
        val passages = sequence {
            val initialPause = document.pauseAfter(cursor?.block?.passes?.last ?: startIndex, options)
            yield(OfflinePass(startIndex, first, initialPause.totalMs, initialPause.extraMs, cursor,
                firstSourceOffset, if (cursor == null && voice.model == OfflineCatalog.LIBRA)
                    libraContextForPass(document, startIndex) else null))
            if (cursor == null) {
                for (index in startIndex + 1 until document.passes.size) {
                    val speech = passagesPipeline.prepare(index)
                    if (speech.text.isNotBlank()) {
                        val pause = document.pauseAfter(index, options)
                        yield(OfflinePass(index, speech, pause.totalMs, pause.extraMs, styleContext =
                            if (voice.model == OfflineCatalog.LIBRA) libraContextForPass(document, index) else null))
                    }
                }
            }
        }
        var produced = cursor
        suspend fun supplyTranslation(urgent: Boolean): OfflinePass? {
            val paging = checkNotNull(translationPaging)
            while (true) {
                val previous = checkNotNull(produced)
                val followingPage = paging.next(previous.request.page)
                val next = previous.page.nextAfter(previous.block)
                    ?: followingPage?.let(paging::firstWord)
                    ?: return null
                val request = previous.request.copy(page = paging.page(next.passIndex, next.offset))
                val upcoming = translator.audioBlock(request, document, paging, next, queued = true, urgent = urgent)
                produced = upcoming
                val speech = prepareTranslatedNarration(upcoming.block.text, request.settings.target)
                if (speech.text.isBlank()) continue
                val pause = document.pauseAfter(upcoming.block.passes.last, options)
                return OfflinePass(next.passIndex, speech, pause.totalMs, pause.extraMs, upcoming, next.offset)
            }
        }
        val nextTranslatedPass = if (cursor == null) null else ::supplyTranslation
        if (cursor != null) googlePaceProfile = paceProfile
        val speed = automaticSpeed.rate
        current = current.copy(playing = false, loading = true, completed = false,
            effectiveSpeed = speed, narrationSpeed = speed, range = null, error = null)
        runCatching { lock.acquire(300_000) }
        publish()
        offlineAudio.play(scope, voice, passages, speed, settings.pitch, volume = settings.volume,
            onPass = { pass ->
                if (cursor == null) {
                    speechOffset = pass.speech.offsets.first()
                    current = current.copy(index = pass.index, offset = speechOffset, range = null)
                } else {
                    val audible = checkNotNull(pass.translation)
                    translated = audible
                    translator.markAudible(audible.request)
                    translationOffset = pass.speech.offsets.first()
                    translationRangeAt = SystemClock.elapsedRealtime()
                    speechOffset = pass.sourceOffset
                    current = current.copy(index = pass.index, offset = speechOffset, range = null,
                        translationBlock = audible.block.passes.first, translationRange = null)
                    translator.checkpoint(audible, current.index, translationOffset)
                }
                setCaptionSpeech(pass.index, pass.speech)
                refreshMediaCaption()
                applyOfflineRate(session)
                persist(pass.index, speechOffset)
                runCatching { lock.acquire(300_000) }
            },
            onSpoken = { pass, audioMs ->
                val words = countDocumentWords(pass.speech.text)
                val rate = current.effectiveSpeed
                val context = applicationContext
                ReadingPace.record(context, paceProfile, words, (audioMs - pass.extraPauseMs).toDouble())
                automaticSpeed.spoken(words)
                positionWrites.launch { ListeningStats.recordUtterance(context, words, rate) }
            },
            onRange = { range ->
                if (cursor == null) current = current.copy(range = range, offset = range.first)
                else {
                    translationOffset = range.first
                    translationRangeAt = SystemClock.elapsedRealtime()
                    current = current.copy(translationRange = range)
                }
                refreshMediaCaption()
                val now = SystemClock.elapsedRealtime()
                if (now - lastCheckpoint >= 2_000L) {
                    lastCheckpoint = now
                    val activeTranslation = translated
                    if (activeTranslation == null) persist(current.index, range.first)
                    else {
                        translator.checkpoint(activeTranslation, current.index, translationOffset)
                    }
                }
            },
            onRendering = { rendering ->
                current = current.copy(playing = rendering, loading = !rendering)
                publish()
            },
            onDone = {
                offlineSession = null
                completeBook()
            },
            onError = { error ->
                fail(if (error is TranslationUnavailable) error.message.orEmpty()
                    else "Suara offline gagal: " + error.message.orEmpty())
            },
            nextTranslatedPass = nextTranslatedPass,
            onTranslationLookahead = { pass, readyMs, rate ->
                val upcoming = pass.translation
                val pages = translationPaging
                if (upcoming != null && pages != null) {
                    val wordMs = ReadingPace.millisPerWord(this, paceProfile) / rate
                    translator.prefetchForAudio(upcoming, document, pages, readyMs, wordMs, rate)
                }
            }
        )
    }

    private fun seek(index: Int, keepPlaying: Boolean = true, offset: Int = 0) {
        if (document == null) return
        val next = index.coerceIn(0, current.total - 1)
        val active = keepPlaying && (current.playing || current.loading)
        stopUtterance()
        current.bookId?.let(translator::clearCheckpoint)
        translationOffset = 0
        normalSpeedRetryPass = -1
        speechOffset = offset.coerceIn(0,
            (document?.passes?.getOrNull(next)?.text?.lastIndex ?: 0).coerceAtLeast(0))
        current = current.copy(index = next, offset = speechOffset, completed = false, range = null,
            translationStatus = null, error = null)
        persist(next, speechOffset)
        if (active) startCurrent() else {
            document?.let { doc ->
                doc.passes.getOrNull(next)?.let {
                    setCaptionSpeech(next, preparePass(doc, next, ListeningOptions.read(this)))
                }
            }
            publish()
        }
    }

    private val listener = object : UtteranceProgressListener() {
        override fun onBeginSynthesis(utteranceId: String?, sampleRateInHz: Int, audioFormat: Int,
            channelCount: Int) = utteranceAudio.begin(utteranceId, sampleRateInHz, audioFormat, channelCount)

        override fun onAudioAvailable(utteranceId: String?, audio: ByteArray) =
            utteranceAudio.add(utteranceId, audio.size)

        override fun onStart(utteranceId: String?) {
            handler.post {
                if (utteranceId != null && utteranceId == activeUtterance) {
                    current = current.copy(playing = true, loading = false)
                    publish()
                    monitorTranslationRunway()
                }
            }
        }

        override fun onRangeStart(utteranceId: String?, start: Int, end: Int, frame: Int) {
            handler.post {
                if (utteranceId != null && utteranceId == activeUtterance && start >= 0 && end > start) {
                    val mappedStart = activePrepared.offsets.getOrNull(preparedStart + start)
                    val mappedEnd = activePrepared.ends.getOrNull(preparedStart + end - 1)
                    if (mappedStart != null && mappedEnd != null) {
                        translated?.let { cursor ->
                            translationOffset = mappedStart
                            translationRangeAt = SystemClock.elapsedRealtime()
                            current = current.copy(translationRange = mappedStart..mappedEnd)
                            refreshMediaCaption()
                            val now = SystemClock.elapsedRealtime()
                            if (now - translationCheckpointAt >= 1_000L) {
                                translationCheckpointAt = now
                                translator.checkpoint(cursor, current.index, translationOffset)
                            }
                            return@post
                        }
                        current = current.copy(range = mappedStart..mappedEnd, offset = mappedStart)
                        refreshMediaCaption()
                        val now = SystemClock.elapsedRealtime()
                        if (now - lastCheckpoint >= 2000L) {
                            lastCheckpoint = now
                            persist(current.index, mappedStart)
                        }
                    }
                }
            }
        }

        override fun onDone(utteranceId: String?) {
            handler.post {
                if (utteranceId == null || utteranceId != activeUtterance) return@post
                val words = countDocumentWords(activePrepared.text.substring(preparedStart, preparedEnd))
                val speed = current.effectiveSpeed
                val context = applicationContext
                val audioMs = utteranceAudio.finish(utteranceId)
                val profile = googlePaceProfile
                if (audioMs != null && profile != null) {
                    ReadingPace.record(context, profile, words, audioMs * speed)
                }
                positionWrites.launch { ListeningStats.recordUtterance(context, words, speed) }
                automaticSpeed.spoken(words)
                runCatching { if (lock.isHeld) lock.release() }
                    .onFailure { android.util.Log.w("TuturiumPlayback", "Release wakelock failed", it) }
                if (preparedEnd < activePrepared.text.length) {
                    preparedStart = preparedEnd
                    translated?.let { cursor ->
                        translationOffset = activePrepared.offsets[preparedStart]
                        translator.checkpoint(cursor, current.index, translationOffset)
                        current = current.copy(translationRange = null)
                        tts?.let { enqueueGoogleSegment(it, ReadingSettings.read(this@ReadingService).volume) }
                        return@post
                    }
                    speechOffset = activePrepared.offsets[preparedStart]
                    current = current.copy(range = null, offset = speechOffset)
                    persist(current.index, speechOffset)
                    tts?.let { enqueueGoogleSegment(it, ReadingSettings.read(this@ReadingService).volume) }
                    return@post
                }
                translated?.let {
                    advanceTranslation(it, speed, utteranceId)
                    return@post
                }
                if (current.index + 1 < current.total) {
                    normalSpeedRetryPass = -1
                    speechOffset = 0
                    val extra = document?.pauseAfter(current.index, ListeningOptions.read(this@ReadingService))
                        ?.extraMs ?: 0
                    val finishedIndex = current.index
                    val advance = Runnable {
                        if (current.index == finishedIndex && activeUtterance == utteranceId &&
                            (current.playing || current.loading)) {
                            current = current.copy(index = current.index + 1, offset = 0, range = null)
                            persist(current.index)
                            startCurrent()
                        }
                    }
                    if (extra > 0) handler.postDelayed(advance, (extra / speed.coerceAtLeast(0.5f)).toLong())
                    else advance.run()
                } else completeBook()
            }
        }

        @Deprecated("Required by the Android listener")
        override fun onError(utteranceId: String?) {
            reportSpeechError(utteranceId, TextToSpeech.ERROR)
        }

        override fun onError(utteranceId: String?, errorCode: Int) {
            reportSpeechError(utteranceId, errorCode)
        }
    }

    private fun completeBook() {
        persist(current.total)
        translated = null
        current.bookId?.let(translator::clearCheckpoint)
        translationOffset = 0
        normalSpeedRetryPass = -1
        speechOffset = 0
        current = current.copy(index = 0, offset = 0, completed = true, range = null)
        pause()
        val completed = current
        continuation = scope.launch {
            val next = withContext(positionDispatcher) {
                var result: String? = null
                for (attempt in 0 until 50) {
                    val candidate = BookActions.dequeue(applicationContext) ?: break
                    if (Library.get(applicationContext).book(candidate) != null) {
                        result = candidate
                        break
                    }
                }
                result
            }
            if (next != null && current == completed) open(next, -1)
        }
    }

    private fun recordListeningTime() {
        if (listeningStart == 0L) return
        val now = SystemClock.elapsedRealtime()
        val elapsed = now - listeningStart
        val speed = listeningSpeed
        val context = applicationContext
        listeningStart = now
        positionWrites.launch { ListeningStats.recordDuration(context, elapsed, speed) }
    }

    /** Retry only genuine synthesis errors: a successful 1× preview may not
     * support the user's faster reader rate. Never loop on connectivity errors. */
    private fun retryAtNormalSpeed(code: Int): Boolean {
        val recoverable = code !in setOf(
            TextToSpeech.ERROR_NETWORK, TextToSpeech.ERROR_NETWORK_TIMEOUT,
            TextToSpeech.ERROR_NOT_INSTALLED_YET)
        if (!shouldRetrySpeechAtNormalSpeed(current.effectiveSpeed,
                normalSpeedRetryPass == current.index, recoverable)) return false
        normalSpeedRetryPass = current.index
        speechOffset = current.range?.first ?: speechOffset
        android.util.Log.w("TuturiumPlayback", "Retrying pass at 1x after TTS error $code")
        stopUtterance()
        current = current.copy(playing = false, loading = true, range = null, error = null)
        handler.post { if (current.loading) startCurrent() }
        return true
    }

    private fun reportSpeechError(id: String?, code: Int) {
        handler.post {
            if (id != null && id == activeUtterance) {
                if (retryAtNormalSpeed(code)) return@post
                val message = when (code) {
                    TextToSpeech.ERROR_NOT_INSTALLED_YET -> "Suara Google TTS belum diunduh."
                    TextToSpeech.ERROR_NETWORK, TextToSpeech.ERROR_NETWORK_TIMEOUT ->
                        "Suara Indonesia online tidak tersedia. Periksa koneksi atau pilih suara offline."
                    else -> "Google TTS gagal membacakan teks. Coba ganti suara di Pustaka Suara."
                }
                android.util.Log.e("TuturiumPlayback", "TTS error code $code")
                fail(message)
            }
        }
    }

    private fun persist(index: Int, offset: Int = 0) {
        val id = current.bookId ?: return
        val context = applicationContext
        positionWrites.launch {
            runCatching { Library.get(context).position(id, index, offset) }
                .onFailure { android.util.Log.e("TuturiumPlayback", "Position save failed", it) }
        }
    }

    private fun pause(keepFocus: Boolean = false) {
        speechOffset = current.range?.first ?: speechOffset
        if (current.total > 0 && !current.completed) persist(current.index, speechOffset)
        stopUtterance()
        if (!keepFocus) {
            resumeOnFocus = false
            if (hasFocus) runCatching { audio.abandonAudioFocusRequest(focus) }
                .onFailure { android.util.Log.w("TuturiumPlayback", "Abandon focus failed", it) }
            hasFocus = false
        }
        current = current.copy(playing = false, loading = false)
        handler.removeCallbacks(leaveForeground)
        if (foreground && !keepFocus) handler.postDelayed(leaveForeground, 60_000)
        publish()
    }

    private fun stopUtterance() {
        translated?.let { translator.checkpoint(it, current.index, translationOffset) }
        translator.releaseAudio()
        translationJob?.cancel()
        translationJob = null
        translationLookahead?.cancel()
        translationLookahead = null
        translated = null
        current = current.copy(translationBlock = null, translationRange = null, translationStatus = null)
        activeUtterance = null
        utteranceAudio.reset(null)
        googlePaceProfile = null
        offlineSession = null
        offlineAudio.stop()
        runCatching { tts?.stop() }.onFailure {
            android.util.Log.w("TuturiumPlayback", "TTS stop failed", it)
        }
        runCatching { if (lock.isHeld) lock.release() }
            .onFailure { android.util.Log.w("TuturiumPlayback", "Release wakelock failed", it) }
    }

    private fun setTimer(minutes: Int) {
        handler.removeCallbacks(timer)
        val delay = minutes.coerceIn(0, 120) * 60_000L
        current = current.copy(timerUntil = if (delay > 0) SystemClock.elapsedRealtime() + delay else 0)
        if (delay > 0) handler.postDelayed(timer, delay)
    }

    private fun fail(message: String) {
        current = current.copy(error = message)
        runCatching { pause() }.onFailure {
            android.util.Log.e("TuturiumPlayback", "Failed to pause after playback error", it)
            current = current.copy(playing = false, loading = false, error = message)
        }
    }

    private fun finish() {
        pause()
        continuation?.cancel()
        continuation = null
        getSystemService(NotificationManager::class.java).cancel(NOTIFICATION)
        stopSelf()
    }

    private fun promote(): Boolean {
        handler.removeCallbacks(leaveForeground)
        if (foreground) return true
        return try {
            val type = if (Build.VERSION.SDK_INT >= 29) ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK else 0
            ServiceCompat.startForeground(this, NOTIFICATION, notification(), type)
            foreground = true
            true
        } catch (error: Exception) {
            android.util.Log.e("TuturiumPlayback", "Could not start foreground media service", error)
            current = current.copy(playing = false, loading = false,
                error = "Pemutar audio diblokir Android. Buka Tuturium dan coba lagi.")
            getSystemService(NotificationManager::class.java).cancel(NOTIFICATION)
            stopSelf()
            false
        }
    }

    private fun setCaptionSpeech(index: Int, speech: PreparedSpeech) {
        captionIndex = index
        readingCaption = MediaReadingCaption(speech)
    }

    private fun mediaCaptionText(): String {
        if (current.completed) return "Bacaan selesai"
        if (captionIndex == current.index) {
            readingCaption?.at(if (translated != null) translationOffset else current.offset)?.takeIf { it.isNotBlank() }?.let { return it }
        }
        return if (current.loading) current.translationStatus ?: "Menyiapkan suara"
            else if (current.total > 0) "Bagian ${current.index + 1} dari ${current.total}"
            else "Pemutar dokumen"
    }

    private fun updateMediaMetadata(): Boolean {
        val title = current.title.ifBlank { "Tuturium" }
        val caption = mediaCaptionText()
        val next = title to caption
        if (next == lastMediaMetadata) return false
        session.setMetadata(MediaMetadata.Builder()
            .putString(MediaMetadata.METADATA_KEY_TITLE, title)
            .putString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE, title)
            .putString(MediaMetadata.METADATA_KEY_ARTIST, caption)
            .putString(MediaMetadata.METADATA_KEY_DISPLAY_SUBTITLE, caption)
            .build())
        lastMediaMetadata = next
        return true
    }

    @SuppressLint("NotificationPermission")
    private fun refreshMediaCaption() {
        if (current.bookId == null || !foreground) return
        runCatching {
            // On Android 13+ System UI reads the MediaSession metadata directly.
            // Older systems need refreshed MediaStyle notification content as well.
            if (updateMediaMetadata() && Build.VERSION.SDK_INT < 33) {
                getSystemService(NotificationManager::class.java).notify(NOTIFICATION, notification())
            }
        }.onFailure { android.util.Log.w("TuturiumPlayback", "Media caption update failed", it) }
    }

    // Android exempts MediaStyle notifications backed by an active media session.
    @SuppressLint("NotificationPermission")
    private fun publish() {
        if (current.bookId == null) return
        runCatching {
        val state = when {
            current.loading -> PlaybackState.STATE_BUFFERING
            current.playing -> PlaybackState.STATE_PLAYING
            else -> PlaybackState.STATE_PAUSED
        }
        updateMediaMetadata()
        session.setPlaybackState(PlaybackState.Builder().setActions(
            PlaybackState.ACTION_PLAY or PlaybackState.ACTION_PAUSE or PlaybackState.ACTION_PLAY_PAUSE or
                PlaybackState.ACTION_SKIP_TO_NEXT or PlaybackState.ACTION_SKIP_TO_PREVIOUS or PlaybackState.ACTION_STOP
        ).setState(state, PlaybackState.PLAYBACK_POSITION_UNKNOWN, if (current.playing) 1f else 0f).build())
        getSystemService(NotificationManager::class.java).notify(NOTIFICATION, notification())
        }.onFailure { android.util.Log.e("TuturiumPlayback", "Media notification failed", it) }
    }

    private fun openApp(): PendingIntent = PendingIntent.getActivity(
        this, 10, Intent(this, MainActivity::class.java).setAction(OPEN_PLAYER)
            .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
    )

    private fun action(icon: Int, label: String, action: String): Notification.Action {
        val intent = Intent(this, ReadingService::class.java).setAction(action)
        val flags = PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        val pending = if (action == PLAY) PendingIntent.getForegroundService(this, 0, intent, flags)
            else PendingIntent.getService(this, 0, intent, flags)
        return Notification.Action.Builder(android.graphics.drawable.Icon.createWithResource(this, icon), label, pending).build()
    }

    private fun notification(): Notification = Notification.Builder(this, CHANNEL)
        .setSmallIcon(R.drawable.status_audio)
        .setContentTitle(current.title.ifBlank { "Tuturium" })
        .setContentText(mediaCaptionText())
        .setContentIntent(openApp())
        .setOnlyAlertOnce(true)
        .setVisibility(Notification.VISIBILITY_PUBLIC)
        .setOngoing(current.playing || current.loading)
        .setStyle(Notification.MediaStyle().setMediaSession(session.sessionToken).setShowActionsInCompactView(0, 1, 2))
        .addAction(action(android.R.drawable.ic_media_previous, "Sebelumnya", PREVIOUS))
        .addAction(if (current.playing || current.loading) action(android.R.drawable.ic_media_pause, "Jeda", PAUSE)
            else action(android.R.drawable.ic_media_play, "Putar", PLAY))
        .addAction(action(android.R.drawable.ic_media_next, "Selanjutnya", NEXT))
        .addAction(action(android.R.drawable.ic_menu_close_clear_cancel, "Tutup pemutar", STOP))
        .build()

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        recordListeningTime()
        if (current.total > 0 && !current.completed) persist(current.index, current.range?.first ?: speechOffset)
        stopUtterance()
        if (hasFocus) runCatching { audio.abandonAudioFocusRequest(focus) }
        unregisterReceiver(noisy)
        tts?.shutdown()
        narrationEnhancer?.release()
        session.release()
        scope.cancel()
        getSystemService(NotificationManager::class.java).cancel(NOTIFICATION)
        mutable.value = Playback(error = current.error)
        super.onDestroy()
    }

    companion object {
        const val OPEN_PLAYER = "id.tuturium.app.OPEN_PLAYER"
        const val PLAY = "PLAY"
        const val PAUSE = "PAUSE"
        const val STOP = "STOP"
        const val NEXT = "NEXT"
        const val PREVIOUS = "PREVIOUS"
        const val SEEK = "SEEK"
        const val TIMER = "TIMER"
        const val SETTINGS = "SETTINGS"
        internal const val TRANSLATION_CHANGED = "TRANSLATION_CHANGED"
        internal const val RELOAD_LAYOUT = "RELOAD_LAYOUT"
        internal const val RESET_SPEED_RAMP = "RESET_SPEED_RAMP"
        const val VOLUME = "VOLUME"
        private const val CHANNEL = "reading"
        private const val NOTIFICATION = 41
        internal val positionDispatcher = Dispatchers.IO.limitedParallelism(1)
        private val positionWrites = CoroutineScope(SupervisorJob() + positionDispatcher)
        private val mutable = MutableStateFlow(Playback())
        val state = mutable.asStateFlow()
        val chromeState = state.map { it.copy(range = null, translationRange = null, timerUntil = 0L, effectiveSpeed = 1f) }.distinctUntilChanged()

        fun command(context: Context, action: String, book: String? = null,
            index: Int = -1, minutes: Int = 0, offset: Int = -1): Boolean {
            val intent = Intent(context, ReadingService::class.java).setAction(action)
                .putExtra("book", book).putExtra("index", index).putExtra("minutes", minutes)
                .putExtra("offset", offset)
            return try {
                if (action == PLAY) ContextCompat.startForegroundService(context, intent)
                else context.startService(intent)
                true
            } catch (error: Exception) {
                android.util.Log.e("TuturiumPlayback", "Cannot send $action to service", error)
                false
            }
        }
    }
}
