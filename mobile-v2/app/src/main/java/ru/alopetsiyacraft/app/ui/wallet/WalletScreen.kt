package ru.alopetsiyacraft.app.ui.wallet

import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import ru.alopetsiyacraft.app.R
import ru.alopetsiyacraft.app.core.net.MeDto
import ru.alopetsiyacraft.app.core.net.MobileWalletEntryDto
import ru.alopetsiyacraft.app.core.net.SessionState
import ru.alopetsiyacraft.app.ui.components.GrassLine
import ru.alopetsiyacraft.app.ui.components.McButton
import ru.alopetsiyacraft.app.ui.components.McPanel
import ru.alopetsiyacraft.app.ui.components.SiteHeader
import ru.alopetsiyacraft.app.ui.components.drawInsetBorder
import ru.alopetsiyacraft.app.ui.components.mcBodyBackground
import ru.alopetsiyacraft.app.ui.components.mcInset
import ru.alopetsiyacraft.app.ui.components.mcSurface
import ru.alopetsiyacraft.app.ui.theme.McColors
import ru.alopetsiyacraft.app.ui.theme.McText
import kotlin.math.abs

private val CONTENT_HORIZONTAL = 16.dp

@Composable
fun WalletScreen(
    vm: WalletViewModel,
    session: SessionState,
    sessionReady: Boolean,
    me: MeDto?,
    onOpenMenu: () -> Unit,
    onNotifications: () -> Unit,
    onHome: () -> Unit,
    onLogin: () -> Unit,
) {
    val density = LocalDensity.current
    val titleShadow = Shadow(
        color = Color(0x8C000000),
        offset = Offset(with(density) { 3.dp.toPx() }, with(density) { 3.dp.toPx() }),
    )

    LaunchedEffect(sessionReady, session.isLoggedIn) {
        when {
            sessionReady && session.isLoggedIn -> vm.ensureLoaded()
            sessionReady -> vm.reset()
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
            onLogin = onLogin,
            onNotifications = onNotifications,
            onLogoClick = onHome,
        )

        when {
            !sessionReady -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Загрузка…", style = McText.Body14, color = McColors.TextMuted)
            }
            !session.isLoggedIn -> WalletGuestContent(
                titleShadow = titleShadow,
                onLogin = onLogin,
                onHome = onHome,
            )
            else -> WalletLoggedContent(
                vm = vm,
                titleShadow = titleShadow,
            )
        }
    }
}

@Composable
private fun WalletLoggedContent(vm: WalletViewModel, titleShadow: Shadow) {
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val pageScroll = rememberScrollState()

    Column(
        Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(pageScroll)
            .padding(horizontal = CONTENT_HORIZONTAL)
            .padding(top = 32.dp, bottom = 32.dp + navBottom),
    ) {
        WalletTitleBlock(titleShadow)
        Spacer(Modifier.height(20.dp))

        val state = vm.state
        when {
            state == null -> WalletLoadingPanel(vm)
            else -> {
                BalanceCards(state)
                Spacer(Modifier.height(24.dp))
                ExchangePanel(vm)
                Spacer(Modifier.height(20.dp))
                HistoryPanel(vm)
                vm.error?.let {
                    Spacer(Modifier.height(12.dp))
                    Text(it, style = McText.Body12, color = McColors.Red)
                }
            }
        }
    }
}

@Composable
private fun WalletGuestContent(
    titleShadow: Shadow,
    onLogin: () -> Unit,
    onHome: () -> Unit,
) {
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val pageScroll = rememberScrollState()

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(pageScroll)
            .padding(horizontal = CONTENT_HORIZONTAL)
            .padding(top = 32.dp, bottom = 32.dp + navBottom),
    ) {
        WalletTitleBlock(titleShadow)
        Spacer(Modifier.height(20.dp))
        McPanel(Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth()) {
                GrassLine()
                WalletPanelHead(title = "Вход в аккаунт")
                Column(Modifier.padding(24.dp)) {
                    Text(
                        "Кошелёк доступен только после входа. Войди, чтобы видеть балансы, историю операций и обменивать болды на фишки.",
                        style = McText.Body14,
                        color = McColors.TextSecondary,
                    )
                    Spacer(Modifier.height(20.dp))
                    McButton(
                        text = "Войти",
                        onClick = onLogin,
                        primary = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(20.dp))
                    Box(Modifier.fillMaxWidth().height(2.dp).background(Color(0x66000000)))
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "← На главную",
                        style = McText.Body12,
                        color = McColors.TextMuted,
                        modifier = Modifier.clickable(onClick = onHome),
                    )
                }
            }
        }
    }
}

