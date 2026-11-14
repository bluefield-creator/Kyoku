package app.kyoku.booru

interface Social {
    suspend fun status(post: Post): SocialStatus

    suspend fun setFavorite(post: Post, favorite: Boolean)

    suspend fun vote(post: Post, vote: Vote)
}

data class SocialStatus(val favorited: Boolean = false, val vote: Vote = Vote.None)

enum class Vote { Up, Down, None }
