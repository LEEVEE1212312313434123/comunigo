package com.example.comunigo.ui.communication

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.comunigo.data.model.PhraseEntity
import com.example.comunigo3.R
import java.util.Collections

class PhraseAdapter(
    private val onPlayClicked: (PhraseEntity) -> Unit,
    private val onFavoriteClicked: (PhraseEntity) -> Unit,
    private val onDeleteClicked: (PhraseEntity) -> Unit,
    private val onItemsReordered: (List<PhraseEntity>) -> Unit
) : ListAdapter<PhraseEntity, PhraseAdapter.PhraseViewHolder>(PhraseDiffCallback()), ItemTouchHelperAdapter {

    private var mutableList = mutableListOf<PhraseEntity>()

    override fun submitList(list: List<PhraseEntity>?) {
        mutableList = list?.toMutableList() ?: mutableListOf()
        super.submitList(mutableList)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PhraseViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_phrase, parent, false)
        return PhraseViewHolder(view)
    }

    override fun onBindViewHolder(holder: PhraseViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    override fun onItemMove(fromPosition: Int, toPosition: Int): Boolean {
        if (fromPosition < toPosition) {
            for (i in fromPosition until toPosition) {
                Collections.swap(mutableList, i, i + 1)
            }
        } else {
            for (i in fromPosition downTo toPosition + 1) {
                Collections.swap(mutableList, i, i - 1)
            }
        }
        notifyItemMoved(fromPosition, toPosition)
        return true
    }

    override fun onClearView() {
        // Called when drag is finished
        onItemsReordered(mutableList.toList())
    }

    inner class PhraseViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvPhraseText: TextView = itemView.findViewById(R.id.tvPhraseText)
        private val ivPlay: ImageButton = itemView.findViewById(R.id.ivPlay)
        private val ivFavorite: ImageButton = itemView.findViewById(R.id.ivFavorite)
        private val ivDelete: ImageButton = itemView.findViewById(R.id.ivDelete)
        val ivDragHandle: ImageView = itemView.findViewById(R.id.ivDragHandle)

        fun bind(phrase: PhraseEntity) {
            tvPhraseText.text = phrase.metadata.text
            
            if (phrase.metadata.is_favorite) {
                ivFavorite.setImageResource(android.R.drawable.btn_star_big_on)
            } else {
                ivFavorite.setImageResource(android.R.drawable.btn_star_big_off)
            }

            ivPlay.setOnClickListener { onPlayClicked(phrase) }
            ivFavorite.setOnClickListener { onFavoriteClicked(phrase) }
            ivDelete.setOnClickListener { onDeleteClicked(phrase) }
        }
    }
}

class PhraseDiffCallback : DiffUtil.ItemCallback<PhraseEntity>() {
    override fun areItemsTheSame(oldItem: PhraseEntity, newItem: PhraseEntity): Boolean {
        return oldItem.id == newItem.id
    }
    override fun areContentsTheSame(oldItem: PhraseEntity, newItem: PhraseEntity): Boolean {
        return oldItem == newItem
    }
}

interface ItemTouchHelperAdapter {
    fun onItemMove(fromPosition: Int, toPosition: Int): Boolean
    fun onClearView()
}
