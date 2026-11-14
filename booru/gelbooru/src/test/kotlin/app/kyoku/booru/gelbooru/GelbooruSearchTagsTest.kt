package app.kyoku.booru.gelbooru

import app.kyoku.booru.PostOrder
import app.kyoku.booru.PostQuery
import app.kyoku.booru.Rating
import kotlin.test.Test
import kotlin.test.assertEquals

class GelbooruSearchTagsTest {
    @Test
    fun `adds nothing for the default query`() {
        assertEquals("", PostQuery().toSearchTags())
    }

    @Test
    fun `keeps the typed tags first`() {
        assertEquals("blue_hair solo", PostQuery(tags = "blue_hair solo").toSearchTags())
    }

    @Test
    fun `sorts popular posts by descending score`() {
        assertEquals("solo sort:score:desc", PostQuery(tags = "solo", order = PostOrder.Popular).toSearchTags())
    }

    @Test
    fun `treats empty and full rating sets as no filter`() {
        assertEquals("", PostQuery(ratings = emptySet()).toSearchTags())
        assertEquals("", PostQuery(ratings = Rating.entries.toSet()).toSearchTags())
    }

    @Test
    fun `uses one positive tag for a single rating`() {
        Rating.entries.forEach { rating ->
            assertEquals("rating:${rating.name.lowercase()}", PostQuery(ratings = setOf(rating)).toSearchTags())
        }
    }

    @Test
    fun `uses negative tags for the excluded ratings`() {
        assertEquals(
            "-rating:questionable -rating:explicit",
            PostQuery(ratings = setOf(Rating.General, Rating.Sensitive)).toSearchTags(),
        )
        assertEquals(
            "-rating:explicit",
            PostQuery(ratings = setOf(Rating.General, Rating.Sensitive, Rating.Questionable)).toSearchTags(),
        )
        assertEquals(
            "-rating:general -rating:sensitive",
            PostQuery(ratings = setOf(Rating.Questionable, Rating.Explicit)).toSearchTags(),
        )
    }

    @Test
    fun `composes tags then ratings then order`() {
        val query = PostQuery(
            tags = "solo",
            order = PostOrder.Popular,
            ratings = setOf(Rating.General, Rating.Sensitive, Rating.Questionable),
        )

        assertEquals("solo -rating:explicit sort:score:desc", query.toSearchTags())
    }
}
