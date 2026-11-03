package ru.alopetsiyacraft.app.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import ru.alopetsiyacraft.app.R
import ru.alopetsiyacraft.app.core.net.WallCommentDto
import ru.alopetsiyacraft.app.ui.components.McButton
import ru.alopetsiyacraft.app.ui.components.PlayerHead
import ru.alopetsiyacraft.app.ui.components.drawInsetBorder
import ru.alopetsiyacraft.app.ui.components.mcInset
import ru.alopetsiyacraft.app.ui.theme.McColors
import ru.alopetsiyacraft.app.ui.theme.McText

@Composable
fun WallCommentComposerDialog(
    replyTo: WallCommentDto?,
    sending: Boolean,
    error: String?,
    onClose: () -> Unit,
    onSend: (String) -> Unit,
) {
    var text by remember { mutableStateOf("") }
    var focused by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current

    LaunchedEffect(Unit) {
        delay(60)
        focusRequester.requestFocus()
        keyboard?.show()
    }

    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    Box(Modifier.fillMaxSize()) {
        Box(
            Modifier
                .fillMaxSize()
                .padding(top = statusTop)
                .background(Color(0xD9000000))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onClose,
                ),
        )
        Column(
            Modifier
                .fillMaxWidth()
                .padding(top = statusTop)
                .background(McColors.BgAlt)
                .drawBehind {
                    val h = size.height
                    drawRect(
                        McColors.Border,
                        topLeft = Offset(0f, h - 2.dp.toPx()),
                        size = Size(size.width, 2.dp.toPx()),
                    )
                    drawRect(
                        Color(0x80000000),
                        topLeft = Offset(0f, h),
                        size = Size(size.width, 4.dp.toPx()),
                    )
                }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) {},
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(53.2.dp)
                    .background(McColors.CardAlt)
                    .drawBehind {
                        drawRect(McColors.PixelHi, size = Size(size.width, 2.dp.toPx()))
                        drawRect(
                            McColors.Border,
                            topLeft = Offset(0f, size.height - 2.dp.toPx()),
                            size = Size(size.width, 2.dp.toPx()),
                        )
                    }
                    .padding(horizontal = 14.4.dp, vertical = 9.6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.6.dp),
            ) {
                Text(
                    text = replyTo?.let { "Ответ ${it.authorNickname}" } ?: "Новый комментарий",
                    style = McText.Head,
                    color = McColors.Text,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    "${text.length}/500",
                    style = McText.Base.copy(fontSize = 9.92.sp, lineHeight = 14.88.sp),
                    color = McColors.TextMuted,
                )
                Box(
                    Modifier
                        .size(32.dp)
                        .background(McColors.Card)
                        .border(2.dp, McColors.Border)
                        .clickable(onClick = onClose),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painterResource(R.drawable.ic_close),
                        contentDescription = "Закрыть",
                        tint = McColors.TextSecondary,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            Column(
                Modifier
                    .padding(horizontal = 12.dp)
                    .padding(top = 12.dp, bottom = 14.dp),
            ) {
                if (replyTo != null) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                            .mcInset()
                            .padding(2.dp)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        PlayerHead(replyTo.authorSkinUrl, replyTo.authorNickname, 24.dp)
                        Text(
                            buildString {
                                append("Ответ @${replyTo.authorNickname}")
                                if (replyTo.text.isNotBlank()) {
                                    append(": «")
                                    append(replyTo.text.take(40))
                                    if (replyTo.text.length > 40) append("…")
                                    append("»")
                                }
                            },
                            style = McText.Base.copy(fontSize = 12.sp, lineHeight = 16.sp),
                            color = McColors.TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                }

                BasicTextField(
                    value = text,
                    onValueChange = { if (it.length <= 500) text = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(92.dp)
                        .focusRequester(focusRequester)
                        .onFocusChanged { focused = it.isFocused }
                        .drawBehind {
                            val bw = 2.dp.toPx()
                            if (focused) {
                                drawRect(
                                    McColors.GreenLight,
                                    topLeft = Offset(-bw, -bw),
                                    size = Size(size.width + bw * 2, size.height + bw * 2),
                                    style = Stroke(bw),
                                )
                            }
                            drawRect(McColors.BgAlt)
                            drawRect(McColors.PixelSh, Offset(bw, bw), Size(size.width - bw * 2, bw))
                            drawRect(McColors.PixelSh, Offset(bw, bw), Size(bw, size.height - bw * 2))
                            drawRect(
                                Color(0x12FFFFFF),
                                Offset(bw, size.height - bw * 2),
                                Size(size.width - bw * 2, bw),
                            )
                            drawRect(
                                Color(0x12FFFFFF),
                                Offset(size.width - bw * 2, bw),
                                Size(bw, size.height - bw * 2),
                            )
                            drawInsetBorder()
                        }
                        .padding(2.dp)
                        .padding(horizontal = 11.2.dp, vertical = 8.dp),
                    textStyle = McText.Base.copy(color = McColors.Text),
                    cursorBrush = SolidColor(McColors.Text),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { if (text.isNotBlank()) onSend(text) }),
                    decorationBox = { inner ->
                        Box(Modifier.fillMaxSize()) {
                            if (text.isEmpty()) {
                                Text(
                                    replyTo?.let { "Ответить ${it.authorNickname}…" } ?: "Написать комментарий…",
                                    style = McText.Base,
                                    color = McColors.TextMuted.copy(alpha = 0.45f),
                                )
                            }
                            inner()
                        }
                    },
                )
                if (error != null) {
                    Text(
                        error,
                        style = McText.Body12,
                        color = McColors.Red,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
                Spacer(Modifier.height(13.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    McButton(
                        text = "Отмена",
                        onClick = onClose,
                        modifier = Modifier.width(95.42.dp).height(40.dp),
                        style = McText.Body14.copy(fontWeight = FontWeight.SemiBold),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    McButton(
                        text = if (sending) "…" else "Отправить",
                        onClick = { onSend(text) },
                        primary = true,
                        enabled = !sending && text.isNotBlank(),
                        modifier = Modifier.width(125.94.dp).height(40.dp),
                        style = McText.Body14.copy(fontWeight = FontWeight.SemiBold),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    )
                }
            }
        }
    }
}
