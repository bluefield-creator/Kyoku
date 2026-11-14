package app.kyoku

import android.app.Application
import android.os.Build.VERSION.SDK_INT
import app.kyoku.booru.danbooru.Danbooru
import app.kyoku.booru.gelbooru.Gelbooru
import app.kyoku.store.SavedSearches
import app.kyoku.store.SearchHistory
import app.kyoku.store.SettingsStore
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.gif.AnimatedImageDecoder
import coil3.gif.GifDecoder
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import coil3.request.crossfade
import okhttp3.OkHttpClient

class KyokuApp : Application(), SingletonImageLoader.Factory {
    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor { chain ->
                chain.proceed(chain.request().newBuilder().header("User-Agent", USER_AGENT).build())
            }
            .build()
    }

    val services: KyokuServices by lazy {
        val settings = SettingsStore(this)
        KyokuServices(
            boorus = listOf(
                Danbooru(httpClient, credentials = { settings.credentials(DANBOORU_ID) }),
                Gelbooru(httpClient, credentials = { settings.credentials(GELBOORU_ID) }),
            ),
            settings = settings,
            history = SearchHistory(this),
            savedSearches = SavedSearches(this),
        )
    }

    override fun newImageLoader(context: PlatformContext): ImageLoader =
        ImageLoader.Builder(context)
            .components {
                add(OkHttpNetworkFetcherFactory(callFactory = { httpClient }))
                add(if (SDK_INT >= 28) AnimatedImageDecoder.Factory() else GifDecoder.Factory())
            }
            .crossfade(CROSSFADE_MILLIS)
            .build()

    private companion object {
        const val USER_AGENT = "Kyoku/${BuildConfig.VERSION_NAME}"
        const val CROSSFADE_MILLIS = 120
        const val DANBOORU_ID = "danbooru"
        const val GELBOORU_ID = "gelbooru"
    }
}
