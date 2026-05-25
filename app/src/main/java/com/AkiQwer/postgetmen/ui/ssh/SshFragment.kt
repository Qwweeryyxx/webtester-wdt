package com.AkiQwer.postgetmen.ui.ssh

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.AkiQwer.postgetmen.R
import com.AkiQwer.postgetmen.data.AppDatabase
import com.AkiQwer.postgetmen.data.SshTargetEntity
import com.AkiQwer.postgetmen.databinding.FragmentSshBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * SSH Connections list screen.
 *
 * Shows all saved SSH targets from Room.  The FAB opens a dialog to add a new
 * target.  Each list item has "Connect" (opens [TerminalActivity]) and "Delete".
 */
class SshFragment : Fragment() {

    private var _binding: FragmentSshBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: SshAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSshBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = SshAdapter(
            onConnect = { target -> openTerminal(target) },
            onDelete  = { target -> deleteTarget(target) }
        )
        binding.recycler.layoutManager = LinearLayoutManager(requireContext())
        binding.recycler.adapter = adapter

        binding.fab.setOnClickListener { showAddDialog() }

        // Observe the live list of SSH targets from Room
        val dao = AppDatabase.get(requireContext()).sshTargetDao()
        viewLifecycleOwner.lifecycleScope.launch {
            dao.observeAll().collectLatest { list ->
                adapter.submit(list)
                binding.emptyView.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
            }
        }
    }

    // -------------------------------------------------------------------------
    // Add-target dialog
    // -------------------------------------------------------------------------

    private fun showAddDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_ssh, null)

        val nameInput     = dialogView.findViewById<TextInputEditText>(R.id.sshNameInput)
        val hostInput     = dialogView.findViewById<TextInputEditText>(R.id.sshHostInput)
        val portInput     = dialogView.findViewById<TextInputEditText>(R.id.sshPortInput)
        val userInput     = dialogView.findViewById<TextInputEditText>(R.id.sshUserInput)
        val passwordInput = dialogView.findViewById<TextInputEditText>(R.id.sshPasswordInput)

        // Pre-fill default port
        portInput.setText("22")

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.ssh_add_title)
            .setView(dialogView)
            .setPositiveButton(R.string.add) { _, _ ->
                val name     = nameInput.text?.toString()?.trim().orEmpty()
                val host     = hostInput.text?.toString()?.trim().orEmpty()
                val portStr  = portInput.text?.toString()?.trim() ?: "22"
                val user     = userInput.text?.toString()?.trim().orEmpty()
                val password = passwordInput.text?.toString().orEmpty()

                // Basic validation
                if (name.isBlank() || host.isBlank() || user.isBlank()) {
                    Snackbar.make(binding.root, R.string.ssh_error_fields, Snackbar.LENGTH_LONG).show()
                    return@setPositiveButton
                }
                val port = portStr.toIntOrNull()
                if (port == null || port !in 1..65535) {
                    Snackbar.make(binding.root, R.string.ssh_error_port, Snackbar.LENGTH_LONG).show()
                    return@setPositiveButton
                }

                lifecycleScope.launch {
                    AppDatabase.get(requireContext()).sshTargetDao().insert(
                        SshTargetEntity(
                            name = name,
                            host = host,
                            port = port,
                            user = user,
                            password = password
                        )
                    )
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    // -------------------------------------------------------------------------
    // Actions
    // -------------------------------------------------------------------------

    /** Open the interactive terminal for the given SSH target. */
    private fun openTerminal(target: SshTargetEntity) {
        val intent = Intent(requireContext(), TerminalActivity::class.java).apply {
            putExtra(TerminalActivity.EXTRA_TARGET_ID, target.id)
        }
        startActivity(intent)
    }

    /** Permanently remove an SSH target from Room. */
    private fun deleteTarget(target: SshTargetEntity) {
        lifecycleScope.launch {
            AppDatabase.get(requireContext()).sshTargetDao().deleteById(target.id)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
