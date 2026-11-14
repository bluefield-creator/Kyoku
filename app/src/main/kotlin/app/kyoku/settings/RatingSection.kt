package app.kyoku.settings

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.kyoku.R
import app.kyoku.booru.Rating
import app.kyoku.ui.label
import kotlinx.coroutines.delay

private const val WARNING_MILLIS = 1_800L

@Composable
internal fun RatingSection(selected: Set<Rating>, onChange: (Set<Rating>) -> Unit, modifier: Modifier = Modifier) {
    var lastRatingTapped by remember { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current

    LaunchedEffect(lastRatingTapped) {
        if (lastRatingTapped) {
            delay(WARNING_MILLIS)
            lastRatingTapped = false
        }
    }

    SettingsSection(title = stringResource(R.string.settings_content), modifier = modifier) {
        SettingsCard {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Rating.entries.forEach { rating ->
                    RatingChip(
                        rating = rating,
                        selected = rating in selected,
                        onClick = {
                            if (selected.size == 1 && rating in selected) {
                                lastRatingTapped = true
                                haptics.performHapticFeedback(HapticFeedbackType.Reject)
                            } else {
                                onChange(if (rating in selected) selected - rating else selected + rating)
                            }
                        },
                    )
                }
            }
            RatingHint(warning = lastRatingTapped)
        }
    }
}

@Composable
private fun RatingChip(rating: Rating, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(stringResource(rating.label)) },
        leadingIcon = if (selected) {
            { Icon(Icons.Rounded.Done, contentDescription = null, modifier = Modifier.size(FilterChipDefaults.IconSize)) }
        } else {
            null
        },
        shape = CircleShape,
        modifier = Modifier.animateContentSize(),
    )
}

@Composable
private fun RatingHint(warning: Boolean) {
    val colors = MaterialTheme.colorScheme
    val color by animateColorAsState(if (warning) colors.tertiary else colors.onSurfaceVariant)
    Text(
        text = stringResource(if (warning) R.string.settings_content_last else R.string.settings_content_hint),
        style = MaterialTheme.typography.bodyMedium,
        color = color,
    )
}
