package ru.alopetsiyacraft.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import coil.compose.AsyncImage
import ru.alopetsiyacraft.app.R
import ru.alopetsiyacraft.app.ui.LocalAppContainer
import ru.alopetsiyacraft.app.core.net.AchievementDto
import ru.alopetsiyacraft.app.core.net.ChatMessageDto
import ru.alopetsiyacraft.app.core.net.MeDto
import ru.alopetsiyacraft.app.core.net.MobileSummary
import ru.alopetsiyacraft.app.core.net.PlayerDto
import ru.alopetsiyacraft.app.core.net.SeasonDto
import ru.alopetsiyacraft.app.core.net.SessionState
import ru.alopetsiyacraft.app.ui.components.GrassLine
import ru.alopetsiyacraft.app.ui.components.McButton
import ru.alopetsiyacraft.app.ui.components.McChip
import ru.alopetsiyacraft.app.ui.components.McChipRaw
import ru.alopetsiyacraft.app.ui.components.McEmptyState
import ru.alopetsiyacraft.app.ui.components.McErrorState
import ru.alopetsiyacraft.app.ui.components.McInput
import ru.alopetsiyacraft.app.ui.components.McLoadingState
import ru.alopetsiyacraft.app.ui.components.McPanel
import ru.alopetsiyacraft.app.ui.components.McPanelHead
import ru.alopetsiyacraft.app.ui.components.PlayerHead
import ru.alopetsiyacraft.app.ui.components.ProfileColors
import ru.alopetsiyacraft.app.ui.components.SiteHeader
import ru.alopetsiyacraft.app.ui.components.mcHeroBackground
import ru.alopetsiyacraft.app.ui.components.mcInset
import ru.alopetsiyacraft.app.ui.components.drawInsetBorder
import ru.alopetsiyacraft.app.ui.components.mcSurface
import ru.alopetsiyacraft.app.ui.theme.McColors
import ru.alopetsiyacraft.app.ui.theme.McText
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

private val RU_DATE = DateTimeFormatter.ofPattern("d MMMM yyyy 'г.'", Locale("ru"))

@Composable
fun HomeScreen(
    vm: HomeViewModel,
    session: SessionState,
    me: MeDto?,
    onOpenMenu: () -> Unit,
    onLogin: () -> Unit,
    onRegister: () -> Unit,
    onNotifications: () -> Unit,
    onNavigate: (String) -> Unit,
    onLogoLongClick: () -> Unit,
    onOpenMap: () -> Unit,
) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    Column(Modifier.fillMaxSize().background(McColors.Bg).imePadding()) {
        SiteHeader(
            session = session,
            me = me,
            onOpenMenu = onOpenMenu,
            onLogin = onLogin,
            onNotifications = onNotifications,
            onLogoClick = { scope.launch { listState.animateScrollToItem(0) } },
            onLogoLongClick = onLogoLongClick,
        )
        LazyColumn(state = listState, modifier = Modifier.fillMaxSize()) {
            item(key = "hero") {
                Hero(summary = vm.summary.data, onMapClick = onOpenMap)
            }
            item(key = "join") {
                JoinSection(
                    address = vm.summary.data?.serverAddress ?: "192.168.0.187:25565",
                    modifier = Modifier.padding(horizontal = 16.dp).padding(top = 40.dp, bottom = 48.dp),
                )
            }
            item(key = "body") {
                Column(Modifier.padding(horizontal = 16.dp).padding(bottom = 56.dp)) {
                    MapPanel()
                    Spacer(Modifier.height(24.dp))
                    ChatPanel(
                        state = vm.chat,
                        isLoggedIn = session.isLoggedIn,
                        onLogin = onLogin,
                        onRetry = { vm.load() },
                        onSend = { vm.sendChat(it) },
                    )
                    // Chat wrapper has mb-6 and the grid itself has gap-6 on the
                    // site, so the gap before the side column is 48 dp.
                    Spacer(Modifier.height(48.dp))
                    SeasonPanel(
                        season = activeSeason(vm.seasons.data),
                        summary = vm.summary.data,
                        loading = vm.seasons.loading,
                    )
                    Spacer(Modifier.height(24.dp))
                    PlayersPanel(
                        state = vm.players,
                        onRetry = { vm.load() },
                        onPlayerClick = { onNavigate("profile/${it.nickname}") },
                    )
                    Spacer(Modifier.height(24.dp))
                    AchievementsPanel(
                        state = vm.achievements,
                        onRetry = { vm.load() },
                    )
                }
            }
            item(key = "footer") { Footer() }
        }
    }
}

