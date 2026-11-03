package ru.alopetsiyacraft.app.ui.stats

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.launch
import ru.alopetsiyacraft.app.R
import ru.alopetsiyacraft.app.core.net.AchievementDto
import ru.alopetsiyacraft.app.core.net.MeDto
import ru.alopetsiyacraft.app.core.net.MobileStatCategoryDto
import ru.alopetsiyacraft.app.core.net.MobileStatsDto
import ru.alopetsiyacraft.app.core.net.MobileStatsRowDto
import ru.alopetsiyacraft.app.core.net.SessionState
import ru.alopetsiyacraft.app.ui.LocalAppContainer
import ru.alopetsiyacraft.app.ui.components.McButton
import ru.alopetsiyacraft.app.ui.components.McPanel
import ru.alopetsiyacraft.app.ui.components.McPanelHead
import ru.alopetsiyacraft.app.ui.components.PlayerHead
import ru.alopetsiyacraft.app.ui.components.SiteHeader
import ru.alopetsiyacraft.app.ui.components.mcBodyBackground
import ru.alopetsiyacraft.app.ui.components.mcInset
import ru.alopetsiyacraft.app.ui.profile.iconUrl
import ru.alopetsiyacraft.app.ui.theme.McColors
import ru.alopetsiyacraft.app.ui.theme.McText
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private const val TABLE_WIDTH_DP = 900f
private const val VIEWPORT_WIDTH_DP = 339f
private const val SCROLLBAR_WIDTH_DP = 12f
private const val RANK_WIDTH_DP = 40f
private const val PLAYER_STICKY_THRESHOLD_DP = 40f
private const val HEADER_HEIGHT_DP = 30.92f
private const val ROW_HEIGHT_DP = 38f
private const val TABLE_HEIGHT_DP = 449.92f
private const val SCROLL_HEIGHT_DP = 461.92f

private val RU = Locale("ru", "RU")
private val RU_INT = NumberFormat.getIntegerInstance(RU)

private data class StatsWidths(val player: Dp, val categories: List<Dp>)

private val LOGGED_WIDTHS = StatsWidths(
    player = 209.48.dp,
    categories = listOf(
        78.28.dp, 61.56.dp, 78.28.dp, 69.92.dp, 74.3.dp,
        69.92.dp, 69.92.dp, 78.28.dp, 70.05.dp,
    ),
)

private val GUEST_WIDTHS = StatsWidths(
    player = 176.88.dp,
    categories = listOf(
        82.22.dp, 64.66.dp, 82.22.dp, 73.44.dp, 78.03.dp,
        73.44.dp, 73.44.dp, 82.22.dp, 73.47.dp,
    ),
)

private val HEADER_LABELS = mapOf(
    "deaths" to "СМЕРТЕЙ",
    "mob_kills" to "МОБОВ",
    "player_kills" to "ИГРОКОВ",
    "blocks_mined" to "БЛОКОВ",
    "walk_one_cm" to "ПЕШКОМ",
    "damage_dealt" to "УРОН +",
    "damage_taken" to "УРОН −",
    "jumps" to "ПРЫЖКОВ",
    "play_time" to "В ИГРЕ",
)

