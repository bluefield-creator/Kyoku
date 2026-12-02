package app.kyoku.sitecheck

import android.webkit.CookieManager
import app.kyoku.store.SettingsStore
import app.kyoku.store.VerifiedSite
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl

class SiteAccess(private val settings: SettingsStore) : CookieJar {
    fun userAgentFor(url: HttpUrl): String? = settings.verifiedSites.value[url.siteDomain]?.userAgent

    fun verify(url: HttpUrl, userAgent: String) {
        CookieManager.getInstance().flush()
        settings.verifySite(url.siteDomain, VerifiedSite(userAgent, System.currentTimeMillis()))
    }

    override fun loadForRequest(url: HttpUrl): List<Cookie> {
        if (userAgentFor(url) == null) return emptyList()
        val header = CookieManager.getInstance().getCookie(url.toString()) ?: return emptyList()
        return header.split(';').mapNotNull { Cookie.parse(url, it.trim()) }
    }

    override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
        if (userAgentFor(url) == null) return
        val manager = CookieManager.getInstance()
        cookies.forEach { manager.setCookie(url.toString(), it.toString()) }
    }
}

private val HttpUrl.siteDomain: String
    get() = topPrivateDomain() ?: host
