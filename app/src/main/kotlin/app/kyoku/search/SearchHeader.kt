package app.kyoku.search

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import app.kyoku.R
import app.kyoku.booru.PostOrder
import app.kyoku.feed.SortChips
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchHeader(
    field: SearchFieldState,
    order: PostOrder,
    bookmark: Bookmark,
    scrollBehavior: TopAppBarScrollBehavior,
    onTextChange: (String) -> Unit,
    onSearch: (String) -> Unit,
    onToggleBookmark: () -> Unit,
    onOrderChange: (PostOrder) -> Unit,
    onBack: (() -> Unit)?,
    onOpenSettings: (() -> Unit)?,
    onOpenFavorites: (() -> Unit)?,
    booruName: String,
    modifier: Modifier = Modifier,
) {
    val background = MaterialTheme.colorScheme.background

    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier
            .fillMaxWidth()
            .onSizeChanged { scrollBehavior.state.heightOffsetLimit = -it.height.toFloat() }
            .offset { IntOffset(0, scrollBehavior.state.heightOffset.roundToInt()) }
            .background(
                Brush.verticalGradient(
                    0f to background,
                    0.8f to background.copy(alpha = 0.94f),
                    1f to background.copy(alpha = 0f),
                ),
            )
            .statusBarsPadding()
            .padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 14.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.onGloballyPositioned {
                field.anchorBottom = (it.positionInRoot().y + it.size.height).roundToInt()
            },
        ) {
            if (onBack != null) {
                FilledTonalIconButton(onClick = onBack, modifier = Modifier.padding(end = 8.dp)) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.back))
                }
            }
            TextField(
                value = field.value,
                onValueChange = { value ->
                    val textChanged = value.text != field.text
                    field.value = value
                    if (textChanged) onTextChange(value.text)
                },
                singleLine = true,
                shape = CircleShape,
                placeholder = { Text(stringResource(R.string.search_hint, booruName)) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    AnimatedVisibility(field.text.isNotEmpty(), enter = fadeIn() + scaleIn(), exit = fadeOut() + scaleOut()) {
                        IconButton(onClick = {
                            field.replace("")
                            onTextChange("")
                        }) {
                            Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.clear))
                        }
                    }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSearch(field.text) }),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                ),
                modifier = Modifier
                    .weight(1f)
                    .onFocusChanged { field.isFocused = it.hasFocus },
            )
            AnimatedVisibility(
                bookmark.isAvailable,
                enter = fadeIn() + scaleIn() + expandHorizontally(),
                exit = fadeOut() + scaleOut() + shrinkHorizontally(),
            ) {
                BookmarkToggle(
                    isSaved = bookmark.isSaved,
                    onToggle = onToggleBookmark,
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
            if (onOpenFavorites != null) {
                FilledTonalIconButton(onClick = onOpenFavorites, modifier = Modifier.padding(start = 8.dp)) {
                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = stringResource(R.string.local_favorites))
                }
            }
            if (onOpenSettings != null) {
                FilledTonalIconButton(onClick = onOpenSettings, modifier = Modifier.padding(start = 8.dp)) {
                    Icon(Icons.Rounded.Settings, contentDescription = stringResource(R.string.settings))
                }
            }
        }
        SortChips(order = order, onOrderChange = onOrderChange, modifier = Modifier.padding(start = 4.dp))
    }
}
