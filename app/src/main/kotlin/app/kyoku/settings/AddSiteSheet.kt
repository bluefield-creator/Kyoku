package app.kyoku.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import app.kyoku.R
import app.kyoku.http.BotCheckException
import app.kyoku.http.HttpStatusException
import app.kyoku.http.MalformedResponseException
import app.kyoku.store.CustomSource
import kotlinx.coroutines.launch
import java.io.IOException

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AddSiteSheet(
    probe: suspend (CustomSource) -> Unit,
    onAdded: (CustomSource) -> Unit,
    onNeedsCheck: (url: String, source: CustomSource) -> Unit,
    onDismiss: () -> Unit,
) {
    var address by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var isChecking by remember { mutableStateOf(false) }
    var problem by remember { mutableStateOf<Int?>(null) }
    val scope = rememberCoroutineScope()

    val add: () -> Unit = add@{
        val source = customSourceOf(address, name)
        if (source == null) {
            problem = R.string.add_site_invalid
            return@add
        }
        isChecking = true
        problem = null
        scope.launch {
            problem = try {
                probe(source)
                null
            } catch (error: BotCheckException) {
                isChecking = false
                onNeedsCheck(error.url.toString(), source)
                return@launch
            } catch (error: MalformedResponseException) {
                R.string.add_site_not_danbooru
            } catch (error: IOException) {
                if (error.cause is HttpStatusException) R.string.add_site_not_danbooru else R.string.add_site_unreachable
            }
            isChecking = false
            if (problem == null) onAdded(source)
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .navigationBarsPadding()
                .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
        ) {
            Text(stringResource(R.string.add_site_title), style = MaterialTheme.typography.titleLarge)
            Text(
                text = stringResource(R.string.add_site_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedTextField(
                value = address,
                onValueChange = {
                    address = it
                    problem = null
                },
                label = { Text(stringResource(R.string.add_site_address)) },
                placeholder = { Text(stringResource(R.string.add_site_address_example)) },
                singleLine = true,
                isError = problem != null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(stringResource(R.string.add_site_name)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { if (!isChecking) add() }),
                modifier = Modifier.fillMaxWidth(),
            )
            AnimatedVisibility(visible = problem != null) {
                Text(
                    text = problem?.let { stringResource(it) }.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                )
            }
            Button(onClick = add, enabled = !isChecking && address.isNotBlank(), modifier = Modifier.fillMaxWidth()) {
                if (isChecking) {
                    CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                } else {
                    Text(stringResource(R.string.add_site_add))
                }
            }
        }
    }
}
