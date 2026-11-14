package app.kyoku.viewer

import app.kyoku.booru.MediaKind
import app.kyoku.booru.Post
import app.kyoku.booru.Rating

internal fun testPost(
    id: Long = 1,
    media: MediaKind = MediaKind.Image,
    fileExtension: String = "png",
    score: Int = 0,
    favorites: Int? = 0,
) = Post(
    id = id,
    pageUrl = "",
    rating = Rating.General,
    media = media,
    tags = emptyList(),
    score = score,
    upvotes = 0,
    downvotes = 0,
    favorites = favorites,
    width = 1,
    height = 1,
    fileSize = null,
    fileExtension = fileExtension,
    source = null,
    createdAt = null,
    parentId = null,
    hasChildren = false,
    hasNotes = false,
    previewUrl = "preview",
    sampleUrl = "sample",
    originalUrl = "original",
)
