package ru.alopetsiyacraft.app.ui.theme

import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Typography
import ru.alopetsiyacraft.app.R

/** Monocraft 400/600/700, bundled from src/app/fonts. */
val Monocraft = FontFamily(
    Font(R.font.monocraft_regular, FontWeight.Normal, FontStyle.Normal),
    Font(R.font.monocraft_semibold, FontWeight.SemiBold, FontStyle.Normal),
    Font(R.font.monocraft_bold, FontWeight.Bold, FontStyle.Normal),
)

private val noLigatures = "liga 0, calt 0, dlig 0"
private val trim = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None,
)
private val noFontPadding = PlatformTextStyle(includeFontPadding = false)

/**
 * Text styles carry the exact CSS sizes and line heights used by the site.
 * Sizes are in sp so the system font scale still works; the reference is 1.0.
 */
object McText {
    val Base = TextStyle(
        fontFamily = Monocraft,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.sp,
        fontFeatureSettings = noLigatures,
        lineHeightStyle = trim,
        platformStyle = noFontPadding,
    )

    val Body14 = Base.copy(fontSize = 14.sp, lineHeight = 20.sp)
    val Body14Relaxed = Body14.copy(lineHeight = 22.sp)
    val Body15 = Base.copy(fontSize = 15.sp, lineHeight = 21.sp)
    val Body13 = Base.copy(fontSize = 13.sp, lineHeight = 18.sp)
    val Body12 = Base.copy(fontSize = 12.sp, lineHeight = 16.sp)
    val Body11 = Base.copy(fontSize = 11.sp, lineHeight = 16.sp)
    val Body10 = Base.copy(fontSize = 10.sp, lineHeight = 14.sp)

    val H1 = Base.copy(
        fontWeight = FontWeight.Bold,
        fontSize = 30.4.sp,
        lineHeight = 28.9.sp,
        letterSpacing = 0.6.sp,
    )

    val Button = Base.copy(
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.4.sp,
        lineHeight = 15.84.sp,
        letterSpacing = 0.86.sp,
    )

    val Head = Base.copy(
        fontWeight = FontWeight.Bold,
        fontSize = 12.8.sp,
        lineHeight = 19.2.sp,
        letterSpacing = 1.28.sp,
    )

    val PanelHead = Head.copy(fontSize = 12.5.sp, letterSpacing = 1.5.sp)

    val Chip = Base.copy(fontSize = 11.52.sp, lineHeight = 17.28.sp, letterSpacing = 0.92.sp)

    val Label = Base.copy(
        fontWeight = FontWeight.Bold,
        fontSize = 11.2.sp,
        lineHeight = 16.8.sp,
        letterSpacing = 1.34.sp,
    )

    val SmallLabel = Base.copy(
        fontSize = 9.6.sp,
        lineHeight = 14.4.sp,
        letterSpacing = 1.34.sp,
    )

    val TinyLabel = Base.copy(
        fontSize = 11.2.sp,
        lineHeight = 16.8.sp,
        letterSpacing = 2.02.sp,
    )

    val StatValue = Base.copy(fontSize = 24.sp, lineHeight = 30.sp)

    val DrawerLink = Base.copy(fontSize = 14.sp, lineHeight = 20.sp)
    val DrawerSection = Base.copy(
        fontWeight = FontWeight.Bold,
        fontSize = 8.8.sp,
        lineHeight = 13.2.sp,
        letterSpacing = 1.58.sp,
    )
}

val McTypography = Typography(
    bodyLarge = McText.Base,
    bodyMedium = McText.Body14,
    bodySmall = McText.Body12,
    labelLarge = McText.Button,
    titleLarge = McText.H1,
)
