package app.kyoku.tag

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.kyoku.R
import app.kyoku.booru.PostOrder
import app.kyoku.booru.TagCategory
import app.kyoku.booru.TagProfile
import app.kyoku.feed.SortChips
import app.kyoku.ui.label
import app.kyoku.ui.theme.color
import coil3.compose.AsyncImage
import java.text.NumberFormat

private val HeroShape = RoundedCornerShape(28.dp)

@Composable
fun TagHeader(
    profile: TagProfile,
    backdropUrl: String?,
    order: PostOrder,
    onOrderChange: (PostOrder) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tag = profile.tag
    val container = MaterialTheme.colorScheme.surfaceContainer
    Box(
        modifier
            .fillMaxWidth()
            .padding(bottom = 6.dp)
            .clip(HeroShape)
            .background(container),
    ) {
        backdropUrl?.let {
            AsyncImage(
                model = it,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .blur(40.dp)
                    .graphicsLayer { alpha = 0.6f },
            )
        }
        Box(
            Modifier
                .matchParentSize()
                .background(Brush.verticalGradient(listOf(Color.Transparent, container.copy(alpha = 0.92f)))),
        )
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 24.dp),
        ) {
            CategoryPill(tag.category)
            Text(
                text = tag.displayName,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.headlineLarge,
            )
            profile.postCount?.let {
                Text(
                    text = pluralStringResource(R.plurals.post_count, it, NumberFormat.getIntegerInstance().format(it)),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (profile.otherNames.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    maxLines = 2,
                ) {
                    profile.otherNames.forEach { OtherName(it) }
                }
            }
            SortChips(order = order, onOrderChange = onOrderChange, modifier = Modifier.padding(top = 4.dp))
        }
    }
}

@Composable
private fun CategoryPill(category: TagCategory) {
    Text(
        text = stringResource(category.label),
        style = MaterialTheme.typography.labelMedium,
        color = category.color,
        modifier = Modifier
            .background(category.color.copy(alpha = 0.16f), CircleShape)
            .padding(horizontal = 12.dp, vertical = 4.dp),
    )
}

@Composable
private fun OtherName(name: String) {
    Text(
        text = name,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), CircleShape)
            .padding(horizontal = 12.dp, vertical = 5.dp),
    )
}
