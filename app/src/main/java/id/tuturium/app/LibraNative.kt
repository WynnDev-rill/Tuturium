package id.tuturium.app

import androidx.annotation.Keep
import java.io.IOException

/** Local Libra runtime. All generation stays in-process; model weights are downloaded separately. */
@Keep
object LibraNative {
    const val SAMPLE_RATE = 24_000
    val isAvailable: Boolean by lazy {
        try {
            System.loadLibrary("tuturium_libra")
            true
        } catch (_: UnsatisfiedLinkError) {
            false
        } catch (_: SecurityException) {
            false
        }
    }

    @Throws(IOException::class)
    fun create(modelPath: String, threads: Int, backend: String = "cpu"): Long {
        if (!isAvailable) throw IOException("Mesin suara Libra tidak tersedia pada perangkat ini.")
        return createNative(modelPath, threads, backend).also {
            if (it == 0L) throw IOException("Libra tidak dapat membuka model.")
        }
    }

    @Throws(IOException::class)
    fun synthesize(handle: Long, text: String, voice: String, style: String?, seed: Int = 0): ShortArray {
        if (handle == 0L) throw IOException("Sesi Libra sudah ditutup.")
        return synthesizeNative(handle, text, voice, style, seed)
    }

    fun cancel(handle: Long) {
        if (isAvailable && handle != 0L) cancelNative(handle)
    }

    fun destroy(handle: Long) {
        if (isAvailable && handle != 0L) destroyNative(handle)
    }

    private external fun createNative(modelPath: String, threads: Int, backend: String): Long
    private external fun synthesizeNative(handle: Long, text: String, voice: String, style: String?, seed: Int): ShortArray
    private external fun cancelNative(handle: Long)
    private external fun destroyNative(handle: Long)
}
