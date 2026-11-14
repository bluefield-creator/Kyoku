package app.kyoku.viewer

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import app.kyoku.booru.Note
import app.kyoku.booru.Post
import app.kyoku.booru.Tag
import app.kyoku.feed.PostImageKey

private const val PREFETCH_DISTANCE = 5
private const val DISMISS_SHRINK = 0.2f

@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalMaterial3Api::class)
@Composable
fun PostViewer(
    posts: List<Post>,
    initialPage: Int,
    onPageChange: (Int) -> Unit,
    loadNotes: suspend (Post) -> List<Note>,
    onNearEnd: () -> Unit,
    onOpenTag: (Tag) -> Unit,
    onOpenQuery: (String) -> Unit,
    onClose: () -> Unit,
    sharedTransitionScope: SharedTransitionScope,
    visibilityScope: AnimatedVisibilityScope,
) {
    val pagerState = rememberPagerState(initialPage = initialPage) { posts.size }
    var chromeVisible by rememberSaveable { mutableStateOf(true) }
    var detailsVisible by rememberSaveable { mutableStateOf(false) }
    var noteMode by rememberSaveable { mutableStateOf(NoteMode.Boxes) }
    val dragState = rememberViewerDragState(onDismiss = onClose, onReveal = { detailsVisible = true })
    val currentPost = posts[pagerState.currentPage.coerceIn(posts.indices)]
    val currentOnPageChange by rememberUpdatedState(onPageChange)

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }.collect { currentOnPageChange(it) }
    }
    LaunchedEffect(pagerState.currentPage, posts.size) {
        if (pagerState.currentPage >= posts.size - PREFETCH_DISTANCE) onNearEnd()
    }
    BackHandler(onBack = onClose)
    LightSystemBarIcons()

    Box(
        Modifier
            .fillMaxSize()
            .drawBehind { drawRect(Color.Black.copy(alpha = 1f - dragState.dismissProgress)) },
    ) {
        HorizontalPager(
            state = pagerState,
            beyondViewportPageCount = 1,
            key = { posts[it].id },
            modifier = Modifier
                .fillMaxSize()
                .draggable(
                    state = dragState.draggableState,
                    orientation = Orientation.Vertical,
                    onDragStopped = { velocity -> dragState.settle(velocity) },
                )
                .graphicsLayer {
                    val scale = 1f - dragState.dismissProgress * DISMISS_SHRINK
                    translationY = dragState.offset
                    scaleX = scale
                    scaleY = scale
                },
        ) { page ->
            val post = posts[page]
            ZoomablePostImage(
                post = post,
                noteMode = noteMode,
                loadNotes = loadNotes,
                onTap = { chromeVisible = !chromeVisible },
                imageModifier = if (page == pagerState.currentPage) {
                    with(sharedTransitionScope) {
                        Modifier.sharedElement(rememberSharedContentState(PostImageKey(post.id)), visibilityScope)
                    }
                } else {
                    Modifier
                },
            )
        }
        ViewerChrome(
            visible = chromeVisible && !dragState.isDragging,
            post = currentPost,
            noteMode = noteMode,
            onNoteModeChange = { noteMode = noteMode.next() },
            onShowDetails = { detailsVisible = true },
            onBack = onClose,
        )
    }

    if (detailsVisible) {
        ModalBottomSheet(
            onDismissRequest = { detailsVisible = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ) {
            PostDetails(
                post = currentPost,
                onOpenTag = {
                    detailsVisible = false
                    onOpenTag(it)
                },
                onOpenQuery = {
                    detailsVisible = false
                    onOpenQuery(it)
                },
            )
        }
    }
}

@Composable
private fun LightSystemBarIcons() {
    val window = LocalActivity.current?.window ?: return
    val view = LocalView.current
    DisposableEffect(window, view) {
        val controller = WindowCompat.getInsetsController(window, view)
        val wasLight = controller.isAppearanceLightStatusBars
        controller.isAppearanceLightStatusBars = false
        onDispose { controller.isAppearanceLightStatusBars = wasLight }
    }
}
