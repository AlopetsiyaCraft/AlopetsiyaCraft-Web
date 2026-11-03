package ru.alopetsiyacraft.app.ui.settings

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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import ru.alopetsiyacraft.app.core.net.MeDto
import ru.alopetsiyacraft.app.core.net.ProfileLayoutItemDto
import ru.alopetsiyacraft.app.core.net.SessionState
import ru.alopetsiyacraft.app.ui.LocalAppContainer
import ru.alopetsiyacraft.app.ui.components.McButton
import ru.alopetsiyacraft.app.ui.components.McButtonSurface
import ru.alopetsiyacraft.app.ui.components.SiteHeader
import ru.alopetsiyacraft.app.ui.components.mcBodyBackground
import ru.alopetsiyacraft.app.ui.components.mcSurface
import ru.alopetsiyacraft.app.ui.theme.McColors
import ru.alopetsiyacraft.app.ui.theme.McText

private data class BlockMeta(
    val id: String,
    val label: String,
    val hint: String,
    val height: Dp,
)

private val BLOCKS = listOf(
    BlockMeta("stats", "Статистика", "Часы, смерти, блоки и прочие цифры", 143.39.dp),
    BlockMeta("radar", "Радар", "График по всем категориям", 114.61.dp),
    BlockMeta("top", "Топы", "Места в общем рейтинге сервера", 129.dp),
    BlockMeta("achievements", "Достижения", "Последние или закреплённые", 114.61.dp),
    BlockMeta("season", "Сезон", "Текущий сезон сервера", 114.61.dp),
    BlockMeta("friends", "Друзья", "Принятые друзья", 100.22.dp),
    BlockMeta("photos", "Фото", "Последние скриншоты", 100.22.dp),
    BlockMeta("audio", "Аудио", "Последние треки", 100.22.dp),
)

private val DEFAULT_LAYOUT = listOf(
    ProfileLayoutItemDto("stats", true, "full"),
    ProfileLayoutItemDto("radar", true, "half"),
    ProfileLayoutItemDto("top", true, "half"),
    ProfileLayoutItemDto("achievements", true, "half"),
    ProfileLayoutItemDto("season", true, "half"),
    ProfileLayoutItemDto("friends", true, "half"),
    ProfileLayoutItemDto("photos", true, "half"),
    ProfileLayoutItemDto("audio", true, "half"),
)

