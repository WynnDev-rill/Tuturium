package id.tuturium.app

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.provider.OpenableColumns
import android.system.Os
import android.system.OsConstants
import java.io.FileInputStream
import java.io.RandomAccessFile
import java.security.MessageDigest
import java.util.UUID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

internal enum class GgufProfile(val title: String) {
    TRANSLATEGEMMA("TranslateGemma"), HUNYUAN("Tencent HY-MT"), INSTRUCT("Model instruksi"),
    VOXNEXUS("VoxNexus-MT")
}

internal fun translationProfile(architecture: String, identity: String, chatSupported: Boolean): GgufProfile? {
    val name = identity.lowercase().filter(Char::isLetterOrDigit)
    return when {
        architecture == "t5gemma2" && "voxnexusmt" in name -> GgufProfile.VOXNEXUS
        architecture == "gemma3" && "translategemma" in name -> GgufProfile.TRANSLATEGEMMA
        !chatSupported -> null
        architecture in setOf("hunyuan-dense", "hunyuan-moe", "llama", "qwen2") &&
            ("hymt" in name || "hunyuanmt" in name) -> GgufProfile.HUNYUAN
        architecture in setOf("llama", "qwen2", "qwen3", "gemma3", "mistral3", "nemotron", "nemotron_h") &&
            ("instruct" in name || "nemotron" in name) -> GgufProfile.INSTRUCT
        else -> null
    }
}

internal data class LocalGguf(val id: String, val uri: Uri, val name: String, val profile: GgufProfile,
    val bytes: Long, val modified: Long)

