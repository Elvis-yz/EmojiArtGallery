package com.example.emojiartgallery.ui.art

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.example.emojiartgallery.EmojiApp
import com.example.emojiartgallery.databinding.FragmentArtBinding
import kotlinx.coroutines.launch

class ArtFragment : Fragment() {

    private var _binding: FragmentArtBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ArtViewModel by viewModels {
        ArtViewModelFactory((requireActivity().application as EmojiApp).repository)
    }

    private var selectedBitmap: Bitmap? = null

    // 图片选择器回调
    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            val bitmap = getBitmapFromUri(it)
            selectedBitmap = bitmap
            binding.ivOriginal.setImageBitmap(bitmap)
            binding.btnGenerate.isEnabled = true
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentArtBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnSelectImage.setOnClickListener {
            pickImage.launch("image/*")
        }

        binding.btnGenerate.setOnClickListener {
            selectedBitmap?.let { bmp ->
                viewModel.generateMosaic(bmp)
            }
        }

        // 新增：保存按钮点击事件
        binding.btnSave.setOnClickListener {
            val bitmap = (binding.ivResult.drawable as? android.graphics.drawable.BitmapDrawable)?.bitmap
            if (bitmap != null) {
                saveImageToGallery(bitmap)
            }
        }

        // 观察结果
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.generatedImage.collect { bitmap ->
                if (bitmap != null) {
                    binding.ivResult.setImageBitmap(bitmap)
                    binding.btnSave.isEnabled = true // 生成成功后启用保存按钮
                }
            }
        }

        // 观察加载状态
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.isLoading.collect { isLoading ->
                binding.loadingBar.visibility = if (isLoading) View.VISIBLE else View.GONE
                binding.btnGenerate.isEnabled = !isLoading && selectedBitmap != null
                // 生成中禁用保存
                binding.btnSave.isEnabled = !isLoading && binding.ivResult.drawable != null
            }
        }
    }

    private fun getBitmapFromUri(uri: Uri): Bitmap {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(requireContext().contentResolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                decoder.isMutableRequired = true // 允许修改
            }
        } else {
            @Suppress("DEPRECATION")
            MediaStore.Images.Media.getBitmap(requireContext().contentResolver, uri)
        }
    }

    // 新增：保存图片到相册的方法
    private fun saveImageToGallery(bitmap: Bitmap) {
        val filename = "EmojiArt_${System.currentTimeMillis()}.png"
        val contentValues = android.content.ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, filename)
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/EmojiArt")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        }

        val resolver = requireContext().contentResolver
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)

        uri?.let {
            try {
                resolver.openOutputStream(it)?.use { outputStream ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    contentValues.clear()
                    contentValues.put(MediaStore.Images.Media.IS_PENDING, 0)
                    resolver.update(it, contentValues, null, null)
                }
                viewModel.saveArtToDb(uri.toString())
                android.widget.Toast.makeText(requireContext(), "保存成功！", android.widget.Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                e.printStackTrace()
                android.widget.Toast.makeText(requireContext(), "保存失败: ${e.message}", android.widget.Toast.LENGTH_SHORT).show()
            }
        } ?: run {
            android.widget.Toast.makeText(requireContext(), "无法创建文件", android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}