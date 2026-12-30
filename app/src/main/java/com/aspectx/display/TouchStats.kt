package com.aspectx.display

import android.os.Debug
import android.os.SystemClock
import android.view.MotionEvent

/** Temporary. Counts only, plus one summary per 10 s of touching; no timer and no raw touch trail. */
class TouchStats {
    private var since = SystemClock.uptimeMillis()
    private var events = 0
    private var leftDown = 0
    private var rightDown = 0
    private var cancels = 0
    private var pointers = 0
    private var maxDelay = 0L

    fun record(event: MotionEvent, middle: Int): String? {
        val now = SystemClock.uptimeMillis()
        events++
        pointers = maxOf(pointers, event.pointerCount)
        maxDelay = maxOf(maxDelay, now - event.eventTime)
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN ->
                if (event.getX(event.actionIndex) < middle) leftDown++ else rightDown++
            MotionEvent.ACTION_CANCEL -> cancels++
        }
        if (now - since < 10_000) return null
        val line = "Touch events=$events leftDown=$leftDown rightDown=$rightDown cancel=$cancels " +
            "maxPointers=$pointers hostDelayMs=$maxDelay hostNativeKb=${Debug.getNativeHeapAllocatedSize() / 1024}"
        since = now; events = 0; leftDown = 0; rightDown = 0; cancels = 0; pointers = 0; maxDelay = 0
        return line
    }
}
