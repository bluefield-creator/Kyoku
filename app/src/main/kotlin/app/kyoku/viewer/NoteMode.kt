package app.kyoku.viewer

import androidx.annotation.StringRes
import app.kyoku.R

enum class NoteMode {
    Boxes,
    Inline,
    Hidden,
    ;

    fun next(): NoteMode = entries[(ordinal + 1) % entries.size]
}

@get:StringRes
val NoteMode.label: Int
    get() = when (this) {
        NoteMode.Boxes -> R.string.translations_boxes
        NoteMode.Inline -> R.string.translations_inline
        NoteMode.Hidden -> R.string.translations_hidden
    }
