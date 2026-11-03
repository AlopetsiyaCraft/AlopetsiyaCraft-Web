package ru.alopetsiyacraft.app.ui.notifications

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import ru.alopetsiyacraft.app.R
import ru.alopetsiyacraft.app.core.net.NotificationDto
import ru.alopetsiyacraft.app.ui.components.McErrorState
import ru.alopetsiyacraft.app.ui.components.McPanel
import ru.alopetsiyacraft.app.ui.components.McPanelHead
import ru.alopetsiyacraft.app.ui.components.mcSurface
import ru.alopetsiyacraft.app.ui.theme.McColors
import ru.alopetsiyacraft.app.ui.theme.McText
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

/** Shared notification state created once in `AppRoot` (activity scope). */
val LocalNotifications = staticCompositionLocalOf<NotificationsViewModel?> { null }

/** Opens a site-style notification link (`/profile/x`, `/shop`, …) inside the app. */
val LocalNotificationLink = staticCompositionLocalOf<(String) -> Unit> { {} }

private val PANEL_HEAD = McText.Base.copy(
    fontWeight = FontWeight.Bold,
    fontSize = 10.88.sp,
    lineHeight = 16.32.sp,
    letterSpacing = 1.088.sp,
)

private val MARK_ALL = McText.Base.copy(fontSize = 9.28.sp, lineHeight = 14.sp)

private val ITEM_TITLE = McText.Base.copy(fontSize = 14.sp, lineHeight = 19.25.sp)
private val ITEM_BODY = McText.Base.copy(fontSize = 12.sp, lineHeight = 16.sp)
private val ITEM_TIME = McText.Base.copy(fontSize = 9.28.sp, lineHeight = 14.sp)

private val WHEN_FORMAT = DateTimeFormatter.ofPattern("dd.MM, HH:mm", Locale.forLanguageTag("ru"))

/**
 * Bell in the site header. It renders the unread badge and, when the shared
 * state is available, opens the anchored panel. The fallback keeps the old
 * callback for any host that embeds [SiteHeader] without a notification store.
 */
@Composable
fun NotificationsBell(
    onFallbackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val vm = LocalNotifications.current
    if (vm == null) {
        BellButton(unread = 0, onClick = onFallbackClick, modifier = modifier)
        return
    }

    var open by remember { mutableStateOf(false) }
    Box(modifier.size(36.dp)) {
        BellButton(
            unread = vm.unread,
            onClick = {
                if (open) {
                    open = false
                } else {
                    open = true
                    // The site reloads the list every time the panel opens.
                    vm.refresh()
                }
            },
        )
        if (open) {
            NotificationsPopup(vm = vm, onDismiss = { open = false })
        }
    }
}

@Composable
private fun BellButton(
    unread: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier
            .size(36.dp)
            .mcSurface(flat = true, shadow = false)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_bell),
            contentDescription = if (unread > 0) {
                "Уведомления, непрочитанных: $unread"
            } else {
                "Уведомления"
            },
            tint = McColors.Text,
            modifier = Modifier.size(16.dp),
        )
        if (unread > 0) {
            UnreadBadge(
                count = unread,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 4.dp, y = (-4).dp),
            )
        }
    }
}

@Composable
private fun UnreadBadge(count: Int, modifier: Modifier = Modifier) {
    Box(
        modifier
            .height(16.dp)
            .widthIn(min = 16.dp)
            .background(McColors.Red)
            .border(1.dp, McColors.Border)
            .padding(horizontal = 1.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = if (count > 9) "9+" else count.toString(),
            style = McText.Base.copy(fontSize = 8.8.sp, lineHeight = 8.8.sp),
            color = Color.White,
            maxLines = 1,
        )
    }
}

/* --------------------------------------------------------------------- */
/* Anchored panel                                                        */
/* --------------------------------------------------------------------- */

@Composable
private fun NotificationsPopup(
    vm: NotificationsViewModel,
    onDismiss: () -> Unit,
) {
    val screenWidth = LocalConfiguration.current.screenWidthDp.dp
    // Keep the site's 320 dp width at 375; only shrink on narrower screens.
    val panelWidth: Dp = minOf(320.dp, (screenWidth - 16.dp).coerceAtLeast(240.dp))
    val density = LocalDensity.current
    val bottomInsetPx = WindowInsets.navigationBars.getBottom(density).toFloat()
    val provider = remember(panelWidth, density, bottomInsetPx) {
        NotificationsPositionProvider(
            panelWidthPx = with(density) { panelWidth.toPx() },
            marginPx = with(density) { 8.dp.toPx() },
            gapPx = with(density) { 8.dp.toPx() },
            bottomInsetPx = bottomInsetPx,
        )
    }

    Popup(
        popupPositionProvider = provider,
        onDismissRequest = onDismiss,
        properties = PopupProperties(focusable = true),
    ) {
        // Reserve room for the 4 dp hard shadow so the popup window does not clip it.
        Box(Modifier.padding(end = 4.dp, bottom = 4.dp)) {
            NotificationsPanel(
                vm = vm,
                width = panelWidth,
                onDismiss = onDismiss,
            )
        }
    }
}

