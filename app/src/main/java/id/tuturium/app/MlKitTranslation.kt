package id.tuturium.app

import com.google.android.gms.tasks.Task
import com.google.mlkit.common.model.RemoteModelManager
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.TranslateRemoteModel
import com.google.mlkit.nl.translate.Translation as MlTranslation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

internal class MlKitTranslation {
    private var activePair: Pair<String, String>? = null
    private var activeClient: Translator? = null

    fun supports(source: String, target: String): Boolean =
        TranslateLanguage.fromLanguageTag(source) != null && TranslateLanguage.fromLanguageTag(target) != null

    fun languagePackCount(source: String, target: String): Int {
        if (source == target || !supports(source, target)) return 0
        return downloadableLanguages(source, target).size
    }

    private fun downloadableLanguages(source: String, target: String): List<String> =
        listOf(source, target).mapNotNull(TranslateLanguage::fromLanguageTag)
            .distinct().filterNot { it == TranslateLanguage.ENGLISH }

    private fun client(source: String, target: String) = MlTranslation.getClient(
        TranslatorOptions.Builder()
            .setSourceLanguage(TranslateLanguage.fromLanguageTag(source)
                ?: throw TranslationUnavailable("Bahasa sumber belum didukung ML Kit."))
            .setTargetLanguage(TranslateLanguage.fromLanguageTag(target)
                ?: throw TranslationUnavailable("Bahasa tujuan belum didukung ML Kit."))
            .build()
    )

    suspend fun ready(source: String, target: String): Boolean {
        if (!supports(source, target)) return false
        val manager = RemoteModelManager.getInstance()
        return downloadableLanguages(source, target).all { language ->
            manager.isModelDownloaded(TranslateRemoteModel.Builder(language).build()).awaitResult()
        }
    }

    suspend fun download(source: String, target: String) {
        client(source, target).use { it.downloadModelIfNeeded().awaitResult() }
    }

    suspend fun hasPackages(): Boolean = RemoteModelManager.getInstance()
        .getDownloadedModels(TranslateRemoteModel::class.java).awaitResult().isNotEmpty()

    suspend fun deletePackages() {
        val manager = RemoteModelManager.getInstance()
        manager.getDownloadedModels(TranslateRemoteModel::class.java).awaitResult().forEach {
            manager.deleteDownloadedModel(it).awaitResult()
        }
    }

    fun close() {
        activeClient?.close()
        activeClient = null
        activePair = null
    }

    suspend fun translate(text: String, source: String, target: String): String {
        val pair = source to target
        val engine = activeClient?.takeIf { activePair == pair } ?: run {
            close()
            client(source, target).also {
                activeClient = it
                activePair = pair
            }
        }
        currentCoroutineContext().ensureActive()
        // The SDK Task cannot be cancelled. Keep this client owned by the page worker until it settles.
        val output = withContext(NonCancellable) { engine.translate(text).awaitResult() }
        return output.trim().ifBlank {
            throw TranslationUnavailable("ML Kit menghasilkan terjemahan kosong.")
        }
    }
}

private suspend fun <T> Task<T>.awaitResult(): T = suspendCancellableCoroutine { continuation ->
    addOnCompleteListener { task ->
        if (!continuation.isActive) return@addOnCompleteListener
        when {
            task.isSuccessful -> continuation.resume(task.result)
            task.isCanceled -> continuation.cancel()
            else -> continuation.resumeWithException(task.exception ?: IllegalStateException("ML Kit gagal."))
        }
    }
}
