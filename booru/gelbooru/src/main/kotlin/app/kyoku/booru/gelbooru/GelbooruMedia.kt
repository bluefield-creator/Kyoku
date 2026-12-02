package app.kyoku.booru.gelbooru

object GelbooruMedia {
    private const val SITE_HOST = "gelbooru.com"
    private const val REFERER = "https://gelbooru.com/"

    fun headersFor(host: String): Map<String, String> =
        if (host == SITE_HOST || host.endsWith(".$SITE_HOST")) mapOf("Referer" to REFERER) else emptyMap()
}
