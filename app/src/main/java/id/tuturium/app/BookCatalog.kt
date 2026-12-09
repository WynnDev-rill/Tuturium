package id.tuturium.app

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URI
import java.net.URLEncoder
import java.text.Normalizer
import java.util.Locale
import java.util.UUID
import org.json.JSONArray
import org.json.JSONObject
import org.jsoup.Jsoup
import org.jsoup.parser.Parser

internal enum class BookProvider { GUTENBERG, STANDARD, BUNKO, AUSTRALIA, WOLNE_NOVELS, TEXTOS, UNGLUE, ASIS }
internal data class BookSource(val id: String, val name: String, val url: String,
    val provider: BookProvider? = null, val searchTemplate: String? = null) {
    val supportsOnlineSearch: Boolean get() = provider in setOf(BookProvider.GUTENBERG,
        BookProvider.STANDARD, BookProvider.ASIS) || searchTemplate != null

    fun onlineSearch(query: String, category: String? = null): String? {
        val encoded = URLEncoder.encode(query.trim(), "UTF-8")
        return when (provider) {
            BookProvider.GUTENBERG -> if (query.isBlank()) url else "$url?query=$encoded&filetype=epub.images"
            BookProvider.STANDARD -> listOfNotNull(
                "query=$encoded".takeIf { query.isNotBlank() },
                category?.let { "tags%5B%5D=${URLEncoder.encode(it, "UTF-8")}" }
            ).joinToString("&").let { if (it.isEmpty()) url else "$url?$it" }
            BookProvider.ASIS -> if (query.isBlank()) url else "$url&q=$encoded"
            else -> searchTemplate?.let {
                if (query.isBlank()) url else catalogUrl(it.replace("{query}", encoded), url)
            }
        }
    }
}
internal val builtInBookSources = listOf(
    BookSource("gutenberg", "Project Gutenberg", "https://www.gutenberg.org/ebooks/search.opds/", BookProvider.GUTENBERG),
    BookSource("standard", "Standard Ebooks", "https://standardebooks.org/ebooks", BookProvider.STANDARD),
    BookSource("asis", "Pustaka ASIS", "https://pustaka.asis.id/katalog?collection=buku", BookProvider.ASIS),
    BookSource("bunko", "Bunko", "https://downloads.bunko.fr/v1/opds/root.xml", BookProvider.BUNKO),
    BookSource("australia", "E-book Australia", "https://e-book.au/opds.xml", BookProvider.AUSTRALIA),
    BookSource("wolne", "Wolne Lektury · Novel", "https://wolnelektury.pl/opds/genre/powiesc/", BookProvider.WOLNE_NOVELS),
    BookSource("textos", "Textos.info", "https://www.textos.info/populares.atom", BookProvider.TEXTOS),
    BookSource("unglue", "Unglue.it · Fiksi", "https://unglue.it/api/opds/kw.Fiction/", BookProvider.UNGLUE)
)

internal fun BookSource.catalogLanguage(): String = when (provider) {
    BookProvider.ASIS -> "Indonesia"
    BookProvider.STANDARD, BookProvider.AUSTRALIA -> "Inggris"
    BookProvider.WOLNE_NOVELS -> "Polandia"
    BookProvider.TEXTOS -> "Spanyol"
    else -> "Multibahasa"
}
internal data class BookCatalogEntry(
    val title: String, val authors: String, val categories: List<String>, val summary: String,
    val cover: String?, val file: String?, val format: BookFileFormat?,
    val language: String? = null, val pages: Int? = null, val site: String? = null,
    val detail: String? = null,
    val editions: List<BookDownload> = emptyList(),
    val editionYear: Int? = null,
    val publisher: String? = null,
    val isbn: String? = null
) {
    val availableFiles: List<BookDownload> get() = editions.ifEmpty {
        if (file != null && format != null) listOf(BookDownload(file, format)) else emptyList()
    }
    fun forDownload(option: BookDownload) = copy(file = option.url, format = option.format)
    val key: String get() = site ?: detail ?: checkNotNull(file)
}
internal data class BookDownload(val url: String, val format: BookFileFormat)
internal data class BookCatalogSection(val name: String, val url: String)
internal data class OnlineBookCategory(val id: String, val title: String)
internal data class BookCatalogPage(
    val books: List<BookCatalogEntry>, val sections: List<BookCatalogSection> = emptyList(),
    val next: String? = null, val onlineCategories: List<OnlineBookCategory> = emptyList()
)