/* --------------------------------------------------------------------- */
/* Hero                                                                   */
/* --------------------------------------------------------------------- */

@Composable
private fun Hero(summary: MobileSummary?, onMapClick: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .mcHeroBackground(),
    ) {
        HeroContent(summary = summary, onMapClick = onMapClick)
        Box(Modifier.fillMaxWidth().height(2.dp).background(McColors.Border))
    }
}

@Composable
private fun HeroContent(summary: MobileSummary?, onMapClick: () -> Unit) {
    val density = LocalDensity.current
    val h1Shadow = Shadow(
        color = Color(0x8C000000),
        offset = Offset(with(density) { 3.dp.toPx() }, with(density) { 3.dp.toPx() }),
    )
    val season = summary?.season
    val online = summary?.online ?: 0

    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 48.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            McChip(
                text = if (online > 0) "В СЕТИ: $online" else "СЕРВЕР ОНЛАЙН",
                textColor = McColors.GreenLight,
                style = McText.Chip.copy(fontSize = 10.4.sp, lineHeight = 15.6.sp),
                leading = { Box(Modifier.size(8.dp).background(McColors.GreenLight)) },
            )
            McChip(
                text = "Сезон ${season ?: 4}",
                textColor = McColors.Gold,
                style = McText.Chip.copy(fontSize = 10.4.sp, lineHeight = 15.6.sp),
            )
            McChip(
                text = "Java 1.21.1",
                textColor = McColors.TextSecondary,
                style = McText.Chip.copy(fontSize = 10.4.sp, lineHeight = 15.6.sp),
            )
        }

        Spacer(Modifier.height(16.dp))
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = McColors.Text)) { append("АЛОПЕЦИЯ") }
                withStyle(SpanStyle(color = McColors.GreenLight)) { append("КРАФТ") }
            },
            style = McText.H1.copy(fontSize = 30.4.sp, letterSpacing = 1.216.sp, shadow = h1Shadow),
            modifier = Modifier.fillMaxWidth().height(28.88.dp),
            maxLines = 1,
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = "Уютный Minecraft-сервер для своих: выживание, сезоны, ивенты, музыка из пластинок и живая карта мира. Заходи — место найдётся.",
            style = McText.Base.copy(lineHeight = 26.sp),
            color = McColors.TextSecondary,
        )
        Spacer(Modifier.height(24.dp))
        ServerIp(address = summary?.serverAddress ?: "192.168.0.187:25565")
        Spacer(Modifier.height(12.dp))
        McButton(
            text = "Карта мира",
            onClick = onMapClick,
            icon = painterResource(R.drawable.ic_map),
            modifier = Modifier.fillMaxWidth().height(36.dp),
        )
        Spacer(Modifier.height(40.dp))
        SummaryPanel(summary)
    }
}

