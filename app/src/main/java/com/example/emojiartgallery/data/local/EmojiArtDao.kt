package com.example.emojiartgallery.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface EmojiArtDao {
    @Query("SELECT * FROM emoji_art ORDER BY createdAt DESC")
    fun getAllArt(): Flow<List<EmojiArtEntity>>

    @Insert
    suspend fun insertArt(art: EmojiArtEntity): Long
}
