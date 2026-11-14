package app.kyoku.search

import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.kyoku.booru.Tag
import app.kyoku.feed.FeedViewModel
import app.kyoku.feed.PostFeed
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    viewModel: FeedViewModel,
    onBack: (() -> Unit)?,
    onOpenTag: (Tag) -> Unit,
    onOpenQuery: (String) -> Unit,
    onOpenSettings: (() -> Unit)?,
    booruName: String,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val gridState = rememberLazyStaggeredGridState()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    val scope = rememberCoroutineScope()
    val scrollToTop = {
        scope.launch {
            gridState.scrollToItem(0)
            scrollBehavior.state.heightOffset = 0f
        }
    }

    PostFeed(
        viewModel = viewModel,
        gridState = gridState,
        onOpenTag = onOpenTag,
        onOpenQuery = onOpenQuery,
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            SearchHeader(
                query = state.query.tags,
                order = state.query.order,
                scrollBehavior = scrollBehavior,
                onSearch = {
                    viewModel.search(it)
                    scrollToTop()
                },
                onOrderChange = {
                    viewModel.order(it)
                    scrollToTop()
                },
                onBack = onBack,
                onOpenSettings = onOpenSettings,
                booruName = booruName,
            )
        },
    )
}
