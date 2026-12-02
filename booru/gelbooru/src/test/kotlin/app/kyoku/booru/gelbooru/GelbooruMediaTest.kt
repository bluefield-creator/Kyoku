package app.kyoku.booru.gelbooru

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GelbooruMediaTest {
    @Test
    fun `media hosts get the site referer`() {
        assertEquals(mapOf("Referer" to "https://gelbooru.com/"), GelbooruMedia.headersFor("img3.gelbooru.com"))
        assertEquals(mapOf("Referer" to "https://gelbooru.com/"), GelbooruMedia.headersFor("gelbooru.com"))
    }

    @Test
    fun `other hosts get no referer`() {
        assertTrue(GelbooruMedia.headersFor("cdn.donmai.us").isEmpty())
        assertTrue(GelbooruMedia.headersFor("notgelbooru.com").isEmpty())
    }
}
