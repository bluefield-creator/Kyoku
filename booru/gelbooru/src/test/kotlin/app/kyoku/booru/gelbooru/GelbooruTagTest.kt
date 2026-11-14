package app.kyoku.booru.gelbooru

import app.kyoku.booru.TagCategory
import kotlin.test.Test
import kotlin.test.assertEquals

class GelbooruTagTest {
    private fun decode(body: String) = gelbooruJson.decodeFromString(GelbooruTagPage.serializer(), body).tags

    @Test
    fun `reads a page of tags`() {
        val tags = decode(
            """
            {
              "@attributes": { "limit": 100, "offset": 0, "count": 2 },
              "tag": [
                { "id": 152532, "name": "hatsune_miku", "count": 155435, "type": 4, "ambiguous": 0 },
                { "id": 2, "name": "wlop", "count": "402", "type": "1", "ambiguous": 0 }
              ]
            }
            """,
        )

        assertEquals(listOf("hatsune_miku", "wlop"), tags.map { it.name })
        assertEquals(listOf(155435, 402), tags.map { it.count })
        assertEquals(listOf(TagCategory.Character, TagCategory.Artist), tags.map { it.category })
    }

    @Test
    fun `reads a single tag object`() {
        assertEquals(
            listOf("touhou"),
            decode("""{ "@attributes": { "count": 1 }, "tag": { "name": "touhou", "count": 1, "type": 3 } }""")
                .map { it.name },
        )
    }

    @Test
    fun `reads an empty page`() {
        assertEquals(emptyList(), decode("""{ "@attributes": { "limit": 100, "offset": 0, "count": 0 } }"""))
    }
}
