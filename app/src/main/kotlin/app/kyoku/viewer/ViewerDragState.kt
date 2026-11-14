package app.kyoku.viewer

import androidx.compose.animation.core.animate
import androidx.compose.foundation.gestures.DraggableState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp

private const val UPWARD_RESISTANCE = 0.35f

@Stable
class ViewerDragState(
    private val dismissThresholdPx: Float,
    private val revealThresholdPx: Float,
    private val rangePx: Float,
    private val flingVelocityPx: Float,
    private val onDismiss: () -> Unit,
    private val onReveal: () -> Unit,
) {
    var offset by mutableFloatStateOf(0f)
        private set

    val dismissProgress: Float
        get() = (offset / rangePx).coerceIn(0f, 1f)

    val isDragging by derivedStateOf { offset != 0f }

    val draggableState = DraggableState { delta ->
        offset += if (offset + delta < 0f) delta * UPWARD_RESISTANCE else delta
    }

    suspend fun settle(velocity: Float) {
        when {
            offset > dismissThresholdPx || (offset > 0f && velocity > flingVelocityPx) -> onDismiss()
            offset < -revealThresholdPx || (offset < 0f && velocity < -flingVelocityPx) -> {
                onReveal()
                springBack()
            }
            else -> springBack()
        }
    }

    private suspend fun springBack() {
        animate(initialValue = offset, targetValue = 0f) { value, _ -> offset = value }
    }
}

@Composable
fun rememberViewerDragState(onDismiss: () -> Unit, onReveal: () -> Unit): ViewerDragState {
    val density = LocalDensity.current
    val currentOnDismiss by rememberUpdatedState(onDismiss)
    val currentOnReveal by rememberUpdatedState(onReveal)
    return remember(density) {
        with(density) {
            ViewerDragState(
                dismissThresholdPx = 96.dp.toPx(),
                revealThresholdPx = 32.dp.toPx(),
                rangePx = 420.dp.toPx(),
                flingVelocityPx = 900.dp.toPx(),
                onDismiss = { currentOnDismiss() },
                onReveal = { currentOnReveal() },
            )
        }
    }
}
