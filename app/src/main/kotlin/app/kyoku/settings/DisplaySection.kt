package app.kyoku.settings

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import app.kyoku.R
import app.kyoku.store.DisplaySettings
import app.kyoku.store.GridDensity
import app.kyoku.store.ImageQuality
import app.kyoku.store.ThumbnailQuality

@Composable
internal fun DisplaySection(display: DisplaySettings, onChange: (DisplaySettings) -> Unit, modifier: Modifier = Modifier) {
    SettingsSection(title = stringResource(R.string.settings_display), modifier = modifier) {
        SettingsCard {
            ChoiceRow(
                title = R.string.display_grid_size,
                options = GridDensity.entries,
                selected = display.gridDensity,
                label = GridDensity::label,
                onSelect = { onChange(display.copy(gridDensity = it)) },
            )
            ChoiceRow(
                title = R.string.display_thumbnails,
                hint = R.string.display_thumbnails_hint,
                options = ThumbnailQuality.entries,
                selected = display.thumbnailQuality,
                label = ThumbnailQuality::label,
                onSelect = { onChange(display.copy(thumbnailQuality = it)) },
            )
            ChoiceRow(
                title = R.string.display_full_view,
                hint = R.string.display_full_view_hint,
                options = ImageQuality.entries,
                selected = display.imageQuality,
                label = ImageQuality::label,
                onSelect = { onChange(display.copy(imageQuality = it)) },
            )
        }
    }
}

@Composable
internal fun VideoSection(display: DisplaySettings, onChange: (DisplaySettings) -> Unit, modifier: Modifier = Modifier) {
    SettingsSection(title = stringResource(R.string.settings_video), modifier = modifier) {
        SettingsCard {
            SwitchRow(
                title = R.string.video_autoplay,
                checked = display.autoplayVideos,
                onCheckedChange = { onChange(display.copy(autoplayVideos = it)) },
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            SwitchRow(
                title = R.string.video_start_muted,
                checked = display.startMuted,
                onCheckedChange = { onChange(display.copy(startMuted = it)) },
            )
        }
    }
}

@Composable
private fun <T> ChoiceRow(
    @StringRes title: Int,
    options: List<T>,
    selected: T,
    label: (T) -> Int,
    onSelect: (T) -> Unit,
    @StringRes hint: Int? = null,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(title), style = MaterialTheme.typography.bodyLarge)
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            options.forEachIndexed { index, option ->
                SegmentedButton(
                    selected = option == selected,
                    onClick = { onSelect(option) },
                    shape = SegmentedButtonDefaults.itemShape(index, options.size),
                ) {
                    Text(stringResource(label(option)))
                }
            }
        }
        if (hint != null) {
            Text(
                text = stringResource(hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SwitchRow(@StringRes title: Int, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange),
    ) {
        Text(stringResource(title), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = null)
    }
}

private val GridDensity.label: Int
    get() = when (this) {
        GridDensity.Compact -> R.string.display_grid_small
        GridDensity.Comfortable -> R.string.display_grid_medium
        GridDensity.Large -> R.string.display_grid_large
    }

private val ThumbnailQuality.label: Int
    get() = when (this) {
        ThumbnailQuality.Standard -> R.string.display_quality_standard
        ThumbnailQuality.High -> R.string.display_quality_high
    }

private val ImageQuality.label: Int
    get() = when (this) {
        ImageQuality.Balanced -> R.string.display_quality_balanced
        ImageQuality.Original -> R.string.display_quality_original
    }
