package ru.alopetsiyacraft.app.ui.components

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import coil.imageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import ru.alopetsiyacraft.app.ui.LocalAppContainer
import ru.alopetsiyacraft.app.ui.theme.McColors
import ru.alopetsiyacraft.app.ui.theme.Monocraft
import kotlin.math.roundToInt

/**
 * A Minecraft head: the 8x8 face tile at (8,8) plus the 8x8 hat overlay at
 * (40,8). Drawn with nearest-neighbour filtering, inset by the frame so the
 * 8x8 sprite is never clipped.
 */
@Composable
fun PlayerHead(
    skinUrl: String?,
    nickname: String,
    size: Dp,
    modifier: Modifier = Modifier,
    border: Boolean = true,
    borderWidth: Dp = 2.dp,
) {
    val app = LocalAppContainer.current
    val absolute = app?.resolveUrl(skinUrl) ?: skinUrl
    val context = LocalContext.current
    val bitmap by produceState<ImageBitmap?>(initialValue = null, absolute) {
        value = loadSkin(context, absolute)
    }
    val inset = if (border) borderWidth else 0.dp

    Box(
        modifier = modifier
            .size(size)
            .background(if (border) McColors.Border else Color.Transparent)
            .padding(inset),
    ) {
        if (bitmap != null) {
            Canvas(Modifier.fillMaxSize()) {
                drawHead(bitmap!!)
            }
        } else {
            Box(
                Modifier.fillMaxSize().background(McColors.CardAlt),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = nickname.firstOrNull()?.uppercase() ?: "?",
                    color = McColors.TextSecondary,
                    fontFamily = Monocraft,
                    fontWeight = FontWeight.Bold,
                    fontSize = ((size.value - if (border) borderWidth.value * 2 else 0f) * 0.42f).sp,
                    lineHeight = ((size.value - if (border) borderWidth.value * 2 else 0f) * 0.42f).sp,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

private fun DrawScope.drawHead(bitmap: ImageBitmap) {
    val w = size.width.roundToInt()
    val h = size.height.roundToInt()
    if (w <= 0 || h <= 0) return
    // Face: 8x8 at (8,8) of a 64x64 skin.
    drawImage(
        image = bitmap,
        srcOffset = IntOffset(8, 8),
        srcSize = IntSize(8, 8),
        dstOffset = IntOffset(0, 0),
        dstSize = IntSize(w, h),
        filterQuality = FilterQuality.None,
    )
    // Hat: 8x8 at (40,8); transparent pixels let the face through.
    if (bitmap.width >= 48 && bitmap.height >= 16) {
        drawImage(
            image = bitmap,
            srcOffset = IntOffset(40, 8),
            srcSize = IntSize(8, 8),
            dstOffset = IntOffset(0, 0),
            dstSize = IntSize(w, h),
            filterQuality = FilterQuality.None,
        )
    }
}

private suspend fun loadSkin(context: Context, url: String?): ImageBitmap? {
    if (url.isNullOrBlank()) return null
    val request = ImageRequest.Builder(context)
        .data(url)
        .allowHardware(false)
        .build()
    val result = runCatching { context.imageLoader.execute(request) }.getOrNull()
    val drawable = (result as? SuccessResult)?.drawable ?: return null
    val bitmap: Bitmap = drawable.toBitmap(drawable.intrinsicWidth, drawable.intrinsicHeight)
    return bitmap.asImageBitmap()
}
