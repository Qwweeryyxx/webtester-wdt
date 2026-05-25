package com.AkiQwer.postgetmen.ui.ssh

import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.AkiQwer.postgetmen.R
import com.AkiQwer.postgetmen.data.AppDatabase
import com.AkiQwer.postgetmen.data.SshTargetEntity
import com.AkiQwer.postgetmen.databinding.ActivityTerminalBinding
import com.jcraft.jsch.ChannelShell
import com.jcraft.jsch.JSch
import com.jcraft.jsch.Session
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.InputStream
import java.io.OutputStream

/**
 * Interactive SSH terminal screen.
 *
 * Architecture:
 *   • The SSH session and channel are created on [Dispatchers.IO].
 *   • A continuous reader coroutine pumps bytes from the remote shell's
 *     InputStream and appends them (ANSI-stripped) to the terminal TextView.
 *   • User input (EditText) is written to the OutputStream on IO.
 *   • Special keys (Tab, Ctrl+C, Esc, ↑, ↓) send the correct ANSI/control
 *     byte sequences directly to the OutputStream.
 */
class TerminalActivity : AppCompatActivity() {

    // -------------------------------------------------------------------------
    // Constants
    // -------------------------------------------------------------------------

    companion object {
        /** Intent extra: the [SshTargetEntity.id] to connect to. */
        const val EXTRA_TARGET_ID = "extra_ssh_target_id"

        // ANSI / control sequences for the special-key toolbar
        private const val SEQ_TAB    = "\t"
        private const val SEQ_CTRL_C = "\u0003"          // ASCII ETX  (^C)
        private const val SEQ_ESC    = "\u001B"          // ASCII ESC
        private const val SEQ_UP     = "\u001B[A"        // ANSI cursor up
        private const val SEQ_DOWN   = "\u001B[B"        // ANSI cursor down

        /** Regex matching most common ANSI escape sequences (colors, cursor moves…). */
        private val ANSI_ESCAPE_REGEX = Regex("""\x1B\[[0-9;]*[A-Za-z]|\x1B[()][AB012]|\x1B[>=]|\x1B\[[?][0-9;]*[hlr]""")
    }

    // -------------------------------------------------------------------------
    // State
    // -------------------------------------------------------------------------

    private lateinit var binding: ActivityTerminalBinding

    // JSch objects — created on IO, closed in onDestroy
    private var session: Session?       = null
    private var channel: ChannelShell?  = null
    private var shellOut: OutputStream? = null

    // Background reader coroutine
    private var readerJob: Job? = null

    // -------------------------------------------------------------------------
    // Lifecycle
    // -------------------------------------------------------------------------

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTerminalBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        title = getString(R.string.terminal_title)

        setupSpecialKeyButtons()
        setupInputBar()

        // Load the target from Room and connect
        val targetId = intent.getLongExtra(EXTRA_TARGET_ID, -1L)
        if (targetId == -1L) {
            appendOutput("\n[ERROR] No SSH target id supplied.\n")
            return
        }

