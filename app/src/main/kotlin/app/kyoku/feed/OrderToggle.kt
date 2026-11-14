package app.kyoku.feed

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import app.kyoku.booru.PostOrder
import app.kyoku.ui.label
import app.kyoku.ui.theme.Square

@Composable
fun OrderToggle(order: PostOrder, onOrderChange: (PostOrder) -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    SingleChoiceSegmentedButtonRow(modifier) {
        PostOrder.entries.forEach { option ->
            SegmentedButton(
                selected = option == order,
                onClick = { onOrderChange(option) },
                shape = Square,
                icon = {},
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = colors.primary,
                    activeContentColor = colors.onPrimary,
                    activeBorderColor = colors.primary,
                    inactiveContainerColor = colors.surfaceContainer,
                    inactiveBorderColor = colors.surfaceContainerHigh,
                ),
                label = { Text(stringResource(option.label)) },
            )
        }
    }
}
