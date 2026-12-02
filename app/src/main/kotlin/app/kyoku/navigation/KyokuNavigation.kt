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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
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
import app.kyoku.R
import app.kyoku.favorites.LocalFavoritesBooru
import app.kyoku.favorites.LocalSavedPosts
import app.kyoku.feed.FeedViewModel
import app.kyoku.search.SearchScreen
import app.kyoku.search.SearchSuggestionsViewModel
import app.kyoku.settings.SettingsScreen
import app.kyoku.sitecheck.SiteCheckScreen
import app.kyoku.tag.TagScreen
import app.kyoku.tag.TagViewModel
import app.kyoku.ui.LocalDisplaySettings
import app.kyoku.viewer.LocalMediaSources
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

private const val TRANSITION_MILLIS = 320

private fun sharedAxis(forward: Boolean): ContentTransform {
    val direction = if (forward) 1 else -1
    return (slideInHorizontally(tween(TRANSITION_MILLIS)) { direction * it / 5 } + fadeIn(tween(TRANSITION_MILLIS)))
        .togetherWith(slideOutHorizontally(tween(TRANSITION_MILLIS)) { -direction * it / 5 } + fadeOut(tween(TRANSITION_MILLIS / 2)))
}

@Composable
fun KyokuNavigation(services: KyokuServices) {
    val booruId by services.settings.booruId.collectAsStateWithLifecycle()
    val display by services.settings.display.collectAsStateWithLifecycle()
    val customSources by services.settings.customSources.collectAsStateWithLifecycle()
    val boorus = remember(customSources) { services.boorusWith(customSources) }
    val booru = boorus.firstOrNull { it.id == booruId } ?: boorus.first()
    CompositionLocalProvider(
        LocalDisplaySettings provides display,
        LocalMediaSources provides services.media,
        LocalSavedPosts provides services.savedPosts,
    ) {
        key(booru.id) { BooruNavigation(booru, boorus, services) }
    }
}

@Composable
private fun BooruNavigation(booru: Booru, boorus: List<Booru>, services: KyokuServices) {
    val settings = services.settings
    val favoritesName = stringResource(R.string.local_favorites)
    val favoritesBooru = remember(booru, favoritesName) {
        LocalFavoritesBooru(booru, services.savedPosts.store, favoritesName)
    }
    val feedViewModel = { feedBooru: Booru, query: String ->
        FeedViewModel(
            booru = feedBooru,
            initialQuery = PostQuery(query, ratings = settings.ratings.value),
            ratings = settings.ratings,
            credentials = settings.credentialsFlow(booru.id),
            verifiedSites = settings.verifiedSites,
            blacklist = settings.blacklist,
            sourceId = booru.id,
        )
    }
    val backStack = rememberNavBackStack(SearchRoute())
    val back: () -> Unit = { backStack.removeLastOrNull() }
    val openTag: (Tag) -> Unit = { backStack.add(routeFor(it)) }
    val openQuery: (String) -> Unit = { backStack.add(SearchRoute(it)) }
    val openSettings: () -> Unit = { backStack.add(SettingsRoute) }
    val openFavorites: () -> Unit = { if (FavoritesRoute !in backStack) backStack.add(FavoritesRoute) }
    val openSiteCheck: (String) -> Unit = { url ->
        if (backStack.lastOrNull() !is SiteCheckRoute) backStack.add(SiteCheckRoute(url))
    }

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
                val isRoot = backStack.indexOf(route) == 0
                SearchScreen(
                    viewModel = viewModel { feedViewModel(booru, route.query) },
                    suggestions = viewModel {
                        SearchSuggestionsViewModel(booru, services.history, services.savedSearches, route.query)
                    },
                    onBack = back.takeUnless { isRoot },
                    onOpenTag = openTag,
                    onOpenQuery = openQuery,
                    onOpenSettings = openSettings.takeIf { isRoot },
                    onOpenFavorites = openFavorites.takeIf { isRoot },
                    onOpenSiteCheck = openSiteCheck,
                    booruName = booru.name,
                )
            }
            entry<FavoritesRoute> {
                SearchScreen(
                    viewModel = viewModel { feedViewModel(favoritesBooru, "") },
                    suggestions = viewModel {
                        SearchSuggestionsViewModel(favoritesBooru, services.history, services.savedSearches, "")
                    },
                    onBack = back,
                    onOpenTag = openTag,
                    onOpenQuery = openQuery,
                    onOpenSettings = null,
                    onOpenFavorites = null,
                    onOpenSiteCheck = openSiteCheck,
                    booruName = favoritesBooru.name,
                )
            }
            entry<TagRoute> { route ->
                TagScreen(
                    feedViewModel = viewModel { feedViewModel(booru, route.name) },
                    tagViewModel = viewModel { TagViewModel(booru, route.tag) },
                    onBack = back,
                    onOpenTag = openTag,
                    onOpenQuery = openQuery,
                    onOpenSiteCheck = openSiteCheck,
                )
            }
            entry<SettingsRoute> {
                SettingsScreen(
                    boorus = boorus,
                    settings = settings,
                    probeSource = services::probe,
                    onCheckSource = { url, source -> backStack.add(SiteCheckRoute(url, source)) },
                    onBack = back,
                )
            }
            entry<SiteCheckRoute> { route ->
                SiteCheckScreen(
                    url = route.url,
                    onPassed = { userAgent ->
                        route.url.toHttpUrlOrNull()?.let { services.siteAccess.verify(it, userAgent) }
                        back()
                        route.pendingSource?.let {
                            settings.addSource(it)
                            settings.setBooru(it.id)
                        }
                    },
                    onClose = back,
                )
            }
        },
    )
}
