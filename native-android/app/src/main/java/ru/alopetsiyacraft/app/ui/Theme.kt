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

// Палитра 1:1 с сайтом (globals.css).
val Bg = Color(0xFF121212)
val BgAlt = Color(0xFF1B1B1B)
val Card = Color(0xFF2B2B2B)
val CardAlt = Color(0xFF363636)
val Line = Color(0xFF000000)
val TextMain = Color(0xFFF4F4F4)
val TextSecondary = Color(0xFFC4C4C4)
val Muted = Color(0xFFA0A0A0)
val Green = Color(0xFF5D9C3C)
val GreenDark = Color(0xFF3F6D28)
val GreenLight = Color(0xFF7DBB52)
val Gold = Color(0xFFF2C94C)
val Red = Color(0xFFD64545)
val Blue = Color(0xFF4A90E2)
val Dirt = Color(0xFF8B7355)

val PixelFont = FontFamily(
    Font(R.font.monocraft_regular, FontWeight.Normal),
    Font(R.font.monocraft_bold, FontWeight.Bold),
)

private val AppTypography = Typography(
    bodyLarge = TextStyle(fontFamily = PixelFont, fontSize = 14.sp, lineHeight = 21.sp),
    bodyMedium = TextStyle(fontFamily = PixelFont, fontSize = 12.sp, lineHeight = 18.sp),
    bodySmall = TextStyle(fontFamily = PixelFont, fontSize = 10.sp, lineHeight = 15.sp),
    titleLarge = TextStyle(fontFamily = PixelFont, fontWeight = FontWeight.Bold, fontSize = 26.sp),
    titleMedium = TextStyle(fontFamily = PixelFont, fontWeight = FontWeight.Bold, fontSize = 16.sp),
    titleSmall = TextStyle(fontFamily = PixelFont, fontWeight = FontWeight.Bold, fontSize = 12.sp),
    labelLarge = TextStyle(fontFamily = PixelFont, fontWeight = FontWeight.Bold, fontSize = 12.sp),
)

@Composable
fun AlopetsiyaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Green,
            onPrimary = Color(0xFF0F1A08),
            background = Bg,
            onBackground = TextMain,
            surface = Card,
            onSurface = TextMain,
            secondary = Gold,
            error = Red,
        ),
        typography = AppTypography,
        content = content,
    )
}
