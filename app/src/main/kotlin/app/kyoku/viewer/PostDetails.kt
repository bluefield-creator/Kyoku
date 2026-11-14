package app.kyoku.viewer

import android.content.Intent
import android.text.format.DateUtils
import android.text.format.Formatter
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.kyoku.R
import app.kyoku.booru.Post
import app.kyoku.booru.Tag
import app.kyoku.booru.TagCategory
import app.kyoku.ui.SquareIconButton
import app.kyoku.ui.label
import app.kyoku.ui.theme.KyokuTheme
import app.kyoku.ui.theme.Square
import java.text.NumberFormat

@Composable
fun PostDetails(
    post: Post,
    onOpenTag: (Tag) -> Unit,
    onOpenQuery: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        DragHandle()
        PostTitle(post)
        PostActions(post)
        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceContainerHigh)
        post.tagsIn(TagCategory.Artist).forEach { artist ->
            ArtistRow(artist = artist, source = post.source, onClick = { onOpenTag(artist) })
        }
        PostStats(post)
        FamilyBanner(post, onOpenQuery)
        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceContainerHigh)
        TagGroups(post = post, onTagClick = onOpenTag)
        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceContainerHigh)
        PostInformation(post)
    }
}

@Composable
private fun DragHandle() {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(top = 10.dp, bottom = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .width(36.dp)
                .height(4.dp)
                .background(KyokuTheme.gradients.accent),
        )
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

    Column(Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        post.createdAt?.let {
            Text(
                text = DateUtils.getRelativeTimeSpanString(it.toEpochMilli()).toString(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun PostActions(post: Post) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val share = {
        val intent = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, post.pageUrl)
        context.startActivity(Intent.createChooser(intent, null))
    }
    Row(
        horizontalArrangement = Arrangement.SpaceEvenly,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
    ) {
        SquareIconButton(Icons.Filled.OpenInBrowser, stringResource(R.string.open_in_browser), { uriHandler.openUri(post.pageUrl) })
        SquareIconButton(Icons.Filled.Share, stringResource(R.string.share), share)
        post.source?.takeIf { it.startsWith("http") }?.let { source ->
            SquareIconButton(Icons.Filled.Link, stringResource(R.string.open_source), { uriHandler.openUri(source) })
        }
    }
}

@Composable
private fun ArtistRow(artist: Tag, source: String?, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(40.dp)
                .background(KyokuTheme.gradients.accent),
        ) {
            Text(
                text = artist.displayName.take(1).uppercase(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onPrimary,
            )
        }
        Column(Modifier.weight(1f)) {
            Text(artist.displayName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            source?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
    }
}

@Composable
private fun PostStats(post: Post) {
    val numbers = NumberFormat.getIntegerInstance()
    val votes = post.upvotes + post.downvotes
    Row(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
    ) {
        Stat(numbers.format(post.favorites), stringResource(R.string.favorites))
        Stat(numbers.format(post.score), stringResource(R.string.points))
        if (votes > 0) {
            Text(
                text = stringResource(R.string.upvoted, post.upvotes * 100 / votes),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun Stat(value: String, label: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(value, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Text(stringResource(message), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Button(onClick = { onOpenQuery("parent:$familyId") }, shape = Square) {
            Text(stringResource(R.string.view))
        }
    }
}

@Composable
private fun PostInformation(post: Post) {
    val context = LocalContext.current
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(16.dp),
    ) {
        Text(stringResource(R.string.information), style = MaterialTheme.typography.titleSmall)
        InformationRow(stringResource(R.string.info_id), post.id.toString())
        InformationRow(stringResource(R.string.info_rating), stringResource(post.rating.label))
        InformationRow(stringResource(R.string.info_size), stringResource(R.string.dimensions, post.width, post.height))
        InformationRow(
            stringResource(R.string.info_file),
            stringResource(R.string.file_description, post.fileExtension.uppercase(), Formatter.formatShortFileSize(context, post.fileSize)),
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
            modifier = Modifier.width(88.dp),
        )
        Text(text = value, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
    }
}
