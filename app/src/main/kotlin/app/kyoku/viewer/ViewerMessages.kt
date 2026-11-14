package app.kyoku.viewer

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Stable
class ViewerMessages(private val scope: CoroutineScope) {
    val viewerHost = SnackbarHostState()
    val sheetHost = SnackbarHostState()

    fun show(message: String, inSheet: Boolean) {
        val host = if (inSheet) sheetHost else viewerHost
        host.currentSnackbarData?.dismiss()
        scope.launch { host.showSnackbar(message) }
    }
}

@Composable
fun rememberViewerMessages(): ViewerMessages {
    val scope = rememberCoroutineScope()
    return remember(scope) { ViewerMessages(scope) }
}
