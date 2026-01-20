package com.example.emojiartgallery.ui.art

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.emojiartgallery.data.repository.EmojiRepository
import com.example.emojiartgallery.util.EmojiMosaicGenerator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ArtViewModel(private val repository: EmojiRepository) : ViewModel() {

    private val _generatedImage = MutableStateFlow<Bitmap?>(null)
    val generatedImage = _generatedImage.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    fun generateMosaic(sourceBitmap: Bitmap) {
        viewModelScope.launch {
            _isLoading.value = true

            // 1. 获取所有表情数据
            val emojis = repository.observeAllEmojis().first()

            // 2. 在后台线程进行计算
            val result = withContext(Dispatchers.Default) {
                // 为了演示速度，这里先把原图缩小一点再处理，否则大图会很慢
                val scaledBitmap = Bitmap.createScaledBitmap(sourceBitmap, 800, 800, false)
                EmojiMosaicGenerator.generateMosaic(scaledBitmap, emojis)
            }

            _generatedImage.value = result
            _isLoading.value = false
        }
    }

    fun saveArtToDb(path: String) {
        viewModelScope.launch {
            repository.insertArt(path)
        }
    }
}


class ArtViewModelFactory(private val repository: EmojiRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ArtViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ArtViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
