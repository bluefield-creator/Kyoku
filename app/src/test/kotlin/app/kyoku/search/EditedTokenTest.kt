package app.kyoku.search

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class EditedTokenTest {
    private fun name(text: String): String? = editedToken(text)?.name

    @Test
    fun `takes the whole text when there is a single word`() {
        assertEquals("blue_ha", name("blue_ha"))
    }

    @Test
    fun `takes the text after the last space`() {
        assertEquals("long", name("1girl blue_hair long"))
    }

    @Test
    fun `ignores a leading minus or tilde`() {
        assertEquals("cat", name("1girl -cat"))
        assertEquals("cat", name("1girl ~cat"))
    }

    @Test
    fun `keeps minus inside the word`() {
        assertEquals("re-zero", name("re-zero"))
    }

    @Test
    fun `skips metatags`() {
        assertNull(name("rating:safe"))
        assertNull(name("1girl order:score"))
        assertNull(name("-user:someone"))
    }

    @Test
    fun `skips tokens shorter than two characters`() {
        assertNull(name("a"))
        assertNull(name("1girl -a"))
        assertNull(name("~"))
        assertEquals("ab", name("ab"))
    }

    @Test
    fun `skips a finished word followed by a space`() {
        assertNull(name("1girl "))
        assertNull(name(""))
    }

    @Test
    fun `replaces the edited token and appends a space`() {
        assertEquals("1girl blue_hair ", "1girl blue_ha".withEditedTokenReplaced("blue_hair"))
        assertEquals("blue_hair ", "blu".withEditedTokenReplaced("blue_hair"))
    }

    @Test
    fun `keeps the modifier when replacing`() {
        assertEquals("1girl -blue_hair ", "1girl -blue_ha".withEditedTokenReplaced("blue_hair"))
        assertEquals("~blue_hair ", "~blue".withEditedTokenReplaced("blue_hair"))
    }

    @Test
    fun `leaves the text alone when no token is being edited`() {
        assertEquals("1girl ", "1girl ".withEditedTokenReplaced("blue_hair"))
        assertEquals("rating:g", "rating:g".withEditedTokenReplaced("blue_hair"))
    }
}
