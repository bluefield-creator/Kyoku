package app.kyoku.viewer

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SnackbarHost
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import app.kyoku.booru.Note
import app.kyoku.booru.Post
import app.kyoku.booru.Tag
import app.kyoku.feed.PostImageKey

private const val PREFETCH_DISTANCE = 5
private const val DISMISS_SHRINK = 0.2f
private val ToolbarClearance = 76.dp

@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalMaterial3Api::class)
@Composable
fun PostViewer(
    posts: List<Post>,
    booruId: String,
    social: SocialController?,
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
    var muted by rememberSaveable { mutableStateOf(true) }
    val dragState = rememberViewerDragState(onDismiss = onClose, onReveal = { detailsVisible = true })
    val currentPost = posts[pagerState.currentPage.coerceIn(posts.indices)]
    val currentOnPageChange by rememberUpdatedState(onPageChange)
    val messages = rememberViewerMessages()
    val showMessage: (String) -> Unit = { messages.show(it, inSheet = detailsVisible) }
    val savePost = rememberSavePost(booruId, showMessage)
    val socialActions = social?.let { rememberSocialActions(it, currentPost, showMessage) }
    val chromeShown = chromeVisible && !dragState.isDragging
    val snackbarLift by animateDpAsState(if (chromeShown) ToolbarClearance else 0.dp)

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
            val isCurrent = page == pagerState.currentPage
            val sharedModifier = if (isCurrent) {
                with(sharedTransitionScope) {
                    Modifier.sharedElement(rememberSharedContentState(PostImageKey(post.id)), visibilityScope)
                }
            } else {
                Modifier
            }
            if (post.isPlayableVideo) {
                PostVideo(
                    post = post,
                    isPlaying = isCurrent && !sharedTransitionScope.isTransitionActive,
                    isMuted = muted,
                    onTap = { chromeVisible = !chromeVisible },
                    videoModifier = sharedModifier,
                )
            } else {
                ZoomablePostImage(
                    post = post,
                    noteMode = noteMode,
                    loadNotes = loadNotes,
                    onTap = { chromeVisible = !chromeVisible },
                    imageModifier = sharedModifier,
                )
            }
        }
        ViewerChrome(
            visible = chromeShown,
            post = currentPost,
            noteMode = noteMode,
            onNoteModeChange = { noteMode = noteMode.next() },
            muted = muted,
            onMutedChange = { muted = !muted },
            social = socialActions,
            onSave = { savePost(currentPost) },
            onShowDetails = { detailsVisible = true },
            onBack = onClose,
        )
        SnackbarHost(
            hostState = messages.viewerHost,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = snackbarLift),
        )
    }

    if (detailsVisible) {
        ModalBottomSheet(
            onDismissRequest = { detailsVisible = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ) {
            Box {
                PostDetails(
                    post = currentPost,
                    onSave = { savePost(currentPost) },
                    onOpenTag = {
                        detailsVisible = false
                        onOpenTag(it)
                    },
                    onOpenQuery = {
                        detailsVisible = false
                        onOpenQuery(it)
                    },
                )
                SnackbarHost(
                    hostState = messages.sheetHost,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding(),
                )
            }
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
