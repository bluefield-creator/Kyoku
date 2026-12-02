package app.kyoku.http

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.coroutines.executeAsync

suspend fun <T> OkHttpClient.fetchJson(url: HttpUrl, json: Json, deserializer: DeserializationStrategy<T>): T =
    fetchJson(Request(url), json, deserializer)

suspend fun <T> OkHttpClient.fetchJson(request: Request, json: Json, deserializer: DeserializationStrategy<T>): T {
    val body = send(request)
    return try {
        json.decodeFromString(deserializer, body)
    } catch (error: SerializationException) {
        throw MalformedResponseException(error)
    }
}

suspend fun OkHttpClient.send(request: Request): String =
    newCall(request).executeAsync().use { response ->
        val body = withContext(Dispatchers.IO) { response.body.string() }
        if (response.isBotCheck(body)) throw BotCheckException(request.url)
        if (!response.isSuccessful) throw HttpStatusException(response.code, body)
        body
    }

private val BotCheckMarkers = listOf("/.within.website/x/cmd/anubis/", "/cdn-cgi/challenge-platform/", "ddos-guard")
private val BotCheckCodes = setOf(200, 403, 503)

internal fun Response.isBotCheck(body: String): Boolean {
    if (header("cf-mitigated") == "challenge") return true
    if (header("Content-Type")?.startsWith("text/html") != true) return false
    return code in BotCheckCodes || BotCheckMarkers.any { body.contains(it, ignoreCase = true) }
}
