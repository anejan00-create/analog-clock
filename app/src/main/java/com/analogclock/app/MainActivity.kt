
package com.analogclock.app

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Color
import android.graphics.Typeface
import android.content.Context
import java.util.Calendar

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(ClockView(this))
    }

    class ClockView(context: Context) : View(context) {

        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        private val green = Color.rgb(25, 75, 55)
        private val gold = Color.rgb(190, 145, 65)
        private val cream = Color.rgb(250, 247, 235)
        private val dark = Color.rgb(35, 45, 38)

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)

            canvas.drawColor(cream)

            val cx = width / 2f
            val cy = height / 2f
            val radius = minOf(width, height) * 0.39f

            // Outer green frame
            paint.style = Paint.Style.FILL
            paint.color = green
            canvas.drawCircle(cx, cy, radius * 1.06f, paint)

            // Golden border
            paint.style = Paint.Style.STROKE
            paint.color = gold
            paint.strokeWidth = radius * 0.025f
            canvas.drawCircle(cx, cy, radius * 1.015f, paint)

            // Clock face
            paint.style = Paint.Style.FILL
            paint.color = cream
            canvas.drawCircle(cx, cy, radius, paint)

            // Inner golden border
            paint.style = Paint.Style.STROKE
            paint.color = gold
            paint.strokeWidth = radius * 0.012f
            canvas.drawCircle(cx, cy, radius * 0.96f, paint)

            // Minute and hour marks
            for (i in 0 until 60) {
                val angle = Math.toRadians(i * 6.0)
                val isHour = i % 5 == 0

                val outer = radius * 0.89f
                val inner = if (isHour) radius * 0.79f else radius * 0.85f

                val x1 = cx + kotlin.math.sin(angle).toFloat() * inner
                val y1 = cy - kotlin.math.cos(angle).toFloat() * inner
                val x2 = cx + kotlin.math.sin(angle).toFloat() * outer
                val y2 = cy - kotlin.math.cos(angle).toFloat() * outer

                paint.color = if (isHour) green else gold
                paint.strokeWidth = if (isHour) radius * 0.018f else radius * 0.006f
                paint.strokeCap = Paint.Cap.ROUND
                canvas.drawLine(x1, y1, x2, y2, paint)
            }

            // Numbers
            paint.style = Paint.Style.FILL
            paint.color = green
            paint.textAlign = Paint.Align.CENTER
            paint.typeface = Typeface.create("serif", Typeface.BOLD)
            paint.textSize = radius * 0.14f

            for (i in 1..12) {
                val angle = Math.toRadians(i * 30.0)
                val nr = radius * 0.68f
                val x = cx + kotlin.math.sin(angle).toFloat() * nr
                val y = cy - kotlin.math.cos(angle).toFloat() * nr
                canvas.drawText(i.toString(), x, y + paint.textSize * 0.35f, paint)
            }

            // Current time
            val time = Calendar.getInstance()
            val hour = time.get(Calendar.HOUR)
            val minute = time.get(Calendar.MINUTE)
            val second = time.get(Calendar.SECOND)
            val millis = time.get(Calendar.MILLISECOND)

            val secondAngle = (second + millis / 1000f) * 6f
            val minuteAngle = (minute + second / 60f) * 6f
            val hourAngle = (hour + minute / 60f) * 30f

            // Hour hand
            drawHand(canvas, cx, cy, hourAngle, radius * 0.48f,
                green, radius * 0.055f)

            // Minute hand
            drawHand(canvas, cx, cy, minuteAngle, radius * 0.68f,
                dark, radius * 0.032f)

            // Second hand
            drawHand(canvas, cx, cy, secondAngle, radius * 0.78f,
                Color.rgb(170, 55, 45), radius * 0.012f)

            // Center decoration
            paint.style = Paint.Style.FILL
            paint.color = gold
            canvas.drawCircle(cx, cy, radius * 0.055f, paint)

            paint.color = green
            canvas.drawCircle(cx, cy, radius * 0.025f, paint)

            // Update every second
            postInvalidateDelayed(50)
        }

        private fun drawHand(
            canvas: Canvas,
            cx: Float,
            cy: Float,
            angle: Float,
            length: Float,
            color: Int,
            thickness: Float
        ) {
            val radians = Math.toRadians(angle.toDouble())

            val x = cx + kotlin.math.sin(radians).toFloat() * length
            val y = cy - kotlin.math.cos(radians).toFloat() * length

            paint.style = Paint.Style.STROKE
            paint.color = color
            paint.strokeWidth = thickness
            paint.strokeCap = Paint.Cap.ROUND

            canvas.drawLine(cx, cy, x, y, paint)
        }
    }
}
