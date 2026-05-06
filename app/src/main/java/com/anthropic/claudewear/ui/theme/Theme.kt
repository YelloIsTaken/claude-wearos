package com.anthropic.claudewear.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.wear.compose.material.Colors
import androidx.wear.compose.material.MaterialTheme

private val ClaudeColors = Colors(
    primary = Color(0xFFCC785C),
    primaryVariant = Color(0xFFB5634A),
    secondary = Color(0xFF4A90D9),
    background = Color(0xFF000000),
    surface = Color(0xFF1E1E1E),
    error = Color(0xFFCF6679),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color.White,
    onSurface = Color.White,
    onSurfaceVariant = Color(0xFFAAAAAA),
    onError = Color.Black
)

@Composable
fun ClaudeWearTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colors = ClaudeColors,
        content = content
    )
}
