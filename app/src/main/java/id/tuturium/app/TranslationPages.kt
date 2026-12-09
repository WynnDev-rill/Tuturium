package id.tuturium.app

internal data class TranslationSettings(
    val enabled: Boolean = false,
    val target: String = "id",
    val sourceOverride: String? = null
)

internal data class TranslationSource(val passes: IntRange, val text: String,
    val startOffset: Int = 0, val endOffset: Int? = null) {
    val start: WordSelection get() = WordSelection(passes.first, startOffset)

    fun contains(word: WordSelection): Boolean = word.passIndex in passes &&
        (word.passIndex != passes.first || word.offset >= startOffset) &&
        (word.passIndex != passes.last || endOffset?.let { word.offset < it } != false)

    fun translated(output: String) = TranslationBlock(passes, output, startOffset, endOffset)
}
internal data class TranslationBlock(val passes: IntRange, val text: String,
    val startOffset: Int = 0, val endOffset: Int? = null) {
    val start: WordSelection get() = WordSelection(passes.first, startOffset)

    fun contains(word: WordSelection): Boolean = word.passIndex in passes &&
        (word.passIndex != passes.first || word.offset >= startOffset) &&
        (word.passIndex != passes.last || endOffset?.let { word.offset < it } != false)
}
internal data class TranslatedPage(
    val number: Int,
    val blocks: List<TranslationBlock>,
    val source: String,
    val order: List<WordSelection>,
    val complete: Boolean
) {
    fun nextAfter(block: TranslationBlock): WordSelection? =
        order.indexOf(block.start).takeIf { it >= 0 }?.let { order.getOrNull(it + 1) }

    // Only hand existing TTS the contiguous prepared run. A later ready block
    // must never cause it to jump over a pending or failed block.
    fun readyAfter(block: TranslationBlock): List<TranslationBlock> = buildList {
        val byStart = blocks.associateBy(TranslationBlock::start)
        var next = nextAfter(block)
        while (next != null) {
            val ready = byStart[next] ?: break
            add(ready)
            next = nextAfter(ready)
        }
    }
}

/** 100 is reserved for an explicitly complete page, including empty pages. */
internal fun translationProgressPercent(completedBlocks: Int, totalBlocks: Int, complete: Boolean): Int =
    if (complete) 100
    else (100L * completedBlocks.coerceAtLeast(0) / totalBlocks.coerceAtLeast(1)).coerceIn(1L, 99L).toInt()

