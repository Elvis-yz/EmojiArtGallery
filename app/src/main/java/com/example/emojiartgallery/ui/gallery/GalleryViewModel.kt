package com.example.emojiartgallery.ui.gallery

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.emojiartgallery.data.repository.EmojiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.ExperimentalCoroutinesApi


class GalleryViewModel(private val repository: EmojiRepository) : ViewModel() {

    // 搜索关键词
    private val _searchQuery = MutableStateFlow("")



    // 从仓库直接获取 Flow 数据
    
    @OptIn(ExperimentalCoroutinesApi::class)
    val allEmojis = _searchQuery.flatMapLatest { query ->
        if (query.isBlank()) {
            repository.observeAllEmojis()
        } else {
            repository.searchEmojis(query)
        }
    }
    val allArts = repository.observeAllArts()

    
    fun search(query: String) {
        _searchQuery.value = query
        // 这里后续可以结合 searchEmojis 方法实现搜索逻辑
    }

    init {
        // 初始化数据（如果数据库为空）
        viewModelScope.launch {
            repository.ensureInitialized()
        }
    }

}

// ViewModel 工厂，用于传入 Repository 参数
class GalleryViewModelFactory(private val repository: EmojiRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(GalleryViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return GalleryViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}