package ru.alopetsiyacraft.app.ui.components

import android.graphics.Bitmap
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.util.LruCache
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp

/**
 * The hero/login night sky from globals.css: vertical night gradient, a green
 * horizon glow and six repeating star layers. The bitmap is rendered once per
 * size and cached, never regenerated per frame and never randomized.
 */
object StarfieldCache {
    private val cache = LruCache<String, ImageBitmap>(6)

    fun get(width: Int, height: Int, density: Float): ImageBitmap {
        val key = "$width:$height:$density"
        cache.get(key)?.let { return it }
        val bitmap = render(width, height, density)
        cache.put(key, bitmap)
        return bitmap
    }

    private fun render(width: Int, height: Int, density: Float): ImageBitmap {
        val w = width.coerceAtLeast(1)
        val h = height.coerceAtLeast(1)
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(bitmap)

        val bg = Paint(Paint.ANTI_ALIAS_FLAG)
        bg.shader = LinearGradient(
            0f, 0f, 0f, h.toFloat(),
            intArrayOf(0xFF0B1410.toInt(), 0xFF101B13.toInt(), 0xFF17251A.toInt()),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP,
        )
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bg)

        val glow = Paint(Paint.ANTI_ALIAS_FLAG)
        glow.shader = RadialGradient(
            w / 2f,
            h * 1.20f,
            maxOf(w, h) * 0.85f,
            intArrayOf(0x595D9C3C, 0x005D9C3C),
            floatArrayOf(0f, 1f),
            Shader.TileMode.CLAMP,
        )
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), glow)

        val dot = Paint(Paint.ANTI_ALIAS_FLAG)
        val radius = 1.2f * density
        val layers = listOf(
            Layer(0.12f, 0.24f, 220f, 0.90f),
            Layer(0.32f, 0.68f, 180f, 0.55f),
            Layer(0.54f, 0.16f, 260f, 0.70f),
            Layer(0.72f, 0.52f, 200f, 0.50f),
            Layer(0.88f, 0.30f, 240f, 0.80f),
            Layer(0.44f, 0.88f, 300f, 0.40f),
        )
        for (layer in layers) {
            dot.color = ((layer.alpha * 255).toInt() shl 24) or 0x00FFFFFF
            val tile = layer.tile * density
            var x = layer.x * tile
            while (x < w + tile) {
                var y = layer.y * tile
                while (y < h + tile) {
                    if (x >= 0f && y >= 0f && x <= w && y <= h) {
                        canvas.drawCircle(x, y, radius, dot)
                    }
                    y += tile
                }
                x += tile
            }
        }
        return bitmap.asImageBitmap()
    }

    private data class Layer(
        val x: Float,
        val y: Float,
        val tile: Float,
        val alpha: Float,
    )
}

fun Modifier.mcHeroBackground(): Modifier = drawWithCache {
    val bitmap = StarfieldCache.get(
        width = size.width.toInt().coerceAtLeast(1),
        height = size.height.toInt().coerceAtLeast(1),
        density = density,
    )
    onDrawBehind {
        drawImage(bitmap)
    }
}

/** Ten-pixel grass strip used under headers, on footers and above auth panels. */
fun Modifier.mcTopPixelEdge(): Modifier = this.then(Modifier.drawWithCache {
    val ten = 10.dp.toPx()
    onDrawBehind {
        // Placeholder, real strip is the GrassLine composable.
        drawRect(androidx.compose.ui.graphics.Color.Transparent, size = androidx.compose.ui.geometry.Size(size.width, ten))
    }
})
