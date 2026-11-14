package app.kyoku.booru.danbooru

import app.kyoku.booru.MediaKind
import app.kyoku.booru.Post
import app.kyoku.booru.Rating
import app.kyoku.booru.Tag
import app.kyoku.booru.TagCategory
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import okhttp3.HttpUrl
import java.time.OffsetDateTime

@Serializable
internal data class DanbooruPost(
    val id: Long,
    val rating: String? = null,
    val score: Int = 0,
    @SerialName("up_score") val upScore: Int = 0,
    @SerialName("down_score") val downScore: Int = 0,
    @SerialName("fav_count") val favoriteCount: Int = 0,
    @SerialName("tag_string_artist") val artistTags: String = "",
    @SerialName("tag_string_copyright") val copyrightTags: String = "",
    @SerialName("tag_string_character") val characterTags: String = "",
    @SerialName("tag_string_general") val generalTags: String = "",
    @SerialName("tag_string_meta") val metaTags: String = "",
    @SerialName("file_ext") val fileExtension: String = "",
    @SerialName("file_size") val fileSize: Long = 0,
    @SerialName("image_width") val width: Int = 0,
    @SerialName("image_height") val height: Int = 0,
    val source: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("parent_id") val parentId: Long? = null,
    @SerialName("has_active_children") val hasActiveChildren: Boolean = false,
    @SerialName("last_noted_at") val lastNotedAt: String? = null,
    @SerialName("file_url") val fileUrl: String? = null,
    @SerialName("large_file_url") val largeFileUrl: String? = null,
    @SerialName("preview_file_url") val previewFileUrl: String? = null,
    @SerialName("media_asset") val mediaAsset: DanbooruMediaAsset? = null,
)

@Serializable
internal data class DanbooruMediaAsset(val variants: List<DanbooruVariant> = emptyList())

@Serializable
internal data class DanbooruVariant(val type: String, val url: String)

internal fun DanbooruPost.toPost(siteUrl: HttpUrl): Post? {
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
        pageUrl = siteUrl.newBuilder().addPathSegments("posts/$id").build().toString(),
        rating = ratingOf(rating),
        media = media,
        tags = categorizedTags(),
        score = score,
        upvotes = upScore,
        downvotes = -downScore,
        favorites = favoriteCount,
        width = width,
        height = height,
        fileSize = fileSize,
        fileExtension = fileExtension,
        source = source?.takeIf(String::isNotBlank),
        createdAt = createdAt?.let { OffsetDateTime.parse(it).toInstant() },
        parentId = parentId,
        hasChildren = hasActiveChildren,
        hasNotes = lastNotedAt != null,
        previewUrl = previewUrl,
        sampleUrl = sampleUrl,
        originalUrl = originalUrl,
    )
}

private fun DanbooruPost.categorizedTags(): List<Tag> = listOf(
    TagCategory.Artist to artistTags,
    TagCategory.Copyright to copyrightTags,
    TagCategory.Character to characterTags,
    TagCategory.General to generalTags,
    TagCategory.Meta to metaTags,
).flatMap { (category, names) ->
    names.split(' ').filter(String::isNotEmpty).map { Tag(it, category) }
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
