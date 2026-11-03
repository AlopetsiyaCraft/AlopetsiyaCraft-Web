package ru.alopetsiyacraft.app.ui.market

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.launch
import ru.alopetsiyacraft.app.core.net.MeDto
import ru.alopetsiyacraft.app.core.net.MobileMarketCatalogRowDto
import ru.alopetsiyacraft.app.core.net.MobileMarketItemDto
import ru.alopetsiyacraft.app.core.net.MobileMarketOrderDto
import ru.alopetsiyacraft.app.core.net.SessionState
import ru.alopetsiyacraft.app.ui.LocalAppContainer
import ru.alopetsiyacraft.app.ui.components.McButton
import ru.alopetsiyacraft.app.ui.components.McPanel
import ru.alopetsiyacraft.app.ui.components.McPanelHead
import ru.alopetsiyacraft.app.ui.components.PlayerHead
import ru.alopetsiyacraft.app.ui.components.SiteHeader
import ru.alopetsiyacraft.app.ui.components.mcBodyBackground
import ru.alopetsiyacraft.app.ui.components.mcInset
import ru.alopetsiyacraft.app.ui.theme.McColors
import ru.alopetsiyacraft.app.ui.theme.McText
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

private val MARKET_DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy")
private val MARKET_DATETIME = DateTimeFormatter.ofPattern("dd.MM.yyyy, HH:mm")

private fun marketDate(iso: String): String = runCatching {
    Instant.parse(iso).atZone(ZoneId.systemDefault()).format(MARKET_DATE)
}.getOrDefault("")

@Composable
private fun MarketChip(text: String) {
    Box(
        Modifier
            .background(McColors.Bubble)
            .border(2.dp, Color.Black)
            .padding(horizontal = 8.dp, vertical = 2.4.dp),
    ) {
        Text(
            text,
            style = McText.Base.copy(
                fontSize = 9.6.sp,
                lineHeight = 11.52.sp,
                letterSpacing = 0.77.sp,
            ),
            color = McColors.TextMuted,
        )
    }
}

@Composable
private fun MarketHeader(
    session: SessionState,
    me: MeDto?,
    onOpenMenu: () -> Unit,
    onNotifications: () -> Unit,
    onHome: () -> Unit,
) {
    SiteHeader(session, me, onOpenMenu = onOpenMenu, onLogin = {}, onNotifications = onNotifications, onLogoClick = onHome)
}

