package app.kyoku.store

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SavedSearchesTest {
    private val preferences = FakePreferences()
    private val saved = SavedSearches(preferences)

    @Test
    fun `starts empty`() {
        assertTrue(saved.queries("danbooru").value.isEmpty())
        assertFalse(saved.isSaved("danbooru", "cat"))
    }

    @Test
    fun `toggle saves a query and a second toggle removes it`() {
        saved.toggle("danbooru", "cat")
        assertTrue(saved.isSaved("danbooru", "cat"))
        assertEquals(listOf("cat"), saved.queries("danbooru").value)

        saved.toggle("danbooru", "cat")
        assertFalse(saved.isSaved("danbooru", "cat"))
        assertTrue(saved.queries("danbooru").value.isEmpty())
    }

    @Test
    fun `toggle ignores case and surrounding blanks`() {
        saved.toggle("danbooru", "cat")
        saved.toggle("danbooru", "  CAT ")

        assertTrue(saved.queries("danbooru").value.isEmpty())
    }

    @Test
    fun `newest saved query comes first`() {
        saved.toggle("danbooru", "cat")
        saved.toggle("danbooru", "dog")

        assertEquals(listOf("dog", "cat"), saved.queries("danbooru").value)
    }

    @Test
    fun `is not capped`() {
        repeat(200) { saved.toggle("danbooru", "q$it") }

        assertEquals(200, saved.queries("danbooru").value.size)
    }

    @Test
    fun `ignores blank queries`() {
        saved.toggle("danbooru", "")
        saved.toggle("danbooru", "   ")

        assertTrue(saved.queries("danbooru").value.isEmpty())
        assertEquals(0, preferences.applyCount)
    }

    @Test
    fun `removes a saved query`() {
        saved.toggle("danbooru", "cat")
        saved.toggle("danbooru", "dog")
        saved.remove("danbooru", "CAT")

        assertEquals(listOf("dog"), saved.queries("danbooru").value)
    }

    @Test
    fun `removing a query that is not saved changes nothing`() {
        saved.toggle("danbooru", "cat")
        saved.remove("danbooru", "dog")

        assertEquals(listOf("cat"), saved.queries("danbooru").value)
        assertEquals(1, preferences.applyCount)
    }

    @Test
    fun `scopes queries per booru`() {
        saved.toggle("danbooru", "cat")
        saved.toggle("gelbooru", "dog")

        assertEquals(listOf("cat"), saved.queries("danbooru").value)
        assertEquals(listOf("dog"), saved.queries("gelbooru").value)
        assertFalse(saved.isSaved("gelbooru", "cat"))
    }

    @Test
    fun `saved flow follows toggles`() = runBlocking {
        assertFalse(saved.isSavedFlow("danbooru", "cat").first())

        saved.toggle("danbooru", "cat")
        assertTrue(saved.isSavedFlow("danbooru", "Cat").first())

        saved.toggle("danbooru", "cat")
        assertFalse(saved.isSavedFlow("danbooru", "cat").first())
    }

    @Test
    fun `survives a restart`() {
        saved.toggle("danbooru", "cat")
        saved.toggle("danbooru", "dog")

        val restarted = SavedSearches(preferences)

        assertEquals(listOf("dog", "cat"), restarted.queries("danbooru").value)
        assertTrue(restarted.isSaved("danbooru", "cat"))
    }

    @Test
    fun `keeps saved searches apart from search history`() {
        SearchHistory(preferences).record("danbooru", "cat")

        assertTrue(saved.queries("danbooru").value.isEmpty())
    }
}
