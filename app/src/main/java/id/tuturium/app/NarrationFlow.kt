package id.tuturium.app

private val abbreviations = Regex("""(?<![\p{L}\p{N}.])(?:s\.d\.|dr\.|prof\.|hlm\.|dll\.|dsb\.|dst\.|dkk\.|tgl\.|no\.|yth\.|jl\.)(?![\p{L}\p{N}])""",
    RegexOption.IGNORE_CASE)

private fun expandedAbbreviation(value: String): String = when (value.lowercase(java.util.Locale.ROOT)) {
    "dr." -> if (value.startsWith("Dr")) "Doktor" else "dokter"
    "prof." -> "profesor"
    "hlm." -> "halaman"
    "dll." -> "dan lain-lain"
    "dsb." -> "dan sebagainya"
    "dst." -> "dan seterusnya"
    "dkk." -> "dan kawan-kawan"
    "tgl." -> "tanggal"
    "no." -> "nomor"
    "yth." -> "yang terhormat"
    "jl." -> "jalan"
    else -> "sampai dengan"
}

private fun normalizedCharacter(char: Char): String = when (char) {
    '\u00ad', '\u200b' -> ""
    '\u00a0', '\u202f', '\r', '\n', '\t' -> " "
    '\ufb01' -> "fi"
    '\ufb02' -> "fl"
    else -> char.toString()
}

private val maybeRomanHeading = Regex("""\b[IVXLCDM]{1,15}\b""")
private val sensitiveTokens = Regex("""(?i:https?://|www\.)[^\s<>]+|[\p{L}\d._%+-]+@[\p{L}\d.-]+\.[\p{L}]{2,}""")

private val capitalWords = Regex("""(?<![\p{L}\p{M}\p{N}_])[\p{Lu}\p{M}]{2,}(?![\p{L}\p{M}\p{N}_])""")
private val compoundCodes = Regex("""(?<![\p{L}\p{N}_])(?=[A-Z0-9_./-]*[0-9])[A-Z][A-Z0-9]*(?:[-_/][A-Z0-9]+)+(?![\p{L}\p{N}_])""")
private val spelledInitialisms = "AI APK ASN BPJS BPK BPS CPU CSS DPR DPRD DPT GPU HTML HTTP HTTPS IKN IP KPK KPU KTP MPR NIK NKRI NPWP OCR OTP PBB PDF PHK PNS PPN PPH PT RI RR RRT SD SDM SMA SMK SMP SOP TNI TTS UI UMKM URL USB UU UUD VPN".split(' ').toSet()
private val preservedAcronyms = "ABRI AC ACLU AIDS ASEAN AS BI BPOM BRICS BUMD BUMN DOI EPUB EU FIFA G20 HIV IBM IDR IMF IPA IPS ISO JSON NATO NASA OJK OPEC PISA PKI RS RSUD SIM SNI SQL UIN UK UN UNESCO UNICEF US USA USD WA WHO WIB WITA WIT WTO XML ZIP".split(' ').toSet()
private val shortWords = "ADA AIR AKU ANAK API APA BAB BAU BIS BLOK CAT DAN DIA DRUM DUA EJA ERA ES GAS GRUP HAM HAK HAL HEI IA IBU INI ISI ITU JAM JAS KAU KLIK KLUB KUE LEM MAP MAU MIE OJEK OBAT OLI OM PAK PAS PIL PRA RAK REK REL RUM SAH SEL SET SI SKOR SUP TAK TEH TEKS TES TIM TOS STOK STRES TREN TRIK TRUK UJI UAP VAN YA YUK".split(' ').toSet()
private val fireContext = Regex("""(?i)\b(?:air|nyala|menyala|pemadam|unggun|asap|kompor|bara|bakar|terbakar|padam|memadamkan|lilin|kobaran|membara)\b""")
private val letterSounds = "a be ce de e ef ge ha i je ka el em en o pe ki er es te u ve we eks ye zet".split(' ')

private data class NarrationEdit(val range: IntRange, val value: String, val keepOffsets: Boolean = false)

private fun capitalEdits(text: String): Sequence<NarrationEdit> {
    val protected = (sensitiveTokens.findAll(text) + compoundCodes.findAll(text)).map { it.range }.toList()
    val first = text.indexOfFirst(Char::isLetterOrDigit)
    return capitalWords.findAll(text).mapNotNull { match ->
        if (protected.any { match.range.first in it }) return@mapNotNull null
        val word = match.value
        if (word in spelledInitialisms || word == "API" && !fireContext.containsMatchIn(text)) {
            return@mapNotNull NarrationEdit(match.range, word.map { letterSounds[it - 'A'] }.joinToString(" "))
        }
        if (word in preservedAcronyms || parseRomanNumber(word) != null) return@mapNotNull null
        val decomposed = java.text.Normalizer.normalize(word, java.text.Normalizer.Form.NFD)
        if (word !in shortWords && (word.length < 4 || decomposed.count { it in "AEIOU" } < 2)) return@mapNotNull null
        val lower = word.lowercase(java.util.Locale.ROOT)
        val readable = if (match.range.first == first) lower.replaceFirstChar { it.titlecaseChar() } else lower
        NarrationEdit(match.range, readable, keepOffsets = readable.length == word.length)
    }
}

