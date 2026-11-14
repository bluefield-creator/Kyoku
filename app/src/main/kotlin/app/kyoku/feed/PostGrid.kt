package app.kyoku.feed

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridState
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.kyoku.R
import app.kyoku.booru.MediaKind
import app.kyoku.booru.Post
import app.kyoku.ui.theme.KyokuTheme
import coil3.compose.AsyncImage
import coil3.request.ImageRequest

private const val PREFETCH_DISTANCE = 24
private const val MIN_ASPECT_RATIO = 0.5f
private const val MAX_ASPECT_RATIO = 2f
private const val HEADER_KEY = "header"

@Composable
fun PostGrid(
    posts: List<Post>,
    gridState: LazyStaggeredGridState,
    contentPadding: PaddingValues,
    onPostClick: (Int) -> Unit,
    onNearEnd: () -> Unit,
    modifier: Modifier = Modifier,
    header: (@Composable () -> Unit)? = null,
) {
    val nearEnd by remember(gridState) {
        derivedStateOf {
            val layout = gridState.layoutInfo
            val lastVisible = layout.visibleItemsInfo.lastOrNull()?.index ?: 0
            lastVisible >= layout.totalItemsCount - PREFETCH_DISTANCE
        }
    }
    LaunchedEffect(nearEnd, posts.size) {
        if (nearEnd) onNearEnd()
    }

    LazyVerticalStaggeredGrid(
        columns = StaggeredGridCells.Adaptive(132.dp),
        state = gridState,
        contentPadding = contentPadding,
        verticalItemSpacing = 3.dp,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        modifier = modifier.fillMaxSize(),
    ) {
        if (header != null) {
            item(key = HEADER_KEY, contentType = HEADER_KEY, span = StaggeredGridItemSpan.FullLine) { header() }
        }
        itemsIndexed(posts, key = { _, post -> post.id }, contentType = { _, _ -> Post::class }) { index, post ->
            PostThumbnail(post, Modifier.clickable { onPostClick(index) })
        }
    }
}

@Composable
private fun PostThumbnail(post: Post, modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .aspectRatio(post.aspectRatio.coerceIn(MIN_ASPECT_RATIO, MAX_ASPECT_RATIO))
            .background(MaterialTheme.colorScheme.surfaceContainer),
    ) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(post.previewUrl)
                .memoryCacheKey(post.previewUrl)
                .build(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        if (post.media == MediaKind.Video) {
            Icon(
                imageVector = Icons.Filled.PlayArrow,
                contentDescription = stringResource(R.string.video),
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .background(KyokuTheme.gradients.accent)
                    .padding(2.dp)
                    .size(16.dp),
            )
        }
    }
}
