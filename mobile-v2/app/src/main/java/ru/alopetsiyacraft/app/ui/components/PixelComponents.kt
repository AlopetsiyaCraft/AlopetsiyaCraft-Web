package ru.alopetsiyacraft.app.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.alopetsiyacraft.app.ui.theme.McColors
import ru.alopetsiyacraft.app.ui.theme.McText
import ru.alopetsiyacraft.app.ui.theme.Monocraft

/* --------------------------------------------------------------------- */
/* Surfaces                                                               */
/* --------------------------------------------------------------------- */

/** Stroke a 2dp border fully inside the layout box (CSS border-box). */
fun androidx.compose.ui.graphics.drawscope.DrawScope.drawInsetBorder(
    color: Color = McColors.Border,
    width: androidx.compose.ui.unit.Dp = 2.dp,
) {
    val w = width.toPx()
    drawRect(color, topLeft = Offset(w / 2f, w / 2f), size = Size(size.width - w, size.height - w), style = Stroke(w))
}

fun Modifier.mcSurface(flat: Boolean = false, shadow: Boolean = !flat): Modifier = drawBehind {
    val bw = 2.dp.toPx()
    val s = 4.dp.toPx()
    val w = size.width
    val h = size.height
    if (shadow && !flat) {
        drawRect(McColors.Shadow, topLeft = Offset(s, s), size = Size(w, h))
    }
    drawRect(if (flat) McColors.CardAlt else McColors.Card)
    // inset 2px 2px 0 hi
    drawRect(McColors.PixelHi, topLeft = Offset(bw, bw), size = Size(w - bw * 2, bw))
    drawRect(McColors.PixelHi, topLeft = Offset(bw, bw), size = Size(bw, h - bw * 2))
    // inset -2px -2px 0 sh
    drawRect(McColors.PixelSh, topLeft = Offset(bw, h - bw * 2), size = Size(w - bw * 2, bw))
    drawRect(McColors.PixelSh, topLeft = Offset(w - bw * 2, bw), size = Size(bw, h - bw * 2))
    drawInsetBorder()
}

/** Body background: #121212 with the site's 1px grid every 32dp. */
fun Modifier.mcBodyBackground(): Modifier = drawBehind {
    drawRect(McColors.Bg)
    val step = 32.dp.toPx()
    val line = 1.dp.toPx()
    val color = Color(0x06FFFFFF)
    var x = 0f
    while (x < size.width) {
        drawRect(color, topLeft = Offset(x, 0f), size = Size(line, size.height))
        x += step
    }
    var y = 0f
    while (y < size.height) {
        drawRect(color, topLeft = Offset(0f, y), size = Size(size.width, line))
        y += step
    }
}

fun Modifier.mcInset(): Modifier = drawBehind {
    val bw = 2.dp.toPx()
    val w = size.width
    val h = size.height
    drawRect(McColors.BgAlt)
    drawRect(McColors.PixelSh, topLeft = Offset(bw, bw), size = Size(w - bw * 2, bw))
    drawRect(McColors.PixelSh, topLeft = Offset(bw, bw), size = Size(bw, h - bw * 2))
    drawRect(Color(0x12FFFFFF), topLeft = Offset(bw, h - bw * 2), size = Size(w - bw * 2, bw))
    drawRect(Color(0x12FFFFFF), topLeft = Offset(w - bw * 2, bw), size = Size(bw, h - bw * 2))
    drawInsetBorder()
}

/** Panel in the inventory style: 2dp black border + inset bevel + hard offset shadow. */
@Composable
fun McPanel(
    modifier: Modifier = Modifier,
    flat: Boolean = false,
    shadow: Boolean = !flat,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(modifier.mcSurface(flat = flat, shadow = shadow)) {
        Box(Modifier.padding(2.dp), content = content)
    }
}

@Composable
fun McPanelHead(
    title: String,
    modifier: Modifier = Modifier,
    icon: Painter? = null,
    titleStyle: TextStyle = McText.PanelHead,
    accent: String? = null,
    accentColor: Color = McColors.GreenLight,
    right: @Composable RowScope.() -> Unit = {},
) {
    Column(modifier.fillMaxWidth().background(McColors.CardAlt)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    val bw = 2.dp.toPx()
                    drawRect(McColors.PixelHi, size = Size(size.width, bw))
                }
                .padding(horizontal = 14.4.dp, vertical = 9.6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.6.dp),
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = McColors.GreenLight, modifier = Modifier.size(16.dp))
            }
            Text(
                text = androidx.compose.ui.text.buildAnnotatedString {
                    append(title.uppercase())
                    if (!accent.isNullOrBlank()) {
                        append(" ")
                        withStyle(androidx.compose.ui.text.SpanStyle(color = accentColor)) {
                            append(accent.uppercase())
                        }
                    }
                },
                style = titleStyle,
                color = McColors.Text,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            right()
        }
        Box(Modifier.fillMaxWidth().height(2.dp).background(McColors.Border))
    }
}

