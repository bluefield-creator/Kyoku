package app.kyoku

import app.kyoku.booru.Booru
import app.kyoku.booru.danbooru.Danbooru
import app.kyoku.favorites.SavedPosts
import app.kyoku.sitecheck.SiteAccess
import app.kyoku.store.CustomSource
import app.kyoku.store.SavedSearches
import app.kyoku.store.SearchHistory
import app.kyoku.store.SettingsStore
import app.kyoku.viewer.MediaSources
import java.util.concurrent.ConcurrentHashMap

class KyokuServices(
    private val builtInBoorus: List<Booru>,
    private val customBooru: (CustomSource) -> Danbooru?,
    val settings: SettingsStore,
    val siteAccess: SiteAccess,
    val history: SearchHistory,
    val savedSearches: SavedSearches,
    val media: MediaSources,
    val savedPosts: SavedPosts,
) {
    private val customBoorus = ConcurrentHashMap<CustomSource, Booru>()

    fun boorusWith(sources: List<CustomSource>): List<Booru> =
        builtInBoorus + sources.mapNotNull { source -> customBoorus[source] ?: customBooru(source)?.also { customBoorus[source] = it } }

    suspend fun probe(source: CustomSource) {
        customBooru(source)?.probe()
    }
}
