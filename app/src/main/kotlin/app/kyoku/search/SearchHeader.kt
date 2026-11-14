package app.kyoku.search

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import app.kyoku.R
import app.kyoku.booru.PostOrder
import app.kyoku.feed.OrderToggle
import app.kyoku.ui.SquareIconButton
import app.kyoku.ui.theme.KyokuTheme
import app.kyoku.ui.theme.Square

@Composable
fun SearchHeader(
    query: String,
    order: PostOrder,
    isLoading: Boolean,
    onSearch: (String) -> Unit,
    onOrderChange: (PostOrder) -> Unit,
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    var text by rememberSaveable(query) { mutableStateOf(query) }
    val focusManager = LocalFocusManager.current
    val colors = MaterialTheme.colorScheme

    Column(
        modifier
            .fillMaxWidth()
            .background(KyokuTheme.gradients.header)
            .statusBarsPadding()
            .padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 16.dp),
    ) {
        if (onBack == null) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineSmall.copy(
                    brush = KyokuTheme.gradients.accent,
                    fontWeight = FontWeight.Black,
                ),
                modifier = Modifier.padding(bottom = 8.dp),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            if (onBack != null) {
                SquareIconButton(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back), onBack)
            }
            TextField(
                value = text,
                onValueChange = { text = it },
                singleLine = true,
                shape = Square,
                placeholder = { Text(stringResource(R.string.search_hint)) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        onSearch(text)
                        focusManager.clearFocus()
                    },
                ),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = colors.surfaceContainerHigh,
                    unfocusedContainerColor = colors.surfaceContainer,
                    focusedIndicatorColor = colors.primary,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedLeadingIconColor = colors.primary,
                ),
                modifier = Modifier.weight(1f),
            )
        }
        OrderToggle(order = order, onOrderChange = onOrderChange, modifier = Modifier.padding(top = 8.dp))
        if (isLoading) {
            LinearProgressIndicator(
                color = colors.primary,
                trackColor = Color.Transparent,
                modifier = Modifier
                    .padding(top = 8.dp)
                    .fillMaxWidth()
                    .height(2.dp),
            )
        }
    }
}
