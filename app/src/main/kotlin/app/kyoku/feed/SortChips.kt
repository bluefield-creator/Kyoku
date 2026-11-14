package app.kyoku.feed

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.kyoku.booru.PostOrder
import app.kyoku.ui.label

@Composable
fun SortChips(order: PostOrder, onOrderChange: (PostOrder) -> Unit, modifier: Modifier = Modifier) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = modifier) {
        PostOrder.entries.forEach { option ->
            FilterChip(
                selected = option == order,
                onClick = { onOrderChange(option) },
                label = { Text(stringResource(option.label)) },
                leadingIcon = {
                    Icon(option.icon, contentDescription = null, modifier = Modifier.size(FilterChipDefaults.IconSize))
                },
                shape = CircleShape,
            )
        }
    }
}

private val PostOrder.icon: ImageVector
    get() = when (this) {
        PostOrder.Newest -> Icons.Rounded.Schedule
        PostOrder.Popular -> Icons.Rounded.LocalFireDepartment
    }
