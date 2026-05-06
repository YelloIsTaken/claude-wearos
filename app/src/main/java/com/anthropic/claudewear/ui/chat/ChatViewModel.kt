package com.anthropic.claudewear.ui.chat

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.anthropic.claudewear.data.ApiKeyRepository
import com.anthropic.claudewear.network.ApiMessage
import com.anthropic.claudewear.network.ClaudeApiService
import kotlinx.coroutines.launch

data class ChatMessage(
    val text: String,
    val isUser: Boolean
)

class ChatViewModel(
    private val apiKeyRepository: ApiKeyRepository,
    private val claudeApiService: ClaudeApiService
) : ViewModel() {

    var messages by mutableStateOf<List<ChatMessage>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun sendMessage(text: String) {
        messages = messages + ChatMessage(text, isUser = true)
        isLoading = true
        errorMessage = null

        viewModelScope.launch {
            val apiKey = apiKeyRepository.getApiKey() ?: run {
                isLoading = false
                errorMessage = "No API key stored"
                return@launch
            }

            val apiMessages = messages.map { msg ->
                ApiMessage(
                    role = if (msg.isUser) "user" else "assistant",
                    content = msg.text
                )
            }

            claudeApiService.sendMessage(apiKey, apiMessages).fold(
                onSuccess = { response ->
                    messages = messages + ChatMessage(response, isUser = false)
                    isLoading = false
                },
                onFailure = { error ->
                    errorMessage = error.message ?: "Unknown error"
                    isLoading = false
                }
            )
        }
    }

    fun clearError() {
        errorMessage = null
    }

    fun clearChat() {
        messages = emptyList()
        errorMessage = null
    }

    class Factory(
        private val apiKeyRepository: ApiKeyRepository,
        private val claudeApiService: ClaudeApiService
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            ChatViewModel(apiKeyRepository, claudeApiService) as T
    }
}
