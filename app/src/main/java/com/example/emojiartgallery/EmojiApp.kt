package com.example.emojiartgallery

import android.app.Application
import androidx.room.Room
import com.example.emojiartgallery.data.local.AppDatabase
import com.example.emojiartgallery.data.repository.EmojiRepository

class EmojiApp : Application() {

    // 数据库实例
    lateinit var database: AppDatabase
        private set

    // 仓库实例 (新增)
    lateinit var repository: EmojiRepository
        private set

    override fun onCreate() {
        super.onCreate()
        // 1. 初始化数据库
        database = Room.databaseBuilder(
            this,
            AppDatabase::class.java,
            "emoji_db"
        ).fallbackToDestructiveMigration().build()

        // 2. 初始化仓库 (传入 Application Context 和 Dao)
        repository = EmojiRepository(this, database.emojiDao(), database.emojiArtDao())
    }
}