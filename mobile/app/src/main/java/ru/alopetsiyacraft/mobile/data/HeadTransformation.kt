package ru.alopetsiyacraft.mobile.data

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import coil.size.Size
import coil.transform.Transformation

/**
 * Вырезает голову из текстуры скина так же, как сайт (PlayerHead):
 * лицо — тайл (8,8) сетки 64×64, сверху слой шляпы (40,8).
 *
 * HD-скины (128×128 и т.п.) масштабируются коэффициентом width / 64.
 * Если картинка не похожа на скин, возвращается как есть.
 */
class HeadTransformation : Transformation {
    override val cacheKey: String = "player-head-v1"

    override suspend fun transform(input: Bitmap, size: Size): Bitmap {
        if (input.width < 64 || input.height < 32) return input

        val scale = input.width / 64f
        val tile = (8 * scale).toInt().coerceAtLeast(1)
        val left = (8 * scale).toInt()
        val top = (8 * scale).toInt()
        if (left + tile > input.width || top + tile > input.height) return input

        val output = Bitmap.createBitmap(tile, tile, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        val paint = Paint().apply { isFilterBitmap = false }

        canvas.drawBitmap(Bitmap.createBitmap(input, left, top, tile, tile), 0f, 0f, paint)

        // Слой шляпы есть только у формата 64×64; у старого 64×32 его нет.
        val hatLeft = (40 * scale).toInt()
        if (hatLeft + tile <= input.width) {
            canvas.drawBitmap(Bitmap.createBitmap(input, hatLeft, top, tile, tile), 0f, 0f, paint)
        }

        return output
    }
}
