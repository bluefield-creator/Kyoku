package app.kyoku.search

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.kyoku.R

@Composable
fun SearchShelves(
    recent: List<String>,
    saved: List<String>,
    onSearch: (String) -> Unit,
    onRemoveRecent: (String) -> Unit,
    onClearRecent: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(contentPadding = PaddingValues(vertical = 8.dp), modifier = modifier) {
        if (saved.isNotEmpty()) {
            item { ShelfHeader(R.string.search_saved) }
            item { SavedSearchesRow(saved, onSearch, Modifier.padding(bottom = 8.dp)) }
        }
        if (recent.isNotEmpty()) {
            item {
                ShelfHeader(R.string.search_recent) {
                    TextButton(onClick = onClearRecent) { Text(stringResource(R.string.search_clear_recent)) }
                }
            }
            items(recent, key = { it }) { query ->
                RecentSearchRow(
                    query = query,
                    onSearch = { onSearch(query) },
                    onRemove = { onRemoveRecent(query) },
                    modifier = Modifier.animateItem(),
                )
            }
        }
    }
}
