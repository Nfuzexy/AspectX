package com.aspectx.ui

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Colors = darkColorScheme(
    primary = Color(0xFF2E8BFF), onPrimary = Color.White,
    background = Color(0xFF0A1326), onBackground = Color(0xFFE7EDF8),
    surface = Color(0xFF0A1326), onSurface = Color(0xFFE7EDF8),
    surfaceVariant = Color(0xFF152341), onSurfaceVariant = Color(0xFF9AABCB),
    surfaceContainer = Color(0xFF0E1930), secondaryContainer = Color(0xFF173463),
    outline = Color(0xFF2A3B60), outlineVariant = Color(0xFF22324F)
)

@Composable fun AspectXTheme(content: @Composable () -> Unit) = MaterialTheme(colorScheme = Colors, content = content)
