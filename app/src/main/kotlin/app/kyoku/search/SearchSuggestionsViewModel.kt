package app.kyoku.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.kyoku.booru.Booru
import app.kyoku.store.SavedSearches
import app.kyoku.store.SearchHistory
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

private const val STOP_TIMEOUT_MILLIS = 5_000L

class SearchSuggestionsViewModel(
    private val booru: Booru,
    private val history: SearchHistory,
    private val savedSearches: SavedSearches,
    initialQuery: String = "",
) : ViewModel() {
    private val draft = MutableStateFlow(Draft(initialQuery, edited = false))
    private val submitted = MutableStateFlow(initialQuery.trim())

    @OptIn(ExperimentalCoroutinesApi::class)
    private val bookmark: Flow<Bookmark> = submitted.flatMapLatest { query ->
        savedSearches.isSavedFlow(booru.id, query).map { Bookmark(query, it) }
    }

    val state: StateFlow<SearchSuggestionsState> = combine(
        draft.map { it.token }.suggestedTags(booru),
        history.queries(booru.id),
        savedSearches.queries(booru.id),
        draft.map { it.showsShelves }.distinctUntilChanged(),
        bookmark,
        ::SearchSuggestionsState,
    ).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = SearchSuggestionsState(
            recent = history.queries(booru.id).value,
            saved = savedSearches.queries(booru.id).value,
            bookmark = Bookmark(submitted.value, savedSearches.isSaved(booru.id, submitted.value)),
        ),
    )

    fun onTextChange(text: String) {
        draft.value = Draft(text, edited = true)
    }

    fun onSubmit(query: String) {
        val trimmed = query.trim()
        draft.value = Draft(trimmed, edited = false)
        submitted.value = trimmed
        history.record(booru.id, trimmed)
    }

    fun toggleBookmark() {
        val query = submitted.value
        if (query.isNotBlank()) savedSearches.toggle(booru.id, query)
    }

    fun removeRecent(query: String) = history.remove(booru.id, query)

    fun clearRecent() = history.clear(booru.id)
}
