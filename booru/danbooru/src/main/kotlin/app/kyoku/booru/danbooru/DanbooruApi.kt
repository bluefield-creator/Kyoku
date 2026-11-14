package app.kyoku.booru.danbooru

import app.kyoku.booru.Credentials
import app.kyoku.http.HttpStatusException
import app.kyoku.http.fetchJson
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.json.Json
import okhttp3.Credentials.basic
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException

internal class DanbooruApi(
    private val httpClient: OkHttpClient,
    private val credentials: () -> Credentials?,
    private val baseUrl: HttpUrl,
) {
    suspend fun <T> get(
        path: String,
        deserializer: DeserializationStrategy<T>,
        vararg parameters: Pair<String, String>,
    ): T {
        val url = baseUrl.newBuilder()
            .addPathSegments(path)
            .apply { parameters.forEach { (name, value) -> addQueryParameter(name, value) } }
            .build()
        return try {
            httpClient.fetchJson(signedRequest(url), json, deserializer)
        } catch (error: HttpStatusException) {
            throw IOException(messageOf(error), error)
        }
    }

    private fun signedRequest(url: HttpUrl): Request = Request.Builder()
        .url(url)
        .apply { credentials()?.let { header("Authorization", basic(it.user, it.key, Charsets.UTF_8)) } }
        .build()

    private fun messageOf(error: HttpStatusException): String? =
        runCatching { json.decodeFromString(DanbooruError.serializer(), error.body).message }
            .getOrNull() ?: error.message

    private companion object {
        val json = Json { ignoreUnknownKeys = true }
    }
}
