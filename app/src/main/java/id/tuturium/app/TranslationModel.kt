package id.tuturium.app

import android.content.Context
import android.os.StatFs
import android.util.AtomicFile
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONArray

internal object NativeTranslation {
    init { System.loadLibrary("tuturium_translation") }
    external fun epoch(): Long
    external fun cancel()
    external fun open(path: String, threads: Int, ticket: Long): Long
    external fun close(handle: Long)
    external fun translate(handle: Long, prefix: ByteArray, source: ByteArray, suffix: ByteArray,
        threads: Int, ticket: Long): ByteArray?
}

internal const val TRANSLATION_MODEL_BYTES = 2_377_945_152L
private const val MODEL_REPO = "bullerwins/translategemma-4b-it-GGUF"
private const val MODEL_FILE = "translategemma-4b-it-Q4_K_S.gguf"
private const val MODEL_HOST = "https://huggingface.co"
private val sha256Pattern = Regex("[a-f0-9]{64}")
private val commitPattern = Regex("[a-f0-9]{40}")

internal data class TranslationDownload(
    val digest: String? = null,
    val received: Long? = null,
    val error: String? = null,
    val deleting: Boolean = false
)

internal class TranslationModel(context: Context, private val unload: suspend () -> Unit) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val dir = File(context.noBackupFilesDir, "translation-model")
    val file = File(dir, MODEL_FILE)
    private val metadata = AtomicFile(File(dir, "sha256"))
    private val stateMutable = MutableStateFlow(TranslationDownload(digest = installedDigest()))
    val state = stateMutable.asStateFlow()
    private var operation: Job? = null

    private fun installedDigest(): String? = if (file.length() == TRANSLATION_MODEL_BYTES) {
        runCatching { metadata.readFully().decodeToString() }.getOrNull()?.takeIf(sha256Pattern::matches)
    } else null

    fun download() {
        if (operation?.isCompleted == false || state.value.digest != null) return
        stateMutable.value = TranslationDownload(received = 0)
        operation = scope.launch(Dispatchers.IO) {
            val part = File(dir, "$MODEL_FILE.part")
            try {
                check(dir.isDirectory || dir.mkdirs())
                if (part.exists()) check(part.delete())
                check(StatFs(dir.path).availableBytes >= TRANSLATION_MODEL_BYTES + 100_000_000) {
                    "Penyimpanan tidak cukup untuk model."
                }
                val revision = connection("$MODEL_HOST/api/models/$MODEL_REPO").useHttp { api ->
                    val json = api.inputStream.bufferedReader().use { org.json.JSONObject(it.readText()) }
                    json.getString("sha").also { check(commitPattern.matches(it)) }
                }
                val expected = connection("$MODEL_HOST/api/models/$MODEL_REPO/tree/$revision").useHttp { api ->
                    val files = api.inputStream.bufferedReader().use { JSONArray(it.readText()) }
                    (0 until files.length()).asSequence().map(files::getJSONObject)
                        .first { it.optString("path") == MODEL_FILE }.getJSONObject("lfs").let { lfs ->
                            check(lfs.getLong("size") == TRANSLATION_MODEL_BYTES)
                            lfs.getString("oid").also { check(sha256Pattern.matches(it)) }
                        }
                }
                val sha = MessageDigest.getInstance("SHA-256")
                var total = 0L
                connection("$MODEL_HOST/$MODEL_REPO/resolve/$revision/$MODEL_FILE").useHttp { download ->
                    download.inputStream.buffered().use { input ->
                        part.outputStream().buffered().use { output ->
                            val buffer = ByteArray(128 * 1024)
                            var reported = 0L
                            while (true) {
                                ensureActive()
                                val count = input.read(buffer)
                                if (count < 0) break
                                total += count
                                check(total <= TRANSLATION_MODEL_BYTES)
                                sha.update(buffer, 0, count)
                                output.write(buffer, 0, count)
                                if (total - reported >= 2 * 1024 * 1024) {
                                    stateMutable.value = TranslationDownload(received = total)
                                    reported = total
                                }
                            }
                        }
                    }
                }
                ensureActive()
                check(total == TRANSLATION_MODEL_BYTES && sha.digest().hex() == expected) {
                    "Ukuran atau checksum model tidak cocok."
                }
                check(part.renameTo(file))
                val stream = metadata.startWrite()
                try {
                    stream.write(expected.toByteArray())
                    metadata.finishWrite(stream)
                } catch (error: Exception) {
                    metadata.failWrite(stream)
                    file.delete()
                    throw error
                }
                stateMutable.value = TranslationDownload(digest = expected)
            } catch (cancelled: CancellationException) {
                stateMutable.value = TranslationDownload()
                throw cancelled
            } catch (error: Exception) {
                stateMutable.value = TranslationDownload(error =
                    "Unduhan model gagal. Periksa koneksi dan penyimpanan, lalu coba lagi.")
            } finally {
                part.delete()
            }
        }
    }

    fun cancel() { operation?.cancel() }

    fun delete() {
        if (operation?.isCompleted == false || state.value.digest == null) return
        stateMutable.value = TranslationDownload(deleting = true)
        operation = scope.launch {
            try {
                unload()
                kotlinx.coroutines.withContext(Dispatchers.IO) {
                    if (file.exists()) check(file.delete())
                    metadata.delete()
                }
                stateMutable.value = TranslationDownload()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                stateMutable.value = TranslationDownload(digest = installedDigest(),
                    error = "Model tidak dapat dihapus. Coba lagi.")
            }
        }
    }

    private fun connection(url: String) = (URL(url).openConnection() as HttpURLConnection).apply {
        connectTimeout = 15_000
        readTimeout = 20_000
        instanceFollowRedirects = true
    }

    private inline fun <T> HttpURLConnection.useHttp(block: (HttpURLConnection) -> T): T =
        try {
            check(responseCode == HttpURLConnection.HTTP_OK)
            check(url.protocol == "https")
            block(this)
        } finally { disconnect() }
}

internal fun ByteArray.hex(): String = joinToString("") { "%02x".format(it.toInt() and 0xff) }
