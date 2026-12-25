
package com.analogclock.app

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.graphics.*
import android.content.Context
import java.util.Calendar
import kotlin.math.*

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(ClockView(this))
    }
}

class ClockView(context: Context) : View(context) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val calendar = Calendar.getInstance()
    private val backgroundBitmap: Bitmap =
        BitmapFactory.decodeResource(resources, R.drawable.nature)

    private val green = Color.rgb(10, 65, 43)
    private val gold = Color.rgb(218, 174, 85)
    private val numberColor = Color.rgb(255, 246, 220)

    private val weekdays = arrayOf(
        "یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه",
        "پنجشنبه", "جمعه", "شنبه"
    )

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        calendar.timeInMillis = System.currentTimeMillis()

        val w = width.toFloat()
        val h = height.toFloat()

        val src = Rect(0, 0, backgroundBitmap.width, backgroundBitmap.height)
        val scale = max(w / backgroundBitmap.width, h / backgroundBitmap.height)
        val bw = backgroundBitmap.width * scale
        val bh = backgroundBitmap.height * scale
        val dst = RectF(
            (w - bw) / 2f, (h - bh) / 2f,
            (w + bw) / 2f, (h + bh) / 2f
        )
        canvas.drawBitmap(backgroundBitmap, src, dst, paint)

        paint.color = Color.argb(75, 0, 20, 12)
        canvas.drawRect(0f, 0f, w, h, paint)

        val radius = min(w * 0.475f, h * 0.30f)
        val cx = w / 2f
        val cy = h * 0.455f

        drawClock(canvas, cx, cy, radius)
        drawWeekday(canvas, cx, cy - radius * 0.43f)
        drawDates(canvas, cx, cy + radius * 0.32f)

        postInvalidateDelayed(500)
    }

    private fun drawWeekday(canvas: Canvas, cx: Float, y: Float) {
        val day = weekdays[calendar.get(Calendar.DAY_OF_WEEK) - 1]
        drawText(canvas, day, cx, y, 37f, gold, true)
    }

    private fun drawClock(canvas: Canvas, cx: Float, cy: Float, r: Float) {

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 25f
        paint.color = Color.BLACK
        paint.setShadowLayer(16f, 0f, 7f, Color.BLACK)
        canvas.drawCircle(cx, cy, r, paint)
        paint.clearShadowLayer()

        paint.color = green
        paint.strokeWidth = 21f
        canvas.drawCircle(cx, cy, r, paint)

        paint.color = gold
        paint.strokeWidth = 8f
        canvas.drawCircle(cx, cy, r + 10f, paint)

        paint.color = gold
        paint.strokeWidth = 2.5f
        canvas.drawCircle(cx, cy, r - 12f, paint)
        paint.style = Paint.Style.FILL

        // خط‌های دقیقه و ساعت
        for (i in 0 until 60) {
            val angle = Math.toRadians(i * 6.0 - 90.0)
            val outer = r * 0.89f
            val inner = if (i % 5 == 0) r * 0.78f else r * 0.84f

            val x1 = cx + cos(angle).toFloat() * inner
            val y1 = cy + sin(angle).toFloat() * inner
            val x2 = cx + cos(angle).toFloat() * outer
            val y2 = cy + sin(angle).toFloat() * outer

            paint.color = if (i % 5 == 0) numberColor else gold
            paint.strokeWidth = if (i % 5 == 0) 5f else 2.5f
            canvas.drawLine(x1, y1, x2, y2, paint)
        }

        // اعداد بزرگ‌تر با دورخط تیره برای خوانایی
        for (i in 1..12) {
            if (i == 5 || i == 6 || i == 7) continue

            val angle = Math.toRadians(i * 30.0 - 90.0)
            val x = cx + cos(angle).toFloat() * r * 0.70f
            val y = cy + sin(angle).toFloat() * r * 0.70f

            drawNumber(canvas, i.toString(), x, y + 9f, r * 0.14f)
        }

        val hour = calendar.get(Calendar.HOUR)
        val minute = calendar.get(Calendar.MINUTE)
        val second = calendar.get(Calendar.SECOND)
        val millis = calendar.get(Calendar.MILLISECOND)

        val secondValue = second + millis / 1000f
        val minuteValue = minute + secondValue / 60f
        val hourValue = hour + minuteValue / 60f

        // عقربه ساعت
        drawHand(canvas, cx, cy, hourValue * 30f - 90f,
            r * 0.48f, 13f, green)

        // عقربه دقیقه
        drawHand(canvas, cx, cy, minuteValue * 6f - 90f,
            r * 0.68f, 9f, green)

        // عقربه ثانیه
        drawHand(canvas, cx, cy, secondValue * 6f - 90f,
            r * 0.76f, 4f, Color.rgb(190, 35, 25))

        paint.color = gold
        canvas.drawCircle(cx, cy, 12f, paint)
        paint.color = green
        canvas.drawCircle(cx, cy, 5f, paint)
    }

    private fun drawNumber(
        canvas: Canvas, text: String, x: Float, y: Float, size: Float
    ) {
        paint.textSize = size
        paint.typeface = Typeface.create("sans-serif", Typeface.BOLD)
        paint.textAlign = Paint.Align.CENTER
        paint.strokeCap = Paint.Cap.ROUND

        // دورخط تیره
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 5f
        paint.color = Color.rgb(15, 25, 18)
        canvas.drawText(text, x, y, paint)

        // داخل روشن
        paint.style = Paint.Style.FILL
        paint.color = numberColor
        paint.setShadowLayer(4f, 1f, 2f, Color.BLACK)
        canvas.drawText(text, x, y, paint)
        paint.clearShadowLayer()
    }

    
