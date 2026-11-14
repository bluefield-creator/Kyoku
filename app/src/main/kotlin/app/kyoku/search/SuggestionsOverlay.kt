package app.kyoku.search

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.dp
import app.kyoku.booru.Tag

private const val ENTER_MILLIS = 180
private const val EXIT_MILLIS = 120
private const val ENTER_SCALE = 0.96f

private val PanelEnter = fadeIn(tween(ENTER_MILLIS, delayMillis = EXIT_MILLIS / 2)) +
    scaleIn(tween(ENTER_MILLIS), ENTER_SCALE, TransformOrigin(0.5f, 0f))
private val PanelExit = fadeOut(tween(EXIT_MILLIS))

@Composable
fun SuggestionsOverlay(
    panel: SuggestionPanel,
    anchorBottom: () -> Int,
    onSelectTag: (Tag) -> Unit,
    onSearch: (String) -> Unit,
    onRemoveRecent: (String) -> Unit,
    onClearRecent: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (panel != SuggestionPanel.Hidden) BackHandler(onBack = onDismiss)
    AnimatedContent(
        targetState = panel,
        modifier = modifier
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))
            .belowAnchor(anchorBottom)
            .fillMaxSize(),
        transitionSpec = { PanelEnter togetherWith PanelExit },
        contentKey = { it::class },
        label = "suggestions",
    ) { target ->
        when (target) {
            SuggestionPanel.Hidden -> Unit
            is SuggestionPanel.Tags -> PanelLayer(onDismiss) {
                SuggestionsPanel(target.suggestions, onSelectTag)
            }
            is SuggestionPanel.Shelves -> PanelLayer(onDismiss) {
                SearchShelves(target.recent, target.saved, onSearch, onRemoveRecent, onClearRecent)
            }
        }
    }
}

@Composable
private fun PanelLayer(onDismiss: () -> Unit, content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize()) {
        Spacer(
            Modifier
                .fillMaxSize()
                .pointerInput(onDismiss) { detectTapGestures(onPress = { onDismiss() }) },
        )
        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            shadowElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(tween(ENTER_MILLIS))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            content = content,
        )
    }
}

private fun Modifier.belowAnchor(anchorBottom: () -> Int): Modifier = layout { measurable, constraints ->
    val top = anchorBottom().coerceIn(0, constraints.maxHeight)
    val placeable = measurable.measure(constraints.copy(minHeight = 0, maxHeight = constraints.maxHeight - top))
    layout(constraints.maxWidth, constraints.maxHeight) { placeable.place(0, top) }
}
