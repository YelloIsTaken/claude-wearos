package com.anthropic.claudewear.ui.setup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.Card
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.PositionIndicator
import androidx.wear.compose.material.Scaffold
import androidx.wear.compose.material.ScalingLazyColumn
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.TimeText
import androidx.wear.compose.material.Vignette
import androidx.wear.compose.material.VignettePosition
import androidx.wear.compose.material.rememberScalingLazyListState

@Composable
fun SetupScreen(onApiKeySet: (String) -> Unit) {
    var apiKey by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }
    val listState = rememberScalingLazyListState()

    Scaffold(
        timeText = { TimeText() },
        vignette = { Vignette(vignettePosition = VignettePosition.TopAndBottom) },
        positionIndicator = { PositionIndicator(scalingLazyListState = listState) }
    ) {
        ScalingLazyColumn(
            state = listState,
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 28.dp)
        ) {
            item {
                Text(
                    text = "Claude",
                    style = MaterialTheme.typography.title1,
                    textAlign = TextAlign.Center
                )
            }

            item {
                Text(
                    text = "Enter Anthropic API key",
                    style = MaterialTheme.typography.body2,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colors.onSurfaceVariant
                )
            }

            item {
                Card(
                    onClick = { focusRequester.requestFocus() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    BasicTextField(
                        value = apiKey,
                        onValueChange = {
                            apiKey = it
                            showError = false
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp)
                            .focusRequester(focusRequester),
                        textStyle = TextStyle(
                            color = Color.White,
                            fontSize = 11.sp
                        ),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                val trimmed = apiKey.trim()
                                if (trimmed.isNotBlank()) onApiKeySet(trimmed)
                                else showError = true
                            }
                        ),
                        visualTransformation = PasswordVisualTransformation(),
                        decorationBox = { innerTextField ->
                            if (apiKey.isEmpty()) {
                                Text(
                                    "sk-ant-...",
                                    style = TextStyle(
                                        color = Color(0xFF666666),
                                        fontSize = 11.sp
                                    )
                                )
                            }
                            innerTextField()
                        },
                        maxLines = 4
                    )
                }
            }

            if (showError) {
                item {
                    Text(
                        text = "API key required",
                        color = MaterialTheme.colors.error,
                        style = MaterialTheme.typography.caption2,
                        textAlign = TextAlign.Center
                    )
                }
            }

            item {
                Button(
                    onClick = {
                        val trimmed = apiKey.trim()
                        if (trimmed.isNotBlank()) onApiKeySet(trimmed)
                        else showError = true
                    },
                    modifier = Modifier.fillMaxWidth(0.7f)
                ) {
                    Text("Save")
                }
            }

            item {
                Text(
                    text = "console.anthropic.com",
                    style = MaterialTheme.typography.caption2,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colors.onSurfaceVariant
                )
            }
        }
    }
}
