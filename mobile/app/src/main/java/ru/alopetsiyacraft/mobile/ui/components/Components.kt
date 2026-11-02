package ru.alopetsiyacraft.mobile.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import coil.imageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import ru.alopetsiyacraft.mobile.data.Api
import ru.alopetsiyacraft.mobile.data.HeadTransformation
import ru.alopetsiyacraft.mobile.ui.theme.Bg
import ru.alopetsiyacraft.mobile.ui.theme.BgAlt
import ru.alopetsiyacraft.mobile.ui.theme.Card
import ru.alopetsiyacraft.mobile.ui.theme.CardAlt
import ru.alopetsiyacraft.mobile.ui.theme.Dirt
import ru.alopetsiyacraft.mobile.ui.theme.Green
import ru.alopetsiyacraft.mobile.ui.theme.GreenLight
import ru.alopetsiyacraft.mobile.ui.theme.Line
import ru.alopetsiyacraft.mobile.ui.theme.Muted
import ru.alopetsiyacraft.mobile.ui.theme.Red
import ru.alopetsiyacraft.mobile.ui.theme.TextMain
import ru.alopetsiyacraft.mobile.ui.theme.TextSecondary
import kotlin.random.Random

@Composable
fun StarryBackground(content: @Composable () -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    0f to Color(0xFF101410),
                    0.55f to Bg,
                    1f to Color(0xFF17210F),
                )
            )
            .drawWithCache {
                val random = Random(7)
                val stars = List(110) {
                    Triple(
                        random.nextFloat() * size.width,
                        random.nextFloat() * size.height,
                        if (random.nextFloat() > 0.86f) 1.7f else 1f,
                    )
                }
                onDrawBehind {
                    stars.forEach { (x, y, radius) ->
                        drawCircle(Color(0xFF2C372C), radius, Offset(x, y))
                    }
                }
            }
    ) {
        content()
    }
}

@Composable
fun LogoBlock(size: Int = 22) {
    Column(Modifier.size(size.dp).border(2.dp, Line)) {
        Box(Modifier.fillMaxWidth().weight(1f).background(Green))
        Box(Modifier.fillMaxWidth().weight(1f).background(Dirt))
    }
}

@Composable
fun PixelButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Box(
        modifier
            .border(2.dp, Line)
            .background(if (enabled) Green else CardAlt)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text.uppercase(),
            color = if (enabled) Color(0xFF0F1A08) else Muted,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            maxLines = 1,
        )
    }
}

@Composable
fun Chip(text: String, dot: Color? = null) {
    Row(
        Modifier.border(2.dp, Line).background(BgAlt).padding(horizontal = 6.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (dot != null) {
            Box(Modifier.size(7.dp).background(dot))
            Spacer(Modifier.width(5.dp))
        }
        Text(text.uppercase(), color = TextSecondary, fontSize = 9.sp, maxLines = 1)
    }
}

@Composable
fun McPanel(
    title: String? = null,
    modifier: Modifier = Modifier,
    accent: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier.fillMaxWidth().border(2.dp, Line).background(Card)) {
        if (accent) Box(Modifier.fillMaxWidth().height(4.dp).background(Green))
        if (title != null) {
            Text(
                title.uppercase(),
                color = TextSecondary,
                fontSize = 11.sp,
                letterSpacing = 1.2.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BgAlt)
                    .padding(horizontal = 10.dp, vertical = 9.dp),
            )
            Box(Modifier.fillMaxWidth().height(2.dp).background(Line))
        }
        Column(Modifier.padding(10.dp), content = content)
    }
}

@Composable
fun StatCell(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Column(
        modifier.border(2.dp, Line).background(CardAlt).padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Text(label.uppercase(), color = Muted, fontSize = 9.sp, maxLines = 1)
        Spacer(Modifier.height(2.dp))
        Text(value, color = color, fontWeight = FontWeight.Bold, fontSize = 22.sp)
    }
}

@Composable
fun ErrorLine(message: String?) {
    if (!message.isNullOrBlank()) {
        Text(message, color = Red, fontSize = 10.sp, modifier = Modifier.padding(top = 6.dp))
    }
}

@Composable
fun LoadingBox() {
    Box(Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = GreenLight, strokeWidth = 2.dp)
    }
}

@Composable
fun EmptyLine(text: String) {
    Text(text, color = Muted, fontSize = 10.sp, modifier = Modifier.padding(vertical = 6.dp))
}

@Composable
fun HeadAvatar(path: String?, size: Int = 24, label: String? = null) {
    val context = LocalContext.current
    val url = Api.absolute(context, path)
    val px = with(LocalDensity.current) { (size - 4).dp.roundToPx() }.coerceAtLeast(1)

    var image by remember(url) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(url) {
        image = null
        if (url != null) {
            val request = ImageRequest.Builder(context)
                .data(url)
                .allowHardware(false)
                .transformations(HeadTransformation())
                .build()
            val result = context.imageLoader.execute(request)
            val drawable = (result as? SuccessResult)?.drawable
            if (drawable != null) image = drawable.toBitmap().asImageBitmap()
        }
    }

    Box(
        Modifier.size(size.dp).border(2.dp, Line).background(CardAlt).padding(2.dp),
        contentAlignment = Alignment.Center,
    ) {
        val bitmap = image
        if (bitmap != null) {
            Canvas(Modifier.fillMaxSize()) {
                drawImage(bitmap, dstSize = IntSize(px, px), filterQuality = FilterQuality.None)
            }
        } else if (!label.isNullOrBlank()) {
            Text(
                label.take(1).uppercase(),
                color = Muted,
                fontSize = (size * 0.45).sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
fun PlayerRow(nickname: String, subtitle: String, skinUrl: String?, online: Boolean = false) {
    Row(Modifier.fillMaxWidth().padding(vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
        HeadAvatar(skinUrl, 24, nickname)
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Text(nickname, color = TextMain, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, color = Muted, fontSize = 9.sp)
        }
        if (online) Box(Modifier.size(8.dp).background(GreenLight))
    }
}
