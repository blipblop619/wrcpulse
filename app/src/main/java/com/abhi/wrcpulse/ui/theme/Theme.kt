package com.abhi.wrcpulse.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val WrcColors = darkColorScheme(
    primary = Color(0xFFFF5A36),
    onPrimary = Color(0xFF170804),
    secondary = Color(0xFFB8C0CC),
    background = Color(0xFF0B0D10),
    surface = Color(0xFF15191F),
    surfaceVariant = Color(0xFF202630),
    onBackground = Color(0xFFF3F5F7),
    onSurface = Color(0xFFF3F5F7),
    onSurfaceVariant = Color(0xFFAAB3BF),
    outline = Color(0xFF343C47)
)

@Composable
fun WrcPulseTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = WrcColors, content = content)
}
