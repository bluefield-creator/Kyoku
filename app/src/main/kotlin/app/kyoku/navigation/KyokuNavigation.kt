package app.kyoku.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import app.kyoku.booru.Booru
import app.kyoku.booru.PostQuery
import app.kyoku.booru.Tag
import app.kyoku.feed.FeedViewModel
import app.kyoku.search.SearchScreen
import app.kyoku.tag.TagScreen
import app.kyoku.tag.TagViewModel

@Composable
fun KyokuNavigation(booru: Booru) {
    val backStack = rememberNavBackStack(SearchRoute())
    val back: () -> Unit = { backStack.removeLastOrNull() }
    val openTag: (Tag) -> Unit = { backStack.add(routeFor(it)) }
    val openQuery: (String) -> Unit = { backStack.add(SearchRoute(it)) }

    NavDisplay(
        backStack = backStack,
        onBack = back,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            entry<SearchRoute> { route ->
                SearchScreen(
                    viewModel = viewModel { FeedViewModel(booru, PostQuery(route.query)) },
                    onBack = back.takeIf { backStack.indexOf(route) > 0 },
                    onOpenTag = openTag,
                    onOpenQuery = openQuery,
                )
            }
            entry<TagRoute> { route ->
                TagScreen(
                    feedViewModel = viewModel { FeedViewModel(booru, PostQuery(route.name)) },
                    tagViewModel = viewModel { TagViewModel(booru, route.tag) },
                    onBack = back,
                    onOpenTag = openTag,
                    onOpenQuery = openQuery,
                )
            }
        },
    )
}