@Composable
private fun WalletTitleBlock(shadow: Shadow) {
    Column(Modifier.fillMaxWidth()) {
        Box(Modifier.height(28.5.dp)) {
            Text(
                "КОШЕЛЁК",
                style = McText.Base.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 30.sp,
                    lineHeight = 28.5.sp,
                    letterSpacing = 1.2.sp,
                    shadow = shadow,
                ),
                color = McColors.Text,
                maxLines = 1,
                overflow = TextOverflow.Visible,
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            "Болды — для покупок на сайте. Фишки — для казино в Minecraft.",
            style = McText.Body14,
            color = McColors.TextSecondary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.height(40.dp),
        )
    }
}

@Composable
private fun WalletLoadingPanel(vm: WalletViewModel) {
    val failed = !vm.loading && vm.error != null
    Box(
        Modifier
            .fillMaxWidth()
            .mcInset()
            .padding(vertical = 40.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (failed) vm.error.orEmpty() else "Загрузка…",
                style = McText.Body14,
                color = if (failed) McColors.Red else McColors.TextMuted,
            )
            if (failed) {
                Spacer(Modifier.height(12.dp))
                McButton(text = "Повторить", onClick = vm::retry)
            }
        }
    }
}

/* ------------------------------------------------------------------ */
/* Balances                                                            */
/* ------------------------------------------------------------------ */

@Composable
private fun BalanceCards(state: WalletState) {
    Column(Modifier.fillMaxWidth()) {
        BalanceCard(
            label = "Болды",
            value = state.bld,
            unit = "BLD",
            valueColor = McColors.GreenLight,
            note = "Покупки на сайте: пластинки и не только.",
            noteLines = 2,
            height = 156.dp,
        )
        Spacer(Modifier.height(16.dp))
        BalanceCard(
            label = "Фишки",
            value = state.chips,
            unit = "фишек",
            valueColor = McColors.Gold,
            note = "Казино на сервере — только за фишки.",
            noteLines = 1,
            height = 140.dp,
        )
    }
}

@Composable
private fun BalanceCard(
    label: String,
    value: Long,
    unit: String,
    valueColor: Color,
    note: String,
    noteLines: Int,
    height: androidx.compose.ui.unit.Dp,
) {
    McPanel(Modifier.fillMaxWidth().height(height)) {
        Column(Modifier.fillMaxWidth().padding(20.dp)) {
            Row(
                Modifier.height(28.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier.size(28.dp).mcSurface(flat = true, shadow = false),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_coin),
                        contentDescription = null,
                        tint = valueColor,
                        modifier = Modifier.size(16.dp),
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    label.uppercase(),
                    style = McText.Base.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.2.sp,
                        lineHeight = 16.8.sp,
                        letterSpacing = 1.568.sp,
                    ),
                    color = McColors.TextMuted,
                    maxLines = 1,
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.height(32.dp)) {
                Text(
                    formatWalletAmount(value),
                    style = McText.Base.copy(fontSize = 30.sp, lineHeight = 30.sp),
                    color = valueColor,
                    maxLines = 1,
                    modifier = Modifier.alignByBaseline(),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    unit,
                    style = McText.Body14,
                    color = McColors.TextMuted,
                    maxLines = 1,
                    modifier = Modifier.alignByBaseline(),
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                note,
                style = McText.Body12,
                color = McColors.TextMuted,
                maxLines = noteLines,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.height(if (noteLines > 1) 32.dp else 16.dp),
            )
        }
    }
}

