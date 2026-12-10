package id.tuturium.app

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.util.AtomicFile
import java.io.File
import java.util.UUID

/** Local presentation only. Never edits the document, its checkpoints, or the Drive archive. */
internal object BookCovers {
    private const val MAX_EDGE = 480
    private const val MAX_SOURCE_EDGE = 24_000
    private const val MAX_SOURCE_PIXELS = 100_000_000L

    private fun file(context: Context, id: String): File {
        require(UUID.fromString(id).toString() == id)
        return File(context.noBackupFilesDir, "book-covers/$id.jpg")
    }

    private fun validateSize(width: Int, height: Int) {
        require(width in 1..MAX_SOURCE_EDGE && height in 1..MAX_SOURCE_EDGE &&
            width.toLong() * height <= MAX_SOURCE_PIXELS) { "Ukuran gambar tidak didukung." }
    }

    fun decodeSelected(context: Context, uri: Uri): Bitmap {
        if (Build.VERSION.SDK_INT >= 28) {
            return ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, uri)) { decoder, info, _ ->
                val (width, height) = info.size.let { it.width to it.height }
                validateSize(width, height)
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                val edge = maxOf(width, height)
                if (edge > MAX_EDGE) decoder.setTargetSize(
                    (width * MAX_EDGE / edge).coerceAtLeast(1),
                    (height * MAX_EDGE / edge).coerceAtLeast(1)
                )
            }
        }
        val resolver = context.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        val width = bounds.outWidth
        val height = bounds.outHeight
        validateSize(width, height)
        val edge = maxOf(width, height)
        var sample = 1
        while (edge / sample > MAX_EDGE * 2) sample *= 2
        val bitmap = checkNotNull(resolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
        }) { "Gambar tidak dapat dibaca." }
        val decodedEdge = maxOf(bitmap.width, bitmap.height)
        if (decodedEdge <= MAX_EDGE) return bitmap
        return Bitmap.createScaledBitmap(bitmap, (bitmap.width * MAX_EDGE / decodedEdge).coerceAtLeast(1),
            (bitmap.height * MAX_EDGE / decodedEdge).coerceAtLeast(1), true).also { bitmap.recycle() }
    }

    @Synchronized
    fun read(context: Context, id: String): Bitmap? = runCatching {
        AtomicFile(file(context, id)).openRead().use { BitmapFactory.decodeStream(it) }
    }.getOrNull()

    @Synchronized
    fun write(context: Context, id: String, bitmap: Bitmap?) {
        val destination = file(context, id)
        val atomic = AtomicFile(destination)
        if (bitmap == null) {
            atomic.delete()
            check(!destination.exists()) { "Sampul tidak dapat dihapus." }
            return
        }
        val stream = atomic.startWrite()
        try {
            check(bitmap.compress(Bitmap.CompressFormat.JPEG, 87, stream)) { "Gambar tidak dapat disimpan." }
            atomic.finishWrite(stream)
        } catch (error: Exception) {
            atomic.failWrite(stream)
            throw error
        }
    }
}
