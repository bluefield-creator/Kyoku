package app.kyoku.viewer

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.IntState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Constraints
import app.kyoku.R
import app.kyoku.booru.Note
import app.kyoku.booru.Post
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import me.saket.telephoto.ExperimentalTelephotoApi
import me.saket.telephoto.zoomable.ZoomSpec
import me.saket.telephoto.zoomable.ZoomableState
import me.saket.telephoto.zoomable.coil3.ZoomableAsyncImage
import me.saket.telephoto.zoomable.rememberZoomableImageState
import me.saket.telephoto.zoomable.rememberZoomableState
import me.saket.telephoto.zoomable.Viewport
import me.saket.telephoto.zoomable.spatial.CoordinateSpace
import me.saket.telephoto.zoomable.spatial.isSpecified
import kotlin.math.roundToInt

private const val MAX_ZOOM = 8f

private enum class LoadState { Loading, Shown, Failed }

@Composable
fun ZoomablePostImage(
    post: Post,
    imageUrl: String,
    thumbnailUrl: String,
    noteMode: NoteMode,
    isTransitioning: Boolean,
    loadNotes: suspend (Post) -> List<Note>,
    onTap: () -> Unit,
    onShown: () -> Unit,
    modifier: Modifier = Modifier,
    imageModifier: Modifier = Modifier,
) {
    val notes by produceState(emptyList(), post.id) {
        if (post.hasNotes) value = loadNotes(post)
    }
    val context = LocalContext.current
    val currentOnShown by rememberUpdatedState(onShown)
    var attempt by remember(imageUrl) { mutableIntStateOf(0) }
    var loadState by remember(imageUrl) { mutableStateOf(LoadState.Loading) }
    val imageRequest = remember(imageUrl, thumbnailUrl, attempt) {
        ImageRequest.Builder(context)
            .data(imageUrl)
            .placeholderMemoryCacheKey(thumbnailUrl)
            .listener(
                onStart = { loadState = LoadState.Loading },
                onSuccess = { _, _ ->
                    loadState = LoadState.Shown
                    currentOnShown()
                },
                onError = { _, _ -> loadState = LoadState.Failed },
            )
            .build()
    }
    val thumbnail = remember(thumbnailUrl) {
        ImageRequest.Builder(context).data(thumbnailUrl).memoryCacheKey(thumbnailUrl).build()
    }
    val percent = rememberDownloadPercent(imageUrl)
    val zoomableState = rememberZoomableState(ZoomSpec(maxZoomFactor = MAX_ZOOM))
    val imageState = rememberZoomableImageState(zoomableState)
    val showsFullImage = imageState.isImageDisplayed && !isTransitioning

    Box(contentAlignment = Alignment.Center, modifier = modifier.fillMaxSize()) {
        Box(
            imageModifier
                .aspectRatio(post.aspectRatio)
                .graphicsLayer { alpha = if (showsFullImage) 0f else 1f },
        ) {
            AsyncImage(
                model = thumbnail,
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize(),
            )
        }
        ZoomableAsyncImage(
            model = imageRequest,
            contentDescription = null,
            state = imageState,
            onClick = { onTap() },
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = if (isTransitioning) 0f else 1f },
        )
        if (noteMode != NoteMode.Hidden && notes.isNotEmpty() && showsFullImage) {
            NoteLayer(
                notes = notes,
                imageWidth = post.width,
                imageHeight = post.height,
                mode = noteMode,
                modifier = Modifier.followingContent(zoomableState),
            )
        }
        if (loadState == LoadState.Failed) {
            MediaError(
                message = stringResource(R.string.image_failed),
                onRetry = { attempt++ },
            )
        } else {
            LoadingRing(visible = loadState == LoadState.Loading, percent = percent::intValue)
        }
    }
}

@OptIn(ExperimentalTelephotoApi::class)
private fun Modifier.followingContent(state: ZoomableState): Modifier = layout { measurable, constraints ->
    val bounds: Rect = with(state.coordinateSystem) {
        contentBounds(clipToViewport = false).takeIf { it.isSpecified }?.rectIn(CoordinateSpace.Viewport)
    } ?: Rect.Zero
    val width = bounds.width.roundToInt().coerceAtLeast(0)
    val height = bounds.height.roundToInt().coerceAtLeast(0)
    val placeable = measurable.measure(Constraints.fixed(width, height))
    layout(constraints.maxWidth, constraints.maxHeight) {
        placeable.place(bounds.left.roundToInt(), bounds.top.roundToInt())
    }
}

@Composable
internal fun rememberDownloadPercent(url: String): IntState {
    val downloads = LocalMediaSources.current.downloads
    val percent = remember(url) { mutableIntStateOf(0) }
    DisposableEffect(downloads, url) {
        val subscription = downloads.listen(url) { percent.intValue = it }
        onDispose { subscription.close() }
    }
    return percent
}
