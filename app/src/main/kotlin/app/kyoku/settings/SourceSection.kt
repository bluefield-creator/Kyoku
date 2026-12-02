package app.kyoku.settings

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.kyoku.R
import app.kyoku.booru.Booru
import app.kyoku.store.CustomSource

@Composable
internal fun SourceSection(
    boorus: List<Booru>,
    selectedId: String,
    onSelect: (String) -> Unit,
    probeSource: suspend (CustomSource) -> Unit,
    onAddSource: (CustomSource) -> Unit,
    onCheckSource: (url: String, source: CustomSource) -> Unit,
    onRemoveSource: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var isAdding by remember { mutableStateOf(false) }
    var removing by remember { mutableStateOf<Booru?>(null) }

    SettingsSection(title = stringResource(R.string.settings_source), modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.selectableGroup()) {
            boorus.forEach { booru ->
                SourceTile(
                    name = booru.name,
                    selected = booru.id == selectedId,
                    onClick = { onSelect(booru.id) },
                    onRemove = if (booru.id.isCustomSourceId) ({ removing = booru }) else null,
                )
            }
            AddSiteTile(onClick = { isAdding = true })
        }
    }

    if (isAdding) {
        AddSiteSheet(
            probe = probeSource,
            onAdded = {
                isAdding = false
                onAddSource(it)
            },
            onNeedsCheck = { url, source ->
                isAdding = false
                onCheckSource(url, source)
            },
            onDismiss = { isAdding = false },
        )
    }
    removing?.let { booru ->
        AlertDialog(
            onDismissRequest = { removing = null },
            title = { Text(stringResource(R.string.remove_site_title, booru.name)) },
            text = { Text(stringResource(R.string.remove_site_body)) },
            confirmButton = {
                TextButton(onClick = {
                    removing = null
                    onRemoveSource(booru.id)
                }) { Text(stringResource(R.string.remove)) }
            },
            dismissButton = {
                TextButton(onClick = { removing = null }) { Text(stringResource(R.string.cancel)) }
            },
        )
    }
}

@Composable
private fun SourceTile(name: String, selected: Boolean, onClick: () -> Unit, onRemove: (() -> Unit)?) {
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
            if (onRemove != null) {
                IconButton(onClick = onRemove) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = stringResource(R.string.remove_site, name))
                }
            }
            RadioButton(selected = selected, onClick = null, modifier = Modifier.padding(end = 8.dp))
        }
    }
}

@Composable
private fun AddSiteTile(onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
        ) {
            Icon(Icons.Rounded.Add, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text(stringResource(R.string.settings_add_site), style = MaterialTheme.typography.titleMedium)
        }
    }
}
