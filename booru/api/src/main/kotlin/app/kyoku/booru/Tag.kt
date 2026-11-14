package app.kyoku.booru

data class Tag(val name: String, val category: TagCategory) {
    val displayName: String
        get() = name.replace('_', ' ')
}

enum class TagCategory { Artist, Copyright, Character, General, Meta }
