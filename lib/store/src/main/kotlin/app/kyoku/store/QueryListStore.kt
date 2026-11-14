package app.kyoku.store

import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

internal class QueryListStore(
    private val preferences: SharedPreferences,
    private val keyFor: (String) -> String,
    private val capacity: Int,
) {
    private val states = PerBooru { booruId ->
        MutableStateFlow(StringListCodec.decode(preferences.getString(keyFor(booruId), null)))
    }

    fun queries(booruId: String): StateFlow<List<String>> = states[booruId]

    fun edit(booruId: String, change: (QueryList) -> QueryList) {
        val state = states[booruId]
        synchronized(state) {
            val current = state.value
            val next = change(QueryList(current, capacity)).items
            if (next == current) return
            state.value = next
            preferences.edit().putString(keyFor(booruId), StringListCodec.encode(next)).apply()
        }
    }
}
