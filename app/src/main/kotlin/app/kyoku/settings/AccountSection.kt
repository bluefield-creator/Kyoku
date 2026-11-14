package app.kyoku.settings

import androidx.compose.animation.AnimatedContent
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import app.kyoku.R
import app.kyoku.booru.Booru
import app.kyoku.booru.Credentials

@Composable
internal fun AccountSection(
    booru: Booru,
    credentials: Credentials?,
    onSignIn: (Credentials) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SettingsSection(title = stringResource(R.string.settings_account), modifier = modifier) {
        SettingsCard {
            AnimatedContent(targetState = credentials, contentKey = { it != null }) { current ->
                if (current == null) {
                    SignInForm(booru = booru, onSignIn = onSignIn)
                } else {
                    SignedInRow(credentials = current, onSignOut = onSignOut)
                }
            }
        }
    }
}