/* ------------------------------------------------------------------ */
/* Converter                                                           */
/* ------------------------------------------------------------------ */

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ExchangePanel(vm: WalletViewModel) {
    val preview = vm.preview
    val direction = vm.direction
    var amountFocused by remember { mutableStateOf(false) }
    var converterSize by remember { mutableStateOf(IntSize.Zero) }
    val bringRequester = remember { BringIntoViewRequester() }
    val density = LocalDensity.current
    val imeBottom = WindowInsets.ime.getBottom(density)
    // The IME inset excludes the navigation-bar strip that the keyboard also covers.
    val extraBottomPx = WindowInsets.navigationBars.getBottom(density) + with(density) { 12.dp.roundToPx() }

    LaunchedEffect(amountFocused, imeBottom, converterSize) {
        if (amountFocused && imeBottom > 0 && converterSize.height > 0) {
            delay(120)
            bringRequester.bringIntoView(
                Rect(
                    left = 0f,
                    top = 0f,
                    right = converterSize.width.toFloat(),
                    bottom = converterSize.height.toFloat() + extraBottomPx,
                ),
            )
        }
    }

    McPanel(
        Modifier
            .fillMaxWidth()
            .onGloballyPositioned { converterSize = it.size }
            .bringIntoViewRequester(bringRequester),
    ) {
        Column(Modifier.fillMaxWidth()) {
            WalletPanelHead(title = "Конвертер")
            Column(Modifier.fillMaxWidth().padding(20.dp)) {
                Text(
                    "1 BLD = 25 фишек. Обратно — целыми пачками по 25 фишек.",
                    style = McText.Body14,
                    color = McColors.TextMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.height(40.dp),
                )
                Spacer(Modifier.height(16.dp))
                Row(
                    Modifier.fillMaxWidth().height(37.27.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    DirectionButton(
                        text = "БОЛДЫ → ФИШКИ",
                        selected = direction == WalletDirection.BLD_TO_CHIPS,
                        activeColor = McColors.Green,
                        activeTextColor = McColors.GreenInk,
                        onClick = { vm.selectDirection(WalletDirection.BLD_TO_CHIPS) },
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                    )
                    DirectionButton(
                        text = "ФИШКИ → БОЛДЫ",
                        selected = direction == WalletDirection.CHIPS_TO_BLD,
                        activeColor = McColors.Gold,
                        activeTextColor = Color(0xFF1A1400),
                        onClick = { vm.selectDirection(WalletDirection.CHIPS_TO_BLD) },
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                    )
                }
                Spacer(Modifier.height(16.dp))
                Row(
                    Modifier.fillMaxWidth().height(42.84.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "СКОЛЬКО",
                        style = McText.Base.copy(
                            fontSize = 11.2.sp,
                            lineHeight = 16.sp,
                            letterSpacing = 0.56.sp,
                        ),
                        color = McColors.TextMuted,
                        maxLines = 1,
                        modifier = Modifier.width(56.19.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    WalletAmountInput(
                        value = vm.amount,
                        onValueChange = vm::updateAmount,
                        placeholder = if (direction == WalletDirection.BLD_TO_CHIPS) "10" else "100",
                        onSubmit = vm::submit,
                        onFocusChanged = { amountFocused = it },
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                    )
                }
                if (preview != null) {
                    Spacer(Modifier.height(12.dp))
                    PreviewLine(preview)
                }
                Spacer(Modifier.height(12.dp))
                McButton(
                    text = if (vm.busy) "…" else "Обменять",
                    onClick = vm::submit,
                    primary = true,
                    enabled = vm.valid && !vm.busy,
                    modifier = Modifier.width(104.14.dp).height(36.dp),
                    style = McText.Base.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        letterSpacing = 0.72.sp,
                    ),
                    contentPadding = PaddingValues(horizontal = 15.2.dp, vertical = 8.dp),
                )
                vm.exchangeError?.let {
                    Spacer(Modifier.height(12.dp))
                    Text(it, style = McText.Body14, color = McColors.Red)
                }
                vm.exchangeSuccess?.let {
                    Spacer(Modifier.height(12.dp))
                    Text(it, style = McText.Body14, color = McColors.GreenLight)
                }
            }
        }
    }
}

@Composable
private fun DirectionButton(
    text: String,
    selected: Boolean,
    activeColor: Color,
    activeTextColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier
            .background(if (selected) activeColor else McColors.Bg)
            .border(2.dp, McColors.Border)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text,
            style = McText.Base.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 11.52.sp,
                lineHeight = 17.28.sp,
                letterSpacing = 0.9216.sp,
            ),
            color = if (selected) activeTextColor else McColors.TextSecondary,
            maxLines = 1,
        )
    }
}