private fun drawHand(
    canvas: Canvas, cx: Float, cy: Float,
    degrees: Float, length: Float,
    thickness: Float, color: Int
) {
    val angle = Math.toRadians(degrees.toDouble())
    val x = cx + cos(angle).toFloat() * length
    val y = cy + sin(angle).toFloat() * length

    paint.style = Paint.Style.STROKE
    paint.strokeCap = Paint.Cap.ROUND

    if (color == green) {
        // بدنه مشکی عقربه
        paint.color = Color.BLACK
        paint.strokeWidth = thickness
        paint.setShadowLayer(3f, 1f, 2f, Color.BLACK)
        canvas.drawLine(cx, cy, x, y, paint)
        paint.clearShadowLayer()

        // نوار سبز شب‌نما در وسط
        paint.color = Color.rgb(100, 255, 125)
        paint.strokeWidth = max(2.5f, thickness * 0.38f)
        paint.setShadowLayer(9f, 0f, 0f, Color.rgb(70, 255, 100))
        canvas.drawLine(cx, cy, x, y, paint)
        paint.clearShadowLayer()
    } else {
        // عقربه ثانیه قرمز
        paint.color = color
        paint.strokeWidth = thickness
        paint.setShadowLayer(3f, 1f, 2f, Color.BLACK)
        canvas.drawLine(cx, cy, x, y, paint)
        paint.clearShadowLayer()
    }

    paint.style = Paint.Style.FILL
}

private fun drawDates(canvas: Canvas, cx: Float, startY: Float) {
    val gy = calendar.get(Calendar.YEAR)
    val gm = calendar.get(Calendar.MONTH) + 1
    val gd = calendar.get(Calendar.DAY_OF_MONTH)

    val jalali = gregorianToJalali(gy, gm, gd)
    val hijri = gregorianToHijri(gy, gm, gd)

    val shamsiText =
        "شمسی: ${persian(jalali[0])}/${persian2(jalali[1])}/${persian2(jalali[2])}"
    val hijriText =
        "قمری: ${persian(hijri[0])}/${persian2(hijri[1])}/${persian2(hijri[2])}"
    val gregorianText =
        "میلادی: ${gy}/${gm.toString().padStart(2, '0')}/${gd.toString().padStart(2, '0')}"

    drawText(canvas, shamsiText, cx, startY, 28f, numberColor, true)
    drawText(canvas, hijriText, cx, startY + 38f, 28f, numberColor, true)
    drawText(canvas, gregorianText, cx, startY + 76f, 22f, numberColor, true)
}

    private fun drawText(
        canvas: Canvas, text: String, x: Float, y: Float,
        size: Float, color: Int, bold: Boolean
    ) {
        paint.color = color
        paint.textSize = size
        paint.typeface = if (bold) {
            Typeface.create("sans-serif", Typeface.BOLD)
        } else {
            Typeface.DEFAULT
        }
        paint.textAlign = Paint.Align.CENTER
        paint.style = Paint.Style.FILL
        paint.setShadowLayer(4f, 1f, 2f, Color.BLACK)
        canvas.drawText(text, x, y, paint)
        paint.clearShadowLayer()
    }

    private fun persian(number: Int): String =
        number.toString().map {
            if (it in '0'..'9') "۰۱۲۳۴۵۶۷۸۹"[it - '0'] else it
        }.joinToString("")

    private fun persian2(number: Int): String =
        persian(number).padStart(2, '۰')

    private fun gregorianToJalali(gy0: Int, gm: Int, gd: Int): IntArray {
        val gDays = intArrayOf(
            0, 31, 59, 90, 120, 151,
            181, 212, 243, 273, 304, 334
        )
        var gy = gy0 - 1600
        val gm0 = gm - 1
        val gd0 = gd - 1

        var dayNo = 365 * gy + (gy + 3) / 4 -
            (gy + 99) / 100 + (gy + 399) / 400

        dayNo += gDays[gm0] + gd0
        if (gm0 > 1 && (gy0 % 4 == 0 &&
            (gy0 % 100 != 0 || gy0 % 400 == 0))) {
            dayNo++
        }

        var jDay = dayNo - 79
        val cycles = jDay / 12053
        jDay %= 12053

        var jy = 979 + 33 * cycles + 4 * (jDay / 1461)
        jDay %= 1461

        if (jDay >= 366) {
            jy += (jDay - 1) / 365
            jDay = (jDay - 1) % 365
        }

        val jm: Int
        val jd: Int
        if (jDay < 186) {
            jm = 1 + jDay / 31
            jd = 1 + jDay % 31
        } else {
            jm = 7 + (jDay - 186) / 30
            jd = 1 + (jDay - 186) % 30
        }

        return intArrayOf(jy, jm, jd)
    }

    private fun gregorianToHijri(gy: Int, gm: Int, gd: Int): IntArray {
        val a = (14 - gm) / 12
        val y = gy + 4800 - a
        val m = gm + 12 * a - 3
        val jd = gd + (153 * m + 2) / 5 +
            365 * y + y / 4 - y / 100 + y / 400 - 32045

        var l = jd - 1948440 + 10632
        val n = (l - 1) / 10631
        l = l - 10631 * n + 354

        val j = ((10985 - l) / 5316) *
            ((50 * l) / 17719) +
            (l / 5670) * ((43 * l) / 15238)

        l = l - ((30 - j) / 15) * ((17719 * j) / 50) -
            (j / 16) * ((15238 * j) / 43) + 29

        val month = (24 * l) / 709
        val day = l - (709 * month) / 24
        val year = 30 * n + j - 30

        return intArrayOf(year, month, day)
    }
}
