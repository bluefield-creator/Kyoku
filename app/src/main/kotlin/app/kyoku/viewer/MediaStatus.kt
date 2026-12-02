package app.kyoku.viewer

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.kyoku.R

private const val APPEAR_DELAY_MILLIS = 250
private const val APPEAR_MILLIS = 180
private val RingBackground = Color.Black.copy(alpha = 0.55f)
private val RingTrack = Color.White.copy(alpha = 0.2f)

@Composable
fun LoadingRing(visible: Boolean, percent: () -> Int, modifier: Modifier = Modifier) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(APPEAR_MILLIS, delayMillis = APPEAR_DELAY_MILLIS)) +
            scaleIn(tween(APPEAR_MILLIS, delayMillis = APPEAR_DELAY_MILLIS), initialScale = 0.8f),
        exit = fadeOut(tween(APPEAR_MILLIS)),
        modifier = modifier,
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(64.dp)
                .background(RingBackground, CircleShape),
        ) {
            val current = percent()
            if (current in 1..99) {
                val progress by animateFloatAsState(current / 100f)
                CircularProgressIndicator(
                    progress = { progress },
                    color = Color.White,
                    trackColor = RingTrack,
                    strokeWidth = 3.dp,
                    modifier = Modifier.size(48.dp),
                )
                Text(
                    text = stringResource(R.string.load_percent, current),
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                )
            } else {
                CircularProgressIndicator(
                    color = Color.White,
                    trackColor = RingTrack,
                    strokeWidth = 3.dp,
                    modifier = Modifier.size(48.dp),
                )
            }
        }
    }
}

@Composable
fun MediaError(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .background(RingBackground, MaterialTheme.shapes.large)
            .padding(20.dp),
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White,
            textAlign = TextAlign.Center,
        )
        FilledTonalButton(onClick = onRetry) {
            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.padding(end = 8.dp).size(18.dp))
            Text(stringResource(R.string.retry))
        }
    }
}
