package ru.alopetsiyacraft.mobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import ru.alopetsiyacraft.mobile.ui.AppRoot
import ru.alopetsiyacraft.mobile.ui.theme.AlopetsiyaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AlopetsiyaTheme { AppRoot() }
        }
    }
}
