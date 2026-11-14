package app.kyoku.booru.danbooru

import app.kyoku.booru.MediaKind
import app.kyoku.booru.Rating
import app.kyoku.booru.Tag
import app.kyoku.booru.TagCategory
import kotlinx.serialization.json.Json
import okhttp3.HttpUrl.Companion.toHttpUrl
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DanbooruPostTest {
    private val json = Json { ignoreUnknownKeys = true }
    private val siteUrl = "https://danbooru.donmai.us".toHttpUrl()

    private fun decode(body: String) = json.decodeFromString(DanbooruPost.serializer(), body).toPost(siteUrl)

    @Test
    fun `maps an image post`() {
        val post = decode(
            """
            {
              "id": 4577495,
              "rating": "g",
              "score": 1766,
              "up_score": 1772,
              "down_score": -6,
              "fav_count": 2134,
              "tag_string_artist": "sy4",
              "tag_string_copyright": "hololive",
              "tag_string_character": "momosuzu_nene natsuiro_matsuri",
              "tag_string_general": "2girls  smile",
              "tag_string_meta": "translated",
              "file_ext": "png",
              "file_size": 6862118,
              "image_width": 3840,
              "image_height": 2160,
              "source": "https://i.pximg.net/a.png",
              "created_at": "2021-06-12T04:05:42.364-04:00",
              "last_noted_at": "2021-12-19T03:04:13.675-05:00",
              "file_url": "https://cdn.donmai.us/original/a.png",
              "large_file_url": "https://cdn.donmai.us/sample/a.jpg",
              "preview_file_url": "https://cdn.donmai.us/180x180/a.jpg",
              "media_asset": {
                "variants": [
                  { "type": "180x180", "url": "https://cdn.donmai.us/180x180/a.jpg" },
                  { "type": "360x360", "url": "https://cdn.donmai.us/360x360/a.jpg" }
                ]
              }
            }
            """,
        )!!

        assertEquals(Rating.General, post.rating)
        assertEquals(MediaKind.Image, post.media)
        assertEquals("https://danbooru.donmai.us/posts/4577495", post.pageUrl)
        assertEquals(listOf(Tag("sy4", TagCategory.Artist)), post.tagsIn(TagCategory.Artist))
        assertEquals(listOf("2girls", "smile"), post.tagsIn(TagCategory.General).map(Tag::name))
        assertEquals(7, post.tags.size)
        assertEquals(6, post.downvotes)
        assertEquals(Instant.parse("2021-06-12T08:05:42.364Z"), post.createdAt)
        assertTrue(post.hasNotes)
        assertFalse(post.hasChildren)
        assertEquals("https://cdn.donmai.us/360x360/a.jpg", post.previewUrl)
        assertEquals("https://cdn.donmai.us/sample/a.jpg", post.sampleUrl)
        assertEquals(16f / 9f, post.aspectRatio)
    }

    @Test
    fun `uses a still variant as the sample of a video`() {
        val post = decode(
            """
            {
              "id": 1,
              "rating": "s",
              "file_ext": "mp4",
              "file_url": "https://cdn.donmai.us/original/b.mp4",
              "large_file_url": "https://cdn.donmai.us/original/b.mp4",
              "media_asset": {
                "variants": [
                  { "type": "360x360", "url": "https://cdn.donmai.us/360x360/b.jpg" },
                  { "type": "720x720", "url": "https://cdn.donmai.us/720x720/b.webp" }
                ]
              }
            }
            """,
        )!!

        assertEquals(MediaKind.Video, post.media)
        assertEquals("https://cdn.donmai.us/720x720/b.webp", post.sampleUrl)
        assertFalse(post.hasNotes)
    }

    @Test
    fun `skips a post without a file`() {
        assertNull(decode("""{ "id": 2, "rating": "q" }"""))
    }
}
