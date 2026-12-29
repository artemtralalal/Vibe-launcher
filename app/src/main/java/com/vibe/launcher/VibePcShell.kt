package com.vibe.launcher

import android.animation.ValueAnimator
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView

/** PC-flavor shell pieces: boot animation, lock screen, dialer, top quick arrow. */
object VibePcShell {

    /** Boot: black -> Redmi-style logo -> HyperOS frame-like animation. */
    class Boot(context: Context, private val onDone: () -> Unit) : FrameLayout(context) {
        private val stage = Stage(context)
        init {
            setBackgroundColor(Color.BLACK)
            addView(stage, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
            ValueAnimator.ofFloat(0f, 1f).apply {
                duration = 2900
                addUpdateListener { stage.p = it.animatedValue as Float; stage.invalidate() }
                start()
            }
            postDelayed({
                animate().alpha(0f).setDuration(320).withEndAction {
                    try { (parent as? FrameLayout)?.removeView(this) } catch (_: Exception) {}
                    onDone()
                }.start()
            }, 2900)
        }

        private inner class Stage(context: Context) : View(context) {
            var p = 0f
            private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
            override fun onDraw(c: Canvas) {
                super.onDraw(c)
                val cx = width / 2f; val cy = height / 2f
                val d = resources.displayMetrics.density
                when {
                    p < 0.35f -> {
                        val q = p / 0.35f
                        val sc = 0.7f + q * 0.35f
                        paint.textAlign = Paint.Align.CENTER
                        paint.textSize = 44f * d * sc
                        paint.color = Color.argb((q * 255).toInt().coerceIn(0, 255), 255, 255, 255)
                        c.drawText("REDMI", cx, cy + 14f * d, paint)
                        paint.color = 0xFFFF6700.toInt()
                        c.drawRoundRect(RectF(cx - 46f * d * sc, cy + 28f * d, cx + 46f * d * sc, cy + 34f * d), 3f * d, 3f * d, paint)
                    }
                    p < 0.72f -> {
                        val q = (p - 0.35f) / 0.37f
                        val colors = intArrayOf(0xFFFF6B00.toInt(), 0xFF7C4DFF.toInt(), 0xFF29B6F6.toInt(), 0xFFFFFFFF.toInt())
                        for (i in 0..3) {
                            val x = -width + (width * 2f) * q - i * 120f * d
                            paint.color = colors[i]
                            c.drawRect(x, 0f, x + 220f * d, height.toFloat(), paint)
                        }
                        paint.textAlign = Paint.Align.CENTER
                        paint.textSize = 34f * d
                        paint.color = Color.WHITE
                        c.drawText("HyperOS", cx, cy + 10f * d, paint)
                    }
                    else -> {
                        val q = (p - 0.72f) / 0.28f
                        paint.textAlign = Paint.Align.CENTER
                        paint.textSize = 38f * d
                        paint.color = Color.argb(((1f - q) * 255).toInt().coerceIn(0, 255), 255, 255, 255)
                        c.drawText("Vibe Launcher", cx, cy + 12f * d, paint)
                    }
                }
            }
        }
    }

