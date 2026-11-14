package app.kyoku.booru.danbooru

import app.kyoku.booru.Credentials
import app.kyoku.booru.SocialStatus
import app.kyoku.booru.Vote
import kotlinx.coroutines.runBlocking
import okhttp3.FormBody
import okhttp3.Request
import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class DanbooruSocialTest {
    private val post = testPost(id = 42)
    private val signedIn = { Credentials("Alice", "key") }
    private val authorization = "Basic QWxpY2U6a2V5"

    private fun Request.form(): Map<String, String> {
        val form = body as FormBody
        return (0 until form.size).associate { form.name(it) to form.value(it) }
    }

    private fun repliesTo(favorites: String = "[]", votes: String = "[]") = FakeNetwork { request ->
        when (request.url.encodedPath) {
            "/favorites.json" -> Reply(favorites)
            "/post_votes.json" -> Reply(votes)
            else -> Reply("", code = 204)
        }
    }

    @Test
    fun `refuses every call when signed out`() = runBlocking<Unit> {
        val network = FakeNetwork()
        val social = danbooru(network).social

        val failures = listOf(
            assertFailsWith<IOException> { social.status(post) },
            assertFailsWith<IOException> { social.setFavorite(post, true) },
            assertFailsWith<IOException> { social.setFavorite(post, false) },
            assertFailsWith<IOException> { social.vote(post, Vote.Up) },
            assertFailsWith<IOException> { social.vote(post, Vote.None) },
        )

        assertTrue(failures.all { it.message == "Sign in to Danbooru to favorite and vote" })
        assertTrue(network.requests.isEmpty())
    }

    @Test
    fun `reads favorite and vote of the signed in user`() = runBlocking<Unit> {
        val network = repliesTo()

        danbooru(network, signedIn).social.status(post)

        val byPath = network.requests.associateBy { it.url.encodedPath }
        val favorites = byPath.getValue("/favorites.json")
        assertEquals("GET", favorites.method)
        assertEquals("42", favorites.url.queryParameter("search[post_id]"))
        assertEquals("Alice", favorites.url.queryParameter("search[user_name]"))
        assertEquals("1", favorites.url.queryParameter("limit"))
        val votes = byPath.getValue("/post_votes.json")
        assertEquals("GET", votes.method)
        assertEquals("42", votes.url.queryParameter("search[post_id]"))
        assertEquals("Alice", votes.url.queryParameter("search[user_name]"))
        assertEquals("false", votes.url.queryParameter("search[is_deleted]"))
        assertEquals("1", votes.url.queryParameter("limit"))
        assertEquals(listOf(authorization, authorization), network.requests.map { it.header("Authorization") })
    }

    @Test
    fun `reports a favorite and an upvote`() = runBlocking<Unit> {
        val network = repliesTo(favorites = """[{"id":1,"user_id":7,"post_id":42}]""", votes = """[{"id":9,"score":1}]""")

        assertEquals(SocialStatus(favorited = true, vote = Vote.Up), danbooru(network, signedIn).social.status(post))
    }

    @Test
    fun `reports a downvote`() = runBlocking<Unit> {
        val network = repliesTo(votes = """[{"id":9,"post_id":42,"user_id":7,"score":-1,"is_deleted":false}]""")

        assertEquals(SocialStatus(favorited = false, vote = Vote.Down), danbooru(network, signedIn).social.status(post))
    }

    @Test
    fun `reports neither favorite nor vote`() = runBlocking<Unit> {
        assertEquals(SocialStatus(), danbooru(repliesTo(), signedIn).social.status(post))
    }

    @Test
    fun `favorites a post`() = runBlocking<Unit> {
        val network = repliesTo()

        danbooru(network, signedIn).social.setFavorite(post, true)

        val request = network.requests.single()
        assertEquals("POST", request.method)
        assertEquals("/favorites.json", request.url.encodedPath)
        assertEquals(mapOf("post_id" to "42"), request.form())
        assertEquals(authorization, request.header("Authorization"))
    }

    @Test
    fun `unfavorites a post`() = runBlocking<Unit> {
        val network = repliesTo()

        danbooru(network, signedIn).social.setFavorite(post, false)

        val request = network.requests.single()
        assertEquals("DELETE", request.method)
        assertEquals("/favorites/42.json", request.url.encodedPath)
        assertEquals(authorization, request.header("Authorization"))
    }

    @Test
    fun `upvotes a post`() = runBlocking<Unit> {
        val network = repliesTo()

        danbooru(network, signedIn).social.vote(post, Vote.Up)

        val request = network.requests.single()
        assertEquals("POST", request.method)
        assertEquals("/posts/42/votes.json", request.url.encodedPath)
        assertEquals(mapOf("score" to "1"), request.form())
        assertEquals(authorization, request.header("Authorization"))
    }

    @Test
    fun `downvotes a post`() = runBlocking<Unit> {
        val network = repliesTo()

        danbooru(network, signedIn).social.vote(post, Vote.Down)

        val request = network.requests.single()
        assertEquals("/posts/42/votes.json", request.url.encodedPath)
        assertEquals(mapOf("score" to "-1"), request.form())
    }

    @Test
    fun `removes the vote by its id`() = runBlocking<Unit> {
        val network = repliesTo(votes = """[{"id":9,"score":1}]""")

        danbooru(network, signedIn).social.vote(post, Vote.None)

        assertEquals(listOf("GET", "DELETE"), network.requests.map { it.method })
        assertEquals("/post_votes.json", network.requests[0].url.encodedPath)
        assertEquals("/post_votes/9.json", network.requests[1].url.encodedPath)
        assertEquals(authorization, network.requests[1].header("Authorization"))
    }

    @Test
    fun `removes nothing when there is no vote`() = runBlocking<Unit> {
        val network = repliesTo()

        danbooru(network, signedIn).social.vote(post, Vote.None)

        assertEquals(listOf("GET"), network.requests.map { it.method })
    }

    @Test
    fun `reports the message of an api error`() = runBlocking<Unit> {
        val network = FakeNetwork { Reply("""{"success":false,"message":"Rate limited"}""", code = 429) }

        val error = assertFailsWith<IOException> { danbooru(network, signedIn).social.vote(post, Vote.Up) }

        assertEquals("Rate limited", error.message)
    }

    @Test
    fun `uses the credentials in place when called`() = runBlocking<Unit> {
        val network = repliesTo()
        var credentials: Credentials? = null
        val social = danbooru(network) { credentials }.social

        assertFailsWith<IOException> { social.setFavorite(post, true) }
        credentials = Credentials("Alice", "key")
        social.setFavorite(post, true)

        assertEquals(1, network.requests.size)
    }
}
