package ru.alopetsiyacraft.app.ui.shop

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import ru.alopetsiyacraft.app.core.net.DailyPrizeDto
import ru.alopetsiyacraft.app.core.net.MeDto
import ru.alopetsiyacraft.app.core.net.SessionState
import ru.alopetsiyacraft.app.core.net.ShopOrderDto
import ru.alopetsiyacraft.app.ui.LocalAppContainer
import ru.alopetsiyacraft.app.ui.components.McButton
import ru.alopetsiyacraft.app.ui.components.McPanel
import ru.alopetsiyacraft.app.ui.components.McPanelHead
import ru.alopetsiyacraft.app.ui.components.SiteHeader
import ru.alopetsiyacraft.app.ui.components.mcBodyBackground
import ru.alopetsiyacraft.app.ui.components.mcInset
import ru.alopetsiyacraft.app.ui.theme.McColors
import ru.alopetsiyacraft.app.ui.theme.McText
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val CATEGORY_LABELS = mapOf(
    "all" to "Все",
    "cosmetic" to "Косметика",
    "custom" to "Кастом",
    "service" to "Услуги",
    "currency" to "Валюта",
)

private val STATUS_LABELS = mapOf(
    "pending" to ("Ждёт выдачи" to McColors.Gold),
    "delivered" to ("Выдано" to McColors.GreenLight),
    "failed" to ("Ошибка" to McColors.Red),
    "refunded" to ("Возврат" to McColors.Blue),
)

private val SHOP_DATE = DateTimeFormatter.ofPattern("dd.MM, HH:mm")

@Composable
fun ShopScreen(
    vm: ShopViewModel,
    session: SessionState,
    me: MeDto?,
    onOpenMenu: () -> Unit,
    onNotifications: () -> Unit,
    onHome: () -> Unit,
    onOpenMusic: () -> Unit,
    onOpenWallet: () -> Unit,
) {
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val density = LocalDensity.current
    val titleShadow = Shadow(
        color = Color(0x8C000000),
        offset = Offset(with(density) { 3.dp.toPx() }, with(density) { 3.dp.toPx() }),
    )
    val pageScroll = rememberScrollState()

    LaunchedEffect(Unit) {
        if (vm.state == null && !vm.loading) vm.load()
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
                .verticalScroll(pageScroll)
                .padding(horizontal = 16.dp)
                .padding(top = 32.dp, bottom = 32.dp + navBottom),
        ) {
            Text(
                "МАГАЗИН",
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
            Spacer(Modifier.height(4.dp))
            Text(
                "Покупки за болды (BLD). После оплаты заказ ждёт выдачи в игре — мод заберёт его при следующем заходе.",
                style = McText.Body14,
                color = McColors.TextSecondary,
                modifier = Modifier.height(60.dp),
            )
            Spacer(Modifier.height(24.dp))

            val state = vm.state
            if (state == null) {
                Box(
                    Modifier.fillMaxWidth().mcInset().padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        if (vm.loading) "Загрузка…" else vm.error ?: "Не удалось загрузить магазин",
                        style = McText.Body14,
                        color = if (vm.error != null) McColors.Red else McColors.TextMuted,
                    )
                }
                return@Column
            }

            DailyWheelPanel(
                bld = state.bld,
                chips = state.chips,
                nextSpinAt = state.nextSpinAt,
                prizes = state.prizes,
                onSpinApplied = { bld2, chips2, next -> vm.applySpin(bld2, chips2, next) },
            )
            Spacer(Modifier.height(24.dp))
            ShopCatalog(
                state = state,
                isLoggedIn = session.isLoggedIn,
                onPurchased = { bld, order, productId -> vm.applyPurchase(bld, order, productId) },
            )
            Spacer(Modifier.height(32.dp))
            ServicesSection(onOpenMusic = onOpenMusic, onOpenWallet = onOpenWallet)
        }
    }
}

