package app.kyoku.booru.danbooru

import app.kyoku.booru.Tag
import app.kyoku.booru.TagCategory
import app.kyoku.booru.TagSuggestion
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer

private const val SUGGESTION_LIMIT = 10

@Serializable
internal data class DanbooruSuggestion(
    val value: String,
    val category: Int = 0,
    @SerialName("post_count") val postCount: Int? = null,
)

internal suspend fun DanbooruApi.suggestTags(prefix: String): List<TagSuggestion> {
    val query = prefix.trim()
    if (query.isEmpty()) return emptyList()
    return get(
        path = "autocomplete.json",
        deserializer = ListSerializer(DanbooruSuggestion.serializer()),
        "search[query]" to query,
        "search[type]" to "tag",
        "limit" to SUGGESTION_LIMIT.toString(),
    ).map { TagSuggestion(Tag(it.value, categoryOf(it.category)), it.postCount) }
}

private fun categoryOf(code: Int): TagCategory = when (code) {
    1 -> TagCategory.Artist
    3 -> TagCategory.Copyright
    4 -> TagCategory.Character
    5 -> TagCategory.Meta
    else -> TagCategory.General
}
