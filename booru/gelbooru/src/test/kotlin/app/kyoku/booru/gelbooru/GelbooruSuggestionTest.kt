package app.kyoku.booru.gelbooru

import app.kyoku.booru.Credentials
import app.kyoku.booru.Tag
import app.kyoku.booru.TagCategory
import app.kyoku.booru.TagSuggestion
import kotlinx.coroutines.runBlocking
import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class GelbooruSuggestionTest {
    private val body = """
        [
          {"type":"tag","label":"hatsune miku","value":"hatsune_miku","post_count":"155435","category":"character"},
          {"type":"tag","label":"hatsune miku graphy collection","value":"hatsune_miku_graphy_collection","post_count":"464","category":"copyright"},
          {"type":"tag","label":"wlop","value":"wlop","post_count":"402","category":"artist"},
          {"type":"tag","label":"highres","value":"highres","post_count":"9500018","category":"metadata"},
          {"type":"tag","label":"hatsune miku (cosplay)","value":"hatsune_miku_(cosplay)","post_count":"2860","category":"tag"},
          {"type":"tag","label":"old","value":"old","post_count":"1","category":"deprecated"}
        ]
    """

    private fun network(response: Pair<Int, String> = 200 to body) = FakeNetwork { response }

    @Test
    fun `maps suggestions with category and post count`() = runBlocking {
        val suggestions = Gelbooru(network().client).suggestTags("hatsune")

        assertEquals(
            listOf(
                TagSuggestion(Tag("hatsune_miku", TagCategory.Character), 155435),
                TagSuggestion(Tag("hatsune_miku_graphy_collection", TagCategory.Copyright), 464),
                TagSuggestion(Tag("wlop", TagCategory.Artist), 402),
                TagSuggestion(Tag("highres", TagCategory.Meta), 9500018),
                TagSuggestion(Tag("hatsune_miku_(cosplay)", TagCategory.General), 2860),
                TagSuggestion(Tag("old", TagCategory.General), 1),
            ),
            suggestions,
        )
    }

    @Test
    fun `asks the autocomplete endpoint for at most ten tags`() = runBlocking {
        val network = network()

        Gelbooru(network.client).suggestTags("  blue_h ")

        assertEquals(
            mapOf("page" to "autocomplete2", "term" to "blue_h", "type" to "tag_query", "limit" to "10"),
            network.requests.single().let { url -> url.queryParameterNames.associateWith { url.queryParameter(it) } },
        )
    }

    @Test
    fun `does not send credentials with a suggestion request`() = runBlocking {
        val network = network()

        Gelbooru(network.client, { Credentials(user = "42", key = "secret") }).suggestTags("blue")

        assertEquals(null, network.requests.single().queryParameter("api_key"))
    }

    @Test
    fun `returns nothing for a blank prefix without a request`() = runBlocking {
        val network = network()

        assertEquals(emptyList(), Gelbooru(network.client).suggestTags(""))
        assertEquals(emptyList(), Gelbooru(network.client).suggestTags("   "))
        assertEquals(emptyList(), network.requests)
    }

    @Test
    fun `returns nothing when no tag matches`() = runBlocking {
        assertEquals(emptyList(), Gelbooru(network(200 to "[]").client).suggestTags("zzzz"))
    }

    @Test
    fun `fails with an io error when the site is down`() {
        val gelbooru = Gelbooru(network(503 to "").client)

        assertFailsWith<IOException> { runBlocking { gelbooru.suggestTags("blue") } }
    }
}
