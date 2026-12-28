package com.aspectx.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.aspectx.core.AppConfig
import com.aspectx.core.AspectXApp
import com.aspectx.profiles.GameProfile
import com.aspectx.profiles.Settings
import com.aspectx.shizuku.CommandResult
import com.aspectx.shizuku.ShellCommand
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class CheckState(
    val running: Boolean = false, val status: String = "Not run",
    val results: Map<ShellCommand, CommandResult> = emptyMap(), val error: String? = null)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    val app = application as AspectXApp
    /** Original display state for this process. */
    var baseline: com.aspectx.display.DisplayConfig? = null
    val settings = app.settings.settings.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Settings())
    private val _check = MutableStateFlow(CheckState())
    val check = _check.asStateFlow()

    fun runCheck() {
        if (_check.value.running) return
        _check.value = CheckState(running = true, status = "Running")
        viewModelScope.launch {
            _check.value = app.shell.execute(ShellCommand.entries).fold(
                { r -> CheckState(status = if (r.values.all { it.ok }) "Succeeded" else "Completed with errors", results = r) },
                { CheckState(status = "Failed", error = it.message ?: it.javaClass.simpleName) })
        }
    }
    /** Stores a profile only. Nothing is applied to any display. */
    fun setProfile(pkg: String, enabled: Boolean) = viewModelScope.launch {
        app.settings.setProfile(pkg, if (enabled)
            GameProfile(pkg, AppConfig.DEFAULT_RENDER_WIDTH, AppConfig.DEFAULT_RENDER_HEIGHT) else null)
    }
    fun saveProfile(p: GameProfile) = viewModelScope.launch { app.settings.setProfile(p.packageName, p) }
    fun setKeepScreenOn(value: Boolean) = viewModelScope.launch { app.settings.setKeepScreenOn(value) }
}
