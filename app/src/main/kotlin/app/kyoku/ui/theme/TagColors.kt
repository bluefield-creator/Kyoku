package app.kyoku.ui.theme

import androidx.compose.ui.graphics.Color
import app.kyoku.booru.TagCategory

val TagCategory.color: Color
    get() = when (this) {
        TagCategory.Artist -> KyokuColors.Coral
        TagCategory.Copyright -> KyokuColors.Lilac
        TagCategory.Character -> KyokuColors.Mint
        TagCategory.General -> KyokuColors.Cornflower
        TagCategory.Meta -> KyokuColors.Amber
    }
