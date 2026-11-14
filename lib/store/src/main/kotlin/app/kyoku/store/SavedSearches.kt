package app.kyoku.store

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

class SavedSearches internal constructor(preferences: SharedPreferences) {
    constructor(context: Context) : this(context.storePreferences())

    private val lists = QueryListStore(preferences, StoreKeys::saved, Int.MAX_VALUE)

    fun queries(booruId: String): StateFlow<List<String>> = lists.queries(booruId)

    fun isSaved(booruId: String, query: String): Boolean = QueryList(queries(booruId).value).contains(query)

    fun isSavedFlow(booruId: String, query: String): Flow<Boolean> =
        queries(booruId).map { QueryList(it).contains(query) }.distinctUntilChanged()

    fun toggle(booruId: String, query: String) = lists.edit(booruId) { it.toggle(query) }

    fun remove(booruId: String, query: String) = lists.edit(booruId) { it.remove(query) }
}