private val RADAR_LABELS = mapOf(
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

@Composable
fun StatsScreen(
    vm: StatsViewModel,
    session: SessionState,
    me: MeDto?,
    onOpenMenu: () -> Unit,
    onNotifications: () -> Unit,
    onHome: () -> Unit,
    onLogin: () -> Unit,
    onOpenProfile: (String) -> Unit,
) {
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val pageScroll = rememberScrollState()
    val density = LocalDensity.current
    val titleShadow = Shadow(
        color = Color(0x8C000000),
        offset = Offset(with(density) { 3.dp.toPx() }, with(density) { 3.dp.toPx() }),
    )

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
            onLogin = onLogin,
            onNotifications = onNotifications,
            onLogoClick = onHome,
        )
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(pageScroll)
                .padding(horizontal = 16.dp)
                .padding(top = 32.dp, bottom = 32.dp + navBottom),
        ) {
            Box(Modifier.height(28.5.dp)) {
                Text(
                    "СТАТИСТИКА",
                    style = McText.Base.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 30.sp,
                        lineHeight = 28.5.sp,
                        letterSpacing = 1.2.sp,
                        shadow = titleShadow,
                    ),
                    color = McColors.Text,
                    maxLines = 1,
                )
            }
            Spacer(Modifier.height(20.dp))

            val stats = vm.stats
            when {
                stats == null && vm.loading -> Box(
                    Modifier.fillMaxWidth().mcInset().padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("Загрузка…", style = McText.Body14, color = McColors.TextMuted)
                }
                stats == null && vm.error != null -> Box(
                    Modifier.fillMaxWidth().mcInset().padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(vm.error ?: "Не удалось загрузить статистику", style = McText.Body14, color = McColors.Red)
                        Spacer(Modifier.height(12.dp))
                        McButton(text = "Повторить", onClick = { vm.load(vm.sort) })
                    }
                }
                stats != null && stats.rows.isEmpty() -> Box(
                    Modifier.fillMaxWidth().mcInset().padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "Пока нет данных — статистика появится, когда сервер начнёт присылать её на сайт.",
                        style = McText.Body14,
                        color = McColors.TextMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
                stats != null -> {
                    StatsTable(
                        stats = stats,
                        onSort = { key -> vm.load(key) },
                        onOpenProfile = onOpenProfile,
                    )
                    val compareA = defaultCompareA(stats)
                    val compareB = defaultCompareB(stats, compareA?.nickname)
                    if (compareA != null && compareB != null) {
                        Spacer(Modifier.height(20.dp))
                        StatsCompare(
                            stats = stats,
                            initialA = compareA.nickname,
                            initialB = compareB.nickname,
                        )
                    }
                    if (vm.achievements.isNotEmpty()) {
                        Spacer(Modifier.height(20.dp))
                        StatsAchievements(vm.achievements.take(8), onOpenProfile)
                    }
                    vm.error?.let {
                        Spacer(Modifier.height(12.dp))
                        Text(it, style = McText.Body12, color = McColors.Red)
                    }
                }
            }
        }
    }
}

private fun defaultCompareA(stats: MobileStatsDto): MobileStatsRowDto? {
    val viewer = stats.viewer
    if (viewer != null) {
        stats.rows.firstOrNull { it.nickname.equals(viewer, ignoreCase = true) }?.let { return it }
    }
    return stats.rows.firstOrNull()
}

private fun defaultCompareB(stats: MobileStatsDto, aNick: String?): MobileStatsRowDto? {
    return stats.rows.firstOrNull {
        aNick == null || !it.nickname.equals(aNick, ignoreCase = true)
    }
}

/* ------------------------------------------------------------------ */
/* Table                                                               */
/* ------------------------------------------------------------------ */

