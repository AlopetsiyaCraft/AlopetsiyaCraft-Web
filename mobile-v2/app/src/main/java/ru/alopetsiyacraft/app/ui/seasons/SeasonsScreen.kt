package ru.alopetsiyacraft.app.ui.seasons

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import ru.alopetsiyacraft.app.R
import ru.alopetsiyacraft.app.core.net.ChatMessageDto
import ru.alopetsiyacraft.app.core.net.GalleryPhoto
import ru.alopetsiyacraft.app.core.net.MeDto
import ru.alopetsiyacraft.app.core.net.SeasonDetailDto
import ru.alopetsiyacraft.app.core.net.SeasonDto
import ru.alopetsiyacraft.app.core.net.SessionState
import ru.alopetsiyacraft.app.ui.LocalAppContainer
import ru.alopetsiyacraft.app.ui.components.McButton
import androidx.compose.material3.Icon
import ru.alopetsiyacraft.app.ui.components.McChip
import ru.alopetsiyacraft.app.ui.components.McPanel
import ru.alopetsiyacraft.app.ui.components.McPanelHead
import ru.alopetsiyacraft.app.ui.components.SiteHeader
import ru.alopetsiyacraft.app.ui.components.mcBodyBackground
import ru.alopetsiyacraft.app.ui.components.mcInset
import ru.alopetsiyacraft.app.ui.gallery.PhotoLightbox
import ru.alopetsiyacraft.app.ui.theme.McColors
import ru.alopetsiyacraft.app.ui.theme.McText
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

enum class SeasonTab(val key: String, val label: String) {
    RESULTS("results", "ИТОГИ"),
    MAP("map", "КАРТА"),
    PHOTOS("screenshots", "ФОТО"),
    CHAT("chat", "ЧАТ"),
    BUILD("build", "СБОРКА");

    companion object {
        fun fromKey(key: String?): SeasonTab =
            entries.firstOrNull { it.key == key } ?: MAP
    }
}

private val SEASON_DATE = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale("ru"))
private val CHAT_TIME = DateTimeFormatter.ofPattern("HH:mm", Locale("ru"))

@Composable
fun SeasonsListScreen(
    vm: SeasonsViewModel,
    session: SessionState,
    me: MeDto?,
    onOpenMenu: () -> Unit,
    onNotifications: () -> Unit,
    onHome: () -> Unit,
    onOpenSeason: (Int) -> Unit,
) {
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val density = LocalDensity.current
    val shadow = Shadow(
        Color(0x8C000000),
        offset = Offset(with(density) { 3.dp.toPx() }, with(density) { 3.dp.toPx() }),
    )
    LaunchedEffect(Unit) { vm.loadList() }
    val seasons = vm.seasons

    Column(Modifier.fillMaxSize().mcBodyBackground().windowInsetsPadding(WindowInsets.statusBars)) {
        SiteHeader(session, me, onOpenMenu = onOpenMenu, onLogin = {}, onNotifications = onNotifications, onLogoClick = onHome)
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(top = 40.dp, bottom = 32.dp + navBottom),
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                Text(
                    "ВСЕ СЕЗОНЫ",
                    style = McText.Base.copy(fontSize = 30.sp, lineHeight = 28.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp, shadow = shadow),
                    color = McColors.Text,
                )
                McChip(
                    text = "ВСЕГО: ${seasons.size}",
                    style = McText.Base.copy(fontSize = 10.4.sp, lineHeight = 15.6.sp),
                    textColor = McColors.TextSecondary,
                )
            }
            Spacer(Modifier.height(24.dp))
            when {
                vm.listError != null -> Text(vm.listError ?: "", style = McText.Body14, color = McColors.Red)
                vm.loadingList && seasons.isEmpty() -> Text("Загрузка…", style = McText.Body14, color = McColors.TextMuted)
                seasons.isEmpty() -> McPanel(Modifier.fillMaxWidth()) {
                    Text("Сезоны пока не добавлены.", style = McText.Body14, color = McColors.TextMuted, modifier = Modifier.padding(24.dp))
                }
                else -> Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                    seasons.forEach { season -> SeasonCard(season, onOpen = { onOpenSeason(season.number) }) }
                }
            }
        }
    }
}

