package app.kyoku.search

import app.kyoku.booru.Booru
import app.kyoku.booru.TagSuggestion
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.mapLatest
import java.io.IOException

internal const val SUGGESTION_DEBOUNCE_MILLIS = 200L
internal const val MAX_SUGGESTIONS = 8

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
internal fun Flow<String?>.suggestedTags(booru: Booru): Flow<List<TagSuggestion>> =
    distinctUntilChanged()
        .debounce { prefix -> if (prefix == null) 0L else SUGGESTION_DEBOUNCE_MILLIS }
        .mapLatest { prefix -> prefix?.let { booru.suggestionsOrEmpty(it) }.orEmpty() }

private suspend fun Booru.suggestionsOrEmpty(prefix: String): List<TagSuggestion> =
    try {
        suggestTags(prefix).distinctBy { it.tag.name }.take(MAX_SUGGESTIONS)
    } catch (error: IOException) {
        emptyList()
    }
