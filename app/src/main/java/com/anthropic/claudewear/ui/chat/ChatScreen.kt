package com.anthropic.claudewear.ui.chat

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.Chip
import androidx.wear.compose.material.ChipDefaults
import androidx.wear.compose.material.CircularProgressIndicator
import androidx.wear.compose.material.CompactButton
import androidx.wear.compose.material.CompactChip
import androidx.wear.compose.material.Dialog
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.PositionIndicator
import androidx.wear.compose.material.Scaffold
import androidx.wear.compose.material.ScalingLazyColumn
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.TimeText
import androidx.wear.compose.material.Vignette
import androidx.wear.compose.material.VignettePosition
import androidx.wear.compose.material.items
import androidx.wear.compose.material.rememberScalingLazyListState
import com.anthropic.claudewear.data.ApiKeyRepository
import com.anthropic.claudewear.network.ClaudeApiService

@Composable
fun ChatScreen(
    apiKeyRepository: ApiKeyRepository,
    claudeApiService: ClaudeApiService,
    onClearApiKey: () -> Unit
) {
    val viewModel: ChatViewModel = viewModel(
        factory = ChatViewModel.Factory(apiKeyRepository, claudeApiService)
    )

    var showSettings by remember { mutableStateOf(false) }
    val listState = rememberScalingLazyListState()

    val speechLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val matches = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            matches?.firstOrNull()?.let { text ->
                if (text.isNotBlank()) viewModel.sendMessage(text)
            }
        }
    }

    fun launchVoiceInput() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Say your message")
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        speechLauncher.launch(intent)
    }

    SettingsDialog(
        showDialog = showSettings,
        onDismiss = { showSettings = false },
        onClearChat = {
            viewModel.clearChat()
            showSettings = false
        },
        onChangeApiKey = {
            onClearApiKey()
        }
    )

    Scaffold(
        timeText = { TimeText() },
        vignette = { Vignette(vignettePosition = VignettePosition.TopAndBottom) },
        positionIndicator = { PositionIndicator(scalingLazyListState = listState) }
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            ScalingLazyColumn(
                state = listState,
                horizontalAlignment = Alignment.CenterHorizontally,
                contentPadding = PaddingValues(
                    start = 8.dp,
                    end = 8.dp,
                    top = 28.dp,
                    bottom = 72.dp
                ),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                if (viewModel.messages.isEmpty() && !viewModel.isLoading) {
                    item {
                        EmptyState()
                    }
                }

                items(viewModel.messages) { message ->
                    MessageBubble(message = message)
                }

                if (viewModel.isLoading) {
                    item {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .size(28.dp)
                                .padding(4.dp),
                            strokeWidth = 2.dp,
                            indicatorColor = MaterialTheme.colors.primary
                        )
                    }
                }

                viewModel.errorMessage?.let { error ->
                    item {
                        Text(
                            text = error,
                            color = MaterialTheme.colors.error,
                            style = MaterialTheme.typography.caption2,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                    }
                }
            }

            // Bottom action row
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CompactButton(
                    onClick = { showSettings = true },
                    modifier = Modifier.size(36.dp)
                ) {
                    Text(text = "...", style = MaterialTheme.typography.caption1)
                }

                Button(
                    onClick = { launchVoiceInput() },
                    enabled = !viewModel.isLoading,
                    modifier = Modifier.size(52.dp)
                ) {
                    Text(
                        text = "mic",
                        style = MaterialTheme.typography.body2
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyState() {
    ScalingLazyColumn(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        contentPadding = PaddingValues(8.dp)
    ) {
        item {
            Text(
                text = "Claude",
                style = MaterialTheme.typography.title2
            )
        }
        item {
            Text(
                text = "Tap mic to speak",
                style = MaterialTheme.typography.body2,
                color = MaterialTheme.colors.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun MessageBubble(message: ChatMessage) {
    val bgColor = if (message.isUser) MaterialTheme.colors.primary else MaterialTheme.colors.surface
    val textColor = if (message.isUser) MaterialTheme.colors.onPrimary else MaterialTheme.colors.onSurface
    val alignment = if (message.isUser) Alignment.End else Alignment.Start

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentWidth(alignment)
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 148.dp)
                .background(bgColor, RoundedCornerShape(12.dp))
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Text(
                text = message.text,
                style = MaterialTheme.typography.body2,
                color = textColor
            )
        }
    }
}

@Composable
private fun SettingsDialog(
    showDialog: Boolean,
    onDismiss: () -> Unit,
    onClearChat: () -> Unit,
    onChangeApiKey: () -> Unit
) {
    Dialog(
        showDialog = showDialog,
        onDismissRequest = onDismiss
    ) {
        ScalingLazyColumn(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(16.dp)
        ) {
            item {
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.title3
                )
            }
            item {
                Chip(
                    label = { Text("Clear chat") },
                    onClick = onClearChat,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                Chip(
                    label = { Text("Change API key") },
                    onClick = onChangeApiKey,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ChipDefaults.secondaryChipColors()
                )
            }
            item {
                CompactChip(
                    label = { Text("Cancel") },
                    onClick = onDismiss
                )
            }
        }
    }
}
