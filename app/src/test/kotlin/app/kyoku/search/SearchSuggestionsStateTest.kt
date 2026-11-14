package app.kyoku.search

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SearchSuggestionsStateTest {
    private val tags = listOf(FakeBooru.suggestion("cat_ears"))

    @Test
    fun `shows the shelves while nothing was typed`() {
        val state = SearchSuggestionsState(recent = listOf("cat"), saved = listOf("dog"), tags = tags)

        assertEquals(SuggestionPanel.Shelves(listOf("cat"), listOf("dog")), state.panel)
    }

    @Test
    fun `shows the tags once the user is typing`() {
        val state = SearchSuggestionsState(recent = listOf("cat"), tags = tags, showsShelves = false)

        assertEquals(SuggestionPanel.Tags(tags), state.panel)
    }

    @Test
    fun `hides the panel when there is nothing to show`() {
        assertEquals(SuggestionPanel.Hidden, SearchSuggestionsState().panel)
        assertEquals(SuggestionPanel.Hidden, SearchSuggestionsState(recent = listOf("cat"), showsShelves = false).panel)
        assertEquals(SuggestionPanel.Hidden, SearchSuggestionsState(tags = tags).panel)
    }

    @Test
    fun `only edited text produces a token`() {
        assertNull(Draft("cat ears", edited = false).token)
        assertEquals("ears", Draft("cat ears", edited = true).token)
    }

    @Test
    fun `an untouched or blank draft shows the shelves`() {
        assertTrue(Draft("cat", edited = false).showsShelves)
        assertTrue(Draft("  ", edited = true).showsShelves)
        assertFalse(Draft("cat", edited = true).showsShelves)
    }

    @Test
    fun `a blank query cannot be bookmarked`() {
        assertFalse(Bookmark("  ").isAvailable)
        assertTrue(Bookmark("cat").isAvailable)
    }
}
