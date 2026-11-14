package app.kyoku.viewer

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.kyoku.booru.Post
import app.kyoku.booru.Tag
import app.kyoku.booru.TagCategory
import app.kyoku.ui.label
import app.kyoku.ui.theme.color

@Composable
fun TagGroups(post: Post, onTagClick: (Tag) -> Unit, modifier: Modifier = Modifier) {
    Column(verticalArrangement = Arrangement.spacedBy(18.dp), modifier = modifier) {
        TagCategory.entries.forEach { category ->
            val tags = post.tagsIn(category)
            if (tags.isNotEmpty()) TagGroup(category, tags, onTagClick)
        }
    }
}

@Composable
private fun TagGroup(category: TagCategory, tags: List<Tag>, onTagClick: (Tag) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                Modifier
                    .size(8.dp)
                    .background(category.color, CircleShape),
            )
            Text(stringResource(category.label), style = MaterialTheme.typography.titleSmall)
            Text(
                text = tags.size.toString(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            tags.forEach { tag -> TagChip(tag, onClick = { onTagClick(tag) }) }
        }
    }
}

@Composable
private fun TagChip(tag: Tag, onClick: () -> Unit) {
    Text(
        text = tag.displayName,
        style = MaterialTheme.typography.labelLarge,
        color = tag.category.color,
        modifier = Modifier
            .clip(CircleShape)
            .background(tag.category.color.copy(alpha = 0.14f))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
    )
}
