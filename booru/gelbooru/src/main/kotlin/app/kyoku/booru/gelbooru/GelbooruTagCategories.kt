package app.kyoku.booru.gelbooru

import app.kyoku.booru.TagCategory
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap

internal const val TAG_BATCH_SIZE = 100

internal class GelbooruTagCategories(private val fetch: suspend (List<String>) -> List<GelbooruTag>) {
    private val known = ConcurrentHashMap<String, TagCategory>()

    fun categoryOf(name: String): TagCategory = known[name] ?: TagCategory.General

    suspend fun resolve(names: Collection<String>) {
        val unknown = names.filterNot(known::containsKey)
        if (unknown.isEmpty()) return
        coroutineScope {
            unknown.chunked(TAG_BATCH_SIZE).forEach { batch -> launch { load(batch) } }
        }
    }

    private suspend fun load(batch: List<String>) {
        val tags = try {
            fetch(batch)
        } catch (_: IOException) {
            return
        }
        tags.forEach { known[it.name.unescapeHtml()] = it.category }
        batch.forEach { known.putIfAbsent(it, TagCategory.General) }
    }
}
