package app.kyoku.booru

data class PostQuery(
    val tags: String = "",
    val order: PostOrder = PostOrder.Newest,
    val ratings: Set<Rating> = Rating.entries.toSet(),
)

enum class PostOrder { Newest, Popular }
