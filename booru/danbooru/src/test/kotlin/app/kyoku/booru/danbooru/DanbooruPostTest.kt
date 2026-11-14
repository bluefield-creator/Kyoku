package app.kyoku.booru.danbooru

import app.kyoku.booru.MediaKind
import app.kyoku.booru.Rating
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DanbooruPostTest {
    private val json = Json { ignoreUnknownKeys = true }

    private fun decode(body: String) = json.decodeFromString(DanbooruPost.serializer(), body)

    @Test
    fun `maps an image post`() {
        val post = decode(
            """
            {
              "id": 12546884,
              "rating": "g",
              "score": 7,
              "tag_string": "landscape  scenery sky",
              "file_ext": "jpg",
              "image_width": 3840,
              "image_height": 2160,
              "file_url": "https://cdn.donmai.us/original/a.jpg",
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
        ).toPost()!!

        assertEquals(Rating.General, post.rating)
        assertEquals(MediaKind.Image, post.media)
        assertEquals(listOf("landscape", "scenery", "sky"), post.tags)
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
        ).toPost()!!

        assertEquals(MediaKind.Video, post.media)
        assertEquals("https://cdn.donmai.us/720x720/b.webp", post.sampleUrl)
    }

    @Test
    fun `skips a post without a file`() {
        assertNull(decode("""{ "id": 2, "rating": "q" }""").toPost())
    }
}
