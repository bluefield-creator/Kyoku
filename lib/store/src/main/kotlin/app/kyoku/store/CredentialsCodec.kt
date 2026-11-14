package app.kyoku.store

import app.kyoku.booru.Credentials
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
private class StoredCredentials(val user: String, val key: String)

internal object CredentialsCodec {
    fun encode(credentials: Credentials): String =
        Json.encodeToString(StoredCredentials.serializer(), StoredCredentials(credentials.user, credentials.key))

    fun decode(json: String?): Credentials? =
        json?.let { runCatching { Json.decodeFromString(StoredCredentials.serializer(), it) }.getOrNull() }
            ?.let { Credentials(it.user, it.key) }
}
