package id.tuturium.app

import java.io.ByteArrayInputStream
import java.io.File
import org.junit.Assert.*
import org.junit.Test

class BookCatalogTest {
    @Test fun jsonKeepsDownloadableBooksAndResolvesRelativeLinks() {
        val page = parseBookCatalog(
            """{"books":[
                {"type":"Book","title":"Crónicas del río","author":"Ángela Soto","categories":["Fantasi"],
                 "summary":"<p>Cerita <b>sungai</b></p>","cover":"../covers/river.jpg","download":"book.epub"},
                {"type":"ScholarlyArticle","title":"Paper","download":"paper.pdf"},
                {"type":"Report","title":"Report","download":"report.pdf"},
                {"title":"Unclassified","download":"unknown.pdf"},
                {"type":"Book","title":"Invalid link","download":"file:///tmp/book.epub"},
                {"type":"Book","title":"Web page","download":"web.html"},
                {"type":"Book","title":"Repeated","download":"book.epub"}
            ]}""", "https://books.example/catalog/index.json")
        val book = page.books.single()
        assertEquals("https://books.example/catalog/book.epub", book.file)
        assertEquals("https://books.example/covers/river.jpg", book.cover)
        assertEquals("Cerita sungai", book.summary)
        assertEquals(BookFileFormat.EPUB, book.format)
        assertTrue(book.matches("cronicas soto", "Fantasi"))
        assertTrue(book.matches("ANGELA", null))
        assertFalse(book.matches("river", null))
        assertFalse(book.matches("Ángela", "Horor"))
    }

    @Test fun atomCombinesPublicationAndNavigationWithoutTreatingEveryPdfAsABook() {
        val page = parseBookCatalog(
            """<feed xmlns="http://www.w3.org/2005/Atom" xmlns:dc="http://purl.org/dc/elements/1.1/">
                <link rel="next" href="?page=2"/>
                <entry><title>Classics</title><link type="application/atom+xml;profile=opds-catalog" href="classics"/></entry>
                <entry><title>Novel</title><dc:type>Book</dc:type><author><name>Penulis</name></author>
                    <category label="Klasik"/><link rel="http://opds-spec.org/acquisition" type="application/pdf" href="novel.pdf"/>
                    <link rel="http://opds-spec.org/acquisition/open-access" type="application/epub+zip" href="novel.epub"/>
                </entry>
                <entry><title>ID book</title><dc:identifier>urn:isbn:9780000000002</dc:identifier>
                    <link rel="http://opds-spec.org/acquisition" type="application/pdf" href="isbn.pdf"/></entry>
                <entry><title>Makalah</title><dc:type>JournalArticle</dc:type>
                    <link rel="http://opds-spec.org/acquisition" type="application/pdf" href="paper.pdf"/></entry>
                <entry><title>Unknown PDF</title><link rel="http://opds-spec.org/acquisition" type="application/pdf" href="unknown.pdf"/></entry>
            </feed>""", "https://books.example/opds/catalog")
        assertEquals(listOf("Novel", "ID book"), page.books.map { it.title })
        assertEquals("https://books.example/opds/novel.epub", page.books.first().file)
        assertEquals("https://books.example/opds/classics", page.sections.single().url)
        assertEquals("https://books.example/opds/catalog?page=2", page.next)
    }

    @Test fun opds2HandlesGroupsAndRequiresDirectAcquisitions() {
        val page = parseBookCatalog(
            """{"groups":[{"publications":[
                {"metadata":{"title":"Novel","@type":"https://schema.org/Book","author":[{"name":"Penulis"}],
                  "subject":[{"name":"Fantasi"}]},"links":[
                    {"rel":"http://opds-spec.org/acquisition/buy","href":"shop","type":"text/html"},
                    {"rel":["https://opds-spec.org/acquisition/open-access"],"href":"/novel.epub","type":"application/epub+zip"}]},
                {"metadata":{"title":"Paper","@type":"https://schema.org/ScholarlyArticle"},
                  "links":[{"rel":"http://opds-spec.org/acquisition","href":"/paper.pdf","type":"application/pdf"}]}
            ]}]}""", "https://books.example/feed")
        assertEquals("Novel", page.books.single().title)
        assertEquals(listOf("Fantasi"), page.books.single().categories)
        assertEquals("https://books.example/novel.epub", page.books.single().file)
    }

    @Test fun connectorIsDeclarativeAndDoesNotAllowCredentialsOrCleartext() {
        val source = readBookConnector("""{"version":1,"name":"Katalog saya","catalogUrl":"https://example.org/books"}""")
        assertEquals("Katalog saya", source.name)
        assertEquals("https://example.org/books", source.url)
        assertNull(catalogUrl("https://admin:secret@example.org/books"))
        assertNull(catalogUrl("http://example.org/books"))
        assertThrows(IllegalArgumentException::class.java) {
            readBookConnector("""{"version":2,"catalogUrl":"https://example.org/books"}""")
        }
        assertThrows(IllegalArgumentException::class.java) {
            ByteArrayInputStream(ByteArray(20)).readCatalogText(19)
        }
    }

    @Test fun bundledSourcesContainBooksAndEveryLocalCoverExists() {
        val assets = File("src/main/assets/book-catalog")
        for (name in listOf("gutenberg", "standard")) {
            val data = assets.resolve("$name.json").readText()
            val page = parseBookCatalog(data, null)
            assertTrue(page.books.size >= 8)
            assertEquals(page.books.size, page.books.map { it.file }.distinct().size)
            assertTrue(page.books.all { it.cover != null && it.format == BookFileFormat.EPUB })
            val local = org.json.JSONObject(data).getJSONArray("books")
            for (i in 0 until local.length()) {
                val cover = local.getJSONObject(i).optString("coverAsset")
                if (cover.isNotEmpty()) assertTrue(assets.resolve("covers/$cover").isFile)
            }
        }
    }
}