internal class TranslationPages(document: ReadingDocument, physicalPages: Map<Int, Int>? = null,
    physicalWords: Map<Int, WordSelection>? = null) {
    private val starts: List<Map.Entry<Int, WordSelection>>
    private val ordinal: Map<Int, Int>
    val ranges: Map<Int, IntRange>

    init {
        val indexed = linkedMapOf<Int, WordSelection>()
        if (physicalWords != null) {
            indexed.putAll(physicalWords.toSortedMap())
        } else if (physicalPages != null) {
            // Older pass-only indexes cannot distinguish the same pass on two pages.
            for ((page, pass) in physicalPages.toSortedMap()) {
                if (indexed.values.lastOrNull()?.passIndex == pass) indexed.remove(indexed.keys.last())
                indexed[page] = WordSelection(pass, 0)
            }
        } else {
            var length = 0
            var previous: Pass? = null
            for ((index, pass) in document.passes.withIndex()) {
                val newParagraph = previous?.paragraph != pass.paragraph || previous?.section != pass.section
                if (previous?.section != pass.section || length >= 3_000 && newParagraph || length >= 6_000) {
                    indexed[indexed.size] = WordSelection(index, 0)
                    length = 0
                }
                length += pass.text.length
                previous = pass
            }
        }
        starts = indexed.entries.toList()
        ordinal = starts.mapIndexed { index, item -> item.key to index }.toMap()
        ranges = starts.mapIndexed { index, item ->
            val next = starts.getOrNull(index + 1)?.value
            val last = if (next == null) document.passes.lastIndex else next.passIndex - if (next.offset == 0) 1 else 0
            item.key to (item.value.passIndex..last)
        }.toMap()
    }

    fun page(pass: Int, offset: Int = 0): Int {
        var low = 0
        var high = starts.size
        while (low < high) {
            val middle = (low + high) ushr 1
            val word = starts[middle].value
            if (word.passIndex < pass || word.passIndex == pass && word.offset <= offset) low = middle + 1
            else high = middle
        }
        return starts.getOrNull(low - 1)?.key ?: starts.firstOrNull()?.key ?: 0
    }

    fun firstWord(page: Int): WordSelection? = ordinal[page]?.let { starts[it].value }

    fun next(page: Int): Int? = ordinal[page]?.let { starts.getOrNull(it + 1)?.key }
        ?: if (page in ordinal) null else starts.firstOrNull { it.key > page }?.key

    fun sources(document: ReadingDocument, options: ListeningOptions, page: Int): List<TranslationSource> {
        val passes = ranges[page] ?: return emptyList()
        val beginning = firstWord(page) ?: return emptyList()
        val ending = next(page)?.let(::firstWord)?.takeIf { it.offset > 0 }
        val pipeline = NarrationPipeline(document, options)
        return buildList {
            var start = passes.first
            var text = StringBuilder()
            for (index in passes) {
                val prepared = pipeline.source(index)
                val from = if (index == beginning.passIndex) beginning.offset else 0
                val until = ending?.takeIf { it.passIndex == index }?.offset ?: Int.MAX_VALUE
                val begin = prepared.offsets.indexOfFirst { it >= from }.takeIf { it >= 0 } ?: prepared.text.length
                val end = if (until == Int.MAX_VALUE) prepared.text.length
                    else prepared.offsets.indexOfFirst { it >= until }.takeIf { it >= 0 } ?: prepared.text.length
                val source = prepared.text.substring(begin, end.coerceAtLeast(begin)).trim()
                val pass = document.passes[index]
                val firstPass = document.passes[start]
                if (index > start && (pass.section != firstPass.section ||
                        pass.paragraph != firstPass.paragraph || text.length + source.length > 1_500)) {
                    add(TranslationSource(start until index, text.toString(),
                        beginning.offset.takeIf { start == beginning.passIndex } ?: 0))
                    start = index
                    text = StringBuilder()
                }
                if (source.isNotBlank()) {
                    if (text.isNotEmpty()) text.append(' ')
                    text.append(source)
                }
            }
            add(TranslationSource(start..passes.last, text.toString(),
                beginning.offset.takeIf { start == beginning.passIndex } ?: 0, ending?.offset))
        }
    }
}

internal fun splitTranslationText(text: String): Pair<String, String>? {
    if (text.length < 2) return null
    val middle = text.length / 2
    val whitespace = (middle downTo (text.length / 4).coerceAtLeast(1)).firstOrNull { text[it].isWhitespace() }
        ?: (middle until (text.length * 3 / 4)).firstOrNull { text[it].isWhitespace() }
    var cut = whitespace ?: middle
    if (text[cut].isLowSurrogate() && text[cut - 1].isHighSurrogate()) cut--
    if (cut == 0) return null
    return text.substring(0, cut) to text.substring(cut)
}

internal suspend fun translationPaging(context: android.content.Context, book: Book,
    document: ReadingDocument, preview: DocxPagePreview? = null): TranslationPages =
    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
        when (book.format) {
            "PDF" -> TranslationPages(document, document.firstPassByPdfPage())
            "DOCX" -> {
                val words = try {
                    (preview ?: DocxPagePreviews.open(context, book, document)).firstWordByPage
                } catch (cancelled: kotlinx.coroutines.CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    null
                }
                TranslationPages(document, physicalWords = words)
            }
            else -> TranslationPages(document)
        }
    }

internal fun ListeningOptions.translationFilters(): ListeningOptions = copy(
    autoplay = false, hideAutoplay = false, autoScroll = true, matchLanguage = true,
    mixWithMusic = false, autoRamp = false, sentencePauseMs = 0, paragraphPauseMs = 0
)

internal data class TranslationCursor(
    val request: TranslationRequest,
    val page: TranslatedPage,
    val block: TranslationBlock
)
