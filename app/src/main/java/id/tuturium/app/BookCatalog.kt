package id.tuturium.app

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URI
import java.text.Normalizer
import java.util.Locale
import java.util.UUID
import org.json.JSONArray
import org.json.JSONObject
import org.jsoup.Jsoup
import org.jsoup.parser.Parser

internal data class BookSource(val id: String, val name: String, val url: String? = null)
internal data class BookCatalogEntry(
    val title: String, val authors: String, val categories: List<String>, val summary: String,
    val cover: String?, val file: String, val format: BookFileFormat
)
internal data class BookCatalogSection(val name: String, val url: String)
internal data class BookCatalogPage(
    val books: List<BookCatalogEntry>, val sections: List<BookCatalogSection> = emptyList(),
    val next: String? = null
)

internal enum class BookFileFormat(val extension: String, val mime: String) {
    EPUB("epub", "application/epub+zip"), PDF("pdf", "application/pdf"),
    DOCX("docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document"),
    TEXT("txt", "text/plain");

    companion object {
        fun from(type: String, link: String): BookFileFormat? {
            val mime = type.substringBefore(';').trim()
            return entries.firstOrNull { it.mime.equals(mime, true) }
                ?: entries.firstOrNull {
                    mime in listOf("", "application/octet-stream") &&
                        runCatching { URI(link).path.orEmpty() }.getOrDefault("").endsWith(".${it.extension}", true)
                }
        }
    }
}

internal class BookSources(private val context: Context) {
    private val prefs = context.getSharedPreferences("book_sources", Context.MODE_PRIVATE)

    fun all(): List<BookSource> = builtIn + custom()
    fun active(): BookSource? = all().firstOrNull { it.id == prefs.getString("active", null) }
    fun select(source: BookSource?) { prefs.edit().putString("active", source?.id).apply() }

    fun add(source: BookSource): BookSource {
        val items = custom()
        items.firstOrNull { it.url == source.url }?.let { return it }
        save(items + source)
        return source
    }

    fun remove(source: BookSource) {
        if (source.url == null) return
        if (active()?.id == source.id) select(null)
        save(custom().filterNot { it.id == source.id })
    }

    private fun custom(): List<BookSource> = runCatching {
        val entries = JSONArray(prefs.getString("custom", "[]"))
        entries.objects().mapNotNull { item ->
            val url = catalogUrl(item.optString("catalogUrl")) ?: return@mapNotNull null
            BookSource(item.getString("id"), item.getString("name"), url)
        }
    }.getOrDefault(emptyList())

    private fun save(sources: List<BookSource>) {
        val items = JSONArray(sources.map { JSONObject().put("id", it.id).put("name", it.name)
            .put("catalogUrl", it.url) })
        prefs.edit().putString("custom", items.toString()).apply()
    }

    fun load(source: BookSource, url: String?): BookCatalogPage {
        if (url == null && source.url == null) {
            val file = "book-catalog/${source.id}.json"
            return context.assets.open(file).use { parseJsonBooks(JSONObject(it.readCatalogText()), null, builtIn = true) }
        }
        val requested = requireNotNull(catalogUrl(url ?: source.url.orEmpty()))
        val connection = URI(requested).toURL().openConnection() as HttpURLConnection
        return try {
            connection.connectTimeout = 12_000
            connection.readTimeout = 16_000
            connection.setRequestProperty("Accept", "application/opds+json, application/atom+xml, application/json, application/xml")
            check(connection.responseCode in 200..299)
            val address = requireNotNull(catalogUrl(connection.url.toString()))
            connection.inputStream.use { parseBookCatalog(it.readCatalogText(), address) }
        } finally { connection.disconnect() }
    }

    companion object {
        private val builtIn = listOf(BookSource("gutenberg", "Project Gutenberg"),
            BookSource("standard", "Standard Ebooks"))
    }
}

internal fun catalogUrl(value: String, base: String? = null): String? = runCatching {
    if (value.isBlank()) return null
    val reference = value.trim()
    val uri = when {
        base == null -> URI(reference)
        reference.startsWith('?') -> URI(base.substringBefore('#').substringBefore('?') + reference)
        else -> URI(base).resolve(reference)
    }
    uri.takeIf { it.scheme.equals("https", true) && !it.host.isNullOrBlank() && it.userInfo == null }
        ?.normalize()?.toASCIIString()
}.getOrNull()

internal fun connectorFromUrl(url: String, name: String = ""): BookSource {
    val address = requireNotNull(catalogUrl(url)) { "Masukkan tautan katalog HTTPS yang valid." }
    val label = name.trim().ifEmpty { URI(address).host }.take(70)
    return BookSource(UUID.randomUUID().toString(), label, address)
}

internal fun readBookConnector(text: String): BookSource {
    val objectValue = JSONObject(text)
    require(objectValue.optInt("version", -1) == 1) { "Format konektor belum didukung." }
    return connectorFromUrl(objectValue.getString("catalogUrl"), objectValue.optString("name"))
}

