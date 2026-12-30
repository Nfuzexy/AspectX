package com.aspectx.core

import android.app.Application
import com.aspectx.diagnostics.AppLog
import com.aspectx.games.GameRepository
import com.aspectx.games.GameSelectionStore
import com.aspectx.profiles.store
import com.aspectx.profiles.SettingsStore
import com.aspectx.recovery.CrashRecorder
import com.aspectx.shizuku.ShellClient
import com.aspectx.shizuku.ShizukuManager

class AspectXApp : Application() {
    val crashes by lazy { CrashRecorder(this) }
    val settings by lazy { SettingsStore(this) }
    val games by lazy { GameRepository(this) }
    val selection by lazy { GameSelectionStore(store) }
    val shizuku by lazy { ShizukuManager(this) }
    val shell by lazy { ShellClient() }
    override fun onCreate() {
        super.onCreate()
        crashes.install()
        AppLog.attach(java.io.File(filesDir, "diagnostics.log"))
        shizuku.start()
        AppLog.i("Application started")
    }
}
