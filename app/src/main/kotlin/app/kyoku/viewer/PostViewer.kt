package app.kyoku.viewer

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.Translate
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.kyoku.R
import app.kyoku.booru.Note
import app.kyoku.booru.Post
import app.kyoku.booru.Tag
import app.kyoku.ui.SquareIconButton
import app.kyoku.ui.theme.KyokuColors
import app.kyoku.ui.theme.KyokuTheme

private const val PREFETCH_DISTANCE = 5
private const val OVERLAY_FADE_MILLIS = 150
private const val DISMISS_SHRINK = 0.15f

@Composable
fun PostViewer(
    posts: List<Post>,
    initialIndex: Int,
    loadNotes: suspend (Post) -> List<Note>,
    onNearEnd: () -> Unit,
    onOpenTag: (Tag) -> Unit,
    onOpenQuery: (String) -> Unit,
    onClose: (Int) -> Unit,
) {
    val pagerState = rememberPagerState(initialPage = initialIndex) { posts.size }
    var overlayVisible by rememberSaveable { mutableStateOf(true) }
    var noteMode by rememberSaveable { mutableStateOf(NoteMode.Boxes) }
    val close = { onClose(pagerState.currentPage) }
    val dismissState = rememberDismissState(onDismiss = close)

    BackHandler(onBack = close)
    LaunchedEffect(pagerState.currentPage, posts.size) {
        if (pagerState.currentPage >= posts.size - PREFETCH_DISTANCE) onNearEnd()
    }

    Box(
        Modifier
            .fillMaxSize()
            .drawBehind { drawRect(Color.Black.copy(alpha = 1f - dismissState.progress)) }
            .nestedScroll(dismissState),
    ) {
        HorizontalPager(
            state = pagerState,
            beyondViewportPageCount = 1,
            key = { posts[it].id },
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val scale = 1f - dismissState.progress * DISMISS_SHRINK
                    translationY = dismissState.offset
                    scaleX = scale
                    scaleY = scale
                },
        ) { page ->
            PostPage(
                post = posts[page],
                noteMode = noteMode,
                loadNotes = loadNotes,
                onImageTap = { overlayVisible = !overlayVisible },
                onOpenTag = onOpenTag,
                onOpenQuery = onOpenQuery,
            )
        }
        AnimatedVisibility(
            visible = overlayVisible && !dismissState.isDragging,
            enter = fadeIn(tween(OVERLAY_FADE_MILLIS)),
            exit = fadeOut(tween(OVERLAY_FADE_MILLIS)),
        ) {
            ViewerTopBar(
                hasNotes = posts[pagerState.currentPage].hasNotes,
                noteMode = noteMode,
                onNoteModeChange = { noteMode = noteMode.next() },
                onClose = close,
            )
        }
    }
}

@Composable
private fun ViewerTopBar(
    hasNotes: Boolean,
    noteMode: NoteMode,
    onNoteModeChange: () -> Unit,
    onClose: () -> Unit,
) {
    val dimmed = KyokuColors.Abyss.copy(alpha = 0.6f)
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .background(KyokuTheme.gradients.viewerTop)
            .statusBarsPadding()
            .padding(12.dp),
    ) {
        SquareIconButton(
            icon = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = stringResource(R.string.back),
            onClick = onClose,
            containerColor = dimmed,
            contentColor = KyokuColors.Mist,
        )
        if (hasNotes) {
            val active = noteMode != NoteMode.Hidden
            SquareIconButton(
                icon = if (noteMode == NoteMode.Inline) Icons.Filled.Subtitles else Icons.Filled.Translate,
                contentDescription = stringResource(noteMode.label),
                onClick = onNoteModeChange,
                containerColor = if (active) KyokuColors.Cornflower else dimmed,
                contentColor = if (active) KyokuColors.Abyss else KyokuColors.Mist,
            )
        }
    }
}
