package app.kyoku.viewer

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import app.kyoku.booru.Note
import app.kyoku.booru.Post
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import me.saket.telephoto.zoomable.ZoomSpec
import me.saket.telephoto.zoomable.ZoomableContentLocation
import me.saket.telephoto.zoomable.rememberZoomableState
import me.saket.telephoto.zoomable.zoomable

private const val MAX_ZOOM = 6f

@Suppress("DEPRECATION")
@Composable
fun ZoomablePostImage(
    post: Post,
    noteMode: NoteMode,
    loadNotes: suspend (Post) -> List<Note>,
    onTap: () -> Unit,
    modifier: Modifier = Modifier,
    imageModifier: Modifier = Modifier,
) {
    val notes by produceState(emptyList(), post.id) {
        if (post.hasNotes) value = loadNotes(post)
    }
    val context = LocalContext.current
    val imageRequest = remember(post.viewerImageUrl, post.previewUrl) {
        ImageRequest.Builder(context)
            .data(post.viewerImageUrl)
            .placeholderMemoryCacheKey(post.previewUrl)
            .build()
    }
    val zoomableState = rememberZoomableState(ZoomSpec(maxZoomFactor = MAX_ZOOM))
    LaunchedEffect(zoomableState, post.aspectRatio) {
        zoomableState.setContentLocation(
            ZoomableContentLocation.scaledToFitAndCenterAligned(Size(post.aspectRatio, 1f)),
        )
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .zoomable(zoomableState, onClick = { onTap() }),
    ) {
        Box(imageModifier.aspectRatio(post.aspectRatio)) {
            AsyncImage(
                model = imageRequest,
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize(),
            )
            if (noteMode != NoteMode.Hidden && notes.isNotEmpty()) {
                NoteLayer(notes = notes, imageWidth = post.width, imageHeight = post.height, mode = noteMode)
            }
        }
    }
}
