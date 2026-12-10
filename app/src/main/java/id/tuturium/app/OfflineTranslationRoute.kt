package id.tuturium.app

internal enum class OfflineTranslationRoute { ORIGINAL, GEMMA, ML_KIT, MISSING }

internal fun offlineTranslationRoute(text: String, sameLanguage: Boolean, gemmaReady: Boolean,
    mlKitReady: Boolean, urgent: Boolean): OfflineTranslationRoute {
    if (sameLanguage || text.none(Char::isLetter)) return OfflineTranslationRoute.ORIGINAL
    if (mlKitReady && (!gemmaReady || urgent || isSimpleTranslationBlock(text)))
        return OfflineTranslationRoute.ML_KIT
    return if (gemmaReady) OfflineTranslationRoute.GEMMA else OfflineTranslationRoute.MISSING
}

private fun isSimpleTranslationBlock(text: String): Boolean {
    val trimmed = text.trim()
    // Keep long sentences, quotations, numbers and multi-sentence blocks on Gemma.
    return trimmed.length <= 120 && trimmed.none { it in "\n\r;:…“”\"«»" || it.isDigit() } &&
        trimmed.dropLastWhile { it in ".?!" }.none { it in ".?!" }
}
