package id.tuturium.app

import java.io.File
import java.text.Normalizer
import java.util.Base64
import java.util.Locale
import kotlin.math.exp
import kotlin.math.ln1p
import kotlin.math.sqrt

/**
 * Small offline Indonesian text classifier, used only for Libra's Automatic speaking style.
 * Returns null for ordinary or uncertain narration (Libra applies its natural default).
 * Model weights are downloaded with the optional Libra package, never sent to an online API.
 */
internal class LibraStyleClassifier(modelFile: File?) {
    private val model: Model? by lazy { modelFile?.let { runCatching { Model.load(it) }.getOrNull() } }
    private val cache = object : LinkedHashMap<Pair<String, String>, String?>(64, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<Pair<String, String>, String?>?) =
            size > 128
    }

    @Synchronized
    fun classify(text: String, context: String? = null): String? {
        val current = text.trim().take(1200)
        val before = context.orEmpty().trim().takeLast(320)
        if (current.length < 6 || !current.any(Char::isLetter)) return null
        val key = current to before
        if (cache.containsKey(key)) return cache[key]
        val result = select(current, before)
        cache[key] = result
        return result
    }

    private fun select(text: String, context: String): String? {
        val clean = normalize(text)
        val quote = text.any { it == '"' || it == '“' || it == '”' || it == '«' || it == '»' }
        val speaking = quote || attribution.containsMatchIn(clean)
        val positive = hasCue(clean, joy)
        val sad = hasCue(clean, sadness)
        val scared = hasCue(clean, fear)
        val angry = hasCue(clean, anger)
        val surprised = hasCue(clean, surprise)
        val affectionate = hasCue(clean, tender)

        // Explicit delivery conventions override general mood when the text actually indicates speech.
        // Do not whisper a whole passage merely because it mentions the word "bisikan".
        if (speaking && hasCue(clean, whisper)) return "whispering"
        if (speaking && hasCue(clean, sarcasm)) return "wry"
        if (speaking && hasCue(clean, composed) && !sad && !scared && !angry) return "calm"
        if (speaking && affectionate && !sad && !scared && !angry) return "tender"
        if (!speaking && !positive && !sad && !scared && !angry &&
            informative.containsMatchIn(clean)) return "documentary"

        // Mixed emotions and negated emotions are deliberately left to the model's normal prosody.
        // This gate prevents the statistical model from reading "tidak sedih" in a sad voice.
        if (hasNegatedCue(clean) || listOf(positive, sad, scared, angry).count { it } > 1) return null
        val classifier = model ?: return null
        val scored = classifier.predict(clean)
        val emotional = when (scored.label) {
            "senang" -> if (positive && !sad && !scared && !angry) {
                if (text.contains('!') && excited.containsMatchIn(clean)) "excited" else "cheerful"
            } else null
            "sedih" -> if (sad) "sad" else null
            "takut" -> if (scared) "frightened" else null
            "marah" -> if (angry && speaking) {
                if (text.contains('!') && intensity.containsMatchIn(clean)) "dramatic" else "serious"
            } else null
            "kaget" -> if (surprised && speaking && text.contains('!')) {
                if (positive) "excited" else "dramatic"
            } else null
            else -> null // "netral"/"jijik" have no unambiguous dedicated Libra mood.
        }
        if (scored.confidence >= .90 && scored.margin >= .40 && emotional != null) return emotional

        // Context is bounded to preceding/current contiguous narration by the caller.
        // Only a quoted utterance may inherit a prior explicit speaking cue. A descriptive
        // paragraph (even if emotionally adjacent) is never forced into a mood.
        if (quote && context.isNotBlank()) {
            val previous = normalize(context)
            if (hasNegatedCue(previous)) return null
            if (!positive && !sad && !scared && !angry) {
                if (speechVerb.containsMatchIn(previous) && hasCue(previous, whisper)) return "whispering"
                if (speechVerb.containsMatchIn(previous) && hasCue(previous, composed)) return "calm"
                val ctxPred = classifier.predict(previous + " " + clean)
                if (ctxPred.confidence >= .95 && ctxPred.margin >= .55) {
                    if (ctxPred.label == "sedih" && hasCue(previous, sadness) && !hasCue(previous, joy)) return "sad"
                    if (ctxPred.label == "takut" && hasCue(previous, fear) && !hasCue(previous, joy)) return "frightened"
                    if (ctxPred.label == "senang" && hasCue(previous, joy) && !hasCue(previous, sadness)) return "cheerful"
                }
            }
        }
        return null
    }

    private data class Prediction(val label: String, val confidence: Double, val margin: Double)
    private class Model(
        val scales: DoubleArray, val biases: DoubleArray, val weights: ByteArray
    ) {
        fun predict(input: String): Prediction {
            val f = features(input)
            val norm = sqrt(f.values.sumOf { ln1p(it) * ln1p(it) })
            if (norm == 0.0) return Prediction("netral", 1.0, 1.0)
            val logits = biases.copyOf()
            for ((index, count) in f) {
                val v = ln1p(count) / norm
                for (c in labels.indices) {
                    logits[c] += weights[c * FEATURE_COUNT + index].toDouble() * scales[c] * v
                }
            }
            val maximum = logits.maxOrNull() ?: return Prediction("netral", 1.0, 1.0)
            val probs = logits.map { exp(it - maximum) }
            val sum = probs.sum()
            val ranked = probs.indices.sortedByDescending { probs[it] }
            val best = ranked[0]
            return Prediction(labels[best], probs[best] / sum,
                (probs[best] - probs[ranked[1]]) / sum)
        }
        companion object {
            fun load(file: File): Model {
                require(file.isFile && file.length() in 100_000L..250_000L)
                val lines = file.readLines()
                require(lines.size == 6 && lines[0] == "TUTURIUM_LIBRA_STYLE_V1")
                require(lines[1].toInt() == FEATURE_COUNT && lines[2].split(',') == labels)
                val scales = lines[3].split(',').map(String::toDouble).toDoubleArray()
                val biases = lines[4].split(',').map(String::toDouble).toDoubleArray()
                require(scales.size == labels.size && scales.all { it.isFinite() && it > 0.0 && it < 2.0 })
                require(biases.size == labels.size && biases.all { it.isFinite() && kotlin.math.abs(it) < 20.0 })
                val weights = Base64.getDecoder().decode(lines[5])
                require(weights.size == labels.size * FEATURE_COUNT)
                return Model(scales, biases, weights)
            }
        }
    }

    companion object {
        private const val FEATURE_COUNT = 16384
        private val labels = listOf("netral", "senang", "sedih", "takut", "marah", "kaget", "jijik")
        private val negations = setOf("tidak", "bukan", "tak", "belum", "tanpa", "jangan", "gak", "nggak")
        private val wordPattern = Regex("[a-z0-9]+")
        private val marks = Regex("\\p{M}+")
        private val urls = Regex("https?://\\S+", RegexOption.IGNORE_CASE)
        private val repeats = Regex("([a-z])\\1{2,}")
        private fun pattern(s: String) = Regex("\\b(?:$s)\\b")
        private val joy = pattern("senang|gembira|bahagia|girang|sukacita|ceria|bersorak|kegembiraan|tersenyum lebar|tertawa bahagia")
        private val sadness = pattern("sedih|berduka|dukacita|menangis|tangisan|menangis tersedu|tersedu.sedu|terisak|murung|patah hati|hati(?:nya)? hancur|air mata mengalir")
        private val fear = pattern("takut|ketakutan|ngeri|panik|tercekam|gemetar|menggigil ketakutan|merinding|mengerikan")
        private val anger = pattern("marah|kemarahan|murka|geram|berang|membentak|mencaci|kesal|memaki|menghardik")
        private val surprise = pattern("kaget|terkejut|terperanjat|tercengang|tidak menyangka|tak menyangka")
        private val tender = pattern("dengan penuh kasih|lembut penuh kasih|aku menyayangimu|aku mencintaimu|dengan penuh sayang|sayangku")
        private val excited = pattern("bersorak|sangat senang|sangat gembira|hore|akhirnya|luar biasa|bersemangat|girang")
        private val intensity = pattern("sangat marah|marah besar|murka|geram|membentak|menghardik|memaki")
        private val speechVerb = pattern("katanya|kataku|katamu|kata dia|ujar(?:nya|ku|mu)?|ucap(?:nya|ku|mu)?|bisik(?:nya|ku|mu)?|berbisik|seru(?:nya|ku|mu)?|menjawab|bertanya|jawab(?:nya|ku|mu)?|berkata|membentak")
        private val attribution = Regex("\\b(?:katanya|kataku|katamu|ujarnya|ujarku|ucapnya|ucapku|bisiknya|bisikku|bisikmu|serunya|seruku|jawabnya|jawabku|sindirnya)\\b(?:[^.;!?]{0,45})[.;!?]?\\s*$")
        private val whisper = pattern("berbisik|membisikkan|bisiknya|bisikku|bisikmu|dengan suara berbisik|dalam bisikan")
        private val composed = pattern("dengan tenang|katanya tenang|ujarnya tenang|dengan lembut|katanya lembut")
        private val sarcasm = pattern("menyindir|sindirnya|secara sarkastis|dengan nada sarkastis")
        private val informative = pattern("hasil penelitian menunjukkan|berdasarkan hasil penelitian|secara statistik|secara matematis|data penelitian menunjukkan|menurut penelitian")
        private val emotionPatterns = listOf(joy, sadness, fear, anger, surprise, tender, whisper, composed, sarcasm)

        private fun normalize(input: String): String {
            var s = Normalizer.normalize(input.lowercase(Locale.ROOT), Normalizer.Form.NFD)
            s = marks.replace(s, "")
            s = urls.replace(s, " ")
            return repeats.replace(s) { it.groupValues[1].repeat(2) }
        }

        private fun isNegated(s: String, match: MatchResult): Boolean {
            // Don't carry a negation across a clause, sentence, or a quotation.
            val prev = s.substring(maxOf(0, match.range.first - 70), match.range.first)
                .substringAfterLast('.').substringAfterLast('!').substringAfterLast('?')
                .substringAfterLast(',').substringAfterLast(';').substringAfterLast('"')
            return wordPattern.findAll(prev).map { it.value }.toList().takeLast(3).any { it in negations }
        }

        private fun hasCue(s: String, regex: Regex): Boolean = regex.findAll(s).any { !isNegated(s, it) }
        private fun hasNegatedCue(s: String): Boolean = emotionPatterns.any { regex ->
            regex.findAll(s).any { isNegated(s, it) }
        }

        /** Match the exact sparse FNV-1a feature extraction used during model training. */
        private fun features(s: String): Map<Int, Double> {
            val f = HashMap<Int, Double>()
            fun add(value: String, gain: Double) {
                var hash = 0x811c9dc5.toInt()
                for (c in value) hash = (hash xor c.code) * 16777619
                val idx = hash and (FEATURE_COUNT - 1)
                f[idx] = (f[idx] ?: 0.0) + gain
            }
            if ('!' in s) add("p!", 1.0)
            if ('?' in s) add("p?", 1.0)
            val words = wordPattern.findAll(s).take(96).map { it.value }.toList()
            for ((i, w) in words.withIndex()) {
                add("w:$w", 2.0)
                if (i > 0) add("b:${words[i - 1]}_$w", 1.5)
                if (i > 1) add("t:${words[i - 2]}_${words[i - 1]}_$w", .5)
                for (p in maxOf(0, i - 3) until i) if (words[p] in negations) add("n:$w", 2.0)
                if (w.length >= 3 && i < 40) {
                    val padded = "^$w$"
                    for (n in 3..4) for (x in 0..padded.length - n) {
                        add("c$n:${padded.substring(x, x + n)}", .5)
                    }
                }
            }
            return f
        }
    }
}

