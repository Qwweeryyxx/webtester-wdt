package com.AkiQwer.postgetmen.ui.ssh

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.AkiQwer.postgetmen.data.SshTargetEntity
import com.AkiQwer.postgetmen.databinding.ItemSshBinding

/**
 * RecyclerView adapter for the SSH targets list.
 *
 * @param onConnect  Called when the user taps "Connect" on an item.
 * @param onDelete   Called when the user taps "Delete" on an item.
 */
class SshAdapter(
    private val onConnect: (SshTargetEntity) -> Unit,
    private val onDelete: (SshTargetEntity) -> Unit
) : RecyclerView.Adapter<SshAdapter.VH>() {

    private val items = mutableListOf<SshTargetEntity>()

    /** Diff-aware list update — minimises RecyclerView redraws. */
    fun submit(newItems: List<SshTargetEntity>) {
        val diff = DiffUtil.calculateDiff(object : DiffUtil.Callback() {
            override fun getOldListSize() = items.size
            override fun getNewListSize() = newItems.size
            override fun areItemsTheSame(o: Int, n: Int) = items[o].id == newItems[n].id
            override fun areContentsTheSame(o: Int, n: Int) = items[o] == newItems[n]
        })
        items.clear()
        items.addAll(newItems)
        diff.dispatchUpdatesTo(this)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemSshBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(items[position])
    override fun getItemCount() = items.size

    inner class VH(private val b: ItemSshBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(item: SshTargetEntity) {
            b.name.text = item.name
            b.hostPort.text = "${item.user}@${item.host}:${item.port}"
            b.connectButton.setOnClickListener { onConnect(item) }
            b.deleteButton.setOnClickListener { onDelete(item) }
        }
    }
}