internal enum class BookFileFormat(val extension: String, val mime: String) {
    EPUB("epub", "application/epub+zip"), PDF("pdf", "application/pdf"),
    DOCX("docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document"),
    TEXT("txt", "text/plain"), MOBI("mobi", "application/x-mobipocket-ebook"),
    AZW3("azw3", "application/vnd.amazon.ebook"), FB2("fb2", "application/x-fictionbook+xml");

    companion object {
        fun from(type: String, link: String): BookFileFormat? {
            val mime = type.substringBefore(';').trim()
            return entries.firstOrNull { it.mime.equals(mime, true) }
                ?: AZW3.takeIf { mime.equals("application/x-mobi8-ebook", true) }
                ?: entries.firstOrNull {
                    mime in listOf("", "application/octet-stream") &&
                        runCatching { URI(link).path.orEmpty() }.getOrDefault("").endsWith(".${it.extension}", true)
                }
        }
    }
}

internal class BookSources(private val context: Context) {
    private val prefs = context.getSharedPreferences("book_sources", Context.MODE_PRIVATE)

    fun all(): List<BookSource> = builtInBookSources + custom()
    // Migrate the previous single-source preference without losing existing selections.
    private fun activeIds(): Set<String> =
        if (prefs.contains("active_catalogs")) prefs.getStringSet("active_catalogs", emptySet()).orEmpty().toSet()
        else setOfNotNull(prefs.getString("active", null))

    fun activeSources(): List<BookSource> = all().filter { it.id in activeIds() }
    fun active(): BookSource? = activeSources().firstOrNull()

    fun setActiveSources(sources: Collection<BookSource>) {
        val ids = sources.map { it.id }.toSet()
        val managedIds = prefs.getStringSet("managed_catalogs", emptySet()).orEmpty() + activeIds() + ids
        prefs.edit().putStringSet("active_catalogs", ids)
            .putStringSet("managed_catalogs", managedIds).remove("active").apply()
    }

    fun toggle(source: BookSource) {
        val current = activeSources()
        setActiveSources(if (current.any { it.id == source.id }) current.filterNot { it.id == source.id }
            else current + source)
    }
    fun managed(): List<BookSource> {
        val ids = prefs.getStringSet("managed_catalogs", emptySet()).orEmpty()
        return all().filter { it.id in ids || it.id in activeIds() || it.provider == null }
    }

    fun install(source: BookSource) {
        val ids = prefs.getStringSet("managed_catalogs", emptySet()).orEmpty() + source.id
        prefs.edit().putStringSet("managed_catalogs", ids).apply()
    }

    fun select(source: BookSource?) = setActiveSources(listOfNotNull(source))

    fun add(source: BookSource): BookSource {
        val items = custom()
        items.firstOrNull { it.url == source.url }?.let { return it }
        save(items + source)
        return source
    }

    fun remove(source: BookSource) {
        val editor = prefs.edit().putStringSet("managed_catalogs",
            prefs.getStringSet("managed_catalogs", emptySet()).orEmpty() - source.id)
        editor.putStringSet("active_catalogs", activeIds() - source.id).remove("active").apply()
        if (source.provider == null) save(custom().filterNot { it.id == source.id })
    }

    private fun custom(): List<BookSource> = runCatching {
        val entries = JSONArray(prefs.getString("custom", "[]"))
        entries.objects().mapNotNull { item ->
            val url = catalogUrl(item.optString("catalogUrl")) ?: return@mapNotNull null
            BookSource(item.getString("id"), item.getString("name"), url,
                searchTemplate = checkedSearchTemplate(item.optString("searchUrl"), url))
        }
    }.getOrDefault(emptyList())

    private fun save(sources: List<BookSource>) {
        val items = JSONArray(sources.map { JSONObject().put("id", it.id).put("name", it.name)
            .put("catalogUrl", it.url).put("searchUrl", it.searchTemplate) })
        prefs.edit().putString("custom", items.toString()).apply()
    }