@Composable
fun ProfileLayoutScreen(
    vm: LayoutViewModel,
    session: SessionState,
    me: MeDto?,
    onOpenMenu: () -> Unit,
    onNotifications: () -> Unit,
    onHome: () -> Unit,
    onBackSettings: () -> Unit,
) {
    val api = LocalAppContainer.current?.api
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val titleShadow = Shadow(
        color = Color(0x8C000000),
        offset = androidx.compose.ui.geometry.Offset(
            with(density) { 3.dp.toPx() },
            with(density) { 3.dp.toPx() },
        ),
    )
    var blocks by remember { mutableStateOf<List<ProfileLayoutItemDto>>(emptyList()) }
    var saving by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(me?.nickname) {
        if (vm.layout.isEmpty() && !vm.loading) me?.nickname?.let(vm::load)
    }
    LaunchedEffect(vm.layout) {
        if (vm.layout.isNotEmpty()) blocks = vm.layout
    }

    fun move(index: Int, direction: Int) {
        val target = index + direction
        if (target !in blocks.indices) return
        blocks = blocks.toMutableList().also {
            val tmp = it[index]
            it[index] = it[target]
            it[target] = tmp
        }
    }

    fun save() {
        if (saving || blocks.isEmpty()) return
        saving = true
        error = null
        message = null
        scope.launch {
            runCatching { api?.saveProfileLayout(blocks) ?: error("Нет соединения") }
                .onSuccess { message = "Раскладка сохранена" }
                .onFailure { error = it.message ?: "Ошибка сети" }
            saving = false
        }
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
                "← Назад к настройкам",
                style = McText.Body14,
                color = McColors.Green,
                modifier = Modifier.clickable(onClick = onBackSettings),
            )
            Spacer(Modifier.height(24.dp))
            Text(
                "БЛОКИ ПРОФИЛЯ",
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
            Spacer(Modifier.height(8.dp))
            Text(
                "Порядок, ширина и видимость блоков на вкладке «Обзор». Настройка применяется сразу для всех, кто открывает твой профиль.",
                style = McText.Body14,
                color = McColors.TextSecondary,
                modifier = Modifier.height(80.dp),
            )
            Spacer(Modifier.height(24.dp))

            if (error != null || message != null) {
                Text(
                    error ?: message ?: "",
                    style = McText.Body14,
                    color = if (error != null) McColors.Red else McColors.GreenLight,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(2.dp, McColors.Border)
                        .background(if (error != null) Color(0x24D64545) else Color(0x297DBB52))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                )
                Spacer(Modifier.height(12.dp))
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                blocks.forEachIndexed { index, item ->
                    val meta = BLOCKS.firstOrNull { it.id == item.id } ?: return@forEachIndexed
                    LayoutRow(
                        index = index,
                        item = item,
                        meta = meta,
                        first = index == 0,
                        last = index == blocks.lastIndex,
                        onMove = { move(index, it) },
                        onVisibility = { visible -> blocks = blocks.map { if (it.id == item.id) it.copy(visible = visible) else it } },
                        onWidth = { width -> blocks = blocks.map { if (it.id == item.id) it.copy(width = width) else it } },
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                McButton(
                    text = if (saving) "Сохраняем…" else "Сохранить раскладку",
                    onClick = { save() },
                    primary = true,
                    enabled = !saving && blocks.isNotEmpty(),
                    modifier = Modifier.width(193.69.dp).height(32.dp),
                    style = McText.Base.copy(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.SemiBold),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                )
                McButton(
                    text = "Сбросить",
                    onClick = {
                        blocks = DEFAULT_LAYOUT.map { it.copy() }
                        message = null
                        error = null
                    },
                    modifier = Modifier.width(97.77.dp).height(32.dp),
                    style = McText.Base.copy(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.SemiBold),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                "Порядок блоков общий для всех, кто смотрит профиль. Скрытые блоки не показываются никому.",
                style = McText.Body12,
                color = McColors.TextMuted,
                modifier = Modifier.height(48.dp),
            )
        }
    }
}

@Composable
private fun CssWrappedHint(text: String, modifier: Modifier = Modifier) {
    val density = LocalDensity.current
    val measurer = rememberTextMeasurer()
    val style = TextStyle(
        fontFamily = ru.alopetsiyacraft.app.ui.theme.Monocraft,
        fontSize = 9.6.sp,
        lineHeight = 14.4.sp,
    )
    val maxWidthPx = with(density) { 48.34.dp.toPx() }
    val lines = remember(text, style, maxWidthPx) {
        val words = text.split(' ')
        val result = mutableListOf<String>()
        var line = ""
        for (word in words) {
            val candidate = if (line.isEmpty()) word else "$line $word"
            val width = measurer.measure(AnnotatedString(candidate), style).size.width
            if (width <= maxWidthPx) {
                line = candidate
            } else {
                if (line.isNotEmpty()) result += line
                line = word
            }
        }
        if (line.isNotEmpty()) result += line
        result
    }
    Column(modifier) {
        lines.forEach { line ->
            Text(
                line,
                style = McText.Base.copy(fontSize = 9.6.sp, lineHeight = 14.4.sp),
                color = McColors.TextMuted,
                maxLines = 1,
                softWrap = false,
                overflow = androidx.compose.ui.text.style.TextOverflow.Visible,
            )
        }
    }
}

@Composable
private fun LayoutRow(
    index: Int,
    item: ProfileLayoutItemDto,
    meta: BlockMeta,
    first: Boolean,
    last: Boolean,
    onMove: (Int) -> Unit,
    onVisibility: (Boolean) -> Unit,
    onWidth: (String) -> Unit,
) {
    val titleHeight = meta.height - 51.44.dp
    val centerY = 10.dp + titleHeight / 2
    Box(
        Modifier
            .fillMaxWidth()
            .height(meta.height)
            .background(McColors.Card)
            .border(2.dp, McColors.Border),
    ) {
        Text(
            meta.label,
            style = McText.Base.copy(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold),
            color = McColors.Text,
            maxLines = 1,
            softWrap = false,
            overflow = androidx.compose.ui.text.style.TextOverflow.Visible,
            modifier = Modifier
                .offset(x = 42.dp, y = 10.dp)
                .width(180.dp),
        )
        CssWrappedHint(
            text = meta.hint,
            modifier = Modifier
                .offset(x = 42.dp, y = 30.dp)
                .width(48.34.dp)
                .height(titleHeight - 20.dp),
        )
        Box(
            Modifier.offset(x = 14.dp, y = centerY - 7.195.dp).width(20.dp).height(14.39.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                (index + 1).toString(),
                style = McText.Base.copy(fontSize = 10.sp, lineHeight = 12.sp),
                color = McColors.TextMuted,
            )
        }
        WidthSelect(
            value = item.width,
            onSelect = onWidth,
            width = 164.38.dp,
            modifier = Modifier.offset(x = 98.34.dp, y = centerY - 18.dp),
        )
        Row(
            Modifier
                .offset(x = 270.72.dp, y = centerY - 8.155.dp)
                .width(58.28.dp)
                .height(16.31.dp)
                .clickable { onVisibility(!item.visible) },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                Modifier
                    .size(16.dp)
                    .background(if (item.visible) McColors.Green else McColors.Bg)
                    .border(1.dp, McColors.Border),
                contentAlignment = Alignment.Center,
            ) {
                if (item.visible) Text("✓", style = McText.Base.copy(fontSize = 10.sp), color = Color.White)
            }
            Text(
                "Виден",
                style = McText.Base.copy(fontSize = 10.88.sp, lineHeight = 16.sp),
                color = McColors.TextSecondary,
                maxLines = 1,
            )
        }
        Row(
            Modifier
                .offset(x = 14.dp, y = 10.dp + titleHeight + 8.dp)
                .width(59.13.dp)
                .height(23.44.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            McButton(
                text = "↑",
                onClick = { onMove(-1) },
                enabled = !first,
                modifier = Modifier.width(27.56.dp).height(23.44.dp),
                style = McText.Base.copy(fontSize = 10.4.sp, lineHeight = 11.44.sp),
                contentPadding = PaddingValues(0.dp),
            )
            McButton(
                text = "↓",
                onClick = { onMove(1) },
                enabled = !last,
                modifier = Modifier.width(27.56.dp).height(23.44.dp),
                style = McText.Base.copy(fontSize = 10.4.sp, lineHeight = 11.44.sp),
                contentPadding = PaddingValues(0.dp),
            )
        }
        if (!item.visible) {
            Box(Modifier.matchParentSize().background(Color(0x33000000)))
        }
    }
}
