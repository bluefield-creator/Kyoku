package app.kyoku.viewer

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.kyoku.R
import app.kyoku.booru.Post
import app.kyoku.booru.Vote

class SocialActions(
    val state: SocialState?,
    val onToggleFavorite: () -> Unit,
    val onVote: (Vote) -> Unit,
)

@Composable
fun rememberSocialActions(controller: SocialController, post: Post, onMessage: (String) -> Unit): SocialActions {
    val states by controller.states.collectAsStateWithLifecycle()
    val signedIn by controller.signedIn.collectAsStateWithLifecycle()
    val currentOnMessage by rememberUpdatedState(onMessage)
    val signInMessage = stringResource(R.string.sign_in_to_interact)
    val failureMessage = stringResource(R.string.social_failed)

    LaunchedEffect(controller, post.id, signedIn) { controller.load(post) }
    LaunchedEffect(controller, signInMessage, failureMessage) {
        controller.events.collect { event ->
            currentOnMessage(
                when (event) {
                    SocialEvent.SignInRequired -> signInMessage
                    is SocialEvent.Failed -> event.reason ?: failureMessage
                },
            )
        }
    }

    val state = states[post.id]
    return remember(controller, post, state) {
        SocialActions(
            state = state,
            onToggleFavorite = { controller.toggleFavorite(post) },
            onVote = { controller.vote(post, it) },
        )
    }
}
