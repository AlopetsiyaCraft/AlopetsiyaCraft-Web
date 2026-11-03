package ru.alopetsiyacraft.app.ui.inventory

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.activity.compose.BackHandler
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import ru.alopetsiyacraft.app.core.net.MeDto
import ru.alopetsiyacraft.app.core.net.MobileInventoryContainersDto
import ru.alopetsiyacraft.app.core.net.MobileInventoryDto
import ru.alopetsiyacraft.app.core.net.MobileInventoryEnchantmentDto
import ru.alopetsiyacraft.app.core.net.MobileInventoryItemDto
import ru.alopetsiyacraft.app.core.net.SessionState
import ru.alopetsiyacraft.app.ui.LocalAppContainer
import ru.alopetsiyacraft.app.ui.components.McErrorState
import ru.alopetsiyacraft.app.ui.components.McLoadingState
import ru.alopetsiyacraft.app.ui.components.McPanel
import ru.alopetsiyacraft.app.ui.components.SiteHeader
import ru.alopetsiyacraft.app.ui.components.mcBodyBackground
import ru.alopetsiyacraft.app.ui.components.mcInset
import ru.alopetsiyacraft.app.ui.theme.McColors
import ru.alopetsiyacraft.app.ui.theme.McText
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.round

private val SNAPSHOT_TIME = DateTimeFormatter.ofPattern("dd.MM.yyyy, HH:mm")

/**
 * `/inventory` at 375 dp.
 *
 * Empty own inventory is the captured reference (`specs/inventory/site.png`):
 * title + owner, then a 343 dp transparent panel with a 2 dp black border,
 * 32 dp padding and three 40 px emoji. The populated branch is rebuilt from
 * `src/app/inventory/page.tsx` + `InventoryGrid.tsx` because the demo account
 * has no snapshot (spec §6).
 */
@Composable
fun InventoryScreen(
    vm: InventoryViewModel,
    session: SessionState,
    me: MeDto?,
    onOpenMenu: () -> Unit,
    onNotifications: () -> Unit,
    onHome: () -> Unit,
) {
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val density = LocalDensity.current
    val titleShadow = Shadow(
        color = Color(0x8C000000),
        offset = Offset(with(density) { 3.dp.toPx() }, with(density) { 3.dp.toPx() }),
    )
    var selectedItem by remember { mutableStateOf<MobileInventoryItemDto?>(null) }

    BackHandler(enabled = selectedItem != null) { selectedItem = null }

    LaunchedEffect(session.isLoggedIn) {
        if (session.isLoggedIn) vm.load()
    }

    Box(Modifier.fillMaxSize().mcBodyBackground()) {
        Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.statusBars)) {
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
                    .padding(top = 32.dp, bottom = 32.dp + navBottom),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                val data = vm.data
                val owner = data?.nickname?.takeIf { it.isNotBlank() }
                    ?: me?.nickname?.takeIf { it.isNotBlank() }
                    ?: session.user?.name.orEmpty()
                val ownerLine = if (data?.hasSnapshot == true && data.updatedAt != null) {
                    "$owner · снимок от ${formatSnapshotTime(data.updatedAt)}"
                } else {
                    owner
                }

                InventoryTitle(ownerLine, titleShadow)

                when {
                    data == null -> {
                        if (vm.error != null) {
                            McErrorState(
                                text = vm.error ?: "Не удалось загрузить инвентарь",
                                onRetry = { vm.load(force = true) },
                                minHeight = 160.dp,
                            )
                        } else {
                            McLoadingState(minHeight = 160.dp)
                        }
                    }
                    !data.hasSnapshot -> EmptyInventoryPanel()
                    else -> {
                        VitalsRow(data)
                        InventoryGridBody(
                            containers = data.containers,
                            onItemClick = { selectedItem = it },
                        )
                        SnapshotNote(data.updatedAt)
                    }
                }
            }
        }

        selectedItem?.let { item ->
            ItemDetailsOverlay(item = item, onDismiss = { selectedItem = null })
        }
    }
}

@Composable
private fun InventoryTitle(owner: String, shadow: Shadow) {
    Column(Modifier.fillMaxWidth()) {
        Text(
            text = "ИНВЕНТАРЬ",
            style = McText.Base.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 30.sp,
                lineHeight = 28.5.sp,
                letterSpacing = 1.2.sp,
                shadow = shadow,
            ),
            color = McColors.Text,
            maxLines = 1,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = owner,
            style = McText.Body14,
            color = McColors.TextSecondary,
        )
    }
}

/**
 * The empty state is intentionally not `mc-panel`: the captured page uses a
 * transparent box with only a 2 dp black border (`site.png`, `metrics.json`).
 */
