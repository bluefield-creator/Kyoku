package app.kyoku.favorites

import app.kyoku.booru.Booru
import app.kyoku.booru.Note
import app.kyoku.booru.Post
import app.kyoku.booru.PostOrder
import app.kyoku.booru.PostQuery
import app.kyoku.booru.Social
import app.kyoku.booru.Tag
import app.kyoku.booru.TagProfile
import app.kyoku.booru.TagSuggestion
import app.kyoku.store.LocalFavorites
import app.kyoku.store.SavedPost

private const val PAGE_SIZE = 40
private const val SUGGESTION_LIMIT = 10

class LocalFavoritesBooru(
    private val source: Booru,
    private val favorites: LocalFavorites,
    override val name: String,
) : Booru {
    override val id = "favorites:${source.id}"
    override val social: Social? = source.social

    override suspend fun posts(query: PostQuery, page: Int): List<Post> {
        val words = query.tags.lowercase().split(' ').filter(String::isNotBlank)
        val (excluded, required) = words.partition { it.startsWith('-') && it.length > 1 }
        val matching = saved().filter { saved ->
            val tags = saved.post.tags.mapTo(HashSet()) { it.name.lowercase() }
            saved.post.rating in query.ratings && tags.containsAll(required) && excluded.none { it.drop(1) in tags }
        }
        val ordered = when (query.order) {
            PostOrder.Newest -> matching
            PostOrder.Popular -> matching.sortedByDescending { it.post.score }
        }
        return ordered.drop((page - 1) * PAGE_SIZE).take(PAGE_SIZE).map(SavedPost::displayPost)
    }

    override suspend fun notes(post: Post): List<Note> = source.notes(post)

    override suspend fun tagProfile(tag: Tag): TagProfile = source.tagProfile(tag)

    override suspend fun suggestTags(prefix: String): List<TagSuggestion> {
        val term = prefix.trim().lowercase()
        if (term.isEmpty()) return emptyList()
        return saved()
            .flatMap { it.post.tags }
            .filter { it.name.lowercase().startsWith(term) }
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .take(SUGGESTION_LIMIT)
            .map { (tag, count) -> TagSuggestion(tag, count) }
    }

    private suspend fun saved(): List<SavedPost> = favorites.all().filter { it.sourceId == source.id }
}
