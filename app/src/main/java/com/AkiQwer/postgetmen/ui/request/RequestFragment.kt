package com.AkiQwer.postgetmen.ui.request

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.AkiQwer.postgetmen.R
import com.AkiQwer.postgetmen.data.AppDatabase
import com.AkiQwer.postgetmen.data.RequestEntity
import com.AkiQwer.postgetmen.databinding.FragmentRequestBinding
import com.AkiQwer.postgetmen.network.HttpClient
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class RequestFragment : Fragment() {

    private var _binding: FragmentRequestBinding? = null
    private val binding get() = _binding!!

    private val methods = listOf("GET", "POST", "PUT", "PATCH", "DELETE", "HEAD")

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRequestBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Выпадающий список методов
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, methods)
        binding.methodDropdown.setAdapter(adapter)
        binding.methodDropdown.setText("GET", false)

        binding.sendButton.setOnClickListener { sendRequest() }
    }

    private fun sendRequest() {
        val method = binding.methodDropdown.text.toString().ifBlank { "GET" }
        val url = binding.urlInput.text?.toString().orEmpty().trim()

        if (url.isBlank()) {
            binding.urlLayout.error = getString(R.string.error_url_required)
            return
        }
        binding.urlLayout.error = null

        val body = binding.bodyInput.text?.toString().orEmpty()
        val isJson = binding.jsonSwitch.isChecked

        // Тело нужно отправлять только если метод поддерживает payload
        val sendBody = body.isNotBlank() &&
                method.uppercase() != "GET" &&
                method.uppercase() != "HEAD"

        binding.sendButton.isEnabled = false
        binding.responseStatus.text = getString(R.string.sending)
        binding.responseBody.text = ""

        lifecycleScope.launch {
            val result = HttpClient.execute(
                method = method,
                url = url,
                body = if (sendBody) body else null,
                isJson = isJson
            )

            // Сохраняем запрос в историю
            AppDatabase.get(requireContext()).requestDao().insert(
                RequestEntity(
                    method = method.uppercase(),
                    url = url,
                    body = if (sendBody) body else null,
                    isJson = isJson,
                    statusCode = result.statusCode,
                    responsePreview = result.responseBody?.take(800),
                    durationMs = result.durationMs,
                    timestamp = System.currentTimeMillis()
                )
            )

            // Выводим статус ответа и время выполнения
            binding.responseStatus.text = buildString {
                append(getString(R.string.status_label)).append(" ")
                append(result.statusCode ?: "—")
                append("  •  ")
                append(result.durationMs).append(" ms")
                if (result.errorMessage != null && result.statusCode == null) {
                    append("  •  ").append(result.errorMessage)
                }
            }

            // Выводим ТОЛЬКО тело ответа (без заголовков)
            val bodyText = result.responseBody
                ?: result.errorMessage
                ?: getString(R.string.empty_response)

            binding.responseBody.text = bodyText

            // Включаем возможность выделения и копирования текста ответа
            binding.responseBody.setTextIsSelectable(true)

            binding.sendButton.isEnabled = true
            Snackbar.make(binding.root, R.string.saved_to_history, Snackbar.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}