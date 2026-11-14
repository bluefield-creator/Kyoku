package app.kyoku.booru

interface Booru {
    val name: String

    suspend fun posts(query: PostQuery, page: Int): List<Post>

    suspend fun notes(post: Post): List<Note>

    suspend fun tagProfile(tag: Tag): TagProfile
}
