package ru.alopetsiyacraft.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.SystemBarStyle
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import ru.alopetsiyacraft.app.ui.LocalAppContainer
import ru.alopetsiyacraft.app.ui.nav.AppRoot
import ru.alopetsiyacraft.app.ui.theme.AlopetsiyaCraftTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb()),
        )
        val container = (application as AlopetsiyaApp).container
        val startRoute = if (BuildConfig.DEBUG) intent?.getStringExtra("start_route") else null
        setContent {
            CompositionLocalProvider(LocalAppContainer provides container) {
                AlopetsiyaCraftTheme {
                    AppRoot(startRoute = startRoute)
                }
            }
        }
    }
}
