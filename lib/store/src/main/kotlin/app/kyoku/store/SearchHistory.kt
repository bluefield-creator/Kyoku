package app.kyoku.store

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.StateFlow

class SearchHistory internal constructor(preferences: SharedPreferences) {
    constructor(context: Context) : this(context.storePreferences())

    private val lists = QueryListStore(preferences, StoreKeys::history, CAPACITY)

    fun queries(booruId: String): StateFlow<List<String>> = lists.queries(booruId)

    fun record(booruId: String, query: String) = lists.edit(booruId) { it.push(query) }

    fun remove(booruId: String, query: String) = lists.edit(booruId) { it.remove(query) }

    fun clear(booruId: String) = lists.edit(booruId) { it.copy(items = emptyList()) }

    companion object {
        const val CAPACITY = 30
    }
}
