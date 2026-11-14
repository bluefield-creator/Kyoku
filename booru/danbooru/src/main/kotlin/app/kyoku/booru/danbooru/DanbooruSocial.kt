package app.kyoku.booru.danbooru

import app.kyoku.booru.Post
import app.kyoku.booru.Social
import app.kyoku.booru.SocialStatus
import app.kyoku.booru.Vote
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import java.io.IOException

@Serializable
internal data class DanbooruFavorite(val id: Long)

@Serializable
internal data class DanbooruPostVote(val id: Long, val score: Int)

internal class DanbooruSocial(private val api: DanbooruApi) : Social {
    override suspend fun status(post: Post): SocialStatus {
        val user = signedInUser()
        return coroutineScope {
            val favorited = async { isFavorited(post, user) }
            val vote = async { currentVote(post, user) }
            SocialStatus(favorited = favorited.await(), vote = vote.await()?.let(::voteOf) ?: Vote.None)
        }
    }

    override suspend fun setFavorite(post: Post, favorite: Boolean) {
        signedInUser()
        if (favorite) {
            api.post("favorites.json", "post_id" to post.id.toString())
        } else {
            api.delete("favorites/${post.id}.json")
        }
    }

    override suspend fun vote(post: Post, vote: Vote) {
        val user = signedInUser()
        when (vote) {
            Vote.Up -> api.post("posts/${post.id}/votes.json", "score" to "1")
            Vote.Down -> api.post("posts/${post.id}/votes.json", "score" to "-1")
            Vote.None -> currentVote(post, user)?.let { api.delete("post_votes/${it.id}.json") }
        }
    }

    private fun signedInUser(): String =
        api.signedInUser ?: throw IOException("Sign in to Danbooru to favorite and vote")

    private suspend fun isFavorited(post: Post, user: String): Boolean = api.get(
        path = "favorites.json",
        deserializer = ListSerializer(DanbooruFavorite.serializer()),
        "search[post_id]" to post.id.toString(),
        "search[user_name]" to user,
        "limit" to "1",
    ).isNotEmpty()

    private suspend fun currentVote(post: Post, user: String): DanbooruPostVote? = api.get(
        path = "post_votes.json",
        deserializer = ListSerializer(DanbooruPostVote.serializer()),
        "search[post_id]" to post.id.toString(),
        "search[user_name]" to user,
        "search[is_deleted]" to "false",
        "limit" to "1",
    ).firstOrNull()

    private fun voteOf(vote: DanbooruPostVote): Vote = if (vote.score > 0) Vote.Up else Vote.Down
}
