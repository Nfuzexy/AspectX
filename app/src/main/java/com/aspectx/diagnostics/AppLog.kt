package com.aspectx.diagnostics

import android.util.Log
import com.aspectx.core.AppConfig
import java.io.File
import java.util.concurrent.Executors

object AppLog {
    private val buffer = LogBuffer(AppConfig.LOG_CAPACITY)
    private val writer = Executors.newSingleThreadExecutor()
    @Volatile private var file: File? = null

    /** Keeps the log across process death so a finished session can still be read. */
    fun attach(target: File) {
        runCatching {
            if (target.length() > 200_000) target.writeText(target.readLines().takeLast(400).joinToString("\n", postfix = "\n"))
            if (target.exists()) target.readLines().takeLast(AppConfig.LOG_CAPACITY).forEach(buffer::add)
            file = target
        }
    }
    private fun add(line: String) {
        buffer.add(line)
        file?.let { writer.execute { runCatching { it.appendText(line + "\n") } } }
    }
    fun i(message: String) { add("${java.time.LocalTime.now()} I  $message"); Log.i("AspectX", message) }
    fun e(message: String, error: Throwable? = null) {
        add("${java.time.LocalTime.now()} E  $message ${error?.javaClass?.simpleName.orEmpty()}")
        Log.e("AspectX", message, error)
    }
    fun lines() = buffer.snapshot()
}
