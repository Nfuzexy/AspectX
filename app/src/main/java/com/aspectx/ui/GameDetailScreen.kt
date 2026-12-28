package com.aspectx.ui

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aspectx.display.*
import com.aspectx.games.GameManagerViewModel
import com.aspectx.profiles.*
import com.aspectx.shizuku.ShizukuState

fun sessionIntent(context: Context, p: GameProfile, component: String?) =
    Intent(context, StretchHostActivity::class.java).putExtra("width", p.width).putExtra("height", p.height)
        .putExtra("dpi", p.dpi).putExtra("mode", p.mode.name).putExtra("component", component)

@OptIn(ExperimentalLayoutApi::class)
@Composable private fun <T> Choices(title: String, options: List<Pair<String, T>>, selected: (T) -> Boolean, pick: (T) -> Unit) {
    Text(title)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { (label, value) -> FilterChip(selected(value), { pick(value) }, { Text(label) }) }
    }
}

@Composable fun ProfileControls(p: GameProfile, change: (GameProfile) -> Unit) {
    Choices("Resolution", listOf("1280×960" to (1280 to 960), "1440×1080" to (1440 to 1080),
        "1600×1200" to (1600 to 1200), "Native" to (0 to 0)),
        { it == p.width to p.height }) { change(p.copy(width = it.first, height = it.second)) }
    if (p.height > 0) Choices("Aspect ratio", listOf("4:3" to (4 to 3), "16:9" to (16 to 9), "20:9" to (20 to 9)),
        { p.width == p.height * it.first / it.second }) { change(p.copy(width = p.height * it.first / it.second)) }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("Width" to p.width, "Height" to p.height, "DPI" to p.dpi).forEach { (label, value) ->
            OutlinedTextField(value.toString(), { text ->
                val n = text.filter(Char::isDigit).take(4).toIntOrNull() ?: 0
                change(when (label) { "Width" -> p.copy(width = n); "Height" -> p.copy(height = n); else -> p.copy(dpi = n) })
            }, Modifier.weight(1f), label = { Text(label) }, singleLine = true)
        }
    }
    Choices("Scaling", ScaleMode.entries.map { it.name.lowercase().replaceFirstChar(Char::uppercase) to it },
        { it == p.mode }) { change(p.copy(mode = it)) }
}

@Composable fun GameDetailScreen(vm: MainViewModel, library: GameManagerViewModel, pkg: String) {
    val context = LocalContext.current
    val state by library.state.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val session by Session.info.collectAsStateWithLifecycle()
    val shizuku by vm.app.shizuku.state.collectAsStateWithLifecycle()
    val saved = settings.profiles[pkg]
    var draft by remember(saved) { mutableStateOf(saved ?: GameProfile(pkg, 1440, 1080)) }
    var confirm by remember { mutableStateOf(false) }
    val icon by produceState<ImageBitmap?>(null, pkg) { value = library.repository.icon(pkg) }
    val component = remember(pkg) { context.packageManager.getLaunchIntentForPackage(pkg)?.component?.flattenToString() }
    val live = session?.takeIf { it.packageName == pkg }
    val status = live?.phase?.label ?: when {
        component == null -> "Unsupported"
        saved != null && saved == draft -> "Saved"
        saved == null -> "Not configured"
        else -> "Unsaved changes"
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), Arrangement.spacedBy(10.dp)) {
        icon?.let { Image(it, null, Modifier.size(56.dp)) }
        Text(state.apps?.firstOrNull { it.packageName == pkg }?.label ?: pkg, style = MaterialTheme.typography.headlineSmall)
        Text(pkg, style = MaterialTheme.typography.bodySmall)
        Text("Status: $status. ${live?.detail.orEmpty()}")
        ProfileControls(draft) { draft = it }
        val valid = ProfileCodec.valid(draft)
        if (!valid) Text("Size must be 240–4096 and DPI 120–640.", color = MaterialTheme.colorScheme.error)
        Button(onClick = { vm.saveProfile(draft) }, enabled = valid) { Text("Save profile") }
        Button(onClick = { confirm = true },
            enabled = valid && saved == draft && component != null && shizuku == ShizukuState.READY) { Text("Launch with profile") }
        OutlinedButton(onClick = { library.launchGame(pkg) }, enabled = component != null) { Text("Launch normally") }
        TextButton(onClick = { vm.setProfile(pkg, false) }) { Text("Reset to default") }
        state.message?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    }
    if (confirm) AlertDialog(onDismissRequest = { confirm = false },
        title = { Text("Experimental launch") },
        text = { Text("The game will be force-closed and restarted on a virtual display. It may not work, and online games may ban your account for this.") },
        confirmButton = { TextButton(onClick = { confirm = false; context.startActivity(sessionIntent(context, draft, component)) }) { Text("Launch") } },
        dismissButton = { TextButton(onClick = { confirm = false }) { Text("Cancel") } })
}
