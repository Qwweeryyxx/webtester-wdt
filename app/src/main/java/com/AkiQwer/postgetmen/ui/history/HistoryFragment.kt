package com.AkiQwer.postgetmen.ui.history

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
import com.AkiQwer.postgetmen.data.RequestEntity
import com.AkiQwer.postgetmen.databinding.FragmentHistoryBinding
import com.AkiQwer.postgetmen.network.HttpClient
import com.AkiQwer.postgetmen.workers.PingWorker
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class HistoryFragment : Fragment() {

    private var _binding: FragmentHistoryBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: HistoryAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = HistoryAdapter(
            onReplay = { item -> replay(item) },
            onSchedule = { item -> showScheduleDialog(item) },
            onDelete = { item -> deleteItem(item) }
        )

        binding.recycler.layoutManager = LinearLayoutManager(requireContext())
        binding.recycler.adapter = adapter

        binding.clearButton.setOnClickListener {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.clear_history_title)
                .setMessage(R.string.clear_history_message)
                .setPositiveButton(R.string.clear) { _, _ ->
                    lifecycleScope.launch {
                        AppDatabase.get(requireContext()).requestDao().clear()
                    }
                }
                .setNegativeButton(R.string.cancel, null)
                .show()
        }

        val dao = AppDatabase.get(requireContext()).requestDao()
        viewLifecycleOwner.lifecycleScope.launch {
            dao.observeAll().collectLatest { list ->
                adapter.submit(list)
                binding.emptyView.visibility =
                    if (list.isEmpty()) View.VISIBLE else View.GONE
            }
        }
    }

    private fun replay(item: RequestEntity) {
        binding.clearButton.isEnabled = false
        lifecycleScope.launch {
            val result = HttpClient.execute(
                method = item.method,
                url = item.url,
                body = item.body,
                isJson = item.isJson
            )
            AppDatabase.get(requireContext()).requestDao().insert(
                RequestEntity(
                    method = item.method,
                    url = item.url,
                    body = item.body,
                    isJson = item.isJson,
                    statusCode = result.statusCode,
                    responsePreview = result.responseBody?.take(800),
                    durationMs = result.durationMs,
                    timestamp = System.currentTimeMillis()
                )
            )
            binding.clearButton.isEnabled = true
            Snackbar.make(
                binding.root,
                getString(R.string.replay_done, result.statusCode ?: "—"),
                Snackbar.LENGTH_SHORT
            ).show()
        }
    }

    private fun deleteItem(item: RequestEntity) {
        lifecycleScope.launch {
            AppDatabase.get(requireContext()).requestDao().deleteById(item.id)
        }
    }

    private fun showScheduleDialog(item: RequestEntity) {
        val view = layoutInflater.inflate(R.layout.dialog_schedule, null)
        val input = view.findViewById<TextInputEditText>(R.id.intervalInput)

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.schedule_title)
            .setMessage("Добавить ${item.url} во вкладку Ping?")
            .setView(view)
            .setPositiveButton(R.string.schedule_start) { _, _ ->
                val minutes = input.text?.toString()?.toLongOrNull()
                if (minutes == null || minutes < 15) {
                    Snackbar.make(binding.root, "Минимальный интервал — 15 минут", Snackbar.LENGTH_LONG).show()
                    return@setPositiveButton
                }

                lifecycleScope.launch {
                    // Сохраняем в базу Пингов (PingTargetDao), а не в никуда
                    val dao = AppDatabase.get(requireContext()).pingTargetDao()
                    val targetId = dao.insert(
                        PingTargetEntity(
                            url = item.url,
                            intervalMinutes = minutes,
                            enabled = true
                        )
                    )

                    // Запускаем стандартный PingWorker
                    schedulePingWorker(targetId, minutes)

                    Snackbar.make(
                        binding.root,
                        "Успешно добавлено во вкладку Ping!",
                        Snackbar.LENGTH_SHORT
                    ).show()
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun schedulePingWorker(targetId: Long, intervalMinutes: Long) {
        val work = PeriodicWorkRequestBuilder<PingWorker>(
            intervalMinutes, TimeUnit.MINUTES
        )
            .setInputData(workDataOf(PingWorker.KEY_TARGET_ID to targetId))
            .build()
        WorkManager.getInstance(requireContext()).enqueueUniquePeriodicWork(
            PingWorker.workName(targetId),
            ExistingPeriodicWorkPolicy.UPDATE,
            work
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}