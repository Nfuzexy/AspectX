package com.aspectx.shizuku

import android.content.Context
import android.content.pm.PackageManager
import com.aspectx.core.AppConfig
import com.aspectx.diagnostics.AppLog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import rikka.shizuku.Shizuku

enum class ShizukuState(val service: String, val permission: String, val label: String) {
    NOT_INSTALLED("Not installed", "Unknown", "Install Shizuku, then start it."),
    NOT_RUNNING("Not running", "Unknown", "Open Shizuku and start the service."),
    UNSUPPORTED("Too old", "Unknown", "Update Shizuku."),
    NEEDS_PERMISSION("Running", "Not granted", "Grant AspectX permission to use Shizuku."),
    DENIED("Running", "Denied", "Allow AspectX inside the Shizuku app."),
    READY("Running", "Granted", "Shizuku is connected.")
}

/** Listener driven, no polling. Revocation has no callback, so the activity refreshes on resume. */
class ShizukuManager(private val context: Context) {
    private val _state = MutableStateFlow(ShizukuState.NOT_RUNNING)
    val state = _state.asStateFlow()

    fun start() {
        Shizuku.addBinderReceivedListenerSticky { refresh() }
        Shizuku.addBinderDeadListener { AppLog.i("Shizuku stopped"); refresh() }
        Shizuku.addRequestPermissionResultListener { _, _ -> refresh() }
        refresh()
    }
    fun refresh() {
        val next = runCatching {
            when {
                !Shizuku.pingBinder() ->
                    if (installed()) ShizukuState.NOT_RUNNING else ShizukuState.NOT_INSTALLED
                Shizuku.isPreV11() -> ShizukuState.UNSUPPORTED
                Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED -> ShizukuState.READY
                Shizuku.shouldShowRequestPermissionRationale() -> ShizukuState.DENIED
                else -> ShizukuState.NEEDS_PERMISSION
            }
        }.getOrElse { AppLog.e("Shizuku check failed", it); ShizukuState.NOT_RUNNING }
        if (next != _state.value) AppLog.i("Shizuku state: $next")
        _state.value = next
    }
    fun requestPermission() {
        runCatching { Shizuku.requestPermission(AppConfig.SHIZUKU_REQUEST_CODE) }
            .onFailure { AppLog.e("Shizuku request failed", it) }
    }
    private fun installed() = runCatching {
        context.packageManager.getPackageInfo("moe.shizuku.privileged.api", 0)
    }.isSuccess
}
