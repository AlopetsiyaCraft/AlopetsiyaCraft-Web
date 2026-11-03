package ru.alopetsiyacraft.app.ui.settings

import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.launch
import ru.alopetsiyacraft.app.R
import ru.alopetsiyacraft.app.core.net.MeDto
import ru.alopetsiyacraft.app.core.net.SessionState
import ru.alopetsiyacraft.app.ui.LocalAppContainer
import ru.alopetsiyacraft.app.ui.components.McButton
import ru.alopetsiyacraft.app.ui.components.McPanel
import ru.alopetsiyacraft.app.ui.components.McPanelHead
import ru.alopetsiyacraft.app.ui.components.McButtonSurface
import ru.alopetsiyacraft.app.ui.components.SiteHeader
import ru.alopetsiyacraft.app.ui.components.mcBodyBackground
import ru.alopetsiyacraft.app.ui.components.mcInset
import ru.alopetsiyacraft.app.ui.theme.McColors
import ru.alopetsiyacraft.app.ui.theme.McText
import java.io.File

private val SETTINGS_BODY_WIDTH = 291.dp

@Composable
fun SettingsScreen(
    vm: SettingsViewModel,
    session: SessionState,
    me: MeDto?,
    onOpenMenu: () -> Unit,
    onNotifications: () -> Unit,
    onHome: () -> Unit,
    onBackProfile: () -> Unit,
    onOpenLayout: () -> Unit,
    onRefreshSession: () -> Unit,
) {
    val context = LocalContext.current
    val app = LocalAppContainer.current
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val density = LocalDensity.current
    val titleShadow = Shadow(
        color = Color(0x8C000000),
        offset = Offset(with(density) { 3.dp.toPx() }, with(density) { 3.dp.toPx() }),
    )

    LaunchedEffect(me?.nickname) {
        val nick = me?.nickname
        if (!nick.isNullOrBlank() && vm.data == null && !vm.loading) vm.load(nick)
    }

    fun openUrl(path: String) {
        val base = app?.baseUrlStore?.current ?: "http://10.0.2.2:3000"
        val target = if (path.startsWith("http")) path else base.trimEnd('/') + path
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(target))) }
    }

    Column(
        Modifier
            .fillMaxSize()
            .mcBodyBackground()
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        SiteHeader(
            session = session,
            me = me,
            onOpenMenu = onOpenMenu,
            onLogin = {},
            onNotifications = onNotifications,
            onLogoClick = onHome,
        )
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(top = 48.dp, bottom = 48.dp + navBottom),
        ) {
            Text(
                "← Назад к профилю",
                style = McText.Body14,
                color = McColors.Green,
                modifier = Modifier.clickable(onClick = onBackProfile),
            )
            Spacer(Modifier.height(28.dp))
            Text(
                "НАСТРОЙКИ АККАУНТА",
                style = McText.Base.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    lineHeight = 22.8.sp,
                    letterSpacing = 0.96.sp,
                    shadow = titleShadow,
                ),
                color = McColors.Text,
                maxLines = 1,
            )
            Spacer(Modifier.height(30.dp))

            val data = vm.data
            when {
                data != null -> {
                    NicknameCard(
                        data = data,
                        onRefreshSession = onRefreshSession,
                        onOpenShop = { openUrl("/shop") },
                    )
                    Spacer(Modifier.height(24.dp))
                    AppearanceCard(
                        data = data,
                        onRefreshSession = onRefreshSession,
                        onOpenUrl = ::openUrl,
                    )
                    Spacer(Modifier.height(24.dp))
                    ProfileCustomizationCard(
                        data = data,
                        onRefreshSession = onRefreshSession,
                        onOpenShop = { openUrl("/shop") },
                    )
                    Spacer(Modifier.height(24.dp))
                    ProfileBlocksCard(onOpenLayout = onOpenLayout)
                    Spacer(Modifier.height(24.dp))
                    DiscordCard(
                        data = data,
                        onOpenUrl = ::openUrl,
                        onRefreshSession = onRefreshSession,
                    )
                }
                vm.loading -> Box(
                    Modifier.fillMaxWidth().mcInset().padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("Загрузка…", style = McText.Body14, color = McColors.TextMuted)
                }
                else -> Box(
                    Modifier.fillMaxWidth().mcInset().padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(vm.error ?: "Не удалось загрузить настройки", style = McText.Body14, color = McColors.Red)
                        Spacer(Modifier.height(12.dp))
                        McButton(
                            text = "Повторить",
                            onClick = { me?.nickname?.let(vm::load) },
                        )
                    }
                }
            }
        }
    }
}