@Composable
private fun SeasonCard(season: SeasonDto, onOpen: () -> Unit) {
    McPanel(Modifier.fillMaxWidth().height(136.dp).clickable(onClick = onOpen)) {
        Column(Modifier.fillMaxSize()) {
            Box(
                Modifier.fillMaxWidth().height(8.dp)
                    .background(if (season.isActive) McColors.Green else McColors.BorderSoft),
            )
            Row(
                Modifier.fillMaxWidth().weight(1f).padding(horizontal = 24.dp, vertical = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "СЕЗОН ${season.number}",
                        style = McText.Base.copy(fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 2.4.sp),
                        color = McColors.GreenLight,
                        maxLines = 1,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        season.name,
                        style = McText.Base.copy(fontSize = 20.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold),
                        color = McColors.Text,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                McChip(
                    text = if (season.isActive) "АКТИВНЫЙ" else "АРХИВ",
                    style = McText.Base.copy(fontSize = 9.6.sp, lineHeight = 14.4.sp),
                    textColor = if (season.isActive) McColors.GreenLight else McColors.TextMuted,
                )
            }
        }
    }
}

@Composable
fun SeasonDetailScreen(
    vm: SeasonsViewModel,
    number: Int,
    tab: SeasonTab,
    session: SessionState,
    me: MeDto?,
    onOpenMenu: () -> Unit,
    onNotifications: () -> Unit,
    onHome: () -> Unit,
    onSelectTab: (SeasonTab) -> Unit,
) {
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val density = LocalDensity.current
    val shadow = Shadow(
        Color(0x8C000000),
        offset = Offset(with(density) { 3.dp.toPx() }, with(density) { 3.dp.toPx() }),
    )
    val context = LocalContext.current
    val appContainer = LocalAppContainer.current
    var lightboxIndex by remember { mutableIntStateOf(-1) }

    LaunchedEffect(number) { vm.loadDetail(number) }
    LaunchedEffect(tab, vm.detail?.id) {
        val detail = vm.detail ?: return@LaunchedEffect
        if (tab == SeasonTab.PHOTOS) vm.loadPhotos(detail.id)
        if (tab == SeasonTab.CHAT) vm.loadChat(detail.id)
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().mcBodyBackground().windowInsetsPadding(WindowInsets.statusBars)) {
            SiteHeader(session, me, onOpenMenu = onOpenMenu, onLogin = {}, onNotifications = onNotifications, onLogoClick = onHome)
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .padding(top = 32.dp, bottom = 32.dp + navBottom),
            ) {
                val detail = vm.detail
                if (detail == null) {
                    Text(
                        if (vm.detailError != null) vm.detailError!! else "Загрузка…",
                        style = McText.Body14,
                        color = if (vm.detailError != null) McColors.Red else McColors.TextMuted,
                    )
                    return@Column
                }
                Text("Сезон ${detail.number}", style = McText.Base.copy(fontSize = 14.sp, lineHeight = 20.sp), color = McColors.Green)
                Spacer(Modifier.height(4.dp))
                Text(
                    detail.name,
                    style = McText.Base.copy(fontSize = 30.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold, shadow = shadow),
                    color = McColors.Text,
                )
                Spacer(Modifier.height(32.dp))
                SeasonTabs(active = tab, onSelect = onSelectTab)
                Spacer(Modifier.height(24.dp))
                when (tab) {
                    SeasonTab.MAP -> SeasonMapTab(detail) { url -> openExternal(context, appContainer?.api?.rewriteHost(url)) }
                    SeasonTab.RESULTS -> SeasonResultsTab(detail)
                    SeasonTab.PHOTOS -> {
                        Spacer(Modifier.height(32.dp))
                        SeasonPhotosTab(vm, session.isLoggedIn) { index -> lightboxIndex = index }
                    }
                    SeasonTab.CHAT -> {
                        Spacer(Modifier.height(32.dp))
                        SeasonChatTab(vm)
                    }
                    SeasonTab.BUILD -> {
                        Spacer(Modifier.height(32.dp))
                        SeasonBuildTab(detail) { url -> openExternal(context, appContainer?.api?.rewriteHost(url)) }
                    }
                }
            }
        }
        if (lightboxIndex >= 0 && vm.photos.isNotEmpty()) {
            PhotoLightbox(
                photos = vm.photos,
                initialIndex = lightboxIndex,
                isLoggedIn = session.isLoggedIn,
                onClose = { lightboxIndex = -1 },
                onSeasonClick = {},
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SeasonTabs(active: SeasonTab, onSelect: (SeasonTab) -> Unit) {
    val widths = mapOf(
        SeasonTab.RESULTS to 79.02.dp,
        SeasonTab.MAP to 79.02.dp,
        SeasonTab.PHOTOS to 70.42.dp,
        SeasonTab.CHAT to 61.81.dp,
        SeasonTab.BUILD to 87.63.dp,
    )
    FlowRow(
        modifier = Modifier.fillMaxWidth()
            .background(McColors.CardAlt)
            .border(2.dp, McColors.Border)
            .padding(horizontal = 6.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        SeasonTab.entries.forEach { tab ->
            val selected = tab == active
            Box(
                Modifier.width(widths[tab] ?: 79.02.dp).height(33.27.dp)
                    .background(if (selected) McColors.Green else Color.Transparent)
                    .border(2.dp, if (selected) McColors.Border else Color.Transparent)
                    .clickable { onSelect(tab) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    tab.label,
                    style = McText.Base.copy(fontSize = 11.52.sp, lineHeight = 17.28.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.92.sp),
                    color = if (selected) McColors.GreenInk else McColors.TextMuted,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun SeasonMapTab(detail: SeasonDetailDto, onOpenMap: (String?) -> Unit) {
    McPanel(Modifier.fillMaxWidth().height(244.dp)) {
        Box(Modifier.fillMaxSize().padding(12.dp)) {
            Column(
                Modifier.fillMaxSize().mcInset().padding(horizontal = 24.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Box(Modifier.size(48.dp).mcInset(), contentAlignment = Alignment.Center) {
                    Icon(
                        painterResource(R.drawable.ic_map),
                        contentDescription = null,
                        tint = McColors.TextMuted,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text("Карта недоступна", style = McText.Base.copy(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold), color = McColors.TextSecondary)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Запусти Minecraft-сервер — BlueMap поднимется на порту 8100 и карта появится здесь.",
                    style = McText.Base.copy(fontSize = 12.sp, lineHeight = 16.sp),
                    color = McColors.TextMuted,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(8.dp))
                McButton(
                    text = "Открыть карту",
                    onClick = { onOpenMap(detail.mapUrl) },
                    primary = true,
                    modifier = Modifier.height(30.dp),
                    style = McText.Base.copy(fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.SemiBold),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                )
            }
        }
    }
}

@Composable
private fun SeasonResultsTab(detail: SeasonDetailDto) {
    val results = detail.results
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("ИТОГИ СЕЗОНА", style = McText.Base.copy(fontSize = 24.sp, lineHeight = 22.8.sp, fontWeight = FontWeight.Bold), color = McColors.Text)
        McChip(
            text = if (detail.isActive) "СЕЗОН ИДЁТ" else "АРХИВ",
            style = McText.Base.copy(fontSize = 9.6.sp, lineHeight = 14.4.sp),
            textColor = if (detail.isActive) McColors.GreenLight else McColors.TextMuted,
        )
    }
    Spacer(Modifier.height(20.dp))
    McPanel(Modifier.fillMaxWidth()) {
        Column {
            McPanelHead(title = "Таймлайн", right = { McChip("${results.events.size}", style = McText.Base.copy(fontSize = 9.28.sp, lineHeight = 14.sp)) })
            if (results.events.isEmpty()) {
                Text("События сезона ещё не добавлены.", style = McText.Body14, color = McColors.TextMuted, modifier = Modifier.padding(24.dp))
            } else {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    results.events.forEach { event ->
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(Modifier.size(32.dp).mcInset(), contentAlignment = Alignment.Center) { Text(event.icon ?: "📌") }
                            Column(Modifier.weight(1f)) {
                                Text(event.title, style = McText.Body14.copy(fontWeight = FontWeight.SemiBold), color = McColors.Text)
                                Text(formatSeasonDate(event.startsAt), style = McText.Base.copy(fontSize = 9.6.sp, lineHeight = 14.sp), color = McColors.GreenLight)
                                event.description?.let { Text(it, style = McText.Body12, color = McColors.TextSecondary) }
                            }
                        }
                    }
                }
            }
        }
    }
    Spacer(Modifier.height(20.dp))
    McPanel(Modifier.fillMaxWidth()) {
        Column {
            McPanelHead(title = "Награды", right = { McChip(if (results.totalRewardBld > 0) "${results.totalRewardBld} BLD" else "—", style = McText.Base.copy(fontSize = 9.28.sp, lineHeight = 14.sp)) })
            if (results.rewards.isEmpty()) {
                Text("Награды ещё не объявлены.", style = McText.Body14, color = McColors.TextMuted, modifier = Modifier.padding(24.dp))
            } else {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    results.rewards.forEach { reward ->
                        Column {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(reward.title, style = McText.Body14.copy(fontWeight = FontWeight.SemiBold), color = McColors.Text)
                                reward.place?.let { Text("$it место", style = McText.Body12, color = McColors.Gold) }
                            }
                            reward.description?.let { Text(it, style = McText.Body12, color = McColors.TextSecondary) }
                            Text(
                                listOfNotNull(
                                    reward.rewardBld.takeIf { it > 0 }?.let { "$it BLD" },
                                    reward.rewardChips.takeIf { it > 0 }?.let { "$it фишек" },
                                ).joinToString(" · "),
                                style = McText.Body12,
                                color = McColors.Gold,
                            )
                        }
                    }
                }
            }
        }
    }
    Spacer(Modifier.height(20.dp))
    McPanel(Modifier.fillMaxWidth()) {
        Column {
            McPanelHead(title = "Победители")
            if (results.winners.isEmpty()) {
                Text(
                    if (detail.isActive) "Сезон ещё идёт — итоги появятся после финала." else "Итоги сезона ещё не внесены.",
                    style = McText.Body14,
                    color = McColors.TextMuted,
                    modifier = Modifier.padding(24.dp),
                )
            } else {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    results.winners.forEach { winner ->
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("#${winner.place}", style = McText.Body12, color = if (winner.place <= 3) McColors.Gold else McColors.TextMuted)
                            Text(winner.nickname, style = McText.Body14.copy(fontWeight = FontWeight.SemiBold), color = McColors.Text, modifier = Modifier.weight(1f))
                            winner.note?.let { Text(it, style = McText.Body12, color = McColors.TextMuted) }
                            Text(
                                listOfNotNull(
                                    winner.rewardBld.takeIf { it > 0 }?.let { "$it BLD" },
                                    winner.rewardChips.takeIf { it > 0 }?.let { "$it фишек" },
                                ).joinToString(" · "),
                                style = McText.Body12,
                                color = McColors.Gold,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SeasonPhotosTab(vm: SeasonsViewModel, isLoggedIn: Boolean, onOpen: (Int) -> Unit) {
    when {
        vm.photosLoading -> Text("Загрузка…", style = McText.Body14, color = McColors.TextMuted)
        vm.photosError != null -> Text(vm.photosError ?: "", style = McText.Body14, color = McColors.Red)
        vm.photos.isEmpty() -> McPanel(Modifier.fillMaxWidth()) {
            Text("В этом сезоне пока нет фото.", style = McText.Body14, color = McColors.TextMuted, modifier = Modifier.padding(24.dp))
        }
        else -> Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            vm.photos.forEachIndexed { index, photo ->
                SeasonPhotoCard(photo, onClick = { onOpen(index) })
            }
        }
    }
}

@Composable
private fun SeasonPhotoCard(photo: GalleryPhoto, onClick: () -> Unit) {
    val outerShape = RoundedCornerShape(6.dp)
    Box(
        Modifier.fillMaxWidth().height(201.69.dp)
            .drawBehind {
                drawRoundRect(
                    color = Color(0x80000000),
                    topLeft = Offset(4.dp.toPx(), 4.dp.toPx()),
                    size = Size(size.width, size.height),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                )
            }
            .clip(outerShape)
            .background(McColors.Card)
            .border(2.dp, McColors.Border, outerShape)
            .clickable(onClick = onClick)
            .padding(8.dp),
    ) {
        Box(
            Modifier.fillMaxSize()
                .border(2.dp, McColors.Border, RoundedCornerShape(3.dp))
                .padding(2.dp),
        ) {
            AsyncImage(
                model = LocalAppContainer.current?.resolveUrl(photo.thumbUrl),
                contentDescription = photo.caption,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(3.dp)),
            )
        }
    }
}

@Composable
private fun SeasonChatTab(vm: SeasonsViewModel) {
    val density = LocalDensity.current
    when {
        vm.chatLoading -> McPanel(Modifier.fillMaxWidth()) {
            Text("Загрузка…", style = McText.Body14, color = McColors.TextMuted, modifier = Modifier.padding(24.dp))
        }
        vm.chatError != null -> McPanel(Modifier.fillMaxWidth()) {
            Text(vm.chatError ?: "", style = McText.Body14, color = McColors.Red, modifier = Modifier.padding(24.dp))
        }
        vm.chat.isEmpty() -> McPanel(Modifier.fillMaxWidth()) {
            Column(
                Modifier.fillMaxWidth().height(290.dp).padding(48.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    "💬",
                    style = McText.Base.copy(fontSize = 60.sp, lineHeight = 60.sp),
                    modifier = Modifier.height(60.dp),
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    "ПОКА НЕТ СООБЩЕНИЙ",
                    style = McText.Base.copy(
                        fontSize = 20.sp,
                        lineHeight = 19.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        shadow = Shadow(
                            Color(0x8C000000),
                            Offset(with(density) { 3.dp.toPx() }, with(density) { 3.dp.toPx() }),
                        ),
                    ),
                    color = McColors.Text,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Сообщения из чата Minecraft будут отображаться здесь.",
                    style = McText.Base.copy(fontSize = 16.sp, lineHeight = 24.sp),
                    color = McColors.TextSecondary,
                    textAlign = TextAlign.Center,
                )
            }
        }
        else -> McPanel(Modifier.fillMaxWidth()) {
            Column {
                McPanelHead(title = "Чат сезона", modifier = Modifier.height(40.375.dp))
                Column(
                    Modifier.fillMaxWidth().height(600.dp).verticalScroll(rememberScrollState()).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    vm.chat.asReversed().forEach { message -> SeasonChatRow(message) }
                }
            }
        }
    }
}

@Composable
private fun SeasonChatRow(message: ChatMessageDto) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(formatChatTime(message.createdAt), style = McText.Base.copy(fontSize = 12.sp, lineHeight = 16.sp), color = McColors.TextMuted)
        Text(message.nickname, style = McText.Body14.copy(fontWeight = FontWeight.SemiBold), color = McColors.GreenLight)
        Text(message.message, style = McText.Body14, color = McColors.TextSecondary, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun SeasonBuildTab(detail: SeasonDetailDto, onOpenUrl: (String?) -> Unit) {
    McPanel(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(32.dp)) {
            Text(
                "📦",
                style = McText.Base.copy(fontSize = 60.sp, lineHeight = 60.sp),
                modifier = Modifier.fillMaxWidth().height(60.dp),
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(16.dp))
            Text("СБОРКА ДЛЯ СЕЗОНА ${detail.number}", style = McText.Base.copy(fontSize = 20.sp, lineHeight = 19.sp, fontWeight = FontWeight.Bold), color = McColors.Text, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            Text("Скачайте сборку модов для подключения к серверу", style = McText.Base.copy(fontSize = 16.sp, lineHeight = 24.sp), color = McColors.TextSecondary, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(32.dp))
            if (!detail.modpackUrl.isNullOrBlank()) {
                McButton(
                    text = "Скачать сборку",
                    onClick = { onOpenUrl(detail.modpackUrl) },
                    primary = true,
                    modifier = Modifier.height(40.dp).align(Alignment.CenterHorizontally),
                )
            } else {
                Text("Ссылка на сборку пока не добавлена.", style = McText.Base.copy(fontSize = 16.sp, lineHeight = 24.sp), color = McColors.TextMuted, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                Spacer(Modifier.height(16.dp))
                Box(Modifier.fillMaxWidth().height(80.dp).mcInset().padding(horizontal = 16.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
                    Text("Администратор может добавить ссылку в настройках сезона", style = McText.Body14, color = McColors.TextMuted, textAlign = TextAlign.Center)
                }
            }
            Spacer(Modifier.height(32.dp))
            Box(Modifier.fillMaxWidth().height(2.dp).background(McColors.Border))
            Spacer(Modifier.height(24.dp))
            Text("Инструкция по установке:", style = McText.Base.copy(fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.32.sp), color = McColors.Text)
            Spacer(Modifier.height(12.dp))
            listOf(
                "1. Скачайте сборку по ссылке выше",
                "2. Распакуйте архив в папку с Minecraft",
                "3. Запустите Minecraft через Fabric/Forge",
                "4. Подключитесь к серверу",
            ).forEach { line ->
                Text(line, style = McText.Base.copy(fontSize = 14.sp, lineHeight = 20.sp), color = McColors.TextSecondary, modifier = Modifier.padding(bottom = 8.dp))
            }
        }
    }
}

private fun openExternal(context: android.content.Context, url: String?) {
    if (url.isNullOrBlank()) {
        Toast.makeText(context, "Карта недоступна", Toast.LENGTH_SHORT).show()
        return
    }
    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
        .onFailure { Toast.makeText(context, "Нет приложения для открытия ссылки", Toast.LENGTH_SHORT).show() }
}

private fun formatSeasonDate(iso: String): String = runCatching {
    Instant.parse(iso).atZone(ZoneId.systemDefault()).format(SEASON_DATE)
}.getOrDefault("—")

private fun formatChatTime(iso: String): String = runCatching {
    Instant.parse(iso).atZone(ZoneId.systemDefault()).format(CHAT_TIME)
}.getOrDefault("")
