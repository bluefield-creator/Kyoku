package app.kyoku.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.kyoku.BuildConfig
import app.kyoku.R

@Composable
internal fun AboutSection(booruName: String, modifier: Modifier = Modifier) {
    val secondary = MaterialTheme.colorScheme.onSurfaceVariant
    SettingsSection(title = stringResource(R.string.settings_about), modifier = modifier) {
        SettingsCard {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(stringResource(R.string.app_name), style = MaterialTheme.typography.titleMedium)
                Text(
                    text = stringResource(R.string.about_version, BuildConfig.VERSION_NAME),
                    style = MaterialTheme.typography.bodyMedium,
                    color = secondary,
                )
                Text(
                    text = stringResource(R.string.about_source, booruName),
                    style = MaterialTheme.typography.bodyMedium,
                    color = secondary,
                )
            }
        }
    }
}
