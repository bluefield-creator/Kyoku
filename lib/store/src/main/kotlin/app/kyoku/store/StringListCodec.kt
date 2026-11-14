package app.kyoku.store

import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json

internal object StringListCodec {
    private val serializer = ListSerializer(String.serializer())

    fun encode(values: List<String>): String = Json.encodeToString(serializer, values)

    fun decode(json: String?): List<String> =
        json?.let { runCatching { Json.decodeFromString(serializer, it) }.getOrNull() }.orEmpty()
}
