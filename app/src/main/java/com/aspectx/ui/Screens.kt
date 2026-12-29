package com.aspectx.ui

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aspectx.diagnostics.AppLog
import com.aspectx.display.DisplayReader
import com.aspectx.games.GameManagerViewModel
import com.aspectx.shizuku.ShizukuState

@Composable private fun Panel(content: @Composable ColumnScope.() -> Unit) = Surface(
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
    shape = MaterialTheme.shapes.medium,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.fillMaxWidth()
) { Column(Modifier.padding(16.dp), Arrangement.spacedBy(8.dp), content = content) }

@Composable private fun Page(title: String, content: androidx.compose.foundation.lazy.LazyListScope.() -> Unit) =
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text(title, style = MaterialTheme.typography.headlineSmall) }
        content()
    }

@Composable private fun Toggle(title: String, detail: String, checked: Boolean, onChange: (Boolean) -> Unit) = Panel {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title)
            Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked, onChange)
    }
}

@Composable fun HomeScreen(vm: MainViewModel, library: GameManagerViewModel, openLab: () -> Unit, configure: (String) -> Unit, openLibrary: () -> Unit) {
    val shizuku by vm.app.shizuku.state.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val state by library.state.collectAsStateWithLifecycle()
    val selection by library.selection.collectAsStateWithLifecycle()
    // Saved profiles stay visible even if their game is not selected.
    val games = state.apps?.filter { selection.contains(it) || it.packageName in settings.profiles }
    Page("AspectX") {
        item {
            Panel {
                Text(shizuku.label)
                if (shizuku == ShizukuState.NEEDS_PERMISSION)
                    Button(onClick = vm.app.shizuku::requestPermission) { Text("Grant permission") }
            }
        }
        item { OutlinedButton(onClick = openLibrary, modifier = Modifier.fillMaxWidth()) { Text("Open Game Library") } }
        item { TextButton(onClick = openLab) { Text("Stretch lab (experimental)") } }
        state.message?.let { item { Text(it, color = MaterialTheme.colorScheme.error) } }
        if (state.error) item { Text("Could not load apps. Open Game Library to retry.") }
        else if (games == null) item { Text("Loading games…") }
        else if (games.isEmpty()) item { Text("No games selected yet.") }
        else items(games, key = { it.packageName }) { game ->
            val profile = settings.profiles[game.packageName]
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Toggle(game.label,
                    profile?.let { "Saved ${it.width} × ${it.height}. Not applied." } ?: "No profile",
                    profile != null) { vm.setProfile(game.packageName, it) }
                TextButton(onClick = { configure(game.packageName) }) { Text("Configure") }
                if (selection.contains(game) && game.launchable)
                    TextButton(onClick = { library.launchGame(game.packageName) }) { Text("Launch") }
            }
        }
    }
}

@Composable fun SettingsScreen(vm: MainViewModel) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    Page("Settings") {
        item { Toggle("Keep screen on", "Only while AspectX is visible", settings.keepScreenOn) { vm.setKeepScreenOn(it) } }
        item { AboutSection() }
    }
}

@Composable fun DiagnosticsScreen(vm: MainViewModel) {
    val context = LocalContext.current
    val display = remember { DisplayReader.describe(context) }
    var crash by remember { mutableStateOf(vm.app.crashes.lastCrash()) }
    val log = remember { AppLog.lines() }
    Page("Diagnostics") {
        item { Panel { Text("${Build.MODEL}, Android ${Build.VERSION.RELEASE}"); Text(display) } }
        crash?.let { text ->
            item { Panel {
                Text("Last crash"); Text(text.take(1200), style = MaterialTheme.typography.bodySmall)
                TextButton(onClick = { vm.app.crashes.clear(); crash = null }) { Text("Clear crash report") }
            } }
        }
        item { Panel { log.forEach { Text(it, style = MaterialTheme.typography.bodySmall) } } }
    }
}
