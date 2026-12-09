package id.tuturium.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TranslationPagesTest {
    @Test fun physicalPdfGapsKeepSourcePageAndNextNonemptyPage() {
        val document = ReadingDocument(listOf(Section("Halaman 2", "First sentence. Second sentence."),
            Section("Halaman 4", "Third sentence.")))
        val pages = TranslationPages(document, document.firstPassByPdfPage())
        assertEquals(listOf(1, 3), pages.ranges.keys.toList())
        assertEquals(1, pages.page(1))
        assertEquals(3, pages.next(1))
        assertEquals(3, pages.page(2))
        assertEquals(null, pages.next(3))
        assertEquals(0..1, pages.sources(document, ListeningOptions(), 1).single().passes)
    }

    @Test fun virtualPagesAreBoundedAndKeepEveryOriginalPass() {
        val sample = List(100) { "Paragraf ${it + 1} berisi satu kalimat yang mewakili dokumen. ".repeat(9) }
        val document = ReadingDocument(listOf(Section("Bab satu", sample.joinToString("\n")),
            Section("Bab dua", "Kalimat penutup.")))
        val pages = TranslationPages(document)
        assertTrue(pages.ranges.size > 5)
        assertEquals(document.passes.indices.toList(), pages.ranges.values.flatMap { it.toList() })
        assertEquals(document.passes.lastIndex..document.passes.lastIndex, pages.ranges.values.last())
        for (page in pages.ranges.keys) {
            val input = pages.sources(document, ListeningOptions(), page)
            assertEquals(pages.ranges.getValue(page).toList(), input.flatMap { it.passes.toList() })
            assertTrue(input.all { it.text.length <= 1500 })
        }
    }

    @Test fun paginationDoesNotRenumberOriginalPassesAfterManyPages() {
        val document = ReadingDocument(List(1_500) { Section("Halaman ${it + 1}", "Halaman ${it + 1}.") })
        val pages = TranslationPages(document, document.firstPassByPdfPage())
        assertEquals(1_500, pages.ranges.size)
        assertEquals(1_472, pages.page(1_472))
        assertEquals(1_473, pages.next(1_472))
        assertEquals("Halaman 1473.", pages.sources(document, ListeningOptions(), 1_472).single().text)
    }

    @Test fun repeatedDocxPassBoundaryDoesNotDuplicateNarration() {
        val document = ReadingDocument(listOf(Section("", "First sentence. Second sentence. Third sentence.")))
        val pages = TranslationPages(document, mapOf(0 to 0, 1 to 1, 2 to 1))
        assertEquals(listOf(0, 1, 2), pages.ranges.values.flatMap { it.toList() })
        assertEquals(2, pages.next(0))
    }

    @Test fun docxPageCutsKeepBothSidesOfTheSamePass() {
        val document = ReadingDocument(listOf(Section("", "Alpha beta gamma delta.")))
        val cut = WordSelection(0, 11)
        val pages = TranslationPages(document, physicalWords = mapOf(0 to WordSelection(0, 0), 1 to cut))
        val first = pages.sources(document, ListeningOptions(), 0).single().translated("First")
        val second = pages.sources(document, ListeningOptions(), 1).single().translated("Second")
        assertEquals("Alpha beta", pages.sources(document, ListeningOptions(), 0).single().text)
        assertEquals("gamma delta.", pages.sources(document, ListeningOptions(), 1).single().text)
        assertEquals(0, pages.page(0, 10))
        assertEquals(1, pages.page(0, 11))
        assertEquals(cut, pages.firstWord(1))
        assertTrue(first.contains(WordSelection(0, 10)))
        assertFalse(first.contains(cut))
        assertTrue(second.contains(cut))
    }

    @Test fun splitPreservesAllCodeUnitsIncludingAstralCharactersAndWhitespace() {
        val text = "A sentence with words. 🚀🚀🚀 Another sentence with words."
        val (left, right) = checkNotNull(splitTranslationText(text))
        assertEquals(text, left + right)
        assertFalse(left.last().isHighSurrogate())
        assertFalse(right.first().isLowSurrogate())
        val dense = "🚀🚀🚀"
        val bounds = splitTranslationText(dense)
        assertNotNull(bounds)
        assertEquals(dense, bounds!!.first + bounds.second)
        assertFalse(bounds.first.last().isHighSurrogate())
    }

    @Test fun sourceTextForTranslationSkipsConfiguredContentWithoutIndonesianNormalization() {
        val document = ReadingDocument(listOf(Section("", "In 2024 (note), he read 12 books.")))
        val input = TranslationPages(document).sources(document, ListeningOptions(skipEnabled = true), 0)
        val source = input.single().text
        assertTrue(source.contains("2024"))
        assertTrue(source.contains("12 books"))
        assertFalse(source.contains("(note)"))
    }

    @Test fun partialPageNeverQueuesReadyTextPastAHole() {
        val first = TranslationBlock(0..0, "Pertama")
        val second = TranslationBlock(1..1, "Kedua")
        val third = TranslationBlock(2..3, "Ketiga")
        val order = listOf(first.start, second.start, third.start)
        val partial = TranslatedPage(0, listOf(first, third), "en", order, false)
        assertEquals(second.start, partial.nextAfter(first))
        assertTrue(partial.readyAfter(first).isEmpty())
        val complete = partial.copy(blocks = listOf(first, second, third), complete = true)
        assertEquals(listOf(second, third), complete.readyAfter(first))
        assertEquals(null, complete.nextAfter(third))
    }

    @Test fun partialPlaybackAdvancesToNextOffsetWhenPassIsShared() {
        val first = TranslationBlock(1..1, "Pertama", endOffset = 15)
        val second = TranslationBlock(1..2, "Kedua", startOffset = 15)
        val partial = TranslatedPage(0, listOf(first), "en", listOf(first.start, second.start), false)
        assertFalse(first.contains(WordSelection(1, 15)))
        assertTrue(second.contains(WordSelection(1, 15)))
        assertEquals(WordSelection(1, 15), partial.nextAfter(first))
        assertTrue(partial.readyAfter(first).isEmpty())
    }

    @Test fun cacheRoundTripPreservesCompletedSilentAndPendingBlocks() {
        val outputs = listOf("Sudah diterjemahkan.", null, "", "Hasil lain.")
        assertEquals(outputs, decodeTranslationCache(encodeTranslationCache(outputs), outputs.size))
        assertEquals(listOf("Hasil lama", ""), decodeTranslationCache("""["Hasil lama",""]""", 2))
    }

    @Test fun percentageNeverClaimsCompletionBeforeAllBlocksAreReady() {
        assertEquals(1, translationProgressPercent(0, 0, false))
        assertEquals(25, translationProgressPercent(1, 4, false))
        assertEquals(66, translationProgressPercent(2, 3, false))
        assertEquals(99, translationProgressPercent(3, 3, false))
        assertEquals(100, translationProgressPercent(3, 3, true))
        assertEquals(100, translationProgressPercent(0, 0, true))
    }
}
