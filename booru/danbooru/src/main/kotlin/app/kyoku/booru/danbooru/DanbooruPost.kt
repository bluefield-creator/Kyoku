package app.kyoku.booru.danbooru

import app.kyoku.booru.MediaKind
import app.kyoku.booru.Post
import app.kyoku.booru.Rating
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class DanbooruPost(
    val id: Long,
    val rating: String? = null,
    val score: Int = 0,
    @SerialName("tag_string") val tagString: String = "",
    @SerialName("file_ext") val fileExtension: String = "",
    @SerialName("image_width") val width: Int = 0,
    @SerialName("image_height") val height: Int = 0,
    @SerialName("file_url") val fileUrl: String? = null,
    @SerialName("large_file_url") val largeFileUrl: String? = null,
    @SerialName("preview_file_url") val previewFileUrl: String? = null,
    @SerialName("media_asset") val mediaAsset: DanbooruMediaAsset? = null,
)

@Serializable
internal data class DanbooruMediaAsset(val variants: List<DanbooruVariant> = emptyList())

@Serializable
internal data class DanbooruVariant(val type: String, val url: String)

internal fun DanbooruPost.toPost(): Post? {
    val originalUrl = fileUrl ?: return null
    val variantUrls = mediaAsset?.variants.orEmpty().associate { it.type to it.url }
    val previewUrl = variantUrls["360x360"] ?: previewFileUrl ?: return null
    val media = mediaKindOf(fileExtension)
    val sampleUrl = when (media) {
        MediaKind.Video -> variantUrls["720x720"] ?: previewUrl
        else -> largeFileUrl ?: originalUrl
    }
    return Post(
        id = id,
        rating = ratingOf(rating),
        media = media,
        tags = tagString.split(' ').filter(String::isNotEmpty),
        score = score,
        width = width,
        height = height,
        previewUrl = previewUrl,
        sampleUrl = sampleUrl,
        originalUrl = originalUrl,
    )
}

private fun mediaKindOf(extension: String): MediaKind = when (extension) {
    "mp4", "webm", "zip" -> MediaKind.Video
    "gif" -> MediaKind.Animation
    else -> MediaKind.Image
}

private fun ratingOf(code: String?): Rating = when (code) {
    "g" -> Rating.General
    "s" -> Rating.Sensitive
    "q" -> Rating.Questionable
    else -> Rating.Explicit
}
