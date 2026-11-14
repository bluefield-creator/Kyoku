package app.kyoku.booru.danbooru

import app.kyoku.booru.Rating

internal fun ratingOf(code: String?): Rating = when (code) {
    "g" -> Rating.General
    "s" -> Rating.Sensitive
    "q" -> Rating.Questionable
    else -> Rating.Explicit
}

internal val Rating.code: String
    get() = when (this) {
        Rating.General -> "g"
        Rating.Sensitive -> "s"
        Rating.Questionable -> "q"
        Rating.Explicit -> "e"
    }

internal fun ratingFilterOf(ratings: Set<Rating>): String =
    if (ratings.isEmpty() || ratings.size == Rating.entries.size) {
        ""
    } else {
        Rating.entries
            .filter(ratings::contains)
            .joinToString(separator = ",", prefix = "rating:", transform = Rating::code)
    }
