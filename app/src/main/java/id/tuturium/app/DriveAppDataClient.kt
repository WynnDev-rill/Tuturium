package id.tuturium.app

import android.util.Log
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.security.MessageDigest
import java.io.RandomAccessFile

/** Small Drive v3 REST client. Uses only drive.appdata and never persists tokens.
 * All methods block and must run on Dispatchers.IO, not the UI thread. */
internal interface DriveBackupTransport {
    fun findArchive(name: String = DriveAppDataClient.FILE_NAME): DriveAppDataClient.RemoteFile?
    fun download(remote: DriveAppDataClient.RemoteFile, destination: File, maxBytes: Long = Long.MAX_VALUE)
    fun availableBytes(): Long? = null
    fun upload(source: File, existing: DriveAppDataClient.RemoteFile?, name: String = DriveAppDataClient.FILE_NAME,
        mime: String = "application/zip", onBytes: (Long) -> Unit = {}): DriveAppDataClient.RemoteFile
}

internal class DriveAppDataClient(private val token: String, private val requireNetwork: () -> Unit = {}) :
    DriveBackupTransport {
    init { require(token.isNotBlank()) }

    data class RemoteFile(val id: String, val md5: String?, val bytes: Long = 0, val modifiedAt: Long = 0)

    fun accountEmail(): String? = json("$API/about?fields=user(emailAddress)")
        .optJSONObject("user")?.optString("emailAddress")?.takeIf(String::isNotBlank)

    override fun findArchive(name: String): RemoteFile? {
        require(name.matches(Regex("[a-z0-9.-]+")) )
        val query = URLEncoder.encode("name = '$name' and trashed = false", "UTF-8")
        val url = "$API/files?spaces=appDataFolder&q=$query&fields=nextPageToken,files(id,name,md5Checksum,size,modifiedTime)&pageSize=100"
        var page = ""
        do {
            val response = json(url + "&orderBy=modifiedTime%20desc" +
                if (page.isBlank()) "" else "&pageToken=" + URLEncoder.encode(page, "UTF-8"))
            val files = response.optJSONArray("files")
            if (files != null && files.length() > 0) {
                val file = files.getJSONObject(0)
                return RemoteFile(file.getString("id"), file.optString("md5Checksum").ifBlank { null }, file.optLong("size"),
                    runCatching { java.time.Instant.parse(file.getString("modifiedTime")).toEpochMilli() }.getOrDefault(0))
            }
            page = response.optString("nextPageToken")
        } while (page.isNotBlank())
        return null
    }

    override fun availableBytes(): Long? =
        remainingDriveBytes(json("$API/about?fields=storageQuota(limit,usage)").optJSONObject("storageQuota"))

    override fun download(remote: RemoteFile, destination: File, maxBytes: Long) {
        require(maxBytes > 0L && remote.bytes >= 0L)
        val expected = remote.bytes.takeIf { it > 0L }
        if (expected != null && expected > maxBytes) throw CloudAccessException("Berkas cadangan Drive melebihi ukuran yang diharapkan.")
        if (expected != null) destination.parentFile?.let { DriveArchive.checkSpace(it, expected) }
        val bound = expected ?: maxBytes
        val conn = connection("$API/files/${remote.id}?alt=media", "GET")
        try {
            checkResponse(conn)
            destination.outputStream().buffered().use { out ->
                conn.inputStream.use { input ->
                    val buffer = ByteArray(65536)
                    var bytes = 0L
                    while (true) {
                        requireNetwork()
                        val read = input.read(buffer)
                        if (read < 0) break
                        bytes = Math.addExact(bytes, read.toLong())
                        if (bytes > bound) throw CloudAccessException("Ukuran berkas cadangan Drive tidak cocok.")
                        out.write(buffer, 0, read)
                    }
                }
            }
            if (expected != null && destination.length() != expected) throw IOException("Berkas Drive tidak lengkap.")
            if (remote.md5 != null && remote.md5 != checksum(destination))
                throw IOException("Checksum arsip Google Drive tidak cocok.")
        } finally {
            conn.disconnect()
        }
    }

    override fun upload(source: File, existing: RemoteFile?, name: String, mime: String, onBytes: (Long) -> Unit): RemoteFile {
        require(source.isFile && source.length() > 0)
        val endpoint = if (existing == null)
            "$UPLOAD/files?uploadType=resumable&fields=id,md5Checksum"
        else "$UPLOAD/files/${existing.id}?uploadType=resumable&fields=id,md5Checksum"
        val init = connection(endpoint, "POST").apply {
            if (existing != null) setRequestProperty("X-HTTP-Method-Override", "PATCH")
            setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            setRequestProperty("X-Upload-Content-Type", mime)
            setRequestProperty("X-Upload-Content-Length", source.length().toString())
            doOutput = true
        }
        val metadata = if (existing == null)
            JSONObject().put("name", name).put("mimeType", mime)
                .put("parents", org.json.JSONArray().put("appDataFolder"))
        else JSONObject().put("name", name)
        val sessionUrl: String
        try {
            val bytes = metadata.toString().toByteArray(Charsets.UTF_8)
            init.setFixedLengthStreamingMode(bytes.size)
            init.outputStream.use { it.write(bytes) }
            checkResponse(init)
            sessionUrl = init.getHeaderField("Location")
                ?: throw IOException("Google Drive tidak mengembalikan sesi unggah.")
            require(sessionUrl.startsWith("https://www.googleapis.com/")) {
                "URL sesi unggahan tidak valid."
            }
        } finally {
            init.disconnect()
        }
        val length = source.length()
        var offset = 0L
        var reported = 0L
        var stalls = 0
        RandomAccessFile(source, "r").use { file ->
            while (offset < length) {
                val size = minOf(CHUNK_SIZE.toLong(), length - offset).toInt()
                val end = offset + size - 1
                val request = connection(sessionUrl, "PUT").apply {
                    setRequestProperty("Content-Type", mime)
                    setRequestProperty("Content-Range", "bytes $offset-$end/$length")
                    setFixedLengthStreamingMode(size)
                    doOutput = true
                }
                try {
                    request.outputStream.use { output ->
                        file.seek(offset)
                        val buffer = ByteArray(65536)
                        var remaining = size
                        while (remaining > 0) {
                            val n = file.read(buffer, 0, minOf(buffer.size, remaining))
                            if (n <= 0) throw IOException("Arsip lokal terpotong.")
                            requireNetwork()
                            output.write(buffer, 0, n)
                            remaining -= n
                            val written = offset + size - remaining
                            if (written > reported) {
                                reported = written
                                onBytes(written)
                            }
                        }
                    }
                    val status = request.responseCode
                    if (status == 308) {
                        val next = nextDriveUploadOffset(request.getHeaderField("Range"), offset, end)
                        if (next == offset && ++stalls == 3) throw CloudAccessException("Unggahan Drive terhenti. Coba lagi.")
                        if (next > offset) stalls = 0
                        offset = next
                    } else {
                        checkResponse(request)
                        val completed = JSONObject(request.inputStream.bufferedReader().use { it.readText() })
                        val id = completed.optString("id").takeIf { it.isNotBlank() }
                            ?: existing?.id
                            ?: throw IOException("Google Drive tidak mengembalikan file ID.")
                        val md5 = completed.optString("md5Checksum").ifBlank { null }
                        if (md5 != null && md5 != checksum(source))
                            throw IOException("Unggahan Drive gagal diverifikasi.")
                        return RemoteFile(id, md5)
                    }
                } finally {
                    request.disconnect()
                }
            }
        }
        throw IOException("Google Drive tidak menyelesaikan unggahan.")
    }

    private fun json(url: String): JSONObject {
        val conn = connection(url, "GET")
        return try {
            checkResponse(conn)
            JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
        } finally { conn.disconnect() }
    }

    private fun connection(url: String, method: String): HttpURLConnection {
        requireNetwork()
        return (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 25_000
            readTimeout = 90_000
            setRequestProperty("Authorization", "Bearer $token")
            setRequestProperty("Accept", "application/json")
            useCaches = false
            instanceFollowRedirects = false
        }

    }

    private fun checkResponse(conn: HttpURLConnection) {
        val status = conn.responseCode
        if (status !in 200..299) {
            // Never log OAuth tokens or raw HTTP response bodies.
            Log.w("TuturiumCloud", "Drive API returned HTTP $status")
            val reason = if (status == 403 || status == 429) runCatching {
                conn.errorStream?.bufferedReader()?.use { reader ->
                    val buffer = CharArray(8192)
                    val size = reader.read(buffer)
                    if (size > 0) JSONObject(String(buffer, 0, size)).optJSONObject("error")
                        ?.optJSONArray("errors")?.optJSONObject(0)?.optString("reason") else null
                }
            }.getOrNull() else null
            throw DriveHttpException(status, when (status) {
                401 -> "Akses Google Drive kedaluwarsa. Hubungkan kembali akun."
                403 -> when (reason) {
                    "storageQuotaExceeded" -> "Penyimpanan Google Drive penuh. Kosongkan ruang lalu coba lagi."
                    "rateLimitExceeded", "userRateLimitExceeded", "dailyLimitExceeded" -> "Batas layanan Google Drive tercapai. Coba lagi nanti."
                    else -> "Izin Google Drive ditolak. Izinkan penyimpanan aplikasi."
                }
                429, 500, 502, 503, 504 -> "Google Drive sedang sibuk. Coba lagi."
                else -> "Google Drive gagal (HTTP $status)."
            })
        }
    }

    companion object {
        const val FILE_NAME = "tuturium-cloud-v1.zip"
        private const val API = "https://www.googleapis.com/drive/v3"
        private const val UPLOAD = "https://www.googleapis.com/upload/drive/v3"
        private const val CHUNK_SIZE = 8 * 1024 * 1024

        fun checksum(file: File, algorithm: String = "MD5"): String {
            val digest = MessageDigest.getInstance(algorithm)
            file.inputStream().buffered().use { input ->
                val block = ByteArray(65536)
                while (true) {
                    val n = input.read(block)
                    if (n < 0) break
                    digest.update(block, 0, n)
                }
            }
            return digest.digest().joinToString("") { "%02x".format(it) }
        }
    }
}

internal fun nextDriveUploadOffset(range: String?, offset: Long, end: Long): Long {
    if (range == null) return offset
    val confirmed = Regex("^bytes=0-([0-9]+)$").matchEntire(range)?.groupValues?.get(1)?.toLongOrNull()
    if (confirmed == null || confirmed > end || confirmed < offset - 1) {
        throw CloudAccessException("Drive mengembalikan posisi unggahan yang tidak valid.")
    }
    return confirmed + 1
}

/** Drive reports int64 quantities as decimal strings. Missing limit means no reported cap. */
internal fun remainingDriveBytes(quota: JSONObject?): Long? {
    val limit = quota?.optString("limit")?.toLongOrNull()?.takeIf { it >= 0 } ?: return null
    val usage = quota.optString("usage").toLongOrNull()?.takeIf { it >= 0 } ?: return null
    return (limit - usage).coerceAtLeast(0)
}

internal fun requireDriveSpace(available: Long?, additional: Long) {
    require(additional >= 0)
    if (available != null && additional > available) {
        throw CloudAccessException("Ruang Google Drive tidak cukup untuk cadangan baru. Kosongkan ruang lalu coba lagi.")
    }
}
