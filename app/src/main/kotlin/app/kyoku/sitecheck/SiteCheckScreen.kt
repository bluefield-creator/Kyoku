package app.kyoku.sitecheck

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.webkit.CookieManager
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.viewinterop.AndroidView
import app.kyoku.R
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

private const val CONTENT_TYPE_SCRIPT = "document.contentType"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SiteCheckScreen(url: String, onPassed: (userAgent: String) -> Unit, onClose: () -> Unit) {
    var isLoading by remember { mutableStateOf(true) }
    val currentOnPassed by rememberUpdatedState(onPassed)
    val host = remember(url) { url.toHttpUrlOrNull()?.host ?: url }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.close))
                    }
                },
                title = {
                    Column {
                        Text(stringResource(R.string.site_check_title), style = MaterialTheme.typography.titleMedium)
                        Text(host, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
            )
        },
    ) { padding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            AndroidView(
                factory = { context ->
                    WebView(context).apply {
                        configureForSiteCheck()
                        webViewClient = SiteCheckClient(
                            onLoading = { isLoading = it },
                            onPassed = { currentOnPassed(settings.userAgentString) },
                        )
                        loadUrl(url)
                    }
                },
                onRelease = WebView::destroy,
                modifier = Modifier.fillMaxSize(),
            )
            AnimatedVisibility(
                visible = isLoading,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.align(Alignment.TopCenter),
            ) {
                LinearProgressIndicator(Modifier.fillMaxWidth())
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
private fun WebView.configureForSiteCheck() {
    settings.javaScriptEnabled = true
    settings.domStorageEnabled = true
    CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
}

private class SiteCheckClient(
    private val onLoading: (Boolean) -> Unit,
    private val onPassed: () -> Unit,
) : WebViewClient() {
    private var passed = false

    override fun onPageStarted(view: WebView, url: String?, favicon: Bitmap?) {
        onLoading(true)
    }

    override fun onPageFinished(view: WebView, url: String?) {
        onLoading(false)
        view.evaluateJavascript(CONTENT_TYPE_SCRIPT) { contentType ->
            if (!passed && contentType.contains("json")) {
                passed = true
                onPassed()
            }
        }
    }
}
