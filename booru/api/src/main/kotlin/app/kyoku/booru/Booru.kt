package app.kyoku.booru

interface Booru {
    val id: String
    val name: String
    val social: Social?

    suspend fun posts(query: PostQuery, page: Int): List<Post>

    suspend fun notes(post: Post): List<Note>

    suspend fun tagProfile(tag: Tag): TagProfile

    suspend fun suggestTags(prefix: String): List<TagSuggestion>
}