/* ------------------------------------------------------------------ */
/* Daily wheel                                                         */
/* ------------------------------------------------------------------ */

@Composable
@OptIn(ExperimentalLayoutApi::class)
private fun DailyWheelPanel(
    bld: Long,
    chips: Long,
    nextSpinAt: Long?,
    prizes: List<DailyPrizeDto>,
    onSpinApplied: (Long, Long, Long) -> Unit,
) {
    val api = LocalAppContainer.current?.api
    val scope = rememberCoroutineScope()
    val rotation = remember { Animatable(0f) }
    var spinning by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var localBld by remember(bld) { mutableStateOf(bld) }
    var localChips by remember(chips) { mutableStateOf(chips) }
    var localNext by remember(nextSpinAt) { mutableStateOf(nextSpinAt) }
    var remaining by remember { mutableStateOf<Long?>(null) }

    LaunchedEffect(localNext) {
        while (localNext != null) {
            val left = localNext!! - System.currentTimeMillis()
            remaining = left.coerceAtLeast(0)
            if (left <= 0) {
                localNext = null
                break
            }
            kotlinx.coroutines.delay(1000)
        }
        if (localNext == null) remaining = null
    }

    fun spin() {
        if (spinning || localNext != null) return
        spinning = true
        error = null
        result = null
        scope.launch {
            runCatching { api?.spinDailyBonus() ?: error("Нет соединения") }
                .onSuccess { data ->
                    localBld = data.bld
                    localChips = data.chips
                    localNext = data.nextSpinAt
                    onSpinApplied(data.bld, data.chips, data.nextSpinAt)
                    val target = rotation.value + 1800f + (360f - data.index * 45f)
                    rotation.animateTo(target, tween(4300))
                    result = if (data.kind == "bld") "+${data.amount} BLD" else "+${data.amount} фишек"
                }
                .onFailure {
                    error = it.message ?: "Не удалось прокрутить колесо"
                }
            spinning = false
        }
    }

    McPanel(Modifier.fillMaxWidth().height(615.14.dp)) {
        Column(Modifier.fillMaxSize()) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(McColors.CardAlt)
                    .padding(horizontal = 14.4.dp, vertical = 9.6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.6.dp),
            ) {
                Box(
                    Modifier.size(20.dp).background(McColors.Gold),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("★", style = McText.Base.copy(fontSize = 11.2.sp, lineHeight = 11.2.sp), color = Color(0xFF3A2C06))
                }
                Text(
                    "ЕЖЕДНЕВНЫЙ БОНУС",
                    style = McText.PanelHead,
                    color = McColors.Text,
                    maxLines = 1,
                    modifier = Modifier.weight(1f),
                )
                Box(
                    Modifier
                        .border(2.dp, Color.Black)
                        .background(McColors.Bubble)
                        .padding(horizontal = 8.dp, vertical = 2.4.dp),
                ) {
                    Text(
                        "РАЗ В ДЕНЬ",
                        style = McText.Base.copy(fontSize = 9.6.sp, lineHeight = 11.52.sp, letterSpacing = 0.77.sp),
                        color = McColors.TextMuted,
                    )
                }
            }
            Column(Modifier.fillMaxSize().padding(20.dp)) {
                val textMeasurer = rememberTextMeasurer()
                Box(Modifier.fillMaxWidth().height(303.dp), contentAlignment = Alignment.Center) {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .rotate(rotation.value)
                            .clip(CircleShape)
                            .background(Color(0xFF26331D))
                            .border(3.dp, McColors.Border, CircleShape),
                    ) {
                        Canvas(Modifier.fillMaxSize()) {
                            val radius = size.minDimension / 2f
                            val center = Offset(size.width / 2f, size.height / 2f)
                            val labelStyle = TextStyle(
                                fontFamily = ru.alopetsiyacraft.app.ui.theme.Monocraft,
                                fontSize = 9.sp,
                                lineHeight = 11.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            prizes.forEachIndexed { index, prize ->
                                val start = -90f - 22.5f + index * 45f
                                drawArc(
                                    color = if (index % 2 == 0) McColors.Green else Color(0xFF26331D),
                                    startAngle = start,
                                    sweepAngle = 45f,
                                    useCenter = true,
                                )
                            }
                            for (i in 0 until prizes.size) {
                                rotate(-90f - 22.5f + i * 45f, pivot = center) {
                                    drawLine(
                                        Color(0x88000000),
                                        start = center,
                                        end = Offset(center.x, 0f),
                                        strokeWidth = 1.dp.toPx(),
                                    )
                                }
                            }
                            drawCircle(McColors.Border, radius = radius, style = Stroke(6.dp.toPx()))
                            drawCircle(Color(0x66000000), radius = radius * 0.97f, style = Stroke(2.dp.toPx()))
                            val iconSize = 14.dp.toPx()
                            val iconCorner = androidx.compose.ui.geometry.CornerRadius(2.dp.toPx())
                            prizes.forEachIndexed { index, prize ->
                                val angle = index * 45f
                                val isBld = prize.kind == "bld"
                                val layout = textMeasurer.measure(
                                    AnnotatedString(prize.label),
                                    labelStyle.copy(color = if (index % 2 == 0) Color(0xFF0E2207) else Color(0xFFE8F6DD)),
                                )
                                val glyph = textMeasurer.measure(
                                    AnnotatedString(if (isBld) "B" else "≡"),
                                    labelStyle.copy(
                                        fontSize = 7.5.sp,
                                        lineHeight = 8.sp,
                                        color = if (isBld) Color(0xFF3A2C06) else Color(0xFFEAF2FF),
                                    ),
                                )
                                rotate(angle, pivot = center) {
                                    val iconCenterY = center.y - radius * 0.80f
                                    val topLeft = Offset(center.x - iconSize / 2f, iconCenterY - iconSize / 2f)
                                    drawRoundRect(
                                        color = if (isBld) McColors.Gold else Color(0xFF6C4BD8),
                                        topLeft = topLeft,
                                        size = Size(iconSize, iconSize),
                                        cornerRadius = iconCorner,
                                    )
                                    drawRoundRect(
                                        color = Color(0xCC000000),
                                        topLeft = topLeft,
                                        size = Size(iconSize, iconSize),
                                        cornerRadius = iconCorner,
                                        style = Stroke(1.dp.toPx()),
                                    )
                                    drawText(
                                        glyph,
                                        topLeft = Offset(
                                            center.x - glyph.size.width / 2f,
                                            iconCenterY - glyph.size.height / 2f,
                                        ),
                                    )
                                    translate(left = center.x - layout.size.width / 2f, top = center.y - radius * 0.70f) {
                                        drawText(layout, topLeft = Offset.Zero)
                                    }
                                }
                            }
                        }
                    }
                    Box(
                        Modifier
                            .align(Alignment.TopCenter)
                            .offset(y = (-24).dp)
                            .size(48.dp)
                            .background(McColors.Gold, CircleShape)
                            .border(3.dp, McColors.Border, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Canvas(Modifier.size(16.dp)) {
                            drawPath(
                                androidx.compose.ui.graphics.Path().apply {
                                    moveTo(size.width * 0.15f, size.height * 0.25f)
                                    lineTo(size.width * 0.85f, size.height * 0.25f)
                                    lineTo(size.width * 0.5f, size.height * 0.8f)
                                    close()
                                },
                                Color(0xFF3A2C06),
                            )
                        }
                    }
                    Box(
                        Modifier
                            .size(72.dp)
                            .background(if (localNext == null) McColors.Green else McColors.CardAlt, CircleShape)
                            .border(3.dp, McColors.Border, CircleShape)
                            .clickable(enabled = !spinning && localNext == null, onClick = { spin() }),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                when {
                                    spinning -> "…"
                                    localNext != null -> "ЖДИ"
                                    else -> "КРУТИТЬ"
                                },
                                style = McText.Base.copy(
                                    fontSize = 9.92.sp,
                                    lineHeight = 10.4.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 0.4.sp,
                                ),
                                color = if (localNext == null) McColors.GreenInk else McColors.Gold,
                                textAlign = TextAlign.Center,
                            )
                            if (!spinning && localNext == null) {
                                Text(
                                    "1 ПРОКРУТ",
                                    style = McText.Base.copy(
                                        fontSize = 7.2.sp,
                                        lineHeight = 8.2.sp,
                                        letterSpacing = 0.2.sp,
                                    ),
                                    color = McColors.GreenInk.copy(alpha = 0.8f),
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(20.dp))
                Text(
                    "КРУТИ И ЗАБИРАЙ",
                    style = McText.Base.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        lineHeight = 22.8.sp,
                        letterSpacing = 0.96.sp,
                    ),
                    color = McColors.Text,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Один бесплатный прокрут в сутки. Внутри — болды на покупки на сайте и фишки для казино в Minecraft.",
                    style = McText.Body14,
                    color = McColors.TextSecondary,
                )
                Spacer(Modifier.height(16.dp))
                if (localNext == null) {
                    McButton(
                        text = "Крутить колесо",
                        onClick = { spin() },
                        primary = true,
                        enabled = !spinning,
                        modifier = Modifier.width(189.dp).height(31.5.dp),
                        style = McText.Base.copy(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.SemiBold),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 5.5.dp),
                    )
                } else {
                    Text(
                        "Следующая попытка через ${formatCountdown(remaining ?: 0)}",
                        style = McText.Body12,
                        color = McColors.Gold,
                    )
                }
                if (result != null) {
                    Spacer(Modifier.height(8.dp))
                    Text("Выпало $result", style = McText.Body14, color = McColors.Gold)
                }
                if (error != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(error ?: "", style = McText.Body12, color = McColors.Red)
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("На балансе: $localBld BLD", style = McText.Body12, color = McColors.TextMuted)
                    Text("$localChips фишек", style = McText.Body12, color = McColors.TextMuted)
                }
            }
        }
    }
}