internal fun PreparedSpeech.normalizedForNarration(): PreparedSpeech {
    val mutableTypography = "\u00ad\u200b\ufb01\ufb02\r\n\t\u00a0\u202f"
    val needsNumbers = text.any { it.isDigit() || it in "×÷=≠<>≤≥√⁰¹²³⁴⁵⁶⁷⁸⁹+−-*±≈∞" } ||
        maybeRomanHeading.containsMatchIn(text)
    val abbreviationsInText = if ('.' in text) abbreviations.findAll(text).toList() else emptyList()
    if (!needsNumbers && !capitalWords.containsMatchIn(text) && abbreviationsInText.isEmpty() && text.none { it in mutableTypography }) return this
    val protected = if (abbreviationsInText.isEmpty()) emptyList() else
        sensitiveTokens.findAll(text).map { it.range }.toList()
    val numbers = if (needsNumbers) indonesianNumberReplacements(text) else emptySequence()
    val replacements = (numbers.map { NarrationEdit(it.first, it.second) } +
        abbreviationsInText.asSequence().filter { word -> protected.none { word.range.first in it } }
            .map { NarrationEdit(it.range, expandedAbbreviation(it.value)) } +
        listOfNotNull(romanHeadingReplacement(text)?.let { NarrationEdit(it.first, it.second) }).asSequence() +
        capitalEdits(text)).sortedBy { it.range.first }.iterator()
    var replacement = if (replacements.hasNext()) replacements.next() else null
    val normalized = StringBuilder(text.length)
    val sourceStarts = ArrayList<Int>(text.length)
    val sourceEnds = ArrayList<Int>(text.length)
    var index = 0
    while (index < text.length) {
        while (replacement != null && replacement.range.first < index) {
            replacement = if (replacements.hasNext()) replacements.next() else null
        }
        val match = replacement?.takeIf { it.range.first == index }
        val end = match?.range?.last ?: index
        val value = match?.value ?: normalizedCharacter(text[index])
        for ((position, character) in value.withIndex()) {
            normalized.append(character)
            sourceStarts += offsets[if (match?.keepOffsets == true) index + position else index]
            sourceEnds += ends[if (match?.keepOffsets == true) index + position else end]
        }
        index = end + 1
    }
    return PreparedSpeech(normalized.toString(), sourceStarts.toIntArray(), sourceEnds.toIntArray())
}

/** Normalize what is spoken, not the translated text shown to the reader. */
internal fun prepareTranslatedNarration(text: String, target: String): PreparedSpeech {
    val original = PreparedSpeech(text, IntArray(text.length) { it })
    return if (target == "id") original.normalizedForNarration() else original
}

private fun String.withoutClosingPunctuation() = trimEnd().trimEnd('"', '\'', '”', '’', '»', ')', ']', '}')

private val pageLabels = Regex("^Halaman ([1-9][0-9]*)$")

internal fun ReadingDocument.continuesAcrossPdfPage(index: Int): Boolean {
    val previous = passes.getOrNull(index) ?: return false
    val next = passes.getOrNull(index + 1) ?: return false
    if (previous.section + 1 != next.section || next.paragraph != 0) return false
    val from = pageLabels.matchEntire(sections[previous.section].title)?.groupValues?.get(1)?.toIntOrNull() ?: return false
    val to = pageLabels.matchEntire(sections[next.section].title)?.groupValues?.get(1)?.toIntOrNull()
    val tail = previous.text.withoutClosingPunctuation().lastOrNull()
    return to == from + 1 && tail != null && (tail.isLetter() || tail in ",;:") &&
        next.text.firstOrNull()?.isLowerCase() == true
}

internal data class NarrationPause(val naturalMs: Int, val extraMs: Int = 0) {
    val totalMs get() = naturalMs + extraMs
}

internal fun ReadingDocument.pauseAfter(index: Int, options: ListeningOptions): NarrationPause {
    val pass = passes.getOrNull(index) ?: return NarrationPause(0)
    val next = passes.getOrNull(index + 1) ?: return NarrationPause(0)
    if (continuesAcrossPdfPage(index)) return NarrationPause(12)
    val text = pass.text.withoutClosingPunctuation()
    val abbreviation = abbreviations.findAll(text).lastOrNull()?.range?.last == text.lastIndex
    if (abbreviation && next.section == pass.section && next.paragraph == pass.paragraph) return NarrationPause(18)
    val paragraph = pass.section != next.section || pass.paragraph != next.paragraph
    val natural = when {
        paragraph -> 180
        text.endsWith("…") || text.endsWith("...") -> 165
        text.lastOrNull() in listOf('.', '!', '?') -> 112
        text.lastOrNull() in listOf(',', ';', ':') -> 58
        else -> 22
    }
    return NarrationPause(natural, if (paragraph) options.paragraphPauseMs else options.sentencePauseMs)
}

internal fun clausePause(text: String): Int = when (text.withoutClosingPunctuation().lastOrNull()) {
    '.', '!', '?', '…' -> 95
    ',', ';', ':', '—' -> 45
    else -> 15
}

/** Ignore silence only at the two edges. A margin protects unvoiced consonants and model fades. */
internal fun spokenPcmRange(samples: FloatArray, rate: Int): IntRange {
    val frameSize = (rate / 100).coerceAtLeast(1)
    val edgeLimit = minOf(rate * 6 / 10, samples.size / 3)
    if (edgeLimit < frameSize * 2) return samples.indices
    fun hasVoice(start: Int, end: Int): Boolean {
        var energy = 0f
        for (index in start until end) {
            val x = samples[index]
            energy += x * x
        }
        return energy > (end - start) * 0.000025f
    }
    var left = 0
    while (left + frameSize <= edgeLimit && !hasVoice(left, left + frameSize)) left += frameSize
    var right = samples.size
    while (right - frameSize >= samples.size - edgeLimit && !hasVoice(right - frameSize, right))
        right -= frameSize
    return (left - frameSize * 2).coerceAtLeast(0) until (right + frameSize * 2).coerceAtMost(samples.size)
}
