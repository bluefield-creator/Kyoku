package app.kyoku.settings

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.kyoku.R
import app.kyoku.booru.Booru

@Composable
internal fun SourceSection(
    boorus: List<Booru>,
    selectedId: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    SettingsSection(title = stringResource(R.string.settings_source), modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.selectableGroup()) {
            boorus.forEach { booru ->
                SourceTile(name = booru.name, selected = booru.id == selectedId, onClick = { onSelect(booru.id) })
            }
        }
    }
}

@Composable
private fun SourceTile(name: String, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val container by animateColorAsState(if (selected) colors.primaryContainer else colors.surfaceContainerHigh)
    val content by animateColorAsState(if (selected) colors.onPrimaryContainer else colors.onSurface)
    Surface(
        selected = selected,
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = container,
        contentColor = content,
        modifier = Modifier
            .fillMaxWidth()
            .semantics { role = Role.RadioButton },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.padding(start = 14.dp, top = 14.dp, bottom = 14.dp, end = 8.dp),
        ) {
            GradientAvatar { Text(name.take(1).uppercase(), style = MaterialTheme.typography.titleMedium) }
            Text(name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            RadioButton(selected = selected, onClick = null, modifier = Modifier.padding(end = 8.dp))
        }
    }
}
