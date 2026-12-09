package id.tuturium.app

import android.content.Context
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.provider.OpenableColumns
import android.util.Xml
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import java.io.File
import java.io.FilterInputStream
import java.io.InputStreamReader
import java.nio.charset.CharacterCodingException
import java.nio.charset.CodingErrorAction
import java.io.InputStream
import java.net.URI
import java.util.Locale
import java.util.zip.ZipFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.parser.Parser
import org.xmlpull.v1.XmlPullParser

class DocumentImporter(private val context: Context) {
    suspend fun import(uri: Uri, onProgress: (String) -> Unit): Book = withContext(Dispatchers.IO) {
        val resolver = context.contentResolver
        val name = resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { if (it.moveToFirst()) it.getString(0) else null } ?: "Dokumen"
        val format = name.substringAfterLast('.', "").lowercase(Locale.ROOT).takeIf { it in formats }
            ?: mimeFormats[resolver.getType(uri)]
            ?: error("Pilih dokumen PDF, EPUB, DOCX, atau TXT.")
        val file = File.createTempFile("import-", ".$format", context.cacheDir)
        try {
            resolver.openInputStream(uri)?.use { input ->
                file.outputStream().use { output ->
                    val buffer = ByteArray(65536)
                    while (true) {
                        ensureActive()
                        val read = input.read(buffer)
                        if (read < 0) break
                        output.write(buffer, 0, read)
                    }
                }
            } ?: error("Berkas tidak dapat dibuka.")
            val defaultTitle = name.substringBeforeLast('.').ifBlank { "Dokumen" }
            val (title, sections) = when (format) {
                "pdf" -> defaultTitle to pdf(file, onProgress)
                "epub" -> ZipFile(file).use { epub(it) }.let { (title, sections) ->
                    title.ifBlank { defaultTitle } to sections
                }
                "docx" -> defaultTitle to ZipFile(file).use { zip ->
                    docx(zip, defaultTitle)
                }
                else -> defaultTitle to plainText(file, defaultTitle)
            }
            val readable = sections.map { it.copy(text = it.text.trim()) }
                .filter { format == "pdf" || it.text.isNotBlank() }
            ensureActive()
            val library = Library.get(context)
            val book = library.add(title, format.uppercase(Locale.ROOT), ReadingDocument(readable))
            if (format == "pdf") {
                // Retain source pages for the faithful PDF reader; extraction is still used
                // for TTS word-level highlighting. Already-imported books remain usable.
                runCatching { library.saveOriginalPdf(book.id, file) }
                    .onFailure { android.util.Log.w("TuturiumImport", "Cannot retain PDF layout", it) }
            }
            book
        } finally {
            file.delete()
        }
    }

