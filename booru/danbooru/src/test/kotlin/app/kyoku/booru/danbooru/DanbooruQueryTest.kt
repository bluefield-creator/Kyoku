package app.kyoku.booru.danbooru

import app.kyoku.booru.PostOrder
import app.kyoku.booru.PostQuery
import app.kyoku.booru.Rating
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals

class DanbooruQueryTest {
    private fun searchedTags(query: PostQuery): String? = runBlocking {
        val network = FakeNetwork()
        danbooru(network).posts(query, 1)
        network.requests.single().url.queryParameter("tags")
    }

    @Test
    fun `searches the posts endpoint with paging`() = runBlocking<Unit> {
        val network = FakeNetwork()

        danbooru(network).posts(PostQuery(), 3)

        val url = network.requests.single().url
        assertEquals("/posts.json", url.encodedPath)
        assertEquals("3", url.queryParameter("page"))
        assertEquals("40", url.queryParameter("limit"))
    }

    @Test
    fun `adds no filter for the default query`() {
        assertEquals("", searchedTags(PostQuery()))
    }

    @Test
    fun `adds no rating filter for every rating`() {
        assertEquals("1girl", searchedTags(PostQuery(tags = "1girl", ratings = Rating.entries.toSet())))
    }

    @Test
    fun `adds no rating filter for no rating`() {
        assertEquals("1girl", searchedTags(PostQuery(tags = "1girl", ratings = emptySet())))
    }

    @Test
    fun `filters one rating`() {
        assertEquals("rating:g", searchedTags(PostQuery(ratings = setOf(Rating.General))))
    }

    @Test
    fun `lists several ratings in a single metatag`() {
        assertEquals(
            "rating:g,s,q",
            searchedTags(PostQuery(ratings = setOf(Rating.Questionable, Rating.General, Rating.Sensitive))),
        )
    }

    @Test
    fun `keeps explicit in the list`() {
        assertEquals("rating:g,e", searchedTags(PostQuery(ratings = setOf(Rating.Explicit, Rating.General))))
    }

    @Test
    fun `orders by score when popular`() {
        assertEquals("order:score", searchedTags(PostQuery(order = PostOrder.Popular)))
    }

    @Test
    fun `puts tags rating and order in one search`() {
        val query = PostQuery(
            tags = "1girl solo",
            order = PostOrder.Popular,
            ratings = setOf(Rating.General, Rating.Sensitive),
        )

        assertEquals("1girl solo rating:g,s order:score", searchedTags(query))
    }
}
