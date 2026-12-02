package app.kyoku.feed

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.ImageSearch
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.kyoku.R
import app.kyoku.http.BotCheckException

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun FeedFooter(state: FeedState, onRetry: () -> Unit, onOpenSiteCheck: (String) -> Unit, modifier: Modifier = Modifier) {
    val isFirstPage = state.posts.isEmpty()
    val error = state.error
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = if (isFirstPage) 320.dp else 96.dp),
    ) {
        when {
            state.isLoading -> LoadingIndicator(Modifier.size(if (isFirstPage) 64.dp else 40.dp))
            error is BotCheckException && isFirstPage -> FeedMessage(
                icon = Icons.Rounded.VerifiedUser,
                title = stringResource(R.string.site_check_title),
                body = stringResource(R.string.site_check_body, error.url.host),
                actionLabel = stringResource(R.string.site_check_open),
                onAction = { onOpenSiteCheck(error.url.toString()) },
            )
            error != null && isFirstPage -> FeedMessage(
                icon = Icons.Rounded.CloudOff,
                title = stringResource(R.string.load_failed),
                body = error.message,
                actionLabel = stringResource(R.string.retry),
                onAction = onRetry,
            )
            state.endReached && isFirstPage -> FeedMessage(
                icon = Icons.Rounded.ImageSearch,
                title = stringResource(R.string.no_posts),
                body = stringResource(R.string.no_posts_hint),
            )
        }
    }
}

@Composable
private fun FeedMessage(
    icon: ImageVector,
    title: String,
    body: String?,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(horizontal = 32.dp),
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(40.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        body?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
        if (actionLabel != null && onAction != null) {
            FilledTonalButton(onClick = onAction, modifier = Modifier.padding(top = 8.dp)) {
                Text(actionLabel)
            }
        }
    }
}