internal class LocalTranslationModels(private val context: Context, private val changed: () -> Unit) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val preferences = context.getSharedPreferences("local-translation-models", Context.MODE_PRIVATE)
    private val resolver = context.contentResolver
    private val filesMutable = MutableStateFlow(read())
    val files = filesMutable.asStateFlow()
    private val selectedMutable = MutableStateFlow(preferences.getString("selected", null))
    val selected = selectedMutable.asStateFlow()
    private val busyMutable = MutableStateFlow(false)
    val busy = busyMutable.asStateFlow()
    private val errorMutable = MutableStateFlow<String?>(null)
    val error = errorMutable.asStateFlow()

    fun add(uri: Uri) = importFile(uri, null)

    fun useVoxFile(uri: Uri, onSelected: () -> Unit) = importFile(uri, onSelected)

    private fun importFile(uri: Uri, onVoxSelected: (() -> Unit)?) {
        if (busyMutable.value) return
        errorMutable.value = null
        if (onVoxSelected == null && files.value.any { it.uri == uri }) return
        busyMutable.value = true
        scope.launch {
            try {
                val item = withContext(Dispatchers.IO) {
                    val name = resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                        ?.use { if (it.moveToFirst()) it.getString(0) else null } ?: "Model GGUF"
                    resolver.openFileDescriptor(uri, "r")?.use { descriptor ->
                        val stat = Os.fstat(descriptor.fileDescriptor)
                        if (!OsConstants.S_ISREG(stat.st_mode) || stat.st_size <= 0)
                            throw TranslationUnavailable("Simpan file GGUF secara lokal, lalu pilih dari penyimpanan HP.")
                        val officialVox = stat.st_size == VOX_BYTES && sha256(descriptor) == VOX_SHA256
                        val profile = localGgufProfile(officialVox, onVoxSelected != null) {
                            val metadata = RandomAccessFile("/proc/self/fd/${descriptor.fd}", "r").use(::readGgufMetadata)
                            val identity = metadata.identity.ifBlank { name }
                            val supported = metadata.template?.let { NativeTranslation.supportsChatTemplate(it.toByteArray()) } ?: false
                            translationProfile(metadata.architecture, identity, supported)
                                ?: throw TranslationUnavailable("Model GGUF ini belum didukung untuk terjemahan.")
                        }
                        val original = LocalGguf(UUID.randomUUID().toString(), uri, name, profile, stat.st_size, stat.st_mtime)
                        resolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        original
                    } ?: throw TranslationUnavailable("File tidak dapat dibuka.")
                }
                save(files.value.filterNot { it.uri == uri } + item)
                if (onVoxSelected != null && select(item.id)) onVoxSelected()
            } catch (error: Exception) {
                errorMutable.value = (error as? TranslationUnavailable)?.message
                    ?: "File GGUF tidak dapat diakses. Pilih file lokal dan coba lagi."
            } catch (_: LinkageError) {
                errorMutable.value = "Runtime GGUF tidak tersedia pada perangkat ini."
            } finally {
                busyMutable.value = false
            }
        }
    }

    fun select(id: String?): Boolean {
        if (id != null && id != ML_KIT && files.value.none { it.id == id }) return false
        if (id == selected.value) return false
        preferences.edit().putString("selected", id).apply()
        selectedMutable.value = id
        changed()
        return true
    }

    fun detach(item: LocalGguf): Boolean {
        if (item !in files.value) return false
        val changedSelection = if (selected.value == item.id) select(null) else false
        save(files.value - item)
        runCatching { resolver.releasePersistableUriPermission(item.uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
        return changedSelection
    }

    fun open(item: LocalGguf): ParcelFileDescriptor {
        val descriptor = runCatching { resolver.openFileDescriptor(item.uri, "r") }.getOrNull()
            ?: throw TranslationUnavailable("Akses ke file GGUF hilang. Lepas model lalu tambahkan kembali.")
        try {
            val stat = Os.fstat(descriptor.fileDescriptor)
            if (stat.st_size != item.bytes || stat.st_mtime != item.modified)
                throw TranslationUnavailable("File GGUF telah berubah. Lepas model lalu tambahkan kembali.")
            return descriptor
        } catch (error: Exception) {
            descriptor.close()
            throw error
        }
    }

    private fun read(): List<LocalGguf> = runCatching {
        val array = JSONArray(preferences.getString("files", "[]"))
        List(array.length()) { index ->
            val row = array.getJSONObject(index)
            LocalGguf(row.getString("id"), Uri.parse(row.getString("uri")), row.getString("name"),
                GgufProfile.valueOf(row.getString("profile")), row.getLong("bytes"), row.getLong("modified"))
        }
    }.getOrDefault(emptyList())

    private fun sha256(descriptor: ParcelFileDescriptor): String {
        val digest = MessageDigest.getInstance("SHA-256")
        FileInputStream("/proc/self/fd/${descriptor.fd}").use { input ->
            val buffer = ByteArray(256 * 1024)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                digest.update(buffer, 0, count)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    private fun save(value: List<LocalGguf>) {
        val array = JSONArray()
        value.forEach { item ->
            array.put(JSONObject().put("id", item.id).put("uri", item.uri.toString()).put("name", item.name)
                .put("profile", item.profile.name).put("bytes", item.bytes).put("modified", item.modified))
        }
        preferences.edit().putString("files", array.toString()).apply()
        filesMutable.value = value
    }

    companion object {
        const val ML_KIT = "ml-kit"
        // Author's pinned file and digest in tools/voxnexus-mt/mobile-bench/models.json.
        private const val VOX_BYTES = 362_850_848L
        private const val VOX_SHA256 = "8e5bb02399d158d5d4ddf0f9a705115b60d8c2af4f301de43d2bcea7e2b9cd97"
    }
}

// The verified release targets the isolated VoxNexus runtime.
internal fun localGgufProfile(officialVox: Boolean, requireVox: Boolean,
    inspectGeneral: () -> GgufProfile): GgufProfile = when {
    officialVox -> GgufProfile.VOXNEXUS
    requireVox -> throw TranslationUnavailable(
        "Ukuran atau SHA-256 file berbeda dari VoxNexus-MT 0.6B Q4_0 resmi.")
    else -> inspectGeneral()
}
