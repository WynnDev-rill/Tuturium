package id.tuturium.app

import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.io.MemoryUsageSetting
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import com.tom_roush.pdfbox.text.TextPosition
import android.content.Context
import java.io.File
import java.util.Locale
import kotlinx.coroutines.tasks.await

private val pdfWordPattern = Regex("[\\p{L}\\p{N}\\p{M}]+")
private fun pdfKey(word: String) = java.text.Normalizer.normalize(word, java.text.Normalizer.Form.NFKC)
    .lowercase(Locale.ROOT)

/** Align the PDF text layer to the stored speech passages, retaining source offsets. */
internal fun matchPdfWords(words: List<String>, passes: List<IndexedValue<Pass>>): List<WordSelection?> {
    val tokens = passes.flatMap { (index, pass) ->
        pdfWordPattern.findAll(pass.text).map { pdfKey(it.value) to WordSelection(index, it.range.first) }.toList()
    }
    var cursor = 0
    val keys = words.map(::pdfKey)
    val indices = keys.map { key ->
        val match = (cursor until minOf(tokens.size, cursor + 12)).firstOrNull { tokens[it].first == key }
        if (match != null) cursor = match + 1
        match
    }.toMutableList()
    // A single OCR typo between two exact adjacent anchors on the same passage
    // can recover the real position without guessing at unmatched book content.
    for (i in 1 until indices.lastIndex) {
        if (indices[i] != null) continue
        val before = indices[i - 1] ?: continue
        val after = indices[i + 1] ?: continue
        if (after != before + 2 || tokens[before].second.passIndex != tokens[after].second.passIndex) continue
        if (closePdfToken(keys[i], tokens[before + 1].first)) indices[i] = before + 1
    }
    return indices.map { it?.let { index -> tokens[index].second } }
}

private fun closePdfToken(actual: String, expected: String): Boolean {
    if (minOf(actual.length, expected.length) < 4 ||
        kotlin.math.abs(actual.length - expected.length) > 1 ||
        !actual.all(Char::isLetter) || !expected.all(Char::isLetter)) return false
    val short = if (actual.length <= expected.length) actual else expected
    val long = if (actual.length <= expected.length) expected else actual
    val mismatch = short.indices.firstOrNull { short[it] != long[it] } ?: short.length
    if (short.length != long.length) return short.substring(mismatch) == long.substring(mismatch + 1)
    return mismatch < short.length && short.substring(mismatch + 1) == long.substring(mismatch + 1)
}

internal data class PdfWordHit(val text: String, val left: Float, val top: Float,
    val right: Float, val bottom: Float, val selection: WordSelection? = null, val fontScale: Float? = null)

private class PdfWordStripper(
    first: Int, last: Int, private val pageReady: (Int, List<PdfWordHit>) -> Unit
) : PDFTextStripper() {
    private val words = mutableListOf<PdfWordHit>()
    private val singlePage = first.takeIf { first == last }

    override fun processPages(pages: com.tom_roush.pdfbox.pdmodel.PDPageTree) {
        val index = singlePage ?: return super.processPages(pages)
        // PDFBox 2.0.27 writeText resets its internal counter to 0. Direct access
        // avoids enumerating all other pages, including their content streams.
        startPage = 0
        val page = pages.get(index)
        if (page.hasContents()) processPage(page)
    }

    init {
        sortByPosition = true
        startPage = first + 1
        endPage = last + 1
    }

    override fun writeString(text: String, textPositions: MutableList<TextPosition>) {
        if (textPositions.isEmpty() || text.isBlank()) return
        val tokens = pdfWordPattern.findAll(text).toList()
        val first = textPositions.first()
        val width = first.pageWidth.coerceAtLeast(1f)
        val height = first.pageHeight.coerceAtLeast(1f)
        val glyphs = if (tokens.size == 1) emptyList() else textPositions.flatMap { glyph ->
            List(glyph.unicode?.length?.coerceAtLeast(1) ?: 1) { glyph }
        }
        for (token in tokens) {
            val positions = if (tokens.size == 1) textPositions else
                glyphs.drop(token.range.first).take(token.value.length)
            if (positions.isEmpty()) continue
            words.add(PdfWordHit(token.value,
                positions.minOf { it.x / width },
                positions.minOf { (it.y - it.height) / height },
                positions.maxOf { (it.x + it.width) / width },
                positions.maxOf { it.y / height },
                fontScale = positions.maxOf { it.fontSizeInPt } / height))
        }
    }

    override fun endPage(page: com.tom_roush.pdfbox.pdmodel.PDPage) {
        super.endPage(page)
        pageReady(singlePage ?: (currentPageNo - 1), words.toList())
        words.clear()
    }
}

internal fun readPdfWords(context: Context, source: File, first: Int = 0, last: Int = Int.MAX_VALUE - 1,
    pageReady: (Int, List<PdfWordHit>) -> Unit) {
    PDFBoxResourceLoader.init(context)
    PDDocument.load(source, MemoryUsageSetting.setupTempFileOnly()).use { document ->
        require(document.currentAccessPermission.canExtractContent())
        if (first !in 0 until document.numberOfPages) return
        val sink = object : java.io.Writer() {
            override fun write(cbuf: CharArray, off: Int, len: Int) = Unit
            override fun flush() = Unit
            override fun close() = Unit
        }
        PdfWordStripper(first, minOf(last, document.numberOfPages - 1), pageReady).writeText(document, sink)
    }
}

/** One file per viewer, periodically released to bound PDFBox resource caches. */
internal class PdfTextSession(private val source: File) {
    private var open: PDDocument? = null
    private var reads = 0
    private var closed = false
    private val cache = android.util.LruCache<Int, List<PdfWordHit>>(4)

