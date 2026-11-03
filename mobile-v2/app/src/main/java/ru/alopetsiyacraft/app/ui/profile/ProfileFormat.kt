package ru.alopetsiyacraft.app.ui.profile

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import ru.alopetsiyacraft.app.core.net.AchievementDto
import ru.alopetsiyacraft.app.core.net.MobileStatCategoryDto
import java.net.URLEncoder
import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val RU = Locale("ru")
private val PROFILE_DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy")
private val WALL_DATE = DateTimeFormatter.ofPattern("d MMMM", RU)
private val STATS_UPDATED = DateTimeFormatter.ofPattern("dd.MM.yyyy, HH:mm:ss", RU)
private val SHORT_DATE = DateTimeFormatter.ofPattern("d MMM", RU)

fun parseProfileDate(createdAt: String?): LocalDate? {
    if (createdAt.isNullOrBlank()) return null
    return runCatching {
        Instant.parse(createdAt).atZone(ZoneId.systemDefault()).toLocalDate()
    }.getOrNull()
}

fun formatProfileDate(createdAt: String?): String {
    val date = parseProfileDate(createdAt) ?: return "С —"
    return "С ${PROFILE_DATE.format(date)}"
}

fun formatWallDate(ts: Long): String {
    if (ts <= 0) return ""
    return WALL_DATE.format(Instant.ofEpochMilli(ts).atZone(ZoneId.systemDefault()))
}

fun formatStatsUpdatedAt(iso: String?): String? {
    if (iso.isNullOrBlank()) return null
    return runCatching {
        STATS_UPDATED.format(Instant.parse(iso).atZone(ZoneId.systemDefault()))
    }.getOrNull()
}

fun formatAchievementDate(ts: Long): String {
    if (ts <= 0) return ""
    return PROFILE_DATE.format(Instant.ofEpochMilli(ts).atZone(ZoneId.systemDefault()))
}

fun formatVkDate(ts: Long): String {
    if (ts <= 0) return ""
    val zone = ZoneId.systemDefault()
    val d = Instant.ofEpochMilli(ts).atZone(zone)
    val now = LocalDate.now(zone)
    val time = String.format(Locale.US, "%d:%02d", d.hour, d.minute)
    return when {
        d.toLocalDate() == now -> "сегодня в $time"
        d.toLocalDate() == now.minusDays(1) -> "вчера в $time"
        d.year == now.year -> "${SHORT_DATE.format(d).replace(".", "")} в $time"
        else -> "${SHORT_DATE.format(d).replace(".", "")} ${d.year} в $time"
    }
}

fun formatStatValue(value: Long, format: String): String {
    return when (format) {
        "playtime" -> {
            val hours = value / (20.0 * 3600.0)
            if (hours <= 0) "0 ч"
            else if (hours >= 100) "${Math.round(hours)} ч"
            else String.format(RU, "%.1f", hours).replace('.', ',') + " ч"
        }
        "distance" -> {
            val km = value / 100000.0
            if (km >= 1) {
                if (km >= 100) "${Math.round(km)} км"
                else String.format(RU, "%.1f", km).replace('.', ',') + " км"
            } else {
                NumberFormat.getIntegerInstance(RU).format(Math.round(value / 100.0)) + " м"
            }
        }
        else -> NumberFormat.getIntegerInstance(RU).format(value)
    }
}

fun formatStat(category: MobileStatCategoryDto?, value: Long): String =
    formatStatValue(value, category?.format ?: "raw")

fun statLabel(key: String, categories: List<MobileStatCategoryDto>): String {
    categories.firstOrNull { it.key == key }?.label?.let { return it }
    return when (key) {
        "deaths" -> "Смертей"
        "mob_kills" -> "Убито мобов"
        "player_kills" -> "Убито игроков"
        "blocks_mined" -> "Блоков добыто"
        "walk_one_cm" -> "Пройдено пешком"
        "damage_dealt" -> "Урона нанесено"
        "damage_taken" -> "Урона получено"
        "jumps" -> "Прыжков"
        "play_time" -> "Время в игре"
        else -> key
    }
}

fun statFormat(key: String, categories: List<MobileStatCategoryDto>): String =
    categories.firstOrNull { it.key == key }?.format ?: when (key) {
        "play_time" -> "playtime"
        "walk_one_cm" -> "distance"
        else -> "raw"
    }

