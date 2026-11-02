package ru.alopetsiyacraft.app.ui.menu

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.alopetsiyacraft.app.R
import ru.alopetsiyacraft.app.core.net.MeDto
import ru.alopetsiyacraft.app.core.net.SessionState
import ru.alopetsiyacraft.app.ui.components.GrassBlock
import ru.alopetsiyacraft.app.ui.components.McButton
import ru.alopetsiyacraft.app.ui.components.McIconButton
import ru.alopetsiyacraft.app.ui.components.PlayerHead
import ru.alopetsiyacraft.app.ui.components.mcSurface
import ru.alopetsiyacraft.app.ui.theme.McColors
import ru.alopetsiyacraft.app.ui.theme.McText

private data class DrawerItem(
    val route: String,
    val label: String,
    val icon: Int,
)

private val SectionItems = listOf(
    DrawerItem("stats", "Статистика", R.drawable.ic_stats),
    DrawerItem("gallery", "Галерея", R.drawable.ic_gallery),
    DrawerItem("market", "Маркет", R.drawable.ic_market),
    DrawerItem("shop", "Магазин", R.drawable.ic_shop),
    DrawerItem("seasons", "Сезоны", R.drawable.ic_seasons),
)

private val AccountItems = listOf(
    DrawerItem("profile", "Мой профиль", R.drawable.ic_user),
    DrawerItem("account", "Мой аккаунт", R.drawable.ic_user),
    DrawerItem("inventory", "Инвентарь", R.drawable.ic_inventory),
    DrawerItem("wallet", "Кошелёк", R.drawable.ic_wallet),
    DrawerItem("music", "Мои аудио", R.drawable.ic_music),
    DrawerItem("friends", "Друзья", R.drawable.ic_friends),
    DrawerItem("settings", "Настройки", R.drawable.ic_settings),
)

/**
 * Right-side full-height menu, exactly like the site's mobile aside:
 * 86% width (max 384dp), 4dp left border, own "Меню" header with X.
 */