internal fun InputStream.readCatalogText(limit: Int = 4 * 1024 * 1024): String {
    val result = readNBytesCompat(limit + 1)
    require(result.size <= limit) { "Berkas katalog terlalu besar." }
    return result.toString(Charsets.UTF_8).removePrefix("\uFEFF")
}

private fun InputStream.readNBytesCompat(limit: Int): ByteArray {
    val output = java.io.ByteArrayOutputStream()
    val buffer = ByteArray(8192)
    while (output.size() < limit) {
        val count = read(buffer, 0, minOf(buffer.size, limit - output.size()))
        if (count < 0) break
        output.write(buffer, 0, count)
    }
    return output.toByteArray()
}

internal fun parseBookCatalog(input: String, base: String?): BookCatalogPage =
    if (input.trimStart().startsWith("<")) parseAtomBooks(input, base)
    else parseJsonBooks(JSONObject(input), base)

private fun JSONArray?.objects(): List<JSONObject> =
    if (this == null) emptyList() else (0 until length()).mapNotNull(::optJSONObject)

private val nonBooks = Regex("(^|[^a-z])(article|journal|periodical|thesis|dissertation|report|paper|preprint|magazine|proceedings|artikel|jurnal|makalah|skripsi|laporan)([^a-z]|$)",
    RegexOption.IGNORE_CASE)

private fun isBookType(type: String): Boolean =
    !nonBooks.containsMatchIn(type) && (type.equals("book", true) || type.equals("monograph", true) ||
        type.endsWith("/Book", true) || type.endsWith(":Book", true))

private fun bookType(type: String, identifier: String): String =
    if (type.isBlank() || type.equals("text", true) || type.endsWith("/Text", true)) {
        if (identifier.contains("isbn", ignoreCase = true) ||
            identifier.replace("-", "").matches(Regex("[0-9]{9}[0-9Xx]|97[89][0-9]{10}"))) "book" else ""
    } else type

private fun bookEntry(title: String, author: String, tags: List<String>, summary: String,
    kind: String, cover: String?, downloads: List<Pair<String, String>>, base: String?): BookCatalogEntry? {
    if (title.isBlank() || !isBookType(kind)) return null
    val file = downloads.asSequence().mapNotNull { (href, type) ->
        val url = catalogUrl(href, base) ?: return@mapNotNull null
        val format = BookFileFormat.from(type, url) ?: return@mapNotNull null
        url to format
    }.minByOrNull { it.second.ordinal } ?: return null
    return BookCatalogEntry(title.trim().take(240), author.trim().take(180),
        tags.map(String::trim).filter(String::isNotEmpty).distinct().take(20),
        Jsoup.parse(summary.take(6000)).text().take(480), cover?.let { catalogUrl(it, base) },
        file.first, file.second)
}

private fun JSONObject.relations(): List<String> = when (val rel = opt("rel")) {
    is JSONArray -> (0 until rel.length()).map(rel::optString)
    is String -> rel.split(' ')
    else -> emptyList()
}

private fun List<String>.isAcquisition() = any {
    val relation = it.replaceFirst("https://opds-spec.org/", "http://opds-spec.org/")
    relation in setOf("http://opds-spec.org/acquisition", "http://opds-spec.org/acquisition/open-access", "open-access")
}

