package dev.hush.launcher

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dev.hush.launcher.ui.HushApp
import dev.hush.launcher.ui.theme.HushTheme

class MainActivity : ComponentActivity() {

    private val container get() = (application as HushApplication).container

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HushTheme {
                HushApp(container)
            }
        }
    }

    // HOME press while alive (singleTask) lands here: always reset to Home.
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        container.navigator.goHome()
    }
}