/* ------------------------------------------------------------------ */
/* Nickname                                                            */
/* ------------------------------------------------------------------ */

@Composable
private fun NicknameCard(
    data: SettingsData,
    onRefreshSession: () -> Unit,
    onOpenShop: () -> Unit,
) {
    val api = LocalAppContainer.current?.api
    val scope = rememberCoroutineScope()
    var nickname by remember(data.nickname) { mutableStateOf(data.nickname) }
    var credits by remember(data.credits) { mutableStateOf(data.credits) }
    var baseline by remember(data.nickname) { mutableStateOf(data.nickname) }
    var message by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }
    val valid = nickname.length in 3..16 && nickname.all { it.isLetterOrDigit() || it == '_' }
    val enabled = valid && nickname != baseline && credits > 0 && !saving

    McPanel(Modifier.fillMaxWidth().heightIn(min = 219.22.dp)) {
        Column(Modifier.fillMaxWidth()) {
            McPanelHead(title = "Никнейм")
            Column(Modifier.padding(24.dp)) {
                Text("Ваш никнейм", style = McText.Body14, color = McColors.TextSecondary)
                Spacer(Modifier.height(8.dp))
                Row(
                    Modifier.fillMaxWidth().height(42.84.dp),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    SettingsInput(
                        value = nickname,
                        onValueChange = {
                            nickname = it.take(16)
                            message = null
                            error = null
                        },
                        placeholder = "",
                        modifier = Modifier.weight(1f).height(42.84.dp),
                    )
                    McButton(
                        text = if (saving) "Меняем…" else "Изменить",
                        onClick = {
                            if (!enabled) return@McButton
                            saving = true
                            error = null
                            message = null
                            scope.launch {
                                runCatching {
                                    api?.changeName(nickname.trim()) ?: error("Нет соединения")
                                }.onSuccess {
                                    credits = (credits - 1).coerceAtLeast(0)
                                    baseline = nickname.trim()
                                    message = "Никнейм обновлён!"
                                    onRefreshSession()
                                }.onFailure {
                                    error = it.message ?: "Ошибка"
                                }
                                saving = false
                            }
                        },
                        primary = true,
                        enabled = enabled,
                        modifier = Modifier.width(115.77.dp).height(40.dp),
                        style = McText.Body14.copy(fontWeight = FontWeight.SemiBold),
                        contentPadding = PaddingValues(horizontal = 15.2.dp, vertical = 8.dp),
                    )
                }
                if (error != null || message != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        error ?: message ?: "",
                        style = McText.Body14,
                        color = if (error != null) McColors.Red else McColors.GreenLight,
                    )
                }
                Spacer(Modifier.height(8.dp))
                val hint = buildAnnotatedString {
                    append("3-16 символов: буквы, цифры, подчёркивание. Оплаченных смен: ")
                    withStyle(SpanStyle(color = if (credits > 0) McColors.GreenLight else McColors.Red)) {
                        append(credits.toString())
                    }
                    if (credits < 1) {
                        append(" · ")
                        withStyle(
                            SpanStyle(
                                color = McColors.GreenLight,
                                textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline,
                            )
                        ) {
                            append("купить в магазине")
                        }
                    }
                }
                Text(
                    hint,
                    style = McText.Body12,
                    color = McColors.TextMuted,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clickable(enabled = credits < 1, onClick = onOpenShop),
                )
            }
        }
    }
}

/* ------------------------------------------------------------------ */
/* Appearance                                                          */
/* ------------------------------------------------------------------ */

private data class PickedImage(val file: File, val name: String)

