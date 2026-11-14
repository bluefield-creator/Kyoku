package app.kyoku.booru.danbooru

import app.kyoku.booru.Tag
import app.kyoku.booru.TagCategory
import app.kyoku.booru.TagSuggestion
import kotlinx.coroutines.runBlocking
import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class DanbooruAutocompleteTest {
    private fun suggestions(body: String): List<TagSuggestion> = runBlocking {
        danbooru(FakeNetwork { Reply(body) }).suggestTags("x")
    }

    @Test
    fun `maps every category and the post count`() {
        val result = suggestions(
            """
            [
              {"type":"tag","label":"smile","value":"smile","category":0,"post_count":10,"tag":{"id":1,"words":["smile"]}},
              {"type":"tag","label":"sy4","value":"sy4","category":1,"post_count":9},
              {"type":"tag","label":"hololive","value":"hololive","category":3,"post_count":8},
              {"type":"tag","label":"momosuzu nene","value":"momosuzu_nene","category":4,"post_count":7},
              {"type":"tag","label":"absurdres","value":"absurdres","category":5,"post_count":6}
            ]
            """,
        )

        assertEquals(
            listOf(
                TagSuggestion(Tag("smile", TagCategory.General), 10),
                TagSuggestion(Tag("sy4", TagCategory.Artist), 9),
                TagSuggestion(Tag("hololive", TagCategory.Copyright), 8),
                TagSuggestion(Tag("momosuzu_nene", TagCategory.Character), 7),
                TagSuggestion(Tag("absurdres", TagCategory.Meta), 6),
            ),
            result,
        )
    }

    @Test
    fun `shows the real tag of an alias`() {
        val result = suggestions(
            """[{"type":"tag-alias","label":"breasts","value":"breasts","category":0,"post_count":5,"antecedent":"tits"}]""",
        )

        assertEquals(listOf(TagSuggestion(Tag("breasts", TagCategory.General), 5)), result)
    }

    @Test
    fun `tolerates a missing post count and an unknown category`() {
        val result = suggestions("""[{"value":"odd","category":2}]""")

        assertEquals(listOf(TagSuggestion(Tag("odd", TagCategory.General), null)), result)
    }

    @Test
    fun `asks for ten tags matching the trimmed prefix`() = runBlocking<Unit> {
        val network = FakeNetwork()

        danbooru(network).suggestTags("  hatsune miku ")

        val url = network.requests.single().url
        assertEquals("/autocomplete.json", url.encodedPath)
        assertEquals("hatsune miku", url.queryParameter("search[query]"))
        assertEquals("tag", url.queryParameter("search[type]"))
        assertEquals("10", url.queryParameter("limit"))
    }

    @Test
    fun `does not ask for a blank prefix`() = runBlocking<Unit> {
        val network = FakeNetwork()

        assertTrue(danbooru(network).suggestTags("").isEmpty())
        assertTrue(danbooru(network).suggestTags("   ").isEmpty())
        assertTrue(network.requests.isEmpty())
    }

    @Test
    fun `reports a failed lookup`() = runBlocking<Unit> {
        val network = FakeNetwork { Reply("""{"message":"Slow down"}""", code = 429) }

        val error = assertFailsWith<IOException> { danbooru(network).suggestTags("miku") }

        assertEquals("Slow down", error.message)
    }
}
