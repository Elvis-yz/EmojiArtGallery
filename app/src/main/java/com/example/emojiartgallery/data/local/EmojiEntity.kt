package com.example.emojiartgallery.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "emoji")
data class EmojiEntity(
    @PrimaryKey val id: Int,
    val unicode: String,
    val char: String,
    val name: String,
    val category: String,
    val tags: String,
    val colorR: Int,
    val colorG: Int,
    val colorB: Int,
    val useCount: Int = 0,
    val lastUsedTime: Long = 0L,
    val isFavorite: Boolean = false
)