@Composable
fun GrassLine(modifier: Modifier = Modifier) {
    Canvas(modifier.fillMaxWidth().height(10.dp)) {
        drawRect(McColors.Green)
        drawRect(McColors.GreenLight, size = Size(size.width, 3.dp.toPx()))
        var x = 0f
        val step = 8.dp.toPx()
        val stripe = 4.dp.toPx()
        val top = 3.dp.toPx()
        while (x < size.width) {
            drawRect(
                Color(0x2E000000),
                topLeft = Offset(x, top),
                size = Size(stripe, size.height - top - 2.dp.toPx()),
            )
            x += step
        }
        drawRect(McColors.Border, topLeft = Offset(0f, size.height - 2.dp.toPx()), size = Size(size.width, 2.dp.toPx()))
    }
}

@Composable
fun GrassBlock(size: Dp = 26.dp, modifier: Modifier = Modifier, inset: Boolean = true) {
    Canvas(modifier.size(size)) {
        val bw = 2.dp.toPx()
        val h = this.size.height
        drawRect(McColors.GreenLight, size = Size(this.size.width, h * 0.32f))
        drawRect(McColors.Green, topLeft = Offset(0f, h * 0.32f), size = Size(this.size.width, h * 0.13f))
        drawRect(McColors.Dirt, topLeft = Offset(0f, h * 0.45f), size = Size(this.size.width, h * 0.55f))
        drawInsetBorder()
        if (inset) {
            drawRect(Color(0x40FFFFFF), topLeft = Offset(bw, bw), size = Size(this.size.width - bw * 2, bw))
            drawRect(Color(0x40FFFFFF), topLeft = Offset(bw, bw), size = Size(bw, h - bw * 2))
            drawRect(Color(0x59000000), topLeft = Offset(bw, h - bw * 2), size = Size(this.size.width - bw * 2, bw))
            drawRect(Color(0x59000000), topLeft = Offset(this.size.width - bw * 2, bw), size = Size(bw, h - bw * 2))
        }
    }
}

/* --------------------------------------------------------------------- */
/* Chips, buttons, inputs                                                 */
/* --------------------------------------------------------------------- */

@Composable
fun McChip(
    text: String,
    modifier: Modifier = Modifier,
    textColor: Color = McColors.TextSecondary,
    style: TextStyle = McText.Chip,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val chipStyle = style.copy(letterSpacing = (style.fontSize.value * 0.08f + 0.45f).sp)
    Row(
        modifier = modifier
            .background(McColors.Bubble)
            .border(2.dp, McColors.Border)
            .padding(2.dp)
            .padding(horizontal = 8.dp, vertical = 2.4.dp)
            .drawBehind {
                val d = 1.dp.toPx()
                drawRect(Color(0x66000000), topLeft = Offset(size.width - d, size.height - d), size = Size(d, d))
            },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.6.dp),
    ) {
        leading?.invoke()
        Text(text = text.uppercase(), style = chipStyle, color = textColor, maxLines = 1)
        trailing?.invoke()
    }
}

@Composable
fun McChipRaw(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier = modifier
            .background(McColors.Bubble)
            .border(2.dp, McColors.Border)
            .padding(2.dp)
            .padding(horizontal = 8.dp, vertical = 2.4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.6.dp),
        content = content,
    )
}

