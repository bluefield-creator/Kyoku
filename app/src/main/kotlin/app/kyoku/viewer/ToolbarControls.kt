package app.kyoku.viewer

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import app.kyoku.R
import app.kyoku.booru.Vote
import app.kyoku.ui.theme.DarkColors

private val FavoriteTint = DarkColors.tertiary
private val UpvoteTint = DarkColors.primary
private val DownvoteTint = DarkColors.error
private const val PRESSED_SCALE = 0.86f
private const val TINT_MILLIS = 150

@Composable
fun FavoriteToggle(favorited: Boolean, count: String?, onToggle: () -> Unit) {
    ToolbarToggle(checked = favorited, onToggle = onToggle) {
        Crossfade(targetState = favorited, animationSpec = tween(TINT_MILLIS)) { isFavorited ->
            ToggleIcon(
                icon = if (isFavorited) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                description = stringResource(R.string.favorite),
                checked = favorited,
                checkedTint = FavoriteTint,
            )
        }
        count?.let { Count(it, Modifier.padding(start = 4.dp)) }
    }
}

@Composable
fun VoteControls(score: String, vote: Vote, onVote: (Vote) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        ToolbarToggle(checked = vote == Vote.Up, onToggle = { onVote(Vote.Up) }) {
            ToggleIcon(Icons.Rounded.ArrowUpward, stringResource(R.string.upvote), vote == Vote.Up, UpvoteTint)
        }
        Count(score)
        ToolbarToggle(checked = vote == Vote.Down, onToggle = { onVote(Vote.Down) }) {
            ToggleIcon(Icons.Rounded.ArrowDownward, stringResource(R.string.downvote), vote == Vote.Down, DownvoteTint)
        }
    }
}

@Composable
private fun ToolbarToggle(
    checked: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) PRESSED_SCALE else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .toggleable(
                value = checked,
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                role = Role.Checkbox,
                onValueChange = { onToggle() },
            )
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .padding(horizontal = 12.dp),
        content = content,
    )
}

@Composable
private fun ToggleIcon(icon: ImageVector, description: String, checked: Boolean, checkedTint: Color) {
    val tint by animateColorAsState(
        targetValue = if (checked) checkedTint else LocalContentColor.current,
        animationSpec = tween(TINT_MILLIS),
    )
    Icon(icon, contentDescription = description, tint = tint, modifier = Modifier.size(24.dp))
}

@Composable
private fun Count(text: String, modifier: Modifier = Modifier) {
    AnimatedContent(
        targetState = text,
        transitionSpec = {
            (slideInVertically { it / 2 } + fadeIn()) togetherWith (slideOutVertically { -it / 2 } + fadeOut())
        },
        modifier = modifier,
    ) {
        Text(it, style = MaterialTheme.typography.labelLarge)
    }
}
