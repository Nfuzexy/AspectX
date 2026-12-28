package com.aspectx.display

import android.app.Activity
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Bundle
import android.view.View

/** Test image drawn on the virtual display: border shows cropping, circle shows stretch. */
class PatternActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(Pattern(this))
    }
    private class Pattern(context: Context) : View(context) {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        override fun onDraw(canvas: Canvas) {
            canvas.drawColor(Color.rgb(10, 19, 38))
            paint.style = Paint.Style.STROKE; paint.color = Color.GRAY; paint.strokeWidth = 2f
            for (x in 0..width step 120) canvas.drawLine(x.toFloat(), 0f, x.toFloat(), height.toFloat(), paint)
            for (y in 0..height step 120) canvas.drawLine(0f, y.toFloat(), width.toFloat(), y.toFloat(), paint)
            paint.color = Color.CYAN; paint.strokeWidth = 12f
            canvas.drawRect(6f, 6f, width - 6f, height - 6f, paint)
            canvas.drawCircle(width / 2f, height / 2f, height / 4f, paint)
            paint.style = Paint.Style.FILL; paint.textSize = 40f
            canvas.drawText("Display ${display?.displayId}: $width × $height", 40f, 70f, paint)
        }
    }
}