private fun formatCountdown(ms: Long): String {
    val total = (ms / 1000).coerceAtLeast(0)
    val h = total / 3600
    val m = (total % 3600) / 60
    val s = total % 60
    return listOf(h, m, s).joinToString(":") { it.toString().padStart(2, '0') }
}

private fun ru.alopetsiyacraft.app.core.net.DailySpinResponse.label(): String =
    if (kind == "bld") "+$amount BLD" else "+$amount фишек"

/* ------------------------------------------------------------------ */
/* Catalog                                                             */
/* ------------------------------------------------------------------ */

@Composable
@OptIn(ExperimentalLayoutApi::class)
private fun ShopCatalog(
    state: ShopState,
    isLoggedIn: Boolean,
    onPurchased: (Long, ShopOrderDto, Long) -> Unit,
) {
    val api = LocalAppContainer.current?.api
    val scope = rememberCoroutineScope()
    var category by remember { mutableStateOf("all") }
    var busyId by remember { mutableStateOf<Long?>(null) }
    var confirm by remember { mutableStateOf<ShopProductView?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    var reward by remember { mutableStateOf<String?>(null) }
    val categories = buildList {
        add("all")
        state.products.map { it.category }.distinct().forEach { add(it) }
    }
    val visible = if (category == "all") state.products else state.products.filter { it.category == category }

    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        val balanceDigits = state.bld.toString().length.coerceAtLeast(1)
        val balanceWidth = 127.38.dp + 13.325.dp * (balanceDigits - 1).coerceAtLeast(0)
        Row(
            Modifier.width(balanceWidth).height(42.92.dp).mcInset().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("БАЛАНС", style = McText.Base.copy(fontSize = 9.28.sp, lineHeight = 13.92.sp), color = McColors.TextMuted)
            Text(
                state.bld.toString(),
                style = McText.Base.copy(fontSize = 20.sp, lineHeight = 20.sp),
                color = McColors.Gold,
                maxLines = 1,
                softWrap = false,
            )
            Text("BLD", style = McText.Body12, color = McColors.TextMuted, maxLines = 1, softWrap = false)
        }
    }
    Spacer(Modifier.height(12.dp))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        categories.forEach { key ->
            val active = category == key
            val chipWidth = when (key) {
                "all" -> 52.38.dp
                "cosmetic" -> 101.13.dp
                "custom" -> 76.75.dp
                "service" -> 76.75.dp
                else -> 76.75.dp
            }
            Box(
                Modifier
                    .width(chipWidth)
                    .height(32.31.dp)
                    .background(if (active) McColors.Green else McColors.Bg)
                    .border(2.dp, McColors.Border)
                    .clickable { category = key }
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    CATEGORY_LABELS[key]?.uppercase(Locale.ROOT) ?: key.uppercase(Locale.ROOT),
                    style = McText.Base.copy(
                        fontSize = 10.88.sp,
                        lineHeight = 16.32.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.87.sp,
                    ),
                    color = if (active) McColors.GreenInk else McColors.TextMuted,
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
    }
    Spacer(Modifier.height(24.dp))

    if (error != null) {
        Text(error ?: "", style = McText.Body14, color = McColors.Red)
        Spacer(Modifier.height(8.dp))
    }
    if (message != null) {
        Text(message ?: "", style = McText.Body14, color = McColors.GreenLight)
        Spacer(Modifier.height(8.dp))
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        visible.forEach { product ->
            val limitReached = product.maxPerUser != null && product.maxPerUser > 0 &&
                (state.purchaseCounts[product.id] ?: 0) >= product.maxPerUser
            val notEnough = isLoggedIn && state.bld < product.priceBld
            ProductCard(
                product = product,
                bld = state.bld,
                isLoggedIn = isLoggedIn,
                busy = busyId == product.id,
                limitReached = limitReached,
                notEnough = notEnough,
                onBuy = { confirm = product },
            )
        }
    }
    Spacer(Modifier.height(24.dp))
    McPanel(Modifier.fillMaxWidth().heightIn(min = 132.38.dp)) {
        Column(Modifier.fillMaxWidth()) {
            McPanelHead(
                title = "Мои покупки",
                right = {
                    Text(
                        "последние ${minOf(state.orders.size, 10)}",
                        style = McText.Body12,
                        color = McColors.TextMuted,
                    )
                },
            )
            if (state.orders.isEmpty()) {
                Box(Modifier.fillMaxWidth().height(88.dp).padding(24.dp), contentAlignment = Alignment.CenterStart) {
                    Text(
                        "Покупок пока нет. Выбери товар выше — заказ появится здесь.",
                        style = McText.Body14,
                        color = McColors.TextMuted,
                    )
                }
            } else {
                Column(Modifier.background(Color(0x66000000))) {
                    state.orders.take(10).forEachIndexed { index, order ->
                        ShopOrderRow(order)
                        if (index != state.orders.take(10).lastIndex) Spacer(Modifier.height(1.dp).background(McColors.Border))
                    }
                }
            }
        }
    }

    confirm?.let { product ->
        AlertDialog(
            onDismissRequest = { if (busyId == null) confirm = null },
            containerColor = McColors.Card,
            title = { Text("Купить «${product.title}»?", style = McText.Body14, color = McColors.Text) },
            text = {
                Text(
                    "Списать ${product.priceBld} BLD? После оплаты заказ появится в списке покупок.",
                    style = McText.Body12,
                    color = McColors.TextMuted,
                )
            },
            confirmButton = {
                TextButton(
                    enabled = busyId == null,
                    onClick = {
                        val picked = product
                        confirm = null
                        busyId = picked.id
                        error = null
                        message = null
                        scope.launch {
                            runCatching { api?.buyShopProduct(picked.id) ?: error("Нет соединения") }
                                .onSuccess { result ->
                                    val order = result.order ?: error("Нет данных заказа")
                                    onPurchased(result.bld ?: state.bld, order, picked.id)
                                    message = "«${picked.title}» куплен. Заказ появится в игре после выдачи."
                                    reward = result.reward?.label
                                }
                                .onFailure { error = it.message ?: "Не удалось купить товар" }
                            busyId = null
                        }
                    },
                ) { Text("Купить", color = McColors.GreenLight) }
            },
            dismissButton = {
                TextButton(onClick = { confirm = null }, enabled = busyId == null) {
                    Text("Отмена", color = McColors.TextMuted)
                }
            },
        )
    }

    reward?.let { label ->
        AlertDialog(
            onDismissRequest = { reward = null },
            containerColor = McColors.Card,
            title = { Text("Награда", style = McText.Body14, color = McColors.Text) },
            text = { Text(label, style = McText.Body14, color = McColors.Gold) },
            confirmButton = { TextButton(onClick = { reward = null }) { Text("Забрать", color = McColors.GreenLight) } },
        )
    }
}

@Composable
private fun ProductCard(
    product: ShopProductView,
    bld: Long,
    isLoggedIn: Boolean,
    busy: Boolean,
    limitReached: Boolean,
    notEnough: Boolean,
    onBuy: () -> Unit,
) {
    val disabled = !isLoggedIn || limitReached || notEnough || busy
    McPanel(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(20.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    Modifier.size(48.dp).mcInset(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(product.icon, style = McText.Base.copy(fontSize = 24.sp), color = McColors.Text)
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        product.title.uppercase(Locale.ROOT),
                        style = McText.Body14.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.12.sp),
                        color = McColors.Text,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(product.description, style = McText.Body14, color = McColors.TextSecondary)
                }
            }
            if (product.casePrizes.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Column(
                    Modifier
                        .fillMaxWidth()
                        .border(2.dp, Color(0x66000000))
                        .background(McColors.Bg)
                        .padding(2.dp),
                ) {
                    Text(
                        "ВОЗМОЖНЫЕ ПРИЗЫ",
                        style = McText.Base.copy(
                            fontSize = 8.96.sp,
                            lineHeight = 12.sp,
                            letterSpacing = 1.25.sp,
                        ),
                        color = McColors.TextMuted,
                        modifier = Modifier.padding(bottom = 4.dp, start = 2.dp),
                    )
                    product.casePrizes.forEach { prize ->
                        Row(Modifier.fillMaxWidth().padding(horizontal = 2.dp, vertical = 1.dp)) {
                            Text(prize.label, style = McText.Base.copy(fontSize = 10.56.sp, lineHeight = 15.84.sp), color = McColors.TextSecondary, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${prize.chance.toInt()}%", style = McText.Base.copy(fontSize = 9.6.sp, lineHeight = 15.84.sp), color = McColors.TextMuted)
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Column(
                Modifier
                    .fillMaxWidth()
                    .drawBehind {
                        drawRect(Color(0x66000000), size = Size(size.width, 2.dp.toPx()))
                    }
                    .padding(top = 12.dp),
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "${product.priceBld} BLD",
                        style = McText.Base.copy(fontSize = 16.sp, lineHeight = 24.sp),
                        color = McColors.Gold,
                    )
                    product.maxPerUser?.takeIf { it > 0 }?.let {
                        Text("до $it шт.", style = McText.Body12, color = McColors.TextMuted)
                    }
                }
                Spacer(Modifier.height(8.dp))
                McButton(
                    text = when {
                        busy -> "Покупаем…"
                        !isLoggedIn -> "Войти и купить"
                        limitReached -> "Уже куплено"
                        notEnough -> "Не хватает ${product.priceBld - bld} BLD"
                        else -> "Купить"
                    },
                    onClick = onBuy,
                    primary = true,
                    enabled = !disabled,
                    modifier = Modifier.fillMaxWidth().height(32.dp),
                    style = McText.Base.copy(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.SemiBold),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                )
            }
        }
    }
}

@Composable
private fun ShopOrderRow(order: ShopOrderDto) {
    val status = STATUS_LABELS[order.status] ?: (order.status to McColors.TextMuted)
    Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("#${order.id}", style = McText.Body12, color = McColors.TextMuted)
            Spacer(Modifier.width(8.dp))
            Text(order.title, style = McText.Body14, color = McColors.Text, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.width(4.dp))
            Text("−${order.priceBld} BLD", style = McText.Body12, color = McColors.Gold)
            Spacer(Modifier.width(8.dp))
            Text(
                status.first.uppercase(Locale.ROOT),
                style = McText.Base.copy(fontSize = 9.92.sp, lineHeight = 14.sp, letterSpacing = 0.8.sp),
                color = status.second,
                maxLines = 1,
            )
        }
        Text(
            formatOrderWhen(order.createdAt),
            style = McText.Base.copy(fontSize = 9.6.sp, lineHeight = 14.sp),
            color = McColors.TextMuted,
            modifier = Modifier.padding(top = 2.dp),
        )
    }
}

