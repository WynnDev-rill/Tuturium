package id.tuturium.app

private val pdfTranslatedToken = Regex("""[\p{L}\p{N}\p{M}]+(?:[-'’][\p{L}\p{N}\p{M}]+)*""")

internal fun pdfTranslatedWordStarts(text: String): List<Int> =
    pdfTranslatedToken.findAll(text).map { it.range.first }.toList()

/** TranslateGemma may reorder words; project audible progress, not literal word alignment. */
internal fun pdfTranslatedWordIndex(starts: List<Int>, offset: Int, sourceCount: Int): Int? {
    if (starts.isEmpty() || sourceCount <= 0 || offset < 0) return null
    val found = starts.binarySearch(offset)
    val ordinal = (if (found >= 0) found else -found - 2).coerceAtLeast(0)
    val span = starts.lastIndex
    return if (span == 0) 0 else ((ordinal.toLong() * (sourceCount - 1) + span / 2) / span).toInt()
}
