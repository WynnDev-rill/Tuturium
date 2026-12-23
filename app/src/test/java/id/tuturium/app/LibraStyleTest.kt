package id.tuturium.app

import org.junit.Assert.*
import org.junit.Test

class LibraStyleTest {
    @Test fun manualIdsMatchModelStyleVocabulary() {
        assertEquals(
            listOf("none", "warm", "cheerful", "excited", "sad", "frightened", "calm",
                "serious", "wry", "tender", "whispering", "dramatic", "documentary"),
            LibraStyle.entries.filterNot { it == LibraStyle.AUTO }.map { it.id }
        )
        assertNull(LibraStyle.AUTO.id)
    }

    @Test fun storedSettingsFallBackToAutoAndRoundTrip() {
        assertEquals(LibraStyle.AUTO, LibraStyle.fromSaved(null))
        assertEquals(LibraStyle.AUTO, LibraStyle.fromSaved("unknown"))
        LibraStyle.entries.forEach { assertEquals(it, LibraStyle.fromSaved(it.name)) }
    }
}