private fun parseJsonBooks(root: JSONObject, base: String?, builtIn: Boolean = false): BookCatalogPage {
    require(root.has("books") || root.has("publications") || root.has("navigation") || root.has("groups")) {
        "Format katalog tidak didukung."
    }
    val inline = root.optJSONArray("books").objects().mapNotNull { item ->
        val type = item.optString("type")
        if (type.isBlank()) return@mapNotNull null
        val tags = item.optJSONArray("categories")?.let { a -> (0 until a.length()).map(a::optString) }.orEmpty()
        bookEntry(item.optString("title"), item.optString("author"), tags, item.optString("summary"),
            type, item.optString("cover"), listOf(item.optString("download") to item.optString("mime")), base)
            ?.let { book ->
                val asset = item.optString("coverAsset")
                if (builtIn && asset.matches(Regex("[a-z0-9_-]+\\.webp")))
                    book.copy(cover = "file:///android_asset/book-catalog/covers/$asset")
                else book
            }
    }
    val groups = root.optJSONArray("groups").objects()
    val publications = root.optJSONArray("publications").objects() +
        groups.flatMap { it.optJSONArray("publications").objects() }
    val parsed = publications.mapNotNull { entry ->
        val meta = entry.optJSONObject("metadata") ?: return@mapNotNull null
        val links = entry.optJSONArray("links").objects()
        val author = when (val value = meta.opt("author")) {
            is JSONArray -> (0 until value.length()).mapNotNull { i -> value.optJSONObject(i)?.optString("name") ?: (value.opt(i) as? String) }
                .joinToString(", ")
            is JSONObject -> value.optString("name")
            is String -> value
            else -> ""
        }
        val tags = meta.optJSONArray("subject")?.let { items ->
            (0 until items.length()).mapNotNull { i -> items.optJSONObject(i)?.optString("name") ?: (items.opt(i) as? String) }
        }.orEmpty()
        val cover = entry.optJSONArray("images").objects().firstOrNull()?.optString("href")
        val type = (meta.optJSONArray("@type")?.let { options ->
            (0 until options.length()).map(options::optString).firstOrNull(::isBookType)
        } ?: meta.optString("@type"))
        bookEntry(meta.optString("title"), author, tags, meta.optString("description"),
            bookType(type, meta.optString("identifier").ifBlank { meta.optString("isbn") }), cover, links.filter { it.relations().isAcquisition() }
                .map { it.optString("href") to it.optString("type") }, base)
    }
    val navigation = root.optJSONArray("navigation").objects() +
        groups.flatMap { it.optJSONArray("navigation").objects() }
    val sections = navigation.mapNotNull { item ->
        val link = catalogUrl(item.optString("href"), base) ?: return@mapNotNull null
        val name = item.optString("title").trim().take(140)
        name.takeIf(String::isNotBlank)?.let { BookCatalogSection(it, link) }
    }.distinctBy { it.url }
    val next = root.optJSONArray("links").objects().firstOrNull { "next" in it.relations() }
        ?.optString("href")?.let { catalogUrl(it, base) }
    return BookCatalogPage((inline + parsed).distinctBy { it.file }, sections, next)
}

private fun parseAtomBooks(input: String, base: String?): BookCatalogPage {
    val document = Jsoup.parse(input, base.orEmpty(), Parser.xmlParser())
    val feed = document.getElementsByTag("feed").first() ?: error("Format katalog tidak didukung.")
    val sections = mutableListOf<BookCatalogSection>()
    val books = feed.children().filter { it.tagName() == "entry" }.mapNotNull { entry ->
        fun text(tag: String) = entry.children().firstOrNull { it.tagName() == tag }?.text().orEmpty()
        val links = entry.children().filter { it.tagName() == "link" }
        val files = links.filter { it.attr("rel").split(' ').isAcquisition() }
        if (files.isEmpty()) {
            val navigation = links.firstOrNull {
                it.attr("type").startsWith("application/atom+xml") &&
                    it.attr("rel") in listOf("", "subsection", "http://opds-spec.org/sort/new")
            }
            val url = navigation?.attr("href")?.let { catalogUrl(it, base) }
            if (url != null && text("title").isNotBlank()) sections.add(BookCatalogSection(text("title").take(140), url))
            return@mapNotNull null
        }
        val authors = entry.getElementsByTag("author").mapNotNull { it.getElementsByTag("name").first()?.text() }
        val tags = entry.getElementsByTag("category").map { it.attr("label").ifBlank { it.attr("term") } }
        val cover = links.firstOrNull { it.attr("rel") == "http://opds-spec.org/image" }
            ?: links.firstOrNull { it.attr("rel") == "http://opds-spec.org/image/thumbnail" }
        bookEntry(text("title"), authors.joinToString(", "), tags, text("summary").ifBlank { text("content") },
            bookType(text("dc:type").ifBlank { text("dcterms:type") },
                text("dc:identifier").ifBlank { text("dcterms:identifier") }), cover?.attr("href"),
            files.map { it.attr("href") to it.attr("type") }, base)
    }
    val next = feed.children().firstOrNull { it.tagName() == "link" && it.attr("rel") == "next" }
        ?.attr("href")?.let { catalogUrl(it, base) }
    return BookCatalogPage(books.distinctBy { it.file }, sections.distinctBy { it.url }, next)
}

internal fun BookCatalogEntry.matches(query: String, category: String?): Boolean {
    if (category != null && category !in categories) return false
    val searchable = foldBookSearch("$title $authors")
    return foldBookSearch(query).split(Regex("\\s+")).all { it in searchable }
}

private fun foldBookSearch(value: String): String =
    Normalizer.normalize(value.lowercase(Locale.ROOT), Normalizer.Form.NFD).replace(Regex("\\p{M}"), "")

internal fun enqueueCatalogDownload(context: Context, book: BookCatalogEntry): Long {
    val name = book.title.replace(Regex("[^\\p{L}\\p{N} ._-]"), "_").trim('.', ' ').take(90).ifBlank { "Buku" }
    val target = "$name-${UUID.randomUUID().toString().take(8)}.${book.format.extension}"
    val request = DownloadManager.Request(Uri.parse(book.file))
        .setTitle(book.title)
        .setMimeType(book.format.mime)
        .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, target)
        .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
    return context.getSystemService(DownloadManager::class.java).enqueue(request)
}
