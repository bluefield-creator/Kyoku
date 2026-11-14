package app.kyoku.viewer

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class SavedFileNameTest {
    @Test
    fun `name combines booru, post id and extension`() {
        assertEquals("kyoku-danbooru-42.jpg", savedFileName("danbooru", testPost(id = 42, fileExtension = "jpg")))
    }

    @Test
    fun `extension is lower case`() {
        assertEquals("kyoku-gelbooru-7.webm", savedFileName("gelbooru", testPost(id = 7, fileExtension = "WEBM")))
    }

    @Test
    fun `same post id on different boorus gives different names`() {
        val post = testPost(id = 5)
        assertNotEquals(savedFileName("danbooru", post), savedFileName("gelbooru", post))
    }
}
