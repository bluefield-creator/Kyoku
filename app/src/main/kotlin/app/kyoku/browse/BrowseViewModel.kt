package app.kyoku.browse

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.kyoku.booru.Booru
import app.kyoku.booru.Post
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

data class BrowseState(
    val query: String = "",
    val posts: List<Post> = emptyList(),
    val isLoading: Boolean = false,
    val endReached: Boolean = false,
    val error: IOException? = null,
)

class BrowseViewModel(private val booru: Booru) : ViewModel() {
    private val mutableState = MutableStateFlow(BrowseState())
    val state: StateFlow<BrowseState> = mutableState.asStateFlow()

    private var nextPage = 1
    private var loadJob: Job? = null

    init {
        loadMore()
    }

    fun search(query: String) {
        loadJob?.cancel()
        nextPage = 1
        mutableState.value = BrowseState(query = query.trim())
        loadMore()
    }

    fun loadMore() {
        val current = mutableState.value
        if (current.isLoading || current.endReached) return
        mutableState.update { it.copy(isLoading = true, error = null) }
        loadJob = viewModelScope.launch {
            try {
                val page = booru.posts(current.query, nextPage)
                nextPage++
                mutableState.update {
                    it.copy(
                        posts = (it.posts + page).distinctBy(Post::id),
                        isLoading = false,
                        endReached = page.isEmpty(),
                    )
                }
            } catch (error: IOException) {
                mutableState.update { it.copy(isLoading = false, error = error) }
            }
        }
    }
}
