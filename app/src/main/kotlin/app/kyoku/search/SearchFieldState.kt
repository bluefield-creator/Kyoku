package app.kyoku.search

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue

@Stable
class SearchFieldState(text: String) {
    var value by mutableStateOf(TextFieldValue(text))
    var isFocused by mutableStateOf(false)
    var anchorBottom by mutableIntStateOf(0)

    val text: String
        get() = value.text

    fun replace(text: String) {
        value = TextFieldValue(text, TextRange(text.length))
    }

    companion object {
        val Saver: Saver<SearchFieldState, String> = Saver(save = { it.text }, restore = { SearchFieldState(it) })
    }
}

@Composable
fun rememberSearchFieldState(initialText: String): SearchFieldState =
    rememberSaveable(saver = SearchFieldState.Saver) { SearchFieldState(initialText) }
