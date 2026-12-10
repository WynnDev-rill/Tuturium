package id.tuturium.app

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.PowerManager
import android.os.SystemClock
import android.util.AtomicFile
import com.google.mlkit.nl.languageid.LanguageIdentification
import java.io.File
import java.security.MessageDigest
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import kotlin.coroutines.resume

internal data class TranslationRequest(
    val bookId: String,
    val stamp: Long,
    val page: Int,
    val settings: TranslationSettings,
    val options: ListeningOptions,
    val layoutRevision: Int
)

internal class TranslationUnavailable(message: String) : Exception(message)

internal class Translation private constructor(private val context: Context) {
    private val app = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val worker = Mutex()
    private val prefs = context.getSharedPreferences("translation", Context.MODE_PRIVATE)
    private val changesMutable = MutableStateFlow(0)
    val changes = changesMutable.asStateFlow()
    // Publish only real worker activity, not merely an incomplete viewport.
    private val workingMutable = MutableStateFlow<TranslationRequest?>(null)
    val working = workingMutable.asStateFlow()
    private val engineMutable = MutableStateFlow(
        TranslationEngine.entries.firstOrNull { it.name == prefs.getString("engine", null) } ?: TranslationEngine.CPU
    )
    val engine = engineMutable.asStateFlow()
    private val engineStatusMutable = MutableStateFlow<TranslationEngineStatus?>(null)
    val engineStatus = engineStatusMutable.asStateFlow()

    fun selectEngine(value: TranslationEngine) {
        prefs.edit().putString("engine", value.name).apply()
        engineMutable.value = value
    }

    fun generatedTokens(): Int? = if (nativeActive) runCatching { NativeTranslation.generatedTokens() }.getOrNull() else null

