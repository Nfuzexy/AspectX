package com.aspectx.display

import android.content.Context
import android.hardware.display.DisplayManager
import android.view.Display

/** Read only. No display configuration is changed in this phase. */
object DisplayReader {
    fun describe(context: Context): String {
        val display = context.getSystemService(DisplayManager::class.java).getDisplay(Display.DEFAULT_DISPLAY)
            ?: return "Display unavailable"
        val mode = display.mode
        return "${mode.physicalWidth} × ${mode.physicalHeight}, ${mode.refreshRate.toInt()} Hz"
    }
}
