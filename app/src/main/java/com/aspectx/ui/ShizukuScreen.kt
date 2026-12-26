package com.aspectx.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aspectx.shizuku.ShizukuState

@Composable fun ShizukuScreen(vm: MainViewModel) {
    val state by vm.app.shizuku.state.collectAsStateWithLifecycle()
    val check by vm.check.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        Arrangement.spacedBy(12.dp)) {
        Text("Shizuku", style = MaterialTheme.typography.headlineSmall)
        Text("Service: ${state.service}")
        Text("Permission: ${state.permission}")
        Text(state.label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (state == ShizukuState.NEEDS_PERMISSION)
            Button(onClick = vm.app.shizuku::requestPermission) { Text("Grant permission") }
        Button(onClick = { vm.runCheck() }, enabled = state == ShizukuState.READY && !check.running) {
            Text(if (check.running) "Running checks…" else "Run checks")
        }
        Text("Last run: ${check.status}")
        check.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        check.results.forEach { (command, result) ->
            HorizontalDivider()
            Text("${command.title}: ${if (result.ok) "OK" else "Failed (${result.exitCode})"}")
            Text(listOf(result.output, result.error).filter { it.isNotEmpty() }.joinToString("\n"),
                style = MaterialTheme.typography.bodySmall)
        }
    }
}
