package id.tuturium.app

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.util.AtomicFile
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File
import java.io.FileNotFoundException
import java.util.UUID

/** Local cover state kept separately from the document and its reading progress. */
internal object BookCovers {
    private const val MAX_EDGE = 480
    const val MAX_BYTES = 512 * 1024
    const val MAX_REVISION = 253_402_300_799_999L // Limit accepted remote clock values.
    data class Snapshot(val revision: Long, val jpeg: ByteArray?)
    private const val MAX_SOURCE_EDGE = 24_000
    private const val MAX_SOURCE_PIXELS = 100_000_000L

    private fun file(context: Context, id: String, type: String): File {
        require(UUID.fromString(id).toString() == id)
        return File(context.noBackupFilesDir, "book-covers/$id.$type")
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
        snapshot(context, id)?.jpeg?.let { BitmapFactory.decodeByteArray(it, 0, it.size) }
    }.getOrNull()

    @Synchronized
    fun snapshot(context: Context, id: String): Snapshot? {
        val current = file(context, id, "cover")
        try {
            return AtomicFile(current).openRead().use { stream ->
                require(stream.channel.size() in 8L..(8L + MAX_BYTES)) { "Ukuran sampul tidak valid." }
                val input = DataInputStream(stream.buffered())
                val revision = input.readLong()
                require(revision in 1..MAX_REVISION) { "Revisi sampul tidak valid." }
                Snapshot(revision, input.readBytes().takeIf { it.isNotEmpty() })
            }
        } catch (_: FileNotFoundException) {
            // 1.3.51 stored JPEGs only. Keep them without requiring another photo selection.
            val legacy = file(context, id, "jpg")
            return try {
                AtomicFile(legacy).openRead().use { stream ->
                    require(stream.channel.size() in 1L..MAX_BYTES.toLong()) { "Ukuran sampul tidak valid." }
                    Snapshot(legacy.lastModified().coerceIn(1, MAX_REVISION), stream.readBytes())
                }
            } catch (_: FileNotFoundException) { null }
        }
    }

    @Synchronized
    fun write(context: Context, id: String, bitmap: Bitmap?) {
        val revision = maxOf(System.currentTimeMillis(), (snapshot(context, id)?.revision ?: 0L) + 1)
            .coerceIn(1, MAX_REVISION)
        val jpeg = bitmap?.let {
            val bytes = ByteArrayOutputStream()
            check(it.compress(Bitmap.CompressFormat.JPEG, 87, bytes) && bytes.size() in 1..MAX_BYTES) {
                "Gambar tidak dapat disimpan."
            }
            bytes.toByteArray()
        }
        persist(context, id, Snapshot(revision, jpeg))
    }

    fun validateArchiveImage(jpeg: File) {
        require(jpeg.length() in 1L..MAX_BYTES.toLong()) { "Ukuran sampul arsip tidak valid." }
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(jpeg.path, options)
        require(options.outMimeType == "image/jpeg" && options.outWidth in 1..MAX_EDGE &&
            options.outHeight in 1..MAX_EDGE) { "Gambar sampul arsip tidak valid." }
    }

    @Synchronized
    fun restore(context: Context, id: String, revision: Long, jpeg: File?) {
        val local = snapshot(context, id)
        if (local != null && local.revision >= revision) return
        persist(context, id, Snapshot(revision, jpeg?.readBytes()))
    }

    private fun persist(context: Context, id: String, snapshot: Snapshot) {
        val atomic = AtomicFile(file(context, id, "cover"))
        val stream = atomic.startWrite()
        try {
            val output = DataOutputStream(stream)
            output.writeLong(snapshot.revision)
            snapshot.jpeg?.let(output::write)
            atomic.finishWrite(stream)
        } catch (error: Exception) {
            atomic.failWrite(stream)
            throw error
        }
        AtomicFile(file(context, id, "jpg")).delete()
    }

    @Synchronized
    fun purge(context: Context, id: String) {
        AtomicFile(file(context, id, "cover")).delete()
        AtomicFile(file(context, id, "jpg")).delete()
    }
}
