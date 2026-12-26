package com.aspectx.diagnostics

import android.util.Log
import com.aspectx.core.AppConfig

object AppLog {
    private val buffer = LogBuffer(AppConfig.LOG_CAPACITY)
    fun i(message: String) { buffer.add("I  $message"); Log.i("AspectX", message) }
    fun e(message: String, error: Throwable? = null) {
        buffer.add("E  $message ${error?.javaClass?.simpleName.orEmpty()}")
        Log.e("AspectX", message, error)
    }
    fun lines() = buffer.snapshot()
}
