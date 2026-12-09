package id.tuturium.app

import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BookSourcesSelectionTest {
    @Test fun migrationToggleAllAndRemovalPreserveOtherSources() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val prefs = context.getSharedPreferences("book_sources", Context.MODE_PRIVATE)
        val original = prefs.all
        val sources = builtInBookSources
        val first = sources.first()
        val second = sources[1]
        try {
            prefs.edit().clear().putString("active", first.id).commit()
            val store = BookSources(context)
            assertEquals(listOf(first.id), store.activeSources().map { it.id })
            store.toggle(second)
            assertEquals(setOf(first.id, second.id), store.activeSources().map { it.id }.toSet())
            assertEquals(setOf(first.id, second.id), BookSources(context).activeSources().map { it.id }.toSet())
            store.toggle(first)
            assertEquals(listOf(second.id), store.activeSources().map { it.id })
            store.setActiveSources(sources)
            assertEquals(sources.size, store.activeSources().size)
            store.remove(second)
            assertEquals(sources.size - 1, store.activeSources().size)
            store.setActiveSources(emptyList())
            assertEquals(emptyList<BookSource>(), BookSources(context).activeSources())
            assertEquals(sources.size - 1, store.managed().size)
        } finally {
            val editor = prefs.edit().clear()
            original.forEach { (key, value) ->
                when (value) {
                    is String -> editor.putString(key, value)
                    is Set<*> -> editor.putStringSet(key, value.filterIsInstance<String>().toSet())
                }
            }
            editor.commit()
        }
    }
}
