package app.kyoku.store

import app.kyoku.booru.MediaKind
import app.kyoku.booru.Post
import app.kyoku.booru.Rating
import app.kyoku.booru.Tag
import app.kyoku.booru.TagCategory
import kotlinx.coroutines.test.runTest
import java.io.File
import java.nio.file.Files
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals

class LocalFavoritesTest {
    private val file = File(Files.createTempDirectory("favorites").toFile(), "favorites.json")

    private fun post(id: Long) = Post(
        id = id,
        pageUrl = "https://booru.example/posts/$id",
        rating = Rating.Sensitive,
        media = MediaKind.Video,
        tags = listOf(Tag("blue_sky", TagCategory.General), Tag("nene", TagCategory.Artist)),
        score = 12,
        upvotes = 14,
        downvotes = 2,
        favorites = null,
        width = 1920,
        height = 1080,
        fileSize = 2_048,
        fileExtension = "mp4",
        source = null,
        createdAt = Instant.ofEpochMilli(1_700_000_000_000),
        parentId = 7,
        hasChildren = false,
        hasNotes = true,
        previewUrl = "preview",
        sampleUrl = "sample",
        originalUrl = "original",
    )

    @Test
    fun `saved posts survive a reload newest first`() = runTest {
        val favorites = LocalFavorites(file)
        favorites.save(SavedPost("danbooru", post(1), savedAt = 10))
        favorites.save(SavedPost("danbooru", post(2), savedAt = 20, mediaFile = "/files/2.mp4"))

        val reloaded = LocalFavorites(file).all()

        assertEquals(listOf(post(2), post(1)), reloaded.map { it.post })
        assertEquals("/files/2.mp4", reloaded.first().mediaFile)
    }

    @Test
    fun `removing returns the removed post and saving again does not duplicate`() = runTest {
        val favorites = LocalFavorites(file)
        favorites.save(SavedPost("danbooru", post(1), savedAt = 10))
        favorites.save(SavedPost("danbooru", post(1), savedAt = 30))

        val removed = favorites.remove(keyOf("danbooru", 1))

        assertEquals(30, removed?.savedAt)
        assertEquals(emptyList(), LocalFavorites(file).all())
    }
}