        lifecycleScope.launch {
            val target = withContext(Dispatchers.IO) {
                AppDatabase.get(applicationContext).sshTargetDao().getById(targetId)
            }
            if (target == null) {
                appendOutput("\n[ERROR] SSH target not found in database.\n")
                return@launch
            }
            connectSsh(target)
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    override fun onDestroy() {
        super.onDestroy()
        disconnectSsh()
    }

    // -------------------------------------------------------------------------
    // UI setup
    // -------------------------------------------------------------------------

    /** Wire the special-key toolbar buttons to their ANSI/control sequences. */
    private fun setupSpecialKeyButtons() {
        binding.btnTab.setOnClickListener    { sendRaw(SEQ_TAB) }
        binding.btnCtrlC.setOnClickListener  { sendRaw(SEQ_CTRL_C) }
        binding.btnEsc.setOnClickListener    { sendRaw(SEQ_ESC) }
        binding.btnUp.setOnClickListener     { sendRaw(SEQ_UP) }
        binding.btnDown.setOnClickListener   { sendRaw(SEQ_DOWN) }
    }

    /** Wire the command EditText and "Enter" button. */
    private fun setupInputBar() {
        // Allow submitting with the keyboard's "Done" / "Send" action
        binding.commandInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEND ||
                actionId == EditorInfo.IME_ACTION_DONE) {
                sendCommand()
                true
            } else false
        }
        binding.enterButton.setOnClickListener { sendCommand() }
    }

    // -------------------------------------------------------------------------
    // SSH connection
    // -------------------------------------------------------------------------

    /** Establishes the SSH session + shell channel on [Dispatchers.IO]. */
    private fun connectSsh(target: SshTargetEntity) {
        updateStatus(getString(R.string.ssh_connecting))

        lifecycleScope.launch(Dispatchers.IO) {
            runCatching {
                val jsch = JSch()
                val s = jsch.getSession(target.user, target.host, target.port)
                s.setPassword(target.password)

                // ---------------------------------------------------------------
                // CRITICAL: disable StrictHostKeyChecking so we never get
                // "Host key verification failed" errors (common in dev/lab
                // environments where host keys change frequently).
                // ---------------------------------------------------------------
                s.setConfig("StrictHostKeyChecking", "no")
                s.setConfig("PreferredAuthentications", "password,keyboard-interactive")
                s.connect(15_000) // 15-second connect timeout

                val ch = s.openChannel("shell") as ChannelShell
                // Request a pseudo-terminal so interactive programs work
                ch.setPtyType("xterm")
                ch.connect(10_000)

                session   = s
                channel   = ch
                shellOut  = ch.outputStream

                // Start pumping the server's output
                readerJob = startReaderJob(ch.inputStream)

            }.onSuccess {
                withContext(Dispatchers.Main) {
                    updateStatus(getString(R.string.ssh_connected))
                    binding.inputRow.visibility = View.VISIBLE
                    binding.specialKeys.visibility = View.VISIBLE
                }
            }.onFailure { err ->
                withContext(Dispatchers.Main) {
                    updateStatus(getString(R.string.ssh_disconnected))
                    appendOutput("\n[ERROR] ${err.message ?: err.javaClass.simpleName}\n")
                }
            }
        }
    }

    /** Closes the JSch channel and session, cancels the reader coroutine. */
    private fun disconnectSsh() {
        readerJob?.cancel()
        runCatching { channel?.disconnect() }
        runCatching { session?.disconnect() }
        channel  = null
        session  = null
        shellOut = null
    }

    // -------------------------------------------------------------------------
    // Continuous reader coroutine
    // -------------------------------------------------------------------------

    /**
     * Reads raw bytes from the SSH shell's [InputStream] in a background loop
     * and appends the decoded, ANSI-stripped text to the terminal TextView on
     * the Main dispatcher.
     */
    private fun startReaderJob(inputStream: InputStream): Job =
        lifecycleScope.launch(Dispatchers.IO) {
            val buffer = ByteArray(4096)
            try {
                while (isActive) {
                    // Block until data arrives or the channel closes
                    if (channel?.isClosed == true && inputStream.available() == 0) break
                    val n = inputStream.read(buffer)
                    if (n == -1) break
                    if (n > 0) {
                        val raw = String(buffer, 0, n, Charsets.UTF_8)
                        val clean = stripAnsi(raw)
                        withContext(Dispatchers.Main) { appendOutput(clean) }
                    }
                }
            } catch (_: Exception) {
                // Stream closed or channel disconnected — normal during logout
            }
            withContext(Dispatchers.Main) {
                updateStatus(getString(R.string.ssh_disconnected))
            }
        }

    // -------------------------------------------------------------------------
    // Sending data
    // -------------------------------------------------------------------------

    /** Reads the EditText, sends its content as a shell command (with \n). */
    private fun sendCommand() {
        val text = binding.commandInput.text?.toString() ?: return
        if (text.isEmpty()) return
        // Echo the command locally so the user sees what they typed
        appendOutput("${text}\n")
        binding.commandInput.text?.clear()
        sendRaw("$text\n")
    }

    /**
     * Writes an arbitrary string (could be a control sequence) to the shell's
     * OutputStream on [Dispatchers.IO].
     */
    private fun sendRaw(sequence: String) {
        val out = shellOut ?: return
        lifecycleScope.launch(Dispatchers.IO) {
            runCatching {
                out.write(sequence.toByteArray(Charsets.UTF_8))
                out.flush()
            }
        }
    }

    // -------------------------------------------------------------------------
    // Terminal output helpers
    // -------------------------------------------------------------------------

    /**
     * Appends [text] to the terminal TextView and scrolls to the bottom.
     * Must be called on the Main thread.
     */
    private fun appendOutput(text: String) {
        binding.terminalOutput.append(text)
        // Auto-scroll to the end
        binding.terminalScroll.post {
            binding.terminalScroll.fullScroll(View.FOCUS_DOWN)
        }
    }

    /** Updates the status label in the toolbar subtitle. */
    private fun updateStatus(status: String) {
        supportActionBar?.subtitle = status
    }

    // -------------------------------------------------------------------------
    // ANSI stripping
    // -------------------------------------------------------------------------

    /**
     * Removes ANSI escape sequences from [raw] so the plain text remains
     * readable in a standard Android TextView.
     *
     * This handles:
     *   • CSI sequences: ESC [ … letter  (colors, cursor movement, etc.)
     *   • Character-set designations: ESC ( x  / ESC ) x
     *   • Keypad mode switches: ESC =  / ESC >
     *   • Private-mode toggles: ESC [ ? … h/l/r
     */
    private fun stripAnsi(raw: String): String = raw.replace(ANSI_ESCAPE_REGEX, "")
}
