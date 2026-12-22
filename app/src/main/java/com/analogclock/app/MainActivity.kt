package com.analogclock.app

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Color

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(ClockView(this))
    }

    class ClockView(context: android.content.Context) : View(context) {

        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)

            val cx = width / 2f
            val cy = height / 2f
            val radius = minOf(width, height) * 0.4f

            paint.color = Color.BLACK
            paint.style = Paint.Style.FILL
            canvas.drawColor(Color.WHITE)

            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 8f
            canvas.drawCircle(cx, cy, radius, paint)

            paint.strokeWidth = 5f
            for (i in 0 until 12) {
                val angle = Math.toRadians(i * 30.0)
                val x1 = cx + kotlin.math.sin(angle).toFloat() * radius * 0.85f
                val y1 = cy - kotlin.math.cos(angle).toFloat() * radius * 0.85f
                val x2 = cx + kotlin.math.sin(angle).toFloat() * radius * 0.95f
                val y2 = cy - kotlin.math.cos(angle).toFloat() * radius * 0.95f
                canvas.drawLine(x1, y1, x2, y2, paint)
            }
        }
    }
}
