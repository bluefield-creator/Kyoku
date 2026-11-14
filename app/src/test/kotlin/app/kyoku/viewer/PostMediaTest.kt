package app.kyoku.viewer

import app.kyoku.booru.MediaKind
import kotlin.test.Test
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
}
