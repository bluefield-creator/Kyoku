package app.kyoku.viewer

import app.kyoku.booru.MediaKind
import app.kyoku.booru.Post

private val PlayableVideoExtensions = setOf("mp4", "webm")

val Post.isPlayableVideo: Boolean
    get() = media == MediaKind.Video && fileExtension.lowercase() in PlayableVideoExtensions

val Post.viewerImageUrl: String
    get() = if (media == MediaKind.Animation) originalUrl else sampleUrl