@Composable
private fun StatsTable(
    stats: MobileStatsDto,
    onSort: (String) -> Unit,
    onOpenProfile: (String) -> Unit,
) {
    val widths = if (stats.viewer != null) LOGGED_WIDTHS else GUEST_WIDTHS
    val scroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val categories = stats.categories.take(9)
    LaunchedEffect(stats.sort) { scroll.scrollTo(0) }

    McPanel(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth()) {
            McPanelHead(title = "Рейтинг игроков")
            Column(Modifier.fillMaxWidth().height(SCROLL_HEIGHT_DP.dp)) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(TABLE_HEIGHT_DP.dp)
                        .clipToBounds(),
                ) {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .horizontalScroll(scroll),
                    ) {
                        Column(Modifier.width(TABLE_WIDTH_DP.dp)) {
                            StatsHeaderRow(
                                widths = widths,
                                categories = categories,
                                activeSort = stats.sort,
                                onSort = onSort,
                            )
                            stats.rows.forEachIndexed { index, row ->
                                StatsBodyRow(
                                    rank = index + 1,
                                    row = row,
                                    widths = widths,
                                    categories = categories,
                                    activeSort = stats.sort,
                                    viewer = stats.viewer,
                                )
                            }
                            Spacer(Modifier.height(1.dp))
                        }
                    }

                    val scrollDp = with(density) { scroll.value.toDp() }
                    val stickyX = if (scrollDp < PLAYER_STICKY_THRESHOLD_DP.dp) {
                        PLAYER_STICKY_THRESHOLD_DP.dp - scrollDp
                    } else {
                        0.dp
                    }
                    Column(
                        Modifier
                            .offset(x = stickyX)
                            .width(widths.player)
                            .height(TABLE_HEIGHT_DP.dp)
                            .pointerInput(scroll) {
                                detectHorizontalDragGestures { change, dragAmount ->
                                    change.consume()
                                    scope.launch { scroll.scrollBy(-dragAmount) }
                                }
                            },
                    ) {
                        PlayerHeaderCell(widths.player)
                        stats.rows.forEachIndexed { index, row ->
                            PlayerCell(
                                row = row,
                                width = widths.player,
                                viewer = stats.viewer,
                                onOpenProfile = onOpenProfile,
                            )
                        }
                        Spacer(Modifier.height(1.dp))
                    }
                }
                StatsScrollbar(scroll)
            }
        }
    }
}