    val languages: Map<String, String> by lazy {
        context.assets.open("translation/languages.tsv").bufferedReader().useLines { lines ->
            lines.associate { line -> line.substringBefore('\t') to line.substringAfter('\t') }
        }
    }
    private val identifier by lazy { LanguageIdentification.getClient() }
    private val detection = Mutex()
    private val detected = linkedMapOf<Pair<String, Long>, String?>()
    private val cacheDir = File(context.noBackupFilesDir, "translation-cache")
    private val pages = object : LinkedHashMap<TranslationRequest, TranslatedPage>(9, .75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<TranslationRequest, TranslatedPage>?): Boolean =
            size > 8
    }
    private var loading: Work? = null
    private var idle: Job? = null
    private var handle = 0L
    private var engineSetting: TranslationEngine? = null
    private var activeEngine = TranslationEngine.CPU
    private val interruptedEngine = prefs.getString("engineStarting", null)
    private val failedEngines = mutableSetOf<TranslationEngine>()
    @Volatile private var nativeActive = false
    @Volatile private var inferenceMsPerChar: Double? = null
    private var audioRequest: TranslationRequest? = null
    private val power = context.getSystemService(PowerManager::class.java)
    val model = TranslationModel(context, ::unload)

    private data class Progress(
        val page: TranslatedPage? = null,
        val error: TranslationUnavailable? = null,
        val cancelled: Boolean = false
    ) {
        val terminal get() = cancelled || error != null || page?.complete == true
    }

    private data class Work(
        val request: TranslationRequest,
        var speculative: Boolean,
        val priority: MutableStateFlow<WordSelection?>,
        val progress: MutableStateFlow<Progress>,
        val job: Job
    )

    init {
        prefs.edit().remove("engineStarting").apply()
        if (Build.VERSION.SDK_INT >= 29) {
            power.addThermalStatusListener(context.mainExecutor) { status ->
                if (status >= PowerManager.THERMAL_STATUS_MODERATE && loading?.speculative == true)
                    cancelPending()
            }
        }
    }

    fun read(id: String): TranslationSettings = TranslationSettings(
        enabled = prefs.getBoolean("$id.enabled", false),
        target = prefs.getString("$id.target", "id") ?: "id",
        sourceOverride = prefs.getString("$id.source", null)
    )

    fun write(id: String, value: TranslationSettings) {
        prefs.edit().putBoolean("$id.enabled", value.enabled).putString("$id.target", value.target)
            .putString("$id.source", value.sourceOverride).apply()
        releaseAudio()
        cancelPending()
        changesMutable.value++
    }

    fun name(code: String): String = Locale.forLanguageTag(code).getDisplayLanguage(Locale.forLanguageTag("id"))
        .takeUnless { it.isBlank() || it == code }?.replaceFirstChar { it.titlecase(Locale.forLanguageTag("id")) }
        ?: languages[code] ?: code

    suspend fun source(id: String, stamp: Long, document: ReadingDocument, settings: TranslationSettings): String? {
        settings.sourceOverride?.let { return it }
        return detection.withLock {
            val key = id to stamp
            if (detected.containsKey(key)) return@withLock detected[key]
            val sample = withContext(Dispatchers.Default) {
                buildString {
                    for (section in document.sections) {
                        if (length >= 2_000) break
                        append(section.text.take(2_000 - length))
                        append(' ')
                    }
                }
            }
            val result = identify(sample, 100, .62f)
            detected[key] = result
            if (detected.size > 12) detected.remove(detected.keys.first())
            result
        }
    }

    private suspend fun identify(text: String, minimumLetters: Int, confidence: Float): String? {
        if (text.count(Char::isLetter) < minimumLetters) return null
        return suspendCancellableCoroutine { continuation ->
            identifier.identifyPossibleLanguages(text).addOnCompleteListener { task ->
                if (!continuation.isActive) return@addOnCompleteListener
                val lead = if (task.isSuccessful) task.result.maxByOrNull { it.confidence } else null
                val code = when (val language = lead?.languageTag?.substringBefore('-')) {
                    "in" -> "id"
                    "iw" -> "he"
                    else -> language
                }
                continuation.resume(code?.takeIf { it in languages && (lead?.confidence ?: 0f) >= confidence })
            }
        }
    }

    suspend fun observePage(request: TranslationRequest, document: ReadingDocument, paging: TranslationPages,
        retry: Boolean, onUpdate: (TranslatedPage) -> Unit): TranslatedPage {
        val flow = withContext(Dispatchers.Main.immediate) {
            if (audioRequest != null && audioRequest != request) {
                val ready = pages[request]
                if (ready?.complete == true) return@withContext MutableStateFlow(Progress(ready))
                throw TranslationUnavailable("Terjemahan diprioritaskan untuk halaman yang sedang diputar.")
            }
            if (!retry) loading?.takeIf { it.request == request && !it.progress.value.cancelled }?.let {
                it.speculative = false
                return@withContext it.progress
            }
            pages[request]?.takeIf { it.complete }?.let { return@withContext MutableStateFlow(Progress(it)) }
            submit(request, document, paging, false).progress
        }
        val final = flow.first { progress -> progress.page?.let(onUpdate); progress.terminal }
        final.error?.let { throw it }
        if (final.cancelled) throw CancellationException("Terjemahan digantikan.")
        return checkNotNull(final.page)
    }

    suspend fun audioBlock(request: TranslationRequest, document: ReadingDocument, paging: TranslationPages,
        word: WordSelection, retry: Boolean = false, queued: Boolean = false): TranslationCursor {
        val flow = withContext(Dispatchers.Main.immediate) {
            if (!queued || audioRequest == null) audioRequest = request
            val previous = loading?.takeIf { it.request == request && !it.progress.value.cancelled }
            val ready = pages[request]
            if (ready?.blocks?.any { it.contains(word) } == true) return@withContext MutableStateFlow(Progress(ready))
            if (previous != null && (!retry || previous.job.isActive)) {
                previous.speculative = false
                previous.priority.value = word
                return@withContext previous.progress
            }
            if (ready?.complete == true) return@withContext MutableStateFlow(Progress(ready))
            submit(request, document, paging, false, word).progress
        }
        val found = flow.first { p -> p.terminal || p.page?.blocks?.any { it.contains(word) } == true }
        val page = found.page
        val block = page?.blocks?.firstOrNull { it.contains(word) }
        if (page != null && block != null) return TranslationCursor(request, page, block)
        found.error?.let { throw it }
        if (found.cancelled) throw CancellationException("Terjemahan digantikan.")
        throw TranslationUnavailable("Bagian ini tidak memiliki teks terjemahan.")
    }

    fun latestPage(request: TranslationRequest): TranslatedPage? = pages[request]

    fun markAudible(request: TranslationRequest) { audioRequest = request }

    fun prefetchForAudio(cursor: TranslationCursor, document: ReadingDocument, paging: TranslationPages,
        remainingAudioMs: Double, millisPerWord: Double, speed: Float) {
        if (hot() || loading?.job?.isActive == true) return
        val page = latestPage(cursor.request) ?: cursor.page
        if (!page.complete) return
        var runwayMs = remainingAudioMs
        var candidate = paging.next(cursor.request.page)
        for (ahead in 1..translationLookaheadPages(speed)) {
            val number = candidate ?: return
            val request = cursor.request.copy(page = number)
            val ready = pages[request]
            if (ready?.complete != true) {
                val range = paging.ranges[number] ?: return
                val sourceLength = range.sumOf { document.passes[it].text.length }
                if (shouldPrefetchTranslation(runwayMs, inferenceMsPerChar, sourceLength, ahead))
                    prefetch(request, document, paging, forAudio = true)
                return
            }
            runwayMs += ready.blocks.sumOf { countDocumentWords(it.text) } * millisPerWord
            candidate = paging.next(number)
        }
    }

    fun prefetch(request: TranslationRequest, document: ReadingDocument, paging: TranslationPages,
        forAudio: Boolean = false) {
        if (!forAudio && audioRequest != null) return
        if (hot() || loading?.job?.isActive == true || pages[request]?.complete == true ||
            loading?.takeIf { it.request == request }?.progress?.value?.error != null) return
        submit(request, document, paging, true)
    }

    private fun submit(request: TranslationRequest, document: ReadingDocument,
        paging: TranslationPages, speculative: Boolean, needed: WordSelection? = null): Work {
        loading?.takeIf { it.request == request && it.job.isActive }?.let {
            if (!speculative) it.speculative = false
            if (needed != null) it.priority.value = needed
            return it
        }
        cancelPending()
        idle?.cancel()
        val progress = MutableStateFlow(Progress(pages[request]))
        val priority = MutableStateFlow(needed)
        val job = app.launch(start = CoroutineStart.LAZY) {
            try {
                worker.withLock {
                    workingMutable.value = request
                    try {
                        withContext(Dispatchers.IO) {
                            calculate(request, document, paging, priority) { page ->
                                withContext(Dispatchers.Main.immediate) {
                                    pages[request] = page
                                    progress.value = Progress(page)
                                }
                            }
                        }
                    } finally {
                        workingMutable.value = null
                    }
                }
            } catch (cancelled: CancellationException) {
                progress.value = progress.value.copy(cancelled = true)
                throw cancelled
            } catch (error: Exception) {
                // Never log document contents or exceptional messages from the reader.
                android.util.Log.w("TuturiumTranslate", "page=${request.page} error=${error.javaClass.simpleName}")
                val problem = error as? TranslationUnavailable ?: TranslationUnavailable(
                    "Mesin terjemahan tidak dapat memproses bagian ini. Coba lagi."
                )
                progress.value = progress.value.copy(error = problem)
            } finally {
                if (loading?.progress === progress || loading == null) {
                    idle?.cancel()
                    idle = app.launch {
                        delay(90_000)
                        worker.withLock { withContext(Dispatchers.IO) { closeEngine() } }
                    }
                }
            }
        }
        val work = Work(request, speculative, priority, progress, job)
        loading = work
        job.start()
        return work
    }

    fun cancelPending() {
        if (loading?.job?.isActive == true) {
            loading?.job?.cancel()
            if (nativeActive) NativeTranslation.cancel()
        }
        loading = null
        workingMutable.value = null
    }

    fun releaseViewport(bookId: String) {
        if (audioRequest == null && loading?.request?.bookId == bookId) cancelPending()
    }

    fun releaseAudio() {
        if (audioRequest != null) {
            audioRequest = null
            cancelPending()
        }
    }

    fun checkpoint(cursor: TranslationCursor, index: Int, offset: Int) {
        prefs.edit().putString("${cursor.request.bookId}.checkpoint",
            "${checkpointKey(cursor)}:$index:$offset").apply()
    }

    fun resume(cursor: TranslationCursor, index: Int): Int {
        val prefix = "${checkpointKey(cursor)}:$index:"
        return prefs.getString("${cursor.request.bookId}.checkpoint", null)
            ?.takeIf { it.startsWith(prefix) }?.removePrefix(prefix)?.toIntOrNull() ?: 0
    }

    fun clearCheckpoint(id: String) { prefs.edit().remove("$id.checkpoint").apply() }

    private fun checkpointKey(cursor: TranslationCursor): String = with(cursor.request) {
        "$stamp:$page:${settings.target}:${settings.sourceOverride}:${cursor.block.passes.first}:" +
            "${options.hashCode()}:$layoutRevision:${cursor.block.text.hashCode()}"
    }

    fun modelChanged() {
        cancelPending()
        pages.clear()
        changesMutable.value++
    }

    private suspend fun unload() {
        modelChanged()
        worker.withLock {
            withContext(Dispatchers.IO) {
                closeEngine()
                cacheDir.deleteRecursively()
            }
        }
    }

    private fun thermalStatus(): Int? =
        if (Build.VERSION.SDK_INT >= 29) power.currentThermalStatus else null

    private fun hot(): Boolean = (thermalStatus() ?: 0) >= PowerManager.THERMAL_STATUS_MODERATE

    private fun closeEngine() {
        if (handle != 0L) NativeTranslation.close(handle)
        handle = 0
    }

    private fun dspDirectory(): String {
        val assetDir = "translation/snapdragon-b13093"
        val directory = File(context.noBackupFilesDir, assetDir)
        val assets = context.assets.list(assetDir).orEmpty().filter { it.startsWith("libggml-htp-") }
        check(assets.isNotEmpty()) { "Pustaka Hexagon tidak tersedia." }
        for (name in assets) {
            val file = AtomicFile(File(directory, name))
            if (file.baseFile.length() > 0) continue
            val stream = file.startWrite()
            try {
                context.assets.open("$assetDir/$name").use { it.copyTo(stream) }
                file.finishWrite(stream)
            } catch (error: Exception) {
                file.failWrite(stream)
                throw error
            }
        }
        return directory.absolutePath
    }

    private fun memoryInfo() = ActivityManager.MemoryInfo().also {
        context.getSystemService(ActivityManager::class.java).getMemoryInfo(it)
    }

    private fun openEngine(setting: TranslationEngine, workers: Int, ticket: Long,
        job: kotlin.coroutines.CoroutineContext, forcedFallback: String? = null) {
        val memory = memoryInfo()
        if (memory.lowMemory || memory.availMem < TRANSLATION_MODEL_BYTES + 520_000_000L)
            throw TranslationUnavailable("Memori perangkat tidak cukup. Tutup aplikasi lain dan coba lagi.")
        val thermal = thermalStatus()
        var fallback = forcedFallback
        for (candidate in (if (forcedFallback == null) setting.candidates() else listOf(TranslationEngine.CPU))) {
            job.ensureActive()
            val accelerated = candidate != TranslationEngine.CPU
            if (accelerated) {
                val unavailable = when {
                    candidate.name == interruptedEngine -> "Percobaan ${candidate.title} sebelumnya terhenti."
                    candidate in failedEngines -> "${candidate.title} gagal pada sesi ini."
                    (thermal ?: 0) >= PowerManager.THERMAL_STATUS_SEVERE -> "Perangkat terlalu panas untuk memuat akselerator."
                    memory.availMem < TRANSLATION_MODEL_BYTES + 1_200_000_000L -> "RAM tersedia belum cukup untuk akselerator."
                    else -> null
                }
                if (unavailable != null) {
                    fallback = unavailable
                    continue
                }
                prefs.edit().putString("engineStarting", candidate.name).commit()
            }
            val start = SystemClock.elapsedRealtime()
            handle = try {
                val directory = when (candidate) {
                    TranslationEngine.GPU -> File(context.cacheDir, "translation-opencl").absolutePath
                    TranslationEngine.NPU -> dspDirectory()
                    else -> null
                }
                NativeTranslation.open(model.file.path, workers, ticket, candidate.nativeId, directory)
            } catch (error: Exception) {
                android.util.Log.w("TuturiumTranslate", "engine=${candidate.name} openError=${error.javaClass.simpleName}")
                0L
            }
            if (handle != 0L) {
                engineSetting = setting
                if (activeEngine != candidate) inferenceMsPerChar = null
                activeEngine = candidate
                val elapsed = SystemClock.elapsedRealtime() - start
                engineStatusMutable.value = TranslationEngineStatus(candidate, elapsed, thermal, fallback)
                android.util.Log.i("TuturiumTranslate",
                    "engine=${candidate.name} modelLoadMs=$elapsed availableMb=${memory.availMem / 1_000_000} thermal=$thermal")
                return
            }
            if (accelerated) prefs.edit().remove("engineStarting").commit()
            job.ensureActive()
            if (accelerated) {
                failedEngines += candidate
                fallback = "${candidate.title} tidak dapat dimulai."
            }
        }
        throw TranslationUnavailable("Model TranslateGemma tidak dapat dimuat. Periksa ruang dan memori perangkat.")
    }

    private suspend fun calculate(request: TranslationRequest, document: ReadingDocument,
        paging: TranslationPages, priority: MutableStateFlow<WordSelection?>,
        publish: suspend (TranslatedPage) -> Unit) {
        val prepareStart = SystemClock.elapsedRealtime()
        val inputs = paging.sources(document, request.options, request.page)
        val to = request.settings.target
        val order = inputs.map(TranslationSource::start)
        if (inputs.none { it.text.any(Char::isLetter) }) {
            publish(TranslatedPage(request.page, inputs.map { it.translated(it.text) }, to, order, true))
            return
        }
        val pageSample = inputs.asSequence().map { it.text }.take(12).joinToString(" ").take(2_000)
        val from = request.settings.sourceOverride ?: identify(pageSample, 100, .74f)
            ?: source(request.bookId, request.stamp, document, request.settings)
            ?: throw TranslationUnavailable("Bahasa sumber belum dikenali. Pilih bahasa sumber.")
        // Keep the existing language detection thresholds, cache identity and model input.
        val languagesByBlock = inputs.map { input ->
            request.settings.sourceOverride ?: identify(input.text.take(1_500), 100, .82f) ?: from
        }
        val digest = model.state.value.digest
        val hash = MessageDigest.getInstance("SHA-256")
        hash.update("translate-v3|$digest|$from|$to|".toByteArray())
        for ((input, language) in inputs.zip(languagesByBlock)) {
            hash.update(language.toByteArray())
            hash.update("${input.passes.first}:${input.passes.last}:${input.startOffset}:${input.endOffset}:${input.text.length}:".toByteArray())
            hash.update(input.text.toByteArray())
        }
        val cache = AtomicFile(File(cacheDir, hash.digest().hex()))
        val outputs = readCache(cache, inputs.size) ?: MutableList<String?>(inputs.size) { null }
        suspend fun snapshot() {
            publish(TranslatedPage(request.page, outputs.mapIndexedNotNull { index, output ->
                output?.let(inputs[index]::translated)
            }, from, order, outputs.none { it == null }))
        }
        android.util.Log.d("TuturiumTranslate",
            "page=${request.page} prepareMs=${SystemClock.elapsedRealtime() - prepareStart}")
        // Publish the actual page denominator before the first block finishes.
        snapshot()
        val job = kotlin.coroutines.coroutineContext
        val prefixes = mutableMapOf<String, ByteArray>()
        try {
            while (true) {
                job.ensureActive()
                val pivot = priority.value?.let { wanted -> inputs.indexOfFirst { it.contains(wanted) } } ?: -1
                val index = (pivot.coerceAtLeast(0) until inputs.size).firstOrNull { outputs[it] == null }
                    ?: outputs.indexOfFirst { it == null }.takeIf { it >= 0 }
                    ?: break
                val input = inputs[index]
                val language = languagesByBlock[index]
                val output = if (language == to || input.text.none(Char::isLetter)) input.text else {
                    if (digest == null) throw TranslationUnavailable("Unduh model TranslateGemma untuk menerjemahkan.")
                    if (memoryInfo().lowMemory) {
                        closeEngine()
                        throw TranslationUnavailable("Memori perangkat tidak cukup. Tutup aplikasi lain dan coba lagi.")
                    }
                    val ticket = try {
                        NativeTranslation.epoch()
                    } catch (error: LinkageError) {
                        throw TranslationUnavailable("Mesin TranslateGemma tidak tersedia di versi aplikasi ini.")
                    }
                    nativeActive = true
                    job.ensureActive()
                    val workers = if (hot()) 1 else minOf(3, Runtime.getRuntime().availableProcessors())
                    val setting = engineMutable.value
                    if (handle != 0L && engineSetting != setting) closeEngine()
                    if (handle == 0L) openEngine(setting, workers, ticket, job)
                    val start = SystemClock.elapsedRealtime()
                    val prefix = prefixes.getOrPut(language) { prompt(language, to).toByteArray() }
                    val candidate = try {
                        try {
                            translate(input.text, prefix, workers, ticket)
                        } catch (error: IllegalStateException) {
                            job.ensureActive()
                            if (activeEngine == TranslationEngine.CPU) throw error
                            val failed = activeEngine
                            val reason = error.message ?: "Inferensi gagal."
                            android.util.Log.w("TuturiumTranslate",
                                "engine=$failed tokens=${NativeTranslation.generatedTokens()} reason=$reason")
                            failedEngines += failed
                            closeEngine()
                            openEngine(setting, workers, ticket, job, "${failed.title}: $reason")
                            translate(input.text, prefix, workers, ticket)
                        }
                    } catch (error: IllegalStateException) {
                        job.ensureActive()
                        throw TranslationUnavailable("Mesin terjemahan gagal pada bagian ${index + 1}. Coba lagi.")
                    } catch (error: java.nio.charset.CharacterCodingException) {
                        throw TranslationUnavailable("Teks terjemahan bagian ${index + 1} tidak valid. Coba lagi.")
                    } finally {
                        if (prefs.contains("engineStarting")) prefs.edit().remove("engineStarting").commit()
                    }
                    val elapsed = SystemClock.elapsedRealtime() - start
                    val (prefillMs, decodeMs, promptTokens, outputTokens) = NativeTranslation.timings(handle)
                    val thermal = thermalStatus()
                    engineStatusMutable.value = engineStatusMutable.value?.copy(
                        thermalStatus = thermal, prefillMs = prefillMs,
                        decodeMs = decodeMs, generatedTokens = outputTokens)
                    android.util.Log.d("TuturiumTranslate",
                        "page=${request.page} block=$index engine=$activeEngine inferenceMs=$elapsed " +
                            "prefillMs=$prefillMs promptTokens=$promptTokens decodeMs=$decodeMs " +
                            "tokens=$outputTokens thermal=$thermal workers=$workers")
                    val sample = elapsed.toDouble() / input.text.length.coerceAtLeast(1)
                    inferenceMsPerChar = inferenceMsPerChar?.let { it * .7 + sample * .3 } ?: sample
                    if (candidate.trim() == input.text.trim() && input.text.count(Char::isLetter) >= 35)
                        throw TranslationUnavailable("Bagian ${index + 1} masih berbahasa sumber. Coba lagi atau periksa pilihan bahasa.")
                    val outputLanguage = identify(candidate.take(2_000), 100, .80f)
                    if (outputLanguage != null && outputLanguage != to)
                        throw TranslationUnavailable("Bagian ${index + 1} tidak sesuai bahasa tujuan. Periksa bahasa sumber.")
                    candidate
                }
                job.ensureActive()
                outputs[index] = output
                snapshot()
                writeCache(cache, outputs, prune = !cache.baseFile.exists() || outputs.none { it == null })
            }
        } finally {
            nativeActive = false
        }
    }

    private fun translate(text: String, prefix: ByteArray, workers: Int, ticket: Long): String {
        val result = NativeTranslation.translate(handle, prefix, text.trim().toByteArray(), suffix, workers, ticket)
        if (result != null) return result.decodeToString(throwOnInvalidSequence = true).trim().ifBlank {
            throw TranslationUnavailable("Model menghasilkan terjemahan kosong.")
        }
        val (left, right) = splitTranslationText(text)
            ?: throw TranslationUnavailable("Bagian ini melebihi kapasitas model.")
        return listOf(left, right).filter(String::isNotBlank).joinToString(" ") {
            translate(it, prefix, workers, ticket)
        }
    }

    private fun prompt(from: String, to: String): String {
        val source = languages.getValue(from)
        val target = languages.getValue(to)
        return "<bos><start_of_turn>user\nYou are a professional $source ($from) to $target ($to) " +
            "translator. Your goal is to accurately convey the meaning and nuances of the original $source " +
            "text while adhering to $target grammar, vocabulary, and cultural sensitivities.\n" +
            "Produce only the $target translation, without any additional explanations or commentary. " +
            "Please translate the following $source text into $target:\n\n\n"
    }

    private fun readCache(file: AtomicFile, count: Int): MutableList<String?>? =
        runCatching {
            decodeTranslationCache(file.readFully().decodeToString(), count).also {
                file.baseFile.setLastModified(System.currentTimeMillis())
            }
        }.getOrNull()

    private fun writeCache(file: AtomicFile, outputs: List<String?>, prune: Boolean) {
        runCatching {
            check(cacheDir.isDirectory || cacheDir.mkdirs())
            val stream = file.startWrite()
            try {
                stream.write(encodeTranslationCache(outputs).toByteArray())
                file.finishWrite(stream)
            } catch (error: Exception) {
                file.failWrite(stream)
                throw error
            }
            if (prune) {
                var total = 0L
                val entries = cacheDir.listFiles().orEmpty().sortedByDescending(File::lastModified)
                for ((index, entry) in entries.withIndex()) {
                    total += entry.length()
                    if (index >= 512 || total > 32L * 1024 * 1024) entry.delete()
                }
            }
        }
    }

    companion object {
        private val suffix = "<end_of_turn>\n<start_of_turn>model\n".toByteArray()
        @Volatile private var instance: Translation? = null
        fun get(context: Context): Translation =
            instance ?: synchronized(this) { instance ?: Translation(context.applicationContext).also { instance = it } }
    }
}

/** A null slot is unfinished. An empty string is a completed silent block.
 * The old all-string array format remains readable without conversion. */
internal fun encodeTranslationCache(outputs: List<String?>): String =
    JSONArray().apply { outputs.forEach { put(it ?: JSONObject.NULL) } }.toString()

internal fun decodeTranslationCache(text: String, count: Int): MutableList<String?> {
    val array = JSONArray(text)
    check(array.length() == count)
    return MutableList(count) { index -> if (array.isNull(index)) null else array.getString(index) }
}
