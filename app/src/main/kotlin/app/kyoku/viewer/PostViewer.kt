package app.kyoku.viewer

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.kyoku.R
import app.kyoku.booru.Post
import app.kyoku.ui.theme.KyokuColors
import app.kyoku.ui.theme.KyokuTheme
import app.kyoku.ui.theme.Square
import coil3.compose.AsyncImage
import coil3.request.ImageRequest

private const val PREFETCH_DISTANCE = 5
private const val OVERLAY_FADE_MILLIS = 150

@Composable
fun PostViewer(
    posts: List<Post>,
    initialIndex: Int,
    onNearEnd: () -> Unit,
    onTagClick: (String) -> Unit,
    onClose: (Int) -> Unit,
) {
    val pagerState = rememberPagerState(initialPage = initialIndex) { posts.size }
    var overlayVisible by rememberSaveable { mutableStateOf(true) }
    val close = { onClose(pagerState.currentPage) }

    BackHandler(onBack = close)
    LaunchedEffect(pagerState.currentPage, posts.size) {
        if (pagerState.currentPage >= posts.size - PREFETCH_DISTANCE) onNearEnd()
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        HorizontalPager(
            state = pagerState,
            beyondViewportPageCount = 1,
            key = { posts[it].id },
            modifier = Modifier.clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) { overlayVisible = !overlayVisible },
        ) { page ->
            PostImage(posts[page])
        }
        AnimatedVisibility(
            visible = overlayVisible,
            enter = fadeIn(tween(OVERLAY_FADE_MILLIS)),
            exit = fadeOut(tween(OVERLAY_FADE_MILLIS)),
        ) {
            PostOverlay(post = posts[pagerState.currentPage], onTagClick = onTagClick, onClose = close)
        }
    }
}

@Composable
private fun PostImage(post: Post) {
    AsyncImage(
        model = ImageRequest.Builder(LocalContext.current)
            .data(post.sampleUrl)
            .placeholderMemoryCacheKey(post.previewUrl)
            .build(),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        modifier = Modifier.fillMaxSize(),
    )
}

@Composable
private fun PostOverlay(post: Post, onTagClick: (String) -> Unit, onClose: () -> Unit) {
    Box(Modifier.fillMaxSize()) {
        FilledIconButton(
            onClick = onClose,
            shape = Square,
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = KyokuColors.Abyss.copy(alpha = 0.6f),
                contentColor = KyokuColors.Mist,
            ),
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(12.dp),
        ) {
            Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.close))
        }
        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(KyokuTheme.gradients.scrim)
                .navigationBarsPadding()
                .padding(top = 48.dp, bottom = 12.dp),
        ) {
            PostDetails(post, Modifier.padding(horizontal = 12.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(horizontal = 12.dp),
                modifier = Modifier.padding(top = 10.dp),
            ) {
                items(post.tags) { tag -> TagChip(tag, onClick = { onTagClick(tag) }) }
            }
        }
    }
}

@Composable
private fun PostDetails(post: Post, modifier: Modifier = Modifier) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = modifier) {
        val style = MaterialTheme.typography.labelLarge
        Text(post.rating.name, style = style.copy(brush = KyokuTheme.gradients.accent))
        Text(stringResource(R.string.score, post.score), style = style, color = KyokuColors.Mist)
        Text("${post.width} × ${post.height}", style = style, color = KyokuColors.Steel)
    }
}

@Composable
private fun TagChip(tag: String, onClick: () -> Unit) {
    Text(
        text = tag.replace('_', ' '),
        style = MaterialTheme.typography.labelMedium,
        color = KyokuColors.Mist,
        modifier = Modifier
            .background(KyokuColors.Harbor.copy(alpha = 0.85f))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
    )
}