@Composable
fun MarketMainScreen(
    vm: MarketViewModel,
    session: SessionState,
    me: MeDto?,
    onOpenMenu: () -> Unit,
    onNotifications: () -> Unit,
    onHome: () -> Unit,
    onOpenDetail: (String) -> Unit,
    onOpenMy: () -> Unit,
    onOpenSell: () -> Unit,
) {
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val density = LocalDensity.current
    val shadow = Shadow(Color(0x8C000000), offset = androidx.compose.ui.geometry.Offset(with(density) { 3.dp.toPx() }, with(density) { 3.dp.toPx() }))
    val scroll = rememberScrollState()
    var sort by remember { mutableStateOf("supply") }
    var query by remember { mutableStateOf("") }
    var searchOpen by remember { mutableStateOf(false) }
    LaunchedEffect(query, sort) { vm.loadMain(query, sort) }

    val state = vm.main
    val catalog = state?.catalog.orEmpty()

    Column(Modifier.fillMaxSize().mcBodyBackground().windowInsetsPadding(WindowInsets.statusBars)) {
        MarketHeader(session, me, onOpenMenu, onNotifications, onHome)
        Column(Modifier.fillMaxSize().verticalScroll(scroll).padding(horizontal = 16.dp).padding(top = 32.dp, bottom = 32.dp + navBottom)) {
            Text("МАРКЕТ", style = McText.Base.copy(fontWeight = FontWeight.Bold, fontSize = 30.sp, lineHeight = 28.5.sp, letterSpacing = 1.2.sp, shadow = shadow), color = McColors.Text)
            Spacer(Modifier.height(4.dp))
            Text("Покупка и продажа предметов между игроками за BLD. Комиссия маркета — 5%.", style = McText.Body14, color = McColors.TextSecondary, modifier = Modifier.height(60.dp))
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.height(26.05.dp).mcInset().padding(horizontal = 8.dp), contentAlignment = Alignment.Center) {
                    Text("${state?.bld ?: 0} BLD", style = McText.Body12, color = McColors.Gold)
                }
                McButton(text = "Мои лоты", onClick = onOpenMy, modifier = Modifier.width(97.77.dp).height(32.dp), style = McText.Base.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold), contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp))
                McButton(text = "Продать предмет", onClick = onOpenSell, primary = true, modifier = Modifier.width(158.81.dp).height(32.dp), style = McText.Base.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold), contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp))
            }
            Spacer(Modifier.height(20.dp))
            val stats = state?.snapshot?.stats.orEmpty()
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    MarketStatCard(stats.getOrNull(0)?.label ?: "Лотов", stats.getOrNull(0)?.value ?: "0", Modifier.weight(1f))
                    MarketStatCard(stats.getOrNull(1)?.label ?: "Заявок", stats.getOrNull(1)?.value ?: "0", Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    MarketStatCard(stats.getOrNull(2)?.label ?: "Сделок (лента)", stats.getOrNull(2)?.value ?: "0", Modifier.weight(1f))
                    MarketStatCard(stats.getOrNull(3)?.label ?: "Средняя сделка", stats.getOrNull(3)?.value ?: "—", Modifier.weight(1f))
                }
            }
            Spacer(Modifier.height(16.dp))
            // Deliberately reproduces the 375px web bug: a 26 dp query field under
            // overlapping sort chips. Tapping the field/button opens a usable dialog.
            Box(Modifier.fillMaxWidth().height(44.dp)) {
                Box(
                    Modifier.width(26.38.dp).height(44.dp).mcInset().clickable { searchOpen = true },
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Text(query.ifBlank { "Поиск" }, style = McText.Body12, color = McColors.TextMuted, maxLines = 1, overflow = TextOverflow.Clip)
                }
                McButton(
                    text = "Найти",
                    onClick = { searchOpen = true },
                    modifier = Modifier.offset(x = 50.38.dp).width(71.61.dp).height(44.dp),
                    style = McText.Body12.copy(fontWeight = FontWeight.SemiBold),
                    contentPadding = PaddingValues(0.dp),
                )
                Row(
                    Modifier.offset(x = 80.13.dp, y = 11.69.dp),
                    horizontalArrangement = Arrangement.spacedBy(0.dp),
                ) {
                    listOf("supply" to "ПО ЛОТАМ", "price" to "ДЕШЁВЫЕ", "name" to "ПО ИМЕНИ").forEach { (key, label) ->
                        val active = sort == key
                        Box(
                            Modifier
                                .width(when (key) { "supply" -> 93.dp; "price" -> 84.88.dp; else -> 93.dp })
                                .height(32.31.dp)
                                .background(if (active) McColors.Green else McColors.Bg)
                                .border(2.dp, McColors.Border)
                                .clickable { sort = key }
                                .padding(horizontal = 4.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(label, style = McText.Base.copy(fontSize = 10.88.sp, lineHeight = 16.32.sp, fontWeight = FontWeight.Bold), color = if (active) McColors.GreenInk else McColors.TextMuted, maxLines = 1)
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            when {
                vm.error != null -> Box(Modifier.fillMaxWidth().mcInset().padding(vertical = 24.dp), contentAlignment = Alignment.Center) {
                    Text(vm.error ?: "", style = McText.Body14, color = McColors.Red)
                }
                state == null -> Box(Modifier.fillMaxWidth().mcInset().padding(vertical = 32.dp), contentAlignment = Alignment.Center) {
                    Text("Загрузка…", style = McText.Body14, color = McColors.TextMuted)
                }
                catalog.isEmpty() -> Box(
                    Modifier.fillMaxWidth().height(128.dp).mcInset().padding(32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        if (query.isBlank()) "На маркете пока нет лотов. Стань первым — выстави предмет из инвентаря."
                        else "Ничего не найдено по запросу.",
                        style = McText.Body14,
                        color = McColors.TextMuted,
                        textAlign = TextAlign.Center,
                    )
                }
                else -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    catalog.forEach { row -> MarketCatalogCard(row, onOpenDetail = { onOpenDetail(row.itemKey) }) }
                }
            }
            Spacer(Modifier.height(21.84.dp))
            MarketSalesPanel(
                sales = state?.snapshot?.sales.orEmpty(),
                total = state?.snapshot?.stats?.getOrNull(2)?.value?.toIntOrNull(),
            )
            Spacer(Modifier.height(16.dp))
            Text(
                "Предметы списываются из последнего снимка инвентаря. Пока мод не поддерживает резерв предметов, не выставляй то, чем пользуешься в игре.",
                style = McText.Body12,
                color = McColors.TextMuted,
            )
        }
    }

    if (searchOpen) {
        var draft by remember(query) { mutableStateOf(query) }
        AlertDialog(
            onDismissRequest = { searchOpen = false },
            containerColor = McColors.Card,
            title = { Text("Поиск по маркету", style = McText.Body14, color = McColors.Text) },
            text = {
                BasicTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    singleLine = true,
                    textStyle = McText.Base.copy(color = McColors.Text),
                    modifier = Modifier.fillMaxWidth().height(44.dp).mcInset().padding(12.dp),
                )
            },
            confirmButton = {
                TextButton(onClick = { query = draft; searchOpen = false }) { Text("Найти", color = McColors.GreenLight) }
            },
            dismissButton = { TextButton(onClick = { searchOpen = false }) { Text("Отмена", color = McColors.TextMuted) } },
        )
    }
}

@Composable
private fun MarketStatCard(label: String, value: String, modifier: Modifier) {
    McPanel(modifier.height(81.92.dp)) {
        Column(Modifier.fillMaxSize().padding(16.dp)) {
            Text(label.uppercase(Locale.ROOT), style = McText.Base.copy(fontSize = 9.28.sp, lineHeight = 13.92.sp, letterSpacing = 1.3.sp), color = McColors.TextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(value, style = McText.Base.copy(fontSize = 18.sp, lineHeight = 28.sp), color = McColors.Gold, maxLines = 1)
        }
    }
}

@Composable
private fun MarketCatalogCard(row: MobileMarketCatalogRowDto, onOpenDetail: () -> Unit) {
    McPanel(Modifier.fillMaxWidth().clickable(onClick = onOpenDetail)) {
        Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(56.dp).mcInset(), contentAlignment = Alignment.Center) {
                if (row.icon != null) AsyncImage(model = LocalAppContainer.current?.resolveUrl(row.icon), contentDescription = null, modifier = Modifier.size(40.dp), filterQuality = FilterQuality.None)
                else Text("📦", style = McText.Base.copy(fontSize = 24.sp))
            }
            Column(Modifier.weight(1f)) {
                Text(row.title, style = McText.Body14.copy(fontWeight = FontWeight.SemiBold), color = McColors.Text, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("Лотов: ${row.supply} · Заявок: ${row.demand}", style = McText.Body12, color = McColors.TextMuted, maxLines = 1)
                row.lastSale?.let { Text("Последняя: $it BLD", style = McText.Body12, color = McColors.TextMuted) }
            }
            Text("от ${row.floor} BLD", style = McText.Body14, color = McColors.Gold)
        }
    }
}

