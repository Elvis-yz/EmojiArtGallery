package com.example.emojiartgallery.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [EmojiEntity::class, EmojiArtEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun emojiDao(): EmojiDao
    abstract fun emojiArtDao(): EmojiArtDao
}