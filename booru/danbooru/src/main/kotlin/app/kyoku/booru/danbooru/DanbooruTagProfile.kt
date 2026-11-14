package app.kyoku.booru.danbooru

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class DanbooruArtist(
    val name: String,
    @SerialName("other_names") val otherNames: List<String> = emptyList(),
)

@Serializable
internal data class DanbooruWikiPage(
    val title: String,
    @SerialName("other_names") val otherNames: List<String> = emptyList(),
)

@Serializable
internal data class DanbooruTag(
    val name: String,
    @SerialName("post_count") val postCount: Int = 0,
)
