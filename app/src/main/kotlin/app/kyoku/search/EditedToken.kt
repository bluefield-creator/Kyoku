package app.kyoku.search

private const val MIN_TOKEN_LENGTH = 2
private const val MODIFIERS = "-~"

internal data class EditedToken(val head: String, val modifier: String, val name: String) {
    fun replacedWith(tagName: String): String = "$head$modifier$tagName "
}

internal fun editedToken(text: String): EditedToken? {
    val start = text.lastIndexOf(' ') + 1
    val word = text.substring(start)
    val modifier = word.take(1).takeIf { it in MODIFIERS }.orEmpty()
    val name = word.removePrefix(modifier)
    if (name.length < MIN_TOKEN_LENGTH || ':' in name) return null
    return EditedToken(text.substring(0, start), modifier, name)
}

internal fun String.withEditedTokenReplaced(tagName: String): String =
    editedToken(this)?.replacedWith(tagName) ?: this