@Composable
private fun NotificationsPanel(
    vm: NotificationsViewModel,
    width: Dp,
    onDismiss: () -> Unit,
) {
    val openLink = LocalNotificationLink.current

    McPanel(modifier = Modifier.width(width)) {
        Column(Modifier.fillMaxWidth()) {
            McPanelHead(
                title = "Уведомления",
                titleStyle = PANEL_HEAD,
                right = {
                    if (vm.unread > 0) {
                        Text(
                            text = "Прочитать все",
                            style = MARK_ALL,
                            color = McColors.GreenLight,
                            maxLines = 1,
                            modifier = Modifier.clickable { vm.markAllRead() },
                        )
                    }
                },
            )

            when {
                vm.loading && vm.items.isEmpty() -> PanelMessage("Загрузка…")
                vm.items.isEmpty() && vm.error != null -> McErrorState(
                    text = vm.error.orEmpty(),
                    onRetry = { vm.refresh() },
                    modifier = Modifier.fillMaxWidth(),
                    minHeight = 72.dp,
                )
                vm.items.isEmpty() -> PanelMessage(
                    "Пока пусто. Здесь появятся заявки, комментарии и заказы.",
                )
                else -> Column(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp)
                        .verticalScroll(rememberScrollState()),
                ) {
                    vm.items.forEachIndexed { index, item ->
                        if (index > 0) {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .height(2.dp)
                                    .background(Color(0x66000000)),
                            )
                        }
                        NotificationRow(
                            item = item,
                            onOpen = {
                                vm.markRead(item.id)
                                val link = item.link
                                if (!link.isNullOrBlank()) {
                                    onDismiss()
                                    openLink(link)
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PanelMessage(text: String) {
    Text(
        text = text,
        style = McText.Body14,
        color = McColors.TextMuted,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
    )
}

@Composable
private fun NotificationRow(item: NotificationDto, onOpen: () -> Unit) {
    val unread = item.isUnread
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (unread) Color(0x145D9C3C) else Color.Transparent)
            .clickable(onClick = onOpen)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            Modifier
                .padding(top = 4.dp)
                .size(8.dp)
                .background(typeColor(item.type)),
        )
        Column(Modifier.weight(1f)) {
            Text(
                text = item.title,
                style = ITEM_TITLE,
                color = McColors.Text,
            )
            if (!item.body.isNullOrBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = item.body,
                    style = ITEM_BODY,
                    color = McColors.TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = formatWhen(item.createdAt),
                style = ITEM_TIME,
                color = McColors.TextMuted,
                maxLines = 1,
            )
        }
        if (unread) {
            Box(
                Modifier
                    .padding(top = 4.dp)
                    .size(6.dp)
                    .background(McColors.GreenLight),
            )
        }
    }
}

private fun typeColor(type: String): Color = when (type) {
    "friend", "friend_request", "friend_accept", "shop_delivered" -> McColors.GreenLight
    "comment", "shop_refunded" -> McColors.Blue
    "shop", "currency" -> McColors.Gold
    else -> McColors.TextMuted
}

private fun formatWhen(value: String): String = runCatching {
    Instant.parse(value).atZone(ZoneId.systemDefault()).format(WHEN_FORMAT)
}.getOrDefault("")

/**
 * Right-aligned to the bell, clamped to an 8 dp screen margin. This is the
 * deliberate Android fix for the web panel, which starts 17 px off-screen at
 * 375 (the site clips "УВЕДОМЛЕНИЯ" on the left).
 */
private class NotificationsPositionProvider(
    private val panelWidthPx: Float,
    private val marginPx: Float,
    private val gapPx: Float,
    private val bottomInsetPx: Float,
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val minX = marginPx
        val maxX = (windowSize.width - panelWidthPx - marginPx).coerceAtLeast(minX)
        val x = (anchorBounds.right - panelWidthPx).coerceIn(minX, maxX)
        val below = anchorBounds.bottom + gapPx
        val maxY = (windowSize.height - popupContentSize.height - marginPx - bottomInsetPx)
            .coerceAtLeast(anchorBounds.top.toFloat())
        return IntOffset(x.roundToInt(), below.coerceAtMost(maxY).roundToInt())
    }
}