@Composable
fun MenuDrawer(
    open: Boolean,
    session: SessionState,
    me: MeDto?,
    onClose: () -> Unit,
    onNavigate: (route: String) -> Unit,
    onLogin: () -> Unit,
    onLogout: () -> Unit,
    onThemeToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(enabled = open) { onClose() }

    val progress by animateFloatAsState(
        targetValue = if (open) 1f else 0f,
        animationSpec = tween(200),
        label = "drawer",
    )
    if (progress <= 0.001f) return

    BoxWithConstraints(modifier.fillMaxSize()) {
        val width = minOf(maxWidth * 0.86f, 384.dp)
        val offset = width * (1f - progress)

        // Scrim
        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = 0.65f * progress }
                .background(Color.Black)
                .clickable(onClick = onClose),
        )

        Box(
            Modifier
                .align(Alignment.CenterEnd)
                .fillMaxHeight()
                .width(width)
                .graphicsLayer { translationX = offset.toPx() }
                .background(McColors.BgAlt)
                .drawBehind {
                    val bw = 4.dp.toPx()
                    drawRect(McColors.Border, size = androidx.compose.ui.geometry.Size(bw, size.height))
                }
                .clipToBounds(),
        ) {
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(start = 4.dp)
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical)),
            ) {
                DrawerHead(onClose = onClose)
                Column(
                    Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(12.dp),
                ) {
                    if (session.isLoggedIn) {
                        PlayerCard(
                            name = me?.nickname ?: session.user?.name.orEmpty(),
                            skinUrl = me?.skinUrl ?: session.user?.image,
                            bld = me?.bld ?: 0L,
                            onClick = { onNavigate("profile") },
                        )
                    }

                    DrawerSection(title = "Разделы") {
                        SectionItems.forEachIndexed { index, item ->
                            DrawerLink(
                                item = item,
                                showDivider = index != SectionItems.lastIndex,
                                onClick = { onNavigate(item.route) },
                            )
                        }
                    }

                    if (session.isLoggedIn) {
                        DrawerSection(title = "Аккаунт") {
                            AccountItems.forEachIndexed { index, item ->
                                DrawerLink(
                                    item = item,
                                    showDivider = index != AccountItems.lastIndex,
                                    onClick = { onNavigate(item.route) },
                                )
                            }
                        }
                    }

                    DrawerSection(title = "Оформление") {
                        ThemeRow(onClick = onThemeToggle)
                    }

                    if (session.isLoggedIn) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .background(McColors.Card)
                                .drawBehind {
                                    drawRect(McColors.Border, style = androidx.compose.ui.graphics.drawscope.Stroke(2.dp.toPx()))
                                }
                                .clickable(onClick = onLogout)
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(
                                painterResource(R.drawable.ic_logout),
                                contentDescription = null,
                                tint = McColors.Red,
                                modifier = Modifier.size(16.dp),
                            )
                            Text("Выйти", style = McText.Body14, color = McColors.Red)
                        }
                    } else {
                        McButton(
                            text = "Войти",
                            onClick = onLogin,
                            primary = true,
                            modifier = Modifier.fillMaxWidth(),
                            style = McText.Body14.copy(fontWeight = FontWeight.SemiBold),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                                horizontal = 15.2.dp,
                                vertical = 8.dp,
                            ),
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun DrawerHead(onClose: () -> Unit) {
    Column(Modifier.fillMaxWidth().background(McColors.CardAlt)) {
    Row(
        Modifier
            .fillMaxWidth()
            .drawBehind {
                val bw = 2.dp.toPx()
                drawRect(McColors.PixelHi, size = androidx.compose.ui.geometry.Size(size.width, bw))
            }
            .padding(horizontal = 14.4.dp, vertical = 9.6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(9.6.dp),
    ) {
        GrassBlock(size = 22.dp)
        Text(
            "МЕНЮ",
            style = McText.Head,
            color = McColors.Text,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Box(
            Modifier
                .size(32.dp)
                .background(McColors.Card)
                .drawBehind {
                    val bw = 2.dp.toPx()
                    drawRect(McColors.Border, style = androidx.compose.ui.graphics.drawscope.Stroke(bw))
                }
                .clickable(onClick = onClose),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painterResource(R.drawable.ic_close),
                contentDescription = "Закрыть меню",
                tint = McColors.TextSecondary,
                modifier = Modifier.size(16.dp),
            )
        }
    }
        Box(Modifier.fillMaxWidth().height(2.dp).background(McColors.Border))
    }
}

@Composable
private fun DrawerSection(title: String, content: @Composable () -> Unit) {
    Column(Modifier.padding(bottom = 16.dp)) {
        Text(
            text = title.uppercase(),
            style = McText.DrawerSection,
            color = McColors.TextMuted,
            modifier = Modifier.padding(horizontal = 8.dp),
        )
        Spacer(Modifier.height(4.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .mcSurface(flat = true, shadow = false)
                .padding(2.dp),
        ) {
            Column(Modifier.fillMaxWidth()) { content() }
        }
    }
}

@Composable
private fun DrawerLink(item: DrawerItem, showDivider: Boolean, onClick: () -> Unit) {
    Column(Modifier.fillMaxWidth()) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            painterResource(item.icon),
            contentDescription = null,
            tint = McColors.GreenLight,
            modifier = Modifier.size(16.dp),
        )
        Text(
            item.label,
            style = McText.DrawerLink,
            color = McColors.TextSecondary,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Icon(
            painterResource(R.drawable.ic_chevron_right),
            contentDescription = null,
            tint = McColors.TextMuted,
            modifier = Modifier.size(12.dp),
        )
    }
        if (showDivider) {
            Box(Modifier.fillMaxWidth().height(2.dp).background(Color(0x4D000000)))
        }
    }
}

@Composable
private fun PlayerCard(name: String, skinUrl: String?, bld: Long, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .mcSurface(flat = true, shadow = false)
            .clickable(onClick = onClick)
            .padding(2.dp)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        PlayerHead(skinUrl = skinUrl, nickname = name, size = 36.dp)
        Column(Modifier.weight(1f)) {
            Text(
                name,
                style = McText.Body14.copy(fontWeight = FontWeight.SemiBold),
                color = McColors.Text,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                formatBld(bld),
                style = McText.Body12,
                color = McColors.Gold,
                maxLines = 1,
            )
        }
        Icon(
            painterResource(R.drawable.ic_chevron_right),
            contentDescription = null,
            tint = McColors.TextMuted,
            modifier = Modifier.size(16.dp),
        )
    }
    Spacer(Modifier.height(16.dp))
}

@Composable
private fun ThemeRow(onClick: () -> Unit) {
    // Dark-only build: render the site's dark state. The row stays tappable
    // and explains the limitation instead of silently pretending to change.
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("☾", style = McText.Body14, color = McColors.Gold)
        Text(
            "Тёмная тема",
            style = McText.Body14,
            color = McColors.TextSecondary,
            modifier = Modifier.weight(1f),
        )
        Box(
            Modifier
                .size(width = 36.dp, height = 20.dp)
                .background(McColors.Green)
                .drawBehind {
                    val bw = 2.dp.toPx()
                    drawRect(McColors.Border, style = androidx.compose.ui.graphics.drawscope.Stroke(bw))
                },
            contentAlignment = Alignment.CenterStart,
        ) {
            Box(
                Modifier
                    .padding(start = 16.dp)
                    .size(14.dp)
                    .background(McColors.Text)
                    .drawBehind {
                        drawRect(McColors.Border, style = androidx.compose.ui.graphics.drawscope.Stroke(1.dp.toPx()))
                    },
            )
        }
    }
}

private fun formatBld(value: Long): String {
    val raw = value.toString()
    val sb = StringBuilder()
    for ((i, ch) in raw.withIndex()) {
        if (i > 0 && (raw.length - i) % 3 == 0) sb.append('\u00A0')
        sb.append(ch)
    }
    return "$sb BLD"
}