@Composable
private fun ServerIp(address: String) {
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }
    LaunchedEffect(copied) {
        if (copied) {
            delay(1800)
            copied = false
        }
    }
    Row(
        Modifier
            .fillMaxWidth()
            .mcSurface(flat = true, shadow = false)
            .height(47.17.dp)
            .clickable {
                clipboard.setText(AnnotatedString(address))
                copied = true
            }
            .padding(2.dp)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        McChip(text = "IP", textColor = McColors.GreenLight, style = McText.SmallLabel.copy(fontWeight = FontWeight.Normal))
        Text(
            address,
            style = McText.Body14,
            color = McColors.Text,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (copied) {
            Text("СКОПИРОВАНО", style = McText.Body10, color = McColors.GreenLight)
        } else {
            Icon(
                painterResource(R.drawable.ic_copy),
                contentDescription = "Копировать IP",
                tint = McColors.TextMuted,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
private fun SummaryPanel(summary: MobileSummary?) {
    McPanel(
        modifier = Modifier.fillMaxWidth(),
        content = {
            Column(Modifier.padding(16.dp)) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        "СВОДКА СЕРВЕРА",
                        style = McText.TinyLabel.copy(fontWeight = FontWeight.Bold),
                        color = McColors.TextMuted,
                        modifier = Modifier.weight(1f),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(Modifier.size(8.dp).background(McColors.Red))
                        Box(Modifier.size(8.dp).background(McColors.Gold))
                        Box(Modifier.size(8.dp).background(McColors.Green))
                    }
                }
                Box(Modifier.fillMaxWidth().height(2.dp).background(Color(0x80000000)))
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCell("Игроков", summary?.totalPlayers ?: 0, McColors.GreenLight, Modifier.weight(1f))
                    StatCell("Сейчас в сети", summary?.online ?: 0, McColors.Gold, Modifier.weight(1f))
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCell("Достижений", summary?.totalAchievements ?: 0, McColors.Blue, Modifier.weight(1f))
                    StatCell("Сезонов", summary?.season ?: 0, McColors.Text, Modifier.weight(1f))
                }
                Spacer(Modifier.height(16.dp))
                Column(
                    Modifier
                        .fillMaxWidth()
                        .mcInset()
                        .padding(2.dp)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                ) {
                    Text(
                        "СТАТУС",
                        style = McText.Base.copy(fontSize = 9.92.sp, lineHeight = 14.88.sp, letterSpacing = 1.59.sp),
                        color = McColors.TextMuted,
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(Modifier.size(8.dp).background(McColors.GreenLight))
                        Text("Сервер принимает игроков", style = McText.Body14, color = McColors.GreenLight, maxLines = 1)
                    }
                }
            }
        },
    )
}

@Composable
private fun StatCell(label: String, value: Int, tone: Color, modifier: Modifier = Modifier) {
    Column(
        modifier
            .mcInset()
            .padding(2.dp)
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Text(
            label.uppercase(),
            style = McText.Base.copy(fontSize = 9.6.sp, lineHeight = 14.4.sp, letterSpacing = 1.34.sp),
            color = McColors.TextMuted,
            maxLines = 1,
        )
        Text(formatInt(value), style = McText.StatValue, color = tone, maxLines = 1)
    }
}

/* --------------------------------------------------------------------- */
/* Join                                                                   */
/* --------------------------------------------------------------------- */

