package app.kyoku.feed

import android.icu.text.CompactDecimalFormat
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.kyoku.R
import app.kyoku.booru.MediaKind
import app.kyoku.booru.Post
import app.kyoku.store.GridDensity
import app.kyoku.ui.LocalDisplaySettings
import app.kyoku.viewer.thumbnailUrl
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import java.util.Locale

private const val PREFETCH_DISTANCE = 24
private const val MIN_ASPECT_RATIO = 0.5f
private const val MAX_ASPECT_RATIO = 2f
private const val HEADER_KEY = "header"
private const val FOOTER_KEY = "footer"
private val BadgeBackground = Color.Black.copy(alpha = 0.55f)

private val GridDensity.minCellWidth: Dp
    get() = when (this) {
        GridDensity.Compact -> 112.dp
        GridDensity.Comfortable -> 160.dp
        GridDensity.Large -> 240.dp
    }

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun PostGrid(
    state: FeedState,
    gridState: LazyStaggeredGridState,
    contentPadding: PaddingValues,
    hiddenPostId: Long?,
    sharedTransitionScope: SharedTransitionScope,
    onPostClick: (Int) -> Unit,
    onNearEnd: () -> Unit,
    onRetry: () -> Unit,
    onOpenSiteCheck: (String) -> Unit,
    modifier: Modifier = Modifier,
    header: (@Composable () -> Unit)? = null,
) {
    val posts = state.posts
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

    val display = LocalDisplaySettings.current

    LazyVerticalStaggeredGrid(
        columns = StaggeredGridCells.Adaptive(display.gridDensity.minCellWidth),
        state = gridState,
        contentPadding = contentPadding,
        verticalItemSpacing = 8.dp,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.fillMaxSize(),
    ) {
        if (header != null) {
            item(key = HEADER_KEY, contentType = HEADER_KEY, span = StaggeredGridItemSpan.FullLine) { header() }
        }
        itemsIndexed(posts, key = { _, post -> post.id }, contentType = { _, _ -> Post::class }) { index, post ->
            PostThumbnail(
                post = post,
                imageUrl = post.thumbnailUrl(display.thumbnailQuality),
                isHidden = post.id == hiddenPostId,
                sharedTransitionScope = sharedTransitionScope,
                onClick = { onPostClick(index) },
                modifier = Modifier.animateItem(),
            )
        }
        item(key = FOOTER_KEY, contentType = FOOTER_KEY, span = StaggeredGridItemSpan.FullLine) {
            FeedFooter(state = state, onRetry = onRetry, onOpenSiteCheck = onOpenSiteCheck)
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun PostThumbnail(
    post: Post,
    imageUrl: String,
    isHidden: Boolean,
    sharedTransitionScope: SharedTransitionScope,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    with(sharedTransitionScope) {
        Box(
            modifier
                .fillMaxWidth()
                .aspectRatio(post.aspectRatio.coerceIn(MIN_ASPECT_RATIO, MAX_ASPECT_RATIO))
                .sharedElementWithCallerManagedVisibility(
                    sharedContentState = rememberSharedContentState(PostImageKey(post.id)),
                    visible = !isHidden,
                )
                .clip(MaterialTheme.shapes.medium)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .clickable(onClick = onClick),
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(imageUrl)
                    .memoryCacheKey(imageUrl)
                    .build(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            ScoreChip(
                score = post.score,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(6.dp),
            )
            MediaBadge(
                media = post.media,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp),
            )
        }
    }
}

@Composable
private fun ScoreChip(score: Int, modifier: Modifier = Modifier) {
    val format = remember { CompactDecimalFormat.getInstance(Locale.getDefault(), CompactDecimalFormat.CompactStyle.SHORT) }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        modifier = modifier
            .background(BadgeBackground, CircleShape)
            .padding(start = 4.dp, end = 7.dp, top = 2.dp, bottom = 2.dp),
    ) {
        Icon(
            imageVector = if (score < 0) Icons.Rounded.ArrowDownward else Icons.Rounded.ArrowUpward,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(12.dp),
        )
        Text(format.format(score), style = MaterialTheme.typography.labelSmall, color = Color.White)
    }
}

@Composable
private fun MediaBadge(media: MediaKind, modifier: Modifier = Modifier) {
    when (media) {
        MediaKind.Image -> Unit
        MediaKind.Video -> Icon(
            imageVector = Icons.Rounded.PlayArrow,
            contentDescription = stringResource(R.string.video),
            tint = Color.White,
            modifier = modifier
                .background(BadgeBackground, CircleShape)
                .padding(3.dp)
                .size(14.dp),
        )
        MediaKind.Animation -> Text(
            text = stringResource(R.string.gif),
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            modifier = modifier
                .background(BadgeBackground, CircleShape)
                .padding(horizontal = 7.dp, vertical = 2.dp),
        )
    }
}
