package app.kyoku.booru

data class Post(
    val id: Long,
    val rating: Rating,
    val media: MediaKind,
    val tags: List<String>,
    val score: Int,
    val width: Int,
    val height: Int,
    val previewUrl: String,
    val sampleUrl: String,
    val originalUrl: String,
) {
    val aspectRatio: Float
        get() = if (width > 0 && height > 0) width.toFloat() / height else 1f
}

enum class Rating { General, Sensitive, Questionable, Explicit }

enum class MediaKind { Image, Animation, Video }
