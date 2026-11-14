package app.kyoku.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import app.kyoku.booru.TagCategory

@Immutable
data class TagColors(
    val artist: Color,
    val copyright: Color,
    val character: Color,
    val general: Color,
    val meta: Color,
)

internal val DarkTagColors = TagColors(
    artist = Color(0xFFFF8A80),
    copyright = Color(0xFFD59CFF),
    character = Color(0xFF7EE0A1),
    general = Color(0xFF8FB8FF),
    meta = Color(0xFFFFC36B),
)

internal val LightTagColors = TagColors(
    artist = Color(0xFFC62828),
    copyright = Color(0xFF8E24AA),
    character = Color(0xFF1B8A4A),
    general = Color(0xFF2F5FD0),
    meta = Color(0xFFB26A00),
)

internal val LocalTagColors = staticCompositionLocalOf { DarkTagColors }

val TagCategory.color: Color
    @Composable @ReadOnlyComposable get() = with(LocalTagColors.current) {
        when (this@color) {
            TagCategory.Artist -> artist
            TagCategory.Copyright -> copyright
            TagCategory.Character -> character
            TagCategory.General -> general
            TagCategory.Meta -> meta
        }
    }