@Composable
private fun JoinSection(address: String, modifier: Modifier = Modifier) {
    McPanel(modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth()) {
            McPanelHead(
                title = "Как зайти на сервер",
                icon = painterResource(R.drawable.ic_sparkle),
            )
            val steps = listOf(
                Triple("1", "Открой Minecraft", "Java Edition 1.21.1, любой лаунчер."),
                Triple("2", "Добавь сервер", "«Сетевая игра» → «Добавить сервер» и вставь IP."),
                Triple("3", "Заходи в игру", "Ник — как на сайте, чтобы видеть статистику и профиль."),
            )
            steps.forEachIndexed { index, (n, title, text) ->
                if (index > 0) {
                    Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0x80000000)))
                }
                Row(
                    Modifier
                        .fillMaxWidth()
                        .background(McColors.Card)
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        Modifier
                            .size(32.dp)
                            .background(McColors.Green)
                            .drawBehind { drawInsetBorder() },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(n, style = McText.Base.copy(fontWeight = FontWeight.Bold), color = McColors.GreenInk)
                    }
                    Column(Modifier.weight(1f)) {
                        Text(
                            title.uppercase(),
                            style = McText.Body14.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.12.sp),
                            color = McColors.Text,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(text, style = McText.Body14.copy(lineHeight = 19.25.sp, letterSpacing = (-0.22).sp), color = McColors.TextSecondary)
                    }
                }
            }
            Box(Modifier.fillMaxWidth().height(2.dp).background(McColors.Border))
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(McColors.CardAlt)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    "АДРЕС СЕРВЕРА",
                    style = McText.Base.copy(fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.6.sp),
                    color = McColors.TextMuted,
                )
                McChip(
                    text = address,
                    textColor = McColors.Text,
                    style = McText.Chip,
                    leading = { Box(Modifier.size(8.dp).background(McColors.GreenLight)) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

/* --------------------------------------------------------------------- */
/* Map                                                                    */
/* --------------------------------------------------------------------- */

@Composable
private fun MapPanel() {
    McPanel(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth()) {
            McPanelHead(
                title = "Карта мира",
                icon = painterResource(R.drawable.ic_map),
                right = {
                    McChip(
                        text = "BlueMap",
                        textColor = McColors.TextSecondary,
                        style = McText.SmallLabel.copy(fontWeight = FontWeight.Bold),
                    )
                },
            )
            Box(Modifier.padding(12.dp).fillMaxWidth()) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .mcInset()
                        .padding(2.dp)
                        .padding(horizontal = 24.dp, vertical = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        Modifier
                            .size(48.dp)
                            .mcSurface(flat = true, shadow = false),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painterResource(R.drawable.ic_map),
                            contentDescription = null,
                            tint = McColors.TextMuted,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("Карта недоступна", style = McText.Body14.copy(fontWeight = FontWeight.SemiBold), color = McColors.TextSecondary)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Запусти Minecraft-сервер — BlueMap поднимется на порту 8100 и карта появится здесь.",
                        style = McText.Base.copy(fontSize = 12.sp, lineHeight = 16.sp),
                        color = McColors.TextMuted,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

/* --------------------------------------------------------------------- */
/* Chat                                                                   */
/* --------------------------------------------------------------------- */

@Composable
private fun ChatPanel(
    state: SectionState<List<ChatMessageDto>>,
    isLoggedIn: Boolean,
    onLogin: () -> Unit,
    onRetry: () -> Unit,
    onSend: suspend (String) -> Boolean,
) {
    var draft by remember { mutableStateOf("") }
    var sending by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    McPanel(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth()) {
            McPanelHead(
                title = "Чат сервера",
                modifier = Modifier.height(44.36.dp),
                icon = painterResource(R.drawable.ic_chat),
                right = {
                    McChip(
                        text = "LIVE",
                        textColor = McColors.GreenLight,
                        style = McText.SmallLabel.copy(fontWeight = FontWeight.Bold),
                        leading = { Box(Modifier.size(6.dp).background(McColors.GreenLight)) },
                    )
                },
            )
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(320.dp)
                    .padding(12.dp),
            ) {
                when {
                    state.loading -> McLoadingState(modifier = Modifier.fillMaxSize(), minHeight = 320.dp)
                    state.error != null -> McErrorState(state.error, onRetry, Modifier.fillMaxSize(), minHeight = 320.dp)
                    state.data.isNullOrEmpty() -> McEmptyState("Пока нет сообщений", Modifier.fillMaxSize(), minHeight = 320.dp)
                    else -> ChatMessages(state.data)
                }
            }
            Box(Modifier.fillMaxWidth().height(2.dp).background(McColors.Border))
            if (isLoggedIn) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(70.dp)
                        .background(McColors.CardAlt)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    McInput(
                        value = draft,
                        onValueChange = { draft = it },
                        placeholder = "Написать сообщение…",
                        placeholderStyle = McText.Base.copy(letterSpacing = 0.8.sp),
                        modifier = Modifier.weight(1f),
                        imeAction = androidx.compose.ui.text.input.ImeAction.Send,
                        onSubmit = {
                            if (!sending && draft.isNotBlank()) {
                                sending = true
                                scope.launch {
                                    val ok = onSend(draft)
                                    if (ok) draft = ""
                                    sending = false
                                }
                            }
                        },
                    )
                    McButton(
                        text = if (sending) "…" else "Отправить",
                        onClick = {
                            if (!sending && draft.isNotBlank()) {
                                sending = true
                                scope.launch {
                                    val ok = onSend(draft)
                                    if (ok) draft = ""
                                    sending = false
                                }
                            }
                        },
                        primary = true,
                        enabled = !sending && draft.isNotBlank(),
                        modifier = Modifier.width(128.56.dp).height(44.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(
                            horizontal = 8.dp,
                            vertical = 6.dp,
                        ),
                    )
                }
            } else {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(66.dp)
                        .background(McColors.CardAlt)
                        .padding(12.dp)
                        .clickable(onClick = onLogin),
                ) {
                    Text(
                        buildAnnotatedString {
                            withStyle(SpanStyle(color = McColors.TextSecondary)) { append("Чтобы писать сообщения, ") }
                            withStyle(SpanStyle(color = McColors.GreenLight, fontWeight = FontWeight.SemiBold)) { append("войдите") }
                            withStyle(SpanStyle(color = McColors.TextSecondary)) { append(" или ") }
                            withStyle(SpanStyle(color = McColors.GreenLight, fontWeight = FontWeight.SemiBold)) { append("зарегистрируйтесь") }
                        },
                        style = McText.Body14,
                    )
                }
            }
        }
    }
}

@Composable
private fun ChatMessages(messages: List<ChatMessageDto>) {
    val shown = remember(messages) { messages.takeLast(30) }
    val listState = rememberLazyListState()
    var autoFollow by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        if (shown.isNotEmpty()) listState.scrollToItem(shown.lastIndex)
    }
    LaunchedEffect(listState, shown.size) {
        snapshotFlow { listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index }
            .collect { last ->
                if (last != null) autoFollow = last >= shown.lastIndex - 1
            }
    }
    LaunchedEffect(shown.lastOrNull()?.id) {
        if (autoFollow && shown.isNotEmpty()) {
            listState.animateScrollToItem(shown.lastIndex)
        }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(shown, key = { it.id }) { msg -> ChatRow(msg) }
    }
}

