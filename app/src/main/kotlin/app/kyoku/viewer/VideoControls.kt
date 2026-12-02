package app.kyoku.viewer

import android.text.format.DateUtils
import androidx.annotation.OptIn
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.media3.common.C
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.compose.state.rememberProgressStateWithTickInterval
import app.kyoku.R

private val TrackHeight = 4.dp
private val ThumbRadius = 6.dp
private val ScrubbingThumbRadius = 9.dp
private val TrackColor = Color.White.copy(alpha = 0.22f)
private val BufferedColor = Color.White.copy(alpha = 0.45f)

@OptIn(UnstableApi::class)
@Composable
fun VideoControls(playback: ViewerPlayer, modifier: Modifier = Modifier) {
    val progress = rememberProgressStateWithTickInterval(playback.player)
    PlaybackBar(
        isPaused = playback.isPaused,
        onTogglePause = playback::togglePause,
        positionMillis = { progress.currentPositionMs },
        bufferedMillis = { progress.bufferedPositionMs },
        durationMillis = progress.durationMs,
        onScrubStart = {
            playback.startScrub()
            playback.scrubTo(it)
        },
        onScrub = playback::scrubTo,
        onScrubEnd = playback::endScrub,
        modifier = modifier,
    )
}

@Composable
fun GifControls(playback: GifPlayback, modifier: Modifier = Modifier) {
    PlaybackBar(
        isPaused = playback.isPaused,
        onTogglePause = playback::togglePause,
        positionMillis = { playback.positionMillis },
        bufferedMillis = { playback.durationMillis },
        durationMillis = playback.durationMillis,
        onScrubStart = playback::seekTo,
        onScrub = playback::seekTo,
        onScrubEnd = {},
        modifier = modifier,
    )
}

@Composable
private fun PlaybackBar(
    isPaused: Boolean,
    onTogglePause: () -> Unit,
    positionMillis: () -> Long,
    bufferedMillis: () -> Long,
    durationMillis: Long,
    onScrubStart: (Float) -> Unit,
    onScrub: (Float) -> Unit,
    onScrubEnd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var scrubFraction by remember { mutableStateOf<Float?>(null) }
    val timeStyle = MaterialTheme.typography.labelMedium.merge(TextStyle(fontFeatureSettings = "tnum"))
    val currentDuration by rememberUpdatedState(durationMillis)
    val shownSeconds by remember {
        derivedStateOf {
            val millis = scrubFraction?.let { (it * currentDuration.coerceAtLeast(0)).toLong() } ?: positionMillis()
            millis.coerceAtLeast(0) / 1_000
        }
    }

    Surface(
        shape = CircleShape,
        color = ToolbarColor,
        contentColor = ChromeContent,
        shadowElevation = 6.dp,
        modifier = modifier
            .padding(horizontal = 16.dp)
            .widthIn(max = 560.dp)
            .fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 4.dp, end = 16.dp, top = 2.dp, bottom = 2.dp),
        ) {
            IconButton(onClick = onTogglePause) {
                Icon(
                    imageVector = if (isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                    contentDescription = stringResource(if (isPaused) R.string.play else R.string.pause),
                )
            }
            Text(DateUtils.formatElapsedTime(shownSeconds), style = timeStyle)
            Scrubber(
                progress = { scrubFraction ?: fractionOf(positionMillis(), currentDuration) },
                buffered = { fractionOf(bufferedMillis(), currentDuration) },
                onScrubStart = {
                    scrubFraction = it
                    onScrubStart(it)
                },
                onScrub = {
                    scrubFraction = it
                    onScrub(it)
                },
                onScrubEnd = {
                    scrubFraction = null
                    onScrubEnd()
                },
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .padding(horizontal = 12.dp),
            )
            Text(formatMillis(durationMillis), style = timeStyle, color = ChromeContent.copy(alpha = 0.7f))
        }
    }
}

@Composable
private fun Scrubber(
    progress: () -> Float,
    buffered: () -> Float,
    onScrubStart: (Float) -> Unit,
    onScrub: (Float) -> Unit,
    onScrubEnd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var isScrubbing by remember { mutableStateOf(false) }
    val thumbRadius by animateDpAsState(if (isScrubbing) ScrubbingThumbRadius else ThumbRadius)
    val accent = MaterialTheme.colorScheme.primary
    val currentOnScrubStart by rememberUpdatedState(onScrubStart)
    val currentOnScrub by rememberUpdatedState(onScrub)
    val currentOnScrubEnd by rememberUpdatedState(onScrubEnd)

    Canvas(
        modifier
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    currentOnScrubStart((offset.x / size.width).coerceIn(0f, 1f))
                    currentOnScrubEnd()
                }
            }
            .pointerInput(Unit) {
                val end = {
                    isScrubbing = false
                    currentOnScrubEnd()
                }
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        isScrubbing = true
                        currentOnScrubStart((offset.x / size.width).coerceIn(0f, 1f))
                    },
                    onDragEnd = end,
                    onDragCancel = end,
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        currentOnScrub((change.position.x / size.width).coerceIn(0f, 1f))
                    },
                )
            },
    ) {
        val y = size.height / 2
        val stroke = TrackHeight.toPx()
        val progressX = size.width * progress()
        drawLine(TrackColor, Offset(0f, y), Offset(size.width, y), stroke, StrokeCap.Round)
        drawLine(BufferedColor, Offset(0f, y), Offset(size.width * buffered(), y), stroke, StrokeCap.Round)
        drawLine(accent, Offset(0f, y), Offset(progressX, y), stroke, StrokeCap.Round)
        drawCircle(Color.White, thumbRadius.toPx(), Offset(progressX, y))
    }
}

private fun fractionOf(positionMillis: Long, durationMillis: Long): Float =
    if (durationMillis == C.TIME_UNSET || durationMillis <= 0) 0f else (positionMillis.toFloat() / durationMillis).coerceIn(0f, 1f)

private fun formatMillis(millis: Long): String =
    DateUtils.formatElapsedTime(if (millis == C.TIME_UNSET) 0 else millis.coerceAtLeast(0) / 1_000)
