package app.kyoku.tag

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.kyoku.R
import app.kyoku.booru.PostOrder
import app.kyoku.booru.TagProfile
import app.kyoku.feed.OrderToggle
import app.kyoku.ui.label
import app.kyoku.ui.theme.KyokuTheme
import app.kyoku.ui.theme.color
import java.text.NumberFormat

@Composable
fun TagHeader(
    profile: TagProfile,
    order: PostOrder,
    onOrderChange: (PostOrder) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tag = profile.tag
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
    ) {
        Text(
            text = tag.displayName,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.headlineMedium.copy(
                brush = KyokuTheme.gradients.accent,
                fontWeight = FontWeight.Black,
            ),
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        Text(
            text = listOfNotNull(
                stringResource(tag.category.label),
                profile.postCount?.let {
                    pluralStringResource(R.plurals.post_count, it, NumberFormat.getIntegerInstance().format(it))
                },
            ).joinToString(" · "),
            style = MaterialTheme.typography.labelLarge,
            color = tag.category.color,
        )
        if (profile.otherNames.isNotEmpty()) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                contentPadding = PaddingValues(horizontal = 16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                items(profile.otherNames) { name -> OtherName(name) }
            }
        }
        OrderToggle(order = order, onOrderChange = onOrderChange, modifier = Modifier.padding(top = 6.dp))
    }
}

@Composable
private fun OtherName(name: String) {
    Text(
        text = name,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .border(1.dp, MaterialTheme.colorScheme.outline)
            .padding(horizontal = 10.dp, vertical = 5.dp),
    )
}
