package com.aspectx.games

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable fun GameLibraryScreen(vm: GameManagerViewModel, configure: (String) -> Unit) {
    val state by vm.state.collectAsStateWithLifecycle()
    val selection by vm.selection.collectAsStateWithLifecycle()
    val apps = state.apps
    val shown = remember(apps, selection, state.filter, state.query) {
        GameDetector.filter(apps.orEmpty(), selection, state.filter, state.query)
    }
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp), Arrangement.spacedBy(8.dp)) {
        Text("Game Library", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(top = 16.dp))
        if (apps != null) Text("${apps.size} apps installed, ${apps.count(selection::contains)} selected",
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        OutlinedTextField(state.query, vm::setQuery, Modifier.fillMaxWidth(),
            label = { Text("Search by name") }, singleLine = true)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GameFilter.entries.forEach {
                FilterChip(state.filter == it, { vm.setFilter(it) }, { Text(it.label) })
            }
        }
        state.message?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        if (state.error) Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Could not load apps.", Modifier.weight(1f))
            TextButton(onClick = vm::reload) { Text("Retry") }
        }
        when {
            apps == null -> if (!state.error) LinearProgressIndicator(Modifier.fillMaxWidth())
            shown.isEmpty() -> Text(
                if (state.filter == GameFilter.SELECTED && state.query.isBlank())
                    "No games selected. Check one under Detected or All apps." else "No matching apps.")
            else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 16.dp)) {
                items(shown, key = { it.packageName }) { game ->
                    GameRow(game, selection.contains(game), vm, Modifier.animateItem().clickable { configure(game.packageName) })
                }
            }
        }
    }
}

@Composable private fun GameRow(game: GameInfo, selected: Boolean, vm: GameManagerViewModel, modifier: Modifier) =
    Card(modifier.fillMaxWidth()) {
        val icon by produceState<androidx.compose.ui.graphics.ImageBitmap?>(null, game.packageName) {
            value = vm.repository.icon(game.packageName)
        }
        Row(Modifier.padding(12.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
            Box(Modifier.size(44.dp)) { icon?.let { Image(it, null, Modifier.fillMaxSize()) } }
            Column(Modifier.weight(1f)) {
                Text(game.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (game.autoGame) Text("Detected game", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                Text(game.packageName, style = MaterialTheme.typography.bodySmall, maxLines = 1,
                    overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (selected) TextButton(onClick = { vm.launchGame(game.packageName) }, enabled = game.launchable) {
                    Text(if (game.launchable) "Launch" else "Cannot be launched")
                }
            }
            Checkbox(selected, { vm.setSelected(game.packageName, it) })
        }
    }
