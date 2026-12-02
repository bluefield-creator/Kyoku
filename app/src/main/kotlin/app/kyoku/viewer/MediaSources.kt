package app.kyoku.viewer

import android.content.Context
import androidx.annotation.OptIn
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.media3.common.util.UnstableApi
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import androidx.media3.datasource.okhttp.OkHttpDataSource
import app.kyoku.http.DownloadProgress
import okhttp3.OkHttpClient
import java.io.File

private const val VIDEO_CACHE_DIRECTORY = "video"
private const val VIDEO_CACHE_BYTES = 512L * 1024 * 1024

@OptIn(UnstableApi::class)
class MediaSources(context: Context, httpClient: OkHttpClient, val downloads: DownloadProgress) {
    val videoData: DataSource.Factory by lazy {
        val appContext = context.applicationContext
        val cache = SimpleCache(
            File(appContext.cacheDir, VIDEO_CACHE_DIRECTORY),
            LeastRecentlyUsedCacheEvictor(VIDEO_CACHE_BYTES),
            StandaloneDatabaseProvider(appContext),
        )
        CacheDataSource.Factory()
            .setCache(cache)
            .setUpstreamDataSourceFactory(DefaultDataSource.Factory(appContext, OkHttpDataSource.Factory(httpClient)))
            .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)
    }
}

val LocalMediaSources = staticCompositionLocalOf<MediaSources> { error("MediaSources is not provided") }
