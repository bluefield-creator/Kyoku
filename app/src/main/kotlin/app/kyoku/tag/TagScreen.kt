package app.kyoku.tag

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.kyoku.R
import app.kyoku.booru.Tag
import app.kyoku.feed.FeedViewModel
import app.kyoku.feed.PostFeed
import kotlinx.coroutines.launch

@Composable
fun TagScreen(
    feedViewModel: FeedViewModel,
    tagViewModel: TagViewModel,
    onBack: () -> Unit,
    onOpenTag: (Tag) -> Unit,
    onOpenQuery: (String) -> Unit,
    onOpenSiteCheck: (String) -> Unit,
) {
    val feed by feedViewModel.state.collectAsStateWithLifecycle()
    val profile by tagViewModel.profile.collectAsStateWithLifecycle()
    val gridState = rememberLazyStaggeredGridState()
    val scope = rememberCoroutineScope()
    val heroScrolledAway by remember { derivedStateOf { gridState.firstVisibleItemIndex > 0 } }

    PostFeed(
        viewModel = feedViewModel,
        gridState = gridState,
        onOpenTag = onOpenTag,
        onOpenQuery = onOpenQuery,
        onOpenSiteCheck = onOpenSiteCheck,
        topBar = { TagTopBar(title = profile.tag.displayName, showTitle = heroScrolledAway, onBack = onBack) },
        gridHeader = {
            TagHeader(
                profile = profile,
                backdropUrl = feed.posts.firstOrNull()?.previewUrl,
                order = feed.query.order,
                onOrderChange = {
                    feedViewModel.order(it)
                    scope.launch { gridState.scrollToItem(0) }
                },
            )
        },
    )
}

@Composable
private fun TagTopBar(title: String, showTitle: Boolean, onBack: () -> Unit) {
    val background by animateColorAsState(
        if (showTitle) MaterialTheme.colorScheme.background.copy(alpha = 0.96f) else Color.Transparent,
    )
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .background(background)
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        FilledTonalIconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.back))
        }
        AnimatedVisibility(showTitle, enter = fadeIn(), exit = fadeOut()) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
