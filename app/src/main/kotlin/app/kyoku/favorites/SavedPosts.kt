package app.kyoku.favorites

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.core.net.toUri
import app.kyoku.booru.MediaKind
import app.kyoku.booru.Post
import app.kyoku.http.HttpStatusException
import app.kyoku.store.ImageQuality
import app.kyoku.store.LocalFavorites
import app.kyoku.store.SavedPost
import app.kyoku.store.keyOf
import app.kyoku.viewer.viewerImageUrl
import coil3.imageLoader
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okio.buffer
import okio.sink
import java.io.File
import java.io.IOException

private const val FOLDER = "favorites"
private const val FILE_SCHEME = "file"

class SavedPosts(context: Context, private val httpClient: OkHttpClient, val store: LocalFavorites) {
    private val appContext = context.applicationContext
    private val root = File(appContext.filesDir, FOLDER)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val savedKeys: StateFlow<Set<String>> = store.posts
        .map { posts -> posts.orEmpty().mapTo(HashSet()) { it.key } }
        .stateIn(scope, SharingStarted.Eagerly, emptySet())

    init {
        scope.launch { store.all() }
    }

    fun toggle(sourceId: String, post: Post, quality: ImageQuality) {
        val key = keyOf(sourceId, post.id)
        scope.launch {
            if (key in store.all().map { it.key }) {
                store.remove(key)
                folderOf(sourceId, post.id).deleteRecursively()
            } else {
                store.save(SavedPost(sourceId, post, savedAt = System.currentTimeMillis()))
                keepFiles(sourceId, post, quality)
            }
        }
    }

    private suspend fun keepFiles(sourceId: String, post: Post, quality: ImageQuality) {
        val folder = folderOf(sourceId, post.id).apply { mkdirs() }
        val mediaUrl = if (post.media == MediaKind.Image) post.viewerImageUrl(quality) else post.originalUrl
        try {
            val thumbnail = copy(post.previewUrl, File(folder, "thumbnail.${extensionOf(post.previewUrl)}"))
            val media = copy(mediaUrl, File(folder, "media.${extensionOf(mediaUrl)}"))
            store.update(keyOf(sourceId, post.id)) { it.copy(thumbnailFile = thumbnail.path, mediaFile = media.path) }
        } catch (error: IOException) {
            folder.deleteRecursively()
        }
    }

    private fun copy(url: String, target: File): File {
        val uri = url.toUri()
        if (uri.scheme == FILE_SCHEME) {
            File(requireNotNull(uri.path)).copyTo(target, overwrite = true)
            return target
        }
        val imageLoader = appContext.imageLoader
        val diskCache = imageLoader.diskCache
        val copied = diskCache?.openSnapshot(url)?.use { snapshot ->
            diskCache.fileSystem.read(snapshot.data) { target.sink().buffer().use { it.writeAll(this) } }
            true
        } ?: false
        if (copied) return target
        val httpUrl = url.toHttpUrlOrNull() ?: throw IOException("Unsupported address")
        httpClient.newCall(Request(httpUrl)).execute().use { response ->
            if (!response.isSuccessful) throw HttpStatusException(response.code, "")
            target.sink().buffer().use { it.writeAll(response.body.source()) }
        }
        return target
    }

    private fun folderOf(sourceId: String, postId: Long) = File(root, "${sourceId.replace(UnsafeCharacters, "_")}/$postId")

    private fun extensionOf(url: String): String =
        url.substringBefore('?').substringAfterLast('/').substringAfterLast('.', "bin").lowercase()

    private companion object {
        val UnsafeCharacters = Regex("[^A-Za-z0-9._-]")
    }
}

fun SavedPost.displayPost(): Post {
    val thumbnail = thumbnailFile?.let { Uri.fromFile(File(it)).toString() } ?: post.previewUrl
    val media = mediaFile?.let { Uri.fromFile(File(it)).toString() } ?: return post
    return when (post.media) {
        MediaKind.Image -> post.copy(previewUrl = thumbnail, sampleUrl = media, originalUrl = media)
        MediaKind.Animation, MediaKind.Video -> post.copy(previewUrl = thumbnail, sampleUrl = thumbnail, originalUrl = media)
    }
}

val LocalSavedPosts = staticCompositionLocalOf<SavedPosts> { error("SavedPosts is not provided") }
