package app.kyoku.viewer

import app.kyoku.booru.Post
import app.kyoku.booru.Social
import app.kyoku.booru.SocialStatus
import app.kyoku.booru.Vote
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

class SocialController(
    private val social: Social,
    val signedIn: StateFlow<Boolean>,
    private val scope: CoroutineScope,
) {
    private val mutableStates = MutableStateFlow<Map<Long, SocialState>>(emptyMap())
    private val mutableEvents = MutableSharedFlow<SocialEvent>(extraBufferCapacity = 1)
    private val busyPosts = mutableSetOf<Long>()

    val states: StateFlow<Map<Long, SocialState>> = mutableStates.asStateFlow()
    val events: SharedFlow<SocialEvent> = mutableEvents.asSharedFlow()

    init {
        scope.launch {
            signedIn.drop(1).collect { mutableStates.value = emptyMap() }
        }
    }

    suspend fun load(post: Post) {
        if (!signedIn.value || post.id in states.value) return
        val status = try {
            social.status(post)
        } catch (error: IOException) {
            return
        }
        mutableStates.update { if (post.id in it) it else it + (post.id to SocialState(status)) }
    }

    fun toggleFavorite(post: Post) = mutate(
        post = post,
        rereadStatus = true,
        change = { it.copy(favorited = !it.favorited) },
        request = { social.setFavorite(post, it.favorited) },
    )

    fun vote(post: Post, vote: Vote) = mutate(
        post = post,
        rereadStatus = false,
        change = { it.copy(vote = if (it.vote == vote) Vote.None else vote) },
        request = { social.vote(post, it.vote) },
    )

    private fun mutate(
        post: Post,
        rereadStatus: Boolean,
        change: (SocialStatus) -> SocialStatus,
        request: suspend (SocialStatus) -> Unit,
    ) {
        if (!signedIn.value) {
            mutableEvents.tryEmit(SocialEvent.SignInRequired)
            return
        }
        if (!busyPosts.add(post.id)) return
        scope.launch {
            var rollback: SocialState? = null
            try {
                val before = states.value[post.id] ?: SocialState(social.status(post))
                val next = change(before.current)
                store(post, before.copy(current = next))
                rollback = before
                request(next)
                if (rereadStatus) reread(post, before)
            } catch (error: IOException) {
                rollback?.let { store(post, it) }
                mutableEvents.tryEmit(SocialEvent.Failed(error.message))
            } finally {
                busyPosts.remove(post.id)
            }
        }
    }

    private suspend fun reread(post: Post, before: SocialState) {
        val status = try {
            social.status(post)
        } catch (error: IOException) {
            return
        }
        store(post, before.copy(current = status))
    }

    private fun store(post: Post, state: SocialState) {
        mutableStates.update { it + (post.id to state) }
    }
}
