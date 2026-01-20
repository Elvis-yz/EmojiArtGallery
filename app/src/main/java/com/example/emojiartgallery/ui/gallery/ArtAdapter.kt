package com.example.emojiartgallery.ui.gallery

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.emojiartgallery.data.local.EmojiArtEntity
import com.example.emojiartgallery.databinding.ItemArtBinding

class ArtAdapter(
    private val onItemClick: (EmojiArtEntity) -> Unit
) : ListAdapter<EmojiArtEntity, ArtAdapter.ArtViewHolder>(ArtDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ArtViewHolder {
        val binding = ItemArtBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ArtViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ArtViewHolder, position: Int) {
        val art = getItem(position)
        holder.bind(art)
    }

    inner class ArtViewHolder(private val binding: ItemArtBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(art: EmojiArtEntity) {
            binding.ivArt.load(art.imagePath) {
                crossfade(true)
            }
            binding.root.setOnClickListener { onItemClick(art) }
        }
    }

    class ArtDiffCallback : DiffUtil.ItemCallback<EmojiArtEntity>() {
        override fun areItemsTheSame(oldItem: EmojiArtEntity, newItem: EmojiArtEntity): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: EmojiArtEntity, newItem: EmojiArtEntity): Boolean {
            return oldItem == newItem
        }
    }
}
