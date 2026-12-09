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

    @Test fun customConnectorSearchIsOptInAndEncodesQueryParameters() {
        val source = readBookConnector("""{"version":1,"catalogUrl":"https://books.example/opds",
          "searchUrl":"?mode=books&search={query}"}""")
        assertTrue(source.supportsOnlineSearch)
        assertEquals("https://books.example/opds?mode=books&search=A%26B+%E6%9C%AC", source.onlineSearch("A&B 本"))
        assertThrows(IllegalArgumentException::class.java) {
            readBookConnector("""{"version":1,"catalogUrl":"https://books.example/opds",
              "searchUrl":"https://other.example/?q={query}"}""")
        }
    }

    @Test fun builtInConnectorsSearchSourceServersAndShipNoCatalogAssets() {
        val gutenberg = builtInBookSources.single { it.id == "gutenberg" }
        val standard = builtInBookSources.single { it.id == "standard" }
        assertEquals(8, builtInBookSources.map { it.id }.distinct().size)
        assertEquals("gutenberg", gutenberg.id)
        assertEquals("standard", standard.id)
        assertEquals("https://www.gutenberg.org/ebooks/search.opds/?query=Three+Kingdoms&filetype=epub.images",
            gutenberg.onlineSearch(" Three Kingdoms "))
        assertEquals("https://standardebooks.org/ebooks?query=Sun+Tzu&tags%5B%5D=nonfiction",
            standard.onlineSearch("Sun Tzu", "nonfiction"))
        assertFalse(File("src/main/assets/book-catalog").exists())
        assertNull(connectorFromUrl("https://books.example/opds").onlineSearch("novel"))
    }

    @Test fun gutenbergRemoteResultsLinkToOneDetailFeedBeforeOfferingDownload() {
        val base = "https://www.gutenberg.org/ebooks/search.opds/?query=Three+Kingdoms"
        val listing = parseBookCatalog("""
            <feed>
              <link rel="next" href="?query=Three+Kingdoms&amp;start_index=26"/>
              <entry><title>Subjects</title><link rel="subsection" type="application/atom+xml" href="/ebooks/subjects/search.opds/?query=Three+Kingdoms"/></entry>
              <entry><title>San kuo; or, Romance of the three kingdoms (volume 1 of 2)</title>
                <content type="text">Guanzhong Luo</content>
                <link rel="subsection" type="application/atom+xml;profile=opds-catalog" href="/ebooks/77416.opds"/>
                <link rel="http://opds-spec.org/image/thumbnail" href="data:image/png;base64,data"/>
              </entry>
              <entry><title>Audio: Vanity Fair</title><link rel="subsection" type="application/atom+xml" href="/ebooks/43.opds"/></entry>
            </feed>
        """.trimIndent(), base, BookProvider.GUTENBERG)
        val book = listing.books.single()
        assertEquals("Guanzhong Luo", book.authors)
        assertNull(book.file)
        assertEquals("https://www.gutenberg.org/ebooks/77416.opds", book.detail)
        assertEquals("https://www.gutenberg.org/ebooks/77416", book.site)
        assertEquals("https://www.gutenberg.org/ebooks/search.opds/?query=Three+Kingdoms&start_index=26", listing.next)
        assertEquals("Subjects", listing.sections.single().name)

        val details = parseBookCatalog("""
            <feed><link rel="alternate" type="text/html" href="/ebooks/77416"/>
              <entry><title>San kuo</title><dcterms:language>en</dcterms:language>
                 <category scheme="http://purl.org/dc/terms/DCMIType" term="Text"/>
                 <category scheme="http://purl.org/dc/terms/LCSH" term="Fiction"/>
                 <link type="application/epub+zip" rel="http://opds-spec.org/acquisition" href="/ebooks/77416.epub.images"/>
              </entry>
              <entry><title>Monthly journal</title><category scheme="http://purl.org/dc/terms/DCMIType" term="Text"/>
                  <category term="Periodicals"/>
                  <link type="application/epub+zip" rel="http://opds-spec.org/acquisition" href="/ebooks/39.epub.images"/>
              </entry>
            </feed>
        """.trimIndent(), book.detail, BookProvider.GUTENBERG).books.single()
        assertEquals("en", details.language)
        assertEquals(listOf("Fiction"), details.categories)
        assertEquals("https://www.gutenberg.org/ebooks/77416.epub.images", details.file)
    }

    @Test fun standardPublicSearchParsesBooksCategoriesAndPagination() {
        val result = parseBookCatalog("""
            <html><main class="ebooks" typeof="schema:SearchResultsPage">
              <form rel="search"><select name="tags[]"><option value="nonfiction">Nonfiction</option></select></form>
              <ol class="ebooks-list grid">
               <li typeof="schema:Book" about="/ebooks/sun-tzu/the-art-of-war/lionel-giles">
                <img property="schema:image" src="/images/covers/war.jpg"/>
                <p><a><span property="schema:name">The Art of War</span></a></p>
                <p property="schema:author"><span property="schema:name">Sun Tzu</span></p>
               </li>
               <li typeof="schema:ScholarlyArticle" about="/not-a-book"><p><a><span property="schema:name">Paper</span></a></p></li>
              </ol><nav class="pagination"><a rel="next" href="/ebooks?page=2">Next</a></nav>
            </main></html>
        """.trimIndent(), "https://standardebooks.org/ebooks?query=Sun+Tzu", BookProvider.STANDARD)
        val book = result.books.single()
        assertEquals("The Art of War", book.title)
        assertEquals("Sun Tzu", book.authors)
        assertEquals("https://standardebooks.org/images/covers/war.jpg", book.cover)
        assertEquals(book.site, book.detail)
        assertNull(book.file)
        assertEquals("https://standardebooks.org/ebooks?page=2", result.next)
        assertEquals(listOf(OnlineBookCategory("nonfiction", "Nonfiction")), result.onlineCategories)
    }

    @Test fun siteOnlyBookPreservesMetadataButNotPurchaseOrSampleLinks() {
        val page = parseBookCatalog("""
            {"publications":[{"metadata":{"title":"A Novel","@type":"https://schema.org/Book",
                  "language":["en","id"],"numberOfPages":219},"links":[
                  {"rel":"alternate","href":"novel.html","type":"text/html"},
                  {"rel":"http://opds-spec.org/acquisition/buy","href":"pay.epub","type":"application/epub+zip"},
                  {"rel":"http://opds-spec.org/acquisition/sample","href":"sample.epub","type":"application/epub+zip"}
            ]}]}
        """.trimIndent(), "https://books.example/feed")
        val book = page.books.single()
        assertEquals("https://books.example/novel.html", book.site)
        assertEquals("en, id", book.language)
        assertEquals(219, book.pages)
        assertNull(book.file)
    }

    @Test fun wolneNovelsAcceptsVerifiedLegacyHostAndExcludesPeriodicals() {
        val base = builtInBookSources.first { it.id == "wolne" }.url
        val page = parseBookCatalog(
            """<feed xmlns="http://www.w3.org/2005/Atom" xmlns:dc="http://purl.org/dc/elements/1.1/" xml:lang="pl">
                <entry><title>Małe kobietki</title><link rel="http://opds-spec.org/acquisition"
                    type="application/epub+zip" href="http://wolnelektury.pl/media/book/epub/alcott-male-kobietki.epub"/></entry>
                <entry><title>Journal: fake</title><dc:type>Journal</dc:type>
                    <link rel="http://opds-spec.org/acquisition" type="application/epub+zip" href="/bad.epub"/></entry>
            </feed>""", base, BookProvider.WOLNE_NOVELS)
        assertEquals("https://wolnelektury.pl/media/book/epub/alcott-male-kobietki.epub", page.books.single().file)
        assertEquals("pl", page.books.single().language)
    }

    @Test fun asisCatalogKeepsBookCardsAndSendsUsersToProvider() {
        val source = builtInBookSources.first { it.id == "asis" }
        val page = parseBookCatalog(
            """<div class="pk-catalog-results">
                <a class="pk-book" href="/buku/budi/cerita"><h3>Cerita Nusantara</h3>
                    <div class="pk-badges"><span>PDF</span></div></a>
                <a class="pk-book" href="/buku/budi/cerita--video"><h3>Video</h3>
                    <div class="pk-badges"><span>Video</span></div></a>
                <a class="pk-book" href="/konten/report"><h3>Laporan bulanan</h3>
                    <div class="pk-badges"><span>Buku</span></div></a></div>
                <div class="pk-pagination"><a rel="next" href="?collection=buku&amp;page=2">Berikutnya</a></div>""",
            source.url, source.provider)
        val book = page.books.single()
        assertEquals("Cerita Nusantara", book.title)
        assertEquals("https://pustaka.asis.id/buku/budi/cerita", book.site)
        assertNull(book.file)
        assertEquals("https://pustaka.asis.id/katalog?collection=buku&page=2", page.next)
        assertEquals("https://pustaka.asis.id/katalog?collection=buku&q=Cerita+Rakyat", source.onlineSearch("Cerita Rakyat"))
    }
    @Test fun genreLabelsCombineKnownTopicsAndKeepUnmappedSubjects() {
        assertEquals("Kecerdasan Buatan (AI)", bookGenreLabel("Technology > Artificial Intelligence"))
        assertEquals("Sejarah", bookGenreLabel("Historia"))
        assertEquals("Biologi", bookGenreLabel("Biología"))
        assertEquals("Historical novels", bookGenreLabel("Historical novels"))
    }
    @Test fun catalogKeepsDistinctSupportedFilesAndSourceEditionMetadata() {
        val page = parseBookCatalog(
            """{"books":[{"type":"Book","title":"Pride and Prejudice","language":"en","pages":432,
                "publishedDate":"2002-12-31","publisher":"Penguin Classics","isbn":"9780141439518",
                "downloads":[{"href":"/book.epub","type":"application/epub+zip"},
                    {"href":"/book2.epub","type":"application/epub+zip"},
                    {"href":"/book.pdf","type":"application/pdf"},
                    {"href":"/sample.html","type":"text/html"}]}]}""", "https://books.example/catalog")
        val book = page.books.single()
        assertEquals(listOf(BookFileFormat.EPUB, BookFileFormat.PDF), book.availableFiles.map { it.format })
        assertEquals("https://books.example/book.pdf", book.forDownload(book.availableFiles.last()).file)
        assertEquals(2002, book.editionYear)
        assertEquals(432, book.pages)
        assertEquals("9780141439518", book.isbn)
        assertEquals("Penguin Classics", book.publisher)
    }
}
