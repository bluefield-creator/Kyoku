package app.kyoku.booru

import java.time.Instant

data class Post(
    val id: Long,
    val pageUrl: String,
    val rating: Rating,
    val media: MediaKind,
    val tags: List<Tag>,
    val score: Int,
    val upvotes: Int,
    val downvotes: Int,
    val favorites: Int?,
    val width: Int,
    val height: Int,
    val fileSize: Long?,
    val fileExtension: String,
    val source: String?,
    val createdAt: Instant?,
    val parentId: Long?,
    val hasChildren: Boolean,
    val hasNotes: Boolean,
    val previewUrl: String,
    val sampleUrl: String,
    val originalUrl: String,
) {
    val aspectRatio: Float
        get() = if (width > 0 && height > 0) width.toFloat() / height else 1f

    fun tagsIn(category: TagCategory): List<Tag> = tags.filter { it.category == category }
}

enum class Rating { General, Sensitive, Questionable, Explicit }

enum class MediaKind { Image, Animation, Video }
