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
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.io.File
import java.io.RandomAccessFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

internal data class DocxPagePreview(
    val file: File, private val wordFile: File, private val pages: List<DocxPageIndex>
) {
    fun pageForPass(index: Int, offset: Int = 0): Int = docxPageForPosition(pages, index, offset)

    val firstPassByPage: Map<Int, Int> get() = pages.withIndex().associate { it.index to it.value.start.passIndex }
    val firstWordByPage: Map<Int, WordSelection> get() = pages.withIndex().associate { it.index to it.value.start }

    fun words(page: Int): List<PdfWordHit> {
        val info = pages.getOrNull(page) ?: return emptyList()
        return RandomAccessFile(wordFile, "r").use { stream ->
            stream.seek(info.wordPosition)
            val count = stream.readInt()
            require(count in 0..10_000)
            List(count) {
                val pass = stream.readInt()
                val offset = stream.readInt()
                val text = stream.readUTF()
                PdfWordHit(text, stream.readFloat(), stream.readFloat(), stream.readFloat(), stream.readFloat(),
                    WordSelection(pass, offset))
            }
        }
    }
}

internal data class DocxPageIndex(val start: WordSelection, val wordPosition: Long)

internal fun docxPageForPosition(pages: List<DocxPageIndex>, pass: Int, offset: Int): Int {
    var lower = 0
    var upper = pages.size
    while (lower < upper) {
        val middle = (lower + upper) ushr 1
        val candidate = pages[middle].start
        if (candidate.passIndex < pass || candidate.passIndex == pass && candidate.offset <= offset) {
            lower = middle + 1
        } else upper = middle
    }
    return (lower - 1).coerceAtLeast(0)
}

/** Paginates the existing imported text, without changing its bookmarks or narration offsets. */
internal object DocxPagePreviews {
    private const val WIDTH = 440
    private const val HEIGHT = 650
    private const val MARGIN = 32
    private const val BODY_END = HEIGHT - 36
    private val lock = Mutex()
    private val wordPattern = Regex("[\\p{L}\\p{N}\\p{M}]+")

    suspend fun open(context: Context, book: Book, document: ReadingDocument): DocxPagePreview =
        withContext(Dispatchers.IO) {
            lock.withLock {
                require(book.format == "DOCX")
                val stamp = Library.get(context).documentModifiedAt(book.id)
                val folder = File(context.cacheDir, "docx-pages-v2")
                check(folder.isDirectory || folder.mkdirs())
                val key = "${book.id}-$stamp-${book.title.hashCode()}"
                val pdf = File(folder, "$key.pdf")
                val words = File(folder, "$key.words")
                val index = AtomicFile(File(folder, "$key.json"))
                if (pdf.isFile && words.isFile) {
                    val pages = runCatching {
                        val array = JSONArray(index.readFully().toString(Charsets.UTF_8))
                        List(array.length()) {
                            val item = array.getJSONObject(it)
                            DocxPageIndex(WordSelection(item.getInt("pass"), item.getInt("offset")),
                                item.getLong("wordPosition"))
                        }
                    }.getOrNull()
                    if (!pages.isNullOrEmpty() && pages.first() == DocxPageIndex(WordSelection(0, 0), 0L) &&
                        pages.all { (start, position) ->
                            val pass = document.passes.getOrNull(start.passIndex)
                            pass != null && start.offset in 0 until pass.text.length &&
                                position >= 0L && position <= words.length() - 4L
                        } && pages.zipWithNext().all { (a, b) ->
                            (a.start.passIndex < b.start.passIndex || a.start.passIndex == b.start.passIndex &&
                                a.start.offset <= b.start.offset) && a.wordPosition < b.wordPosition
                        }) {
                        return@withLock DocxPagePreview(pdf, words, pages)
                    }
                }
                val temporary = File.createTempFile("docx-page-", ".tmp", folder)
                try {
                    val pendingWords = File.createTempFile("docx-words-", ".tmp", folder)
                    try {
                        val pages = render(temporary, pendingWords, book.title, document) { ensureActive() }
                        ensureActive()
                        check(pendingWords.renameTo(words) && temporary.renameTo(pdf))
                        val stream = index.startWrite()
                        try {
                            val json = JSONArray()
                            for ((start, wordPosition) in pages) json.put(JSONObject()
                                .put("pass", start.passIndex).put("offset", start.offset)
                                .put("wordPosition", wordPosition))
                            stream.write(json.toString().toByteArray(Charsets.UTF_8))
                            index.finishWrite(stream)
                        } catch (error: Exception) {
                            index.failWrite(stream)
                            throw error
                        }
                        val oldFolder = File(context.cacheDir, "docx-pages-v1")
                        oldFolder.listFiles { _, name -> name.startsWith("${book.id}-") }
                            ?.forEach { it.delete() }
                        DocxPagePreview(pdf, words, pages)
                    } finally {
                        pendingWords.delete()
                    }
                } finally {
                    temporary.delete()
                }
            }
        }

