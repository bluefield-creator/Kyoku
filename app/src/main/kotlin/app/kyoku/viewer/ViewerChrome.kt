package app.kyoku.viewer

import android.icu.text.CompactDecimalFormat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.LibraryAdd
import androidx.compose.material.icons.rounded.LibraryAddCheck
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.FilledIconToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.kyoku.R
import app.kyoku.booru.Post
import app.kyoku.booru.TagCategory
import app.kyoku.booru.Vote
import java.util.Locale

internal val ChromeContent = Color.White
internal val ToolbarColor = Color(0xFF16171D).copy(alpha = 0.88f)

@Composable
fun ViewerChrome(
    visible: Boolean,
    post: Post,
    noteMode: NoteMode,
    onNoteModeChange: () -> Unit,
    muted: Boolean,
    onMutedChange: () -> Unit,
    social: SocialActions?,
    onSave: () -> Unit,
    onShowDetails: () -> Unit,
    onBack: () -> Unit,
    bookmarked: Boolean,
    onToggleBookmark: () -> Unit,
    videoControls: (@Composable () -> Unit)? = null,
) {
    Box(Modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn() + slideInVertically { -it / 2 },
            exit = fadeOut() + slideOutVertically { -it / 2 },
            modifier = Modifier.align(Alignment.TopCenter),
        ) {
            ViewerTopBar(
                post = post,
                noteMode = noteMode,
                onNoteModeChange = onNoteModeChange,
                muted = muted,
                onMutedChange = onMutedChange,
                onBack = onBack,
            )
        }
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 },
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                videoControls?.invoke()
                ViewerToolbar(
                    post = post,
                    social = social,
                    bookmarked = bookmarked,
                    onToggleBookmark = onToggleBookmark,
                    onSave = onSave,
                    onShowDetails = onShowDetails,
                )
            }
        }
    }
}

@Composable
private fun ViewerTopBar(
    post: Post,
    noteMode: NoteMode,
    onNoteModeChange: () -> Unit,
    muted: Boolean,
    onMutedChange: () -> Unit,
    onBack: () -> Unit,
) {
    val artists = post.tagsIn(TagCategory.Artist)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.6f), Color.Transparent)))
            .statusBarsPadding()
            .padding(start = 8.dp, end = 8.dp, top = 4.dp, bottom = 20.dp),
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.back), tint = ChromeContent)
        }
        Column(Modifier.weight(1f)) {
            Text(
                text = artists.joinToString(", ") { it.displayName }.ifEmpty { stringResource(R.string.untitled_post, post.id) },
                style = MaterialTheme.typography.titleMedium,
                color = ChromeContent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(R.string.post_number, post.id),
                style = MaterialTheme.typography.labelMedium,
                color = ChromeContent.copy(alpha = 0.7f),
            )
        }
        if (post.isPlayableVideo) {
            IconButton(onClick = onMutedChange) {
                Icon(
                    imageVector = if (muted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = stringResource(if (muted) R.string.unmute else R.string.mute),
                    tint = ChromeContent,
                )
            }
        }
        if (post.hasNotes) {
            FilledIconToggleButton(
                checked = noteMode != NoteMode.Hidden,
                onCheckedChange = { onNoteModeChange() },
                colors = IconButtonDefaults.filledIconToggleButtonColors(
                    containerColor = Color.Transparent,
                    contentColor = ChromeContent,
                ),
            ) {
                Icon(
                    imageVector = if (noteMode == NoteMode.Inline) Icons.Rounded.Subtitles else Icons.Rounded.Translate,
                    contentDescription = stringResource(noteMode.label),
                )
            }
        }
    }
}

@Composable
private fun ViewerToolbar(
    post: Post,
    social: SocialActions?,
    bookmarked: Boolean,
    onToggleBookmark: () -> Unit,
    onSave: () -> Unit,
    onShowDetails: () -> Unit,
) {
    val format = remember { CompactDecimalFormat.getInstance(Locale.getDefault(), CompactDecimalFormat.CompactStyle.SHORT) }
    Surface(
        shape = CircleShape,
        color = ToolbarColor,
        contentColor = ChromeContent,
        shadowElevation = 6.dp,
        modifier = Modifier
            .navigationBarsPadding()
            .padding(bottom = 16.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
        ) {
            if (social == null) {
                Stat(Icons.Rounded.ArrowUpward, format.format(post.score), stringResource(R.string.score), Color.White)
                post.favorites?.let {
                    Stat(Icons.Rounded.Favorite, format.format(it), stringResource(R.string.favorites), MaterialTheme.colorScheme.tertiary)
                }
            } else {
                val state = social.state
                FavoriteToggle(
                    favorited = state?.current?.favorited == true,
                    count = post.favorites?.let { format.format(it + (state?.favoritesDelta ?: 0)) },
                    onToggle = social.onToggleFavorite,
                )
                VoteControls(
                    score = format.format(post.score + (state?.scoreDelta ?: 0)),
                    vote = state?.current?.vote ?: Vote.None,
                    onVote = social.onVote,
                )
            }
            VerticalDivider(
                color = ChromeContent.copy(alpha = 0.2f),
                modifier = Modifier
                    .padding(horizontal = 6.dp)
                    .height(24.dp),
            )
            IconToggleButton(checked = bookmarked, onCheckedChange = { onToggleBookmark() }) {
                Crossfade(bookmarked) { saved ->
                    Icon(
                        imageVector = if (saved) Icons.Rounded.LibraryAddCheck else Icons.Rounded.LibraryAdd,
                        contentDescription = stringResource(if (saved) R.string.local_favorite_remove else R.string.local_favorite_add),
                        tint = if (saved) MaterialTheme.colorScheme.primary else ChromeContent,
                    )
                }
            }
            IconButton(onClick = onSave) {
                Icon(Icons.Rounded.Download, contentDescription = stringResource(R.string.save))
            }
            IconButton(onClick = onShowDetails) {
                Icon(Icons.Rounded.Info, contentDescription = stringResource(R.string.details))
            }
        }
    }
}

@Composable
private fun Stat(icon: ImageVector, value: String, description: String, tint: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.padding(horizontal = 8.dp),
    ) {
        Icon(icon, contentDescription = description, tint = tint, modifier = Modifier.size(18.dp))
        Text(value, style = MaterialTheme.typography.labelLarge)
    }
}
