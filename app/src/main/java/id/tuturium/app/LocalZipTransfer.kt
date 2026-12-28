package id.tuturium.app

import android.content.Context
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.system.Os
import android.system.OsConstants
import java.io.File
import java.io.IOException

/** One transfer at a time. Cancellation ends before database changes or ZIP finalization. */
internal class LocalZipTransfer(private val context: Context, private val report: (Int, Boolean) -> Unit) {
    private var accepting = true
    @Volatile private var cancelled = false
    private var last = -1
    class Cancelled : IOException()

    @Synchronized fun cancel() {
        if (accepting) cancelled = true
    }

    @Synchronized private fun progress(value: Int, finish: Boolean = false) {
        if (cancelled) throw Cancelled()
        if (finish) accepting = false
        if (value != last || finish) {
            last = value
            report(value, accepting)
        }
    }

    private val resolver = context.contentResolver
    private val archive = DriveArchive(context)

    fun save(uri: Uri) {
        try {
            archive.exportLocal({ progress(it, it == 100) }) { estimate ->
                progress(0)
                val descriptor = requireNotNull(resolver.openFileDescriptor(uri, "wt"))
                try {
                    val fd = descriptor.fileDescriptor
                    // Document providers can also return a pipe with no inspectable capacity.
                    if (OsConstants.S_ISREG(Os.fstat(fd).st_mode)) {
                        val available = runCatching {
                            val stats = Os.fstatvfs(fd)
                            Math.multiplyExact(stats.f_bavail, stats.f_frsize)
                        }.getOrNull()
                        if (available != null && available < estimate) throw DriveArchive.Companion.SpaceRequired()
                    }
                    ParcelFileDescriptor.AutoCloseOutputStream(descriptor)
                } catch (e: Exception) {
                    descriptor.close()
                    throw e
                }
            }
        } catch (e: Exception) {
            // Only called for a fresh ACTION_CREATE_DOCUMENT result.
            runCatching { android.provider.DocumentsContract.deleteDocument(resolver, uri) }
            throw e
        }
    }

    fun restore(uri: Uri): Int {
        val temp = File.createTempFile("local-backup-", ".zip", context.cacheDir)
        try {
            requireNotNull(resolver.openAssetFileDescriptor(uri, "r")).use { asset ->
                val size = asset.length
                if (size > 0) DriveArchive.checkSpace(context.cacheDir, size)
                asset.createInputStream().use { input ->
                    temp.outputStream().buffered().use { output ->
                        val buffer = ByteArray(65536)
                        var total = 0L
                        while (true) {
                            val read = input.read(buffer)
                            if (read < 0) break
                            if (size <= 0 && total % (8L * 1024 * 1024) < read)
                                DriveArchive.checkSpace(context.cacheDir, read.toLong())
                            output.write(buffer, 0, read)
                            total += read
                            progress(if (size <= 0) -1 else (20.0 * total / size).toInt().coerceIn(0, 20))
                        }
                        if (size >= 0) require(total == size)
                    }
                }
            }
            return archive.restore(temp, local = true) { progress(it, it == 90) }
        } finally {
            temp.delete()
        }
    }
}
