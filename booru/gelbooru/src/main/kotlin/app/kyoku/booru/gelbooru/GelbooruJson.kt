package app.kyoku.booru.gelbooru

import kotlinx.serialization.json.Json

internal val gelbooruJson = Json {
    ignoreUnknownKeys = true
    isLenient = true
}
