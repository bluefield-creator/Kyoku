package app.kyoku.booru.gelbooru

import app.kyoku.booru.MediaKind
import app.kyoku.booru.Post
import app.kyoku.booru.Rating
import app.kyoku.booru.Tag
import app.kyoku.booru.TagCategory
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import okhttp3.HttpUrl
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Serializable
internal data class GelbooruPostPage(
    @SerialName("post")
    @Serializable(with = GelbooruPostListSerializer::class)
    val posts: List<GelbooruPost> = emptyList(),
)

@Serializable
internal data class GelbooruPost(
    val id: Long,
    val rating: String? = null,
    val score: Int = 0,
    val tags: String = "",
    val width: Int = 0,
    val height: Int = 0,
    val source: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("parent_id") val parentId: Long? = null,
    @SerialName("has_children") val hasChildren: Boolean = false,
    @SerialName("file_url") val fileUrl: String? = null,
    @SerialName("preview_url") val previewUrl: String? = null,
    @SerialName("sample_url") val sampleUrl: String? = null,
) {
    val tagNames: List<String> by lazy(LazyThreadSafetyMode.NONE) {
        tags.split(' ').filter(String::isNotEmpty).map(String::unescapeHtml)
    }
}

internal object GelbooruPostListSerializer : SingleOrListSerializer<GelbooruPost>(GelbooruPost.serializer())

internal fun GelbooruPost.toPost(siteUrl: HttpUrl, categoryOf: (String) -> TagCategory): Post? {
    val originalUrl = fileUrl?.takeIf(String::isNotBlank) ?: return null
    val thumbnailUrl = previewUrl?.takeIf(String::isNotBlank) ?: return null
    val extension = originalUrl.substringAfterLast('.').lowercase()
    val media = mediaKindOf(extension)
    val resizedUrl = sampleUrl?.takeIf(String::isNotBlank)
        ?: if (media == MediaKind.Video) thumbnailUrl else originalUrl
    return Post(
        id = id,
        pageUrl = siteUrl.newBuilder()
            .addPathSegment("index.php")
            .addQueryParameter("page", "post")
            .addQueryParameter("s", "view")
            .addQueryParameter("id", id.toString())
            .build()
            .toString(),
        rating = ratingOf(rating),
        media = media,
        tags = tagNames.map { Tag(it, categoryOf(it)) },
        score = score,
        upvotes = 0,
        downvotes = 0,
        favorites = null,
        width = width,
        height = height,
        fileSize = null,
        fileExtension = extension,
        source = source?.takeIf(String::isNotBlank),
        createdAt = createdAt?.let(::instantOf),
        parentId = parentId?.takeIf { it > 0 },
        hasChildren = hasChildren,
        hasNotes = false,
        previewUrl = thumbnailUrl,
        sampleUrl = resizedUrl,
        originalUrl = originalUrl,
    )
}

private val createdAtFormat = DateTimeFormatter.ofPattern("EEE MMM d HH:mm:ss Z yyyy", Locale.ENGLISH)

private fun instantOf(text: String) =
    runCatching { OffsetDateTime.parse(text, createdAtFormat).toInstant() }.getOrNull()

private fun mediaKindOf(extension: String): MediaKind = when (extension) {
    "mp4", "webm" -> MediaKind.Video
    "gif" -> MediaKind.Animation
    else -> MediaKind.Image
}

private fun ratingOf(code: String?): Rating = when (code) {
    "general", "safe" -> Rating.General
    "sensitive" -> Rating.Sensitive
    "questionable" -> Rating.Questionable
    else -> Rating.Explicit
}
