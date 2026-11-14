package app.kyoku

import app.kyoku.booru.Booru
import app.kyoku.store.SavedSearches
import app.kyoku.store.SearchHistory
import app.kyoku.store.SettingsStore

class KyokuServices(
    val boorus: List<Booru>,
    val settings: SettingsStore,
    val history: SearchHistory,
    val savedSearches: SavedSearches,
)
