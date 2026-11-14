package app.kyoku

import android.app.Application
import app.kyoku.booru.Booru
import app.kyoku.booru.danbooru.Danbooru
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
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

    val booru: Booru by lazy { Danbooru(httpClient) }

    override fun newImageLoader(context: PlatformContext): ImageLoader =
        ImageLoader.Builder(context)
            .components { add(OkHttpNetworkFetcherFactory(callFactory = { httpClient })) }
            .crossfade(CROSSFADE_MILLIS)
            .build()

    private companion object {
        const val USER_AGENT = "Kyoku/${BuildConfig.VERSION_NAME}"
        const val CROSSFADE_MILLIS = 120
    }
}
