package app.kyoku.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.kyoku.booru.Booru
import app.kyoku.booru.Credentials
import app.kyoku.booru.Note
import app.kyoku.booru.Post
import app.kyoku.booru.PostOrder
import app.kyoku.booru.PostQuery
import app.kyoku.booru.Rating
import app.kyoku.booru.Social
import app.kyoku.http.BotCheckException
import app.kyoku.store.VerifiedSite
import app.kyoku.viewer.SocialController
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

data class FeedState(
    val query: PostQuery,
    val posts: List<Post> = emptyList(),
    val isLoading: Boolean = false,
    val endReached: Boolean = false,
    val error: IOException? = null,
)

class FeedViewModel(
    private val booru: Booru,
    initialQuery: PostQuery,
    ratings: StateFlow<Set<Rating>>,
    credentials: StateFlow<Credentials?>,
    verifiedSites: StateFlow<Map<String, VerifiedSite>>,
    blacklist: StateFlow<List<String>>,
    val sourceId: String = booru.id,
) : ViewModel() {
    private val mutableState = MutableStateFlow(FeedState(initialQuery))
    val state: StateFlow<FeedState> = mutableState.asStateFlow()

    val social: Social? = booru.social
    val signedIn: StateFlow<Boolean> = credentials
        .map { it != null }
        .stateIn(viewModelScope, SharingStarted.Eagerly, credentials.value != null)
    val socialController: SocialController? = social?.let { SocialController(it, signedIn, viewModelScope) }

    private val notesByPost = mutableMapOf<Long, List<Note>>()
    private var nextPage = 1
    private var loadJob: Job? = null
    private var hidden = Blacklist(blacklist.value)

    init {
        loadMore()
        viewModelScope.launch {
            blacklist.drop(1).collect {
                hidden = Blacklist(it)
                reload(state.value.query)
            }
        }
        viewModelScope.launch {
            ratings.drop(1).collect { reload(state.value.query.copy(ratings = it)) }
        }
        viewModelScope.launch {
            verifiedSites.drop(1).collect { if (state.value.error is BotCheckException) loadMore() }
        }
    }

    fun search(tags: String) = reload(state.value.query.copy(tags = tags.trim()))

    fun order(order: PostOrder) {
        if (order != state.value.query.order) reload(state.value.query.copy(order = order))
    }

    fun loadMore() {
        val current = mutableState.value
        if (current.isLoading || current.endReached) return
        mutableState.update { it.copy(isLoading = true, error = null) }
        loadJob = viewModelScope.launch {
            try {
                val page = booru.posts(current.query, nextPage)
                val visible = page.filterNot(hidden::hides)
                nextPage++
                mutableState.update {
                    it.copy(
                        posts = (it.posts + visible).distinctBy(Post::id),
                        isLoading = false,
                        endReached = page.isEmpty(),
                    )
                }
                if (visible.isEmpty() && page.isNotEmpty()) loadMore()
            } catch (error: IOException) {
                mutableState.update { it.copy(isLoading = false, error = error) }
            }
        }
    }

    suspend fun notes(post: Post): List<Note> {
        notesByPost[post.id]?.let { return it }
        return try {
            booru.notes(post).also { notesByPost[post.id] = it }
        } catch (error: IOException) {
            emptyList()
        }
    }

    private fun reload(query: PostQuery) {
        loadJob?.cancel()
        nextPage = 1
        mutableState.value = FeedState(query)
        loadMore()
    }
}
