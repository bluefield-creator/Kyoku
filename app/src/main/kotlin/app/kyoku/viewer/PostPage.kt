package app.kyoku.viewer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.kyoku.booru.Note
import app.kyoku.booru.Post
import app.kyoku.booru.Tag

private val DetailsPeek = 64.dp

@Composable
fun PostPage(
    post: Post,
    noteMode: NoteMode,
    loadNotes: suspend (Post) -> List<Note>,
    onImageTap: () -> Unit,
    onOpenTag: (Tag) -> Unit,
    onOpenQuery: (String) -> Unit,
) {
    val notes by produceState(emptyList(), post.id) {
        if (post.hasNotes) value = loadNotes(post)
    }
    val navigationBarHeight = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val imageHeight = maxHeight - DetailsPeek - navigationBarHeight
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        ) {
            ZoomablePostImage(
                post = post,
                notes = notes,
                noteMode = noteMode,
                onTap = onImageTap,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(imageHeight),
            )
            PostDetails(
                post = post,
                onOpenTag = onOpenTag,
                onOpenQuery = onOpenQuery,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .navigationBarsPadding()
                    .padding(bottom = 24.dp),
            )
        }
    }
}
