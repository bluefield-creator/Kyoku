package app.kyoku.feed

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.kyoku.R
import app.kyoku.booru.Tag
import app.kyoku.http.BotCheckException
import app.kyoku.viewer.PostViewer
import kotlinx.coroutines.launch

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun PostFeed(
    viewModel: FeedViewModel,
    gridState: LazyStaggeredGridState,
    onOpenTag: (Tag) -> Unit,
    onOpenQuery: (String) -> Unit,
    onOpenSiteCheck: (String) -> Unit,
    topBar: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    gridHeader: (@Composable () -> Unit)? = null,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var isViewerOpen by rememberSaveable { mutableStateOf(false) }
    var viewerPage by rememberSaveable { mutableIntStateOf(0) }
    val headerItemCount = if (gridHeader == null) 0 else 1
    val viewedPostId = state.posts.getOrNull(viewerPage)?.id.takeIf { isViewerOpen }

    val closeViewer: () -> Unit = {
        scope.launch {
            val post = state.posts.getOrNull(viewerPage)
            if (post != null && gridState.layoutInfo.visibleItemsInfo.none { it.key == post.id }) {
                gridState.scrollToItem(viewerPage + headerItemCount)
            }
            isViewerOpen = false
        }
    }

    val pagingFailure = state.error?.takeIf { state.posts.isNotEmpty() }
    val siteCheck = pagingFailure as? BotCheckException
    val failureMessage = pagingFailure?.let { it.message ?: stringResource(R.string.load_failed) }
    val actionLabel = stringResource(if (siteCheck != null) R.string.site_check_open else R.string.retry)
    LaunchedEffect(failureMessage) {
        if (failureMessage == null) return@LaunchedEffect
        val result = snackbarHostState.showSnackbar(failureMessage, actionLabel)
        if (result != SnackbarResult.ActionPerformed) return@LaunchedEffect
        if (siteCheck != null) onOpenSiteCheck(siteCheck.url.toString()) else viewModel.loadMore()
    }

    SharedTransitionLayout(modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize()) {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                topBar = topBar,
                snackbarHost = { SnackbarHost(snackbarHostState) },
            ) { padding ->
                PostGrid(
                    state = state,
                    gridState = gridState,
                    contentPadding = PaddingValues(
                        start = 10.dp,
                        end = 10.dp,
                        top = padding.calculateTopPadding(),
                        bottom = padding.calculateBottomPadding() + 16.dp,
                    ),
                    hiddenPostId = viewedPostId,
                    sharedTransitionScope = this@SharedTransitionLayout,
                    onPostClick = { index ->
                        viewerPage = index
                        isViewerOpen = true
                    },
                    onNearEnd = viewModel::loadMore,
                    onRetry = viewModel::loadMore,
                    onOpenSiteCheck = onOpenSiteCheck,
                    header = gridHeader,
                )
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .windowInsetsTopHeight(WindowInsets.statusBars)
                    .background(MaterialTheme.colorScheme.background.copy(alpha = 0.92f)),
            )

            AnimatedVisibility(
                visible = isViewerOpen && state.posts.isNotEmpty(),
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                PostViewer(
                    posts = state.posts,
                    booruId = viewModel.sourceId,
                    social = viewModel.socialController,
                    initialPage = viewerPage,
                    onPageChange = { viewerPage = it },
                    loadNotes = viewModel::notes,
                    onNearEnd = viewModel::loadMore,
                    onOpenTag = onOpenTag,
                    onOpenQuery = onOpenQuery,
                    onClose = closeViewer,
                    sharedTransitionScope = this@SharedTransitionLayout,
                    visibilityScope = this,
                )
            }
        }
    }
}
