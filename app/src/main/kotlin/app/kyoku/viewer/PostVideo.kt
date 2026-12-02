package app.kyoku.viewer

import androidx.annotation.OptIn
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.toSize
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.compose.PlayerSurface
import androidx.media3.ui.compose.SURFACE_TYPE_TEXTURE_VIEW
import androidx.media3.ui.compose.state.rememberPresentationState
import app.kyoku.R
import app.kyoku.booru.Post
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import kotlinx.coroutines.delay
import me.saket.telephoto.zoomable.DoubleClickToZoomListener
import me.saket.telephoto.zoomable.ZoomSpec
import me.saket.telephoto.zoomable.ZoomableContentLocation
import me.saket.telephoto.zoomable.rememberZoomableState
import me.saket.telephoto.zoomable.zoomable

private const val POSTER_FADE_MILLIS = 200
private const val MAX_ZOOM = 6f
private const val DOUBLE_TAP_SEEK_MILLIS = 5_000L
private const val BUFFER_POLL_MILLIS = 100L

@OptIn(UnstableApi::class)
@Composable
fun PostVideo(
    post: Post,
    playback: ViewerPlayer,
    isCurrent: Boolean,
    thumbnailUrl: String,
    onTap: () -> Unit,
    modifier: Modifier = Modifier,
    videoModifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val isBound = isCurrent && playback.postId == post.id
    val boundPlayer = playback.player.takeIf { isBound }
    val presentation = rememberPresentationState(boundPlayer)
    val poster = remember(post.sampleUrl, thumbnailUrl) {
        ImageRequest.Builder(context)
            .data(post.sampleUrl)
            .placeholderMemoryCacheKey(thumbnailUrl)
            .build()
    }
    val posterAlpha by animateFloatAsState(
        targetValue = if (isBound && !presentation.coverSurface) 0f else 1f,
        animationSpec = tween(POSTER_FADE_MILLIS),
    )
    val currentOnTap by rememberUpdatedState(onTap)
    val currentIsBound by rememberUpdatedState(isBound)
    val zoomableState = rememberZoomableState(ZoomSpec(maxZoomFactor = MAX_ZOOM))
    var viewportWidth by remember { mutableIntStateOf(0) }
    var videoSize by remember { mutableStateOf(Size.Unspecified) }
    val seekOnDoubleTap = remember(playback) {
        DoubleClickToZoomListener { _, centroid ->
            if (currentIsBound) {
                playback.seekBy(if (centroid.x < viewportWidth / 2) -DOUBLE_TAP_SEEK_MILLIS else DOUBLE_TAP_SEEK_MILLIS)
            }
        }
    }
    LaunchedEffect(zoomableState, videoSize) {
        if (videoSize.isSpecified) zoomableState.setContentLocation(ZoomableContentLocation.scaledInsideAndCenterAligned(videoSize))
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged { viewportWidth = it.width }
            .zoomable(zoomableState, onClick = { currentOnTap() }, onDoubleClick = seekOnDoubleTap),
    ) {
        Box(
            videoModifier
                .aspectRatio(post.aspectRatio)
                .onSizeChanged { videoSize = it.toSize() },
        ) {
            if (boundPlayer != null) {
                PlayerSurface(
                    player = boundPlayer,
                    surfaceType = SURFACE_TYPE_TEXTURE_VIEW,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            AsyncImage(
                model = poster,
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = posterAlpha },
            )
        }
        if (isBound && playback.hasError) {
            MediaError(message = stringResource(R.string.video_failed), onRetry = playback::retry)
        } else {
            BufferingRing(playback = playback, visible = isBound && playback.isBuffering)
        }
    }
}

@Composable
private fun BufferingRing(playback: ViewerPlayer, visible: Boolean) {
    val percent = produceState(0, playback, visible) {
        while (visible) {
            value = playback.player.bufferedPercentage
            delay(BUFFER_POLL_MILLIS)
        }
    }
    LoadingRing(visible = visible, percent = percent::value)
}
