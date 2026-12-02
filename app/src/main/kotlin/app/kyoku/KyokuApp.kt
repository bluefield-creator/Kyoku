package app.kyoku

import android.app.Application
import android.os.Build.VERSION.SDK_INT
import app.kyoku.booru.danbooru.Danbooru
import app.kyoku.booru.gelbooru.Gelbooru
import app.kyoku.favorites.SavedPosts
import app.kyoku.http.DownloadProgress
import app.kyoku.http.RetryInterceptor
import app.kyoku.sitecheck.SiteAccess
import app.kyoku.store.LocalFavorites
import app.kyoku.store.SavedSearches
import app.kyoku.store.SearchHistory
import app.kyoku.store.SettingsStore
import app.kyoku.viewer.MediaSources
import app.kyoku.viewer.mediaHeaders
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.gif.AnimatedImageDecoder
import coil3.gif.GifDecoder
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import coil3.request.crossfade
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import java.io.File
import java.util.concurrent.TimeUnit

class KyokuApp : Application(), SingletonImageLoader.Factory {
    private val downloads = DownloadProgress()
    private val settings: SettingsStore by lazy { SettingsStore(this) }
    private val siteAccess: SiteAccess by lazy { SiteAccess(settings) }

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .cookieJar(siteAccess)
            .addInterceptor { chain ->
                val request = chain.request()
                val withHeaders = request.newBuilder()
                mediaHeaders(request.url.host).forEach { (name, value) -> withHeaders.header(name, value) }
                siteAccess.userAgentFor(request.url)?.let { withHeaders.header(USER_AGENT_HEADER, it) }
                chain.proceed(withHeaders.build())
            }
            .addInterceptor(RetryInterceptor())
            .build()
    }

    private val imageClient: OkHttpClient by lazy {
        httpClient.newBuilder().addInterceptor(downloads).build()
    }

    val services: KyokuServices by lazy {
        KyokuServices(
            builtInBoorus = listOf(
                Danbooru(httpClient, credentials = { settings.credentials(DANBOORU_ID) }),
                Gelbooru(httpClient, credentials = { settings.credentials(GELBOORU_ID) }),
            ),
            customBooru = { source ->
                source.url.toHttpUrlOrNull()?.let { url ->
                    Danbooru(
                        httpClient,
                        credentials = { settings.credentials(source.id) },
                        baseUrl = url,
                        id = source.id,
                        name = source.name,
                    )
                }
            },
            settings = settings,
            siteAccess = siteAccess,
            history = SearchHistory(this),
            savedSearches = SavedSearches(this),
            media = MediaSources(this, httpClient, downloads),
            savedPosts = SavedPosts(this, httpClient, LocalFavorites(File(filesDir, FAVORITES_FILE))),
        )
    }

    override fun newImageLoader(context: PlatformContext): ImageLoader =
        ImageLoader.Builder(context)
            .components {
                add(OkHttpNetworkFetcherFactory(callFactory = { imageClient }))
                add(if (SDK_INT >= 28) AnimatedImageDecoder.Factory() else GifDecoder.Factory())
            }
            .crossfade(CROSSFADE_MILLIS)
            .build()

    private companion object {
        const val CROSSFADE_MILLIS = 120
        const val USER_AGENT_HEADER = "User-Agent"
        const val FAVORITES_FILE = "favorites.json"
        const val CONNECT_TIMEOUT_SECONDS = 15L
        const val READ_TIMEOUT_SECONDS = 30L
        const val DANBOORU_ID = "danbooru"
        const val GELBOORU_ID = "gelbooru"
    }
}
