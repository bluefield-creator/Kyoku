package app.kyoku.feed

import app.kyoku.booru.Post
import app.kyoku.booru.Rating

private const val RATING_PREFIX = "rating:"

class Blacklist(entries: List<String>) {
    private val rules = entries.mapNotNull(::ruleOf)

    fun hides(post: Post): Boolean {
        if (rules.isEmpty()) return false
        val terms = post.tags.mapTo(HashSet()) { it.name.lowercase() }
        terms += RATING_PREFIX + post.rating.code
        terms += RATING_PREFIX + post.rating.name.lowercase()
        return rules.any { it.matches(terms) }
    }

    private class Rule(val required: Set<String>, val excluded: Set<String>) {
        fun matches(terms: Set<String>): Boolean = terms.containsAll(required) && excluded.none(terms::contains)
    }

    private fun ruleOf(entry: String): Rule? {
        val words = entry.lowercase().split(' ').filter(String::isNotBlank)
        val (excluded, required) = words.partition { it.startsWith('-') && it.length > 1 }
        if (required.isEmpty()) return null
        return Rule(required.toSet(), excluded.mapTo(HashSet()) { it.drop(1) })
    }
}

private val Rating.code: String
    get() = name.first().lowercaseChar().toString()