    private suspend fun plainText(file: File, title: String): List<Section> {
        val job = kotlin.coroutines.coroutineContext
        val first = file.inputStream().use { it.readNBytesCompat(2) }
        val unicode = when {
            first.startsWithBytes(0xff, 0xfe) -> Charsets.UTF_16LE
            first.startsWithBytes(0xfe, 0xff) -> Charsets.UTF_16BE
            else -> null
        }
        fun read(charset: java.nio.charset.Charset): List<Section> {
            val chunks = ImportTextSections(title)
            val decoder = charset.newDecoder().onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT)
            file.inputStream().use { input ->
                if (unicode != null) repeat(2) { input.read() }
                InputStreamReader(input, decoder).buffered().use { reader ->
                    copyPlainText(reader, chunks) { job.ensureActive() }
                }
            }
            return chunks.finish()
        }
        return try {
            read(unicode ?: Charsets.UTF_8)
        } catch (error: CharacterCodingException) {
            if (unicode != null) throw error
            read(charset("windows-1252"))
        }
    }

    private fun InputStream.readNBytesCompat(count: Int): ByteArray {
        val bytes = ByteArray(count)
        var length = 0
        while (length < count) {
            val next = read()
            if (next < 0) break
            bytes[length++] = next.toByte()
        }
        return bytes.copyOf(length)
    }

    private suspend fun pdf(file: File, progress: (String) -> Unit): List<Section> {
        PDFBoxResourceLoader.init(context)
        val extracted = PDDocument.load(file, com.tom_roush.pdfbox.io.MemoryUsageSetting.setupTempFileOnly())
            .use { pdf ->
                require(pdf.currentAccessPermission.canExtractContent()) { "PDF membatasi ekstraksi teks." }
                val jobContext = kotlin.coroutines.coroutineContext
                val texts = MutableList(pdf.numberOfPages) { "" }
                val writer = java.io.StringWriter()
                val stripper = object : PDFTextStripper() {
                    override fun startPage(page: com.tom_roush.pdfbox.pdmodel.PDPage) {
                        jobContext.ensureActive()
                        progress("Membaca halaman ${currentPageNo} dari ${pdf.numberOfPages}")
                        super.startPage(page)
                    }
                    override fun endPage(page: com.tom_roush.pdfbox.pdmodel.PDPage) {
                        super.endPage(page)
                        texts[currentPageNo - 1] = normalizePdf(writer.toString())
                        writer.buffer.setLength(0)
                    }
                }.apply {
                    sortByPosition = true
                    paragraphEnd = "\n\n"
                }
                stripper.writeText(pdf, writer)
                texts
            }
        if (extracted.all { it.any(Char::isLetterOrDigit) }) {
            return extracted.mapIndexed { index, text -> Section("Halaman ${index + 1}", text) }
        }
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        try {
            ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { descriptor ->
                PdfRenderer(descriptor).use { renderer ->
                    return extracted.mapIndexed { index, text ->
                        kotlin.coroutines.coroutineContext.ensureActive()
                        val detected = if (text.any(Char::isLetterOrDigit)) text else {
                            progress("Memindai halaman ${index + 1} dari ${extracted.size}")
                            renderer.openPage(index).use { page ->
                                val scale = 1600f / maxOf(page.width, page.height)
                                val bitmap = Bitmap.createBitmap(
                                    (page.width * scale).toInt().coerceAtLeast(1),
                                    (page.height * scale).toInt().coerceAtLeast(1), Bitmap.Config.ARGB_8888
                                )
                                var submitted = false
                                try {
                                    bitmap.eraseColor(android.graphics.Color.WHITE)
                                    page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                                    val task = recognizer.process(InputImage.fromBitmap(bitmap, 0))
                                    task.addOnCompleteListener { bitmap.recycle() }
                                    submitted = true
                                    task.await().textBlocks.joinToString("\n") { block ->
                                        block.lines.joinToString(" ") { it.text }
                                    }
                                } finally {
                                    if (!submitted) bitmap.recycle()
                                }
                            }
                        }
                        Section("Halaman ${index + 1}", detected)
                    }
                }
            }
        } finally {
            recognizer.close()
        }
    }

    private fun normalizePdf(text: String): String = text.trim().replace("\r\n", "\n")
        .split(Regex("\\n[ \\t]*\\n+")).joinToString("\n") {
            it.replace(Regex("(?<=\\p{L})-\\n[ \\t]*(?=\\p{Ll})"), "")
                .replace(Regex("[ \\t]*\\n[ \\t]*"), " ")
        }

    private suspend fun epub(zip: ZipFile): Pair<String, List<Section>> {
        val job = kotlin.coroutines.coroutineContext
        val budget = ExpandedDocumentBudget { job.ensureActive() }
        val container = zip.xml("META-INF/container.xml", budget)
        val root = container.getElementsByTag("rootfile").first()?.attr("full-path")
            ?.takeIf(String::isNotBlank) ?: error("Daftar isi EPUB tidak ditemukan.")
        val opf = zip.xml(root, budget)
        val title = opf.getAllElements().firstOrNull { it.tagName().substringAfter(':') == "title" }
            ?.text().orEmpty()
        val items = opf.getElementsByTag("item").associateBy { it.attr("id") }
        val spine = opf.getElementsByTag("itemref")
        val sections = spine.mapIndexedNotNull { index, ref ->
            job.ensureActive()
            if (ref.attr("linear") == "no") return@mapIndexedNotNull null
            val entry = items[ref.attr("idref")] ?: error("Bagian EPUB tidak lengkap.")
            if (entry.attr("media-type") !in setOf("application/xhtml+xml", "text/html")) {
                return@mapIndexedNotNull null
            }
            val path = URI("file", "", "/$root", null).resolve(entry.attr("href").replace(" ", "%20")).normalize()
            require(path.scheme == "file" && path.host == null)
            val html = zip.stream(path.path.removePrefix("/")).use {
                Jsoup.parse(budget.wrap(it, MAX_HTML_BYTES), null, "")
            }
            val heading = html.selectFirst("h1,h2,h3")?.text()?.takeIf(String::isNotBlank)
                ?: "Bagian ${index + 1}"
            html.select("script, style, nav, [hidden]").remove()
            html.select("br").append("\\n")
            html.select("p, h1, h2, h3, h4, h5, h6, li, blockquote, dt, dd, tr, pre, div, section, article").append("\\n")
            val content = html.body().text().replace("\\n", "\n")
            Section(heading, content)
        }
        return title to sections
    }

    private suspend fun docx(zip: ZipFile, title: String): List<Section> = zip.stream("word/document.xml").use { input ->
        val job = kotlin.coroutines.coroutineContext
        val budget = ExpandedDocumentBudget { job.ensureActive() }
        val parser = Xml.newPullParser().apply {
            setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, true)
            setInput(budget.wrap(input), null)
        }
        val result = ImportTextSections(title)
        var skipped = 0
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            require(event != XmlPullParser.DOCDECL) { "Dokumen berisi deklarasi XML yang tidak didukung." }
            if (parser.namespace in wordNamespaces) {
                if (event == XmlPullParser.START_TAG) when (parser.name) {
                    "del", "moveFrom" -> skipped++
                    "t" -> if (skipped == 0) result.append(parser.nextText())
                    "tab" -> if (skipped == 0) result.append('\t')
                    "br", "cr" -> if (skipped == 0) result.append('\n')
                }
                if (event == XmlPullParser.END_TAG) when (parser.name) {
                    "del", "moveFrom" -> skipped = (skipped - 1).coerceAtLeast(0)
                    "p" -> if (skipped == 0) result.append('\n')
                }
            }
            event = parser.nextToken()
        }
        result.finish()
    }

    private fun ZipFile.xml(name: String, budget: ExpandedDocumentBudget): Document = stream(name).use {
        Jsoup.parse(budget.wrap(it, MAX_HTML_BYTES), null, "", Parser.xmlParser())
    }

    private fun ZipFile.stream(name: String): InputStream = getEntry(name)?.let(::getInputStream)
        ?: error("Struktur dokumen tidak lengkap atau dilindungi DRM.")

    private fun ByteArray.startsWithBytes(first: Int, second: Int) =
        size >= 2 && this[0].toInt() and 255 == first && this[1].toInt() and 255 == second

    // Guards inflated archive bytes, independently of the length of the imported text.
    private class ExpandedDocumentBudget(private val checkActive: () -> Unit) {
        private var expanded = 0L

        fun wrap(input: InputStream, entryLimit: Long = MAX_EXPANDED_BYTES): InputStream =
            object : FilterInputStream(input) {
                private var entryBytes = 0L
                private fun count(bytes: Int) {
                    checkActive()
                    if (bytes <= 0) return
                    entryBytes += bytes
                    expanded += bytes
                    require(entryBytes <= entryLimit && expanded <= MAX_EXPANDED_BYTES) {
                        "Isi arsip dokumen terlalu besar setelah dibuka."
                    }
                }
                override fun read(): Int = super.read().also { if (it >= 0) count(1) }
                override fun read(b: ByteArray, off: Int, len: Int): Int =
                    super.read(b, off, len).also(::count)
                override fun skip(n: Long): Long {
                    val bytes = ByteArray(minOf(n.coerceAtLeast(0), 8192).toInt())
                    return if (bytes.isEmpty()) 0 else read(bytes, 0, bytes.size).coerceAtLeast(0).toLong()
                }
                override fun markSupported() = false
                override fun mark(readlimit: Int) = Unit
                override fun reset(): Unit = throw java.io.IOException("Reset is not supported")
            }
    }

    companion object {
        // Only for interactive text editing / webpage clipping, not document import.
        const val MAX_TEXT = 2_000_000
        private const val MAX_EXPANDED_BYTES = 256L * 1024 * 1024
        private const val MAX_HTML_BYTES = 24L * 1024 * 1024
        val formats = setOf("pdf", "epub", "docx", "txt")
        val mimeFormats = mapOf("application/pdf" to "pdf", "application/epub+zip" to "epub",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document" to "docx",
            "text/plain" to "txt")
        val wordNamespaces = setOf("http://schemas.openxmlformats.org/wordprocessingml/2006/main",
            "http://purl.oclc.org/ooxml/wordprocessingml/main")
    }
}
