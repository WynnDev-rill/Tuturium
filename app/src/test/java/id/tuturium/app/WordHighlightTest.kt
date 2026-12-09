package id.tuturium.app

import org.junit.Assert.*
import org.junit.Test

class WordHighlightTest {
    @Test fun offlineWordCuesUseTheActualVoicedWindowAndGlobalOffsets() {
        val text = "awal Satu dua tiga. akhir"
        val audio = FloatArray(1_600) { .2f }
        val range = 5..18
        val voiced = 200..1_399
        val cues = offlineWordCues(text, range, audio, voiced, 1_000, 275)
        assertEquals(listOf("Satu", "dua", "tiga"), cues.map { text.substring(it.range) })
        assertEquals(275L, cues.first().startMs)
        assertTrue(cues.zipWithNext().all { (a, b) -> a.startMs < b.startMs })
        assertTrue(cues.last().startMs < 1_475L)
        assertEquals(-1, cues.indexAt(274L))
        assertEquals(0, cues.indexAt(cues[1].startMs - 1))
        assertEquals(1, cues.indexAt(cues[1].startMs))
        assertEquals(2, cues.indexAt(1_500L))
    }

    @Test fun offlineAnchorsPreferNearbySilence() {
        val audio = FloatArray(1_000) { i -> if (i in 460..469) 0f else .25f }
        val text = "satu dua"
        val cues = offlineWordCues(text, text.indices, audio, audio.indices, 1_000, 0)
        assertEquals(2, cues.size)
        assertEquals(460L, cues[1].startMs)
    }

    @Test fun pdfBandsBridgeNormalSpacesWithoutCrossingColumnsOrLines() {
        val hits = listOf(
            PdfWordHit("Ada", .10f, .20f, .15f, .22f),
            PdfWordHit("kata", .16f, .201f, .21f, .223f),
            PdfWordHit("kolom", .57f, .20f, .64f, .22f),
            PdfWordHit("baris", .10f, .25f, .16f, .27f),
        )
        val bands = pdfHighlightBands(hits)
        assertEquals(3, bands.size)
        assertEquals(PdfHighlightBand(.10f, .20f, .21f, .223f), bands.first())
        assertEquals(.57f, bands[1].left)
        assertEquals(.25f, bands[2].top)
    }

    @Test fun anUnmappedInteriorWordOnlyFillsTheSentenceBand() {
        val before = PdfWordHit("Ini", .10f, .20f, .15f, .22f, WordSelection(4, 0))
        val gap = PdfWordHit("?", .16f, .20f, .20f, .22f)
        val after = PdfWordHit("jelas", .21f, .20f, .26f, .22f, WordSelection(4, 10))
        val hits = listOf(before, gap, after)
        assertEquals(hits, pdfSentenceHighlightHits(hits, 4))
        assertTrue(pdfHighlightWords(hits, 4, 4..8).isEmpty())
        val acrossColumn = after.copy(left = .50f, right = .55f)
        assertEquals(listOf(before, acrossColumn),
            pdfSentenceHighlightHits(listOf(before, gap, acrossColumn), 4))
    }

    @Test fun pdfAlignsOneSmallOcrTypoOnlyWithExactAnchors() {
        val passes = listOf(IndexedValue(3, Pass("dapat mengatakan kepada", 0, 0, 0)))
        assertEquals(listOf(WordSelection(3, 0), WordSelection(3, 6), WordSelection(3, 17)),
            matchPdfWords(listOf("dapat", "mengatakarn", "kepada"), passes))
        assertEquals(listOf(WordSelection(3, 0), null, WordSelection(3, 17)),
            matchPdfWords(listOf("dapat", "berangkat", "kepada"), passes))
        assertEquals(listOf(null, WordSelection(3, 17)),
            matchPdfWords(listOf("mengatakarn", "kepada"), passes))
    }
}
