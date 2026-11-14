package app.kyoku.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

@Immutable
data class KyokuGradients(
    val accent: Brush,
    val header: Brush,
    val scrim: Brush,
    val viewerTop: Brush,
)

internal fun kyokuGradients(background: Color) = KyokuGradients(
    accent = Brush.linearGradient(listOf(KyokuColors.Cornflower, KyokuColors.Periwinkle)),
    header = Brush.verticalGradient(listOf(background, background.copy(alpha = 0.92f), background.copy(alpha = 0f))),
    scrim = Brush.verticalGradient(listOf(Color.Transparent, KyokuColors.Abyss.copy(alpha = 0.9f))),
    viewerTop = Brush.verticalGradient(listOf(KyokuColors.Abyss.copy(alpha = 0.75f), Color.Transparent)),
)

internal val LocalKyokuGradients = staticCompositionLocalOf { kyokuGradients(KyokuColors.Navy) }
