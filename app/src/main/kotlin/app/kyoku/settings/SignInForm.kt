package app.kyoku.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import app.kyoku.R
import app.kyoku.booru.Booru
import app.kyoku.booru.Credentials

@Composable
internal fun SignInForm(booru: Booru, onSignIn: (Credentials) -> Unit, modifier: Modifier = Modifier) {
    val fields = booru.accountFields
    var user by rememberSaveable(booru.id) { mutableStateOf("") }
    var key by rememberSaveable(booru.id) { mutableStateOf("") }
    var keyVisible by rememberSaveable(booru.id) { mutableStateOf(false) }
    val canSignIn = user.isNotBlank() && key.isNotBlank()
    val signIn = {
        if (canSignIn) {
            onSignIn(Credentials(user.trim(), key.trim()))
            user = ""
            key = ""
            keyVisible = false
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = modifier) {
        if (booru.requiresAccount) ApiKeyNotice(booruName = booru.name)
        if (booru.social != null) SocialHint()
        CredentialField(
            value = user,
            onValueChange = { user = it },
            label = stringResource(fields.userLabel),
            icon = Icons.Rounded.Person,
            keyboardOptions = KeyboardOptions(keyboardType = fields.userKeyboard, imeAction = ImeAction.Next),
        )
        CredentialField(
            value = key,
            onValueChange = { key = it },
            label = stringResource(R.string.account_api_key),
            icon = Icons.Rounded.Key,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done,
                autoCorrectEnabled = false,
            ),
            keyboardActions = KeyboardActions(onDone = { signIn() }),
            visualTransformation = if (keyVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { keyVisible = !keyVisible }) {
                    Icon(
                        imageVector = if (keyVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                        contentDescription = stringResource(if (keyVisible) R.string.account_hide_key else R.string.account_show_key),
                    )
                }
            },
        )
        Text(
            text = stringResource(fields.keyHelp),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        Button(
            onClick = signIn,
            enabled = canSignIn,
            contentPadding = ButtonDefaults.ButtonWithIconContentPadding,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Icon(Icons.AutoMirrored.Rounded.Login, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
            Text(stringResource(R.string.account_sign_in), modifier = Modifier.padding(start = ButtonDefaults.IconSpacing))
        }
    }
}

@Composable
private fun SocialHint() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(horizontal = 4.dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.Favorite,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.size(18.dp),
        )
        Text(
            text = stringResource(R.string.account_social_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