    @Synchronized fun words(context: Context, page: Int, passes: List<IndexedValue<Pass>>): List<PdfWordHit> {
        check(!closed)
        cache.get(page)?.let { return it }
        if (reads >= 16) {
            open?.close()
            open = null
            reads = 0
        }
        PDFBoxResourceLoader.init(context)
        val pdf = open ?: PDDocument.load(source, MemoryUsageSetting.setupTempFileOnly()).also { open = it }
        reads++
        require(pdf.currentAccessPermission.canExtractContent())
        var hits = emptyList<PdfWordHit>()
        val sink = object : java.io.Writer() {
            override fun write(cbuf: CharArray, off: Int, len: Int) = Unit
            override fun flush() = Unit
            override fun close() = Unit
        }
        PdfWordStripper(page, page) { _, words -> hits = alignPdfHits(words, passes) }.writeText(pdf, sink)
        if (hits.size <= 4000) cache.put(page, hits)
        return hits
    }

    @Synchronized fun close() {
        closed = true
        cache.evictAll()
        open?.close()
        open = null
    }
}

internal fun alignPdfHits(hits: List<PdfWordHit>, passes: List<IndexedValue<Pass>>): List<PdfWordHit> {
    val selections = matchPdfWords(hits.map { it.text }, passes)
    return hits.mapIndexed { i, hit -> hit.copy(selection = selections[i]) }
}

/** Allow a small finger-touch margin around actual glyphs, never a distant word. */
internal fun nearestPdfWord(hits: List<PdfWordHit>, x: Float, y: Float): PdfWordHit? =
    hits.filter { x in (it.left - .014f)..(it.right + .014f) &&
        y in (it.top - .012f)..(it.bottom + .012f) }
        .minByOrNull {
            val dx = maxOf(it.left - x, x - it.right, 0f)
            val dy = maxOf(it.top - y, y - it.bottom, 0f)
            dx * dx + 4f * dy * dy + .001f * kotlin.math.abs(x - (it.left + it.right) / 2f)
        }

/** OCR runs only for pages whose native or PDFBox text layer cannot resolve a touch.
 * Coordinates are from the actual rendered bitmap, so scanned and unusual PDFs work. */
internal suspend fun ocrPdfWordHits(bitmap: android.graphics.Bitmap,
    passes: List<IndexedValue<Pass>>): List<PdfWordHit> {
    val recognizer = com.google.mlkit.vision.text.TextRecognition.getClient(
        com.google.mlkit.vision.text.latin.TextRecognizerOptions.DEFAULT_OPTIONS)
    try {
        val result = recognizer.process(com.google.mlkit.vision.common.InputImage.fromBitmap(bitmap, 0)).await()
        val hits = result.textBlocks.flatMap { it.lines }.flatMap { it.elements }.flatMap { element ->
            val rect = element.boundingBox ?: return@flatMap emptyList()
            pdfWordPattern.findAll(element.text).map { token ->
                val left = rect.left + rect.width() * (token.range.first.toFloat() / element.text.length)
                val right = rect.left + rect.width() * ((token.range.last + 1f) / element.text.length)
                PdfWordHit(token.value, left / bitmap.width, rect.top.toFloat() / bitmap.height,
                    right / bitmap.width, rect.bottom.toFloat() / bitmap.height)
            }.toList()
        }
        return alignPdfHits(hits, passes)
    } finally { recognizer.close() }
}

/** Select only words mapped to the active speech pass and overlapping its range. */
internal fun pdfHighlightWords(hits: List<PdfWordHit>, passIndex: Int, range: IntRange?): List<PdfWordHit> =
    hits.filter { hit ->
        val selection = hit.selection
        selection != null && selection.passIndex == passIndex &&
            (range == null || (selection.offset <= range.last &&
                selection.offset + hit.text.length - 1 >= range.first))
    }


internal data class PdfHighlightBand(val left: Float, val top: Float, val right: Float, val bottom: Float)

/** Join the usual word spaces within a visual line, not gutters or separate lines. */
internal fun pdfHighlightBands(hits: List<PdfWordHit>): List<PdfHighlightBand> {
    return buildList {
        for (hit in hits) {
            val current = lastOrNull()
            val height = (hit.bottom - hit.top).coerceAtLeast(.002f)
            val gap = current?.let { hit.left - it.right } ?: Float.POSITIVE_INFINITY
            val overlap = current?.let { minOf(it.bottom, hit.bottom) - maxOf(it.top, hit.top) } ?: 0f
            if (current != null && overlap >= minOf(height, current.bottom - current.top) * .45f &&
                gap in (-height * .5f)..minOf(.025f, height * 1.65f)) {
                this[lastIndex] = PdfHighlightBand(
                    minOf(current.left, hit.left), minOf(current.top, hit.top),
                    maxOf(current.right, hit.right), maxOf(current.bottom, hit.bottom),
                )
            } else {
                add(PdfHighlightBand(hit.left, hit.top, hit.right, hit.bottom))
            }
        }
    }
}

/** An unmapped glyph flanked by two words on the same line can be covered
 * by the sentence band, but never becomes a spoken-word or touch target. */
internal fun pdfSentenceHighlightHits(hits: List<PdfWordHit>, passIndex: Int): List<PdfWordHit> =
    hits.filterIndexed { i, hit ->
        if (hit.selection != null) return@filterIndexed hit.selection.passIndex == passIndex
        val before = hits.getOrNull(i - 1) ?: return@filterIndexed false
        val after = hits.getOrNull(i + 1) ?: return@filterIndexed false
        val left = before.selection ?: return@filterIndexed false
        val right = after.selection ?: return@filterIndexed false
        left.passIndex == passIndex && right.passIndex == passIndex && left.offset < right.offset &&
            pdfHighlightBands(listOf(before, hit, after)).size == 1
    }
