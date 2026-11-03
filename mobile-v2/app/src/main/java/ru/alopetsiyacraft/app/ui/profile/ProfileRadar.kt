package ru.alopetsiyacraft.app.ui.profile

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.alopetsiyacraft.app.ui.theme.McColors
import ru.alopetsiyacraft.app.ui.theme.Monocraft
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Radar chart copied from ProfileRadar.tsx (viewBox 360×316). The values and
 * maxima are converted to ratios once; Canvas only draws them, so scrolling
 * never re-computes the polygon.
 */
@Composable
fun ProfileRadarChart(
    values: Map<String, Long>,
    maxByCategory: Map<String, Long>,
) {
    val ratios = remember(values, maxByCategory) {
        RADAR_ORDER.map { key ->
            val value = values[key] ?: 0L
            val max = maxByCategory[key] ?: 0L
            (value.toFloat() / maxOf(1L, max).toFloat()).coerceIn(0f, 1f)
        }
    }
    val textMeasurer = rememberTextMeasurer()
    val labelStyle = TextStyle(
        fontFamily = Monocraft,
        fontSize = 7.9.sp,
        lineHeight = 9.sp,
        color = McColors.TextSecondary,
        fontWeight = FontWeight.Normal,
    )

    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val width = maxWidth
        val height = width * (316f / 360f)
        val labels = remember(width, labelStyle) {
            RADAR_ORDER.map { key ->
                textMeasurer.measure(AnnotatedString(RADAR_LABELS[key] ?: key), labelStyle)
            }
        }
        Canvas(Modifier.fillMaxWidth().height(height)) {
            val scale = size.width / 360f
            val cx = 180f * scale
            val cy = 158f * scale
            val radius = 108f * scale

            fun point(index: Int, ratio: Float): Offset {
                val angle = -PI / 2 + index * 2 * PI / RADAR_ORDER.size
                return Offset(
                    x = cx + cos(angle).toFloat() * radius * ratio,
                    y = cy + sin(angle).toFloat() * radius * ratio,
                )
            }

            for (ring in listOf(0.25f, 0.5f, 0.75f, 1f)) {
                val path = Path()
                RADAR_ORDER.indices.forEach { index ->
                    val p = point(index, ring)
                    if (index == 0) path.moveTo(p.x, p.y) else path.lineTo(p.x, p.y)
                }
                path.close()
                drawPath(path, Color(0x29FFFFFF), style = Stroke(1f * scale))
            }
            RADAR_ORDER.indices.forEach { index ->
                val p = point(index, 1f)
                drawLine(Color(0x1FFFFFFF), Offset(cx, cy), p, strokeWidth = 1f * scale)
            }

            val polygon = Path()
            ratios.forEachIndexed { index, ratio ->
                val p = point(index, ratio)
                if (index == 0) polygon.moveTo(p.x, p.y) else polygon.lineTo(p.x, p.y)
            }
            polygon.close()
            drawPath(polygon, Color(0x387DBB52))
            drawPath(polygon, McColors.GreenLight, style = Stroke(1.75.dp.toPx()))

            RADAR_ORDER.indices.forEach { index ->
                val angle = -PI / 2 + index * 2 * PI / RADAR_ORDER.size
                val x = cx + cos(angle).toFloat() * (radius + 18f * scale)
                val y = cy + sin(angle).toFloat() * (radius + 18f * scale)
                val layout = labels[index]
                val anchorCenter = abs(x - cx) < 12f * scale
                val left = when {
                    anchorCenter -> x - layout.size.width / 2f
                    x > cx -> x
                    else -> x - layout.size.width
                }
                drawText(layout, topLeft = Offset(left, y - layout.size.height / 2f))
            }
        }
    }
}

@Composable
fun RadarEmptyBox() {
    Box(Modifier.fillMaxWidth())
}
