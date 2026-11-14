package app.kyoku.viewer

import android.text.format.DateUtils
import android.text.format.Formatter
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.app.ShareCompat
import app.kyoku.R
import app.kyoku.booru.Post
import app.kyoku.booru.Tag
import app.kyoku.booru.TagCategory
import app.kyoku.ui.label
import app.kyoku.ui.theme.color
import java.text.NumberFormat

@Composable
fun PostDetails(
    post: Post,
    onSave: () -> Unit,
    onOpenTag: (Tag) -> Unit,
    onOpenQuery: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(20.dp),
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 20.dp, bottom = 32.dp),
    ) {
        PostTitle(post)
        StatPills(post)
        PostActions(post, onSave)
        post.tagsIn(TagCategory.Artist).forEach { artist ->
            ArtistCard(artist = artist, source = post.source, onClick = { onOpenTag(artist) })
        }
        FamilyBanner(post, onOpenQuery)
        SectionTitle(stringResource(R.string.tags))
        TagGroups(post = post, onTagClick = onOpenTag)
        SectionTitle(stringResource(R.string.information))
        PostInformation(post)
    }
}

@Composable
private fun PostTitle(post: Post) {
    val characters = post.tagsIn(TagCategory.Character)
    val copyrights = post.tagsIn(TagCategory.Copyright)
    val title = when {
        characters.isNotEmpty() -> characters.joinToString(", ") { it.displayName }
        copyrights.isNotEmpty() -> copyrights.joinToString(", ") { it.displayName }
        else -> stringResource(R.string.untitled_post, post.id)
    }
    val subtitle = copyrights.takeIf { characters.isNotEmpty() }?.joinToString(", ") { it.displayName }
        ?: stringResource(R.string.original_work)
    val age = post.createdAt?.let { DateUtils.getRelativeTimeSpanString(it.toEpochMilli()).toString() }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, style = MaterialTheme.typography.headlineSmall, maxLines = 3, overflow = TextOverflow.Ellipsis)
        Text(
            text = listOfNotNull(subtitle, age).joinToString(" · "),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun StatPills(post: Post) {
    val numbers = NumberFormat.getIntegerInstance()
    val votes = post.upvotes + post.downvotes
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        StatPill(Icons.Rounded.ArrowUpward, numbers.format(post.score), MaterialTheme.colorScheme.primary)
        post.favorites?.let { StatPill(Icons.Rounded.Favorite, numbers.format(it), MaterialTheme.colorScheme.tertiary) }
        if (votes > 0) {
            StatPill(Icons.Rounded.ThumbUp, stringResource(R.string.upvoted, post.upvotes * 100 / votes), MaterialTheme.colorScheme.secondary)
        }
        StatPill(null, stringResource(post.rating.label), MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun StatPill(icon: ImageVector?, text: String, tint: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .background(MaterialTheme.colorScheme.surfaceContainerHigh, CircleShape)
            .padding(horizontal = 12.dp, vertical = 7.dp),
    ) {
        icon?.let { Icon(it, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp)) }
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}

private class PostAction(val icon: ImageVector, @StringRes val label: Int, val onClick: () -> Unit)

private const val ACTIONS_PER_ROW = 2

@Composable
private fun PostActions(post: Post, onSave: () -> Unit) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val actions = listOfNotNull(
        PostAction(Icons.Rounded.Download, R.string.save, onSave),
        PostAction(Icons.Rounded.Share, R.string.share) {
            ShareCompat.IntentBuilder(context).setType("text/plain").setText(post.pageUrl).startChooser()
        },
        PostAction(Icons.Rounded.OpenInBrowser, R.string.open_in_browser) { uriHandler.openUri(post.pageUrl) },
        post.source?.takeIf { it.startsWith("http") }?.let { source ->
            PostAction(Icons.Rounded.Link, R.string.open_source) { uriHandler.openUri(source) }
        },
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        actions.chunked(ACTIONS_PER_ROW).forEach { rowActions ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                rowActions.forEach { ActionButton(it, Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun ActionButton(action: PostAction, modifier: Modifier = Modifier) {
    FilledTonalButton(onClick = action.onClick, contentPadding = ButtonDefaults.ButtonWithIconContentPadding, modifier = modifier) {
        Icon(action.icon, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
        Text(stringResource(action.label), modifier = Modifier.padding(start = ButtonDefaults.IconSpacing), maxLines = 1)
    }
}

@Composable
private fun ArtistCard(artist: Tag, source: String?, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.padding(14.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.tertiary))),
            ) {
                Text(
                    text = artist.displayName.take(1).uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimary,
                )
            }
            Column(Modifier.weight(1f)) {
                Text(artist.displayName, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = source ?: stringResource(R.string.category_artist),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = TagCategory.Artist.color)
        }
    }
}

@Composable
private fun FamilyBanner(post: Post, onOpenQuery: (String) -> Unit) {
    val (message, familyId) = when {
        post.hasChildren -> R.string.has_children to post.id
        post.parentId != null -> R.string.has_parent to post.parentId
        else -> return
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(MaterialTheme.colorScheme.primaryContainer)
            .padding(start = 16.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
    ) {
        Text(
            text = stringResource(message),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.weight(1f),
        )
        TextButton(onClick = { onOpenQuery("parent:$familyId") }) {
            Text(stringResource(R.string.view))
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 4.dp))
}

@Composable
private fun PostInformation(post: Post) {
    val context = LocalContext.current
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .padding(16.dp),
    ) {
        InformationRow(stringResource(R.string.info_id), post.id.toString())
        InformationRow(stringResource(R.string.info_rating), stringResource(post.rating.label))
        InformationRow(stringResource(R.string.info_size), stringResource(R.string.dimensions, post.width, post.height))
        val extension = post.fileExtension.uppercase()
        InformationRow(
            stringResource(R.string.info_file),
            post.fileSize?.let { stringResource(R.string.file_description, extension, Formatter.formatShortFileSize(context, it)) } ?: extension,
        )
        post.createdAt?.let {
            InformationRow(
                stringResource(R.string.info_uploaded),
                DateUtils.formatDateTime(
                    context,
                    it.toEpochMilli(),
                    DateUtils.FORMAT_SHOW_DATE or DateUtils.FORMAT_SHOW_YEAR or DateUtils.FORMAT_SHOW_TIME,
                ),
            )
        }
        post.source?.let { InformationRow(stringResource(R.string.info_source), it) }
    }
}

@Composable
private fun InformationRow(label: String, value: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(84.dp),
        )
        Text(text = value, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
    }
}