@Composable
private fun AppearanceCard(
    data: SettingsData,
    onRefreshSession: () -> Unit,
    onOpenUrl: (String) -> Unit,
) {
    val api = LocalAppContainer.current?.api
    val context = LocalContext.current
    val app = LocalAppContainer.current
    val scope = rememberCoroutineScope()
    var skinUrl by remember(data.skinUrl) { mutableStateOf(data.skinUrl) }
    var capeUrl by remember(data.capeUrl) { mutableStateOf(data.capeUrl) }
    var model by remember(data.skinModel) { mutableStateOf(if (data.skinModel == "slim") "slim" else "wide") }
    var selected by remember { mutableStateOf<PickedImage?>(null) }
    var selectedType by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var uploading by remember { mutableStateOf(false) }
    var modelSaving by remember { mutableStateOf(false) }
    var removeSkinOpen by remember { mutableStateOf(false) }
    var removeCapeOpen by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        runCatching { inspectPickedPng(context, uri) }
            .onSuccess { (picked, type) ->
                selected?.file?.delete()
                selected = picked
                selectedType = type
                error = null
                message = if (type == "skin") "Скин выбран и готов к загрузке" else "Плащ выбран и готов к загрузке"
            }
            .onFailure { error = it.message ?: "Не удалось выбрать файл" }
    }

    fun saveSelected() {
        val picked = selected ?: return
        val type = selectedType ?: return
        uploading = true
        error = null
        message = null
        scope.launch {
            runCatching {
                if (type == "skin") {
                    api?.uploadSkin(picked.file, picked.name)?.skinUrl ?: error("Нет соединения")
                } else {
                    api?.uploadCape(picked.file, picked.name)?.capeUrl ?: error("Нет соединения")
                }
            }.onSuccess { url ->
                if (type == "skin") skinUrl = url else capeUrl = url
                selected?.file?.delete()
                selected = null
                selectedType = null
                message = if (type == "skin") "Скин обновлён!" else "Плащ обновлён!"
                onRefreshSession()
            }.onFailure { error = it.message ?: "Ошибка загрузки" }
            uploading = false
        }
    }

    fun changeModel(target: String) {
        if (target == model || modelSaving) return
        modelSaving = true
        scope.launch {
            runCatching { api?.setSkinModel(target) ?: error("Нет соединения") }
                .onSuccess {
                    model = target
                    message = "Модель сохранена — в игре обновится после перезахода"
                    onRefreshSession()
                }
                .onFailure { error = it.message ?: "Ошибка сохранения" }
            modelSaving = false
        }
    }

    McPanel(Modifier.fillMaxWidth().heightIn(min = 1108.38.dp)) {
        Column(Modifier.fillMaxWidth()) {
            McPanelHead(title = "Внешний вид")
            Column(Modifier.fillMaxWidth().padding(24.dp)) {
                Text(
                    "Загрузите PNG файл скина (64x64) или плаща (64x32, 22x17, 46x22). Сайт определит тип автоматически.",
                    style = McText.Body14,
                    color = McColors.TextSecondary,
                    modifier = Modifier.width(SETTINGS_BODY_WIDTH).height(80.dp),
                )
                Spacer(Modifier.height(24.dp))

                val previewFile = selected?.file
                val previewUrl = when {
                    previewFile != null -> previewFile
                    !skinUrl.isNullOrBlank() -> app?.resolveUrl(skinUrl)
                    !capeUrl.isNullOrBlank() -> app?.resolveUrl(capeUrl)
                    else -> null
                }
                Box(Modifier.fillMaxWidth()) {
                    Box(
                        Modifier
                            .align(Alignment.CenterStart)
                            .offset(x = 4.5.dp)
                            .requiredWidth(300.dp)
                            .height(400.dp)
                            .mcInset(),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (previewUrl != null) {
                            AsyncImage(
                                model = previewUrl,
                                contentDescription = "Предпросмотр",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize().padding(8.dp),
                            )
                        } else {
                            Text("У вас нет скина и плаща", style = McText.Body14, color = McColors.TextMuted)
                        }
                    }
                }
                if (skinUrl != null || capeUrl != null) {
                    Spacer(Modifier.height(8.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (skinUrl != null) {
                            McButton(
                                text = "Удалить скин",
                                onClick = { removeSkinOpen = true },
                                enabled = !deleting,
                                modifier = Modifier.weight(1f).height(36.dp),
                                style = McText.Body12,
                            )
                        }
                        if (capeUrl != null) {
                            McButton(
                                text = "Удалить плащ",
                                onClick = { removeCapeOpen = true },
                                enabled = !deleting,
                                modifier = Modifier.weight(1f).height(36.dp),
                                style = McText.Body12,
                            )
                        }
                    }
                } else {
                    Spacer(Modifier.height(40.dp))
                }

                Box(
                    Modifier
                        .width(SETTINGS_BODY_WIDTH)
                        .height(196.dp)
                        .mcInset()
                        .padding(16.dp),
                ) {
                    Column(Modifier.fillMaxSize()) {
                        Text("Модель персонажа", style = McText.Body14.copy(fontWeight = FontWeight.Medium), color = McColors.Text)
                        Spacer(Modifier.height(10.dp))
                        Row(Modifier.height(60.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ModelButton(
                                text = "СТИВ\n(ШИРОКАЯ)",
                                selected = model == "wide",
                                enabled = !modelSaving,
                                onClick = { changeModel("wide") },
                                modifier = Modifier.width(125.94.dp).height(60.dp),
                            )
                            ModelButton(
                                text = "АЛЕКС\n(ТОНКАЯ)",
                                selected = model == "slim",
                                enabled = !modelSaving,
                                onClick = { changeModel("slim") },
                                modifier = Modifier.width(121.06.dp).height(60.dp),
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Выбери под свой скин: тонкие руки (Алекс) или стандартные (Стив). Именно с такой моделью ты будешь виден в игре.",
                            style = McText.Body12,
                            color = McColors.TextMuted,
                            modifier = Modifier.height(64.dp),
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))

                Box(
                    Modifier
                        .width(SETTINGS_BODY_WIDTH)
                        .height(144.dp)
                        .clickable { picker.launch("image/png") }
                        .drawBehind {
                            drawRect(McColors.Bg)
                            drawRect(
                                McColors.BorderSoft,
                                style = Stroke(
                                    width = 2.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 8.dp.toPx())),
                                ),
                            )
                        }
                        .padding(32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "Перетащите файл сюда или нажмите для выбора",
                            style = McText.Body14,
                            color = McColors.Text,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Только .png (скин или плащ Minecraft)",
                            style = McText.Body12,
                            color = McColors.TextMuted,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        )
                    }
                }

                if (selectedType != null) {
                    Spacer(Modifier.height(12.dp))
                    Row(Modifier.width(SETTINGS_BODY_WIDTH), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        McButton(
                            text = if (uploading) "Сохранение…" else "Сохранить",
                            onClick = { saveSelected() },
                            primary = true,
                            enabled = !uploading,
                            modifier = Modifier.weight(1f).height(40.dp),
                            style = McText.Body14.copy(fontWeight = FontWeight.SemiBold),
                        )
                        McButton(
                            text = "Сбросить",
                            onClick = {
                                selected?.file?.delete()
                                selected = null
                                selectedType = null
                                message = null
                                error = null
                            },
                            enabled = !uploading,
                            modifier = Modifier.width(100.dp).height(40.dp),
                            style = McText.Body12,
                        )
                    }
                    if (uploading) {
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(
                            modifier = Modifier.width(SETTINGS_BODY_WIDTH).height(4.dp),
                            color = McColors.GreenLight,
                            trackColor = McColors.BgAlt,
                        )
                    }
                }
                if (error != null || message != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        error ?: message ?: "",
                        style = McText.Body14,
                        color = if (error != null) McColors.Red else McColors.GreenLight,
                    )
                }
                Spacer(Modifier.height(16.dp))

                Box(
                    Modifier.width(SETTINGS_BODY_WIDTH).height(100.dp).mcInset().padding(16.dp),
                ) {
                    Column {
                        Text("Где скачать:", style = McText.Body14.copy(fontWeight = FontWeight.Medium), color = McColors.Text)
                        Spacer(Modifier.height(4.dp))
                        Row {
                            Text("• Скины: ", style = McText.Body12, color = McColors.TextSecondary)
                            Text(
                                "namemc.com",
                                style = McText.Body12,
                                color = McColors.GreenLight,
                                modifier = Modifier.clickable { onOpenUrl("https://namemc.com/") },
                            )
                        }
                        Row {
                            Text("• Плащи: ", style = McText.Body12, color = McColors.TextSecondary)
                            Text(
                                "laby.net",
                                style = McText.Body12,
                                color = McColors.GreenLight,
                                modifier = Modifier.clickable { onOpenUrl("https://laby.net/ru/cloaks") },
                            )
                        }
                    }
                }
            }
        }
    }

    if (removeSkinOpen) {
        AlertDialog(
            onDismissRequest = { if (!deleting) removeSkinOpen = false },
            containerColor = McColors.Card,
            title = { Text("Удалить скин?", style = McText.Body14, color = McColors.Text) },
            text = { Text("Вы уверены, что хотите удалить скин?", style = McText.Body12, color = McColors.TextMuted) },
            confirmButton = {
                TextButton(
                    enabled = !deleting,
                    onClick = {
                        deleting = true
                        scope.launch {
                            runCatching { api?.deleteSkin() ?: error("Нет соединения") }
                                .onSuccess {
                                    skinUrl = null
                                    message = "Скин удалён"
                                    onRefreshSession()
                                }
                                .onFailure { error = it.message ?: "Ошибка удаления" }
                            deleting = false
                            removeSkinOpen = false
                        }
                    },
                ) { Text("Удалить", color = McColors.Red) }
            },
            dismissButton = { TextButton(onClick = { removeSkinOpen = false }, enabled = !deleting) { Text("Отмена", color = McColors.TextMuted) } },
        )
    }
    if (removeCapeOpen) {
        AlertDialog(
            onDismissRequest = { if (!deleting) removeCapeOpen = false },
            containerColor = McColors.Card,
            title = { Text("Удалить плащ?", style = McText.Body14, color = McColors.Text) },
            text = { Text("Вы уверены, что хотите удалить плащ?", style = McText.Body12, color = McColors.TextMuted) },
            confirmButton = {
                TextButton(
                    enabled = !deleting,
                    onClick = {
                        deleting = true
                        scope.launch {
                            runCatching { api?.deleteCape() ?: error("Нет соединения") }
                                .onSuccess {
                                    capeUrl = null
                                    message = "Плащ удалён"
                                    onRefreshSession()
                                }
                                .onFailure { error = it.message ?: "Ошибка удаления" }
                            deleting = false
                            removeCapeOpen = false
                        }
                    },
                ) { Text("Удалить", color = McColors.Red) }
            },
            dismissButton = { TextButton(onClick = { removeCapeOpen = false }, enabled = !deleting) { Text("Отмена", color = McColors.TextMuted) } },
        )
    }
}