@Composable
private fun MarketLotCard(lot: MobileMarketItemDto, onOpenDetail: () -> Unit) {
    McPanel(Modifier.fillMaxWidth().clickable(onClick = onOpenDetail)) {
        Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(56.dp).mcInset(), contentAlignment = Alignment.Center) {
                if (lot.icon != null) AsyncImage(model = LocalAppContainer.current?.resolveUrl(lot.icon), contentDescription = null, modifier = Modifier.size(40.dp))
                else Text("📦", style = McText.Base.copy(fontSize = 24.sp))
            }
            Column(Modifier.weight(1f)) {
                Text(lot.itemName, style = McText.Body14.copy(fontWeight = FontWeight.SemiBold), color = McColors.Text, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${lot.count} шт. · ${lot.seller}", style = McText.Body12, color = McColors.TextMuted, maxLines = 1)
                Text(marketDate(lot.createdAt), style = McText.Body12, color = McColors.TextMuted)
            }
            Text("${lot.priceBld} BLD", style = McText.Body14, color = McColors.Gold)
        }
    }
}

@Composable
private fun MarketSalesPanel(
    sales: List<MarketSaleView>,
    total: Int? = null,
    detail: Boolean = false,
) {
    McPanel(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth()) {
            if (detail) {
                McPanelHead(title = "История сделок")
            } else {
                McPanelHead(
                    title = "Последние сделки",
                    modifier = Modifier.height(43.89.dp),
                    right = { MarketChip("${total ?: sales.size}") },
                )
            }
            if (sales.isEmpty()) {
                Text("Сделок пока не было.", style = McText.Body14, color = McColors.TextMuted, modifier = Modifier.padding(24.dp))
            } else if (detail) {
                Column(Modifier.background(Color(0x66000000))) {
                    sales.take(12).forEachIndexed { index, sale ->
                        Row(
                            Modifier.fillMaxWidth().height(33.83.dp).padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                sale.dateText,
                                style = McText.Base.copy(fontSize = 9.6.sp, lineHeight = 12.sp),
                                color = McColors.TextMuted,
                                maxLines = 1,
                            )
                            Text(
                                "${sale.seller} → ${sale.buyer}",
                                style = McText.Base.copy(fontSize = 9.6.sp, lineHeight = 12.sp),
                                color = McColors.TextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                "${sale.priceBld} BLD",
                                style = McText.Base.copy(fontSize = 9.6.sp, lineHeight = 12.sp),
                                color = McColors.Gold,
                                maxLines = 1,
                            )
                        }
                        if (index != sales.take(12).lastIndex) Spacer(Modifier.height(2.dp).background(Color(0x66000000)))
                    }
                }
            } else {
                Column(Modifier.background(Color(0x66000000))) {
                    sales.take(12).forEachIndexed { index, sale ->
                        Column(Modifier.fillMaxWidth().height(67.25.dp).padding(horizontal = 12.dp)) {
                            Spacer(Modifier.height(8.dp))
                            Row(Modifier.fillMaxWidth().height(34.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(32.dp).mcInset(), contentAlignment = Alignment.Center) {
                                    if (sale.iconUrl != null) AsyncImage(model = LocalAppContainer.current?.resolveUrl(sale.iconUrl), contentDescription = null, modifier = Modifier.size(24.dp), filterQuality = FilterQuality.None)
                                    else Text("📦", style = McText.Body12)
                                }
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    sale.title,
                                    style = McText.Base.copy(fontSize = 12.sp, lineHeight = 16.sp),
                                    color = McColors.Text,
                                    modifier = Modifier.width(58.19.dp),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    "${sale.seller} → ${sale.buyer}",
                                    style = McText.Base.copy(fontSize = 9.6.sp, lineHeight = 13.44.sp, letterSpacing = (-0.5).sp),
                                    color = McColors.TextMuted,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    "${sale.priceBld} BLD",
                                    style = McText.Base.copy(fontSize = 12.sp, lineHeight = 16.sp),
                                    color = McColors.Gold,
                                    modifier = Modifier.width(48.dp),
                                    maxLines = 1,
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                sale.dateText,
                                style = McText.Base.copy(fontSize = 9.28.sp, lineHeight = 13.42.sp),
                                color = McColors.TextMuted,
                                maxLines = 1,
                            )
                        }
                        if (index != sales.take(12).lastIndex) Spacer(Modifier.height(2.dp).background(Color(0x66000000)))
                    }
                }
            }
        }
    }
}

/* ------------------------------------------------------------------ */
/* Detail                                                              */
/* ------------------------------------------------------------------ */

