package id.tuturium.app

internal enum class OfflineTranslationRoute { ORIGINAL, GEMMA, ML_KIT, MISSING }

internal fun offlineTranslationRoute(text: String, sameLanguage: Boolean, gemmaReady: Boolean,
    mlKitReady: Boolean, urgent: Boolean): OfflineTranslationRoute {
    if (sameLanguage || text.none(Char::isLetter)) return OfflineTranslationRoute.ORIGINAL
    if (mlKitReady && (!gemmaReady || urgent || isSimpleTranslationBlock(text)))
        return OfflineTranslationRoute.ML_KIT
    return if (gemmaReady) OfflineTranslationRoute.GEMMA else OfflineTranslationRoute.MISSING
}

internal fun mlKitMinimumPercent(thermal: Int?): Int = when (thermal) {
    null, 0 -> 20
    1 -> 25
    2 -> 30
    else -> 40
}

/** Null entries are cached blocks. A quota never reassigns an existing result. */
internal fun planOfflineTranslation(texts: List<String?>, sameLanguage: Boolean, gemmaReady: Boolean,
    mlKitReady: Boolean, urgentIndex: Int, minimumMlPercent: Int): List<OfflineTranslationRoute?> {
    val routes = texts.mapIndexed { index, text ->
        text?.let { offlineTranslationRoute(it, sameLanguage, gemmaReady, mlKitReady, index == urgentIndex) }
    }.toMutableList()
    if (!mlKitReady || !gemmaReady) return routes

    fun weight(index: Int) = texts[index]?.count { !it.isWhitespace() } ?: 0
    val mlWeight = routes.indices.filter { routes[it] == OfflineTranslationRoute.ML_KIT }.sumOf(::weight)
    val candidates = routes.indices.filter { routes[it] == OfflineTranslationRoute.GEMMA }.sortedBy(::weight)
    val total = mlWeight + candidates.sumOf(::weight)
    var assigned = mlWeight
    for (index in candidates) {
        if (assigned.toLong() * 100 >= total.toLong() * minimumMlPercent) break
        routes[index] = OfflineTranslationRoute.ML_KIT
        assigned += weight(index)
    }
    return routes
}

private fun isSimpleTranslationBlock(text: String): Boolean {
    val trimmed = text.trim()
    // Keep long sentences, quotations, numbers and multi-sentence blocks on Gemma.
    return trimmed.length <= 120 && trimmed.none { it in "\n\r;:…“”\"«»" || it.isDigit() } &&
        trimmed.dropLastWhile { it in ".?!" }.none { it in ".?!" }
}