    private fun render(file: File, words: File, title: String, document: ReadingDocument,
        checkActive: () -> Unit): List<DocxPageIndex> = RandomAccessFile(words, "rw").use { wordStream ->
        val pdf = PdfDocument()
        val starts = mutableListOf<DocxPageIndex>()
        val pageWords = mutableListOf<PdfWordHit>()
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
                val bytes = ByteArrayOutputStream()
                DataOutputStream(bytes).use { data ->
                    data.writeInt(pageWords.size)
                    for (hit in pageWords) {
                        val selection = checkNotNull(hit.selection)
                        data.writeInt(selection.passIndex)
                        data.writeInt(selection.offset)
                        data.writeUTF(hit.text)
                        data.writeFloat(hit.left)
                        data.writeFloat(hit.top)
                        data.writeFloat(hit.right)
                        data.writeFloat(hit.bottom)
                    }
                }
                wordStream.write(bytes.toByteArray())
                pageWords.clear()
            }
        }
        fun start(selection: WordSelection) {
            finish()
            checkActive()
            starts.add(DocxPageIndex(selection, wordStream.filePointer))
            page = pdf.startPage(PdfDocument.PageInfo.Builder(WIDTH, HEIGHT, starts.size).create())
            y = MARGIN
        }
        fun layout(text: String, paint: TextPaint): StaticLayout =
            StaticLayout.Builder.obtain(text, 0, text.length, paint, WIDTH - 2 * MARGIN)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL).setIncludePad(false)
                .setLineSpacing(3f, 1f).build()

        try {
            start(WordSelection(0, 0))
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
                    var token = wordPattern.find(text)
                    while (first < shaped.lineCount) {
                        val top = shaped.getLineTop(first)
                        val char = shaped.getLineStart(first)
                        while (phrase + 1 < phrases.size && phrases[phrase + 1].value.offset <= char) phrase++
                        if (y + shaped.getLineBottom(first) - top > BODY_END) {
                            val current = phrases.getOrNull(phrase)
                            val selection = if (current != null) WordSelection(current.index,
                                (char - current.value.offset).coerceIn(0, current.value.text.lastIndex))
                                else starts.last().start
                            start(selection)
                        }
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
                        // Use the same layout and clipping as the PDF page, so repeated words
                        // and a passage spanning pages retain their exact source positions.
                        for (line in first until last) {
                            val lineStart = shaped.getLineStart(line)
                            val lineEnd = shaped.getLineVisibleEnd(line)
                            val lineY = y + shaped.getLineTop(line) - top
                            val lineBottom = y + shaped.getLineBottom(line) - top
                            while (token != null && token.range.last < lineStart) token = token.next()
                            var item = token
                            while (item != null && item.range.first < lineEnd) {
                                val begin = maxOf(item.range.first, lineStart)
                                val end = minOf(item.range.last + 1, lineEnd)
                                while (phrase + 1 < phrases.size && phrases[phrase + 1].value.offset <= begin) phrase++
                                val pass = phrases.getOrNull(phrase)
                                if (pass != null && begin < end &&
                                    begin in pass.value.offset until pass.value.offset + pass.value.text.length) {
                                    val x0 = shaped.getPrimaryHorizontal(begin)
                                    val x1 = if (end == lineEnd && lineEnd == shaped.getLineEnd(line) && line + 1 < shaped.lineCount) {
                                        if (shaped.getParagraphDirection(line) > 0) shaped.getLineRight(line) else shaped.getLineLeft(line)
                                    } else shaped.getPrimaryHorizontal(end)
                                    pageWords += PdfWordHit(text.substring(begin, end),
                                        (MARGIN + minOf(x0, x1)) / WIDTH, lineY.toFloat() / HEIGHT,
                                        (MARGIN + maxOf(x0, x1)) / WIDTH, lineBottom.toFloat() / HEIGHT,
                                        WordSelection(pass.index, begin - pass.value.offset))
                                }
                                if (item.range.last >= lineEnd) break
                                item = item.next()
                            }
                            token = item
                        }
                        y += height
                        first = last
                    }
                    y += 8
                }
            }
            finish()
            file.outputStream().use(pdf::writeTo)
            starts
        } finally {
            finish()
            pdf.close()
        }
    }
}
