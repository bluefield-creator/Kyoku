package app.kyoku.booru.danbooru

import app.kyoku.booru.Booru
import app.kyoku.booru.Post
import app.kyoku.http.fetchJson
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient

class Danbooru(
    private val httpClient: OkHttpClient,
    private val baseUrl: HttpUrl = DEFAULT_URL.toHttpUrl(),
) : Booru {
    override val name = "Danbooru"

    override suspend fun posts(tags: String, page: Int): List<Post> {
        val url = baseUrl.newBuilder()
            .addPathSegment("posts.json")
            .addQueryParameter("tags", tags)
            .addQueryParameter("page", page.toString())
            .addQueryParameter("limit", PAGE_SIZE.toString())
            .build()
        return httpClient.fetchJson(url, json, postListSerializer).mapNotNull(DanbooruPost::toPost)
    }

    private companion object {
        const val DEFAULT_URL = "https://danbooru.donmai.us"
        const val PAGE_SIZE = 40
        val json = Json { ignoreUnknownKeys = true }
        val postListSerializer = ListSerializer(DanbooruPost.serializer())
    }
}
