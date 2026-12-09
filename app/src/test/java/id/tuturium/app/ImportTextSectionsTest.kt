package id.tuturium.app

import java.io.StringReader
import org.junit.Assert.*
import org.junit.Test

class ImportTextSectionsTest {
    @Test fun longTextIsNotTruncatedAndKeepsParagraphsAndUnicode() {
        val paragraph = "Kalimat panjang dengan tanda baca dan emoji 🎵.\n"
        val input = paragraph.repeat(55_000) + "Penanda akhir."
        assertTrue(input.length > 2_000_000)
        val builder = ImportTextSections("Buku")
        copyPlainText(StringReader(input), builder) {}
        val sections = builder.finish()
        assertTrue(sections.size > 1)
        assertEquals(input, sections.joinToString("") { it.text })
        assertTrue(sections.dropLast(1).all { it.text.endsWith('\n') })
    }

    @Test fun lineEndingsNormalizeAcrossReadBoundary() {
        val builder = ImportTextSections("Uji", 8)
        val line = "a".repeat(8190)
        copyPlainText(StringReader("\uFEFF$line\r\nakhir\rbaris"), builder) {}
        assertEquals("$line\nakhir\nbaris", builder.finish().joinToString("") { it.text })
    }
}
