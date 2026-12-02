package app.kyoku.viewer

import app.kyoku.BuildConfig
import app.kyoku.booru.gelbooru.GelbooruMedia

private const val USER_AGENT = "Kyoku/${BuildConfig.VERSION_NAME}"

internal fun mediaHeaders(host: String): Map<String, String> =
    mapOf("User-Agent" to USER_AGENT) + GelbooruMedia.headersFor(host)