@Composable
fun McButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    primary: Boolean = false,
    danger: Boolean = false,
    enabled: Boolean = true,
    icon: Painter? = null,
    style: TextStyle = McText.Button,
    contentPadding: PaddingValues = PaddingValues(horizontal = 15.2.dp, vertical = 8.dp),
) {
    McButtonSurface(
        onClick = onClick,
        modifier = modifier,
        primary = primary,
        danger = danger,
        enabled = enabled,
        contentPadding = contentPadding,
    ) {
        if (icon != null) {
            Icon(
                painter = icon,
                contentDescription = null,
                tint = if (primary) McColors.GreenInk else McColors.Text,
                modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text.uppercase(),
            style = style,
            color = if (primary) McColors.GreenInk else if (danger) Color.White else McColors.Text,
            textAlign = TextAlign.Center,
            maxLines = 1,
        )
    }
}

@Composable
fun McButtonSurface(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    primary: Boolean = false,
    danger: Boolean = false,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 15.2.dp, vertical = 8.dp),
    content: @Composable RowScope.() -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val active = pressed && enabled
    val shift by animateDpAsState(if (active) 2.dp else 0.dp, tween(60), label = "buttonShift")
    val bg = when {
        danger -> McColors.RedButton
        primary -> McColors.Green
        else -> McColors.CardAlt
    }
    val hi = if (primary) Color(0x47FFFFFF) else McColors.PixelHi
    val sh = if (primary) Color(0x59000000) else McColors.PixelSh

    Row(
        modifier = modifier
            .graphicsLayer {
                translationX = shift.toPx()
                translationY = shift.toPx()
                alpha = if (enabled) 1f else 0.55f
            }
            .drawBehind {
                val bw = 2.dp.toPx()
                val off = (if (active) 1.dp else 3.dp).toPx()
                val w = size.width
                val h = size.height
                drawRect(McColors.Shadow, topLeft = Offset(off, off), size = Size(w, h))
                drawRect(bg)
                drawRect(hi, topLeft = Offset(bw, bw), size = Size(w - bw * 2, bw))
                drawRect(hi, topLeft = Offset(bw, bw), size = Size(bw, h - bw * 2))
                drawRect(sh, topLeft = Offset(bw, h - bw * 2), size = Size(w - bw * 2, bw))
                drawRect(sh, topLeft = Offset(w - bw * 2, bw), size = Size(bw, h - bw * 2))
                drawInsetBorder()
            }
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                onClick = onClick,
            )
            .padding(2.dp)
            .padding(contentPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        content = content,
    )
}

@Composable
fun McIconButton(
    painter: Painter,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    iconSize: Dp = 20.dp,
    tint: Color = McColors.Text,
) {
    Box(
        modifier = modifier
            .size(size)
            .mcSurface(flat = true, shadow = false)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(painter, contentDescription, tint = tint, modifier = Modifier.size(iconSize))
    }
}

@Composable
fun McInput(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    placeholderStyle: androidx.compose.ui.text.TextStyle = McText.Base,
    isPassword: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    enabled: Boolean = true,
    onSubmit: (() -> Unit)? = null,
) {
    var focused by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp)
            .onFocusChanged { focused = it.isFocused }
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
        enabled = enabled,
        singleLine = true,
        textStyle = McText.Base.copy(color = McColors.Text),
        cursorBrush = androidx.compose.ui.graphics.SolidColor(McColors.Text),
        visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
        keyboardActions = KeyboardActions(
            onDone = {
                focusManager.clearFocus()
                onSubmit?.invoke()
            },
            onNext = { focusManager.moveFocus(androidx.compose.ui.focus.FocusDirection.Down) },
        ),
        decorationBox = { innerTextField ->
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterStart) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = placeholderStyle,
                        color = McColors.TextMuted.copy(alpha = 0.45f),
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Clip,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                innerTextField()
            }
        },
    )
}

/* --------------------------------------------------------------------- */
/* States                                                                 */
/* --------------------------------------------------------------------- */

@Composable
fun McLoadingState(
    text: String = "Загрузка…",
    modifier: Modifier = Modifier,
    minHeight: Dp = 96.dp,
) {
    Box(modifier.fillMaxWidth().height(minHeight), contentAlignment = Alignment.Center) {
        Text(text, style = McText.Body14, color = McColors.TextMuted)
    }
}

@Composable
fun McEmptyState(
    text: String,
    modifier: Modifier = Modifier,
    minHeight: Dp = 96.dp,
) {
    Box(modifier.fillMaxWidth().height(minHeight), contentAlignment = Alignment.Center) {
        Text(text, style = McText.Body14, color = McColors.TextMuted, textAlign = TextAlign.Center)
    }
}

@Composable
fun McErrorState(
    text: String,
    onRetry: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    minHeight: Dp = 96.dp,
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = text,
            style = McText.Body14,
            color = McColors.Red,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        if (onRetry != null) {
            Spacer(Modifier.height(12.dp))
            McButton(text = "Повторить", onClick = onRetry)
        }
    }
}
