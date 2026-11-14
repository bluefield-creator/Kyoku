package app.kyoku.booru.gelbooru

import app.kyoku.booru.MediaKind
import app.kyoku.booru.Rating
import app.kyoku.booru.Tag
import app.kyoku.booru.TagCategory
import okhttp3.HttpUrl.Companion.toHttpUrl
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GelbooruPostTest {
    private val siteUrl = "https://gelbooru.com".toHttpUrl()

    private fun decode(body: String) = gelbooruJson.decodeFromString(GelbooruPost.serializer(), body)
        .toPost(siteUrl) { if (it == "wlop") TagCategory.Artist else TagCategory.General }

    @Test
    fun `maps an image post`() {
        val post = decode(
            """
            {
              "id": 10000001,
              "created_at": "Sat Nov 14 14:03:09 -0600 2026",
              "score": 12,
              "width": 2000,
              "height": 3000,
              "md5": "abc",
              "directory": "ab/cd",
              "image": "abc.jpg",
              "rating": "sensitive",
              "source": "https://example.com/a",
              "parent_id": 0,
              "sample": 1,
              "tags": "wlop 1girl  don&#039;t_stop rock_&amp;_chain",
              "has_notes": "false",
              "file_url": "https://img3.gelbooru.com/images/ab/cd/abc.JPG",
              "preview_url": "https://img3.gelbooru.com/thumbnails/ab/cd/thumbnail_abc.jpg",
              "sample_url": "https://img3.gelbooru.com/samples/ab/cd/sample_abc.jpg",
              "status": "active",
              "has_children": "true"
            }
            """,
        )!!

        assertEquals(10000001, post.id)
        assertEquals("https://gelbooru.com/index.php?page=post&s=view&id=10000001", post.pageUrl)
        assertEquals(Rating.Sensitive, post.rating)
        assertEquals(MediaKind.Image, post.media)
        assertEquals("jpg", post.fileExtension)
        assertEquals(
            listOf(
                Tag("wlop", TagCategory.Artist),
                Tag("1girl", TagCategory.General),
                Tag("don't_stop", TagCategory.General),
                Tag("rock_&_chain", TagCategory.General),
            ),
            post.tags,
        )
        assertEquals(12, post.score)
        assertEquals(0, post.upvotes + post.downvotes)
        assertNull(post.favorites)
        assertNull(post.fileSize)
        assertEquals(Instant.parse("2026-11-14T20:03:09Z"), post.createdAt)
        assertEquals("https://example.com/a", post.source)
        assertNull(post.parentId)
        assertTrue(post.hasChildren)
        assertFalse(post.hasNotes)
        assertEquals("https://img3.gelbooru.com/thumbnails/ab/cd/thumbnail_abc.jpg", post.previewUrl)
        assertEquals("https://img3.gelbooru.com/samples/ab/cd/sample_abc.jpg", post.sampleUrl)
        assertEquals("https://img3.gelbooru.com/images/ab/cd/abc.JPG", post.originalUrl)
        assertEquals(2f / 3f, post.aspectRatio)
    }

    @Test
    fun `falls back to the original when there is no sample`() {
        val post = decode(
            """
            {
              "id": 1,
              "rating": "general",
              "parent_id": 7,
              "source": "",
              "sample_url": "",
              "file_url": "https://img3.gelbooru.com/images/ab/cd/b.png",
              "preview_url": "https://img3.gelbooru.com/thumbnails/ab/cd/thumbnail_b.jpg"
            }
            """,
        )!!

        assertEquals("https://img3.gelbooru.com/images/ab/cd/b.png", post.sampleUrl)
        assertEquals(7, post.parentId)
        assertNull(post.source)
        assertNull(post.createdAt)
        assertEquals(emptyList(), post.tags)
    }

    @Test
    fun `maps videos and animations from the file extension`() {
        fun mediaOf(extension: String) = decode(
            """
            {
              "id": 1,
              "file_url": "https://img3.gelbooru.com/images/ab/cd/c.$extension",
              "preview_url": "https://img3.gelbooru.com/thumbnails/ab/cd/thumbnail_c.jpg"
            }
            """,
        )!!

        assertEquals(MediaKind.Video, mediaOf("webm").media)
        assertEquals(MediaKind.Video, mediaOf("mp4").media)
        assertEquals(MediaKind.Animation, mediaOf("gif").media)
        assertEquals("https://img3.gelbooru.com/thumbnails/ab/cd/thumbnail_c.jpg", mediaOf("mp4").sampleUrl)
    }

    @Test
    fun `skips a post without a file or preview`() {
        assertNull(decode("""{ "id": 2, "rating": "questionable", "preview_url": "https://x/p.jpg" }"""))
        assertNull(decode("""{ "id": 3, "file_url": "https://x/f.jpg", "preview_url": "" }"""))
    }

    @Test
    fun `keeps an unparsable date out of the post`() {
        val post = decode(
            """
            {
              "id": 4,
              "created_at": "yesterday",
              "file_url": "https://x/f.jpg",
              "preview_url": "https://x/p.jpg"
            }
            """,
        )!!

        assertNull(post.createdAt)
    }

    @Test
    fun `reads a page with a single post object or an array or nothing`() {
        fun postsIn(body: String) = gelbooruJson.decodeFromString(GelbooruPostPage.serializer(), body).posts.map { it.id }

        assertEquals(listOf(1L), postsIn("""{ "@attributes": { "count": 1 }, "post": { "id": 1 } }"""))
        assertEquals(listOf(1L, 2L), postsIn("""{ "@attributes": { "count": 2 }, "post": [ { "id": 1 }, { "id": 2 } ] }"""))
        assertEquals(emptyList(), postsIn("""{ "@attributes": { "limit": 40, "offset": 0, "count": 0 } }"""))
    }
}
