package app.kyoku.booru

interface Booru {
    val name: String

    suspend fun posts(tags: String, page: Int): List<Post>
}
