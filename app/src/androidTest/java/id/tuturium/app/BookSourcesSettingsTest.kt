package id.tuturium.app

import android.content.Context
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BookSourcesSettingsTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test fun emptyBooksLinksToTheSourceCatalogAndCanActivateASource() {
        val prefs = compose.activity.getSharedPreferences("book_sources", Context.MODE_PRIVATE)
        val previous = prefs.getString("active", null)
        val managed = prefs.getStringSet("managed_catalogs", emptySet()).orEmpty().toSet()
        prefs.edit().remove("active").remove("managed_catalogs").apply()
        try {
            compose.onNodeWithText("Buku").performClick()
            compose.onNodeWithText("Belum ada sumber aktif").assertIsDisplayed()
            compose.onNodeWithText("Ekstensi").assertDoesNotExist()
            compose.onNodeWithText("Buka pengaturan sumber buku").performClick()
            compose.onNodeWithText("Sumber katalog").performClick()
            compose.onNodeWithText("Spanyol").performClick()
            compose.onNodeWithText("Textos.info").assertIsDisplayed()
            compose.onNodeWithText("Tambah").performClick()
            compose.onNodeWithText("Aktif").assertIsDisplayed()
            assertEquals("textos", prefs.getString("active", null))
        } finally {
            prefs.edit().putString("active", previous).putStringSet("managed_catalogs", managed).apply()
        }
    }
}
