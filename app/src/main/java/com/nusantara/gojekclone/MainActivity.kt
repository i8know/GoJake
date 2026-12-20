package com.nusantara.gojekclone

import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.nusantara.gojekclone.domain.model.AppThemeMode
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
            val themeMode by repository.themeMode.collectAsState()
            val systemDark = isSystemInDarkTheme()
            val darkTheme = when (themeMode) {
                AppThemeMode.SYSTEM -> systemDark
                AppThemeMode.LIGHT -> false
                AppThemeMode.DARK -> true
            }
            var darkHeroTop by remember { mutableStateOf(false) }

            LaunchedEffect(darkTheme, darkHeroTop) {
                enableEdgeToEdge(
                    statusBarStyle = if (darkTheme || darkHeroTop) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    },
                    navigationBarStyle = if (darkTheme) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    },
                )
            }

            GoJakeTheme(darkTheme = darkTheme) {
                AppNavGraph(
                    repository = repository,
                    incomingGuardianToken = pendingGuardianToken,
                    onConsumedGuardianToken = { pendingGuardianToken = null },
                    onDarkHeroHeaderChanged = { darkHeroTop = it },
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
