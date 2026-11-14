package app.kyoku.store

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SearchHistoryTest {
    private val preferences = FakePreferences()
    private val history = SearchHistory(preferences)

    @Test
    fun `starts empty`() {
        assertTrue(history.queries("danbooru").value.isEmpty())
    }

    @Test
    fun `records most recent first`() {
        history.record("danbooru", "cat")
        history.record("danbooru", "dog")

        assertEquals(listOf("dog", "cat"), history.queries("danbooru").value)
    }

    @Test
    fun `moves a repeated query to the top ignoring case`() {
        history.record("danbooru", "cat")
        history.record("danbooru", "dog")
        history.record("danbooru", "CAT")

        assertEquals(listOf("CAT", "dog"), history.queries("danbooru").value)
    }

    @Test
    fun `ignores blank queries`() {
        history.record("danbooru", "")
        history.record("danbooru", "   ")

        assertTrue(history.queries("danbooru").value.isEmpty())
        assertEquals(0, preferences.applyCount)
    }

    @Test
    fun `keeps at most thirty queries`() {
        repeat(SearchHistory.CAPACITY + 10) { history.record("danbooru", "q$it") }

        val queries = history.queries("danbooru").value
        assertEquals(30, queries.size)
        assertEquals("q39", queries.first())
        assertEquals("q10", queries.last())
    }

    @Test
    fun `removes a single query`() {
        history.record("danbooru", "cat")
        history.record("danbooru", "dog")
        history.remove("danbooru", "Cat")

        assertEquals(listOf("dog"), history.queries("danbooru").value)
    }

    @Test
    fun `clears every query of one booru only`() {
        history.record("danbooru", "cat")
        history.record("gelbooru", "dog")
        history.clear("danbooru")

        assertTrue(history.queries("danbooru").value.isEmpty())
        assertEquals(listOf("dog"), history.queries("gelbooru").value)
    }

    @Test
    fun `scopes queries per booru`() {
        history.record("danbooru", "cat")
        history.record("gelbooru", "dog")

        assertEquals(listOf("cat"), history.queries("danbooru").value)
        assertEquals(listOf("dog"), history.queries("gelbooru").value)
    }

    @Test
    fun `flow reflects a write immediately`() {
        val queries = history.queries("danbooru")

        history.record("danbooru", "cat")

        assertEquals(listOf("cat"), queries.value)
    }

    @Test
    fun `survives a restart`() {
        history.record("danbooru", "cat")
        history.record("danbooru", "dog")

        val restarted = SearchHistory(preferences)

        assertEquals(listOf("dog", "cat"), restarted.queries("danbooru").value)
    }

    @Test
    fun `writes asynchronously and only when something changed`() {
        history.record("danbooru", "cat")
        history.record("danbooru", "cat")

        assertEquals(1, preferences.applyCount)
        assertEquals(0, preferences.commitCount)
    }

    @Test
    fun `shares one flow per booru`() {
        history.record("danbooru", "cat")
        val first = history.queries("danbooru")
        val second = history.queries("danbooru")

        assertTrue(first === second)
    }
}
