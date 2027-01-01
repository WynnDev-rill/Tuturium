package id.tuturium.app

import androidx.annotation.Keep
import android.util.Log
import java.io.IOException

/** Local Libra runtime. Playback runs inside the private Libra worker; model weights are downloaded separately. */
@Keep
object LibraNative {
    const val SAMPLE_RATE = 24_000
    private val loadFailure: Throwable? by lazy {
        try {
            System.loadLibrary("tuturium_libra")
            null
        } catch (failure: UnsatisfiedLinkError) {
            Log.e("TuturiumLibra", "Could not load the native Libra runtime", failure)
            failure
        } catch (failure: SecurityException) {
            Log.e("TuturiumLibra", "Native Libra runtime permission failure", failure)
            failure
        }
    }
    val isAvailable: Boolean get() = loadFailure == null

    @Throws(IOException::class)
    fun create(modelPath: String, threads: Int, backend: String = "cpu"): Long {
        loadFailure?.let { failure ->
            throw IOException("Mesin Libra gagal dimuat: " + (failure.message ?: failure.javaClass.simpleName), failure)
        }
        return createNative(modelPath, threads, backend).also {
            if (it == 0L) throw IOException("Libra tidak dapat membuka model.")
        }
    }

    @Throws(IOException::class)
    fun synthesize(handle: Long, text: String, voice: String, style: String?, seed: Int = 0): ShortArray {
        if (handle == 0L) throw IOException("Sesi Libra sudah ditutup.")
        val samples = synthesizeFloat(handle, text, voice, style, seed)
        return ShortArray(samples.size) {
            kotlin.math.round(samples[it].coerceIn(-1f, 32767f / 32768f) * 32768f).toInt().toShort()
        }
    }

    @Throws(IOException::class)
    fun synthesizeFloat(handle: Long, text: String, voice: String, style: String?, seed: Int = 0): FloatArray =
        synthesizeNative(handle, text, voice, style, seed, null)
            ?: throw IOException("Libra tidak menghasilkan audio.")

    @Keep
    private class Sink(private val onChunk: (FloatArray) -> Boolean) {
        @Keep fun accept(chunk: FloatArray): Boolean = onChunk(chunk)
    }

    /** Synchronous, on the caller's synthesis thread. Each block is owned by the receiver. */
    @Throws(IOException::class)
    fun stream(handle: Long, text: String, voice: String, style: String?, seed: Int = 0,
               onChunk: (FloatArray) -> Boolean) {
        synthesizeNative(handle, text, voice, style, seed, Sink(onChunk))
    }

    fun cancel(handle: Long) {
        if (isAvailable && handle != 0L) cancelNative(handle)
    }

    fun destroy(handle: Long) {
        if (isAvailable && handle != 0L) destroyNative(handle)
    }

    private external fun createNative(modelPath: String, threads: Int, backend: String): Long
    private external fun synthesizeNative(handle: Long, text: String, voice: String, style: String?, seed: Int, sink: Sink?): FloatArray?
    private external fun cancelNative(handle: Long)
    private external fun destroyNative(handle: Long)
}
