package app.kyoku.settings

import app.kyoku.store.CustomSource
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

private const val CUSTOM_PREFIX = "custom:"

internal fun customSourceOf(address: String, name: String): CustomSource? {
    val trimmed = address.trim()
    if (trimmed.isEmpty()) return null
    val parsed = (if ("://" in trimmed) trimmed else "https://$trimmed").toHttpUrlOrNull() ?: return null
    val site = HttpUrl.Builder().scheme(parsed.scheme).host(parsed.host).port(parsed.port).build()
    val siteName = name.trim().ifEmpty { site.host.removePrefix("www.") }
    val portSuffix = if (site.port == HttpUrl.defaultPort(site.scheme)) "" else ":${site.port}"
    return CustomSource(id = "$CUSTOM_PREFIX${site.host}$portSuffix", name = siteName, url = site.toString())
}

internal val String.isCustomSourceId: Boolean
    get() = startsWith(CUSTOM_PREFIX)
