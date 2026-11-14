package app.kyoku.booru.danbooru

import app.kyoku.booru.Note
import kotlinx.serialization.Serializable

@Serializable
internal data class DanbooruNote(
    val x: Int,
    val y: Int,
    val width: Int,
    val height: Int,
    val body: String = "",
)

internal fun DanbooruNote.toNote() = Note(x = x, y = y, width = width, height = height, body = body)
