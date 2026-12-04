package com.vibe.launcher

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.Gravity
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.widget.Button
import android.widget.CheckBox
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView

/** Small white cubes assembling like Tetris, then icons "bloom". */
class TetrisLoadingView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var progress = 0f
    private var animator: ValueAnimator? = null
    var onDone: (() -> Unit)? = null

    fun start() {
        animator?.cancel()
        animator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 1250
            interpolator = DecelerateInterpolator(1.6f)
            addUpdateListener {
                progress = it.animatedValue as Float
                postInvalidateOnAnimation()
            }
            start()
        }
        postDelayed({ onDone?.invoke() }, 1320)
    }

    override fun onDetachedFromWindow() {
        animator?.cancel(); animator = null
        super.onDetachedFromWindow()
    }

    override fun onDraw(c: Canvas) {
        super.onDraw(c)
        val w = width; val h = height
        if (w <= 0 || h <= 0) return
        val size = (minOf(w, h) * 0.045f).coerceAtLeast(6f)
        val gap = size * 1.35f
        val cols = 7
        val rows = 5
        val ox = (w - cols * gap) / 2f
        val oy = (h - rows * gap) / 2f
        val pattern = intArrayOf(
            0, 0, 1, 1, 0, 0, 0,
            0, 1, 1, 0, 0, 0, 0,
            0, 0, 1, 1, 1, 0, 0,
            0, 0, 0, 1, 1, 0, 0,
            0, 0, 0, 1, 0, 0, 0
        )
        for (r in 0 until rows) for (col in 0 until cols) {
            val idx = r * cols + col
            if (pattern[idx] == 0) continue
            val delay = idx * 0.018f
            val p = (progress - delay).coerceIn(0f, 1f)
            if (p <= 0f) continue
            val fall = (1f - p) * h * 0.55f
            val sc = if (p > 0.8f) 1f + (p - 0.8f) * 1.6f else p
            val x = ox + col * gap
            val y = oy + r * gap - fall
            paint.color = Color.argb((180 + 75 * p).toInt().coerceIn(0, 255), 255, 255, 255)
            val half = size * sc / 2f
            c.drawRoundRect(x - half, y - half, x + half, y + half, size * 0.18f, size * 0.18f, paint)
            if (p > 0.85f) {
                paint.color = Color.argb(((p - 0.85f) * 500f).toInt().coerceIn(0, 80), 180, 140, 255)
                c.drawCircle(x, y, size * 1.8f * (p - 0.85f), paint)
            }
        }
    }
}