@Composable
private fun ChatRow(msg: ChatMessageDto) {
    val system = msg.nickname == "System"
    val nickColor = ProfileColors.nickColor(msg.nickColor)
    val frameColor = ProfileColors.frameColor(msg.frame)
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(
            Modifier
                .padding(top = 2.dp)
                .then(
                    if (frameColor != null) Modifier.drawBehind {
                        val o = 2.dp.toPx()
                        drawRect(
                            color = frameColor,
                            topLeft = Offset(-o, -o),
                            size = androidx.compose.ui.geometry.Size(size.width + o * 2, size.height + o * 2),
                            style = androidx.compose.ui.graphics.drawscope.Stroke(o),
                        )
                    } else Modifier
                ),
        ) {
            PlayerHead(
                skinUrl = msg.skinUrl,
                nickname = msg.nickname,
                size = 30.dp,
            )
        }
        Column(Modifier.weight(1f)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Bottom) {
                Text(
                    msg.nickname.uppercase(),
                    style = McText.Body12.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp),
                    color = if (system) McColors.Gold else (nickColor ?: McColors.GreenLight),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                Text(
                    formatTime(msg.createdAt),
                    style = McText.Base.copy(fontSize = 10.sp, lineHeight = 15.sp),
                    color = McColors.TextMuted,
                )
            }
            Spacer(Modifier.height(4.dp))
            Box(
                Modifier
                    .background(if (system) Color(0x1FF2C94C) else McColors.Bubble)
                    .drawBehind { drawInsetBorder() }
                    .padding(2.dp)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
            ) {
                Text(
                    msg.message,
                    style = McText.Body14.copy(lineHeight = 19.25.sp),
                    color = if (system) McColors.Gold else McColors.TextSecondary,
                )
            }
        }
    }
}

private fun formatTime(iso: String): String = runCatching {
    val instant = Instant.parse(iso)
    val time = instant.atZone(ZoneId.systemDefault())
    String.format(Locale("ru"), "%02d:%02d", time.hour, time.minute)
}.getOrDefault("")

/* --------------------------------------------------------------------- */
/* Season                                                                 */
/* --------------------------------------------------------------------- */

