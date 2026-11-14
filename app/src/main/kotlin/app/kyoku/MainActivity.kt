package app.kyoku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import app.kyoku.navigation.KyokuNavigation
import app.kyoku.ui.theme.KyokuTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val services = (application as KyokuApp).services
        setContent {
            KyokuTheme {
                KyokuNavigation(services)
            }
        }
    }
}
