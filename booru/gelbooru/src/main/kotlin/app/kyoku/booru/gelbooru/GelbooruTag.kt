package app.kyoku.booru.gelbooru

import app.kyoku.booru.TagCategory
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class GelbooruTagPage(
    @SerialName("tag")
    @Serializable(with = GelbooruTagListSerializer::class)
    val tags: List<GelbooruTag> = emptyList(),
)

@Serializable
internal data class GelbooruTag(
    val name: String,
    val count: Int = 0,
    val type: Int = 0,
) {
    val category: TagCategory
        get() = when (type) {
            1 -> TagCategory.Artist
            3 -> TagCategory.Copyright
            4 -> TagCategory.Character
            5 -> TagCategory.Meta
            else -> TagCategory.General
        }
}

internal object GelbooruTagListSerializer : SingleOrListSerializer<GelbooruTag>(GelbooruTag.serializer())
