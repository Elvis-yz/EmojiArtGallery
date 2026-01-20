package com.example.emojiartgallery.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "emoji_art")
data class EmojiArtEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val imagePath: String, // Stores the URI string or file path
    val createdAt: Long = System.currentTimeMillis()
)
