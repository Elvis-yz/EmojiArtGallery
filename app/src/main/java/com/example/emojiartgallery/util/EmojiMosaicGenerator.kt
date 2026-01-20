package com.example.emojiartgallery.util

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import com.example.emojiartgallery.data.local.EmojiEntity
import kotlin.math.pow
import kotlin.math.sqrt

object EmojiMosaicGenerator {

    // 核心生成方法
    fun generateMosaic(
        sourceBitmap: Bitmap,
        emojis: List<EmojiEntity>,
        gridSize: Int = 40 // 每个 Emoji 对应原图多少像素 (越小越精细，但生成的图片越大)
    ): Bitmap {
        if (emojis.isEmpty()) return sourceBitmap

        val width = sourceBitmap.width
        val height = sourceBitmap.height

        // 创建一个新的空白 Bitmap，用于绘制结果
        val resultBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(resultBitmap)
        val paint = Paint().apply {
            textSize = gridSize.toFloat()
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
        }

        // 遍历每一个格子
        for (y in 0 until height step gridSize) {
            for (x in 0 until width step gridSize) {
                // 1. 计算当前格子的平均颜色
                val avgColor = getAverageColor(sourceBitmap, x, y, gridSize)

                // 2. 找到颜色最接近的 Emoji
                val bestEmoji = findBestMatchEmoji(avgColor, emojis)

                // 3. 将 Emoji 绘制到画布上
                // 注意：drawText 的坐标是基线位置，需要微调一下居中
                val centerX = x + gridSize / 2f
                val centerY = y + gridSize / 2f - (paint.descent() + paint.ascent()) / 2

                canvas.drawText(bestEmoji.char, centerX, centerY, paint)
            }
        }

        return resultBitmap
    }

    // 计算区域平均颜色
    private fun getAverageColor(bitmap: Bitmap, startX: Int, startY: Int, size: Int): Int {
        var redSum = 0L
        var greenSum = 0L
        var blueSum = 0L
        var pixelCount = 0

        val endX = (startX + size).coerceAtMost(bitmap.width)
        val endY = (startY + size).coerceAtMost(bitmap.height)

        // 为了性能，我们可以不用遍历每个像素，而是每隔几个像素采样一次
        val step = 2

        for (y in startY until endY step step) {
            for (x in startX until endX step step) {
                val pixel = bitmap.getPixel(x, y)
                redSum += Color.red(pixel)
                greenSum += Color.green(pixel)
                blueSum += Color.blue(pixel)
                pixelCount++
            }
        }

        if (pixelCount == 0) return Color.WHITE

        return Color.rgb(
            (redSum / pixelCount).toInt(),
            (greenSum / pixelCount).toInt(),
            (blueSum / pixelCount).toInt()
        )
    }

    // 寻找颜色最接近的 Emoji (欧几里得距离)
    private fun findBestMatchEmoji(targetColor: Int, emojis: List<EmojiEntity>): EmojiEntity {
        var minDistance = Double.MAX_VALUE
        var bestMatch = emojis[0]

        val r = Color.red(targetColor)
        val g = Color.green(targetColor)
        val b = Color.blue(targetColor)

        for (emoji in emojis) {
            val distance = sqrt(
                (r - emoji.colorR).toDouble().pow(2) +
                        (g - emoji.colorG).toDouble().pow(2) +
                        (b - emoji.colorB).toDouble().pow(2)
            )

            if (distance < minDistance) {
                minDistance = distance
                bestMatch = emoji
            }
        }
        return bestMatch
    }
}