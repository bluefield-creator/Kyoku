package app.kyoku.booru

data class TagProfile(
    val tag: Tag,
    val otherNames: List<String> = emptyList(),
    val postCount: Int? = null,
)
