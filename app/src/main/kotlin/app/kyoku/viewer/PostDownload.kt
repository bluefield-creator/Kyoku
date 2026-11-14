package app.kyoku.viewer

import android.Manifest
import android.app.DownloadManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Environment
import android.webkit.MimeTypeMap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import app.kyoku.BuildConfig
import app.kyoku.R
import app.kyoku.booru.Post

private const val SAVE_FOLDER = "Kyoku"
private const val USER_AGENT_HEADER = "User-Agent"

@Suppress("DEPRECATION")
private fun Context.enqueueDownload(booruId: String, post: Post) {
    val fileName = savedFileName(booruId, post)
    val request = DownloadManager.Request(post.originalUrl.toUri())
        .setTitle(fileName)
        .setMimeType(MimeTypeMap.getSingleton().getMimeTypeFromExtension(post.fileExtension.lowercase()))
        .addRequestHeader(USER_AGENT_HEADER, "Kyoku/${BuildConfig.VERSION_NAME}")
        .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
        .setDestinationInExternalPublicDir(Environment.DIRECTORY_PICTURES, "$SAVE_FOLDER/$fileName")
        .apply { allowScanningByMediaScanner() }
    getSystemService(DownloadManager::class.java).enqueue(request)
}

private fun Context.needsStoragePermission(): Boolean =
    Build.VERSION.SDK_INT <= Build.VERSION_CODES.P &&
        ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED

@Composable
fun rememberSavePost(booruId: String, onMessage: (String) -> Unit): (Post) -> Unit {
    val context = LocalContext.current
    val currentOnMessage by rememberUpdatedState(onMessage)
    val savingMessage = stringResource(R.string.saving_to_pictures)
    val deniedMessage = stringResource(R.string.storage_permission_denied)
    var pendingPost by remember { mutableStateOf<Post?>(null) }
    val download = remember(context, booruId, savingMessage) {
        { post: Post ->
            context.enqueueDownload(booruId, post)
            currentOnMessage(savingMessage)
        }
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        val post = pendingPost
        pendingPost = null
        when {
            post == null -> Unit
            granted -> download(post)
            else -> currentOnMessage(deniedMessage)
        }
    }
    return remember(context, download, permissionLauncher) {
        { post: Post ->
            if (context.needsStoragePermission()) {
                pendingPost = post
                permissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            } else {
                download(post)
            }
        }
    }
}
