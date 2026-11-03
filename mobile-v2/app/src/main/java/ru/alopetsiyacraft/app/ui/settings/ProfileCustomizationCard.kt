package ru.alopetsiyacraft.app.ui.settings

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.launch
import ru.alopetsiyacraft.app.R
import ru.alopetsiyacraft.app.core.net.AchievementDto
import ru.alopetsiyacraft.app.core.net.ProfileSaveRequest
import ru.alopetsiyacraft.app.ui.LocalAppContainer
import ru.alopetsiyacraft.app.ui.components.McButton
import ru.alopetsiyacraft.app.ui.components.McPanel
import ru.alopetsiyacraft.app.ui.components.McPanelHead
import ru.alopetsiyacraft.app.ui.components.PlayerHead
import ru.alopetsiyacraft.app.ui.components.mcInset
import ru.alopetsiyacraft.app.ui.profile.iconUrl
import ru.alopetsiyacraft.app.ui.theme.McColors
import ru.alopetsiyacraft.app.ui.theme.McText
import java.io.File

private data class NickColorPreset(val id: String, val label: String, val color: String)
private data class BackgroundPreset(val id: String, val label: String)
private data class FramePreset(val id: String, val label: String, val color: String)

private val NICK_PRESETS = listOf(
    NickColorPreset("default", "Обычный", "#f4f4f4"),
    NickColorPreset("green", "Зелёный", "#7dbb52"),
    NickColorPreset("gold", "Золотой", "#f2c94c"),
    NickColorPreset("blue", "Синий", "#4a90e2"),
    NickColorPreset("purple", "Фиолетовый", "#a855f7"),
    NickColorPreset("red", "Красный", "#d64545"),
    NickColorPreset("white", "Белый", "#f4f4f4"),
)

private val BG_PRESETS = listOf(
    BackgroundPreset("default", "Пиксельный"),
    BackgroundPreset("grass", "Трава"),
    BackgroundPreset("nether", "Нижний мир"),
    BackgroundPreset("end", "Энд"),
    BackgroundPreset("ocean", "Океан"),
    BackgroundPreset("sunset", "Закат"),
    BackgroundPreset("night", "Ночь"),
)

private val FRAME_PRESETS = listOf(
    FramePreset("none", "Без рамки", ""),
    FramePreset("gold", "Золотая", "#f2c94c"),
    FramePreset("green", "Изумрудная", "#7dbb52"),
    FramePreset("purple", "Аметистовая", "#a855f7"),
    FramePreset("blue", "Алмазная", "#4a90e2"),
    FramePreset("red", "Редстоун", "#d64545"),
)

private val SOCIAL_FIELDS = listOf(
    "discord" to ("Discord" to "username или ссылка"),
    "telegram" to ("Telegram" to "@telegram"),
    "youtube" to ("YouTube" to "@youtube"),
    "twitch" to ("Twitch" to "@twitch"),
    "github" to ("GitHub" to "@github"),
    "website" to ("Сайт" to "https://example.com"),
)

private fun initialNickSelection(hex: String): String {
    if (hex.isBlank()) return "default"
    return NICK_PRESETS.firstOrNull { it.color.equals(hex, ignoreCase = true) }?.id ?: hex
}

private fun nickPayload(value: String): String = if (value == "default") "" else value

