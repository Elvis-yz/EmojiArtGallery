package com.example.emojiartgallery.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import com.example.emojiartgallery.data.local.EmojiDao
import com.example.emojiartgallery.data.local.EmojiEntity
import com.example.emojiartgallery.data.local.EmojiArtDao
import com.example.emojiartgallery.data.local.EmojiArtEntity
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

// 简化后的 JSON 模型，不再强制需要 color 字段
data class EmojiInitItem(
    val id: Int,
    val unicode: String?,
    val char: String,
    val name: String?,
    val category: String?,
    val tags: List<String>?
)

class EmojiRepository(
    private val context: Context,
    private val emojiDao: EmojiDao,
    private val emojiArtDao: EmojiArtDao
) {

    
    fun observeAllEmojis(): Flow<List<EmojiEntity>> = emojiDao.getAllEmojis()
    
    // Art related
    fun observeAllArts(): Flow<List<EmojiArtEntity>> = emojiArtDao.getAllArt()
    
    suspend fun insertArt(path: String) {
        emojiArtDao.insertArt(EmojiArtEntity(imagePath = path))
    }

    fun searchEmojis(query: String): Flow<List<EmojiEntity>> = emojiDao.searchEmojis(query)

    suspend fun ensureInitialized() {
        withContext(Dispatchers.IO) {
            val count = emojiDao.countEmojis()
            // 智能判断：如果数据库里的表情少于 50 个，说明是旧数据，强制更新！
            if (count > 50) return@withContext

            try {
                val emojis = loadFromAssets()
                // 使用 Replace 策略插入，覆盖旧数据
                emojiDao.insertEmojis(emojis)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun loadFromAssets(): List<EmojiEntity> {
        val inputStream = context.assets.open("emoji_init.json")
        val json = inputStream.bufferedReader().use { it.readText() }

        val type = object : TypeToken<List<EmojiInitItem>>() {}.type
        val rawList: List<EmojiInitItem> = Gson().fromJson(json, type)

        // 核心升级：遍历 JSON，自动计算每个 Emoji 的颜色
        return rawList.mapIndexed { index, it ->
            val (r, g, b) = calculateEmojiColor(it.char)
            EmojiEntity(
                id = index + 1, // 自动生成 ID，避免冲突
                unicode = it.unicode ?: "",
                char = it.char,
                name = it.name ?: "emoji",
                category = it.category ?: "Common",
                tags = it.tags?.joinToString(",") ?: "",
                colorR = r,
                colorG = g,
                colorB = b
            )
        }
    }

    // 新增功能：自动计算 Emoji 的平均颜色
    private fun calculateEmojiColor(emojiChar: String): Triple<Int, Int, Int> {
        val size = 40
        // 创建一个小画布
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint()
        paint.textSize = size.toFloat()
        paint.textAlign = Paint.Align.CENTER

        // 绘制 Emoji 到画布中心
        val y = (size / 2f) - ((paint.descent() + paint.ascent()) / 2)
        canvas.drawText(emojiChar, size / 2f, y, paint)

        var rSum = 0L
        var gSum = 0L
        var bSum = 0L
        var pixelCount = 0

        val pixels = IntArray(size * size)
        bitmap.getPixels(pixels, 0, size, 0, 0, size, size)

        // 统计所有非透明像素的颜色总和
        for (pixel in pixels) {
            if (Color.alpha(pixel) > 0) {
                rSum += Color.red(pixel)
                gSum += Color.green(pixel)
                bSum += Color.blue(pixel)
                pixelCount++
            }
        }

        bitmap.recycle()

        // 如果全是透明（没画出来），返回灰色
        if (pixelCount == 0) return Triple(200, 200, 200)

        // 返回平均 RGB
        return Triple(
            (rSum / pixelCount).toInt(),
            (gSum / pixelCount).toInt(),
            (bSum / pixelCount).toInt()
        )
    }
}