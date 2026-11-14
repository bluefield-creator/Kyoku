package app.kyoku.tag

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.kyoku.R
import app.kyoku.booru.Tag
import app.kyoku.feed.FeedViewModel
import app.kyoku.feed.PostFeed
import app.kyoku.ui.SquareIconButton
import app.kyoku.ui.theme.KyokuTheme
import kotlinx.coroutines.launch

@Composable
fun TagScreen(
    feedViewModel: FeedViewModel,
    tagViewModel: TagViewModel,
    onBack: () -> Unit,
    onOpenTag: (Tag) -> Unit,
    onOpenQuery: (String) -> Unit,
) {
    val feed by feedViewModel.state.collectAsStateWithLifecycle()
    val profile by tagViewModel.profile.collectAsStateWithLifecycle()
    val gridState = rememberLazyStaggeredGridState()
    val scope = rememberCoroutineScope()

    PostFeed(
        viewModel = feedViewModel,
        gridState = gridState,
        onOpenTag = onOpenTag,
        onOpenQuery = onOpenQuery,
        topBar = { TagTopBar(isLoading = feed.isLoading, onBack = onBack) },
        gridHeader = {
            TagHeader(
                profile = profile,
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
private fun TagTopBar(isLoading: Boolean, onBack: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(KyokuTheme.gradients.header)
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        SquareIconButton(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back), onBack)
        if (isLoading) {
            LinearProgressIndicator(
                color = MaterialTheme.colorScheme.primary,
                trackColor = Color.Transparent,
                modifier = Modifier
                    .padding(top = 8.dp)
                    .fillMaxWidth()
                    .height(2.dp),
            )
        }
    }
}