    fun load(source: BookSource, url: String?): BookCatalogPage {
        var address = requireNotNull(catalogUrl(url ?: source.url))
        require(source.provider == null || source.provider.accepts(address))
        repeat(5) {
            val connection = URI(address).toURL().openConnection() as HttpURLConnection
            try {
                connection.instanceFollowRedirects = false
                connection.connectTimeout = 10_000
                connection.readTimeout = 12_000
                connection.setRequestProperty("Accept", "application/opds+json, application/atom+xml, application/json, application/xml, text/html")
                val code = connection.responseCode
                if (code in setOf(301, 302, 303, 307, 308)) {
                    val target = requireNotNull(catalogUrl(connection.getHeaderField("Location").orEmpty(), address))
                    require(source.provider == null || source.provider.accepts(target))
                    address = target
                } else {
                    check(code in 200..299)
                    return connection.inputStream.use { parseBookCatalog(it.readCatalogText(), address, source.provider) }
                }
            } finally { connection.disconnect() }
        }
        error("Terlalu banyak pengalihan katalog.")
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
    val source = connectorFromUrl(objectValue.getString("catalogUrl"), objectValue.optString("name"))
    val template = objectValue.optString("searchUrl")
    if (template.isBlank()) return source
    val checked = requireNotNull(checkedSearchTemplate(template, source.url)) {
        "Tautan pencarian harus HTTPS pada sumber yang sama dan memuat {query} pada parameter pencarian."
    }
    return source.copy(searchTemplate = checked)
}

private fun checkedSearchTemplate(raw: String, base: String): String? {
    val template = raw.trim()
    val sentinel = "tuturium-search-entry"
    if (template.windowed(7).count { it == "{query}" } != 1 || sentinel in template) return null
    val address = catalogUrl(template.replace("{query}", sentinel), base) ?: return null
    val target = URI(address)
    val origin = URI(base)
    if (!target.host.equals(origin.host, true) || target.port != origin.port ||
        target.rawQuery?.contains(sentinel) != true) return null
    return address.replace(sentinel, "{query}")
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

private fun BookProvider.accepts(address: String): Boolean = when (this) {
    BookProvider.GUTENBERG -> URI(address).host.equals("www.gutenberg.org", true)
    BookProvider.STANDARD -> URI(address).host.equals("standardebooks.org", true)
    BookProvider.BUNKO -> URI(address).host.equals("downloads.bunko.fr", true)
    BookProvider.AUSTRALIA -> URI(address).host.equals("e-book.au", true)
    BookProvider.WOLNE_NOVELS -> URI(address).host.equals("wolnelektury.pl", true) &&
        URI(address).path == "/opds/genre/powiesc/"
    BookProvider.TEXTOS -> URI(address).host.equals("www.textos.info", true)
    BookProvider.UNGLUE -> URI(address).host.equals("unglue.it", true)
    BookProvider.ASIS -> URI(address).host.equals("pustaka.asis.id", true) && URI(address).path == "/katalog"
}

internal fun parseBookCatalog(input: String, base: String?, provider: BookProvider? = null): BookCatalogPage {
    val trusted = provider?.takeIf { base != null && it.accepts(base) }
    if (!input.trimStart().startsWith("<")) return parseJsonBooks(JSONObject(input), base)
    if (trusted == BookProvider.ASIS && base != null) return parseAsisBooks(input, base)
    if (trusted == BookProvider.STANDARD && base != null && URI(base).path.startsWith("/ebooks")) {
        return parseStandardWeb(input, base)
    }
    return parseAtomBooks(input, base, trusted)
}

private fun JSONArray?.objects(): List<JSONObject> =
    if (this == null) emptyList() else (0 until length()).mapNotNull(::optJSONObject)

private val nonBooks = Regex("(^|[^a-z])(article|journal|periodical|thesis|dissertation|report|paper|preprint|magazine|proceedings|artikel|jurnal|makalah|skripsi|laporan)([^a-z]|$)",
    RegexOption.IGNORE_CASE)

private val nonBookTitle = Regex("^(audio(book)?|journal|periodical|magazine|newspaper)[: ]", RegexOption.IGNORE_CASE)

private fun isBookType(type: String): Boolean =
    !nonBooks.containsMatchIn(type) && (type.equals("book", true) || type.equals("monograph", true) ||
        type.endsWith("/Book", true) || type.endsWith(":Book", true))

private fun bookType(type: String, identifier: String): String =
    if (type.isBlank() || type.equals("text", true) || type.endsWith("/Text", true)) {
        if (identifier.contains("isbn", ignoreCase = true) ||
            identifier.replace("-", "").matches(Regex("[0-9]{9}[0-9Xx]|97[89][0-9]{10}"))) "book" else ""
    } else type

private fun bookEntry(title: String, author: String, tags: List<String>, summary: String,
    kind: String, cover: String?, downloads: List<Pair<String, String>>, base: String?,
    language: String? = null, pages: Int? = null, site: String? = null, detail: String? = null,
    date: String? = null, publisher: String? = null, isbn: String? = null): BookCatalogEntry? {
    if (title.isBlank() || !isBookType(kind)) return null
    val files = downloads.asSequence().mapNotNull { (href, type) ->
        val url = catalogUrl(href, base) ?: return@mapNotNull null
        val format = BookFileFormat.from(type, url) ?: return@mapNotNull null
        BookDownload(url, format)
    }.distinctBy { it.format }.sortedBy { it.format.ordinal }.toList()
    val file = files.firstOrNull()
    val sourcePage = site?.let { catalogUrl(it, base) }
    val details = detail?.let { catalogUrl(it, base) }
    if (file == null && sourcePage == null && details == null) return null
    return BookCatalogEntry(title.trim().take(240), author.trim().take(180),
        tags.map(String::trim).filter(String::isNotEmpty).distinct().take(20),
        Jsoup.parse(summary.take(12000)).text().take(4000), cover?.let { catalogUrl(it, base) },
        file?.url, file?.format, language?.take(60)?.takeIf(String::isNotBlank),
        pages?.takeIf { it > 0 }, sourcePage, details, files,
        date?.let { Regex("^[0-9]{4}(?=$|[-/ ])").find(it.trim())?.value?.toIntOrNull() },
        publisher?.trim()?.take(160)?.takeIf(String::isNotBlank),
        isbn?.let(::validCatalogIsbn))
}

private fun validCatalogIsbn(raw: String): String? {
    val code = raw.trim().replace(Regex("(?i)^urn:isbn:|^isbn(?:-1[03])?:?"), "")
        .replace(Regex("[- ]"), "").uppercase(Locale.ROOT)
    return code.takeIf {
        if (it.matches(Regex("97[89][0-9]{10}"))) {
            it.mapIndexed { index, ch -> ch.digitToInt() * if (index % 2 == 0) 1 else 3 }.sum() % 10 == 0
        } else if (it.matches(Regex("[0-9]{9}[0-9X]"))) {
            it.mapIndexed { index, ch -> (if (ch == 'X') 10 else ch.digitToInt()) * (10 - index) }.sum() % 11 == 0
        } else false
    }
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

private fun parseJsonBooks(root: JSONObject, base: String?): BookCatalogPage {
    require(root.has("books") || root.has("publications") || root.has("navigation") || root.has("groups")) {
        "Format katalog tidak didukung."
    }
    val inline = root.optJSONArray("books").objects().mapNotNull { item ->
        val tags = item.optJSONArray("categories")?.let { a -> (0 until a.length()).map(a::optString) }.orEmpty()
        bookEntry(item.optString("title"), item.optString("author"), tags, item.optString("summary"),
            item.optString("type"), item.optString("cover"),
            (item.optJSONArray("downloads").objects().map { it.optString("href") to it.optString("type") } +
                (item.optString("download") to item.optString("mime"))), base,
            jsonLanguage(item.opt("language")), item.optInt("pages"), item.optString("url"),
            date = item.optString("publishedDate").ifBlank { item.optString("year") },
            publisher = item.optString("publisher"), isbn = item.optString("isbn"))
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
        val types = (meta.opt("@type") as? JSONArray)?.let { (0 until it.length()).map(it::optString) }
            ?: listOf(meta.optString("@type"))
        if (types.any(nonBooks::containsMatchIn)) return@mapNotNull null
        val type = types.firstOrNull(::isBookType) ?: types.firstOrNull().orEmpty()
        bookEntry(meta.optString("title"), author, tags, meta.optString("description"),
            bookType(type, meta.optString("identifier").ifBlank { meta.optString("isbn") }), cover, links.filter { it.relations().isAcquisition() }
                .map { it.optString("href") to it.optString("type") }, base,
            jsonLanguage(meta.opt("language")), meta.optInt("numberOfPages"),
            links.firstOrNull { "alternate" in it.relations() && it.optString("type").isWebPage() }?.optString("href"),
            date = meta.optString("published"),
            publisher = meta.optJSONObject("publisher")?.optString("name") ?: (meta.opt("publisher") as? String),
            isbn = meta.optString("isbn").ifBlank { meta.optString("identifier") })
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
    return BookCatalogPage((inline + parsed).distinctBy { it.key }, sections, next)
}

private fun jsonLanguage(value: Any?): String? = when (value) {
    is JSONArray -> (0 until value.length()).map(value::optString).filter(String::isNotBlank).joinToString(", ")
    is String -> value
    else -> null
}

private fun String.isWebPage() = substringBefore(';').trim() in setOf("text/html", "application/xhtml+xml")

private fun parseAtomBooks(input: String, base: String?, provider: BookProvider?): BookCatalogPage {
    val feed = Jsoup.parse(input, base.orEmpty(), Parser.xmlParser()).getElementsByTag("feed").first()
        ?: error("Format katalog tidak didukung.")
    val sections = mutableListOf<BookCatalogSection>()
    val books = feed.children().filter { it.tagName() == "entry" }.mapNotNull { entry ->
        fun text(tag: String) = entry.children().firstOrNull { it.tagName() == tag }?.text().orEmpty()
        val links = entry.getElementsByTag("link")
        fun alternate(elements: Iterable<org.jsoup.nodes.Element>) = elements.firstOrNull {
            it.tagName() == "link" && it.attr("rel") == "alternate" && it.attr("type").isWebPage()
        }?.attr("href")
        val downloads = links.filter { link ->
            link.attr("rel").split(' ').isAcquisition() ||
                (provider == BookProvider.STANDARD && link.attr("rel") == "enclosure")
        }
        val categories = entry.getElementsByTag("category")
        val tags = categories.filterNot { it.attr("scheme").endsWith("/DCMIType") }
            .map { it.attr("label").ifBlank { it.attr("term") } }
        val cover = links.firstOrNull { it.attr("rel") == "http://opds-spec.org/image" }?.attr("href")
            ?: links.firstOrNull { it.attr("rel") == "http://opds-spec.org/image/thumbnail" }?.attr("href")
            ?: entry.getElementsByTag("media:thumbnail").first()?.attr("url")
        val authors = entry.getElementsByTag("author").mapNotNull { it.getElementsByTag("name").first()?.text() }
        val rawKind = text("dc:type").ifBlank { text("dcterms:type") }
        val navigation = links.firstOrNull { it.attr("type").startsWith("application/atom+xml") &&
            it.attr("rel") in listOf("", "subsection", "http://opds-spec.org/subsection",
                "http://opds-spec.org/sort/new", "http://opds-spec.org/sort/popular") }
        val navUrl = navigation?.attr("href")?.let { catalogUrl(it, base) }
        // Gutenberg publishes lightweight result entries followed by real acquisition feeds.
        // Resolve one item only when opened, not all 25 items on every search.
        val gutenbergDetail = navUrl?.takeIf {
            provider == BookProvider.GUTENBERG && provider.accepts(it) &&
                Regex("/ebooks/[0-9]+[.]opds").matches(URI(it).path)
        }
        val richGutenberg = provider == BookProvider.GUTENBERG &&
            categories.any { it.attr("scheme").endsWith("/DCMIType") && it.attr("term") == "Text" } &&
            downloads.any { it.attr("type").startsWith("application/epub+zip") } &&
            tags.none { nonBooks.containsMatchIn(it) }
        val standard = provider == BookProvider.STANDARD && alternate(links)?.let { href ->
            catalogUrl(href, base)?.let { provider.accepts(it) && URI(it).path.startsWith("/ebooks/") }
        } == true
        if (downloads.isEmpty() && gutenbergDetail == null && navUrl != null) {
            if (text("title").isNotBlank()) sections.add(BookCatalogSection(text("title").take(140), navUrl))
            return@mapNotNull null
        }
        if (provider == BookProvider.GUTENBERG &&
            (tags.any(nonBooks::containsMatchIn) || (gutenbergDetail != null && nonBookTitle.containsMatchIn(text("title"))))
        ) return@mapNotNull null
        val trustedEpub = downloads.any { link ->
            link.attr("type").startsWith("application/epub+zip") &&
                catalogUrl(knownOpdsHref(link.attr("href"), provider), base) != null
        } && provider in setOf(BookProvider.BUNKO, BookProvider.AUSTRALIA, BookProvider.WOLNE_NOVELS,
            BookProvider.TEXTOS) && (rawKind.isBlank() || rawKind.equals("text", true)) &&
            !nonBookTitle.containsMatchIn(text("title")) && tags.none(nonBooks::containsMatchIn)
        val kind = when {
            gutenbergDetail != null || richGutenberg || standard || trustedEpub -> "book"
            else -> bookType(rawKind, text("dc:identifier").ifBlank { text("dcterms:identifier") })
        }
        val gutenbergId = gutenbergDetail?.substringAfterLast('/')?.substringBefore('.')
        val web = alternate(links)?.let { knownOpdsHref(it, provider) } ?: when {
            gutenbergId != null -> "https://www.gutenberg.org/ebooks/$gutenbergId"
            richGutenberg -> alternate(feed.children())
            else -> null
        }
        val image = cover?.takeUnless { it.startsWith("data:") }?.let { knownOpdsHref(it, provider) }
            ?: gutenbergId?.let { "https://www.gutenberg.org/cache/epub/$it/pg$it.cover.medium.jpg" }
        bookEntry(text("title"), authors.joinToString(", ").ifBlank {
            if (gutenbergDetail != null) text("content") else ""
        }, tags, text("summary").ifBlank { if (gutenbergDetail == null) text("content") else "" },
            kind, image, downloads.sortedBy { it.attr("title").contains("no images", true) }
                .map { knownOpdsHref(it.attr("href"), provider) to it.attr("type") }, base,
            text("dcterms:language").ifBlank { text("dc:language") }.ifBlank { feed.attr("xml:lang") },
            text("schema:numberOfPages").toIntOrNull(), web, gutenbergDetail,
            date = text("dcterms:issued").ifBlank { text("dc:date") },
            publisher = text("dcterms:publisher").ifBlank { text("dc:publisher") },
            isbn = text("dcterms:identifier").ifBlank { text("dc:identifier") })
    }
    val next = feed.children().firstOrNull { it.tagName() == "link" && it.attr("rel") == "next" }
        ?.attr("href")?.let { catalogUrl(it, base) }
    val preferred = if (provider == BookProvider.GUTENBERG)
        books.sortedBy { it.file?.contains(".noimages", ignoreCase = true) == true } else books
    return BookCatalogPage(preferred.distinctBy { it.key }, sections.distinctBy { it.url }, next)
}

private fun knownOpdsHref(href: String, provider: BookProvider?): String =
    if (provider == BookProvider.WOLNE_NOVELS && href.startsWith("http://wolnelektury.pl/"))
        "https://" + href.removePrefix("http://")
    else href

// Use only cards identified by the online source as books, not the mixed-content homepage.
// Access remains through the public title page, without handling its temporary file URLs.
private fun parseAsisBooks(input: String, base: String): BookCatalogPage {
    val html = Jsoup.parse(input, base)
    val results = html.selectFirst(".pk-catalog-results") ?: error("Katalog buku tidak tersedia.")
    val books = results.select("a.pk-book[href]").mapNotNull { card ->
        val site = catalogUrl(card.attr("href"), base) ?: return@mapNotNull null
        val uri = URI(site)
        if (uri.host != "pustaka.asis.id") return@mapNotNull null
        val publication = card.select(".pk-badges span").map { it.text() }
        val shelf = card.selectFirst(".pk-overline")?.text().orEmpty()
        val title = card.selectFirst("h3")?.text().orEmpty()
        if (publication.none { it.equals("Buku", true) || it.equals("PDF", true) || it.equals("EPUB", true) } ||
            publication.any { it.lowercase(Locale.ROOT) in setOf("video", "audio", "braille", "komik", "artikel", "jurnal") } ||
            uri.path.contains("--") || nonBooks.containsMatchIn(title)) return@mapNotNull null
        bookEntry(title, "", listOf(shelf), card.selectFirst(".pk-meta")?.text().orEmpty(),
            "book", card.selectFirst("img[src]")?.attr("src"), emptyList(), base, site = site)
    }
    val next = html.selectFirst(".pk-pagination a[rel=next]")?.attr("href")?.let { catalogUrl(it, base) }
        ?.takeIf { BookProvider.ASIS.accepts(it) }
    return BookCatalogPage(books.distinctBy { it.key }, next = next)
}

private fun parseStandardWeb(input: String, base: String): BookCatalogPage {
    val page = Jsoup.parse(input, base)
    val browse = page.selectFirst("main.ebooks[typeof=schema:SearchResultsPage]")
    if (browse != null) {
        val books = browse.select("ol.ebooks-list li[typeof=schema:Book]").mapNotNull { item ->
            val site = catalogUrl(item.attr("about"), base)?.takeIf { BookProvider.STANDARD.accepts(it) }
                ?: return@mapNotNull null
            bookEntry(item.selectFirst("p > a > [property=schema:name]")?.text().orEmpty(),
                item.select("[property=schema:author] [property=schema:name]").joinToString(", ") { it.text() },
                emptyList(), "", "book", item.selectFirst("img[property=schema:image]")?.attr("src"),
                emptyList(), base, site = site, detail = site)
        }
        val next = browse.selectFirst("nav.pagination a[rel=next], nav.pagination > a:last-child[href]")
            ?.attr("href")?.let { catalogUrl(it, base) }
        val categories = browse.select("form[rel=search] select[name='tags[]'] option").mapNotNull { option ->
            val value = option.attr("value")
            if (value == "all" || !value.matches(Regex("[a-z0-9-]{1,50}"))) null
            else OnlineBookCategory(value, option.text())
        }
        return BookCatalogPage(books, next = next, onlineCategories = categories)
    }
    val edition = page.selectFirst("section#read-free[typeof=schema:Book]")
        ?: error("Halaman buku tidak didukung.")
    val files = edition.select("a[href]").filter { link ->
        val url = catalogUrl(link.attr("href"), base)
        url != null && BookProvider.STANDARD.accepts(url) && URI(url).path.endsWith(".epub") &&
            !URI(url).path.endsWith(".kepub.epub")
    }.map { it.attr("href") to "application/epub+zip" }
    val title = page.selectFirst("main h1 [property=schema:name]")?.text()
        ?: page.selectFirst("main h1")?.text().orEmpty()
    val book = bookEntry(title, page.select("main header [property=schema:author] [property=schema:name]").joinToString(", ") { it.text() },
        page.select("main aside .tags a[href]").map { it.text() },
        page.selectFirst("main [property=schema:description]")?.text().orEmpty(), "book",
        edition.selectFirst("[property=schema:thumbnailUrl]")?.attr("content"), files, base,
        edition.selectFirst("[property=schema:inLanguage]")?.attr("content"),
        edition.selectFirst("[property=schema:numberOfPages]")?.attr("content")?.toIntOrNull(), base,
        date = edition.selectFirst("[property=schema:datePublished]")?.attr("content"),
        publisher = edition.selectFirst("[property=schema:publisher] [property=schema:name]")?.text(),
        isbn = edition.selectFirst("[property=schema:isbn]")?.attr("content"))
    return BookCatalogPage(listOfNotNull(book))
}

// Normalize known book subjects for discovery without inventing unsupported categories.
internal fun bookGenreLabel(raw: String): String {
    val title = raw.trim()
    val leaf = title.substringAfterLast(" > ").substringBefore(" -- ").trim()
    return when (leaf.lowercase(Locale.ROOT)) {
        "ai", "artificial intelligence", "kecerdasan buatan", "intelligence artificielle" -> "Kecerdasan Buatan (AI)"
        "history", "sejarah", "histoire", "historia", "historia universal" -> "Sejarah"
        "biology", "biologi", "biologie", "biología" -> "Biologi"
        "fiction", "fiksi", "ficción" -> "Fiksi"
        "science fiction", "fiksi ilmiah", "science-fiction", "ciencia ficción" -> "Fiksi Ilmiah"
        "fantasy", "fantasi", "fantasía", "fantastique" -> "Fantasi"
        "biography", "biografi", "biographie", "biografía" -> "Biografi"
        "technology", "teknologi", "technologie", "tecnología" -> "Teknologi"
        "philosophy", "filsafat", "philosophie", "filosofía" -> "Filsafat"
        "science", "sains", "ciencia", "sciences" -> "Sains"
        "poetry", "puisi", "poésie", "poesía" -> "Puisi"
        "adventure", "petualangan", "aventure", "aventura" -> "Petualangan"
        "romance", "romansa", "romántica" -> "Romansa"
        else -> title
    }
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
    val format = requireNotNull(book.format)
    val target = "$name-${UUID.randomUUID().toString().take(8)}.${format.extension}"
    val request = DownloadManager.Request(Uri.parse(requireNotNull(book.file)))
        .setTitle(book.title)
        .setMimeType(format.mime)
        .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, target)
        .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
    return context.getSystemService(DownloadManager::class.java).enqueue(request)
}
