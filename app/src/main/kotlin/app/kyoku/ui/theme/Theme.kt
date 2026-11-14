package app.kyoku.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember

@Composable
fun KyokuTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val colors = if (darkTheme) DarkColors else LightColors
    val gradients = remember(colors) { kyokuGradients(colors.background) }
    CompositionLocalProvider(LocalKyokuGradients provides gradients) {
        MaterialTheme(colorScheme = colors, shapes = KyokuShapes, content = content)
    }
}

object KyokuTheme {
    val gradients: KyokuGradients
        @Composable @ReadOnlyComposable get() = LocalKyokuGradients.current
}
