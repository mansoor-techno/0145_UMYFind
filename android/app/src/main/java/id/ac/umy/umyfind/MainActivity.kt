package id.ac.umy.umyfind

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import id.ac.umy.umyfind.navigation.AppNavHost
import id.ac.umy.umyfind.ui.theme.UMYFindTheme

/** The only Activity. Every screen is a Jetpack Compose function (Guideline B.7, D.10). */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as UMYFindApp).container
        setContent {
            UMYFindTheme {
                AppNavHost(sessionStore = container.sessionStore)
            }
        }
    }
}
