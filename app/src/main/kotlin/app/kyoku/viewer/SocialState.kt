package app.kyoku.viewer

import app.kyoku.booru.SocialStatus
import app.kyoku.booru.Vote

data class SocialState(val loaded: SocialStatus, val current: SocialStatus = loaded) {
    val scoreDelta: Int
        get() = current.vote.points - loaded.vote.points

    val favoritesDelta: Int
        get() = current.favorited.compareTo(loaded.favorited)
}

sealed interface SocialEvent {
    data object SignInRequired : SocialEvent

    data class Failed(val reason: String?) : SocialEvent
}

private val Vote.points: Int
    get() = when (this) {
        Vote.Up -> 1
        Vote.Down -> -1
        Vote.None -> 0
    }
