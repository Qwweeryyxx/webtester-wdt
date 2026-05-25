package com.AkiQwer.postgetmen.ui.history

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.AkiQwer.postgetmen.data.RequestEntity
import com.AkiQwer.postgetmen.databinding.ItemHistoryBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HistoryAdapter(
    private val onReplay: (RequestEntity) -> Unit,
    private val onSchedule: (RequestEntity) -> Unit,
    private val onDelete: (RequestEntity) -> Unit
) : RecyclerView.Adapter<HistoryAdapter.VH>() {

    private val items = mutableListOf<RequestEntity>()
    private val timeFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)

    fun submit(newItems: List<RequestEntity>) {
        val diff = DiffUtil.calculateDiff(object : DiffUtil.Callback() {
            override fun getOldListSize() = items.size
            override fun getNewListSize() = newItems.size
            override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int) =
                items[oldItemPosition].id == newItems[newItemPosition].id
            override fun areContentsTheSame(oldItemPosition: Int, newItemPosition: Int) =
                items[oldItemPosition] == newItems[newItemPosition]
        })
        items.clear()
        items.addAll(newItems)
        diff.dispatchUpdatesTo(this)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemHistoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount() = items.size

    inner class VH(private val binding: ItemHistoryBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: RequestEntity) {
            binding.method.text = item.method
            binding.url.text = item.url
            binding.status.text = buildString {
                append(item.statusCode ?: "—")
                append("  •  ")
                append(item.durationMs ?: 0).append(" ms")
                append("  •  ")
                append(timeFormat.format(Date(item.timestamp)))
            }
            binding.preview.text = item.responsePreview ?: ""

            binding.replayButton.setOnClickListener { onReplay(item) }
            binding.scheduleButton.setOnClickListener { onSchedule(item) }
            binding.deleteButton.setOnClickListener { onDelete(item) }
        }
    }
}
