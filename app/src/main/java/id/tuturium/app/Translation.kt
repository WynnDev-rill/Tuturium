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
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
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

    val languages: Map<String, String> by lazy {
        context.assets.open("translation/languages.tsv").bufferedReader().useLines { lines ->
            lines.associate { line -> line.substringBefore('\t') to line.substringAfter('\t') }
        }
    }
    private val identifier by lazy { LanguageIdentification.getClient() }
    private val detection = Mutex()
    private val detected = linkedMapOf<Pair<String, Long>, String?>()
    private val cacheDir = File(context.noBackupFilesDir, "translation-cache")
    private val pages = object : LinkedHashMap<TranslationRequest, TranslatedPage>(4, .75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<TranslationRequest, TranslatedPage>?): Boolean =
            size > 3
    }
    private var loading: Work? = null
    private var idle: Job? = null
    private var handle = 0L
    @Volatile private var nativeActive = false
    @Volatile private var inferenceMsPerChar: Double? = null
    private var audioRequest: TranslationRequest? = null
    @Volatile private var threads = 2
    private val power = context.getSystemService(PowerManager::class.java)
    val model = TranslationModel(context, ::unload)

    private data class Work(val request: TranslationRequest, val speculative: Boolean,
        val result: Deferred<TranslatedPage>)

    init {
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

    suspend fun page(request: TranslationRequest, document: ReadingDocument, paging: TranslationPages,
        forAudio: Boolean = false): TranslatedPage {
        val result = withContext(Dispatchers.Main.immediate) {
            if (forAudio) audioRequest = request
            pages[request]?.let { return@withContext app.async { it } }
            if (!forAudio && audioRequest != null && audioRequest != request)
                throw TranslationUnavailable("Terjemahan diprioritaskan untuk halaman yang sedang diputar.")
            submit(request, document, paging, false)
        }
        return result.await()
    }

    fun prefetch(request: TranslationRequest, document: ReadingDocument, paging: TranslationPages,
        remainingAudioMs: Double) {
        if (hot() || loading?.result?.isActive == true || pages.containsKey(request)) return
        val estimate = inferenceMsPerChar ?: return
        val range = paging.ranges[request.page] ?: return
        val length = range.sumOf { document.passes[it].text.length }
        if (remainingAudioMs <= estimate * length * 1.25 || remainingAudioMs <= 4_000) {
            if (remainingAudioMs < estimate * length && threads < 4) threads++
            submit(request, document, paging, true)
        }
    }

    private fun submit(request: TranslationRequest, document: ReadingDocument,
        paging: TranslationPages, speculative: Boolean): Deferred<TranslatedPage> {
        loading?.takeIf { it.request == request && it.result.isActive }?.let {
            if (!speculative && it.speculative) loading = it.copy(speculative = false)
            return it.result
        }
        cancelPending()
        idle?.cancel()
        val result = app.async {
            try {
                worker.withLock {
                    withContext(Dispatchers.IO) { calculate(request, document, paging) }
                }.also { pages[request] = it }
            } finally {
                if (loading?.request == request || loading == null) {
                    idle = app.launch {
                        delay(90_000)
                        worker.withLock { withContext(Dispatchers.IO) { closeEngine() } }
                    }
                }
            }
        }
        loading = Work(request, speculative, result)
        return result
    }

    fun cancelPending() {
        if (loading?.result?.isActive == true) {
            loading?.result?.cancel()
            if (nativeActive) NativeTranslation.cancel()
        }
        loading = null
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

    private fun hot(): Boolean =
        Build.VERSION.SDK_INT >= 29 && power.currentThermalStatus >= PowerManager.THERMAL_STATUS_MODERATE

    private fun closeEngine() {
        if (handle != 0L) NativeTranslation.close(handle)
        handle = 0
        nativeActive = false
    }

    private suspend fun calculate(request: TranslationRequest, document: ReadingDocument,
        paging: TranslationPages): TranslatedPage {
        val inputs = paging.sources(document, request.options, request.page)
        val pageSample = inputs.asSequence().map { it.text }.take(12).joinToString(" ").take(2_000)
        val from = request.settings.sourceOverride ?: identify(pageSample, 100, .74f)
            ?: source(request.bookId, request.stamp, document, request.settings)
            ?: throw TranslationUnavailable("Bahasa sumber belum dikenali. Pilih bahasa sumber.")
        val to = request.settings.target
        val languagesByBlock = inputs.map { input ->
            request.settings.sourceOverride ?: identify(input.text.take(1_500), 100, .82f) ?: from
        }
        if (inputs.zip(languagesByBlock).none { (input, language) ->
                language != to && input.text.any(Char::isLetter)
            }) return TranslatedPage(request.page, inputs.map { it.translated(it.text) }, from)
        val digest = model.state.value.digest
            ?: throw TranslationUnavailable("Unduh model TranslateGemma untuk menerjemahkan.")
        val hash = MessageDigest.getInstance("SHA-256")
        hash.update("translate-v3|$digest|$from|$to|".toByteArray())
        for ((input, language) in inputs.zip(languagesByBlock)) {
            hash.update(language.toByteArray())
            hash.update("${input.passes.first}:${input.passes.last}:${input.startOffset}:${input.endOffset}:${input.text.length}:".toByteArray())
            hash.update(input.text.toByteArray())
        }
        val cache = AtomicFile(File(cacheDir, hash.digest().hex()))
        val saved = readCache(cache, inputs)
        if (saved != null) return TranslatedPage(request.page, saved, from)
        val memory = ActivityManager.MemoryInfo()
        context.getSystemService(ActivityManager::class.java).getMemoryInfo(memory)
        if (memory.lowMemory || (handle == 0L && memory.availMem < 2_900_000_000L)) {
            closeEngine()
            throw TranslationUnavailable("Memori perangkat tidak cukup. Tutup aplikasi lain dan coba lagi.")
        }
        val workers = threads.coerceAtMost(Runtime.getRuntime().availableProcessors())
        val start = SystemClock.elapsedRealtime()
        val ticket = NativeTranslation.epoch()
        nativeActive = true
        val job = kotlin.coroutines.coroutineContext
        job.ensureActive()
        if (handle == 0L) handle = NativeTranslation.open(model.file.path, if (hot()) 1 else workers, ticket)
        val prefixes = mutableMapOf<String, ByteArray>()
        val blocks = inputs.zip(languagesByBlock).map { (input, language) ->
            job.ensureActive()
            val translated = if (language == to || input.text.none(Char::isLetter)) input.text else {
                val prefix = prefixes.getOrPut(language) { prompt(language, to).toByteArray() }
                translate(input.text, prefix, if (hot()) 1 else workers, ticket).also { output ->
                    if (output.trim() == input.text.trim() && input.text.count(Char::isLetter) >= 35)
                        throw TranslationUnavailable("Model mengembalikan teks sumber. Coba lagi atau periksa bahasanya.")
                    val outputLanguage = identify(output.take(2_000), 100, .80f)
                    if (outputLanguage != null && outputLanguage != to)
                        throw TranslationUnavailable("Hasil tidak sesuai bahasa tujuan. Periksa bahasa sumber.")
                }
            }
            input.translated(translated)
        }
        val length = inputs.sumOf { it.text.length }.coerceAtLeast(1)
        val sample = (SystemClock.elapsedRealtime() - start).toDouble() / length
        inferenceMsPerChar = inferenceMsPerChar?.let { it * .7 + sample * .3 } ?: sample
        job.ensureActive()
        writeCache(cache, blocks)
        return TranslatedPage(request.page, blocks, from)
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

    private fun readCache(file: AtomicFile, inputs: List<TranslationSource>): List<TranslationBlock>? =
        runCatching {
            val array = JSONArray(file.readFully().decodeToString())
            check(array.length() == inputs.size)
            val blocks = inputs.mapIndexed { index, input -> input.translated(array.getString(index)) }
            file.baseFile.setLastModified(System.currentTimeMillis())
            blocks
        }.getOrNull()

    private fun writeCache(file: AtomicFile, blocks: List<TranslationBlock>) {
        runCatching {
            check(cacheDir.isDirectory || cacheDir.mkdirs())
            val stream = file.startWrite()
            try {
                stream.write(JSONArray(blocks.map { it.text }).toString().toByteArray())
                file.finishWrite(stream)
            } catch (error: Exception) {
                file.failWrite(stream)
                throw error
            }
            var total = 0L
            for ((index, entry) in cacheDir.listFiles().orEmpty().sortedByDescending(File::lastModified).withIndex()) {
                total += entry.length()
                if (index >= 512 || total > 32L * 1024 * 1024) entry.delete()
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
