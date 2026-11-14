package app.kyoku.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

object KyokuColors {
    val Mist = Color(0xFFEAF3FF)
    val Sky = Color(0xFFB9D9FF)
    val Cornflower = Color(0xFF7FB2F0)
    val Azure = Color(0xFF4A8FE0)
    val Periwinkle = Color(0xFF9DA8F5)
    val Indigo = Color(0xFF6C78E0)
    val Abyss = Color(0xFF080D14)
    val Navy = Color(0xFF0D1520)
    val Harbor = Color(0xFF1C3A5E)
    val Slate = Color(0xFF16212F)
    val SlateHigh = Color(0xFF1F2D3F)
    val Steel = Color(0xFFA9BCD4)
    val Frost = Color(0xFFF4F8FD)
    val Ice = Color(0xFFDCE9F9)
    val Ink = Color(0xFF0B2A4A)
    val Coral = Color(0xFFF2A7A7)
    val Lilac = Color(0xFFCDB0F5)
    val Mint = Color(0xFF9FDDBB)
    val Amber = Color(0xFFF2D196)
}

internal val DarkColors = darkColorScheme(
    primary = KyokuColors.Cornflower,
    onPrimary = KyokuColors.Abyss,
    primaryContainer = KyokuColors.Harbor,
    onPrimaryContainer = KyokuColors.Sky,
    secondary = KyokuColors.Sky,
    onSecondary = KyokuColors.Abyss,
    tertiary = KyokuColors.Periwinkle,
    onTertiary = KyokuColors.Abyss,
    background = KyokuColors.Navy,
    onBackground = KyokuColors.Mist,
    surface = KyokuColors.Navy,
    onSurface = KyokuColors.Mist,
    surfaceVariant = KyokuColors.Slate,
    onSurfaceVariant = KyokuColors.Steel,
    surfaceContainer = KyokuColors.Slate,
    surfaceContainerHigh = KyokuColors.SlateHigh,
    inverseSurface = KyokuColors.Mist,
    inverseOnSurface = KyokuColors.Navy,
    outline = KyokuColors.Harbor,
)

internal val LightColors = lightColorScheme(
    primary = KyokuColors.Azure,
    onPrimary = Color.White,
    primaryContainer = KyokuColors.Sky,
    onPrimaryContainer = KyokuColors.Ink,
    secondary = KyokuColors.Cornflower,
    onSecondary = KyokuColors.Ink,
    tertiary = KyokuColors.Indigo,
    onTertiary = Color.White,
    background = KyokuColors.Frost,
    onBackground = KyokuColors.Navy,
    surface = KyokuColors.Frost,
    onSurface = KyokuColors.Navy,
    surfaceVariant = KyokuColors.Mist,
    onSurfaceVariant = KyokuColors.Harbor,
    surfaceContainer = KyokuColors.Mist,
    surfaceContainerHigh = KyokuColors.Ice,
    inverseSurface = KyokuColors.Navy,
    inverseOnSurface = KyokuColors.Mist,
    outline = KyokuColors.Steel,
)
