package app.kyoku.viewer

import app.kyoku.booru.Post
import app.kyoku.booru.Social
import app.kyoku.booru.SocialStatus
import app.kyoku.booru.Vote
import kotlinx.coroutines.CompletableDeferred
import java.io.IOException

internal class FakeSocial(var server: SocialStatus = SocialStatus()) : Social {
    val calls = mutableListOf<String>()
    var failure: IOException? = null
    var statusFailure: IOException? = null
    var gate: CompletableDeferred<Unit>? = null

    override suspend fun status(post: Post): SocialStatus {
        calls += "status"
        statusFailure?.let { throw it }
        return server
    }

    override suspend fun setFavorite(post: Post, favorite: Boolean) {
        calls += "favorite:$favorite"
        awaitRequest()
        val vote = if (favorite && server.vote == Vote.None) Vote.Up else server.vote
        server = SocialStatus(favorited = favorite, vote = vote)
    }

    override suspend fun vote(post: Post, vote: Vote) {
        calls += "vote:$vote"
        awaitRequest()
        server = server.copy(vote = vote)
    }

    private suspend fun awaitRequest() {
        gate?.await()
        failure?.let { throw it }
    }
}
