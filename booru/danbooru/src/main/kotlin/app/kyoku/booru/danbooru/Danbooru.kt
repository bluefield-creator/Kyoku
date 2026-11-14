package app.kyoku.booru.danbooru

import app.kyoku.booru.Booru
import app.kyoku.booru.Credentials
import app.kyoku.booru.Note
import app.kyoku.booru.Post
import app.kyoku.booru.PostOrder
import app.kyoku.booru.PostQuery
import app.kyoku.booru.Social
import app.kyoku.booru.Tag
import app.kyoku.booru.TagCategory
import app.kyoku.booru.TagProfile
import app.kyoku.booru.TagSuggestion
import app.kyoku.http.HttpStatusException
import app.kyoku.http.fetchJson
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import java.io.IOException

class Danbooru(
    private val httpClient: OkHttpClient,
    private val credentials: () -> Credentials? = { null },
    private val baseUrl: HttpUrl = DEFAULT_URL.toHttpUrl(),
) : Booru {
    override val id = "danbooru"
    override val name = "Danbooru"
    override val social: Social? = null

    override suspend fun suggestTags(prefix: String): List<TagSuggestion> = emptyList()

    override suspend fun posts(query: PostQuery, page: Int): List<Post> {
        val tags = listOf(query.tags, orderTagOf(query.order)).filter(String::isNotBlank).joinToString(" ")
        return get(
            path = "posts.json",
            deserializer = ListSerializer(DanbooruPost.serializer()),
            "tags" to tags,
            "page" to page.toString(),
            "limit" to PAGE_SIZE.toString(),
        ).mapNotNull { it.toPost(baseUrl) }
    }

    override suspend fun notes(post: Post): List<Note> = get(
        path = "notes.json",
        deserializer = ListSerializer(DanbooruNote.serializer()),
        "search[post_id]" to post.id.toString(),
        "search[is_active]" to "true",
        "limit" to NOTE_LIMIT.toString(),
    ).map(DanbooruNote::toNote)

    override suspend fun tagProfile(tag: Tag): TagProfile = coroutineScope {
        val otherNames = async { otherNamesOf(tag) }
        val postCount = async {
            get("tags.json", ListSerializer(DanbooruTag.serializer()), "search[name]" to tag.name)
                .firstOrNull()?.postCount
        }
        TagProfile(tag = tag, otherNames = otherNames.await(), postCount = postCount.await())
    }

    private suspend fun otherNamesOf(tag: Tag): List<String> = when (tag.category) {
        TagCategory.Artist ->
            get("artists.json", ListSerializer(DanbooruArtist.serializer()), "search[name]" to tag.name)
                .firstOrNull()?.otherNames
        else ->
            get("wiki_pages.json", ListSerializer(DanbooruWikiPage.serializer()), "search[title]" to tag.name)
                .firstOrNull()?.otherNames
    }.orEmpty()

    private fun orderTagOf(order: PostOrder): String = when (order) {
        PostOrder.Newest -> ""
        PostOrder.Popular -> "order:score"
    }

    private suspend fun <T> get(
        path: String,
        deserializer: DeserializationStrategy<T>,
        vararg parameters: Pair<String, String>,
    ): T {
        val url = baseUrl.newBuilder()
            .addPathSegment(path)
            .apply { parameters.forEach { (name, value) -> addQueryParameter(name, value) } }
            .build()
        return try {
            httpClient.fetchJson(url, json, deserializer)
        } catch (error: HttpStatusException) {
            throw IOException(messageOf(error), error)
        }
    }

    private fun messageOf(error: HttpStatusException): String? =
        runCatching { json.decodeFromString(DanbooruError.serializer(), error.body).message }
            .getOrNull() ?: error.message

    private companion object {
        const val DEFAULT_URL = "https://danbooru.donmai.us"
        const val PAGE_SIZE = 40
        const val NOTE_LIMIT = 200
        val json = Json { ignoreUnknownKeys = true }
    }
}
