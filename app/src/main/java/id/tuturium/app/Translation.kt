package id.tuturium.app

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.PowerManager
import android.os.SystemClock
import android.util.AtomicFile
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
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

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

    fun generatedTokens(): Int? = when {
        voxActive -> NativeVox.generatedTokens()
        nativeActive -> runCatching { NativeTranslation.generatedTokens() }.getOrNull()
        else -> null
    }

    val languages: Map<String, String> by lazy {
        context.assets.open("translation/languages.tsv").bufferedReader().useLines { lines ->
            lines.associate { line -> line.substringBefore('\t') to line.substringAfter('\t') }
        }
    }
    private val cacheDir = File(context.noBackupFilesDir, "translation-cache")
    private val pages = object : LinkedHashMap<TranslationRequest, TranslatedPage>(9, .75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<TranslationRequest, TranslatedPage>?): Boolean =
            size > 8
    }
    private var loading: Work? = null
    private var idle: Job? = null
    private var handle = 0L
    private var voxHandle = 0L
    @Volatile private var voxActive = false
    private var loadedModel: String? = null
    private var engineSetting: TranslationEngine? = null
    private var activeEngine = TranslationEngine.CPU
    private val interruptedEngine = prefs.getString("engineStarting", null)
    private val failedEngines = mutableSetOf<TranslationEngine>()
    @Volatile private var nativeActive = false
    @Volatile private var inferenceMsPerChar: Double? = null
    private var audioRequest: TranslationRequest? = null
    private val power = context.getSystemService(PowerManager::class.java)
    val model = TranslationModel(context, ::unload)
    val localModels = LocalTranslationModels(context, ::modelChanged)
    val mlKit = MlKitTranslation()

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

    fun read(id: String): TranslationSettings {
        val source = prefs.getString("$id.source", null)?.takeIf { it in languages }
        return TranslationSettings(
            enabled = source != null && prefs.getBoolean("$id.enabled", false),
            target = prefs.getString("$id.target", "id")?.takeIf { it in languages } ?: "id",
            sourceOverride = source
        )
    }

    fun write(id: String, value: TranslationSettings) {
        prefs.edit().putBoolean("$id.enabled", value.enabled && value.sourceOverride != null).putString("$id.target", value.target)
            .putString("$id.source", value.sourceOverride).apply()
        releaseAudio()
        cancelPending()
        changesMutable.value++
    }

    fun name(code: String): String = Locale.forLanguageTag(code).getDisplayLanguage(Locale.forLanguageTag("id"))
        .takeUnless { it.isBlank() || it == code }?.replaceFirstChar { it.titlecase(Locale.forLanguageTag("id")) }
        ?: languages[code] ?: code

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
            if (voxActive) NativeVox.cancel()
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
        val modelPrefix = localModels.selected.value?.let { "$it:" }.orEmpty()
        "$modelPrefix$stamp:$page:${settings.target}:${settings.sourceOverride}:${cursor.block.passes.first}:" +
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
        if (voxHandle != 0L) NativeVox.close(voxHandle)
        handle = 0
        voxHandle = 0
        loadedModel = null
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
        job: kotlin.coroutines.CoroutineContext, digest: String, imported: LocalGguf?,
        forcedFallback: String? = null) {
        val memory = memoryInfo()
        val modelBytes = imported?.bytes ?: TRANSLATION_MODEL_BYTES
        if (memory.lowMemory || memory.availMem < modelBytes + 520_000_000L)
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
                    memory.availMem < modelBytes + 1_200_000_000L -> "RAM tersedia belum cukup untuk akselerator."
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
                if (imported == null) {
                    NativeTranslation.open(model.file.path, workers, ticket, candidate.nativeId, directory)
                } else {
                    localModels.open(imported).use { descriptor ->
                        NativeTranslation.open("/proc/self/fd/${descriptor.fd}", workers, ticket, candidate.nativeId, directory)
                    }
                }
            } catch (error: TranslationUnavailable) {
                if (accelerated) prefs.edit().remove("engineStarting").commit()
                throw error
            } catch (error: Exception) {
                android.util.Log.w("TuturiumTranslate", "engine=${candidate.name} openError=${error.javaClass.simpleName}")
                0L
            }
            if (handle != 0L) {
                loadedModel = digest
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
        throw TranslationUnavailable(if (imported == null) "Model TranslateGemma tidak dapat dimuat. Periksa ruang dan memori perangkat."
            else "Model GGUF gagal dimuat. Arsitektur, kuantisasi, atau ukuran file mungkin tidak cocok dengan runtime.")
    }

    private suspend fun calculate(request: TranslationRequest, document: ReadingDocument,
        paging: TranslationPages, priority: MutableStateFlow<WordSelection?>,
        publish: suspend (TranslatedPage) -> Unit) {
        val prepareStart = SystemClock.elapsedRealtime()
        val inputs = paging.sources(document, request.options, request.page)
        val to = request.settings.target
        val from = request.settings.sourceOverride?.takeIf { it in languages }
            ?: throw TranslationUnavailable("Pilih bahasa sumber.")
        val order = inputs.map(TranslationSource::start)
        if (inputs.none { it.text.any(Char::isLetter) }) {
            publish(TranslatedPage(request.page, inputs.map { it.translated(it.text) }, from, order, true))
            return
        }
        val selected = localModels.selected.value
        val useMlKit = selected == LocalTranslationModels.ML_KIT
        val imported = localModels.files.value.firstOrNull { it.id == selected }
        val digest = if (useMlKit) "ml-kit-v1" else imported?.id ?: model.state.value.digest.takeIf { selected == null }
        val hash = MessageDigest.getInstance("SHA-256")
        hash.update("translate-v3|$digest|$from|$to|".toByteArray())
        for (input in inputs) {
            hash.update(from.toByteArray())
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
        var promptParts: Pair<ByteArray, ByteArray>? = null
        var checkedMlKit = false
        try {
            while (true) {
                job.ensureActive()
                val pivot = priority.value?.let { wanted -> inputs.indexOfFirst { it.contains(wanted) } } ?: -1
                val index = (pivot.coerceAtLeast(0) until inputs.size).firstOrNull { outputs[it] == null }
                    ?: outputs.indexOfFirst { it == null }.takeIf { it >= 0 }
                    ?: break
                val input = inputs[index]
                val output = if (from == to || input.text.none(Char::isLetter)) input.text else if (useMlKit) {
                    if (!checkedMlKit) {
                        closeEngine()
                        if (!mlKit.supports(from, to))
                            throw TranslationUnavailable("Pasangan bahasa ini belum didukung ML Kit.")
                        if (!mlKit.ready(from, to))
                            throw TranslationUnavailable("Unduh paket bahasa ML Kit di panel Terjemahan.")
                        checkedMlKit = true
                    }
                    mlKit.translate(input.text, from, to)
                } else if (imported?.profile == GgufProfile.VOXNEXUS) {
                    val start = SystemClock.elapsedRealtime()
                    try {
                        val ticket = NativeVox.epoch()
                        voxActive = true
                        job.ensureActive()
                        if (voxHandle == 0L || loadedModel != imported.id) {
                            closeEngine()
                            val memory = memoryInfo()
                            if (memory.lowMemory || memory.availMem < imported.bytes + 400_000_000L)
                                throw TranslationUnavailable("RAM tersedia belum cukup untuk memuat VoxNexus.")
                            localModels.open(imported).use { descriptor ->
                                val threads = if (hot()) 1 else minOf(3, Runtime.getRuntime().availableProcessors())
                                voxHandle = NativeVox.open("/proc/self/fd/${descriptor.fd}", threads)
                            }
                            if (voxHandle == 0L) throw TranslationUnavailable("VoxNexus tidak dapat memuat model.")
                            loadedModel = imported.id
                            inferenceMsPerChar = null
                        }
                        val translated = translateVox(input.text, from.toByteArray(), to.toByteArray(), ticket)
                        val sample = (SystemClock.elapsedRealtime() - start).toDouble() / input.text.length.coerceAtLeast(1)
                        inferenceMsPerChar = inferenceMsPerChar?.let { it * .7 + sample * .3 } ?: sample
                        translated
                    } catch (_: LinkageError) {
                        throw TranslationUnavailable("Runtime VoxNexus memerlukan perangkat Android ARM64.")
                    } catch (failure: IllegalStateException) {
                        job.ensureActive()
                        throw TranslationUnavailable(failure.message ?: "Inferensi VoxNexus gagal.")
                    } finally {
                        voxActive = false
                    }
                } else {
                    if (digest == null) throw TranslationUnavailable(if (selected == null)
                        "Unduh model TranslateGemma atau pilih model terjemahan lain."
                        else "Model yang dipilih tidak tersedia. Pilih ulang model terjemahan.")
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
                    if (voxHandle != 0L || (handle != 0L && (engineSetting != setting || loadedModel != digest))) closeEngine()
                    if (handle == 0L) openEngine(setting, workers, ticket, job, digest, imported)
                    val (prefix, ending) = promptParts ?: modelPrompt(imported?.profile, from, to).also { promptParts = it }
                    val start = SystemClock.elapsedRealtime()
                    val candidate = try {
                        try {
                            translate(input.text, prefix, ending, workers, ticket)
                        } catch (error: IllegalStateException) {
                            job.ensureActive()
                            if (activeEngine == TranslationEngine.CPU) throw error
                            val failed = activeEngine
                            val reason = error.message ?: "Inferensi gagal."
                            android.util.Log.w("TuturiumTranslate",
                                "engine=$failed tokens=${NativeTranslation.generatedTokens()} reason=$reason")
                            failedEngines += failed
                            closeEngine()
                            openEngine(setting, workers, ticket, job, digest, imported, "${failed.title}: $reason")
                            translate(input.text, prefix, ending, workers, ticket)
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
                    // A translated block may keep quotes, names, and excerpts in another language.
                    // Do not reject the block or stop narration based on its language mixture.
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

    private fun translateVox(text: String, from: ByteArray, to: ByteArray, ticket: Long): String {
        val output = NativeVox.translate(voxHandle, text.trim().toByteArray(), from, to, ticket)
        if (output != null) return output.decodeToString(throwOnInvalidSequence = true).trim().ifBlank {
            throw TranslationUnavailable("VoxNexus menghasilkan terjemahan kosong.")
        }
        val (left, right) = splitTranslationText(text)
            ?: throw TranslationUnavailable("Bagian ini melebihi kapasitas VoxNexus.")
        return translateVox(left, from, to, ticket) + " " + translateVox(right, from, to, ticket)
    }

    private fun translate(text: String, prefix: ByteArray, ending: ByteArray, workers: Int, ticket: Long): String {
        val result = NativeTranslation.translate(handle, prefix, text.trim().toByteArray(), ending, workers, ticket)
        if (result != null) return result.decodeToString(throwOnInvalidSequence = true).trim().ifBlank {
            throw TranslationUnavailable("Model menghasilkan terjemahan kosong.")
        }
        val (left, right) = splitTranslationText(text)
            ?: throw TranslationUnavailable("Bagian ini melebihi kapasitas model.")
        return listOf(left, right).filter(String::isNotBlank).joinToString(" ") {
            translate(it, prefix, ending, workers, ticket)
        }
    }

    private fun modelPrompt(profile: GgufProfile?, from: String, to: String): Pair<ByteArray, ByteArray> {
        if (profile == null || profile == GgufProfile.TRANSLATEGEMMA)
            return prompt(from, to).toByteArray() to suffix
        val placeholder = "TUTURIUM_TRANSLATION_SOURCE_7C91"
        val instruction = if (profile == GgufProfile.HUNYUAN) {
            if (from.startsWith("zh") || to.startsWith("zh")) {
                val target = Locale.forLanguageTag(to).getDisplayName(Locale.SIMPLIFIED_CHINESE)
                "将以下文本翻译为${target}，注意只需要输出翻译后的结果，不要额外解释："
            } else "Translate the following segment into ${languages.getValue(to)}, without additional explanation."
        } else {
            "Translate from ${languages.getValue(from)} to ${languages.getValue(to)}. " +
                "Preserve the full meaning and return only the translation."
        }
        val rendered = NativeTranslation.chatPrompt(handle, "$instruction\n\n$placeholder".toByteArray())
            ?.decodeToString()?.split(placeholder, limit = 3)
        if (rendered?.size != 2) throw TranslationUnavailable("Template percakapan GGUF ini belum didukung.")
        return rendered[0].toByteArray() to rendered[1].toByteArray()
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
