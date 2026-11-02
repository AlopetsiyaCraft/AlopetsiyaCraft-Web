package ru.alopetsiyacraft.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import ru.alopetsiyacraft.app.R

val Bg = Color(0xFF121212)
val Panel = Color(0xFF1E1E1E)
val Green = Color(0xFF7CC576)
val TextMain = Color(0xFFE6E6E6)
val Muted = Color(0xFF9A9A9A)
val Gold = Color(0xFFF2C94C)
val Blue = Color(0xFF4A90D9)
val Red = Color(0xFFE05A5A)

val PixelFont = FontFamily(
    Font(R.font.monocraft_regular, FontWeight.Normal),
    Font(R.font.monocraft_bold, FontWeight.Bold),
)

private val AppTypography = Typography(
    bodyLarge = TextStyle(fontFamily = PixelFont, fontSize = 15.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontFamily = PixelFont, fontSize = 13.sp, lineHeight = 19.sp),
    bodySmall = TextStyle(fontFamily = PixelFont, fontSize = 11.sp, lineHeight = 16.sp),
    titleLarge = TextStyle(fontFamily = PixelFont, fontWeight = FontWeight.Bold, fontSize = 22.sp),
    titleMedium = TextStyle(fontFamily = PixelFont, fontWeight = FontWeight.Bold, fontSize = 16.sp),
    titleSmall = TextStyle(fontFamily = PixelFont, fontWeight = FontWeight.Bold, fontSize = 13.sp),
    labelLarge = TextStyle(fontFamily = PixelFont, fontWeight = FontWeight.Bold, fontSize = 13.sp),
)

@Composable
fun AlopetsiyaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Green,
            onPrimary = Color.Black,
            background = Bg,
            onBackground = TextMain,
            surface = Panel,
            onSurface = TextMain,
            secondary = Gold,
            error = Red,
        ),
        typography = AppTypography,
        content = content,
    )
}
