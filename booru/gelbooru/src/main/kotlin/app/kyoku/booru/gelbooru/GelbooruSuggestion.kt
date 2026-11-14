package app.kyoku.booru.gelbooru

import app.kyoku.booru.Tag
import app.kyoku.booru.TagCategory
import app.kyoku.booru.TagSuggestion
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class GelbooruSuggestion(
    val value: String,
    val category: String = "",
    @SerialName("post_count") val postCount: Int? = null,
)

internal fun GelbooruSuggestion.toSuggestion() = TagSuggestion(
    tag = Tag(name = value, category = categoryOf(category)),
    postCount = postCount,
)

private fun categoryOf(name: String): TagCategory = when (name) {
    "artist" -> TagCategory.Artist
    "copyright" -> TagCategory.Copyright
    "character" -> TagCategory.Character
    "metadata" -> TagCategory.Meta
    else -> TagCategory.General
}
