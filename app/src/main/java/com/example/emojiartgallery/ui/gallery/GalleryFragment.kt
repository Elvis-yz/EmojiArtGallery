package com.example.emojiartgallery.ui.gallery

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.example.emojiartgallery.EmojiApp
import com.example.emojiartgallery.data.local.EmojiArtEntity

import com.example.emojiartgallery.databinding.FragmentGalleryBinding
import kotlinx.coroutines.launch

class GalleryFragment : Fragment() {

    private var _binding: FragmentGalleryBinding? = null
    private val binding get() = _binding!!

    // 获取 ViewModel
    private val viewModel: GalleryViewModel by viewModels {
        GalleryViewModelFactory((requireActivity().application as EmojiApp).repository)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentGalleryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. 设置 RecyclerView
        
        // 1. 设置 RecyclerView
        val emojiAdapter = EmojiAdapter { emoji ->
            Toast.makeText(context, "点击了: ${emoji.char} (${emoji.name})", Toast.LENGTH_SHORT).show()
        }
        val artAdapter = ArtAdapter { art ->
            // 点击图片，或许可以放大查看？这里先简单Toast
            Toast.makeText(context, "创建时间: ${java.text.SimpleDateFormat("yyyy-MM-dd HH:mm").format(java.util.Date(art.createdAt))}", Toast.LENGTH_SHORT).show()
        }

        binding.recyclerView.layoutManager = GridLayoutManager(context, 5)
        binding.recyclerView.adapter = emojiAdapter

        // 切换逻辑
        
        // 搜索框监听
        binding.etSearch.doOnTextChanged { text, _, _, _ ->
            viewModel.search(text.toString())
        }

        binding.rgFilter.setOnCheckedChangeListener { _, checkedId ->
            if (checkedId == com.example.emojiartgallery.R.id.rbEmojis) {
                binding.recyclerView.adapter = emojiAdapter
                binding.recyclerView.layoutManager = GridLayoutManager(context, 5)
            } else {
                binding.recyclerView.adapter = artAdapter
                binding.recyclerView.layoutManager = GridLayoutManager(context, 3) // 图片大一点
            }
        }


        
        // 2. 观察数据变化
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.allEmojis.collect { emojis ->
                emojiAdapter.submitList(emojis)
            }
        }
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.allArts.collect { arts ->
                artAdapter.submitList(arts)
            }
        }

    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}