package app.kyoku.feed

import app.kyoku.booru.Rating
import app.kyoku.booru.Tag
import app.kyoku.booru.TagCategory
import app.kyoku.viewer.testPost
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class BlacklistTest {
    private fun post(vararg tags: String, rating: Rating = Rating.General) =
        testPost().copy(tags = tags.map { Tag(it, TagCategory.General) }, rating = rating)

    @Test
    fun `an entry hides posts that have all of its tags`() {
        val blacklist = Blacklist(listOf("spider insect"))

        assertTrue(blacklist.hides(post("spider", "insect", "solo")))
        assertFalse(blacklist.hides(post("spider", "solo")))
    }

    @Test
    fun `negated tags exempt a post and case does not matter`() {
        val blacklist = Blacklist(listOf("Spider -cute"))

        assertTrue(blacklist.hides(post("spider")))
        assertFalse(blacklist.hides(post("spider", "cute")))
    }

    @Test
    fun `ratings can be blacklisted by letter or name`() {
        assertTrue(Blacklist(listOf("rating:e")).hides(post("solo", rating = Rating.Explicit)))
        assertTrue(Blacklist(listOf("rating:questionable")).hides(post("solo", rating = Rating.Questionable)))
        assertFalse(Blacklist(listOf("rating:e", "-solo", " ")).hides(post("solo", rating = Rating.General)))
    }
}
