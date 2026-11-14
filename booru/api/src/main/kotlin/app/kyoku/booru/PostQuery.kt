package app.kyoku.booru

data class PostQuery(val tags: String = "", val order: PostOrder = PostOrder.Newest)

enum class PostOrder { Newest, Popular }
