package app.kyoku.booru.danbooru

import app.kyoku.booru.Credentials
import app.kyoku.booru.PostQuery
import app.kyoku.booru.Tag
import app.kyoku.booru.TagCategory
import kotlinx.coroutines.runBlocking
import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class DanbooruApiTest {
    @Test
    fun `sends basic credentials when signed in`() = runBlocking<Unit> {
        val network = FakeNetwork()

        danbooru(network) { Credentials("user", "key") }.posts(PostQuery(), 1)

        assertEquals("Basic dXNlcjprZXk=", network.requests.single().header("Authorization"))
    }

    @Test
    fun `sends no credentials when signed out`() = runBlocking<Unit> {
        val network = FakeNetwork()

        danbooru(network).posts(PostQuery(), 1)

        assertNull(network.requests.single().header("Authorization"))
    }

    @Test
    fun `reads credentials again for every request`() = runBlocking<Unit> {
        val network = FakeNetwork()
        var credentials: Credentials? = null
        val danbooru = danbooru(network) { credentials }

        danbooru.posts(PostQuery(), 1)
        credentials = Credentials("a", "b")
        danbooru.posts(PostQuery(), 1)
        credentials = null
        danbooru.posts(PostQuery(), 1)

        assertEquals(listOf(null, "Basic YTpi", null), network.requests.map { it.header("Authorization") })
    }

    @Test
    fun `signs every kind of read`() = runBlocking<Unit> {
        val network = FakeNetwork()
        val danbooru = danbooru(network) { Credentials("a", "b") }

        danbooru.notes(testPost())
        danbooru.tagProfile(Tag("blue_sky", TagCategory.General))

        assertEquals(setOf("Basic YTpi"), network.requests.map { it.header("Authorization") }.toSet())
    }

    @Test
    fun `reports the message of an api error`() = runBlocking<Unit> {
        val network = FakeNetwork {
            Reply("""{"success":false,"error":"TagLimitError","message":"Too many tags"}""", code = 422)
        }

        val error = assertFailsWith<IOException> { danbooru(network).posts(PostQuery(), 1) }

        assertEquals("Too many tags", error.message)
    }

    @Test
    fun `reports the status of a failure without a message`() = runBlocking<Unit> {
        val network = FakeNetwork { Reply("<html>Bad Gateway</html>", code = 502) }

        val error = assertFailsWith<IOException> { danbooru(network).posts(PostQuery(), 1) }

        assertEquals("Server returned HTTP 502", error.message)
    }
}
