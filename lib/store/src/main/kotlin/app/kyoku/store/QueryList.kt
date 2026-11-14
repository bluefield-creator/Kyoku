package app.kyoku.store

internal data class QueryList(
    val items: List<String> = emptyList(),
    val capacity: Int = Int.MAX_VALUE,
) {
    fun contains(query: String): Boolean = items.any { it.equals(query.trim(), ignoreCase = true) }

    fun push(query: String): QueryList {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return this
        val others = items.filterNot { it.equals(trimmed, ignoreCase = true) }
        return copy(items = (listOf(trimmed) + others).take(capacity))
    }

    fun remove(query: String): QueryList {
        val trimmed = query.trim()
        return copy(items = items.filterNot { it.equals(trimmed, ignoreCase = true) })
    }

    fun toggle(query: String): QueryList = if (contains(query)) remove(query) else push(query)
}
