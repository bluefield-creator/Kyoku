package app.kyoku.search

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material3.FilledTonalIconToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import app.kyoku.R

private const val ICON_FADE_MILLIS = 150

@Composable
fun BookmarkToggle(isSaved: Boolean, onToggle: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    FilledTonalIconToggleButton(
        checked = isSaved,
        onCheckedChange = { onToggle() },
        colors = IconButtonDefaults.filledTonalIconToggleButtonColors(
            containerColor = colors.secondaryContainer,
            contentColor = colors.onSecondaryContainer,
            checkedContainerColor = colors.primary,
            checkedContentColor = colors.onPrimary,
        ),
        modifier = modifier,
    ) {
        Crossfade(targetState = isSaved, animationSpec = tween(ICON_FADE_MILLIS), label = "bookmark") { saved ->
            Icon(
                imageVector = if (saved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                contentDescription = stringResource(if (saved) R.string.search_unsave else R.string.search_save),
            )
        }
    }
}
