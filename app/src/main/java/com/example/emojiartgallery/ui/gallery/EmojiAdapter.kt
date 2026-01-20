package com.example.emojiartgallery.ui.gallery

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.emojiartgallery.data.local.EmojiEntity
import com.example.emojiartgallery.databinding.ItemEmojiBinding

class EmojiAdapter(
    private val onItemClick: (EmojiEntity) -> Unit
) : ListAdapter<EmojiEntity, EmojiAdapter.EmojiViewHolder>(EmojiDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EmojiViewHolder {
        val binding = ItemEmojiBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return EmojiViewHolder(binding)
    }

    override fun onBindViewHolder(holder: EmojiViewHolder, position: Int) {
        val emoji = getItem(position)
        holder.bind(emoji)
    }

    inner class EmojiViewHolder(private val binding: ItemEmojiBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(emoji: EmojiEntity) {
            binding.tvEmoji.text = emoji.char
            binding.root.setOnClickListener { onItemClick(emoji) }
        }
    }

    class EmojiDiffCallback : DiffUtil.ItemCallback<EmojiEntity>() {
        override fun areItemsTheSame(oldItem: EmojiEntity, newItem: EmojiEntity): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: EmojiEntity, newItem: EmojiEntity): Boolean {
            return oldItem == newItem
        }
    }
}