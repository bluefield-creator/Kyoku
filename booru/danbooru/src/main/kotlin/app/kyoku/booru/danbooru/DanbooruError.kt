package app.kyoku.booru.danbooru

import kotlinx.serialization.Serializable

@Serializable
internal data class DanbooruError(val message: String? = null)
