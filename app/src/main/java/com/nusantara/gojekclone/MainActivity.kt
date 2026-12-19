package com.nusantara.gojekclone

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.nusantara.gojekclone.ui.navigation.AppNavGraph
import com.nusantara.gojekclone.ui.theme.GoJakeTheme

class MainActivity : ComponentActivity() {

    private var pendingGuardianToken by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        pendingGuardianToken = extractGuardianToken(intent)

        val repository = (application as GoJakeApp).container.repository
        setContent {
            GoJakeTheme {
                AppNavGraph(
                    repository = repository,
                    incomingGuardianToken = pendingGuardianToken,
                    onConsumedGuardianToken = { pendingGuardianToken = null },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        extractGuardianToken(intent)?.let { token ->
            pendingGuardianToken = token
        }
    }

    private fun extractGuardianToken(intent: Intent?): String? {
        val data = intent?.data ?: return null
        if (data.scheme == "gojekclone" && data.host == "guardian") {
            return data.pathSegments.firstOrNull()?.takeIf { it.isNotBlank() }
        }
        return null
    }
}
