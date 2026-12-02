package app.kyoku.search

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalFocusManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.kyoku.booru.Tag
import app.kyoku.feed.FeedViewModel
import app.kyoku.feed.PostFeed
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    viewModel: FeedViewModel,
    suggestions: SearchSuggestionsViewModel,
    onBack: (() -> Unit)?,
    onOpenTag: (Tag) -> Unit,
    onOpenQuery: (String) -> Unit,
    onOpenSettings: (() -> Unit)?,
    onOpenFavorites: (() -> Unit)?,
    onOpenSiteCheck: (String) -> Unit,
    booruName: String,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val suggestionState by suggestions.state.collectAsStateWithLifecycle()
    val field = rememberSearchFieldState(state.query.tags)
    val focusManager = LocalFocusManager.current
    val gridState = rememberLazyStaggeredGridState()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    val scope = rememberCoroutineScope()
    val scrollToTop = {
        scope.launch {
            gridState.scrollToItem(0)
            scrollBehavior.state.heightOffset = 0f
        }
    }
    val search = { query: String ->
        field.replace(query.trim())
        suggestions.onSubmit(query)
        viewModel.search(query)
        scrollToTop()
        focusManager.clearFocus()
    }

    Box(Modifier.fillMaxSize()) {
        PostFeed(
            viewModel = viewModel,
            gridState = gridState,
            onOpenTag = onOpenTag,
            onOpenQuery = onOpenQuery,
            onOpenSiteCheck = onOpenSiteCheck,
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            topBar = {
                SearchHeader(
                    field = field,
                    order = state.query.order,
                    bookmark = suggestionState.bookmark,
                    scrollBehavior = scrollBehavior,
                    onTextChange = { suggestions.onTextChange(it) },
                    onSearch = search,
                    onToggleBookmark = { suggestions.toggleBookmark() },
                    onOrderChange = {
                        viewModel.order(it)
                        scrollToTop()
                    },
                    onBack = onBack,
                    onOpenSettings = onOpenSettings,
                    onOpenFavorites = onOpenFavorites,
                    booruName = booruName,
                )
            },
        )
        SearchSuggestions(field = field, suggestions = suggestions, onSearch = search)
    }
}

@Composable
private fun SearchSuggestions(
    field: SearchFieldState,
    suggestions: SearchSuggestionsViewModel,
    onSearch: (String) -> Unit,
) {
    val state by suggestions.state.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current

    SuggestionsOverlay(
        panel = if (field.isFocused) state.panel else SuggestionPanel.Hidden,
        anchorBottom = { field.anchorBottom },
        onSelectTag = { tag ->
            field.replace(field.text.withEditedTokenReplaced(tag.name))
            suggestions.onTextChange(field.text)
        },
        onSearch = onSearch,
        onRemoveRecent = { suggestions.removeRecent(it) },
        onClearRecent = { suggestions.clearRecent() },
        onDismiss = { focusManager.clearFocus() },
    )
}
