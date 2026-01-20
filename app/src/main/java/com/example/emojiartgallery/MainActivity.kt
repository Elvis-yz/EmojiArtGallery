package com.example.emojiartgallery

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.example.emojiartgallery.ui.art.ArtFragment
import com.example.emojiartgallery.ui.gallery.GalleryFragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val navView: BottomNavigationView = findViewById(R.id.nav_view)

        navView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navigation_gallery -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.container, GalleryFragment())
                        .commit()
                    true
                }
                R.id.navigation_art -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.container, ArtFragment())
                        .commit()
                    true
                }
                else -> false
            }
        }

        // 默认选中第一个
        if (savedInstanceState == null) {
            navView.selectedItemId = R.id.navigation_gallery
        }
    }
}