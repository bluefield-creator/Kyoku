package app.kyoku.viewer

import android.content.ContentResolver
import android.content.Context
import androidx.core.net.toUri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.toSize
import app.kyoku.R
import app.kyoku.booru.Post
import coil3.compose.AsyncImage
import coil3.imageLoader
import coil3.request.CachePolicy
import coil3.request.ErrorResult
import coil3.request.ImageRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import me.saket.telephoto.zoomable.ZoomSpec
import me.saket.telephoto.zoomable.ZoomableContentLocation
import me.saket.telephoto.zoomable.rememberZoomableState
import me.saket.telephoto.zoomable.zoomable
import java.io.File
import java.io.IOException

private const val MAX_ZOOM = 6f
private const val CACHE_FILL_DECODE_SIZE = 64

@Composable
fun PostGif(
    post: Post,
    playback: GifPlayback,
    isCurrent: Boolean,
    canPlay: Boolean,
    thumbnailUrl: String,
    onTap: () -> Unit,
    onShown: () -> Unit,
    modifier: Modifier = Modifier,
    gifModifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val window = LocalWindowInfo.current.containerSize
    val currentOnShown by rememberUpdatedState(onShown)
    var attempt by remember { mutableIntStateOf(0) }
    var failed by remember { mutableStateOf(false) }
    val percent = rememberDownloadPercent(post.originalUrl)
    val thumbnail = remember(thumbnailUrl) {
        ImageRequest.Builder(context).data(thumbnailUrl).memoryCacheKey(thumbnailUrl).build()
    }
    val zoomableState = rememberZoomableState(ZoomSpec(maxZoomFactor = MAX_ZOOM))
    var gifSize by remember { mutableStateOf(Size.Unspecified) }

    LaunchedEffect(post.originalUrl, isCurrent, attempt) {
        if (!isCurrent) return@LaunchedEffect
        failed = false
        try {
            val bytes = gifBytes(context, post.originalUrl)
            currentOnShown()
            playback.play(bytes, window.width, window.height)
        } catch (error: IOException) {
            failed = true
        }
    }
    LaunchedEffect(zoomableState, gifSize) {
        if (gifSize.isSpecified) zoomableState.setContentLocation(ZoomableContentLocation.scaledInsideAndCenterAligned(gifSize))
    }
    SideEffect { playback.isActive = isCurrent && canPlay }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .zoomable(zoomableState, onClick = { onTap() }),
    ) {
        Box(
            gifModifier
                .aspectRatio(post.aspectRatio)
                .onSizeChanged { gifSize = it.toSize() },
        ) {
            AsyncImage(
                model = thumbnail,
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = if (playback.frame == null) 1f else 0f },
            )
            Canvas(Modifier.fillMaxSize()) {
                val frame = playback.frame ?: return@Canvas
                drawImage(
                    image = frame,
                    dstSize = IntSize(size.width.toInt(), size.height.toInt()),
                    filterQuality = FilterQuality.Low,
                )
            }
        }
        if (failed) {
            MediaError(message = stringResource(R.string.image_failed), onRetry = { attempt++ })
        } else {
            LoadingRing(visible = isCurrent && playback.frame == null, percent = percent::intValue)
        }
    }
}

private suspend fun gifBytes(context: Context, url: String): ByteArray = withContext(Dispatchers.IO) {
    val uri = url.toUri()
    if (uri.scheme == ContentResolver.SCHEME_FILE) return@withContext File(requireNotNull(uri.path)).readBytes()
    val imageLoader = context.imageLoader
    fun cached(): ByteArray? {
        val diskCache = imageLoader.diskCache ?: return null
        return diskCache.openSnapshot(url)?.use { snapshot -> diskCache.fileSystem.read(snapshot.data) { readByteArray() } }
    }
    cached() ?: run {
        val request = ImageRequest.Builder(context)
            .data(url)
            .memoryCachePolicy(CachePolicy.DISABLED)
            .size(CACHE_FILL_DECODE_SIZE)
            .build()
        val result = imageLoader.execute(request)
        if (result is ErrorResult) throw IOException(result.throwable)
        cached() ?: throw IOException("GIF was not cached")
    }
}
