package app.kyoku.booru.danbooru

import app.kyoku.booru.MediaKind
import app.kyoku.booru.Post
import app.kyoku.booru.Rating

internal fun testPost(id: Long = 1) = Post(
    id = id,
    pageUrl = "",
    rating = Rating.General,
    media = MediaKind.Image,
    tags = emptyList(),
    score = 0,
    upvotes = 0,
    downvotes = 0,
    favorites = 0,
    width = 1,
    height = 1,
    fileSize = 0,
    fileExtension = "png",
    source = null,
    createdAt = null,
    parentId = null,
    hasChildren = false,
    hasNotes = false,
    previewUrl = "",
    sampleUrl = "",
    originalUrl = "",
)