@Composable
private fun EmptyInventoryPanel() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(2.dp, McColors.Border)
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            modifier = Modifier.alpha(0.7f),
            horizontalArrangement = Arrangement.spacedBy(24.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // 40 px emoji, line box 57.14 px — exact source `text-[40px]`.
            listOf("🎒", "🗡️", "🛡️").forEach { icon ->
                Text(
                    text = icon,
                    style = McText.Base.copy(fontSize = 40.sp, lineHeight = 57.14.sp),
                )
            }
        }
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = "Инвентарь ещё не сохранялся.",
                style = McText.Body14,
                color = McColors.TextMuted,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "Зайдите на сервер и выйдите из игры — мод AlopetsiyaInventory снимет инвентарь и пришлёт сюда (кнопка «Инвентарь» в профиле).",
                style = McText.Body14,
                color = McColors.TextMuted,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
@OptIn(ExperimentalLayoutApi::class)
private fun VitalsRow(data: MobileInventoryDto) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Vital("❤️", "${data.health ?: "?"} / ${data.healthMax ?: "?"}", McColors.Red)
        Vital("🍖", "${data.food ?: "?"} / 20", Color(0xFFFACC15))
        Vital("✨", "Уровень ${data.xpLevel ?: "?"}", Color(0xFFA78BFA))
        data.saturation?.let { saturation ->
            Vital("💧", "Насыщение ${formatSaturation(saturation)}", Color(0xFF38BDF8))
        }
    }
}

@Composable
private fun Vital(icon: String, value: String, color: Color) {
    McPanel {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = icon,
                style = McText.Base.copy(fontSize = 18.sp, lineHeight = 18.sp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = value,
                style = McText.Base.copy(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold),
                color = color,
            )
        }
    }
}

@Composable
private fun InventoryGridBody(
    containers: MobileInventoryContainersDto,
    onItemClick: (MobileInventoryItemDto) -> Unit,
) {
    val main = List(36) { containers.main.getOrNull(it) }
    val armor = List(4) { containers.armor.getOrNull(it) }
    val offhand = containers.offhand.firstOrNull()
    val enderChest = List(27) { containers.enderChest.getOrNull(it) }

    Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
        ContainerBlock("Инвентарь (36)") {
            FluidGrid(main, 9, onItemClick)
        }
        Column(verticalArrangement = Arrangement.spacedBy(32.dp)) {
            ContainerBlock("Броня и оффхенд") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        // API stores armor 0 boots … 3 helmet; the site shows helmet first.
                        armor.asReversed().forEach { stack ->
                            InventorySlot(stack, Modifier.size(44.dp), onItemClick)
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    InventorySlot(offhand, Modifier.size(44.dp), onItemClick)
                }
            }
            ContainerBlock("Эндер-сундук (27)") {
                FluidGrid(enderChest, 9, onItemClick)
            }
        }
    }
}

@Composable
private fun ContainerBlock(title: String, content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        Text(
            text = title.uppercase(),
            style = McText.Base.copy(fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.6.sp),
            color = McColors.TextMuted,
        )
        Spacer(Modifier.height(6.dp))
        content()
    }
}

@Composable
private fun FluidGrid(
    items: List<MobileInventoryItemDto?>,
    cols: Int,
    onItemClick: (MobileInventoryItemDto) -> Unit,
) {
    val cells = items.toMutableList()
    while (cells.size % cols != 0) cells.add(null)

    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        cells.chunked(cols).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                row.forEach { stack ->
                    InventorySlot(
                        stack = stack,
                        modifier = Modifier.weight(1f).aspectRatio(1f),
                        onItemClick = onItemClick,
                    )
                }
            }
        }
    }
}

@Composable
private fun InventorySlot(
    stack: MobileInventoryItemDto?,
    modifier: Modifier = Modifier,
    onItemClick: (MobileInventoryItemDto) -> Unit,
) {
    val density = LocalDensity.current
    Box(
        modifier = modifier
            .mcInset()
            .then(if (stack != null) Modifier.clickable { onItemClick(stack) } else Modifier),
    ) {
        if (stack != null) {
            Box(
                modifier = Modifier.fillMaxSize().padding(4.dp),
                contentAlignment = Alignment.Center,
            ) {
                ItemIcon(stack, Modifier.fillMaxSize())
            }
            if (stack.count > 1) {
                Text(
                    text = stack.count.toString(),
                    style = McText.Base.copy(
                        fontSize = 13.sp,
                        lineHeight = 13.sp,
                        fontWeight = FontWeight.Bold,
                        shadow = Shadow(
                            Color(0xE6000000),
                            offset = Offset(
                                with(density) { 1.dp.toPx() },
                                with(density) { 1.dp.toPx() },
                            ),
                        ),
                    ),
                    color = Color.White,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 2.dp),
                )
            }
        }
    }
}

