package com.aspectx.recovery

import android.content.Context
import java.io.File

/** Saves the last crash. This phase changes no system state, so there is nothing to restore. */
class CrashRecorder(context: Context) {
    private val file = File(context.filesDir, "last_crash.txt")
    fun install() {
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            runCatching { file.writeText(error.stackTraceToString().take(4000)) }
            previous?.uncaughtException(thread, error)
        }
    }
    fun lastCrash(): String? = runCatching { if (file.exists()) file.readText() else null }.getOrNull()
    fun clear() { file.delete() }
}
