package com.aspectx.display

import com.aspectx.profiles.ScaleMode
import kotlin.math.roundToInt

data class Viewport(val left: Int, val top: Int, val width: Int, val height: Int)

object Geometry {
    fun viewport(render: Size, panel: Size, mode: ScaleMode): Viewport {
        if (mode == ScaleMode.STRETCH) return Viewport(0, 0, panel.width, panel.height)
        val x = panel.width.toFloat() / render.width
        val y = panel.height.toFloat() / render.height
        val s = if (mode == ScaleMode.FIT) minOf(x, y) else maxOf(x, y)
        val w = (render.width * s).roundToInt()
        val h = (render.height * s).roundToInt()
        return Viewport((panel.width - w) / 2, (panel.height - h) / 2, w, h)
    }
    /** True if `dumpsys activity activities` lists the package under that display. */
    fun onDisplay(dump: String, displayId: Int, pkg: String): Boolean {
        var current = -1
        return dump.lineSequence().any { line ->
            Regex("^Display #(\\d+)").find(line.trim())?.let { current = it.groupValues[1].toInt() }
            current == displayId && "ActivityRecord{" in line && " $pkg/" in line
        }
    }
}