@Composable
private fun SeasonPanel(season: SeasonDto?, summary: MobileSummary?, loading: Boolean) {
    McPanel(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth()) {
            McPanelHead(
                title = "Текущий сезон",
                icon = painterResource(R.drawable.ic_star),
                right = {
                    Text(
                        "ПОДРОБНЕЕ →",
                        style = McText.Base.copy(fontSize = 9.6.sp, lineHeight = 14.4.sp, letterSpacing = 0.58.sp),
                        color = McColors.TextMuted,
                    )
                },
            )
            if (loading) {
                McLoadingState(minHeight = 220.dp)
                return@Column
            }
            Box(Modifier.padding(12.dp).clipToBounds()) {
                Text(
                    text = "${season?.number ?: summary?.season ?: 4}",
                    style = McText.Base.copy(fontSize = 96.sp, lineHeight = 96.sp, fontWeight = FontWeight.Bold),
                    color = McColors.GreenLight.copy(alpha = 0.08f),
                    modifier = Modifier.align(Alignment.TopEnd).offset(x = 8.dp, y = (-28).dp),
                )
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        McChip(
                            text = "Сезон ${season?.number ?: summary?.season ?: 4}",
                            textColor = McColors.GreenLight,
                            style = McText.Base.copy(fontSize = 9.6.sp, lineHeight = 14.4.sp, letterSpacing = 0.77.sp),
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Box(Modifier.size(8.dp).background(McColors.GreenLight))
                            Text(
                                "ИДЁТ",
                                style = McText.Base.copy(fontSize = 9.6.sp, lineHeight = 14.4.sp, letterSpacing = 0.77.sp),
                                color = McColors.TextMuted,
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        season?.name ?: "АлопецияКрафт Сезон 4",
                        style = McText.Base.copy(fontSize = 18.sp, lineHeight = 22.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.36.sp),
                        color = McColors.Text,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SeasonStat("Старт", formatStart(season?.createdAt), McColors.Text, Modifier.weight(1f))
                        SeasonStat("Длится", "${seasonDays(season?.createdAt)} дн", McColors.Gold, Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(8.dp))
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .mcInset()
                            .padding(2.dp)
                            .padding(8.dp),
                    ) {
                        Text(
                            "НАИГРАНО ВСЕГО",
                            style = McText.Base.copy(fontSize = 9.6.sp, lineHeight = 14.4.sp, letterSpacing = 0.77.sp),
                            color = McColors.TextMuted,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            formatPlayTime(totalTicks(summary)),
                            style = McText.Base.copy(fontSize = 24.sp, lineHeight = 24.sp, fontWeight = FontWeight.Bold),
                            color = McColors.Gold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SeasonStat(label: String, value: String, tone: Color, modifier: Modifier = Modifier) {
    Column(
        modifier
            .mcInset()
            .padding(2.dp)
            .padding(horizontal = 8.dp, vertical = 6.dp),
    ) {
        Text(
            label.uppercase(),
            style = McText.Base.copy(fontSize = 9.6.sp, lineHeight = 14.4.sp, letterSpacing = 0.77.sp),
            color = McColors.TextMuted,
        )
        Spacer(Modifier.height(2.dp))
        Text(value, style = McText.Base.copy(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.SemiBold), color = tone)
    }
}

private fun activeSeason(seasons: List<SeasonDto>?): SeasonDto? {
    if (seasons.isNullOrEmpty()) return null
    return seasons.firstOrNull { it.isActive } ?: seasons.maxByOrNull { it.number }
}

private fun seasonDays(createdAt: String?): Long {
    if (createdAt.isNullOrBlank()) return 1
    return runCatching {
        val start = Instant.parse(createdAt).atZone(ZoneId.systemDefault()).toLocalDate()
        ChronoUnit.DAYS.between(start, LocalDate.now()).coerceAtLeast(1)
    }.getOrDefault(1)
}

private fun formatStart(createdAt: String?): String {
    if (createdAt.isNullOrBlank()) return "—"
    return runCatching {
        Instant.parse(createdAt).atZone(ZoneId.systemDefault()).format(RU_DATE)
    }.getOrDefault("—")
}

private fun totalTicks(summary: MobileSummary?): Long {
    return summary?.players?.sumOf { it.playTime } ?: 0L
}

private fun formatPlayTime(ticks: Long): String {
    val hours = ticks / (20.0 * 3600.0)
    if (!hours.isFinite() || hours <= 0) return "0 ч"
    val rounded: Double = if (hours >= 100) Math.round(hours).toDouble() else Math.round(hours * 10) / 10.0
    return "${formatDouble(rounded)} ч"
}

private fun formatDouble(value: Double): String {
    val text = if (value % 1.0 == 0.0) value.toLong().toString() else String.format(Locale.US, "%.1f", value)
    return text.replace('.', ',')
}

/* --------------------------------------------------------------------- */
/* Players                                                                */
/* --------------------------------------------------------------------- */

@Composable
private fun PlayersPanel(
    state: SectionState<List<PlayerDto>>,
    onRetry: () -> Unit,
    onPlayerClick: (PlayerDto) -> Unit,
) {
    val players = state.data.orEmpty().sortedWith(
        compareBy<PlayerDto> {
            when (it.status) {
                "server" -> 0
                "site" -> 1
                else -> 2
            }
        }.thenBy { it.nickname.lowercase() },
    )
    val online = players.count { it.status != "offline" }
    McPanel(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth()) {
            McPanelHead(
                title = "Игроки",
                accent = players.size.toString(),
                icon = painterResource(R.drawable.ic_friends),
                right = {
                    McChip(
                        text = if (online > 0) "$online в сети" else "никого",
                        textColor = McColors.GreenLight,
                        style = McText.SmallLabel.copy(fontWeight = FontWeight.Bold),
                    )
                },
            )
            Box(Modifier.heightIn(max = 320.dp)) {
                when {
                    state.loading -> McLoadingState(minHeight = 88.dp)
                    state.error != null -> McErrorState(state.error, onRetry, minHeight = 88.dp)
                    players.isEmpty() -> McEmptyState("Пока нет игроков", minHeight = 88.dp)
                    else -> Column(
                        Modifier
                            .heightIn(max = 320.dp)
                            .verticalScroll(rememberScrollState())
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        players.forEach { player ->
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .padding(horizontal = 2.dp)
                                    .clickable { onPlayerClick(player) }
                                    .padding(horizontal = 6.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                PlayerHead(player.skinUrl, player.nickname, 32.dp)
                                Text(
                                    player.nickname,
                                    style = McText.Body14,
                                    color = if (player.status == "offline") McColors.TextMuted else McColors.Text,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Box(
                                    Modifier.size(10.dp).background(
                                        when (player.status) {
                                            "server" -> McColors.GreenLight
                                            "site" -> McColors.Green
                                            else -> Color(0xFF555555)
                                        }
                                    ),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/* --------------------------------------------------------------------- */
/* Achievements                                                           */
/* --------------------------------------------------------------------- */

@Composable
private fun AchievementsPanel(state: SectionState<List<AchievementDto>>, onRetry: () -> Unit) {
    McPanel(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth()) {
            McPanelHead(title = "Достижения", icon = painterResource(R.drawable.ic_star))
            Box(Modifier.fillMaxWidth().height(170.dp)) {
                when {
                    state.loading -> McLoadingState(modifier = Modifier.fillMaxSize(), minHeight = 170.dp)
                    state.error != null -> McErrorState(state.error, onRetry, Modifier.fillMaxSize(), minHeight = 170.dp)
                    state.data.isNullOrEmpty() -> McEmptyState("Пока нет достижений", Modifier.fillMaxSize(), minHeight = 170.dp)
                    else -> AchievementLanes(state.data)
                }
            }
        }
    }
}

@Composable
private fun AchievementLanes(items: List<AchievementDto>) {
    val lanes = remember(items) {
        val buckets = List(3) { mutableListOf<AchievementDto>() }
        items.forEachIndexed { index, item -> buckets[index % 3].add(item) }
        buckets
    }
    Column(
        Modifier
            .fillMaxSize()
            .background(McColors.Card)
            .clipToBounds(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Spacer(Modifier.height(8.dp))
        lanes.forEachIndexed { index, laneItems ->
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val repeated = remember(laneItems) { buildList {
                    repeat(3) { laneItems.forEach { add(it) } }
                } }
                repeated.forEach { item ->
                    AchievementCard(item)
                }
            }
        }
        Spacer(Modifier.height(2.dp))
    }
}

@Composable
private fun AchievementCard(item: AchievementDto) {
    val color = when (item.frame) {
        "goal" -> McColors.Gold
        "challenge" -> Color(0xFFA855F7)
        else -> McColors.GreenLight
    }
    val app = LocalAppContainer.current
    val iconUrl = remember(item.icon) {
        val parts = item.icon?.split(":", limit = 2)
        if (parts != null && parts.size == 2 && parts[0].isNotBlank() && parts[1].isNotBlank()) {
            val path = parts[1].split("/").filter { it.isNotBlank() }.joinToString("/") { java.net.URLEncoder.encode(it, "UTF-8") }
            app?.resolveUrl("/api/mc-icon/${parts[0]}/$path")
        } else null
    }
    Row(
        Modifier
            .width(224.dp)
            .drawBehind {
                val bw = 2.dp.toPx()
                val w = size.width
                val h = size.height
                drawRect(McColors.CardAlt)
                drawRect(McColors.PixelHi, topLeft = Offset(bw, bw), size = androidx.compose.ui.geometry.Size(w - bw * 2, bw))
                drawRect(McColors.PixelSh, topLeft = Offset(bw, h - bw * 2), size = androidx.compose.ui.geometry.Size(w - bw * 2, bw))
                drawRect(McColors.PixelSh, topLeft = Offset(w - bw * 2, bw), size = androidx.compose.ui.geometry.Size(bw, h - bw * 2))
                drawInsetBorder()
                if (item.frame == "goal" || item.frame == "challenge") {
                    drawRect(color, size = androidx.compose.ui.geometry.Size(4.dp.toPx(), h))
                }
            }
            .padding(2.dp)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        PlayerHead(item.skinUrl, item.nickname, 26.dp)
        Column(Modifier.weight(1f)) {
            Text(
                item.nickname,
                style = McText.Base.copy(fontSize = 10.88.sp, lineHeight = 13.59.sp, fontWeight = FontWeight.SemiBold),
                color = color,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                item.title,
                style = McText.Base.copy(fontSize = 12.sp, lineHeight = 15.sp),
                color = McColors.TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (iconUrl != null) {
            Box(
                Modifier
                    .size(28.dp)
                    .background(McColors.Bg)
                    .drawBehind { drawInsetBorder(width = 1.dp) },
                contentAlignment = Alignment.Center,
            ) {
                AsyncImage(
                    model = iconUrl,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    contentScale = ContentScale.Fit,
                )
            }
        }
    }
}

/* --------------------------------------------------------------------- */
/* Footer                                                                 */
/* --------------------------------------------------------------------- */

@Composable
private fun Footer() {
    Column(
        Modifier
            .fillMaxWidth()
            .background(McColors.BgAlt),
    ) {
        Box(Modifier.fillMaxWidth().height(2.dp).background(McColors.Border))
        GrassLine()
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("© ${LocalDate.now().year} АлопецияКрафт", style = McText.Body14, color = McColors.TextMuted)
            Text(
                "Не является официальным продуктом Minecraft. Не одобрено Mojang AB.",
                style = McText.Body12,
                color = McColors.TextMuted,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/* --------------------------------------------------------------------- */
/* Utils                                                                  */
/* --------------------------------------------------------------------- */

private fun formatInt(value: Int): String {
    val raw = value.toString()
    val sb = StringBuilder()
    for ((i, ch) in raw.withIndex()) {
        if (i > 0 && (raw.length - i) % 3 == 0) sb.append('\u00A0')
        sb.append(ch)
    }
    return sb.toString()
}
