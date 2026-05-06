package com.anthropic.claudewear

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.anthropic.claudewear.data.ApiKeyRepository
import com.anthropic.claudewear.network.ClaudeApiService
import com.anthropic.claudewear.ui.chat.ChatScreen
import com.anthropic.claudewear.ui.setup.SetupScreen
import com.anthropic.claudewear.ui.theme.ClaudeWearTheme

class MainActivity : ComponentActivity() {

    private val apiKeyRepository by lazy { ApiKeyRepository(this) }
    private val claudeApiService = ClaudeApiService()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ClaudeWearTheme {
                var hasApiKey by remember { mutableStateOf(apiKeyRepository.hasApiKey()) }

                if (hasApiKey) {
                    ChatScreen(
                        apiKeyRepository = apiKeyRepository,
                        claudeApiService = claudeApiService,
                        onClearApiKey = {
                            apiKeyRepository.clearApiKey()
                            hasApiKey = false
                        }
                    )
                } else {
                    SetupScreen(
                        onApiKeySet = { apiKey ->
                            apiKeyRepository.saveApiKey(apiKey)
                            hasApiKey = true
                        }
                    )
                }
            }
        }
    }
}
