package app.kyoku.search

import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.kyoku.booru.Tag
import app.kyoku.feed.FeedViewModel
import app.kyoku.feed.PostFeed
import kotlinx.coroutines.launch

@Composable
fun SearchScreen(
    viewModel: FeedViewModel,
    onBack: (() -> Unit)?,
    onOpenTag: (Tag) -> Unit,
    onOpenQuery: (String) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val gridState = rememberLazyStaggeredGridState()
    val scope = rememberCoroutineScope()
    val scrollToTop = { scope.launch { gridState.scrollToItem(0) } }

    PostFeed(
        viewModel = viewModel,
        gridState = gridState,
        onOpenTag = onOpenTag,
        onOpenQuery = onOpenQuery,
        topBar = {
            SearchHeader(
                query = state.query.tags,
                order = state.query.order,
                isLoading = state.isLoading,
                onSearch = {
                    viewModel.search(it)
                    scrollToTop()
                },
                onOrderChange = {
                    viewModel.order(it)
                    scrollToTop()
                },
                onBack = onBack,
            )
        },
    )
}
