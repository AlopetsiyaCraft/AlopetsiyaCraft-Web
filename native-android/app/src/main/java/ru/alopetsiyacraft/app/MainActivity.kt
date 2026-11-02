package ru.alopetsiyacraft.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import ru.alopetsiyacraft.app.ui.AlopetsiyaTheme
import ru.alopetsiyacraft.app.ui.AppRoot

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // На Android 15+ edge-to-edge включён принудительно; экраны учитывают
        // системные отступы сами, поэтому включаем явно и на старых версиях.
        enableEdgeToEdge()
        setContent {
            AlopetsiyaTheme {
                AppRoot()
            }
        }
    }
}
