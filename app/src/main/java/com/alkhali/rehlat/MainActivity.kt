package com.alkhali.rehlat

import android.app.Activity
import android.os.Bundle
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.view.Gravity
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.animation.ValueAnimator
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.content.Context
import android.content.SharedPreferences
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.sin

class MainActivity : Activity() {
    private lateinit var prefs: SharedPreferences
    private lateinit var totalText: TextView
    private lateinit var todayText: TextView
    private lateinit var scene: WalkingScene
    private var total = 0
    private var today = 0
    private val dayKey = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(8, 25, 35)
        window.navigationBarColor = Color.rgb(8, 25, 35)
        prefs = getSharedPreferences("journey_progress", Context.MODE_PRIVATE)
        total = prefs.getInt("total", 0)
        val savedDay = prefs.getString("day", "")
        today = if (savedDay == dayKey) prefs.getInt("today", 0) else 0
        buildScreen()
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(20, 16, 20, 18)
            setBackgroundColor(Color.rgb(8, 25, 35))
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }
        val title = TextView(this).apply {
            text = "رِحْلَةُ الاسْتِغْفَار"
            textSize = 27f
            setTextColor(Color.rgb(242, 211, 143))
            gravity = Gravity.CENTER
            typeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD)
        }
        root.addView(title, LinearLayout.LayoutParams(-1, 58))
        val subtitle = TextView(this).apply {
            text = "خطوةٌ بعد خطوة… ولسانُك رطبٌ بذكر الله"
            textSize = 15f
            setTextColor(Color.rgb(211, 222, 220))
            gravity = Gravity.CENTER
        }
        root.addView(subtitle, LinearLayout.LayoutParams(-1, 38))

        scene = WalkingScene(this)
        root.addView(scene, LinearLayout.LayoutParams(-1, 0, 1f))

        val stats = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(4, 8, 4, 8)
        }
        totalText = statBox("المجموع", total)
        todayText = statBox("اليوم", today)
        stats.addView(totalText, LinearLayout.LayoutParams(0, 64, 1f))
        stats.addView(todayText, LinearLayout.LayoutParams(0, 64, 1f))
        root.addView(stats, LinearLayout.LayoutParams(-1, 72))

        val button = Button(this).apply {
            text = "أستغفر الله وأتوب إليه"
            textSize = 19f
            isAllCaps = false
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(20, 111, 78))
            setOnClickListener {
                total += 1
                today += 1
                prefs.edit().putInt("total", total).putInt("today", today).putString("day", dayKey).apply()
                updateStats()
                scene.dropStone()
            }
        }
        root.addView(button, LinearLayout.LayoutParams(-1, 62))
        val note = TextView(this).apply {
            text = "كل ضغطة تُسقط حجراً في المشهد كتذكير بصري، والقبول والثواب بيد الله."
            textSize = 12f
            setTextColor(Color.rgb(166, 187, 184))
            gravity = Gravity.CENTER
        }
        root.addView(note, LinearLayout.LayoutParams(-1, 42))
        setContentView(root)
    }

    private fun statBox(label: String, value: Int): TextView = TextView(this).apply {
        text = "$label\n$value"
        textSize = 17f
        gravity = Gravity.CENTER
        setTextColor(Color.rgb(245, 221, 168))
        setBackgroundColor(Color.rgb(18, 49, 54))
    }

    private fun updateStats() {
        totalText.text = "المجموع\n$total"
        todayText.text = "اليوم\n$today"
    }
}

private class WalkingScene(context: Context) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var stones = 0
    private var fall = 0f
    private var walking = 0f
    private val animator = ValueAnimator.ofFloat(0f, 1f).apply {
        duration = 900
        repeatCount = ValueAnimator.INFINITE
        addUpdateListener { walking = it.animatedValue as Float; invalidate() }
    }

    init { animator.start() }

    fun dropStone() {
        stones++
        ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 520
            interpolator = AccelerateDecelerateInterpolator()
            addUpdateListener { fall = it.animatedValue as Float; invalidate() }
            start()
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat(); val h = height.toFloat()
        paint.color = Color.rgb(11, 35, 48); canvas.drawRect(0f, 0f, w, h, paint)
        paint.color = Color.rgb(241, 220, 166); canvas.drawCircle(w * .78f, h * .15f, 31f, paint)
        paint.color = Color.rgb(11, 35, 48); canvas.drawCircle(w * .80f, h * .13f, 27f, paint)
        paint.color = Color.rgb(28, 67, 69)
        val hills = Path().apply { moveTo(0f,h*.63f); cubicTo(w*.25f,h*.42f,w*.45f,h*.66f,w*.65f,h*.52f); cubicTo(w*.82f,h*.4f,w*.9f,h*.56f,w,h*.48f); lineTo(w,h); lineTo(0f,h); close() }
        canvas.drawPath(hills, paint)
        paint.color = Color.rgb(48, 74, 66)
        canvas.drawOval(w*.12f,h*.68f,w*.9f,h*.96f,paint)
        val x = w*.48f
        val y = h*.59f
        val stride = sin(walking * Math.PI * 2).toFloat() * 9f
        paint.color = Color.rgb(26, 29, 33)
        canvas.drawCircle(x, y-58f, 17f, paint)
        canvas.drawRoundRect(x-13f,y-42f,x+14f,y+12f,10f,10f,paint)
        canvas.drawLine(x-5f,y+8f,x-22f+stride,y+48f,paint.apply { strokeWidth=9f; strokeCap=Paint.Cap.ROUND })
        canvas.drawLine(x+5f,y+8f,x+23f-stride,y+48f,paint)
        canvas.drawLine(x-7f,y-30f,x-32f,y-4f,paint)
        canvas.drawLine(x+8f,y-30f,x+34f,y-6f,paint)
        paint.color = Color.rgb(135, 91, 53)
        canvas.drawRoundRect(x+20f,y-39f,x+76f,y-5f,8f,8f,paint)
        paint.color = Color.rgb(57, 51, 45)
        val visible = minOf(stones, 18)
        for (i in 0 until visible) {
            val sx = x + 26f + (i%6)*8f
            val sy = y - 44f - (i/6)*9f
            canvas.drawOval(sx,sy,sx+12f,sy+9f,paint)
        }
        if (stones > 0) {
            paint.color = Color.rgb(95, 91, 82)
            val landed = minOf(stones, 12)
            for (i in 0 until landed) {
                val sx = w*.22f + (i%6)*24f
                val sy = h*.82f + (i/6)*17f
                canvas.drawOval(sx,sy,sx+15f,sy+10f,paint)
            }
            if (fall < 1f) {
                paint.color = Color.rgb(155, 145, 127)
                val dx = x + 72f + fall*38f
                val dy = y - 20f + fall*100f
                canvas.drawOval(dx,dy,dx+16f,dy+13f,paint)
            }
        }
        paint.color = Color.rgb(231, 213, 169)
        paint.textSize = 14f
        paint.textAlign = Paint.Align.CENTER
        canvas.drawText("رحلة الذكر", w/2f, h*.93f, paint)
    }

    override fun onDetachedFromWindow() {
        animator.cancel()
        super.onDetachedFromWindow()
    }
}
