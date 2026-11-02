package ru.alopetsiyacraft.app.ui.components

import androidx.compose.ui.graphics.Color

/**
 * Preset nick colours and profile frames, mirrored from
 * src/lib/profileCustomization.ts. API values are either preset ids or #rrggbb.
 */
object ProfileColors {
    private val nickPresets = mapOf(
        "green" to Color(0xFF7DBB52),
        "gold" to Color(0xFFF2C94C),
        "blue" to Color(0xFF4A90E2),
        "purple" to Color(0xFFA855F7),
        "red" to Color(0xFFD64545),
        "white" to Color(0xFFF4F4F4),
    )

    private val framePresets = mapOf(
        "gold" to Color(0xFFF2C94C),
        "green" to Color(0xFF7DBB52),
        "purple" to Color(0xFFA855F7),
        "blue" to Color(0xFF4A90E2),
        "red" to Color(0xFFD64545),
    )

    fun nickColor(value: String?): Color? {
        if (value.isNullOrBlank()) return null
        nickPresets[value]?.let { return it }
        return hex(value)
    }

    fun frameColor(value: String?): Color? {
        if (value.isNullOrBlank()) return null
        framePresets[value]?.let { return it }
        return hex(value)
    }

    private fun hex(value: String): Color? {
        if (!value.startsWith("#") || value.length != 7) return null
        return runCatching { Color(android.graphics.Color.parseColor(value)) }.getOrNull()
    }
}
