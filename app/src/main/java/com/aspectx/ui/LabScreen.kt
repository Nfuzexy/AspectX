package com.aspectx.ui

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.aspectx.profiles.GameProfile
import android.os.Build
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aspectx.diagnostics.AppLog
import com.aspectx.display.*
import com.aspectx.shizuku.ShellCommand
import com.aspectx.shizuku.ShizukuState
import kotlinx.coroutines.launch

@Composable fun LabScreen(vm: MainViewModel) {
    val context = LocalContext.current
    val shizuku by vm.app.shizuku.state.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var message by remember { mutableStateOf("Record the display state first.") }
    val blocker = DisplayMath.blocker(shizuku == ShizukuState.READY, Build.VERSION.SDK_INT)
    var test by remember { mutableStateOf(GameProfile("com.aspectx.test", 1440, 1080)) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), Arrangement.spacedBy(12.dp)) {
        Text("Stretch lab (experimental)", style = MaterialTheme.typography.headlineSmall)
        Text("Draws a test image on a separate virtual display. It does not run a game or change your screen resolution.")
        blocker?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(enabled = blocker == null, onClick = {
            scope.launch {
                val wanted = listOf(ShellCommand.DISPLAY_SIZE, ShellCommand.DISPLAY_DENSITY)
                val output = vm.app.shell.execute(wanted).getOrNull()
                val now = output?.let { DisplayMath.parse(it[wanted[0]]?.output.orEmpty(), it[wanted[1]]?.output.orEmpty()) }
                val before = vm.baseline
                message = when {
                    now == null -> "Could not read the display state."
                    before == null -> { vm.baseline = now; "Original: $now" }
                    before == now -> "Unchanged: $now"
                    else -> "CHANGED. Was $before, now $now"
                }
                AppLog.i(message)
            }
        }) { Text("Record / compare display state") }
        Button(enabled = blocker == null && vm.baseline != null && com.aspectx.profiles.ProfileCodec.valid(test),
            onClick = { context.startActivity(sessionIntent(context, test, null)) }) {
            Text("Run stretch test")
        }
        Text(message)
        ProfileControls(test) { test = it }
    }
}
