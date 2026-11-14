package app.kyoku.booru.gelbooru

import app.kyoku.booru.Credentials
import app.kyoku.booru.PostOrder
import app.kyoku.booru.PostQuery
import app.kyoku.booru.Rating
import app.kyoku.booru.Tag
import app.kyoku.booru.TagCategory
import kotlinx.coroutines.runBlocking
import okhttp3.HttpUrl
import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GelbooruTest {
    private val postsBody = """
        {
          "@attributes": { "limit": 40, "offset": 0, "count": 3 },
          "post": [
            {
              "id": 1,
              "created_at": "Sat Nov 14 14:03:09 -0600 2026",
              "score": 5,
              "width": 100,
              "height": 200,
              "rating": "general",
              "tags": "wlop hatsune_miku 1girl highres",
              "file_url": "https://img3.gelbooru.com/images/ab/cd/a.jpg",
              "preview_url": "https://img3.gelbooru.com/thumbnails/ab/cd/thumbnail_a.jpg",
              "sample_url": "https://img3.gelbooru.com/samples/ab/cd/sample_a.jpg",
              "has_children": "false"
            },
            {
              "id": 2,
              "rating": "explicit",
              "tags": "1girl solo highres",
              "file_url": "https://img3.gelbooru.com/images/ab/cd/b.webm",
              "preview_url": "https://img3.gelbooru.com/thumbnails/ab/cd/thumbnail_b.jpg"
            },
            { "id": 3, "tags": "1girl", "preview_url": "https://img3.gelbooru.com/thumbnails/ab/cd/thumbnail_c.jpg" }
          ]
        }
    """

    private val tagsBody = """
        {
          "@attributes": { "limit": 100, "offset": 0, "count": 4 },
          "tag": [
            { "name": "wlop", "count": 402, "type": 1 },
            { "name": "hatsune_miku", "count": 155435, "type": 4 },
            { "name": "1girl", "count": 7000000, "type": 0 },
            { "name": "highres", "count": 9500000, "type": 5 }
          ]
        }
    """

    private fun network(
        posts: Pair<Int, String> = 200 to postsBody,
        tags: Pair<Int, String> = 200 to tagsBody,
    ) = FakeNetwork { url ->
        when (url.queryParameter("s")) {
            "post" -> posts
            "tag" -> tags
            else -> 200 to "[]"
        }
    }

    private fun gelbooru(network: FakeNetwork, credentials: () -> Credentials? = { null }) =
        Gelbooru(network.client, credentials)

    private fun HttpUrl.parameters() = queryParameterNames.associateWith { queryParameter(it) }

    @Test
    fun `identifies itself and has no social actions`() {
        val gelbooru = gelbooru(network())

        assertEquals("gelbooru", gelbooru.id)
        assertEquals("Gelbooru", gelbooru.name)
        assertNull(gelbooru.social)
    }

    @Test
    fun `requests the first page with a zero based index`() = runBlocking {
        val network = network()

        gelbooru(network).posts(PostQuery(), page = 1)

        assertEquals(
            mapOf("page" to "dapi", "s" to "post", "q" to "index", "json" to "1", "pid" to "0", "limit" to "40"),
            network.requestsFor("post").single().parameters(),
        )
    }

    @Test
    fun `converts the one based page to the pid`() = runBlocking {
        val network = network()

        gelbooru(network).posts(PostQuery(), page = 4)

        assertEquals("3", network.requestsFor("post").single().queryParameter("pid"))
    }

    @Test
    fun `sends the typed tags with rating and order tags`() = runBlocking {
        val network = network()
        val query = PostQuery(
            tags = "solo",
            order = PostOrder.Popular,
            ratings = setOf(Rating.General, Rating.Sensitive, Rating.Questionable),
        )

        gelbooru(network).posts(query, page = 1)

        assertEquals("solo -rating:explicit sort:score:desc", network.requestsFor("post").single().queryParameter("tags"))
    }

    @Test
    fun `maps posts and skips unusable ones`() = runBlocking {
        val posts = gelbooru(network()).posts(PostQuery(), page = 1)

        assertEquals(listOf(1L, 2L), posts.map { it.id })
        assertEquals(
            listOf(
                Tag("wlop", TagCategory.Artist),
                Tag("hatsune_miku", TagCategory.Character),
                Tag("1girl", TagCategory.General),
                Tag("highres", TagCategory.Meta),
            ),
            posts.first().tags,
        )
        assertEquals(TagCategory.Meta, posts.last().tags.last().category)
    }

    @Test
    fun `returns no posts and looks up no tags for an empty page`() = runBlocking {
        val network = network(posts = 200 to """{ "@attributes": { "limit": 40, "offset": 80, "count": 0 } }""")

        val posts = gelbooru(network).posts(PostQuery(), page = 3)

        assertEquals(emptyList(), posts)
        assertEquals(emptyList(), network.requestsFor("tag"))
    }

    @Test
    fun `looks up every distinct tag of the page once`() = runBlocking {
        val network = network()

        gelbooru(network).posts(PostQuery(), page = 1)

        val lookup = network.requestsFor("tag").single()
        val names = lookup.queryParameter("names")!!.split(' ')
        assertEquals(5, names.size)
        assertEquals(setOf("wlop", "hatsune_miku", "1girl", "highres", "solo"), names.toSet())
        assertEquals("100", lookup.queryParameter("limit"))
    }

    @Test
    fun `does not look up known tags again`() = runBlocking {
        val network = network()
        val gelbooru = gelbooru(network)

        gelbooru.posts(PostQuery(), page = 1)
        gelbooru.posts(PostQuery(), page = 2)

        assertEquals(2, network.requestsFor("post").size)
        assertEquals(1, network.requestsFor("tag").size)
    }

    @Test
    fun `looks up only the tags it does not know yet`() = runBlocking {
        var pageBody = postsBody
        val network = FakeNetwork { url -> 200 to if (url.queryParameter("s") == "post") pageBody else tagsBody }
        val gelbooru = gelbooru(network)
        gelbooru.posts(PostQuery(), page = 1)

        pageBody = postsBody.replace("1girl solo highres", "1girl solo highres newcomer")
        gelbooru.posts(PostQuery(), page = 2)

        val lookups = network.requestsFor("tag")
        assertEquals(2, lookups.size)
        assertEquals("newcomer", lookups.last().queryParameter("names"))
    }

    @Test
    fun `keeps the feed when the tag lookup fails`() = runBlocking {
        val network = network(tags = 500 to "")

        val posts = gelbooru(network).posts(PostQuery(), page = 1)

        assertEquals(listOf(1L, 2L), posts.map { it.id })
        assertTrue(posts.flatMap { it.tags }.all { it.category == TagCategory.General })
    }

    @Test
    fun `sends no credentials when there are none`() = runBlocking {
        val network = network()

        gelbooru(network).posts(PostQuery(), page = 1)

        assertTrue(network.requests.none { it.queryParameter("api_key") != null || it.queryParameter("user_id") != null })
    }

    @Test
    fun `sends the credentials on every request and reads them lazily`() = runBlocking {
        val network = network()
        var credentials: Credentials? = Credentials(user = "42", key = "first")
        val gelbooru = gelbooru(network) { credentials }

        gelbooru.posts(PostQuery(), page = 1)
        credentials = Credentials(user = "43", key = "second")
        gelbooru.posts(PostQuery(), page = 2)

        val posts = network.requestsFor("post")
        assertEquals("first" to "42", posts[0].queryParameter("api_key") to posts[0].queryParameter("user_id"))
        assertEquals("second" to "43", posts[1].queryParameter("api_key") to posts[1].queryParameter("user_id"))
        assertEquals("first", network.requestsFor("tag").single().queryParameter("api_key"))
    }

    @Test
    fun `explains that credentials are needed when the site rejects the request`() {
        val network = network(posts = 401 to "")

        val error = assertFailsWith<IOException> { runBlocking { gelbooru(network).posts(PostQuery(), page = 1) } }

        assertEquals(
            "Gelbooru needs a valid API key and user id. Add or check your Gelbooru credentials in Settings.",
            error.message,
        )
    }

    @Test
    fun `keeps the status message for other failures`() {
        val network = network(posts = 503 to "")

        val error = assertFailsWith<IOException> { runBlocking { gelbooru(network).posts(PostQuery(), page = 1) } }

        assertEquals("Server returned HTTP 503", error.message)
    }

    @Test
    fun `reports an unreadable response`() {
        val network = network(posts = 200 to "<html></html>")

        assertFailsWith<IOException> { runBlocking { gelbooru(network).posts(PostQuery(), page = 1) } }
    }

    @Test
    fun `returns no notes without asking the site`() = runBlocking {
        val network = network()
        val post = gelbooru(network).posts(PostQuery(), page = 1).first()

        assertEquals(emptyList(), gelbooru(network).notes(post))
        assertEquals(1, network.requestsFor("post").size)
    }

    @Test
    fun `reads the profile of a tag`() = runBlocking {
        val network = network(tags = 200 to tagsBody)

        val profile = gelbooru(network).tagProfile(Tag("hatsune_miku", TagCategory.General))

        assertEquals(Tag("hatsune_miku", TagCategory.Character), profile.tag)
        assertEquals(155435, profile.postCount)
        assertEquals(emptyList(), profile.otherNames)
        assertEquals("hatsune_miku", network.requestsFor("tag").single().queryParameter("names"))
    }

    @Test
    fun `keeps the tag when the site does not know it`() = runBlocking {
        val network = network(tags = 200 to """{ "@attributes": { "limit": 100, "offset": 0, "count": 0 } }""")
        val tag = Tag("ghost", TagCategory.Meta)

        val profile = gelbooru(network).tagProfile(tag)

        assertEquals(tag, profile.tag)
        assertNull(profile.postCount)
    }
}
