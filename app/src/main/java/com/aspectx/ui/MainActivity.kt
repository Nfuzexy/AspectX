package com.aspectx.ui

import android.os.Bundle
import com.aspectx.games.GameLibraryScreen
import com.aspectx.games.GameManagerViewModel
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.SystemBarStyle
import androidx.activity.viewModels
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*

private enum class Route(val label: String) { Home("Home"), Library("Library"), Shizuku("Shizuku"), Settings("Settings"), Diagnostics("Logs") }

class MainActivity : ComponentActivity() {
    private val vm: MainViewModel by viewModels()
    private val library: GameManagerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val bars = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        enableEdgeToEdge(bars, bars)
        setContent {
            AspectXTheme {
                val settings by vm.settings.collectAsStateWithLifecycle()
                LaunchedEffect(settings.keepScreenOn) {
                    val flag = WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
                    if (settings.keepScreenOn) window.addFlags(flag) else window.clearFlags(flag)
                }
                val nav = rememberNavController()
                val current = nav.currentBackStackEntryAsState().value?.destination?.route
                Scaffold(bottomBar = {
                    NavigationBar {
                        Route.entries.forEach { route ->
                            NavigationBarItem(
                                selected = current == route.name,
                                onClick = {
                                    nav.navigate(route.name) {
                                        popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                        launchSingleTop = true; restoreState = true
                                    }
                                },
                                icon = { Icon(when (route) {
                                    Route.Home -> Icons.Filled.Home
                                    Route.Library -> Icons.Filled.List
                                    Route.Shizuku -> Icons.Filled.Build
                                    Route.Settings -> Icons.Filled.Settings
                                    Route.Diagnostics -> Icons.Filled.Info
                                }, null) },
                                label = { Text(route.label) })
                        }
                    }
                }) { padding ->
                    NavHost(nav, Route.Home.name, Modifier.padding(padding)) {
                        composable(Route.Home.name) {
                            HomeScreen(vm, library, { nav.navigate("lab") }, { nav.navigate("game/$it") }) {
                                nav.navigate(Route.Library.name) {
                                    popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true; restoreState = true
                                }
                            }
                        }
                        composable("lab") { LabScreen(vm) }
                        composable(Route.Library.name) { GameLibraryScreen(library) { nav.navigate("game/$it") } }
                        composable("game/{pkg}") { GameDetailScreen(vm, library, it.arguments?.getString("pkg").orEmpty()) }
                        composable(Route.Shizuku.name) { ShizukuScreen(vm) }
                        composable(Route.Settings.name) { SettingsScreen(vm) }
                        composable(Route.Diagnostics.name) { DiagnosticsScreen(vm) }
                    }
                }
            }
        }
    }
    override fun onResume() { super.onResume(); vm.app.shizuku.refresh(); library.reload() }
}
