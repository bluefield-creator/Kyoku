package app.kyoku.viewer

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.kyoku.R
import app.kyoku.booru.Post
import app.kyoku.booru.Tag
import app.kyoku.booru.TagCategory
import app.kyoku.ui.label
import app.kyoku.ui.theme.color

@Composable
fun TagGroups(post: Post, onTagClick: (Tag) -> Unit, modifier: Modifier = Modifier) {
    var expanded by rememberSaveable { mutableStateOf(true) }
    Column(modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded }
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Icon(if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown, contentDescription = null)
            Text(
                text = pluralStringResource(R.plurals.tag_count, post.tags.size, post.tags.size),
                style = MaterialTheme.typography.titleSmall,
            )
        }
        AnimatedVisibility(expanded) {
            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
            ) {
                TagCategory.entries.forEach { category ->
                    val tags = post.tagsIn(category)
                    if (tags.isNotEmpty()) TagGroup(category, tags, onTagClick)
                }
            }
        }
    }
}

@Composable
private fun TagGroup(category: TagCategory, tags: List<Tag>, onTagClick: (Tag) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(category.label).uppercase(),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = category.color,
        )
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
            .background(tag.category.color.copy(alpha = 0.14f))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
    )
}
