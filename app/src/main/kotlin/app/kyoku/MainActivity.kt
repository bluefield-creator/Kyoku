package app.kyoku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import app.kyoku.browse.BrowseScreen
import app.kyoku.browse.BrowseViewModel
import app.kyoku.ui.theme.KyokuTheme

class MainActivity : ComponentActivity() {
    private val browseViewModel: BrowseViewModel by viewModels {
        viewModelFactory { initializer { BrowseViewModel((application as KyokuApp).booru) } }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KyokuTheme {
                BrowseScreen(browseViewModel)
            }
        }
    }
}
