package app.kyoku.booru.gelbooru

internal fun String.unescapeHtml(): String =
    if ('&' !in this) {
        this
    } else {
        replace("&#039;", "'")
            .replace("&quot;", "\"")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&amp;", "&")
    }
