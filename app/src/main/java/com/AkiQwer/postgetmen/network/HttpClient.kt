package com.AkiQwer.postgetmen.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

data class HttpResult(
    val success: Boolean,
    val statusCode: Int?,
    val durationMs: Long,
    val responseBody: String?,
    val responseHeaders: String?,
    val errorMessage: String?
)

object HttpClient {

    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val jsonMedia = "application/json; charset=utf-8".toMediaTypeOrNull()
    private val textMedia = "text/plain; charset=utf-8".toMediaTypeOrNull()

    private fun normalizeUrl(raw: String): String {
        val trimmed = raw.trim()
        return when {
            trimmed.startsWith("http://", ignoreCase = true) -> trimmed
            trimmed.startsWith("https://", ignoreCase = true) -> trimmed
            else -> "https://$trimmed"
        }
    }

    suspend fun execute(
        method: String,
        url: String,
        body: String?,
        isJson: Boolean
    ): HttpResult = withContext(Dispatchers.IO) {
        val started = System.currentTimeMillis()
        try {
            val normalizedUrl = normalizeUrl(url)
            val builder = Request.Builder().url(normalizedUrl)
            val media = if (isJson) jsonMedia else textMedia
            val rb = body?.toRequestBody(media)

            when (method.uppercase()) {
                "GET" -> builder.get()
                "HEAD" -> builder.head()
                "POST" -> builder.post(rb ?: "".toRequestBody(media))
                "PUT" -> builder.put(rb ?: "".toRequestBody(media))
                "PATCH" -> builder.patch(rb ?: "".toRequestBody(media))
                "DELETE" -> if (rb != null) builder.delete(rb) else builder.delete()
                else -> builder.method(method.uppercase(), rb)
            }

            client.newCall(builder.build()).execute().use { response ->
                val text = response.body?.string()
                val headers = response.headers.joinToString("\n") { "${it.first}: ${it.second}" }
                HttpResult(
                    success = response.isSuccessful,
                    statusCode = response.code,
                    durationMs = System.currentTimeMillis() - started,
                    responseBody = text,
                    responseHeaders = headers,
                    errorMessage = if (response.isSuccessful) null else "HTTP ${response.code}"
                )
            }
        } catch (t: Throwable) {
            HttpResult(
                success = false,
                statusCode = null,
                durationMs = System.currentTimeMillis() - started,
                responseBody = null,
                responseHeaders = null,
                errorMessage = t.message ?: t.javaClass.simpleName
            )
        }
    }
}
