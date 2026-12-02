package app.kyoku.viewer

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import app.kyoku.booru.Post
import app.kyoku.store.ImageQuality
import coil3.imageLoader
import coil3.request.CachePolicy
import coil3.request.ImageRequest

private val PrefetchOffsets = listOf(1, 2, -1)
private const val PREFETCH_DECODE_SIZE = 64

@Composable
fun PrefetchNeighbours(posts: List<Post>, page: Int, isPageReady: Boolean, quality: ImageQuality) {
    val context = LocalContext.current
    LaunchedEffect(posts, page, isPageReady, quality) {
        if (!isPageReady) return@LaunchedEffect
        val imageLoader = context.imageLoader
        PrefetchOffsets
            .mapNotNull { posts.getOrNull(page + it) }
            .filterNot { it.isPlayableVideo }
            .forEach { post ->
                imageLoader.enqueue(
                    ImageRequest.Builder(context)
                        .data(post.viewerImageUrl(quality))
                        .memoryCachePolicy(CachePolicy.DISABLED)
                        .size(PREFETCH_DECODE_SIZE)
                        .build(),
                )
            }
    }
}
