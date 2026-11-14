package app.kyoku.viewer

import android.view.TextureView
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import app.kyoku.booru.Post
import coil3.compose.AsyncImage
import coil3.request.ImageRequest

private const val POSTER_FADE_MILLIS = 200

@Composable
fun PostVideo(
    post: Post,
    isPlaying: Boolean,
    isMuted: Boolean,
    onTap: () -> Unit,
    modifier: Modifier = Modifier,
    videoModifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    val isForeground = lifecycleState.isAtLeast(Lifecycle.State.STARTED)
    val playback = remember(post.originalUrl) { VideoPlayback(context.applicationContext, post.originalUrl) }
    val poster = remember(post.sampleUrl, post.previewUrl) {
        ImageRequest.Builder(context)
            .data(post.sampleUrl)
            .placeholderMemoryCacheKey(post.previewUrl)
            .build()
    }
    val posterAlpha by animateFloatAsState(
        targetValue = if (playback.isRendering) 0f else 1f,
        animationSpec = tween(POSTER_FADE_MILLIS),
    )

    SideEffect {
        playback.isMuted = isMuted
        playback.isActive = isPlaying && isForeground
    }
    DisposableEffect(playback) {
        onDispose { playback.isActive = false }
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onTap),
    ) {
        Box(videoModifier.aspectRatio(post.aspectRatio)) {
            AndroidView(
                factory = { TextureView(it).apply { surfaceTextureListener = playback } },
                modifier = Modifier.fillMaxSize(),
            )
            AsyncImage(
                model = poster,
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = posterAlpha },
            )
        }
    }
}