@Composable
private fun ModelButton(
    text: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    McButtonSurface(
        onClick = onClick,
        primary = selected,
        enabled = enabled,
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
    ) {
        Text(
            text,
            style = McText.Base.copy(fontSize = 14.sp, lineHeight = 20.sp),
            color = if (selected) McColors.GreenInk else McColors.Text,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            maxLines = 2,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

private fun inspectPickedPng(context: Context, uri: Uri): Pair<PickedImage, String> {
    var name = "image.png"
    context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
        if (cursor.moveToFirst()) {
            val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (index >= 0) cursor.getString(index)?.let { name = it }
        }
    }
    val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
    val w = options.outWidth
    val h = options.outHeight
    val type = when {
        w == 64 && h == 64 -> "skin"
        (w == 64 && h == 32) || (w == 22 && h == 17) || (w == 46 && h == 22) -> "cape"
        else -> throw IllegalArgumentException("Неизвестный формат ${w}x$h. Скин: 64x64. Плащ: 64x32, 22x17, 46x22.")
    }
    val safe = name.replace(Regex("[^A-Za-z0-9._-]"), "_")
    val file = File(context.cacheDir, "settings-${System.currentTimeMillis()}-$safe")
    context.contentResolver.openInputStream(uri)?.use { input ->
        file.outputStream().use { output -> input.copyTo(output) }
    } ?: throw IllegalArgumentException("Только PNG файлы")
    if (file.length() > 2L * 1024L * 1024L) {
        file.delete()
        throw IllegalArgumentException("Файл больше 2 МБ")
    }
    return PickedImage(file, safe) to type
}

/* ------------------------------------------------------------------ */
/* Blocks / Discord                                                    */
/* ------------------------------------------------------------------ */

@Composable
private fun ProfileBlocksCard(onOpenLayout: () -> Unit) {
    McPanel(Modifier.fillMaxWidth().height(220.38.dp)) {
        Column(Modifier.fillMaxSize()) {
            McPanelHead(title = "Блоки профиля")
            Column(Modifier.fillMaxSize().padding(16.dp)) {
                Text(
                    "Порядок, ширина и видимость блоков на вкладке «Обзор». Открывается прямо в профиле — блоки можно таскать и растягивать.",
                    style = McText.Body14,
                    color = McColors.TextSecondary,
                )
                Spacer(Modifier.weight(1f))
                McButton(
                    text = "Настроить блоки",
                    onClick = onOpenLayout,
                    primary = true,
                    modifier = Modifier.width(158.81.dp).height(32.dp),
                    style = McText.Base.copy(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.SemiBold),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                )
            }
        }
    }
}

@Composable
private fun DiscordCard(
    data: SettingsData,
    onOpenUrl: (String) -> Unit,
    onRefreshSession: () -> Unit,
) {
    val api = LocalAppContainer.current?.api
    val scope = rememberCoroutineScope()
    var linkedId by remember(data.discordId) { mutableStateOf(data.discordId) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    McPanel(Modifier.fillMaxWidth().heightIn(min = 288.38.dp)) {
        Column(Modifier.fillMaxWidth()) {
            McPanelHead(title = "Интеграция Discord")
            Column(Modifier.padding(24.dp)) {
                Text(
                    "Нажми «Привязать Discord» — откроется страница авторизации Discord, где нужно нажать «Авторизовать». Сайт привяжет аккаунт, а бот добавит тебя на сервер и поставит ник и аватарку с сайта.",
                    style = McText.Body14,
                    color = McColors.TextSecondary,
                    modifier = Modifier.height(140.dp),
                )
                Spacer(Modifier.height(16.dp))
                if (!linkedId.isNullOrBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(8.dp).background(McColors.Green))
                        Spacer(Modifier.width(8.dp))
                        Text("Привязан Discord: $linkedId", style = McText.Body14, color = McColors.Text)
                    }
                    Spacer(Modifier.height(12.dp))
                    McButton(
                        text = if (busy) "Подождите…" else "Отвязать",
                        onClick = {
                            busy = true
                            scope.launch {
                                runCatching { api?.unlinkDiscord() ?: error("Нет соединения") }
                                    .onSuccess {
                                        linkedId = null
                                        message = "Привязка Discord удалена."
                                        onRefreshSession()
                                    }
                                    .onFailure { error = it.message ?: "Ошибка отвязки" }
                                busy = false
                            }
                        },
                        danger = true,
                        enabled = !busy,
                        modifier = Modifier.height(40.dp),
                        style = McText.Body14,
                    )
                } else if (data.oauthConfigured) {
                    McButton(
                        text = "Привязать Discord",
                        onClick = { onOpenUrl("/api/discord/oauth2") },
                        primary = true,
                        icon = painterResource(R.drawable.ic_discord),
                        modifier = Modifier.width(235.33.dp).height(40.dp),
                        style = McText.Body14.copy(fontWeight = FontWeight.SemiBold),
                        contentPadding = PaddingValues(horizontal = 15.2.dp, vertical = 8.dp),
                    )
                } else {
                    Text(
                        "Кнопка появится, когда администратор сайта добавит в .env DISCORD_CLIENT_SECRET (Client Secret приложения из Developer Portal).",
                        style = McText.Body12,
                        color = McColors.TextMuted,
                    )
                }
                if (message != null || error != null) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        error ?: message ?: "",
                        style = McText.Body14,
                        color = if (error != null) McColors.Red else McColors.GreenLight,
                    )
                }
            }
        }
    }
}