    /** Lock screen with swipe-up unlock. */
    class Lock(context: Context, private val onUnlock: () -> Unit) : FrameLayout(context) {
        private var downY = 0f
        private val content: LinearLayout
        init {
            background = android.graphics.drawable.GradientDrawable(
                android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(0xFF141A2E.toInt(), 0xFF08090F.toInt())
            )
            content = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_HORIZONTAL
                layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)
                addView(TextView(context).apply {
                    val now = java.util.Date()
                    text = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(now)
                    setTextColor(Color.WHITE); textSize = 72f
                    setTypeface(android.graphics.Typeface.create("sans-serif-light", android.graphics.Typeface.NORMAL))
                })
                addView(TextView(context).apply {
                    text = java.text.SimpleDateFormat("EEEE, d MMMM", java.util.Locale("ru")).format(java.util.Date())
                    setTextColor(0xCCFFFFFF.toInt()); textSize = 16f
                })
                addView(TextView(context).apply {
                    text = "⌃  Свайп вверх"
                    setTextColor(0xAAFFFFFF.toInt()); textSize = 14f
                    setPadding(0, 180, 0, 0)
                })
            }
            addView(content)
            setOnTouchListener { _, ev ->
                when (ev.actionMasked) {
                    MotionEvent.ACTION_DOWN -> { downY = ev.y; true }
                    MotionEvent.ACTION_UP -> {
                        val dy = downY - ev.y
                        if (dy > 80f * resources.displayMetrics.density) {
                            content.animate().translationY(-height * 0.3f).alpha(0f).setDuration(260)
                                .withEndAction {
                                    try { (parent as? FrameLayout)?.removeView(this) } catch (_: Exception) {}
                                    onUnlock()
                                }.start()
                        } else {
                            content.animate().translationY(0f).setDuration(200).start()
                        }
                        true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        val dy = (downY - ev.y).coerceAtLeast(0f)
                        content.translationY = -dy * 0.4f
                        content.alpha = (1f - dy / (height * 0.8f)).coerceIn(0.4f, 1f)
                        true
                    }
                    else -> true
                }
            }
        }
    }

    /** Built-in dialer for the PC flavor. */
    class Phone(context: Context, private val onClose: () -> Unit) : FrameLayout(context) {
        private val number = StringBuilder()
        private val display: TextView
        init {
            setBackgroundColor(0xFF0E1118.toInt())
            val col = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_HORIZONTAL
                layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)
            }
            val header = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(24, 24, 24, 12)
                addView(TextView(context).apply {
                    text = "‹"; setTextColor(Color.WHITE); textSize = 28f; setPadding(0, 0, 24, 0)
                    setOnClickListener { onClose() }
                })
                addView(TextView(context).apply {
                    text = "Телефон"; setTextColor(Color.WHITE); textSize = 20f
                    setTypeface(typeface, android.graphics.Typeface.BOLD)
                })
            }
            display = TextView(context).apply {
                setTextColor(Color.WHITE); textSize = 30f; gravity = Gravity.CENTER
                setPadding(0, 32, 0, 24)
                minHeight = 90
            }
            col.addView(header); col.addView(display)
            val keys = listOf("1","2","3","4","5","6","7","8","9","*","0","#")
            for (r in 0..3) {
                val row = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
                for (c in 0..2) {
                    val k = keys[r * 3 + c]
                    row.addView(TextView(context).apply {
                        text = k; setTextColor(Color.WHITE); textSize = 24f; gravity = Gravity.CENTER
                        setPadding(36, 24, 36, 24)
                        background = android.graphics.drawable.GradientDrawable().apply {
                            shape = android.graphics.drawable.GradientDrawable.OVAL; setColor(0x22FFFFFF)
                        }
                        setOnClickListener { if (number.length < 16) { number.append(k); render() } }
                    })
                }
                col.addView(row)
            }
            val call = Button(context).apply {
                text = "Позвонить"
                setTextColor(Color.WHITE)
                background = android.graphics.drawable.GradientDrawable().apply {
                    cornerRadius = 28f * resources.displayMetrics.density; setColor(0xFF2E7D32.toInt())
                }
                setPadding(0, 20, 0, 20)
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { topMargin = 28 }
                setOnClickListener {
                    val num = number.toString()
                    if (num.isNotBlank()) {
                        try { context.startActivity(Intent(Intent.ACTION_DIAL, android.net.Uri.parse("tel:$num")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } catch (_: Exception) {}
                    }
                }
            }
            val del = TextView(context).apply {
                text = "⌫ Удалить"; setTextColor(0xFFEF9A9A.toInt()); textSize = 15f; gravity = Gravity.CENTER
                setPadding(0, 18, 0, 0)
                setOnClickListener { if (number.isNotEmpty()) { number.deleteCharAt(number.length - 1); render() } }
            }
            col.addView(call); col.addView(del)
            addView(col)
            render()
        }
        private fun render() { display.text = number.toString().ifEmpty { "Введите номер" } }
    }

    /** Small top-center arrow opening the quick panel. */
    class TopArrow(context: Context, onClick: () -> Unit) : TextView(context) {
        init {
            text = "⌄"
            setTextColor(0xCCFFFFFF.toInt())
            textSize = 20f
            gravity = Gravity.CENTER
            background = android.graphics.drawable.GradientDrawable().apply {
                shape = android.graphics.drawable.GradientDrawable.OVAL
                setColor(0x44000000); setStroke(1, 0x55FFFFFF)
            }
            val s = (34 * resources.displayMetrics.density).toInt()
            layoutParams = FrameLayout.LayoutParams(s, s).apply {
                gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
                topMargin = (10 * resources.displayMetrics.density).toInt()
            }
            setOnClickListener { onClick() }
        }
    }
}
