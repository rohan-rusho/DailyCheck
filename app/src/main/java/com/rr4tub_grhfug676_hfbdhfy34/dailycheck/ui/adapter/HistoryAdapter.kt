package com.rr4tub_grhfug676_hfbdhfy34.dailycheck.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.rr4tub_grhfug676_hfbdhfy34.dailycheck.databinding.ItemHistoryDayBinding

data class HistoryItem(
    val date: String,
    val day: String,
    val percentage: Int,
    val status: String,
    val summary: String
)

class HistoryAdapter() : ListAdapter<HistoryItem, HistoryAdapter.HistoryViewHolder>(HistoryDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {
        val binding = ItemHistoryDayBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return HistoryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class HistoryViewHolder(private val binding: ItemHistoryDayBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: HistoryItem) {
            binding.tvDateLabel.text = item.date
            binding.tvDayLabel.text = item.day
            binding.tvCompletionPercent.text = "${item.percentage}%"
            binding.tvStatusText.text = item.status
            binding.tvTaskSummary.text = item.summary
        }
    }

    class HistoryDiffCallback : DiffUtil.ItemCallback<HistoryItem>() {
        override fun areItemsTheSame(oldItem: HistoryItem, newItem: HistoryItem): Boolean = 
            oldItem.date == newItem.date && oldItem.day == newItem.day
        override fun areContentsTheSame(oldItem: HistoryItem, newItem: HistoryItem): Boolean = oldItem == newItem
    }
}
