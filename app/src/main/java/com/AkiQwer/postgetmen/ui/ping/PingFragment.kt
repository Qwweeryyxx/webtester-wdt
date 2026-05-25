package com.AkiQwer.postgetmen.ui.ping

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.AkiQwer.postgetmen.R
import com.AkiQwer.postgetmen.data.AppDatabase
import com.AkiQwer.postgetmen.data.PingTargetEntity
import com.AkiQwer.postgetmen.databinding.FragmentPingBinding
import com.AkiQwer.postgetmen.workers.PingWorker
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class PingFragment : Fragment() {

    private var _binding: FragmentPingBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: PingAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = PingAdapter(
            onToggle = { target -> toggleTarget(target) },
            onDelete = { target -> deleteTarget(target) }
        )
        binding.recycler.layoutManager = LinearLayoutManager(requireContext())
        binding.recycler.adapter = adapter

        binding.addButton.setOnClickListener { showAddDialog() }

        val dao = AppDatabase.get(requireContext()).pingTargetDao()
        viewLifecycleOwner.lifecycleScope.launch {
            dao.observeAll().collectLatest { list ->
                adapter.submit(list)
                binding.emptyView.visibility =
                    if (list.isEmpty()) View.VISIBLE else View.GONE
            }
        }
    }

    private fun showAddDialog() {
        val view = layoutInflater.inflate(R.layout.dialog_add_ping, null)
        val urlInput = view.findViewById<TextInputEditText>(R.id.urlInput)
        val intervalInput = view.findViewById<TextInputEditText>(R.id.intervalInput)

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.add_ping_title)
            .setView(view)
            .setPositiveButton(R.string.add) { _, _ ->
                val url = urlInput.text?.toString()?.trim().orEmpty()
                val minutes = intervalInput.text?.toString()?.toLongOrNull()
                if (url.isBlank() || minutes == null || minutes < 15) {
                    Snackbar.make(binding.root, R.string.error_invalid_target, Snackbar.LENGTH_LONG).show()
                    return@setPositiveButton
                }
                lifecycleScope.launch {
                    val dao = AppDatabase.get(requireContext()).pingTargetDao()
                    val id = dao.insert(
                        PingTargetEntity(
                            url = url,
                            intervalMinutes = minutes,
                            enabled = true
                        )
                    )
                    schedulePing(id, minutes)
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun toggleTarget(target: PingTargetEntity) {
        lifecycleScope.launch {
            val dao = AppDatabase.get(requireContext()).pingTargetDao()
            val updated = target.copy(enabled = !target.enabled)
            dao.update(updated)
            if (updated.enabled) {
                schedulePing(updated.id, updated.intervalMinutes)
            } else {
                WorkManager.getInstance(requireContext())
                    .cancelUniqueWork(PingWorker.workName(updated.id))
            }
        }
    }

    private fun deleteTarget(target: PingTargetEntity) {
        lifecycleScope.launch {
            WorkManager.getInstance(requireContext())
                .cancelUniqueWork(PingWorker.workName(target.id))
            AppDatabase.get(requireContext()).pingTargetDao().deleteById(target.id)
        }
    }

    private fun schedulePing(id: Long, intervalMinutes: Long) {
        val request = PeriodicWorkRequestBuilder<PingWorker>(
            intervalMinutes, TimeUnit.MINUTES
        )
            .setInputData(workDataOf(PingWorker.KEY_TARGET_ID to id))
            .build()
        WorkManager.getInstance(requireContext()).enqueueUniquePeriodicWork(
            PingWorker.workName(id),
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
