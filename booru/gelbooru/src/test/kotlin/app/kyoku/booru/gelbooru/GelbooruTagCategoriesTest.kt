package app.kyoku.booru.gelbooru

import app.kyoku.booru.TagCategory
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import java.io.IOException
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicInteger
import kotlin.test.Test
import kotlin.test.assertEquals

class GelbooruTagCategoriesTest {
    private val batches = CopyOnWriteArrayList<List<String>>()

    private fun names(count: Int, prefix: String = "tag") = (1..count).map { "${prefix}_$it" }

    private fun categories(respond: (List<String>) -> List<GelbooruTag> = { emptyList() }) =
        GelbooruTagCategories { batch ->
            batches += batch
            respond(batch)
        }

    @Test
    fun `splits unknown names into batches`() = runBlocking {
        categories().resolve(names(250))

        assertEquals(listOf(100, 100, 50), batches.map { it.size }.sortedDescending())
        assertEquals(names(250).toSet(), batches.flatten().toSet())
    }

    @Test
    fun `fetches batches concurrently`() = runBlocking {
        val started = AtomicInteger()
        val everyBatchStarted = CompletableDeferred<Unit>()
        val categories = GelbooruTagCategories {
            if (started.incrementAndGet() == 3) everyBatchStarted.complete(Unit)
            everyBatchStarted.await()
            emptyList()
        }

        withTimeout(5_000) { categories.resolve(names(250)) }

        assertEquals(3, started.get())
    }

    @Test
    fun `reads categories from the cache without asking again`() = runBlocking {
        val categories = categories { batch ->
            batch.map { GelbooruTag(name = it, type = if (it == "tag_1") 1 else 4) }
        }

        categories.resolve(names(3))
        categories.resolve(names(3))
        categories.resolve(names(5))

        assertEquals(listOf(names(3), listOf("tag_4", "tag_5")), batches.toList())
        assertEquals(TagCategory.Artist, categories.categoryOf("tag_1"))
        assertEquals(TagCategory.Character, categories.categoryOf("tag_5"))
    }

    @Test
    fun `maps tag types to categories`() = runBlocking {
        val categories = categories {
            listOf(
                GelbooruTag("general", type = 0),
                GelbooruTag("artist", type = 1),
                GelbooruTag("copyright", type = 3),
                GelbooruTag("character", type = 4),
                GelbooruTag("meta", type = 5),
                GelbooruTag("deprecated", type = 6),
            )
        }

        categories.resolve(listOf("general", "artist", "copyright", "character", "meta", "deprecated"))

        assertEquals(
            listOf(
                TagCategory.General,
                TagCategory.Artist,
                TagCategory.Copyright,
                TagCategory.Character,
                TagCategory.Meta,
                TagCategory.General,
            ),
            listOf("general", "artist", "copyright", "character", "meta", "deprecated").map(categories::categoryOf),
        )
    }

    @Test
    fun `remembers names the site does not know as general`() = runBlocking {
        val categories = categories()

        categories.resolve(listOf("ghost"))
        categories.resolve(listOf("ghost"))

        assertEquals(1, batches.size)
        assertEquals(TagCategory.General, categories.categoryOf("ghost"))
    }

    @Test
    fun `matches escaped names from the site`() = runBlocking {
        val categories = categories { listOf(GelbooruTag("don&#039;t_stop", type = 3)) }

        categories.resolve(listOf("don't_stop"))

        assertEquals(TagCategory.Copyright, categories.categoryOf("don't_stop"))
    }

    @Test
    fun `falls back to general and retries after a failure`() = runBlocking {
        var failing = true
        val categories = categories {
            if (failing) throw IOException("offline")
            listOf(GelbooruTag("solo", type = 4))
        }

        categories.resolve(listOf("solo"))
        assertEquals(TagCategory.General, categories.categoryOf("solo"))

        failing = false
        categories.resolve(listOf("solo"))
        assertEquals(TagCategory.Character, categories.categoryOf("solo"))
        assertEquals(2, batches.size)
    }

    @Test
    fun `keeps good batches when another one fails`() = runBlocking {
        val categories = categories { batch ->
            if ("tag_1" in batch) throw IOException("offline")
            batch.map { GelbooruTag(name = it, type = 4) }
        }

        categories.resolve(names(150))

        assertEquals(TagCategory.General, categories.categoryOf("tag_1"))
        assertEquals(TagCategory.Character, categories.categoryOf("tag_150"))
    }
}
