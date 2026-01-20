package com.example.emojiartgallery.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface EmojiDao {

    // 获取所有表情，按 ID 排序
    @Query("SELECT * FROM emoji ORDER BY id")
    fun getAllEmojis(): Flow<List<EmojiEntity>>

    // 模糊搜索：匹配 name 或 tags
    @Query("SELECT * FROM emoji WHERE name LIKE '%' || :query || '%' OR tags LIKE '%' || :query || '%' ORDER BY id")
    fun searchEmojis(query: String): Flow<List<EmojiEntity>>

    // 插入数据（如果有冲突则替换）
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEmojis(emojis: List<EmojiEntity>): List<Long>

    // 更新单个表情（比如更新收藏状态、使用次数）
    @Update
    suspend fun updateEmoji(emoji: EmojiEntity): Int

    // 统计总数（用来判断是否需要初始化）
    @Query("SELECT COUNT(*) FROM emoji")
    suspend fun countEmojis(): Int
}