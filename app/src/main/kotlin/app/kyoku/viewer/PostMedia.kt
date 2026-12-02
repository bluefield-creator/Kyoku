package app.kyoku.viewer

import app.kyoku.booru.MediaKind
import app.kyoku.booru.Post
import app.kyoku.store.ImageQuality
import app.kyoku.store.ThumbnailQuality

private val PlayableVideoExtensions = setOf("mp4", "webm")

val Post.isPlayableVideo: Boolean
    get() = media == MediaKind.Video && fileExtension.lowercase() in PlayableVideoExtensions

fun Post.thumbnailUrl(quality: ThumbnailQuality): String =
    if (quality == ThumbnailQuality.High && media != MediaKind.Animation) sampleUrl else previewUrl

fun Post.viewerImageUrl(quality: ImageQuality): String = when {
    media == MediaKind.Animation -> originalUrl
    media == MediaKind.Image && quality == ImageQuality.Original -> originalUrl
    else -> sampleUrl
}