@Composable
private fun StatsHeaderRow(
    widths: StatsWidths,
    categories: List<MobileStatCategoryDto>,
    activeSort: String,
    onSort: (String) -> Unit,
) {
    Row(
        Modifier
            .width(TABLE_WIDTH_DP.dp)
            .height(HEADER_HEIGHT_DP.dp)
            .background(McColors.CardAlt)
            .drawBehind {
                drawRect(McColors.Border, topLeft = Offset(0f, size.height - 2.dp.toPx()), size = Size(size.width, 2.dp.toPx()))
            },
    ) {
        Box(Modifier.width(RANK_WIDTH_DP.dp).fillMaxHeight(), contentAlignment = Alignment.Center) {
            Text(
                "#",
                style = McText.Base.copy(fontSize = 9.28.sp, lineHeight = 13.92.sp, letterSpacing = 0.7424.sp, fontWeight = FontWeight.Bold),
                color = McColors.TextMuted,
            )
        }
        Spacer(Modifier.width(widths.player))
        categories.forEachIndexed { index, category ->
            val active = category.key == activeSort
            Box(
                Modifier
                    .width(widths.categories.getOrElse(index) { 70.dp })
                    .fillMaxHeight()
                    .background(if (active) McColors.Green else Color.Transparent)
                    .clickable { onSort(category.key) }
                    .padding(horizontal = 4.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    HEADER_LABELS[category.key] ?: category.label.uppercase(Locale.ROOT),
                    style = McText.Base.copy(
                        fontSize = 9.28.sp,
                        lineHeight = 13.92.sp,
                        letterSpacing = 0.5568.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = if (active) McColors.GreenInk else McColors.TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Clip,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun StatsBodyRow(
    rank: Int,
    row: MobileStatsRowDto,
    widths: StatsWidths,
    categories: List<MobileStatCategoryDto>,
    activeSort: String,
    viewer: String?,
) {
    Row(
        Modifier
            .width(TABLE_WIDTH_DP.dp)
            .height(ROW_HEIGHT_DP.dp)
            .drawBehind {
                drawRect(
                    Color(0x66000000),
                    topLeft = Offset(0f, size.height - 2.dp.toPx()),
                    size = Size(size.width, 2.dp.toPx()),
                )
            },
    ) {
        Box(Modifier.width(RANK_WIDTH_DP.dp).fillMaxHeight(), contentAlignment = Alignment.Center) {
            Text(
                rank.toString(),
                style = McText.Base.copy(fontSize = 12.sp, lineHeight = 16.sp),
                color = when (rank) {
                    1 -> McColors.Gold
                    2 -> Color(0xFFC9C9C9)
                    3 -> Color(0xFFC98B4B)
                    else -> McColors.TextMuted
                },
                fontWeight = if (rank <= 3) FontWeight.Bold else FontWeight.Normal,
            )
        }
        Spacer(Modifier.width(widths.player))
        categories.forEachIndexed { index, category ->
            val active = category.key == activeSort
            Box(
                Modifier
                    .width(widths.categories.getOrElse(index) { 70.dp })
                    .fillMaxHeight()
                    .background(if (active) Color(0x1F7DBB52) else Color.Transparent),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    formatValue(category, row.values[category.key] ?: 0),
                    style = McText.Base.copy(
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                    ),
                    color = if (active) McColors.Text else McColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Clip,
                )
            }
        }
    }
}

@Composable
private fun PlayerHeaderCell(width: Dp) {
    Box(
        Modifier
            .width(width)
            .height(HEADER_HEIGHT_DP.dp)
            .background(McColors.CardAlt)
            .drawBehind {
                drawRect(McColors.Border, topLeft = Offset(0f, size.height - 2.dp.toPx()), size = Size(size.width, 2.dp.toPx()))
            }
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            "ИГРОК",
            style = McText.Base.copy(fontSize = 9.28.sp, lineHeight = 13.92.sp, letterSpacing = 0.7424.sp, fontWeight = FontWeight.Bold),
            color = McColors.TextMuted,
        )
    }
}

@Composable
private fun PlayerCell(
    row: MobileStatsRowDto,
    width: Dp,
    viewer: String?,
    onOpenProfile: (String) -> Unit,
) {
    val isViewer = viewer != null && row.nickname.equals(viewer, ignoreCase = true)
    Row(
        Modifier
            .width(width)
            .height(ROW_HEIGHT_DP.dp)
            .background(McColors.Card)
            .drawBehind {
                drawRect(
                    Color(0x66000000),
                    topLeft = Offset(0f, size.height - 2.dp.toPx()),
                    size = Size(size.width, 2.dp.toPx()),
                )
            }
            .clickable { onOpenProfile(row.nickname) }
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        PlayerHead(row.skinUrl, row.nickname, 24.dp)
        Text(
            row.nickname,
            style = McText.Base.copy(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.SemiBold),
            color = McColors.Text,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.widthIn(max = 150.dp),
        )
        if (isViewer) {
            ViewerChip()
        }
    }
}

@Composable
private fun ViewerChip() {
    Box(
        Modifier
            .height(21.97.dp)
            .background(McColors.Bubble)
            .border(2.dp, McColors.Border)
            .padding(horizontal = 8.dp, vertical = 2.4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            "ТЫ",
            style = McText.Base.copy(fontSize = 8.8.sp, lineHeight = 13.2.sp),
            color = McColors.GreenLight,
            maxLines = 1,
        )
    }
}

@Composable
private fun StatsScrollbar(scroll: ScrollState) {
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val thumbWidth = (VIEWPORT_WIDTH_DP * VIEWPORT_WIDTH_DP / TABLE_WIDTH_DP).dp
    val trackRange = VIEWPORT_WIDTH_DP.dp - thumbWidth
    val fraction = if (scroll.maxValue > 0) scroll.value.toFloat() / scroll.maxValue else 0f
    Box(
        Modifier
            .fillMaxWidth()
            .height(SCROLLBAR_WIDTH_DP.dp)
            .background(McColors.BgAlt)
            .drawBehind {
                drawRect(McColors.Border, size = Size(size.width, 2.dp.toPx()))
            },
    ) {
        Box(
            Modifier
                .offset(x = trackRange * fraction)
                .width(thumbWidth)
                .fillMaxHeight()
                .background(McColors.Stone)
                .border(2.dp, McColors.Border)
                .pointerInput(scroll.maxValue) {
                    detectHorizontalDragGestures { change, dragAmount ->
                        change.consume()
                        val rangePx = with(density) { trackRange.toPx() }.coerceAtLeast(1f)
                        val max = scroll.maxValue.coerceAtLeast(1)
                        scope.launch { scroll.scrollBy(dragAmount * max / rangePx) }
                    }
                },
        )
    }
}

/* ------------------------------------------------------------------ */
/* Comparison                                                          */
/* ------------------------------------------------------------------ */

@Composable
private fun StatsCompare(
    stats: MobileStatsDto,
    initialA: String,
    initialB: String,
) {
    var pendingA by remember(initialA) { mutableStateOf(initialA) }
    var pendingB by remember(initialB) { mutableStateOf(initialB) }
    var appliedA by remember(initialA) { mutableStateOf(initialA) }
    var appliedB by remember(initialB) { mutableStateOf(initialB) }

    val rows = stats.rows
    val a = rows.firstOrNull { it.nickname == appliedA } ?: rows.firstOrNull()
    val b = rows.firstOrNull { it.nickname == appliedB && it.nickname != a?.nickname }
        ?: rows.firstOrNull { it.nickname != a?.nickname }
    if (a == null || b == null) return

    McPanel(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth()) {
            McPanelHead(title = "Сравнение игроков")
            Column(
                Modifier
                    .fillMaxWidth()
                    .height(79.92.dp)
                    .drawBehind {
                        drawRect(
                            Color(0x66000000),
                            topLeft = Offset(0f, size.height - 2.dp.toPx()),
                            size = Size(size.width, 2.dp.toPx()),
                        )
                    }
                    .padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 14.dp),
            ) {
                Row(
                    Modifier.fillMaxWidth().height(53.92.dp),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CompareSelect(
                        label = "ИГРОК A",
                        value = pendingA,
                        options = rows.map { it.nickname },
                        width = 88.61.dp,
                        onSelect = { pendingA = it },
                    )
                    Text(
                        "vs",
                        style = McText.Base.copy(fontSize = 12.sp, lineHeight = 20.sp),
                        color = McColors.TextMuted,
                        modifier = Modifier.width(16.dp).padding(bottom = 6.dp),
                        textAlign = TextAlign.Center,
                    )
                    CompareSelect(
                        label = "ИГРОК B",
                        value = pendingB,
                        options = rows.map { it.nickname },
                        width = 88.63.dp,
                        onSelect = { pendingB = it },
                    )
                    McButton(
                        text = "Сравнить",
                        onClick = {
                            appliedA = pendingA
                            appliedB = if (pendingB == pendingA) {
                                rows.firstOrNull { it.nickname != pendingA }?.nickname ?: pendingB
                            } else {
                                pendingB
                            }
                        },
                        primary = true,
                        modifier = Modifier.width(97.77.dp).height(32.dp),
                        style = McText.Base.copy(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.SemiBold),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                    )
                }
            }
            CompareGrid(stats = stats, a = a, b = b)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CompareSelect(
    label: String,
    value: String,
    options: List<String>,
    width: Dp,
    onSelect: (String) -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    Column(Modifier.width(width)) {
        Text(
            label,
            style = McText.Base.copy(fontSize = 9.28.sp, lineHeight = 13.92.sp, letterSpacing = 1.11.sp),
            color = McColors.TextMuted,
            maxLines = 1,
        )
        Spacer(Modifier.height(4.dp))
        Box {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(36.dp)
                    .mcInset()
                    .clickable { open = true }
                    .padding(horizontal = 11.2.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    value,
                    style = McText.Base.copy(fontSize = 16.sp, lineHeight = 20.sp),
                    color = McColors.Text,
                    maxLines = 1,
                    overflow = TextOverflow.Clip,
                    modifier = Modifier.padding(end = 12.dp),
                )
                Icon(
                    painterResource(R.drawable.ic_chevron_down),
                    contentDescription = null,
                    tint = McColors.Text,
                    modifier = Modifier.size(12.dp).align(Alignment.CenterEnd),
                )
            }
            DropdownMenu(
                expanded = open,
                onDismissRequest = { open = false },
                containerColor = McColors.Card,
                border = androidx.compose.foundation.BorderStroke(2.dp, McColors.Border),
            ) {
                options.forEach { option ->
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .clickable {
                                onSelect(option)
                                open = false
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                    ) {
                        Text(option, style = McText.Body14, color = McColors.Text)
                    }
                }
            }
        }
    }
}

@Composable
private fun CompareGrid(stats: MobileStatsDto, a: MobileStatsRowDto, b: MobileStatsRowDto) {
    Column(
        Modifier
            .fillMaxWidth()
            .height(984.16.dp)
            .padding(16.dp),
    ) {
        CompareLegend(a, b)
        Spacer(Modifier.height(8.dp))
        StatsRadar(
            categories = stats.categories.take(9),
            a = a,
            b = b,
            modifier = Modifier.fillMaxWidth().height(286.53.dp),
        )
        Spacer(Modifier.height(20.dp))
        StatsCompareRows(
            categories = stats.categories.take(9),
            a = a,
            b = b,
            modifier = Modifier.fillMaxWidth().height(617.63.dp),
        )
    }
}

@Composable
private fun CompareLegend(a: MobileStatsRowDto, b: MobileStatsRowDto) {
    Row(
        Modifier.fillMaxWidth().height(20.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LegendEntry(a, McColors.GreenLight)
        Spacer(Modifier.width(12.dp))
        LegendEntry(b, McColors.Gold)
    }
}

@Composable
private fun LegendEntry(row: MobileStatsRowDto, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(Modifier.size(10.dp).background(color).border(1.dp, McColors.Border))
        PlayerHead(row.skinUrl, row.nickname, 20.dp)
        Text(
            row.nickname,
            style = McText.Base.copy(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.SemiBold),
            color = McColors.Text,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.widthIn(max = 105.dp),
        )
    }
}

@Composable
private fun StatsRadar(
    categories: List<MobileStatCategoryDto>,
    a: MobileStatsRowDto,
    b: MobileStatsRowDto,
    modifier: Modifier = Modifier,
) {
    val textMeasurer = rememberTextMeasurer()
    val labelStyle = TextStyle(
        fontFamily = ru.alopetsiyacraft.app.ui.theme.Monocraft,
        fontSize = 9.sp,
        lineHeight = 12.sp,
        color = McColors.TextSecondary,
    )
    val valuesA = remember(a.values, categories) {
        categories.map { it.key to (a.values[it.key] ?: 0L) }
    }
    val valuesB = remember(b.values, categories) {
        categories.map { it.key to (b.values[it.key] ?: 0L) }
    }
    val labels = remember(categories, labelStyle) {
        categories.map { textMeasurer.measure(AnnotatedString(RADAR_LABELS[it.key] ?: it.label), labelStyle) }
    }
    Canvas(modifier) {
        val scale = size.width / 360f
        val cx = 180f * scale
        val cy = 168f * scale
        val radius = 116f * scale
        fun point(index: Int, ratio: Float): Offset {
            val angle = -Math.PI.toFloat() / 2f + index * 2f * Math.PI.toFloat() / categories.size
            return Offset(
                cx + cos(angle) * radius * ratio,
                cy + sin(angle) * radius * ratio,
            )
        }
        for (ring in listOf(0.25f, 0.5f, 0.75f, 1f)) {
            val path = Path()
            categories.indices.forEach { index ->
                val p = point(index, ring)
                if (index == 0) path.moveTo(p.x, p.y) else path.lineTo(p.x, p.y)
            }
            path.close()
            drawPath(path, Color(0x2EFFFFFF), style = Stroke(1.dp.toPx()))
        }
        categories.indices.forEach { index ->
            drawLine(Color(0x24FFFFFF), Offset(cx, cy), point(index, 1f), strokeWidth = 1.dp.toPx())
        }
        fun polygon(values: List<Pair<String, Long>>): Path {
            val maxByKey = categories.associate { cat ->
                cat.key to maxOf(
                    1L,
                    a.values[cat.key] ?: 0L,
                    b.values[cat.key] ?: 0L,
                )
            }
            val path = Path()
            values.forEachIndexed { index, (key, value) ->
                val ratio = (value.toFloat() / maxByKey.getOrElse(key) { 1L }).coerceIn(0f, 1f)
                val p = point(index, ratio)
                if (index == 0) path.moveTo(p.x, p.y) else path.lineTo(p.x, p.y)
            }
            path.close()
            return path
        }
        drawPath(polygon(valuesA), Color(0x387DBB52))
        drawPath(polygon(valuesA), McColors.GreenLight, style = Stroke(2.dp.toPx()))
        drawPath(polygon(valuesB), Color(0x2EF2C94C))
        drawPath(polygon(valuesB), McColors.Gold, style = Stroke(2.dp.toPx()))

        categories.indices.forEach { index ->
            val angle = -Math.PI.toFloat() / 2f + index * 2f * Math.PI.toFloat() / categories.size
            val x = cx + cos(angle) * (radius + 20f * scale)
            val y = cy + sin(angle) * (radius + 20f * scale)
            val layout = labels[index]
            val centered = abs(x - cx) < 12f * scale
            val left = when {
                centered -> x - layout.size.width / 2f
                x > cx -> x
                else -> x - layout.size.width
            }
            drawText(layout, topLeft = Offset(left, y - layout.size.height / 2f))
        }
    }
}

@Composable
private fun StatsCompareRows(
    categories: List<MobileStatCategoryDto>,
    a: MobileStatsRowDto,
    b: MobileStatsRowDto,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        categories.forEachIndexed { index, category ->
            val aValue = a.values[category.key] ?: 0L
            val bValue = b.values[category.key] ?: 0L
            val last = index == categories.lastIndex
            CompareStatRow(
                category = category,
                aValue = aValue,
                bValue = bValue,
                last = last,
            )
        }
    }
}

@Composable
private fun CompareStatRow(
    category: MobileStatCategoryDto,
    aValue: Long,
    bValue: Long,
    last: Boolean,
) {
    val max = maxOf(1L, aValue, bValue)
    val rowHeight = if (last) 52.63.dp else 62.63.dp
    Column(
        Modifier
            .fillMaxWidth()
            .height(rowHeight)
            .drawBehind {
                if (!last) {
                    drawRect(
                        Color(0x4D000000),
                        topLeft = Offset(0f, size.height - 2.dp.toPx()),
                        size = Size(size.width, 2.dp.toPx()),
                    )
                }
            }
            .padding(bottom = if (last) 0.dp else 8.dp),
    ) {
        Row(Modifier.fillMaxWidth().height(14.88.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                category.label.uppercase(Locale.ROOT),
                style = McText.Base.copy(fontSize = 9.92.sp, lineHeight = 14.88.sp, letterSpacing = 0.7936.sp),
                color = McColors.TextMuted,
                maxLines = 1,
                modifier = Modifier.weight(1f),
            )
            Text(
                "Δ ${formatValue(category, abs(aValue - bValue))}",
                style = McText.Base.copy(fontSize = 9.28.sp, lineHeight = 13.92.sp),
                color = McColors.TextMuted,
                maxLines = 1,
            )
        }
        Spacer(Modifier.height(4.dp))
        CompareBar(category, aValue, max, McColors.GreenLight)
        Spacer(Modifier.height(4.dp))
        CompareBar(category, bValue, max, McColors.Gold)
    }
}

@Composable
private fun CompareBar(category: MobileStatCategoryDto, value: Long, max: Long, color: Color) {
    Row(Modifier.fillMaxWidth().height(10.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .weight(1f)
                .height(10.dp)
                .background(McColors.Bg)
                .border(1.dp, McColors.Border),
        ) {
            Box(
                Modifier
                    .fillMaxHeight()
                    .fillMaxWidth((value.toFloat() / max).coerceIn(0.01f, 1f))
                    .background(color),
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(
            formatValue(category, value),
            style = McText.Base.copy(fontSize = 9.92.sp, lineHeight = 13.92.sp),
            color = McColors.TextSecondary,
            textAlign = TextAlign.End,
            maxLines = 1,
            modifier = Modifier.width(64.dp),
        )
    }
}

/* ------------------------------------------------------------------ */
/* Achievements                                                        */
/* ------------------------------------------------------------------ */

@Composable
private fun StatsAchievements(items: List<AchievementDto>, onOpenProfile: (String) -> Unit) {
    McPanel(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth()) {
            McPanelHead(title = "Последние достижения")
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(Color(0x66000000)),
                verticalArrangement = Arrangement.spacedBy(1.dp),
            ) {
                items.forEach { achievement ->
                    StatsAchievementRow(achievement, onOpenProfile)
                }
            }
        }
    }
}

@Composable
private fun StatsAchievementRow(achievement: AchievementDto, onOpenProfile: (String) -> Unit) {
    val app = LocalAppContainer.current
    val iconUrl = achievement.iconUrl()
    var iconFailed by remember(iconUrl) { mutableStateOf(false) }
    Row(
        Modifier
            .fillMaxWidth()
            .height(73.92.dp)
            .background(McColors.Card)
            .padding(10.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        PlayerHead(achievement.skinUrl, achievement.nickname, 30.dp)
        Column(Modifier.weight(1f)) {
            Text(
                achievement.title,
                style = McText.Base.copy(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.SemiBold),
                color = McColors.Text,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                achievement.nickname,
                style = McText.Base.copy(fontSize = 9.6.sp, lineHeight = 14.4.sp),
                color = McColors.GreenLight,
                maxLines = 1,
                modifier = Modifier.clickable { onOpenProfile(achievement.nickname) },
            )
            if (!achievement.description.isNullOrBlank()) {
                Text(
                    achievement.description!!,
                    style = McText.Base.copy(fontSize = 9.28.sp, lineHeight = 13.92.sp),
                    color = McColors.TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Box(
            Modifier
                .size(32.dp)
                .background(McColors.Bg)
                .border(2.dp, McColors.Border),
            contentAlignment = Alignment.Center,
        ) {
            if (iconUrl != null && !iconFailed) {
                AsyncImage(
                    model = app?.resolveUrl(iconUrl),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(20.dp),
                    onError = { iconFailed = true },
                )
            } else {
                Text("★", style = McText.Base.copy(fontSize = 14.sp), color = McColors.GreenLight)
            }
        }
    }
}

/* ------------------------------------------------------------------ */
/* Formatting                                                          */
/* ------------------------------------------------------------------ */

private fun formatValue(category: MobileStatCategoryDto, value: Long): String = when (category.format) {
    "playtime" -> formatPlaytime(value)
    "distance" -> formatDistance(value)
    else -> RU_INT.format(value)
}

private fun formatDistance(cm: Long): String {
    if (cm >= 100_000L) {
        val km = cm / 100_000.0
        val text = if (km >= 100) {
            km.roundToInt().toString()
        } else {
            String.format(Locale.US, "%.1f", km)
        }
        return "$text км"
    }
    return "${RU_INT.format(cm / 100)} м"
}

private fun formatPlaytime(ticks: Long): String {
    val hours = ticks / 72_000.0
    if (!hours.isFinite() || hours <= 0.0) return "0 ч"
    val rounded = if (hours >= 100) {
        hours.roundToInt().toDouble()
    } else {
        (hours * 10).roundToInt() / 10.0
    }
    if (rounded <= 0.0) return "0 ч"
    val text = if (rounded % 1.0 == 0.0) {
        rounded.toInt().toString()
    } else {
        String.format(RU, "%.1f", rounded)
    }
    return "$text ч"
}
