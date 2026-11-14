package app.kyoku.search

import app.kyoku.booru.Booru
import app.kyoku.booru.Note
import app.kyoku.booru.Post
import app.kyoku.booru.PostQuery
import app.kyoku.booru.Social
import app.kyoku.booru.Tag
import app.kyoku.booru.TagCategory
import app.kyoku.booru.TagProfile
import app.kyoku.booru.TagSuggestion
import kotlinx.coroutines.delay

class FakeBooru(
    private val latencyMillis: Long = 0,
    private val respond: (String) -> List<TagSuggestion> = { listOf(suggestion(it)) },
) : Booru {
    override val id = "fake"
    override val name = "Fake"
    override val social: Social? = null

    val started = mutableListOf<String>()
    val completed = mutableListOf<String>()

    override suspend fun suggestTags(prefix: String): List<TagSuggestion> {
        started += prefix
        delay(latencyMillis)
        completed += prefix
        return respond(prefix)
    }

    override suspend fun posts(query: PostQuery, page: Int): List<Post> = emptyList()

    override suspend fun notes(post: Post): List<Note> = emptyList()

    override suspend fun tagProfile(tag: Tag): TagProfile = TagProfile(tag = tag, postCount = null)

    companion object {
        fun suggestion(name: String) = TagSuggestion(Tag(name, TagCategory.General), postCount = 1)
    }
}
