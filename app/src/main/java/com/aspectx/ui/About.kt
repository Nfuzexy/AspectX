package com.aspectx.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aspectx.BuildConfig

private val Cyan = Color(0xFF4FD8FF)

@Composable fun AboutSection() = Surface(
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
    shape = MaterialTheme.shapes.large,
    border = BorderStroke(1.dp, Cyan.copy(alpha = 0.35f)),
    modifier = Modifier.fillMaxWidth()
) {
    Column(Modifier.padding(20.dp), Arrangement.spacedBy(8.dp)) {
        Label("ABOUT ASPECTX")
        Text("AspectX", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text("Game Display Management Utility", color = MaterialTheme.colorScheme.onSurfaceVariant)
        HorizontalDivider(color = Cyan.copy(alpha = 0.2f))
        Text("Created and developed by")
        Text("Muhammad Nazriel", style = MaterialTheme.typography.titleLarge, color = Cyan)
        Text("Creator & Developer of AspectX")
        Text("Independent Android Development Project.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        HorizontalDivider(color = Cyan.copy(alpha = 0.2f))
        Label("PROJECT")
        Text("Manages games and experiments with per-game display profiles on a virtual display.")
        Label("BUILD")
        Text("Version ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE}), ${BuildConfig.BUILD_TYPE}")
        Label("TECHNOLOGY")
        Text("Kotlin, Jetpack Compose, Material 3, DataStore, Shizuku, VirtualDisplay")
        Label("OPEN-SOURCE COMPONENTS")
        Text("Kotlin, Kotlin Coroutines and AndroidX libraries: Apache License 2.0\nShizuku API: MIT License, © 2021 RikkaW",
            style = MaterialTheme.typography.bodySmall)
    }
}

@Composable private fun Label(text: String) =
    Text(text, color = Cyan, style = MaterialTheme.typography.labelSmall, letterSpacing = 2.sp)
