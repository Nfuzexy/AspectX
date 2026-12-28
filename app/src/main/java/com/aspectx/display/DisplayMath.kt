package com.aspectx.display

import java.util.concurrent.atomic.AtomicBoolean

data class Size(val width: Int, val height: Int)
data class DisplayConfig(val physicalSize: Size, val overrideSize: Size?, val density: Int, val overrideDensity: Int?)

object DisplayMath {
    private fun value(output: String, key: String) =
        Regex("$key (?:size|density): *([0-9x]+)").find(output)?.groupValues?.get(1)
    private fun size(text: String?) = text?.split('x')?.mapNotNull { it.toIntOrNull() }
        ?.takeIf { it.size == 2 }?.let { Size(it[0], it[1]) }

    /** Parses `wm size` and `wm density` output; null if unreadable. */
    fun parse(sizeOutput: String, densityOutput: String): DisplayConfig? {
        val physical = size(value(sizeOutput, "Physical")) ?: return null
        val density = value(densityOutput, "Physical")?.toIntOrNull() ?: return null
        return DisplayConfig(physical, size(value(sizeOutput, "Override")), density,
            value(densityOutput, "Override")?.toIntOrNull())
    }
    fun scale(rendered: Size, shown: Size) =
        shown.width.toFloat() / rendered.width to shown.height.toFloat() / rendered.height

    fun blocker(shizukuReady: Boolean, sdk: Int): String? = when {
        !shizukuReady -> "Shizuku is not connected."
        sdk != 34 -> "This experiment targets Android 14 only."
        else -> null
    }
}

/** Prevents overlapping test sessions. */
class SessionGuard {
    private val active = AtomicBoolean(false)
    fun acquire() = active.compareAndSet(false, true)
    fun release() = active.set(false)
}