private fun snap(
    nick: String,
    bg: String,
    frame: String,
    socials: Map<String, String>,
    featured: List<Long>,
): String = listOf(
    nickPayload(nick),
    bg,
    frame,
    SOCIAL_FIELDS.joinToString("|") { (key, _) -> "$key=${socials[key].orEmpty().trim()}" },
    featured.joinToString(","),
).joinToString(";")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileCustomizationCard(
    data: SettingsData,
    onRefreshSession: () -> Unit,
    onOpenShop: () -> Unit,
) {
    val api = LocalAppContainer.current?.api
    val scope = rememberCoroutineScope()
    var nickColor by remember(data.nickColor) { mutableStateOf(initialNickSelection(data.nickColor)) }
    var profileBg by remember(data.profileBg, data.profileBgImage) {
        mutableStateOf(if (data.profileBgImage.isNotBlank()) "" else data.profileBg.ifBlank { "default" })
    }
    var bgImage by remember(data.profileBgImage) { mutableStateOf(data.profileBgImage) }
    var profileFrame by remember(data.profileFrame) {
        mutableStateOf(if (data.unlockedFrames.contains(data.profileFrame)) data.profileFrame else "")
    }
    var socials by remember(data.socials) { mutableStateOf(data.socials) }
    var featured by remember(data.featured) { mutableStateOf(data.featured) }
    var customColorDialog by remember { mutableStateOf(false) }
    var customColorText by remember { mutableStateOf(if (nickColor.startsWith("#")) nickColor else "#7dbb52") }
    var customColorError by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }
    var uploading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    val bgPickerReal = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        runCatching { copyBackground(context, uri) }
            .onSuccess { (file, name, mime) ->
                uploading = true
                error = null
                scope.launch {
                    runCatching {
                        api?.uploadProfileBg(file, name, mime) ?: error("Нет соединения")
                    }.onSuccess {
                        bgImage = it.profileBgImage
                        profileBg = ""
                        message = "Свой фон загружен"
                        onRefreshSession()
                    }.onFailure { error = it.message ?: "Не удалось загрузить фон" }
                    file.delete()
                    uploading = false
                }
            }
            .onFailure { error = it.message ?: "Не удалось выбрать файл" }
    }

    val initialSnapshot = remember(data) {
        snap(
            initialNickSelection(data.nickColor),
            if (data.profileBgImage.isNotBlank()) "" else data.profileBg.ifBlank { "default" },
            if (data.unlockedFrames.contains(data.profileFrame)) data.profileFrame else "",
            data.socials,
            data.featured,
        )
    }
    var baseline by remember(initialSnapshot) { mutableStateOf(initialSnapshot) }
    val dirty = snap(nickColor, profileBg, profileFrame, socials, featured) != baseline

    fun save() {
        if (!dirty || saving) return
        saving = true
        error = null
        message = null
        scope.launch {
            runCatching {
                api?.saveProfileCustomization(
                    ProfileSaveRequest(
                        nickColor = nickPayload(nickColor),
                        profileBg = profileBg,
                        profileFrame = profileFrame,
                        socials = socials.mapValues { it.value.trim() }.filterValues { it.isNotEmpty() },
                        featuredAchievements = featured,
                    )
                ) ?: error("Нет соединения")
            }.onSuccess {
                if (profileBg.isNotBlank()) bgImage = ""
                baseline = snap(nickColor, profileBg, profileFrame, socials, featured)
                message = "Профиль сохранён"
                onRefreshSession()
            }.onFailure { error = it.message ?: "Ошибка сохранения" }
            saving = false
        }
    }

    McPanel(Modifier.fillMaxWidth().heightIn(min = 1540.11.dp)) {
        Column(Modifier.fillMaxWidth()) {
            McPanelHead(title = "Оформление профиля")
            Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(24.dp)) {
                // Nick colour
                Column(Modifier.fillMaxWidth().height(184.dp)) {
                    SettingsSectionHeading("Цвет ника")
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        NICK_PRESETS.forEach { preset ->
                            val active = nickColor == preset.id || (preset.id == "default" && nickColor == "default")
                            NickColorButton(
                                preset = preset,
                                active = active,
                                width = when (preset.id) {
                                    "blue", "white" -> 84.dp
                                    "purple" -> 124.dp
                                    "gold", "red" -> 100.dp
                                    else -> 100.dp
                                },
                                height = 32.dp,
                                onClick = { nickColor = if (preset.id == "default") "default" else preset.id },
                            )
                        }
                        val customActive = nickColor.startsWith("#")
                        Row(
                            Modifier
                                .width(92.dp)
                                .height(36.dp)
                                .border(2.dp, McColors.Border)
                                .background(if (customActive) McColors.Green else McColors.Bg)
                                .clickable { customColorDialog = true }
                                .padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                "Свой",
                                style = McText.Base.copy(fontSize = 12.sp, lineHeight = 16.sp),
                                color = if (customActive) McColors.GreenInk else McColors.TextMuted,
                                maxLines = 1,
                            )
                            Box(
                                Modifier
                                    .size(width = 32.dp, height = 24.dp)
                                    .background(parseHex(nickColor) ?: Color(0xFF7DBB52))
                                    .border(1.dp, McColors.Border),
                            )
                        }
                    }
                }

                // Background
                Column(Modifier.fillMaxWidth().height(379.77.dp)) {
                    SettingsSectionHeading("Фон профиля")
                    Spacer(Modifier.height(8.dp))
                    BG_PRESETS.chunked(3).forEachIndexed { rowIndex, row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { preset ->
                                BackgroundTile(
                                    preset = preset,
                                    active = profileBg == preset.id && bgImage.isBlank(),
                                    onClick = {
                                        profileBg = preset.id
                                        bgImage = ""
                                    },
                                )
                            }
                        }
                        if (rowIndex < 2) Spacer(Modifier.height(8.dp))
                    }
                    Spacer(Modifier.height(12.dp))
                    if (!data.bgUnlocked) {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(126.dp)
                                .border(2.dp, McColors.Border)
                                .background(McColors.Bg)
                                .padding(14.dp),
                        ) {
                            Column(Modifier.fillMaxSize()) {
                                Text("Свой фон", style = McText.Body14.copy(fontWeight = FontWeight.SemiBold), color = McColors.Text)
                                Text(
                                    "Разовая покупка в магазине — 100 BLD.",
                                    style = McText.Body12,
                                    color = McColors.TextMuted,
                                )
                                Spacer(Modifier.height(14.dp))
                                McButton(
                                    text = "Купить в магазине",
                                    onClick = onOpenShop,
                                    primary = true,
                                    modifier = Modifier.width(176.25.dp).height(32.dp),
                                    style = McText.Base.copy(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.SemiBold),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                )
                            }
                        }
                    } else {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .heightIn(min = 126.dp)
                                .border(2.dp, McColors.Border)
                                .background(McColors.Bg)
                                .padding(14.dp),
                        ) {
                            Column {
                                Text("Свой фон", style = McText.Body14.copy(fontWeight = FontWeight.SemiBold), color = McColors.Text)
                                Text(
                                    "PNG, JPEG или WebP до 8 МБ. Загрузка применяется сразу и заменяет пресет.",
                                    style = McText.Body12,
                                    color = McColors.TextMuted,
                                )
                                Spacer(Modifier.height(8.dp))
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (bgImage.isNotBlank()) {
                                        AsyncImage(
                                            model = LocalAppContainer.current?.resolveUrl(bgImage),
                                            contentDescription = "Свой фон",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.width(160.dp).height(64.dp).border(2.dp, McColors.Border),
                                        )
                                    }
                                    McButton(
                                        text = if (uploading) "Загружаем…" else if (bgImage.isNotBlank()) "Заменить" else "Загрузить",
                                        onClick = { bgPickerReal.launch("image/*") },
                                        enabled = !uploading,
                                        modifier = Modifier.height(32.dp),
                                        style = McText.Body12,
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    )
                                    if (bgImage.isNotBlank()) {
                                        McButton(
                                            text = "Удалить",
                                            onClick = {
                                                scope.launch {
                                                    uploading = true
                                                    runCatching { api?.deleteProfileBg() ?: error("Нет соединения") }
                                                        .onSuccess {
                                                            bgImage = ""
                                                            message = "Свой фон удалён"
                                                            onRefreshSession()
                                                        }
                                                        .onFailure { error = it.message ?: "Ошибка удаления" }
                                                    uploading = false
                                                }
                                            },
                                            enabled = !uploading,
                                            danger = true,
                                            modifier = Modifier.height(32.dp),
                                            style = McText.Body12,
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        )
                                    }
                                }
                                if (uploading) {
                                    Spacer(Modifier.height(6.dp))
                                    LinearProgressIndicator(
                                        modifier = Modifier.fillMaxWidth().height(4.dp),
                                        color = McColors.GreenLight,
                                        trackColor = McColors.BgAlt,
                                    )
                                }
                            }
                        }
                    }
                }

                // Frame
                Column(Modifier.fillMaxWidth().heightIn(min = 100.dp)) {
                    SettingsSectionHeading("Рамка аватара")
                    Spacer(Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        FRAME_PRESETS.filter { it.id == "none" || data.unlockedFrames.contains(it.id) }.forEach { frame ->
                            val active = (profileFrame.ifBlank { "none" }) == frame.id
                            Row(
                                Modifier
                                    .width(120.dp)
                                    .height(32.dp)
                                    .border(2.dp, McColors.Border)
                                    .background(if (active) McColors.Green else McColors.Bg)
                                    .clickable { profileFrame = if (frame.id == "none") "" else frame.id }
                                    .padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Box(
                                    Modifier
                                        .size(16.dp)
                                        .background(McColors.CardAlt)
                                        .border(2.dp, if (frame.color.isBlank()) McColors.Border else parseHex(frame.color) ?: McColors.Border),
                                )
                                Text(
                                    frame.label,
                                    style = McText.Base.copy(fontSize = 12.sp, lineHeight = 16.sp),
                                    color = if (active) McColors.GreenInk else McColors.TextSecondary,
                                )
                            }
                        }
                    }
                    if (data.unlockedFrames.size <= 1) {
                        Spacer(Modifier.height(8.dp))
                        val text = buildAnnotatedString {
                            append("Пока доступна только «Без рамки». ")
                            withStyle(SpanStyle(color = McColors.GreenLight)) { append("Рамки продаются в магазине") }
                            append(".")
                        }
                        Text(
                            text,
                            style = McText.Body12,
                            color = McColors.TextMuted,
                            modifier = Modifier.height(32.dp).clickable(onClick = onOpenShop),
                        )
                    }
                }

                // Socials
                Column(Modifier.fillMaxWidth().height(455.97.dp)) {
                    SettingsSectionHeading("Соцсети")
                    Spacer(Modifier.height(8.dp))
                    SOCIAL_FIELDS.forEachIndexed { index, (key, labels) ->
                        Column(Modifier.height(61.33.dp)) {
                            Text(labels.first, style = McText.Body12, color = McColors.TextMuted)
                            Spacer(Modifier.height(4.dp))
                            SettingsInput(
                                value = socials[key].orEmpty(),
                                onValueChange = { socials = socials + (key to it.take(200)) },
                                placeholder = labels.second,
                                height = 41.33.dp,
                                imeAction = if (index == SOCIAL_FIELDS.lastIndex) ImeAction.Done else ImeAction.Next,
                            )
                        }
                        if (index != SOCIAL_FIELDS.lastIndex) Spacer(Modifier.height(12.dp))
                    }
                }

                // Featured achievements
                Column(Modifier.fillMaxWidth().heightIn(min = 168.dp)) {
                    SettingsSectionHeading("Витрина достижений")
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Выбери до 3 достижений, которые будут видны в профиле. Сейчас выбрано: ${featured.size}/3.",
                        style = McText.Body12,
                        color = McColors.TextMuted,
                        modifier = Modifier.height(48.dp),
                    )
                    Spacer(Modifier.height(8.dp))
                    if (data.achievements.isEmpty()) {
                        Box(
                            Modifier.fillMaxWidth().height(88.dp).mcInset(),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                "У тебя пока нет достижений — они появятся, когда сервер их пришлёт.",
                                style = McText.Body14,
                                color = McColors.TextMuted,
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            data.achievements.take(50).forEach { achievement ->
                                val active = achievement.id in featured
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 52.dp)
                                        .border(2.dp, if (active) McColors.GreenLight else McColors.Border)
                                        .background(if (active) Color(0x247DBB52) else McColors.Bg)
                                        .clickable {
                                            featured = when {
                                                achievement.id in featured -> featured - achievement.id
                                                featured.size >= 3 -> featured
                                                else -> featured + achievement.id
                                            }
                                        }
                                        .padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    AchievementIconSmall(achievement)
                                    Column(Modifier.weight(1f)) {
                                        Text(achievement.title, style = McText.Body12.copy(fontWeight = FontWeight.SemiBold), color = McColors.Text, maxLines = 1)
                                        achievement.description?.let {
                                            Text(it, style = McText.Base.copy(fontSize = 9.28.sp, lineHeight = 13.92.sp), color = McColors.TextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (error != null) {
                    Text(
                        error ?: "",
                        style = McText.Body14,
                        color = McColors.Red,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(2.dp, McColors.Border)
                            .background(Color(0x24D64545))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }
                if (message != null) {
                    Text(
                        message ?: "",
                        style = McText.Body14,
                        color = McColors.GreenLight,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(2.dp, McColors.Border)
                            .background(Color(0x297DBB52))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }
                McButton(
                    text = if (saving) "Сохраняем…" else if (dirty) "Сохранить оформление" else "Нет изменений",
                    onClick = { save() },
                    primary = true,
                    enabled = dirty && !saving,
                    modifier = Modifier
                        .width(if (dirty || saving) 239.47.dp else 168.27.dp)
                        .height(40.dp),
                    style = McText.Body14.copy(fontWeight = FontWeight.SemiBold),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                )
            }
        }
    }

    if (customColorDialog) {
        AlertDialog(
            onDismissRequest = { customColorDialog = false },
            containerColor = McColors.Card,
            title = { Text("Свой цвет ника", style = McText.Body14, color = McColors.Text) },
            text = {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(Modifier.size(24.dp).background(parseHex(customColorText) ?: McColors.Bg).border(2.dp, McColors.Border))
                        SettingsInput(
                            value = customColorText,
                            onValueChange = {
                                customColorText = it.take(7)
                                customColorError = null
                            },
                            placeholder = "#7dbb52",
                            modifier = Modifier.weight(1f),
                            height = 42.84.dp,
                        )
                    }
                    customColorError?.let {
                        Spacer(Modifier.height(6.dp))
                        Text(it, style = McText.Body12, color = McColors.Red)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (Regex("^#[0-9a-fA-F]{6}$").matches(customColorText)) {
                        nickColor = customColorText.lowercase()
                        customColorDialog = false
                    } else {
                        customColorError = "Введите цвет в формате #RRGGBB"
                    }
                }) { Text("Применить", color = McColors.GreenLight) }
            },
            dismissButton = { TextButton(onClick = { customColorDialog = false }) { Text("Отмена", color = McColors.TextMuted) } },
        )
    }
}

@Composable
private fun NickColorButton(
    preset: NickColorPreset,
    active: Boolean,
    width: androidx.compose.ui.unit.Dp,
    height: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit,
) {
    Row(
        Modifier
            .width(width)
            .height(height)
            .border(2.dp, McColors.Border)
            .background(if (active) McColors.Green else McColors.Bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(Modifier.size(12.dp).background(parseHex(preset.color) ?: McColors.Text).border(1.dp, McColors.Border))
        Text(
            preset.label,
            style = McText.Base.copy(fontSize = 12.sp, lineHeight = 16.sp),
            color = if (active) McColors.GreenInk else McColors.TextSecondary,
            maxLines = 1,
        )
    }
}

@Composable
private fun BackgroundTile(
    preset: BackgroundPreset,
    active: Boolean,
    onClick: () -> Unit,
) {
    Column(
        Modifier
            .width(91.66.dp)
            .height(65.92.dp)
            .border(2.dp, if (active) McColors.GreenLight else McColors.Border)
            .clickable(onClick = onClick),
    ) {
        PreviewGradient(preset.id, Modifier.fillMaxWidth().height(40.dp))
        Box(
            Modifier.fillMaxWidth().weight(1f).background(McColors.Card).padding(horizontal = 6.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            Text(
                preset.label,
                style = McText.Base.copy(fontSize = 9.28.sp, lineHeight = 12.sp),
                color = McColors.TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Clip,
            )
        }
    }
}

@Composable
private fun AchievementIconSmall(achievement: AchievementDto) {
    val app = LocalAppContainer.current
    var failed by remember(achievement.icon) { mutableStateOf(false) }
    val url = achievement.iconUrl()
    Box(
        Modifier.size(28.dp).background(McColors.Bg).border(2.dp, McColors.Border),
        contentAlignment = Alignment.Center,
    ) {
        if (url != null && !failed) {
            AsyncImage(
                model = app?.resolveUrl(url),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(20.dp),
                onError = { failed = true },
            )
        } else {
            Text("★", style = McText.Body12, color = McColors.GreenLight)
        }
    }
}

private fun parseHex(value: String?): Color? {
    if (value == null || !Regex("^#[0-9a-fA-F]{6}$").matches(value)) return null
    return runCatching { Color(android.graphics.Color.parseColor(value)) }.getOrNull()
}

private fun copyBackground(context: Context, uri: Uri): Triple<File, String, String> {
    var name = "profile-bg.webp"
    context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
        if (cursor.moveToFirst()) {
            val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (index >= 0) cursor.getString(index)?.let { name = it }
        }
    }
    val mime = context.contentResolver.getType(uri) ?: "image/webp"
    if (!mime.startsWith("image/")) throw IllegalArgumentException("Поддерживаются PNG, JPEG и WebP")
    if (name.substringAfterLast('.', "").lowercase() !in setOf("png", "jpg", "jpeg", "webp")) {
        throw IllegalArgumentException("Поддерживаются PNG, JPEG и WebP")
    }
    val safe = name.replace(Regex("[^A-Za-z0-9._-]"), "_")
    val file = File(context.cacheDir, "settings-bg-${System.currentTimeMillis()}-$safe")
    context.contentResolver.openInputStream(uri)?.use { input ->
        file.outputStream().use { output -> input.copyTo(output) }
    } ?: throw IllegalArgumentException("Не удалось открыть файл")
    if (file.length() > 8L * 1024L * 1024L) {
        file.delete()
        throw IllegalArgumentException("Файл больше 8 МБ")
    }
    return Triple(file, safe, mime)
}
