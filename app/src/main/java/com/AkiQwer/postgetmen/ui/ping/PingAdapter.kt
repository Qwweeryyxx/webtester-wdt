package com.AkiQwer.postgetmen.ui.ping

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.AkiQwer.postgetmen.data.PingTargetEntity
import com.AkiQwer.postgetmen.databinding.ItemPingBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PingAdapter(
    private val onToggle: (PingTargetEntity) -> Unit,
    private val onDelete: (PingTargetEntity) -> Unit
) : RecyclerView.Adapter<PingAdapter.VH>() {

    private val items = mutableListOf<PingTargetEntity>()
    private val timeFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)

    fun submit(newItems: List<PingTargetEntity>) {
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
        val binding = ItemPingBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount() = items.size

    inner class VH(private val binding: ItemPingBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: PingTargetEntity) {
            binding.url.text = item.url
            binding.interval.text = "every ${item.intervalMinutes} min"
            binding.lastStatus.text = buildString {
                append(item.lastStatus ?: "no checks yet")
                if (item.lastCheckedAt != null) {
                    append("  •  ")
                    append(timeFormat.format(Date(item.lastCheckedAt)))
                }
            }
            binding.enabledSwitch.setOnCheckedChangeListener(null)
            binding.enabledSwitch.isChecked = item.enabled
            binding.enabledSwitch.setOnCheckedChangeListener { _, _ -> onToggle(item) }

            binding.deleteButton.setOnClickListener { onDelete(item) }
        }
    }
}