@Composable
private fun WalletAmountInput(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    onSubmit: () -> Unit,
    onFocusChanged: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var focused by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .onFocusChanged {
                focused = it.isFocused
                onFocusChanged(it.isFocused)
            }
            .drawBehind {
                val bw = 2.dp.toPx()
                val w = size.width
                val h = size.height
                if (focused) {
                    drawRect(
                        McColors.GreenLight,
                        topLeft = Offset(-bw, -bw),
                        size = Size(w + bw * 2, h + bw * 2),
                        style = Stroke(bw),
                    )
                }
                drawRect(McColors.BgAlt)
                drawRect(McColors.PixelSh, topLeft = Offset(bw, bw), size = Size(w - bw * 2, bw))
                drawRect(McColors.PixelSh, topLeft = Offset(bw, bw), size = Size(bw, h - bw * 2))
                drawRect(Color(0x12FFFFFF), topLeft = Offset(bw, h - bw * 2), size = Size(w - bw * 2, bw))
                drawRect(Color(0x12FFFFFF), topLeft = Offset(w - bw * 2, bw), size = Size(bw, h - bw * 2))
                drawInsetBorder()
            }
            .padding(2.dp)
            .padding(horizontal = 11.2.dp, vertical = 8.dp),
        singleLine = true,
        textStyle = McText.Base.copy(
            fontSize = 16.sp,
            lineHeight = 22.857.sp,
            color = McColors.Text,
        ),
        cursorBrush = SolidColor(McColors.Text),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number,
            imeAction = ImeAction.Done,
        ),
        keyboardActions = KeyboardActions(
            onDone = {
                focusManager.clearFocus()
                onSubmit()
            },
        ),
        decorationBox = { innerTextField ->
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterStart) {
                if (value.isEmpty()) {
                    Text(
                        placeholder,
                        style = McText.Base.copy(fontSize = 16.sp, lineHeight = 22.857.sp),
                        color = McColors.TextMuted.copy(alpha = 0.45f),
                        maxLines = 1,
                    )
                }
                innerTextField()
            }
        },
    )
}

@Composable
private fun PreviewLine(preview: WalletPreview) {
    Text(
        buildAnnotatedString {
            withStyle(SpanStyle(color = McColors.TextSecondary)) {
                append(preview.label)
                append(": ")
            }
            withStyle(SpanStyle(color = McColors.Text, fontWeight = FontWeight.Bold)) {
                append(formatWalletAmount(preview.value))
            }
            withStyle(SpanStyle(color = McColors.TextSecondary)) {
                append(" ")
                append(preview.unit)
            }
        },
        style = McText.Body14,
    )
}

/* ------------------------------------------------------------------ */
/* History                                                             */
/* ------------------------------------------------------------------ */

@Composable
private fun HistoryPanel(vm: WalletViewModel) {
    val state = vm.state ?: return
    val entries = state.entries

    McPanel(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth()) {
            WalletPanelHead(
                title = "История операций",
                accent = "последние ${entries.size}",
            )
            if (entries.isEmpty()) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(108.dp)
                        .padding(24.dp),
                ) {
                    Text(
                        "Операций пока нет. Здесь появятся покупки, бонусы и обмены.",
                        style = McText.Body14,
                        color = McColors.TextMuted,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            } else {
                entries.forEachIndexed { index, entry ->
                    HistoryRow(entry = entry, divider = index < entries.lastIndex)
                }
                if (vm.totalPages > 1) {
                    PaginationFooter(vm, entries.size, state.total)
                }
            }
        }
    }
}

