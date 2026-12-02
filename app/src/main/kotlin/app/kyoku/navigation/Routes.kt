package app.kyoku.navigation

import androidx.navigation3.runtime.NavKey
import app.kyoku.booru.Tag
import app.kyoku.booru.TagCategory
import app.kyoku.store.CustomSource
import kotlinx.serialization.Serializable

@Serializable
data class SearchRoute(val query: String = "") : NavKey

@Serializable
data object SettingsRoute : NavKey

@Serializable
data object FavoritesRoute : NavKey

@Serializable
data class SiteCheckRoute(val url: String, val pendingSource: CustomSource? = null) : NavKey

@Serializable
data class TagRoute(val name: String, val category: TagCategory) : NavKey {
    val tag: Tag
        get() = Tag(name, category)
}

fun routeFor(tag: Tag): NavKey = when (tag.category) {
    TagCategory.General, TagCategory.Meta -> SearchRoute(tag.name)
    TagCategory.Artist, TagCategory.Copyright, TagCategory.Character -> TagRoute(tag.name, tag.category)
}
