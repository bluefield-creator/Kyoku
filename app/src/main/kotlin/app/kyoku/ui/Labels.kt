package app.kyoku.ui

import androidx.annotation.StringRes
import app.kyoku.R
import app.kyoku.booru.PostOrder
import app.kyoku.booru.Rating
import app.kyoku.booru.TagCategory

@get:StringRes
val TagCategory.label: Int
    get() = when (this) {
        TagCategory.Artist -> R.string.category_artist
        TagCategory.Copyright -> R.string.category_copyright
        TagCategory.Character -> R.string.category_character
        TagCategory.General -> R.string.category_general
        TagCategory.Meta -> R.string.category_meta
    }

@get:StringRes
val Rating.label: Int
    get() = when (this) {
        Rating.General -> R.string.rating_general
        Rating.Sensitive -> R.string.rating_sensitive
        Rating.Questionable -> R.string.rating_questionable
        Rating.Explicit -> R.string.rating_explicit
    }

@get:StringRes
val PostOrder.label: Int
    get() = when (this) {
        PostOrder.Newest -> R.string.order_newest
        PostOrder.Popular -> R.string.order_popular
    }
