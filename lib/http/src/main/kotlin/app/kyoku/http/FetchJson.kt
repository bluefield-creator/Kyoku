package app.kyoku.http

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.coroutines.executeAsync

suspend fun <T> OkHttpClient.fetchJson(url: HttpUrl, json: Json, deserializer: DeserializationStrategy<T>): T =
    newCall(Request(url)).executeAsync().use { response ->
        val body = withContext(Dispatchers.IO) { response.body.string() }
        if (!response.isSuccessful) throw HttpStatusException(response.code, body)
        try {
            json.decodeFromString(deserializer, body)
        } catch (error: SerializationException) {
            throw MalformedResponseException(error)
        }
    }
