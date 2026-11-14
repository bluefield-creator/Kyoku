package app.kyoku.search

import app.kyoku.booru.TagSuggestion

internal data class Draft(val text: String, val edited: Boolean) {
    val token: String?
        get() = if (edited) editedToken(text)?.name else null

    val showsShelves: Boolean
        get() = !edited || text.isBlank()
}

data class Bookmark(val query: String = "", val isSaved: Boolean = false) {
    val isAvailable: Boolean
        get() = query.isNotBlank()
}

sealed interface SuggestionPanel {
    data object Hidden : SuggestionPanel

    data class Tags(val suggestions: List<TagSuggestion>) : SuggestionPanel

    data class Shelves(val recent: List<String>, val saved: List<String>) : SuggestionPanel
}

data class SearchSuggestionsState(
    val tags: List<TagSuggestion> = emptyList(),
    val recent: List<String> = emptyList(),
    val saved: List<String> = emptyList(),
    val showsShelves: Boolean = true,
    val bookmark: Bookmark = Bookmark(),
) {
    val panel: SuggestionPanel
        get() = when {
            showsShelves && (recent.isNotEmpty() || saved.isNotEmpty()) -> SuggestionPanel.Shelves(recent, saved)
            !showsShelves && tags.isNotEmpty() -> SuggestionPanel.Tags(tags)
            else -> SuggestionPanel.Hidden
        }
}
