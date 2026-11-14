package app.kyoku.navigation

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import app.kyoku.KyokuServices
import app.kyoku.booru.Booru
import app.kyoku.booru.PostQuery
import app.kyoku.booru.Tag
import app.kyoku.feed.FeedViewModel
import app.kyoku.search.SearchScreen
import app.kyoku.search.SearchSuggestionsViewModel
import app.kyoku.settings.SettingsScreen
import app.kyoku.tag.TagScreen
import app.kyoku.tag.TagViewModel

private const val TRANSITION_MILLIS = 320

private fun sharedAxis(forward: Boolean): ContentTransform {
    val direction = if (forward) 1 else -1
    return (slideInHorizontally(tween(TRANSITION_MILLIS)) { direction * it / 5 } + fadeIn(tween(TRANSITION_MILLIS)))
        .togetherWith(slideOutHorizontally(tween(TRANSITION_MILLIS)) { -direction * it / 5 } + fadeOut(tween(TRANSITION_MILLIS / 2)))
}

@Composable
fun KyokuNavigation(services: KyokuServices) {
    val booruId by services.settings.booruId.collectAsStateWithLifecycle()
    val booru = services.boorus.firstOrNull { it.id == booruId } ?: services.boorus.first()
    key(booru.id) { BooruNavigation(booru, services) }
}

@Composable
private fun BooruNavigation(booru: Booru, services: KyokuServices) {
    val settings = services.settings
    val feedViewModel = { query: String ->
        FeedViewModel(
            booru = booru,
            initialQuery = PostQuery(query, ratings = settings.ratings.value),
            ratings = settings.ratings,
            credentials = settings.credentialsFlow(booru.id),
        )
    }
    val backStack = rememberNavBackStack(SearchRoute())
    val back: () -> Unit = { backStack.removeLastOrNull() }
    val openTag: (Tag) -> Unit = { backStack.add(routeFor(it)) }
    val openQuery: (String) -> Unit = { backStack.add(SearchRoute(it)) }
    val openSettings: () -> Unit = { backStack.add(SettingsRoute) }

    NavDisplay(
        backStack = backStack,
        onBack = back,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        transitionSpec = { sharedAxis(forward = true) },
        popTransitionSpec = { sharedAxis(forward = false) },
        predictivePopTransitionSpec = {
            fadeIn(tween(TRANSITION_MILLIS)) togetherWith scaleOut(targetScale = 0.9f) + fadeOut()
        },
        entryProvider = entryProvider {
            entry<SearchRoute> { route ->
                SearchScreen(
                    viewModel = viewModel { feedViewModel(route.query) },
                    suggestions = viewModel {
                        SearchSuggestionsViewModel(booru, services.history, services.savedSearches, route.query)
                    },
                    onBack = back.takeIf { backStack.indexOf(route) > 0 },
                    onOpenTag = openTag,
                    onOpenQuery = openQuery,
                    onOpenSettings = openSettings.takeIf { backStack.indexOf(route) == 0 },
                    booruName = booru.name,
                )
            }
            entry<TagRoute> { route ->
                TagScreen(
                    feedViewModel = viewModel { feedViewModel(route.name) },
                    tagViewModel = viewModel { TagViewModel(booru, route.tag) },
                    onBack = back,
                    onOpenTag = openTag,
                    onOpenQuery = openQuery,
                )
            }
            entry<SettingsRoute> {
                SettingsScreen(boorus = services.boorus, settings = settings, onBack = back)
            }
        },
    )
}
