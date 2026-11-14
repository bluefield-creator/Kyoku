package app.kyoku.booru.danbooru

import app.kyoku.booru.Credentials
import app.kyoku.http.HttpStatusException
import app.kyoku.http.fetchJson
import app.kyoku.http.send
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.json.Json
import okhttp3.Credentials.basic
import okhttp3.FormBody
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException

internal class DanbooruApi(
    private val httpClient: OkHttpClient,
    private val credentials: () -> Credentials?,
    private val baseUrl: HttpUrl,
) {
    val signedInUser: String?
        get() = credentials()?.user

    suspend fun <T> get(
        path: String,
        deserializer: DeserializationStrategy<T>,
        vararg parameters: Pair<String, String>,
    ): T {
        val request = requestTo(path, parameters).build()
        return reportingMessage { httpClient.fetchJson(request, json, deserializer) }
    }

    suspend fun post(path: String, vararg fields: Pair<String, String>) {
        val form = FormBody.Builder().apply { fields.forEach { (name, value) -> add(name, value) } }.build()
        val request = requestTo(path).post(form).build()
        reportingMessage { httpClient.send(request) }
    }

    suspend fun delete(path: String) {
        val request = requestTo(path).delete().build()
        reportingMessage { httpClient.send(request) }
    }

    private fun requestTo(path: String, parameters: Array<out Pair<String, String>> = emptyArray()): Request.Builder {
        val url = baseUrl.newBuilder()
            .addPathSegments(path)
            .apply { parameters.forEach { (name, value) -> addQueryParameter(name, value) } }
            .build()
        return Request.Builder()
            .url(url)
            .apply { credentials()?.let { header("Authorization", basic(it.user, it.key, Charsets.UTF_8)) } }
    }

    private inline fun <T> reportingMessage(block: () -> T): T = try {
        block()
    } catch (error: HttpStatusException) {
        throw IOException(messageOf(error), error)
    }

    private fun messageOf(error: HttpStatusException): String? =
        runCatching { json.decodeFromString(DanbooruError.serializer(), error.body).message }
            .getOrNull() ?: error.message

    private companion object {
        val json = Json { ignoreUnknownKeys = true }
    }
}