/** Same short labels as the site radar. */
val RADAR_LABELS = mapOf(
    "deaths" to "Смерти",
    "mob_kills" to "Мобы",
    "player_kills" to "PvP",
    "blocks_mined" to "Блоки",
    "walk_one_cm" to "Ходьба",
    "damage_dealt" to "Урон+",
    "damage_taken" to "Урон−",
    "jumps" to "Прыжки",
    "play_time" to "Время",
)

val RADAR_ORDER = listOf(
    "deaths",
    "mob_kills",
    "player_kills",
    "blocks_mined",
    "walk_one_cm",
    "damage_dealt",
    "damage_taken",
    "jumps",
    "play_time",
)

private val BACKGROUND_STYLES: Map<String, List<Color>> = mapOf(
    "grass" to listOf(Color(0xFF16240F), Color(0xFF3F6D28), Color(0xFF5D9C3C), Color(0xFF8B7355)),
    "nether" to listOf(Color(0xFF250808), Color(0xFF6B1717), Color(0xFFD64545)),
    "end" to listOf(Color(0xFF0F0A1E), Color(0xFF2E1F4A), Color(0xFF8B5CF6)),
    "ocean" to listOf(Color(0xFF071A2B), Color(0xFF1F4E79), Color(0xFF4A90E2)),
    "sunset" to listOf(Color(0xFF2A1020), Color(0xFFB34A2F), Color(0xFFF2C94C)),
    "night" to listOf(Color(0xFF08080E), Color(0xFF1B1B2B), Color(0xFF3A3A5A)),
)

fun profileBackgroundBrush(value: String?): Brush? {
    val raw = value?.trim().orEmpty()
    if (raw.isEmpty() || raw == "default") return null
    if (raw.startsWith("#") && raw.length == 7) {
        val color = runCatching { Color(android.graphics.Color.parseColor(raw)) }.getOrNull()
        return color?.let { Brush.linearGradient(listOf(Color(0xFF0D0D0D), it)) }
    }
    val colors = BACKGROUND_STYLES[raw] ?: return null
    return Brush.linearGradient(colors)
}

fun socialValue(element: JsonElement?): String? {
    val primitive = element as? JsonPrimitive ?: return null
    return primitive.contentOrNull?.trim()?.takeIf { it.isNotEmpty() }
}

fun socialLabel(key: String): String = when (key) {
    "discord" -> "Discord"
    "telegram" -> "Telegram"
    "youtube" -> "YouTube"
    "twitch" -> "Twitch"
    "github" -> "GitHub"
    "website" -> "Сайт"
    else -> key
}

fun socialHref(key: String, raw: String): String? {
    val value = raw.trim()
    if (value.isEmpty()) return null
    if (key == "website") return if (value.startsWith("http://") || value.startsWith("https://")) value else "https://$value"
    if (key == "discord") return if (value.startsWith("http://") || value.startsWith("https://")) value else null
    val handle = value
        .replace(Regex("^@"), "")
        .replace(Regex("^https?://[^/]+/", RegexOption.IGNORE_CASE), "")
        .trimEnd('/')
    if (handle.isEmpty()) return null
    return when (key) {
        "telegram" -> "https://t.me/$handle"
        "youtube" -> if (value.startsWith("http://") || value.startsWith("https://")) value else "https://youtube.com/@$handle"
        "twitch" -> "https://twitch.tv/$handle"
        "github" -> "https://github.com/$handle"
        else -> null
    }
}

fun achievementIconUrl(icon: String?): String? {
    if (icon.isNullOrBlank()) return null
    val parts = icon.split(":", limit = 2)
    if (parts.size != 2 || parts[0].isBlank() || parts[1].isBlank()) return null
    val namespace = URLEncoder.encode(parts[0], "UTF-8").replace("+", "%20")
    val path = parts[1].split("/").filter { it.isNotEmpty() }
        .joinToString("/") { URLEncoder.encode(it, "UTF-8").replace("+", "%20") }
    return "/api/mc-icon/$namespace/$path"
}

fun achievementFrameColor(frame: String?): Color = when (frame) {
    "goal" -> Color(0xFFF2C94C)
    "challenge" -> Color(0xFFA855F7)
    else -> Color(0xFF7DBB52)
}

fun AchievementDto.iconUrl(): String? = achievementIconUrl(icon)

fun medalColor(rank: Int): Color? = when (rank) {
    1 -> Color(0xFFF2C94C)
    2 -> Color(0xFFC9C9C9)
    3 -> Color(0xFFC98B4B)
    else -> null
}
