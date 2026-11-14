package app.kyoku.booru.gelbooru

import app.kyoku.booru.Booru
import app.kyoku.booru.Credentials
import app.kyoku.booru.Note
import app.kyoku.booru.Post
import app.kyoku.booru.PostQuery
import app.kyoku.booru.Social
import app.kyoku.booru.Tag
import app.kyoku.booru.TagProfile
import app.kyoku.booru.TagSuggestion
import app.kyoku.http.HttpStatusException
import app.kyoku.http.fetchJson
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.builtins.ListSerializer
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import java.io.IOException

class Gelbooru(
    private val httpClient: OkHttpClient,
    private val credentials: () -> Credentials? = { null },
    private val baseUrl: HttpUrl = DEFAULT_URL.toHttpUrl(),
) : Booru {
    override val id = "gelbooru"
    override val name = "Gelbooru"
    override val social: Social? = null

    private val categories = GelbooruTagCategories(this::tagsNamed)

    override suspend fun suggestTags(prefix: String): List<TagSuggestion> {
        val term = prefix.trim()
        if (term.isEmpty()) return emptyList()
        return fetch(ListSerializer(GelbooruSuggestion.serializer())) {
            addQueryParameter("page", "autocomplete2")
            addQueryParameter("term", term)
            addQueryParameter("type", "tag_query")
            addQueryParameter("limit", SUGGESTION_LIMIT.toString())
        }.map(GelbooruSuggestion::toSuggestion)
    }

    override suspend fun notes(post: Post): List<Note> = emptyList()

    override suspend fun posts(query: PostQuery, page: Int): List<Post> {
        val posts = dapi("post", GelbooruPostPage.serializer()) {
            query.toSearchTags().takeIf(String::isNotEmpty)?.let { addQueryParameter("tags", it) }
            addQueryParameter("pid", (page - 1).toString())
            addQueryParameter("limit", PAGE_SIZE.toString())
        }.posts
        categories.resolve(posts.flatMapTo(HashSet()) { it.tagNames })
        return posts.mapNotNull { it.toPost(baseUrl, categories::categoryOf) }
    }

    override suspend fun tagProfile(tag: Tag): TagProfile {
        val found = tagsNamed(listOf(tag.name)).firstOrNull { it.name.unescapeHtml() == tag.name }
        return TagProfile(
            tag = found?.let { tag.copy(category = it.category) } ?: tag,
            postCount = found?.count,
        )
    }

    private suspend fun tagsNamed(names: List<String>): List<GelbooruTag> =
        dapi("tag", GelbooruTagPage.serializer()) {
            addQueryParameter("names", names.joinToString(" "))
            addQueryParameter("limit", TAG_BATCH_SIZE.toString())
        }.tags

    private suspend fun <T> dapi(
        section: String,
        deserializer: DeserializationStrategy<T>,
        parameters: HttpUrl.Builder.() -> Unit,
    ): T = fetch(deserializer) {
        addQueryParameter("page", "dapi")
        addQueryParameter("s", section)
        addQueryParameter("q", "index")
        addQueryParameter("json", "1")
        parameters()
        credentials()?.let {
            addQueryParameter("api_key", it.key)
            addQueryParameter("user_id", it.user)
        }
    }

    private suspend fun <T> fetch(
        deserializer: DeserializationStrategy<T>,
        parameters: HttpUrl.Builder.() -> Unit,
    ): T {
        val url = baseUrl.newBuilder().addPathSegment("index.php").apply(parameters).build()
        return try {
            httpClient.fetchJson(url, gelbooruJson, deserializer)
        } catch (error: HttpStatusException) {
            throw IOException(messageOf(error), error)
        }
    }

    private fun messageOf(error: HttpStatusException): String? =
        if (error.code == HTTP_UNAUTHORIZED) CREDENTIALS_REQUIRED else error.message

    private companion object {
        const val DEFAULT_URL = "https://gelbooru.com"
        const val PAGE_SIZE = 40
        const val SUGGESTION_LIMIT = 10
        const val HTTP_UNAUTHORIZED = 401
        const val CREDENTIALS_REQUIRED =
            "Gelbooru needs a valid API key and user id. Add or check your Gelbooru credentials in Settings."
    }
}
