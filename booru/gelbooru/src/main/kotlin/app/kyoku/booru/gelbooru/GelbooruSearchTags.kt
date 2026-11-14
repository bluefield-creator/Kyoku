package app.kyoku.booru.gelbooru

import app.kyoku.booru.PostOrder
import app.kyoku.booru.PostQuery
import app.kyoku.booru.Rating

internal fun PostQuery.toSearchTags(): String =
    (listOf(tags) + ratingTagsOf(ratings) + orderTagOf(order))
        .filter(String::isNotBlank)
        .joinToString(" ")

private fun ratingTagsOf(ratings: Set<Rating>): List<String> = when {
    ratings.isEmpty() || ratings.size == Rating.entries.size -> emptyList()
    ratings.size == 1 -> listOf("rating:${ratings.single().tagName}")
    else -> (Rating.entries - ratings).map { "-rating:${it.tagName}" }
}

private fun orderTagOf(order: PostOrder): String = when (order) {
    PostOrder.Newest -> ""
    PostOrder.Popular -> "sort:score:desc"
}

private val Rating.tagName: String
    get() = name.lowercase()
