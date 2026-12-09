package id.tuturium.app

import android.content.Context
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONObject

internal data class CatalogWorkRating(val average: Double, val count: Int)

internal fun catalogRatingIsbn(value: String?): String? {
    val isbn = value?.replace("-", "")?.filterNot(Char::isWhitespace)?.uppercase(Locale.ROOT) ?: return null
    return isbn.takeIf {
        when {
            it.matches(Regex("[0-9]{13}")) ->
                it.mapIndexed { i, c -> (c - '0') * if (i % 2 == 0) 1 else 3 }.sum() % 10 == 0
            it.matches(Regex("[0-9]{9}[0-9X]")) ->
                it.mapIndexed { i, c -> (if (c == 'X') 10 else c - '0') * (10 - i) }.sum() % 11 == 0
            else -> false
        }
    }
}

internal fun catalogWorkRating(json: JSONObject, isbn: String): CatalogWorkRating? {
    val docs = json.optJSONArray("docs") ?: return null
    if (json.optInt("numFound", docs.length()) != 1 || docs.length() != 1) return null
    val doc = docs.optJSONObject(0) ?: return null
    val editions = doc.optJSONArray("isbn") ?: return null
    if ((0 until editions.length()).none { catalogRatingIsbn(editions.optString(it)) == isbn }) return null
    val average = doc.optDouble("ratings_average")
    val count = doc.optInt("ratings_count")
    return if (average in 1.0..5.0 && count > 0) CatalogWorkRating(average, count) else null
}

/** Live work ratings are optional, opened by the reader, and never fetched for a scrolling list. */
internal object CatalogRatings {
    private const val ttl = 24L * 60 * 60 * 1000
    private val lock = Mutex()
    private var lastRequest = 0L

    suspend fun lookup(context: Context, isbn: String): CatalogWorkRating? = withContext(Dispatchers.IO) {
        lock.withLock {
            val prefs = context.getSharedPreferences("book_catalog_rating_v1", Context.MODE_PRIVATE)
            val cached = prefs.getString(isbn, null)?.split('|')
            val now = System.currentTimeMillis()
            val age = cached?.getOrNull(0)?.toLongOrNull()?.let { now - it }
            if (cached != null && age != null && age in 0 until ttl) {
                val avg = cached.getOrNull(1)?.toDoubleOrNull()
                val count = cached.getOrNull(2)?.toIntOrNull()
                return@withLock if (avg != null && count != null) CatalogWorkRating(avg, count) else null
            }
            val remaining = 1_100L - (android.os.SystemClock.elapsedRealtime() - lastRequest)
            if (remaining > 0) delay(remaining)
            lastRequest = android.os.SystemClock.elapsedRealtime()
            val url = URL("https://openlibrary.org/search.json?q=isbn%3A$isbn&fields=isbn,ratings_average,ratings_count&limit=2")
            val connection = url.openConnection() as HttpURLConnection
            try {
                connection.instanceFollowRedirects = false
                connection.connectTimeout = 3_500
                connection.readTimeout = 4_000
                connection.setRequestProperty("Accept", "application/json")
                connection.setRequestProperty("User-Agent", "Tuturium book detail")
                if (connection.responseCode != HttpURLConnection.HTTP_OK) return@withLock null
                val response = connection.inputStream.bufferedReader(Charsets.UTF_8).use {
                    val buffer = CharArray(256 * 1024)
                    val n = it.read(buffer, 0, buffer.size)
                    if (n < 0) throw IOException("Empty rating response")
                    val result = StringBuilder().append(buffer, 0, n)
                    while (result.length < buffer.size) {
                        val extra = it.read(buffer, 0, minOf(4096, buffer.size - result.length))
                        if (extra <= 0) break
                        result.append(buffer, 0, extra)
                    }
                    if (result.length == buffer.size) throw IOException("Oversized rating response")
                    result.toString()
                }
                val rating = catalogWorkRating(JSONObject(response), isbn)
                prefs.edit().putString(isbn, "$now|${rating?.average.orEmptyValue()}|${rating?.count.orEmptyValue()}").apply()
                rating
            } catch (_: IOException) {
                null
            } catch (_: org.json.JSONException) {
                null
            } finally {
                connection.disconnect()
            }
        }
    }

    private fun Number?.orEmptyValue() = this?.toString().orEmpty()
}
