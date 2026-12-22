package com.analogclock.app

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Color
import android.graphics.Typeface
import android.os.Handler
import android.os.Looper
import android.content.Context
import kotlin.math.*

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_FULLSCREEN or
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY

        setContentView(ClockView(this))
    }
}

class ClockView(context: Context) : View(context) {

    private val handler = Handler(Looper.getMainLooper())

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    private val tick = object : Runnable {
        override fun run() {
            invalidate()
            handler.postDelayed(this, 50)
        }
    }

    init {
        handler.post(tick)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val cx = width / 2f
        val cy = height / 2f
        val radius = min(width, height) * 0.43f

        canvas.drawColor(Color.rgb(24, 27, 30))

        paint.color = Color.WHITE
        paint.style = Paint.Style.FILL
        canvas.drawCircle(cx, cy, radius, paint)

        paint.color = Color.BLACK
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = radius * 0.025f
        canvas.drawCircle(cx, cy, radius, paint)

        paint.style = Paint.Style.FILL
        paint.typeface = Typeface.create(
            "sans-serif", Typeface.BOLD
        )
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = radius * 0.13f

        for (i in 1..12) {
            val angle = Math.toRadians(i * 30.0 - 90.0)
            val x = cx + cos(angle).toFloat() * radius * 0.78f
            val y = cy + sin(angle).toFloat() * radius * 0.78f
            canvas.drawText(i.toString(), x, y + paint.textSize / 3, paint)
        }

        val now = java.util.Calendar.getInstance()

        val second = now.get(Calendar.SECOND) +
                now.get(Calendar.MILLISECOND) / 1000f
        val minute = now.get(Calendar.MINUTE) + second / 60f
        val hour = (now.get(Calendar.HOUR) % 12) + minute / 60f

        drawHand(canvas, cx, cy, radius * 0.48f,
            hour * 30f - 90f, radius * 0.055f, Color.BLACK)

        drawHand(canvas, cx, cy, radius * 0.68f,
            minute * 6f - 90f, radius * 0.035f, Color.BLACK)

        drawHand(canvas, cx, cy, radius * 0.78f,
            second * 6f - 90f, radius * 0.012f,
            Color.rgb(0, 160, 90))

        paint.color = Color.BLACK
        canvas.drawCircle(cx, cy, radius * 0.045f, paint)
    }

    private fun drawHand(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        length: Float,
        angle: Float,
        thickness: Float,
        color: Int
    ) {
        val rad = Math.toRadians(angle.toDouble())
        val x = cx + cos(rad).toFloat() * length
        val y = cy + sin(rad).toFloat() * length

        paint.color = color
        paint.strokeWidth = thickness
        paint.strokeCap = Paint.Cap.ROUND
        canvas.drawLine(cx, cy, x, y, paint)
    }

    override fun onDetachedFromWindow() {
        handler.removeCallbacks(tick)
        super.onDetachedFromWindow()
    }
}