@Composable
private fun ItemIcon(stack: MobileInventoryItemDto, modifier: Modifier) {
    val iconUrl = LocalAppContainer.current?.resolveUrl(stack.icon)
    var failed by remember(stack.icon) { mutableStateOf(false) }

    if (iconUrl.isNullOrBlank() || failed) {
        Box(modifier, contentAlignment = Alignment.Center) {
            Text(
                text = stack.name.trim().take(1).uppercase().ifEmpty { "?" },
                style = McText.Base.copy(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Bold),
                color = McColors.TextMuted.copy(alpha = 0.6f),
                maxLines = 1,
            )
        }
    } else {
        AsyncImage(
            model = iconUrl,
            contentDescription = stack.name,
            contentScale = ContentScale.Fit,
            filterQuality = FilterQuality.None,
            modifier = modifier,
            onError = { failed = true },
        )
    }
}

@Composable
private fun SnapshotNote(updatedAt: String?) {
    if (updatedAt == null) return
    Text(
        text = buildAnnotatedString {
            append("Снимок сохранён: ")
            withStyle(SpanStyle(color = McColors.TextSecondary)) {
                append(formatSnapshotTime(updatedAt))
            }
            append(" — обновляется при выходе с сервера.")
        },
        style = McText.Body14,
        color = McColors.TextMuted,
    )
}

@Composable
private fun ItemDetailsOverlay(
    item: MobileInventoryItemDto,
    onDismiss: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xB3000000))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center,
    ) {
        McPanel(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                ),
        ) {
            Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                Text(
                    text = item.name,
                    style = McText.Body14.copy(fontWeight = FontWeight.SemiBold),
                    color = McColors.Text,
                )
                if (item.count > 1) {
                    ItemDetailLine("Кол-во: ${item.count}", McColors.TextSecondary)
                }
                durability(item)?.let { (remaining, max) ->
                    ItemDetailLine(
                        text = "Прочность: $remaining / $max",
                        color = durabilityColor(remaining, max),
                    )
                }
                if (item.enchantments.isNotEmpty()) {
                    Column(
                        modifier = Modifier.padding(top = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        item.enchantments.forEach { enchantment ->
                            Text(
                                text = enchantmentLabel(enchantment),
                                style = McText.Body12,
                                color = McColors.Blue,
                            )
                        }
                    }
                }
                if (item.lore.isNotEmpty()) {
                    Column(
                        modifier = Modifier.padding(top = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        item.lore.forEach { line ->
                            Text(
                                text = line,
                                style = McText.Body12.copy(fontStyle = FontStyle.Italic),
                                color = McColors.TextMuted,
                            )
                        }
                    }
                }
                Box(
                    Modifier
                        .padding(top = 6.dp)
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(Color(0x1AFFFFFF)),
                )
                Text(
                    text = item.key,
                    style = McText.Base.copy(fontSize = 10.sp, lineHeight = 14.sp),
                    color = McColors.TextMuted,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }
        }
    }
}

@Composable
private fun ItemDetailLine(text: String, color: Color) {
    Text(text = text, style = McText.Body12, color = color)
}

private fun durability(item: MobileInventoryItemDto): Pair<Int, Int>? {
    val max = item.maxDamage ?: return null
    val damage = item.damage ?: return null
    return (max - damage).coerceAtLeast(0) to max
}

private fun durabilityColor(remaining: Int, max: Int): Color {
    val ratio = if (max > 0) remaining.toFloat() / max else 0f
    return when {
        ratio > 0.5f -> McColors.GreenLight
        ratio > 0.2f -> McColors.Gold
        else -> McColors.Red
    }
}

private fun enchantmentLabel(enchantment: MobileInventoryEnchantmentDto): String {
    val name = enchantment.name?.takeIf { it.isNotBlank() }
        ?: enchantment.id.substringAfter(':').replace('_', ' ')
    val level = if (enchantment.lvl > 1) " ${roman(enchantment.lvl)}" else ""
    return name + level
}

private fun roman(n: Int): String {
    val values = listOf(
        100 to "C", 90 to "XC", 50 to "L", 40 to "XL", 10 to "X",
        9 to "IX", 5 to "V", 4 to "IV", 1 to "I",
    )
    var left = n
    return buildString {
        for ((value, symbol) in values) {
            while (left >= value) {
                append(symbol)
                left -= value
            }
        }
    }
}

private fun formatSaturation(value: Double): String {
    val rounded = round(value * 10) / 10
    return if (rounded % 1.0 == 0.0) {
        rounded.toInt().toString()
    } else {
        "%.1f".format(Locale.US, rounded)
    }
}

private fun formatSnapshotTime(iso: String): String = runCatching {
    Instant.parse(iso).atZone(ZoneId.systemDefault()).format(SNAPSHOT_TIME)
}.getOrDefault("—")
