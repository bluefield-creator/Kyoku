package app.kyoku.viewer

import app.kyoku.booru.MediaKind
import app.kyoku.store.ImageQuality
import app.kyoku.store.ThumbnailQuality
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PostMediaTest {
    @Test
    fun `mp4 and webm videos are playable`() {
        assertTrue(testPost(media = MediaKind.Video, fileExtension = "mp4").isPlayableVideo)
        assertTrue(testPost(media = MediaKind.Video, fileExtension = "webm").isPlayableVideo)
    }

    @Test
    fun `extension case does not matter`() {
        assertTrue(testPost(media = MediaKind.Video, fileExtension = "MP4").isPlayableVideo)
    }

    @Test
    fun `ugoira archives stay stills`() {
        assertFalse(testPost(media = MediaKind.Video, fileExtension = "zip").isPlayableVideo)
    }

    @Test
    fun `images and gifs are not videos`() {
        assertFalse(testPost(media = MediaKind.Image, fileExtension = "jpg").isPlayableVideo)
        assertFalse(testPost(media = MediaKind.Animation, fileExtension = "gif").isPlayableVideo)
    }

    @Test
    fun `a video kind is required even for a video extension`() {
        assertFalse(testPost(media = MediaKind.Image, fileExtension = "mp4").isPlayableVideo)
    }

    @Test
    fun `animations show the original file`() {
        assertEquals("original", testPost(media = MediaKind.Animation, fileExtension = "gif").viewerImageUrl(ImageQuality.Balanced))
    }

    @Test
    fun `images and unplayable videos show the sample`() {
        assertEquals("sample", testPost(media = MediaKind.Image).viewerImageUrl(ImageQuality.Balanced))
        assertEquals("sample", testPost(media = MediaKind.Video, fileExtension = "zip").viewerImageUrl(ImageQuality.Balanced))
    }

    @Test
    fun `original quality shows original images but keeps video stills`() {
        assertEquals("original", testPost(media = MediaKind.Image).viewerImageUrl(ImageQuality.Original))
        assertEquals("sample", testPost(media = MediaKind.Video, fileExtension = "zip").viewerImageUrl(ImageQuality.Original))
    }

    @Test
    fun `high thumbnails use the sample except for animations`() {
        assertEquals("sample", testPost(media = MediaKind.Image).thumbnailUrl(ThumbnailQuality.High))
        assertEquals("preview", testPost(media = MediaKind.Animation, fileExtension = "gif").thumbnailUrl(ThumbnailQuality.High))
        assertEquals("preview", testPost(media = MediaKind.Image).thumbnailUrl(ThumbnailQuality.Standard))
    }
}