/** Five-page first-run flow. Built by hand, no layout XML. */
class OnboardingView(
    context: Context,
    private val prefs: LauncherPrefs,
    private val onFinish: () -> Unit
) : FrameLayout(context) {

    private var step = 0
    private val bg = View(context).apply {
        setBackgroundColor(0xFF08080C.toInt())
        layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)
    }
    private val icon = VibeIconView(context).apply {
        kind = "style"
        tint = Color.WHITE
        layoutParams = LayoutParams(dp(84), dp(84)).apply { gravity = Gravity.CENTER }
    }
    private val title = TextView(context).apply {
        setTextColor(Color.WHITE)
        textSize = 30f
        gravity = Gravity.CENTER
        typeface = android.graphics.Typeface.DEFAULT_BOLD
        layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply {
            gravity = Gravity.CENTER; topMargin = dp(110)
        }
    }
    private val underline = View(context).apply {
        setBackgroundColor(0xFF69F0AE.toInt())
        alpha = 0f
        layoutParams = LayoutParams(dp(120), dp(4)).apply { gravity = Gravity.CENTER; topMargin = dp(180) }
    }
    private val subtitle = TextView(context).apply {
        setTextColor(0xCCFFFFFF.toInt())
        textSize = 15f
        gravity = Gravity.CENTER
        layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply {
            gravity = Gravity.CENTER; topMargin = dp(250)
        }
    }
    private val options = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER
        layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply {
            gravity = Gravity.CENTER; topMargin = dp(320)
        }
    }
    private val next = TextView(context).apply {
        text = "→"
        setTextColor(Color.WHITE)
        textSize = 26f
        gravity = Gravity.CENTER
        background = android.graphics.drawable.GradientDrawable().apply {
            shape = android.graphics.drawable.GradientDrawable.OVAL
            setColor(0xFF7C4DFF.toInt())
        }
        layoutParams = LayoutParams(dp(64), dp(64)).apply {
            gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL; bottomMargin = dp(56)
        }
    }
    private val greetings = listOf("Hello", "Привет", "Hola", "Bonjour", "こんにちは", " مرحبا")

    init {
        addView(bg)
        addView(underline)
        addView(icon)
        addView(title)
        addView(subtitle)
        addView(options)
        addView(next)
        next.setOnClickListener { advance() }
        showStep(0)
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun fadeSwap(block: () -> Unit) {
        val views = listOf(title, subtitle, options, icon)
        views.forEach { it.animate().alpha(0f).setDuration(140).start() }
        postDelayed({
            block()
            views.forEach { it.animate().alpha(1f).setDuration(220).start() }
        }, 160)
    }

    private fun showStep(s: Int) {
        step = s
        options.removeAllViews()
        underline.alpha = 0f
        when (s) {
            0 -> {
                icon.kind = "style"; icon.tint = Color.WHITE
                title.text = "VIBE LAUNCHER"
                subtitle.text = "Добро пожаловать"
                next.text = "→"
                animateSplash()
            }
            1 -> {
                icon.kind = "style"; icon.tint = 0xFFB388FF.toInt()
                title.text = greetings[step % greetings.size]
                subtitle.text = "Сила в simplicity. Настрой лаунчер под себя."
                next.text = "→"
            }
            2 -> {
                icon.kind = "shield"; icon.tint = 0xFF69F0AE.toInt()
                title.text = "Доверие"
                subtitle.text = "Разрешите обработку данных — настройки останутся на устройстве."
                next.text = "✓"
            }
            3 -> {
                icon.kind = "drawer"; icon.tint = 0xFF82E9FF.toInt()
                title.text = "Рабочий стол"
                subtitle.text = "С меню приложений или без?"
                lateinit var b1: Button
                val b2 = Button(context).apply {
                    text = "Все иконки на столе"
                    setOnClickListener { prefs.homeIconsFromDrawer = false; updateChoice(this, b1); next.isEnabled = true }
                }
                b1 = Button(context).apply {
                    text = "С меню приложений"
                    setOnClickListener { prefs.homeIconsFromDrawer = true; updateChoice(this, b2); next.isEnabled = true }
                }
                options.addView(b1); options.addView(b2)
                next.text = "→"
                updateChoice(if (prefs.homeIconsFromDrawer) b1 else b2, if (prefs.homeIconsFromDrawer) b2 else b1)
            }
            4 -> {
                icon.kind = "gear"; icon.tint = 0xFFFFD180.toInt()
                title.text = "Новые функции"
                subtitle.text = "Включить сразу?"
                val c1 = CheckBox(context).apply { text = "Мини-громкость"; isChecked = prefs.volumePanelEnabled; setOnCheckedChangeListener { _, v -> prefs.volumePanelEnabled = v } }
                val c2 = CheckBox(context).apply { text = "Анимации иконок"; isChecked = prefs.tweakPressBreath; setOnCheckedChangeListener { _, v -> prefs.tweakPressBreath = v; prefs.tweakPlaceWave = v; prefs.tweakCloseSpark = v } }
                val c3 = CheckBox(context).apply { text = "Живые обои"; isChecked = prefs.wallpaperStyle !in listOf("system", "mono"); setOnCheckedChangeListener { _, v -> if (v) prefs.wallpaperStyle = "coloros1" else prefs.wallpaperStyle = "system" } }
                listOf(c1, c2, c3).forEach { it.setTextColor(Color.WHITE); options.addView(it) }
                next.text = "✓"
            }
        }
        title.alpha = 1f; subtitle.alpha = 1f; options.alpha = 1f; icon.alpha = 1f
    }

    private fun updateChoice(selected: Button, other: Button) {
        selected.background = android.graphics.drawable.GradientDrawable().apply {
            cornerRadius = dp(10).toFloat(); setColor(0xFF2962FF.toInt()); setStroke(dp(3), 0xFF82B1FF.toInt())
        }
        other.background = android.graphics.drawable.GradientDrawable().apply {
            cornerRadius = dp(10).toFloat(); setColor(0xFF22222A.toInt())
        }
        other.setTextColor(Color.WHITE)
    }

    private fun animateSplash() {
        title.alpha = 0f
        title.animate().alpha(1f).setDuration(420).setStartDelay(180).start()
        underline.animate().alpha(1f).setDuration(260).setStartDelay(620).start()
        postDelayed({ if (step == 0) advance() }, 1900)
    }

    private fun advance() {
        if (step < 4) {
            fadeSwap { showStep(step + 1) }
        } else {
            prefs.welcomeDone = true
            playEntrance()
        }
    }

    private fun playEntrance() {
        icon.animate().translationX(-dp(90).toFloat()).scaleX(0.55f).scaleY(0.55f)
            .setDuration(500).setInterpolator(DecelerateInterpolator(2f)).start()
        title.text = ""
        postDelayed({
            val text = "Vibe Launcher"
            title.text = ""
            var i = 0
            val type = object : Runnable {
                override fun run() {
                    if (i <= text.length) {
                        title.text = text.take(i)
                        i++
                        postDelayed(this, 55)
                    }
                }
            }
            type.run()
        }, 420)
        subtitle.text = "Загрузка иконок…"
        postDelayed({
            val count = try { context.packageManager.getInstalledApplications(0).size } catch (_: Exception) { 0 }
            subtitle.text = "Найдено приложений: $count"
        }, 1300)
        postDelayed({
            animate().alpha(0f).setDuration(380).withEndAction {
                visibility = GONE
                onFinish()
            }.start()
        }, 2100)
    }
}
