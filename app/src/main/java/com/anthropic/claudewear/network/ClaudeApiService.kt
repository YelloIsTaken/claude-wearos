package com.anthropic.claudewear.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

class ClaudeApiService {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val json = Json { ignoreUnknownKeys = true }

    suspend fun sendMessage(
        apiKey: String,
        messages: List<ApiMessage>
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val body = MessagesRequest(
                model = MODEL,
                max_tokens = MAX_TOKENS,
                system = SYSTEM_PROMPT,
                messages = messages
            )

            val request = Request.Builder()
                .url(API_URL)
                .addHeader("x-api-key", apiKey)
                .addHeader("anthropic-version", ANTHROPIC_VERSION)
                .addHeader("content-type", "application/json")
                .post(json.encodeToString(body).toRequestBody("application/json".toMediaType()))
                .build()

            val response = client.newCall(request).execute()
            val responseBody = response.body?.string() ?: ""

            if (response.isSuccessful) {
                val parsed = json.decodeFromString<MessagesResponse>(responseBody)
                val text = parsed.content.firstOrNull { it.type == "text" }?.text ?: "No response"
                Result.success(text)
            } else {
                val errorMsg = runCatching {
                    json.decodeFromString<ErrorResponse>(responseBody).error.message
                }.getOrNull() ?: "HTTP ${response.code}"
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    companion object {
        private const val API_URL = "https://api.anthropic.com/v1/messages"
        private const val ANTHROPIC_VERSION = "2023-06-01"
        private const val MODEL = "claude-haiku-4-5-20251001"
        private const val MAX_TOKENS = 512
        private const val SYSTEM_PROMPT =
            "You are Claude, a helpful AI assistant running on a Wear OS smartwatch. " +
            "Keep all responses brief and conversational — ideally 1-3 sentences — since the user is reading on a small round screen."
    }
}

@Serializable
data class ApiMessage(
    val role: String,
    val content: String
)

@Serializable
data class MessagesRequest(
    val model: String,
    val max_tokens: Int,
    val system: String,
    val messages: List<ApiMessage>
)

@Serializable
data class MessagesResponse(
    val id: String,
    val type: String,
    val role: String,
    val content: List<ContentBlock>,
    val model: String,
    val stop_reason: String? = null
)

@Serializable
data class ContentBlock(
    val type: String,
    val text: String = ""
)

@Serializable
data class ErrorResponse(
    val type: String,
    val error: ErrorDetail
)

@Serializable
data class ErrorDetail(
    val type: String,
    val message: String
)
