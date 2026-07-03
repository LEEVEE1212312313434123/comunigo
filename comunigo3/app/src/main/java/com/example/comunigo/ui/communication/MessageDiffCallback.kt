package com.example.comunigo.ui.communication

import androidx.recyclerview.widget.DiffUtil
import com.example.comunigo.data.model.MessageDto

class MessageDiffCallback : DiffUtil.ItemCallback<MessageDto>() {
    override fun areItemsTheSame(oldItem: MessageDto, newItem: MessageDto): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: MessageDto, newItem: MessageDto): Boolean {
        return oldItem == newItem
    }
}
