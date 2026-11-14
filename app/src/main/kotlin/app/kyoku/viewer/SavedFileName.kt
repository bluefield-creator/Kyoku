package app.kyoku.viewer

import app.kyoku.booru.Post

fun savedFileName(booruId: String, post: Post): String =
    "kyoku-$booruId-${post.id}.${post.fileExtension.lowercase()}"