@Composable
private fun HistoryRow(entry: MobileWalletEntryDto, divider: Boolean) {
    val positive = entry.amount >= 0
    val unit = if (entry.currency == "bld") "BLD" else "фишек"
    val amountText = (if (positive) "+" else "−") +
        formatWalletAmount(abs(entry.amount)) +
        " " + unit

    Column(
        Modifier
            .fillMaxWidth()
            .drawBehind {
                if (divider) {
                    drawRect(
                        Color(0x66000000),
                        topLeft = Offset(0f, size.height - 2.dp.toPx()),
                        size = Size(size.width, 2.dp.toPx()),
                    )
                }
            },
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 12.dp, top = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                entry.reason.ifBlank { "Операция" },
                style = McText.Body14,
                color = McColors.Text,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(12.dp))
            Text(
                amountText,
                style = McText.Body14,
                color = if (positive) McColors.GreenLight else McColors.Red,
                maxLines = 1,
            )
            Spacer(Modifier.width(12.dp))
            Text(
                "баланс ${formatWalletAmount(entry.balanceAfter)}",
                style = McText.Base.copy(fontSize = 9.92.sp, lineHeight = 14.88.sp),
                color = McColors.TextMuted,
                maxLines = 1,
            )
        }
        Text(
            formatWalletDate(entry.createdAt),
            style = McText.Base.copy(fontSize = 9.6.sp, lineHeight = 14.4.sp),
            color = McColors.TextMuted,
            maxLines = 1,
            modifier = Modifier.padding(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 10.dp),
        )
    }
}

@Composable
private fun PaginationFooter(vm: WalletViewModel, shown: Int, total: Int) {
    Column(Modifier.fillMaxWidth()) {
        Box(Modifier.fillMaxWidth().height(2.dp).background(Color(0x66000000)))
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val from = vm.page * vm.pageSize + 1
            val to = vm.page * vm.pageSize + shown
            Text(
                "$from–$to из $total",
                style = McText.Base.copy(fontSize = 9.6.sp, lineHeight = 14.4.sp),
                color = McColors.TextMuted,
                maxLines = 1,
                modifier = Modifier.weight(1f),
            )
            McButton(
                text = "Назад",
                onClick = { vm.goToPage(vm.page - 1) },
                enabled = vm.canGoBack,
                style = McText.Base.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 9.6.sp,
                    lineHeight = 14.4.sp,
                    letterSpacing = 0.5.sp,
                ),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
            )
            Spacer(Modifier.width(8.dp))
            McButton(
                text = "Вперёд",
                onClick = { vm.goToPage(vm.page + 1) },
                enabled = vm.canGoForward,
                style = McText.Base.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 9.6.sp,
                    lineHeight = 14.4.sp,
                    letterSpacing = 0.5.sp,
                ),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
            )
        }
    }
}

/* ------------------------------------------------------------------ */
/* Panel head                                                          */
/* ------------------------------------------------------------------ */

@Composable
private fun WalletPanelHead(title: String, accent: String? = null) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(40.38.dp)
            .background(McColors.CardAlt)
            .drawBehind {
                drawRect(McColors.PixelHi, size = Size(size.width, 2.dp.toPx()))
                drawRect(
                    McColors.Border,
                    topLeft = Offset(0f, size.height - 2.dp.toPx()),
                    size = Size(size.width, 2.dp.toPx()),
                )
            },
    ) {
        Row(
            Modifier
                .fillMaxSize()
                .padding(start = 14.4.dp, end = 14.4.dp, top = 9.6.dp, bottom = 11.6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.6.dp),
        ) {
            Text(
                title.uppercase(),
                style = McText.Base.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.8.sp,
                    lineHeight = 19.2.sp,
                    letterSpacing = 1.28.sp,
                ),
                color = McColors.Text,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (accent != null) {
                Text(
                    accent,
                    style = McText.Base.copy(
                        fontSize = 9.6.sp,
                        lineHeight = 14.4.sp,
                        letterSpacing = 0.sp,
                    ),
                    color = McColors.TextMuted,
                    maxLines = 1,
                )
            }
        }
    }
}