/* ------------------------------------------------------------------ */
/* Services                                                            */
/* ------------------------------------------------------------------ */

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ServicesSection(onOpenMusic: () -> Unit, onOpenWallet: () -> Unit) {
    Text(
        "СЕРВИСЫ",
        style = McText.Base.copy(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.68.sp),
        color = McColors.TextSecondary,
    )
    Spacer(Modifier.height(12.dp))
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        McPanel(Modifier.fillMaxWidth()) {
            Row(Modifier.padding(20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.size(48.dp).mcInset(), contentAlignment = Alignment.Center) { Text("💿", style = McText.Base.copy(fontSize = 24.sp)) }
                Column(Modifier.weight(1f)) {
                    Text("КАСТОМНАЯ ПЛАСТИНКА", style = McText.Body14.copy(fontWeight = FontWeight.Bold), color = McColors.Text)
                    Spacer(Modifier.height(4.dp))
                    Text("Закажи свою песню в игру: пластинку выдадут в инвентарь на сервере.", style = McText.Body14, color = McColors.TextSecondary)
                    Spacer(Modifier.height(12.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text("10 BLD", style = McText.Body14, color = McColors.Gold)
                        McButton(
                            text = "К музыке",
                            onClick = onOpenMusic,
                            primary = true,
                            modifier = Modifier.width(94.dp).height(31.5.dp),
                            style = McText.Base.copy(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.SemiBold),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp),
                        )
                    }
                }
            }
        }
        McPanel(Modifier.fillMaxWidth()) {
            Row(Modifier.padding(20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.size(48.dp).mcInset(), contentAlignment = Alignment.Center) { Text("🎰", style = McText.Base.copy(fontSize = 24.sp)) }
                Column(Modifier.weight(1f)) {
                    Text("КАЗИНО-ФИШКИ", style = McText.Body14.copy(fontWeight = FontWeight.Bold), color = McColors.Text)
                    Spacer(Modifier.height(4.dp))
                    Text("Обменяй болды на фишки для столов: блэкджек, покер и дурак.", style = McText.Body14, color = McColors.TextSecondary)
                    Spacer(Modifier.height(12.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text("1 BLD = 25 фишек", style = McText.Body14, color = McColors.Gold)
                        McButton(
                            text = "В кошелёк",
                            onClick = onOpenWallet,
                            primary = true,
                            modifier = Modifier.width(109.dp).height(31.5.dp),
                            style = McText.Base.copy(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.SemiBold),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp),
                        )
                    }
                }
            }
        }
    }
}

private fun formatOrderWhen(value: String): String = runCatching {
    Instant.parse(value).atZone(ZoneId.of("Europe/Moscow")).format(SHOP_DATE)
}.getOrDefault("")
