package ru.alopetsiyacraft.app.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.alopetsiyacraft.app.R
import ru.alopetsiyacraft.app.core.net.MeDto
import ru.alopetsiyacraft.app.core.net.SessionState
import ru.alopetsiyacraft.app.ui.theme.McColors
import ru.alopetsiyacraft.app.ui.theme.McText

/**
 * Site header at 375px: 10px grass strip, a 60px row and a 2px bottom border.
 * The caller places it inside the safe area.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SiteHeader(
    session: SessionState,
    me: MeDto?,
    onOpenMenu: () -> Unit,
    onLogin: () -> Unit,
    onNotifications: () -> Unit = {},
    onLogoClick: () -> Unit = {},
    onLogoLongClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val titleShadow = Shadow(
        color = McColors.Border.copy(alpha = 0.55f),
        offset = Offset(with(density) { 2.dp.toPx() }, with(density) { 2.dp.toPx() }),
    )
    val title = buildAnnotatedString {
        withStyle(SpanStyle(color = McColors.Text)) { append("АЛОПЕЦИЯ") }
        withStyle(SpanStyle(color = McColors.GreenLight)) { append("КРАФТ") }
    }

    val loggedIn = session.isLoggedIn
    val rowHeight = if (loggedIn) 68.dp else 60.dp

    Column(modifier.fillMaxWidth()) {
        GrassLine()
        Box(
            Modifier
                .fillMaxWidth()
                .height(rowHeight + 2.dp)
                .background(McColors.BgAlt.copy(alpha = 0.95f))
                .drawBehind {
                    val h = 2.dp.toPx()
                    drawRect(McColors.Border, topLeft = Offset(0f, size.height - h), size = Size(size.width, h))
                },
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(rowHeight)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    Modifier.combinedClickable(onClick = onLogoClick, onLongClick = onLogoLongClick),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    GrassBlock(26.dp)
                    Text(
                        text = title,
                        style = McText.Base.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.8.sp,
                            lineHeight = 16.8.sp,
                            letterSpacing = 1.0.sp,
                            shadow = titleShadow,
                        ),
                        maxLines = 1,
                    )
                }

                if (loggedIn) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            Modifier
                                .size(36.dp)
                                .mcSurface(flat = true, shadow = false)
                                .combinedClickable(onClick = onNotifications),
                            contentAlignment = Alignment.Center,
                        ) {
                            androidx.compose.material3.Icon(
                                painterResource(R.drawable.ic_bell),
                                contentDescription = "Уведомления",
                                tint = McColors.Text,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                        Row(
                            Modifier
                                .size(width = 48.dp, height = 44.dp)
                                .mcSurface(flat = true, shadow = false)
                                .combinedClickable(onClick = onOpenMenu)
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            PlayerHead(
                                skinUrl = me?.skinUrl ?: session.user?.image,
                                nickname = session.user?.name ?: "?",
                                size = 28.dp,
                                border = false,
                            )
                        }
                    }
                } else {
                    McIconButton(
                        painter = painterResource(R.drawable.ic_menu),
                        contentDescription = "Открыть меню",
                        onClick = onOpenMenu,
                        size = 36.dp,
                        iconSize = 20.dp,
                    )
                }
            }
        }
    }
}
