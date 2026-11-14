package app.kyoku.browse

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.kyoku.R
import app.kyoku.ui.theme.Square
import app.kyoku.viewer.PostViewer
import kotlinx.coroutines.launch

@Composable
fun BrowseScreen(viewModel: BrowseViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val gridState = rememberLazyStaggeredGridState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var viewerIndex by rememberSaveable { mutableStateOf<Int?>(null) }

    val search: (String) -> Unit = { query ->
        viewerIndex = null
        viewModel.search(query)
        scope.launch { gridState.scrollToItem(0) }
    }

    val failureMessage = state.error?.let { it.message ?: stringResource(R.string.load_failed) }
    val retryLabel = stringResource(R.string.retry)
    LaunchedEffect(failureMessage) {
        if (failureMessage == null) return@LaunchedEffect
        val result = snackbarHostState.showSnackbar(failureMessage, retryLabel, duration = SnackbarDuration.Indefinite)
        if (result == SnackbarResult.ActionPerformed) viewModel.loadMore()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { SearchHeader(query = state.query, isLoading = state.isLoading, onSearch = search) },
        snackbarHost = { SnackbarHost(snackbarHostState) { Snackbar(it, shape = Square) } },
    ) { padding ->
        PostGrid(
            posts = state.posts,
            gridState = gridState,
            contentPadding = padding,
            onPostClick = { viewerIndex = it },
            onNearEnd = viewModel::loadMore,
        )
        if (state.posts.isEmpty() && !state.isLoading && state.error == null) {
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center,
            ) {
                Text(stringResource(R.string.no_posts), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }

    viewerIndex?.takeIf { it in state.posts.indices }?.let { index ->
        PostViewer(
            posts = state.posts,
            initialIndex = index,
            onNearEnd = viewModel::loadMore,
            onTagClick = search,
            onClose = { lastIndex ->
                viewerIndex = null
                if (gridState.layoutInfo.visibleItemsInfo.none { it.index == lastIndex }) {
                    scope.launch { gridState.scrollToItem(lastIndex) }
                }
            },
        )
    }
}
