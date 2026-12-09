package id.tuturium.app

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CatalogRatingsTest {
    @Test fun normalizesAndValidatesTheEditionIsbn() {
        assertEquals("9780140328721", catalogRatingIsbn("978-0-14-032872-1"))
        assertEquals("0140328726", catalogRatingIsbn("0-14-032872-6"))
        assertNull(catalogRatingIsbn("9780140328720"))
        assertNull(catalogRatingIsbn("books?q=9780140328721"))
    }

    @Test fun acceptsOnlyAnUnambiguousMatchWithRealVotes() {
        val id = "9780140328721"
        val doc = """{"isbn":["0140328726","9780140328721"],"ratings_average":4.25,"ratings_count":42}"""
        assertEquals(CatalogWorkRating(4.25, 42),
            catalogWorkRating(JSONObject("""{"numFound":1,"docs":[$doc]}"""), id))
        assertNull(catalogWorkRating(JSONObject("""{"numFound":2,"docs":[$doc]}"""), id))
        assertNull(catalogWorkRating(JSONObject("""{"numFound":1,"docs":[$doc]}"""), "9780439708180"))
        assertNull(catalogWorkRating(JSONObject(
            """{"numFound":1,"docs":[{"isbn":["$id"],"ratings_average":4.9,"ratings_count":0}]}"""), id))
    }
}
