package id.tuturium.app

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.util.AtomicFile
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray

internal data class DocxPagePreview(val file: File, private val pageStarts: List<Int>) {
    fun pageForPass(index: Int): Int =
        pageStarts.indexOfFirst { it == index }.takeIf { it >= 0 }
            ?: pageStarts.indexOfLast { it < index }.coerceAtLeast(0)

    val firstPassByPage: Map<Int, Int> get() = pageStarts.withIndex().associate { it.index to it.value }
}

/** Paginates the existing imported text, without changing its bookmarks or narration offsets. */
internal object DocxPagePreviews {
    private const val WIDTH = 440
    private const val HEIGHT = 650
    private const val MARGIN = 32
    private const val BODY_END = HEIGHT - 36
    private val lock = Mutex()

    suspend fun open(context: Context, book: Book, document: ReadingDocument): DocxPagePreview =
        withContext(Dispatchers.IO) {
            lock.withLock {
                require(book.format == "DOCX")
                val stamp = Library.get(context).documentModifiedAt(book.id)
                val folder = File(context.cacheDir, "docx-pages-v1")
                check(folder.isDirectory || folder.mkdirs())
                val key = "${book.id}-$stamp-${book.title.hashCode()}"
                val pdf = File(folder, "$key.pdf")
                val index = AtomicFile(File(folder, "$key.json"))
                if (pdf.isFile) {
                    val pages = runCatching {
                        val array = JSONArray(index.readFully().toString(Charsets.UTF_8))
                        List(array.length()) { array.getInt(it) }
                    }.getOrNull()
                    if (!pages.isNullOrEmpty() && pages.first() == 0 &&
                        pages.all { it in document.passes.indices } &&
                        pages.zipWithNext().all { (a, b) -> a <= b }) {
                        return@withLock DocxPagePreview(pdf, pages)
                    }
                }
                val temporary = File.createTempFile("docx-page-", ".tmp", folder)
                try {
                    val pages = render(temporary, book.title, document) { ensureActive() }
                    ensureActive()
                    check(temporary.renameTo(pdf))
                    val stream = index.startWrite()
                    try {
                        stream.write(JSONArray(pages).toString().toByteArray(Charsets.UTF_8))
                        index.finishWrite(stream)
                    } catch (error: Exception) {
                        index.failWrite(stream)
                        throw error
                    }
                    DocxPagePreview(pdf, pages)
                } finally {
                    temporary.delete()
                }
            }
        }

    private fun render(file: File, title: String, document: ReadingDocument, checkActive: () -> Unit): List<Int> {
        val pdf = PdfDocument()
        val starts = mutableListOf<Int>()
        val body = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create("serif", Typeface.NORMAL); color = Color.rgb(30, 30, 30); textSize = 15f
        }
        val heading = TextPaint(body).apply { typeface = Typeface.create("serif", Typeface.BOLD); textSize = 23f }
        val footer = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(90, 90, 90); textSize = 10f; textAlign = Paint.Align.CENTER
        }
        var page: PdfDocument.Page? = null
        var y = MARGIN
        fun finish() {
            page?.let {
                it.canvas.drawText(starts.size.toString(), WIDTH / 2f, HEIGHT - 17f, footer)
                pdf.finishPage(it)
                page = null
            }
        }
        fun start(pass: Int) {
            finish()
            checkActive()
            check(starts.size < 4_000) { "Pratinjau PDF terlalu panjang." }
            starts.add(pass)
            page = pdf.startPage(PdfDocument.PageInfo.Builder(WIDTH, HEIGHT, starts.size).create())
            y = MARGIN
        }
        fun layout(text: String, paint: TextPaint): StaticLayout =
            StaticLayout.Builder.obtain(text, 0, text.length, paint, WIDTH - 2 * MARGIN)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL).setIncludePad(false)
                .setLineSpacing(3f, 1f).build()

        try {
            start(0)
            val coverTitle = layout(title.take(200), heading)
            page!!.canvas.apply {
                save(); translate(MARGIN.toFloat(), y.toFloat()); coverTitle.draw(this); restore()
            }
            y += coverTitle.height + 19
            val indexed = document.passes.withIndex().groupBy { it.value.section to it.value.paragraph }
            document.paragraphs.forEachIndexed { section, paragraphs ->
                paragraphs.forEachIndexed { paragraph, text ->
                    checkActive()
                    val phrases = indexed[section to paragraph].orEmpty()
                    val shaped = layout(text, body)
                    var first = 0
                    var phrase = 0
                    while (first < shaped.lineCount) {
                        val top = shaped.getLineTop(first)
                        val char = shaped.getLineStart(first)
                        while (phrase + 1 < phrases.size && phrases[phrase + 1].value.offset <= char) phrase++
                        if (y + shaped.getLineBottom(first) - top > BODY_END) start(phrases.getOrNull(phrase)?.index ?: starts.last())
                        var last = first + 1
                        while (last < shaped.lineCount && y + shaped.getLineBottom(last) - top <= BODY_END) last++
                        val height = shaped.getLineBottom(last - 1) - top
                        page!!.canvas.apply {
                            save()
                            clipRect(MARGIN.toFloat(), y.toFloat(), (WIDTH - MARGIN).toFloat(), (y + height).toFloat())
                            translate(MARGIN.toFloat(), (y - top).toFloat())
                            shaped.draw(this)
                            restore()
                        }
                        y += height
                        first = last
                    }
                    y += 8
                }
            }
            finish()
            file.outputStream().use(pdf::writeTo)
            return starts
        } finally {
            finish()
            pdf.close()
        }
    }
}
