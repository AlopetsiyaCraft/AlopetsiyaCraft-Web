package ru.alopetsiyacraft.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkScheme = darkColorScheme(
    primary = McColors.Green,
    onPrimary = McColors.GreenInk,
    background = McColors.Bg,
    onBackground = McColors.Text,
    surface = McColors.Card,
    onSurface = McColors.Text,
    surfaceVariant = McColors.CardAlt,
    onSurfaceVariant = McColors.TextSecondary,
    outline = McColors.Border,
    error = McColors.Red,
)

@Composable
fun AlopetsiyaCraftTheme(content: @Composable () -> Unit) {
    // The site is dark by default; the light theme is a later feature.
    @Suppress("UNUSED_EXPRESSION")
    isSystemInDarkTheme()
    MaterialTheme(
        colorScheme = DarkScheme,
        typography = McTypography,
        content = content,
    )
}
