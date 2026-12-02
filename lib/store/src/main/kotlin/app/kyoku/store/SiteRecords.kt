package app.kyoku.store

import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json

@Serializable
data class CustomSource(val id: String, val name: String, val url: String)

@Serializable
data class VerifiedSite(val userAgent: String, val verifiedAt: Long)

internal object SiteRecordsCodec {
    private val sources = ListSerializer(CustomSource.serializer())
    private val sites = MapSerializer(String.serializer(), VerifiedSite.serializer())

    fun encodeSources(value: List<CustomSource>): String = Json.encodeToString(sources, value)

    fun decodeSources(json: String?): List<CustomSource> =
        json?.let { runCatching { Json.decodeFromString(sources, it) }.getOrNull() }.orEmpty()

    fun encodeSites(value: Map<String, VerifiedSite>): String = Json.encodeToString(sites, value)

    fun decodeSites(json: String?): Map<String, VerifiedSite> =
        json?.let { runCatching { Json.decodeFromString(sites, it) }.getOrNull() }.orEmpty()
}
