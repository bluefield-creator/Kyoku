package app.kyoku.viewer

import androidx.compose.animation.core.animate
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp

@Stable
class DismissState(
    private val thresholdPx: Float,
    private val rangePx: Float,
    private val flingVelocityPx: Float,
    private val onDismiss: () -> Unit,
) : NestedScrollConnection {
    var offset by mutableFloatStateOf(0f)
        private set

    val progress: Float
        get() = (offset / rangePx).coerceIn(0f, 1f)

    val isDragging by derivedStateOf { offset > 0f }

    override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
        if (offset <= 0f || available.y >= 0f) return Offset.Zero
        val consumed = maxOf(available.y, -offset)
        offset += consumed
        return Offset(0f, consumed)
    }

    override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
        if (source != NestedScrollSource.UserInput || available.y <= 0f) return Offset.Zero
        offset += available.y
        return Offset(0f, available.y)
    }

    override suspend fun onPreFling(available: Velocity): Velocity {
        if (offset <= 0f) return Velocity.Zero
        if (offset > thresholdPx || available.y > flingVelocityPx) {
            onDismiss()
        } else {
            animate(initialValue = offset, targetValue = 0f) { value, _ -> offset = value }
        }
        return available
    }
}

@Composable
fun rememberDismissState(onDismiss: () -> Unit): DismissState {
    val density = LocalDensity.current
    val currentOnDismiss by rememberUpdatedState(onDismiss)
    return remember(density) {
        with(density) {
            DismissState(
                thresholdPx = 120.dp.toPx(),
                rangePx = 480.dp.toPx(),
                flingVelocityPx = 1200.dp.toPx(),
                onDismiss = { currentOnDismiss() },
            )
        }
    }
}
