package app.kyoku.store

import java.util.concurrent.ConcurrentHashMap

internal class PerBooru<V : Any>(private val hydrate: (String) -> V) {
    private val values = ConcurrentHashMap<String, V>()

    operator fun get(booruId: String): V = values[booruId] ?: values.computeIfAbsent(booruId, hydrate)
}