@Composable
fun MarketDetailScreen(
    vm: MarketViewModel,
    itemKey: String,
    session: SessionState,
    me: MeDto?,
    onOpenMenu: () -> Unit,
    onNotifications: () -> Unit,
    onHome: () -> Unit,
    onBack: () -> Unit,
    onOpenSell: () -> Unit,
) {
    val api = LocalAppContainer.current?.api
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val shadow = Shadow(Color(0x8C000000), offset = androidx.compose.ui.geometry.Offset(with(density) { 3.dp.toPx() }, with(density) { 3.dp.toPx() }))
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    var buying by remember { mutableStateOf<MobileMarketItemDto?>(null) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var orderPrice by remember { mutableStateOf("10") }
    LaunchedEffect(itemKey) { vm.loadDetail(itemKey) }
    val state = vm.detail

    Column(Modifier.fillMaxSize().mcBodyBackground().windowInsetsPadding(WindowInsets.statusBars)) {
        MarketHeader(session, me, onOpenMenu, onNotifications, onHome)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(top = 32.dp, bottom = 32.dp + navBottom)) {
            Text("← Назад на маркет", style = McText.Body14, color = McColors.Green, modifier = Modifier.clickable(onClick = onBack))
            Spacer(Modifier.height(18.dp))
            if (vm.loading || state == null) {
                Text(if (vm.error != null) vm.error!! else "Загрузка…", style = McText.Body14, color = if (vm.error != null) McColors.Red else McColors.TextMuted)
                return@Column
            }
            val snap = state.snapshot
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.size(64.dp).mcInset(), contentAlignment = Alignment.Center) {
                    if (snap.iconUrl != null) AsyncImage(model = LocalAppContainer.current?.resolveUrl(snap.iconUrl), contentDescription = null, modifier = Modifier.size(44.dp), filterQuality = FilterQuality.None)
                    else Text("📦", style = McText.Base.copy(fontSize = 24.sp))
                }
                Column(Modifier.weight(1f)) {
                    Text(snap.title.uppercase(Locale.ROOT), style = McText.Base.copy(fontSize = 24.sp, lineHeight = 22.8.sp, fontWeight = FontWeight.Bold, shadow = shadow), color = McColors.Text, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(snap.material, style = McText.Body12, color = McColors.TextMuted, maxLines = 1)
                    Text("Комиссия 5% · выдача предмета модом при следующем заходе.", style = McText.Body12, color = McColors.TextSecondary, maxLines = 2)
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.height(26.05.dp).mcInset().padding(horizontal = 8.dp), contentAlignment = Alignment.Center) {
                    Text("${state.bld} BLD", style = McText.Body12, color = McColors.Gold)
                }
                McButton(text = "Продать такой", onClick = onOpenSell, modifier = Modifier.width(141.38.dp).height(32.dp), style = McText.Body12, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp))
            }
            Spacer(Modifier.height(16.dp))
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    MarketStatCard(snap.stats.getOrNull(0)?.label ?: "Минимальная цена", snap.stats.getOrNull(0)?.value ?: "—", Modifier.weight(1f))
                    MarketStatCard(snap.stats.getOrNull(1)?.label ?: "Последняя сделка", snap.stats.getOrNull(1)?.value ?: "—", Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    MarketStatCard(snap.stats.getOrNull(2)?.label ?: "Средняя", snap.stats.getOrNull(2)?.value ?: "—", Modifier.weight(1f))
                    MarketStatCard(snap.stats.getOrNull(3)?.label ?: "Максимум", snap.stats.getOrNull(3)?.value ?: "—", Modifier.weight(1f))
                }
            }
            Spacer(Modifier.height(16.dp))
            PriceChartPanel(snap.sales)
            Spacer(Modifier.height(16.dp))
            McPanel(Modifier.fillMaxWidth()) {
                Column {
                    McPanelHead(title = "Лоты", right = { MarketChip("${state.lots.size}") })
                    if (state.lots.isEmpty()) {
                        Text("Активных лотов нет. Можно оставить заявку на покупку.", style = McText.Body14, color = McColors.TextMuted, modifier = Modifier.padding(24.dp))
                    } else {
                        state.lots.forEachIndexed { index, lot ->
                            Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                PlayerHead(lot.sellerSkinUrl, lot.seller, 28.dp)
                                Column(Modifier.weight(1f)) {
                                    Text(lot.seller, style = McText.Base.copy(fontSize = 9.6.sp, lineHeight = 14.sp), color = McColors.Text, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${lot.count} шт. · ${marketDate(lot.createdAt).take(5)}", style = McText.Base.copy(fontSize = 9.28.sp, lineHeight = 13.42.sp), color = McColors.TextMuted, maxLines = 1)
                                }
                                Text("${lot.priceBld} BLD", style = McText.Body14, color = McColors.Gold)
                                val canBuy = lot.canBuy && state.bld >= lot.priceBld
                                McButton(
                                    text = when {
                                        lot.isOwn -> "Свой лот"
                                        !canBuy -> "Не хватает"
                                        else -> "Купить"
                                    },
                                    onClick = { buying = lot },
                                    primary = true,
                                    enabled = canBuy && !lot.isOwn,
                                    modifier = Modifier.height(32.dp),
                                    style = McText.Body12,
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                )
                            }
                            if (index != state.lots.lastIndex) Spacer(Modifier.height(1.dp).background(McColors.Border))
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            MarketSalesPanel(snap.sales, detail = true)
            Spacer(Modifier.height(16.dp))
            McPanel(Modifier.fillMaxWidth()) {
                Column {
                    McPanelHead(title = "Заявки на покупку", right = { MarketChip("${snap.orderCount}") })
                    Column(Modifier.padding(12.dp)) {
                        Text("Лучшая заявка: ${snap.bestOrder?.let { "$it BLD" } ?: "—"}", style = McText.Body12, color = McColors.TextSecondary)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "ЦЕНА ЗАЯВКИ, BLD",
                            style = McText.Base.copy(fontSize = 9.28.sp, lineHeight = 13.92.sp, letterSpacing = 1.3.sp),
                            color = McColors.TextMuted,
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            BasicTextField(
                                value = orderPrice,
                                onValueChange = { orderPrice = it.filter(Char::isDigit).take(7) },
                                singleLine = true,
                                textStyle = McText.Body12.copy(color = McColors.Text),
                                modifier = Modifier.width(156.91.dp).height(33.33.dp).mcInset().padding(8.dp),
                            )
                            McButton(
                                text = "Купить по цене",
                                onClick = {
                                    val price = orderPrice.toIntOrNull()
                                    if (price == null || price < 1) {
                                        error = "Цена должна быть от 1 до 1 000 000 BLD"
                                        return@McButton
                                    }
                                    busy = true
                                    scope.launch {
                                        runCatching { api?.createMarketOrder(snap.itemKey, price) ?: error("Нет соединения") }
                                            .onSuccess { message = it.message ?: "Заявка создана"; vm.loadDetail(itemKey) }
                                            .onFailure { error = it.message ?: "Не удалось создать заявку" }
                                        busy = false
                                    }
                                },
                                primary = true,
                                enabled = !busy,
                                modifier = Modifier.width(150.09.dp).height(32.dp),
                                style = McText.Base.copy(fontSize = 12.sp, lineHeight = 16.sp),
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "BLD резервируются сразу. Если подходящий лот дешевле — разницу вернём.",
                            style = McText.Base.copy(fontSize = 9.6.sp, lineHeight = 14.sp),
                            color = McColors.TextMuted,
                        )
                        message?.let { Spacer(Modifier.height(8.dp)); Text(it, style = McText.Body12, color = McColors.GreenLight) }
                        error?.let { Spacer(Modifier.height(8.dp)); Text(it, style = McText.Body12, color = McColors.Red) }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            McPanel(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Text("КАК ЭТО РАБОТАЕТ", style = McText.Base.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold), color = McColors.TextSecondary)
                    Spacer(Modifier.height(6.dp))
                    Text("Покупатель платит BLD, продавец получает сумму минус 5%. Предмет попадает в очередь выдачи и появляется в игре при следующем заходе.", style = McText.Body12, color = McColors.TextMuted)
                }
            }
        }
    }

    buying?.let { lot ->
        AlertDialog(
            onDismissRequest = { if (!busy) buying = null },
            containerColor = McColors.Card,
            title = { Text("Купить «${lot.itemName}»?", style = McText.Body14, color = McColors.Text) },
            text = { Text("Списать ${lot.priceBld} BLD у продавца ${lot.seller}?", style = McText.Body12, color = McColors.TextMuted) },
            confirmButton = {
                TextButton(enabled = !busy, onClick = {
                    val target = lot
                    busy = true
                    scope.launch {
                        runCatching { api?.buyMarketListing(target.id) ?: error("Нет соединения") }
                            .onSuccess { message = "Куплено"; buying = null; vm.loadDetail(itemKey) }
                            .onFailure { error = it.message ?: "Не удалось купить лот"; buying = null }
                        busy = false
                    }
                }) { Text("Купить", color = McColors.GreenLight) }
            },
            dismissButton = { TextButton(onClick = { buying = null }, enabled = !busy) { Text("Отмена", color = McColors.TextMuted) } },
        )
    }
}

@Composable
private fun PriceChartPanel(sales: List<MarketSaleView>) {
    val points = sales.map { it.priceBld.toFloat() }.reversed()
    val measurer = rememberTextMeasurer()
    val labelStyle = McText.Base.copy(fontSize = 7.2.sp, lineHeight = 9.sp, fontWeight = FontWeight.Normal)
    val dateStyle = McText.Base.copy(fontSize = 9.6.sp, lineHeight = 12.sp, fontWeight = FontWeight.Normal)
    McPanel(Modifier.fillMaxWidth()) {
        Column {
            McPanelHead(title = "График цены", right = { MarketChip("${sales.size} СДЕЛОК") })
            Box(Modifier.fillMaxWidth().height(156.69.dp).padding(12.dp)) {
                if (points.size < 2) {
                    Text("Недостаточно сделок для графика", style = McText.Body12, color = McColors.TextMuted)
                } else {
                    Canvas(Modifier.fillMaxSize()) {
                        val left = 24.dp.toPx()
                        val right = size.width - 2.dp.toPx()
                        val top = 4.dp.toPx()
                        val bottom = size.height - 18.dp.toPx()
                        val maxValue = points.maxOrNull() ?: 1f
                        val minValue = points.minOrNull() ?: 0f
                        val range = (maxValue - minValue).coerceAtLeast(1f)
                        fun yFor(value: Float) = bottom - (value - minValue) / range * (bottom - top)
                        fun xFor(index: Int) = left + (right - left) * index / (points.size - 1).coerceAtLeast(1)
                        val midValue = minValue + (maxValue - minValue) / 2f

                        listOf(top, (top + bottom) / 2f, bottom).forEach { y ->
                            drawLine(Color(0x26FFFFFF), Offset(left, y), Offset(right, y), 1.dp.toPx())
                        }

                        val area = Path()
                        points.forEachIndexed { index, value ->
                            val x = xFor(index)
                            val y = yFor(value)
                            if (index == 0) area.moveTo(x, y) else area.lineTo(x, y)
                        }
                        area.lineTo(right, bottom)
                        area.lineTo(left, bottom)
                        area.close()
                        drawPath(area, Color(0x2E7DBB52))

                        val line = Path()
                        points.forEachIndexed { index, value ->
                            val x = xFor(index)
                            val y = yFor(value)
                            if (index == 0) line.moveTo(x, y) else line.lineTo(x, y)
                        }
                        drawPath(line, McColors.GreenLight, style = Stroke(1.6.dp.toPx(), cap = StrokeCap.Round))
                        points.forEachIndexed { index, value ->
                            drawCircle(McColors.Gold, radius = 2.dp.toPx(), center = Offset(xFor(index), yFor(value)))
                        }

                        val yLabels = listOf(
                            maxValue.roundToInt().toString() to top,
                            midValue.roundToInt().toString() to (top + bottom) / 2f,
                            minValue.roundToInt().toString() to bottom,
                        )
                        yLabels.forEach { (label, y) ->
                            val layout = measurer.measure(AnnotatedString(label), labelStyle.copy(color = McColors.TextMuted))
                            drawText(layout, topLeft = Offset(left - 4.dp.toPx() - layout.size.width, y - layout.size.height / 2f))
                        }

                        val dates = sales.map { sale -> sale.dateText.take(5) }.filter { it.length == 5 }
                        val leftDate = dates.lastOrNull().orEmpty()
                        val rightDate = dates.firstOrNull().orEmpty()
                        val centerLabel = "${sales.size} сделок"
                        listOf(
                            leftDate to left,
                            centerLabel to (left + right) / 2f,
                            rightDate to right,
                        ).forEachIndexed { index, (label, x) ->
                            if (label.isBlank()) return@forEachIndexed
                            val layout = measurer.measure(AnnotatedString(label), dateStyle.copy(color = McColors.TextMuted))
                            val drawX = when (index) {
                                0 -> x
                                1 -> x - layout.size.width / 2f
                                else -> x - layout.size.width
                            }
                            drawText(layout, topLeft = Offset(drawX, size.height - layout.size.height))
                        }
                    }
                }
            }
        }
    }
}

/* ------------------------------------------------------------------ */
/* My                                                                  */
/* ------------------------------------------------------------------ */

@Composable
fun MarketMyScreen(
    vm: MarketViewModel,
    session: SessionState,
    me: MeDto?,
    onOpenMenu: () -> Unit,
    onNotifications: () -> Unit,
    onHome: () -> Unit,
    onOpenMarket: () -> Unit,
    onOpenSell: () -> Unit,
) {
    val api = LocalAppContainer.current?.api
    val scope = rememberCoroutineScope()
    var cancel by remember { mutableStateOf<MobileMarketItemDto?>(null) }
    var cancelOrder by remember { mutableStateOf<MobileMarketOrderDto?>(null) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val density = LocalDensity.current
    val shadow = Shadow(Color(0x8C000000), offset = androidx.compose.ui.geometry.Offset(with(density) { 3.dp.toPx() }, with(density) { 3.dp.toPx() }))
    LaunchedEffect(Unit) { vm.loadMy() }
    val state = vm.my

    Column(Modifier.fillMaxSize().mcBodyBackground().windowInsetsPadding(WindowInsets.statusBars)) {
        MarketHeader(session, me, onOpenMenu, onNotifications, onHome)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(top = 32.dp, bottom = 32.dp + navBottom)) {
            Text("МОИ ЛОТЫ", style = McText.Base.copy(fontWeight = FontWeight.Bold, fontSize = 30.sp, lineHeight = 28.5.sp, letterSpacing = 1.2.sp, shadow = shadow), color = McColors.Text)
            Spacer(Modifier.height(4.dp))
            Text("Активные лоты, заявки и история сделок на маркете.", style = McText.Body14, color = McColors.TextSecondary, modifier = Modifier.height(40.dp))
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.height(26.05.dp).mcInset().padding(horizontal = 8.dp), contentAlignment = Alignment.Center) {
                    Text("${state?.bld ?: 0} BLD", style = McText.Body12, color = McColors.Gold)
                }
                McButton(text = "Продать предмет", onClick = onOpenSell, primary = true, modifier = Modifier.width(158.81.dp).height(32.dp), style = McText.Body12, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp))
                McButton(text = "← Маркет", onClick = onOpenMarket, modifier = Modifier.width(97.77.dp).height(32.dp), style = McText.Body12, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp))
            }
            Spacer(Modifier.height(20.dp))
            val stats = state?.snapshot?.stats.orEmpty()
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    MarketStatCard(stats.getOrNull(0)?.label ?: "Активных лотов", stats.getOrNull(0)?.value ?: "0", Modifier.weight(1f))
                    MarketStatCard(stats.getOrNull(1)?.label ?: "Активных заявок", stats.getOrNull(1)?.value ?: "0", Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    MarketStatCard(stats.getOrNull(2)?.label ?: "Заработано", stats.getOrNull(2)?.value ?: "0 BLD", Modifier.weight(1f))
                    MarketStatCard(stats.getOrNull(3)?.label ?: "Потрачено", stats.getOrNull(3)?.value ?: "0 BLD", Modifier.weight(1f))
                }
            }
            Spacer(Modifier.height(16.dp))
            McPanel(Modifier.fillMaxWidth()) {
                Column {
                    McPanelHead(title = "Мои лоты")
                    if (state == null) Text("Загрузка…", style = McText.Body14, color = McColors.TextMuted, modifier = Modifier.padding(24.dp))
                    else if (state.lots.isEmpty()) {
                        Text(
                            buildAnnotatedString {
                                withStyle(androidx.compose.ui.text.SpanStyle(color = McColors.TextMuted)) {
                                    append("Активных лотов нет. ")
                                }
                                withStyle(
                                    androidx.compose.ui.text.SpanStyle(
                                        color = McColors.GreenLight,
                                        textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline,
                                    ),
                                ) {
                                    append("Выставить предмет")
                                }
                            },
                            style = McText.Body14,
                            modifier = Modifier.padding(24.dp).clickable(onClick = onOpenSell),
                        )
                    } else state.lots.forEachIndexed { index, lot ->
                        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PlayerHead(lot.sellerSkinUrl, lot.seller, 36.dp)
                            Column(Modifier.weight(1f)) {
                                Text(lot.itemName, style = McText.Body14, color = McColors.Text, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${lot.count} шт. · ${marketDate(lot.createdAt).take(5)}", style = McText.Base.copy(fontSize = 9.6.sp, lineHeight = 14.sp), color = McColors.TextMuted, maxLines = 1)
                            }
                            Text("${lot.priceBld} BLD", style = McText.Body14, color = McColors.Gold)
                            McButton(text = "Снять", onClick = { cancel = lot }, modifier = Modifier.height(32.dp), style = McText.Body12, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp))
                        }
                        if (index != state.lots.lastIndex) Spacer(Modifier.height(1.dp).background(McColors.Border))
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            McPanel(Modifier.fillMaxWidth()) {
                Column {
                    McPanelHead(title = "Мои заявки на покупку")
                    if (state == null || state.activeOrders.isEmpty()) {
                        Text("Активных заявок нет.", style = McText.Body14, color = McColors.TextMuted, modifier = Modifier.padding(24.dp))
                    } else {
                        state.activeOrders.forEachIndexed { index, order ->
                            Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box(Modifier.size(36.dp).mcInset(), contentAlignment = Alignment.Center) {
                                    if (order.icon != null) AsyncImage(model = LocalAppContainer.current?.resolveUrl(order.icon), contentDescription = null, modifier = Modifier.size(28.dp)) else Text("📦")
                                }
                                Column(Modifier.weight(1f)) {
                                    Text(order.title, style = McText.Body14, color = McColors.Text, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(marketDate(order.createdAt), style = McText.Body12, color = McColors.TextMuted)
                                }
                                Text("${order.priceBld} BLD", style = McText.Body14, color = McColors.Gold)
                                McButton(text = "Снять", onClick = { cancelOrder = order }, modifier = Modifier.height(32.dp), style = McText.Body12, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp))
                            }
                            if (index != state.activeOrders.lastIndex) Spacer(Modifier.height(1.dp).background(McColors.Border))
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            McPanel(Modifier.fillMaxWidth()) {
                Column {
                    McPanelHead(title = "История сделок")
                    if (state?.snapshot?.saleRows.isNullOrEmpty()) {
                        Text(state?.snapshot?.historyEmptyText ?: "Сделок пока не было.", style = McText.Body14, color = McColors.TextMuted, modifier = Modifier.padding(24.dp))
                    } else {
                        state!!.snapshot.saleRows.forEach { sale ->
                            val sold = sale.soldByMe ?: false
                            Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        Modifier
                                            .background(if (sold) Color(0x335D9C3C) else Color(0x334A90E2))
                                            .border(2.dp, Color.Black)
                                            .padding(horizontal = 6.dp, vertical = 1.dp),
                                    ) {
                                        Text(
                                            if (sold) "ПРОДАЛ" else "КУПИЛ",
                                            style = McText.Base.copy(fontSize = 8.8.sp, lineHeight = 12.sp, letterSpacing = 0.7.sp),
                                            color = if (sold) McColors.GreenLight else McColors.Blue,
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Text(sale.title, style = McText.Body12, color = McColors.Text, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        (if (sold) "+" else "−") + "${sale.priceBld} BLD",
                                        style = McText.Body12,
                                        color = if (sold) McColors.GreenLight else McColors.Red,
                                    )
                                }
                                Row(Modifier.padding(start = 2.dp, top = 2.dp)) {
                                    Text(
                                        if (sold) "→ ${sale.counterparty.ifBlank { sale.buyer }}" else "← ${sale.counterparty.ifBlank { sale.seller }}",
                                        style = McText.Base.copy(fontSize = 9.6.sp, lineHeight = 14.sp),
                                        color = McColors.TextMuted,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        sale.dateText,
                                        style = McText.Base.copy(fontSize = 9.6.sp, lineHeight = 14.sp),
                                        color = McColors.TextMuted,
                                    )
                                }
                            }
                        }
                    }
                }
            }
            message?.let { Spacer(Modifier.height(8.dp)); Text(it, style = McText.Body12, color = McColors.GreenLight) }
            error?.let { Spacer(Modifier.height(8.dp)); Text(it, style = McText.Body12, color = McColors.Red) }
        }
    }

    cancel?.let { lot ->
        AlertDialog(
            onDismissRequest = { if (!busy) cancel = null },
            containerColor = McColors.Card,
            title = { Text("Снять лот?", style = McText.Body14, color = McColors.Text) },
            text = { Text("«${lot.itemName}» вернётся в инвентарь.", style = McText.Body12, color = McColors.TextMuted) },
            confirmButton = {
                TextButton(enabled = !busy, onClick = {
                    val target = lot
                    busy = true
                    scope.launch {
                        runCatching { api?.cancelMarketListing(target.id) ?: error("Нет соединения") }
                            .onSuccess { message = "Лот снят, предмет возвращён в инвентарь"; cancel = null; vm.loadMy() }
                            .onFailure { error = it.message ?: "Не удалось снять лот"; cancel = null }
                        busy = false
                    }
                }) { Text("Снять", color = McColors.Red) }
            },
            dismissButton = { TextButton(onClick = { cancel = null }, enabled = !busy) { Text("Отмена", color = McColors.TextMuted) } },
        )
    }

    cancelOrder?.let { order ->
        AlertDialog(
            onDismissRequest = { if (!busy) cancelOrder = null },
            containerColor = McColors.Card,
            title = { Text("Снять заявку?", style = McText.Body14, color = McColors.Text) },
            text = { Text("Резерв ${order.priceBld} BLD вернётся на баланс.", style = McText.Body12, color = McColors.TextMuted) },
            confirmButton = {
                TextButton(enabled = !busy, onClick = {
                    val target = order
                    busy = true
                    scope.launch {
                        runCatching { api?.cancelMarketOrder(target.id) ?: error("Нет соединения") }
                            .onSuccess { message = "Заявка снята, BLD возвращены"; cancelOrder = null; vm.loadMy() }
                            .onFailure { error = it.message ?: "Не удалось снять заявку"; cancelOrder = null }
                        busy = false
                    }
                }) { Text("Снять", color = McColors.Red) }
            },
            dismissButton = { TextButton(onClick = { cancelOrder = null }, enabled = !busy) { Text("Отмена", color = McColors.TextMuted) } },
        )
    }
}

/* ------------------------------------------------------------------ */
/* Sell                                                                */
/* ------------------------------------------------------------------ */

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MarketSellScreen(
    vm: MarketViewModel,
    session: SessionState,
    me: MeDto?,
    onOpenMenu: () -> Unit,
    onNotifications: () -> Unit,
    onHome: () -> Unit,
    onOpenMy: () -> Unit,
    onOpenMarket: () -> Unit,
) {
    val density = LocalDensity.current
    val shadow = Shadow(Color(0x8C000000), offset = androidx.compose.ui.geometry.Offset(with(density) { 3.dp.toPx() }, with(density) { 3.dp.toPx() }))
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    var selected by remember { mutableStateOf(0) }
    var price by remember { mutableStateOf("100") }
    var message by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    val api = LocalAppContainer.current?.api
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) { vm.loadSell() }
    val items = vm.sellItems.orEmpty()
    val item = items.getOrNull(selected)

    Column(Modifier.fillMaxSize().mcBodyBackground().windowInsetsPadding(WindowInsets.statusBars)) {
        MarketHeader(session, me, onOpenMenu, onNotifications, onHome)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(top = 32.dp, bottom = 32.dp + navBottom)) {
            Text("ПРОДАТЬ ПРЕДМЕТ", style = McText.Base.copy(fontWeight = FontWeight.Bold, fontSize = 30.sp, lineHeight = 28.5.sp, letterSpacing = 1.2.sp, shadow = shadow), color = McColors.Text)
            Spacer(Modifier.height(4.dp))
            Text("Выбери предмет из последнего снимка инвентаря и назначь цену в BLD.", style = McText.Body14, color = McColors.TextSecondary, modifier = Modifier.height(40.dp))
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                McButton(text = "Мои лоты (0)", onClick = onOpenMy, modifier = Modifier.width(132.67.dp).height(32.dp), style = McText.Body12, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp))
                McButton(text = "← Маркет", onClick = onOpenMarket, modifier = Modifier.width(97.77.dp).height(32.dp), style = McText.Body12, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp))
            }
            Spacer(Modifier.height(20.dp))
            when {
                vm.loading -> Text("Загрузка…", style = McText.Body14, color = McColors.TextMuted)
                !vm.sellHasSnapshot -> Box(
                    Modifier.fillMaxWidth().height(168.dp).mcInset().padding(32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "Инвентарь ещё не сохранялся. Зайди на сервер и выйди — мод пришлёт снимок, после этого предметы можно будет выставлять.",
                        style = McText.Body14,
                        color = McColors.TextMuted,
                        textAlign = TextAlign.Center,
                    )
                }
                items.isEmpty() -> Box(Modifier.fillMaxWidth().mcInset().padding(24.dp), contentAlignment = Alignment.Center) {
                    Text("В сохранённом инвентаре нет предметов. Зайди на сервер и выйди, чтобы обновить снимок.", style = McText.Body14, color = McColors.TextMuted)
                }
                else -> {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items.forEachIndexed { index, entry ->
                            val active = index == selected
                            Row(
                                Modifier
                                    .border(2.dp, if (active) McColors.GreenLight else McColors.Border)
                                    .background(if (active) McColors.Hover else McColors.Card)
                                    .clickable { selected = index }
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                if (entry.iconUrl != null) {
                                    AsyncImage(
                                        model = LocalAppContainer.current?.resolveUrl(entry.iconUrl),
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp),
                                    )
                                } else {
                                    Text("📦")
                                }
                                Text(entry.title, style = McText.Body12, color = McColors.Text, maxLines = 1)
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    if (item != null) {
                        McPanel(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(12.dp)) {
                                Text("${item.title} · ${item.count} шт.", style = McText.Body14, color = McColors.Text)
                                Text(item.material, style = McText.Body12, color = McColors.TextMuted)
                                Spacer(Modifier.height(8.dp))
                                Text("Цена, BLD", style = McText.Body12, color = McColors.TextMuted)
                                Spacer(Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    BasicTextField(
                                        value = price,
                                        onValueChange = { price = it.filter(Char::isDigit).take(7) },
                                        singleLine = true,
                                        textStyle = McText.Body14.copy(color = McColors.Text),
                                        modifier = Modifier.width(120.dp).height(33.dp).mcInset().padding(8.dp),
                                    )
                                    McButton(
                                        text = if (busy) "Выставляем…" else "Выставить лот",
                                        onClick = {
                                            val priceBld = price.toIntOrNull()
                                            if (priceBld == null || priceBld < 1) {
                                                error = "Цена должна быть от 1 до 1 000 000 BLD"
                                                return@McButton
                                            }
                                            busy = true
                                            scope.launch {
                                                runCatching { api?.createMarketListing(item.container, item.slot, priceBld) ?: error("Нет соединения") }
                                                    .onSuccess { message = it.message ?: "Лот выставлен"; vm.loadSell() }
                                                    .onFailure { error = it.message ?: "Не удалось выставить лот" }
                                                busy = false
                                            }
                                        },
                                        primary = true,
                                        enabled = !busy,
                                        modifier = Modifier.width(160.dp).height(32.dp),
                                        style = McText.Body12,
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                    )
                                }
                            }
                        }
                    }
                    message?.let { Text(it, style = McText.Body14, color = McColors.GreenLight) }
                    error?.let { Text(it, style = McText.Body14, color = McColors.Red) }
                }
            }
        }
    }
}
