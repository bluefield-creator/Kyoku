package app.kyoku.search

import android.icu.text.CompactDecimalFormat
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.kyoku.booru.Tag
import app.kyoku.booru.TagSuggestion
import java.util.Locale

@Composable
fun SuggestionsPanel(suggestions: List<TagSuggestion>, onSelect: (Tag) -> Unit, modifier: Modifier = Modifier) {
    val countFormat = remember {
        CompactDecimalFormat.getInstance(Locale.getDefault(), CompactDecimalFormat.CompactStyle.SHORT)
    }
    LazyColumn(contentPadding = PaddingValues(vertical = 8.dp), modifier = modifier) {
        items(suggestions, key = { it.tag.name }) { suggestion ->
            TagSuggestionRow(
                tag = suggestion.tag,
                postCount = suggestion.postCount?.let { countFormat.format(it) },
                onClick = { onSelect(suggestion.tag) },
            )
        }
    }
}
