package com.vibe.launcher

import android.animation.ValueAnimator
import android.app.Activity
import android.graphics.RenderEffect
import android.graphics.Shader
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.text.method.ScrollingMovementMethod
import android.view.Gravity
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

/**
 * New six-scene onboarding. All artwork is drawn by hand with Canvas,
 * so it needs no downloaded images and works offline.
 */
class VibeOnboarding(
    private val activity: Activity,
    private val prefs: LauncherPrefs,
    private val onFinish: () -> Unit
) : FrameLayout(activity) {

    private val bg = View(context).apply {
        setBackgroundColor(0xFF000000.toInt())
        layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)
    }
    private val scene = FrameLayout(context).apply {
        layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)
    }
    private var step = 0

    init {
        addView(bg); addView(scene)
        show(0)
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()


    private fun applyBlurEffect(v: View, radius: Float) {
        v.setRenderEffect(RenderEffect.createBlurEffect(radius, radius, Shader.TileMode.CLAMP))
    }


    private fun clearBlurEffect(v: View) { v.setRenderEffect(null) }
    private fun swap(view: View) {
        scene.removeAllViews()
        scene.addView(view, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
        view.alpha = 0f
        view.animate().alpha(1f).setDuration(300).start()
    }

    private fun show(s: Int) {
        step = s
        try {
            when (s) {
                0 -> swap(SplashScene { show(1) })
                1 -> swap(GreetingScene { show(2) })
                2 -> swap(DesktopChoiceScene { show(3) })
                3 -> swap(AgreementScene { show(4) })
                4 -> swap(PresentationScene { show(5) })
                5 -> swap(FinalScene { finish() })
            }
        } catch (t: Throwable) {
            // Last-resort screen for old devices - never leave the user stuck.
            val fallback = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setBackgroundColor(0xFF06070D.toInt())
                setPadding(dp(24), dp(24), dp(24), dp(24))
                addView(TextView(context).apply {
                    text = "Vibe Launcher"; setTextColor(Color.WHITE); textSize = 24f
                    gravity = Gravity.CENTER; setTypeface(typeface, android.graphics.Typeface.BOLD)
                })
                addView(TextView(context).apply {
                    text = "Не удалось показать экран настройки. Нажмите «Продолжить», чтобы открыть рабочий стол."
                    setTextColor(0xAAFFFFFF.toInt()); textSize = 14f; gravity = Gravity.CENTER
                    layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(20) }
                })
                addView(Button(context).apply {
                    text = "Продолжить"
                    layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(54)).apply { topMargin = dp(30) }
                    setOnClickListener { finish() }
                })
            }
            swap(fallback)
        }
    }

    private fun finish() {
        prefs.welcomeDone = true
        animate().alpha(0f).setDuration(360).withEndAction {
            try { (parent as? FrameLayout)?.removeView(this) } catch (_: Exception) {}
            try { onFinish() } catch (_: Exception) {}
        }.start()
    }

    // ---------- Scene 1: O eye + particle logo + glass button ----------
    private inner class SplashScene(private val next: () -> Unit) : FrameLayout(context) {
        private val eye = EyeView(context).apply {
            layoutParams = LayoutParams(dp(120), dp(120)).apply { gravity = Gravity.CENTER; topMargin = -dp(150) }
        }
        private val logo = ParticleWordView(context).apply {
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, dp(170)).apply { gravity = Gravity.CENTER; topMargin = dp(40) }
        }
        private val button = GlassButton(context, "Начать").apply {
            layoutParams = LayoutParams(dp(280), dp(66)).apply { gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL; bottomMargin = dp(90) }
        }

        init {
            setBackgroundColor(0xFF000000.toInt())
            addView(eye); addView(logo); addView(button)
            eye.start { logo.start(); button.postDelayed({ button.appear() }, 900) }
            button.onClick = { button.press { next() } }
        }
    }

    private inner class EyeView(context: Context) : View(context) {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        private var open = 0f
        private var blink = 0f
        private var done: (() -> Unit)? = null
        fun start(after: () -> Unit) {
            done = after
            ValueAnimator.ofFloat(0f, 1f).apply {
                duration = 620
                addUpdateListener { open = it.animatedValue as Float; invalidate() }
                addListener(object : android.animation.AnimatorListenerAdapter() {
                    override fun onAnimationEnd(animation: android.animation.Animator) {
                        ValueAnimator.ofFloat(0f, 1f, 0f, 1f, 0f).apply {
                            duration = 620
                            addUpdateListener { blink = it.animatedValue as Float; invalidate() }
                            addListener(object : android.animation.AnimatorListenerAdapter() {
                                override fun onAnimationEnd(animation: android.animation.Animator) {
                                    animate().alpha(0f).setDuration(220).withEndAction { done?.invoke() }.start()
                                }
                            })
                            start()
                        }
                    }
                })
            }.start()
        }
        override fun onDraw(c: Canvas) {
            super.onDraw(c)
            val cx = width / 2f; val cy = height / 2f
            val r = minOf(width, height) * 0.30f * open
            val squash = 1f - blink * 0.86f
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 9f * resources.displayMetrics.density
            paint.color = 0xFFFFFFFF.toInt()
            c.save()
            c.translate(cx, cy)
            c.scale(1f, squash)
            c.drawCircle(0f, 0f, r, paint)
            paint.color = 0x66448AFF.toInt()
            paint.strokeWidth = 3f * resources.displayMetrics.density
            c.drawCircle(0f, 0f, r * 0.74f, paint)
            c.restore()
        }
    }

    private inner class ParticleWordView(context: Context) : View(context) {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        private var points = mutableListOf<Pair<Float, Float>>()
        private var progress = 0f
        fun start() {
            val bmp = android.graphics.Bitmap.createBitmap(width.coerceAtLeast(1), height.coerceAtLeast(1), android.graphics.Bitmap.Config.ARGB_8888)
            val c = android.graphics.Canvas(bmp)
            val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; textSize = height * 0.62f; textAlign = Paint.Align.CENTER; typeface = android.graphics.Typeface.DEFAULT_BOLD }
            c.drawText("Vibe", width / 2f, height * 0.72f, p)
            points = mutableListOf()
            val step = if (BuildConfig.LEGACY) 12 else 8
            val cap = if (BuildConfig.LEGACY) 300 else 900
            for (y in 0 until bmp.height step step) for (x in 0 until bmp.width step step) {
                if (android.graphics.Color.alpha(bmp.getPixel(x, y)) > 100) points.add(x.toFloat() to y.toFloat())
                if (points.size >= cap) break
            }
            ValueAnimator.ofFloat(0f, 1f).apply {
                duration = 1050
                interpolator = DecelerateInterpolator(2f)
                addUpdateListener { progress = it.animatedValue as Float; invalidate() }
            }.start()
        }
        override fun onDraw(c: Canvas) {
            super.onDraw(c)
            val bgGrad = android.graphics.LinearGradient(0f, 0f, width.toFloat(), height.toFloat(),
                intArrayOf(0x55FF80AB, 0x55B388FF, 0x33FFFFFF), null, android.graphics.Shader.TileMode.CLAMP)
            paint.shader = bgGrad; paint.alpha = (progress * 200).toInt().coerceIn(0, 255)
            c.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
            paint.shader = null; paint.alpha = 255
            points.forEachIndexed { i, pt ->
                val delay = (i % 40) * 0.004f
                val p = (progress - delay).coerceIn(0f, 1f)
                if (p <= 0f) return@forEachIndexed
                val x = pt.first
                val y = pt.second + (1f - p) * height * 1.2f
                paint.color = Color.argb((p * 255).toInt().coerceIn(0, 255), 255, 255, 255)
                c.drawCircle(x, y, 2.4f + p * 1.6f, paint)
            }
        }
    }

    private inner class GlassButton(context: Context, label: String) : TextView(context) {
        var onClick: (() -> Unit)? = null
        private var pressed = 0f
        init {
            text = label; textSize = 18f; gravity = Gravity.CENTER
            setTextColor(Color.WHITE); typeface = android.graphics.Typeface.DEFAULT_BOLD
            alpha = 0f
        }
        fun appear() {
            animate().alpha(1f).translationY(0f).setDuration(400).setInterpolator(DecelerateInterpolator(2f)).start()
        }
        fun press(after: () -> Unit) {
            animate().scaleX(0.92f).scaleY(0.82f).translationY(dp(6).toFloat()).setDuration(110).withEndAction {
                animate().scaleX(1f).scaleY(1f).translationY(0f).setDuration(220)
                    .setInterpolator(android.view.animation.OvershootInterpolator(1.4f)).withEndAction(after).start()
            }.start()
        }
        override fun onAttachedToWindow() {
            super.onAttachedToWindow()
            background = android.graphics.drawable.GradientDrawable().apply {
                cornerRadius = 33f * resources.displayMetrics.density
                setColor(0xCC2962FF.toInt())
                setStroke((2 * resources.displayMetrics.density).toInt(), 0x99FFFFFF.toInt())
            }
            setOnClickListener { onClick?.invoke() }
        }
    }

    // ---------- Scene 2: multilingual greeting ----------
    private inner class GreetingScene(next: () -> Unit) : LinearLayout(context) {
        private val label = TextView(context).apply {
            textSize = 30f; setTextColor(Color.WHITE); gravity = Gravity.CENTER
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply { gravity = Gravity.CENTER }
        }
        private val langs = listOf("Добро пожаловать", "Welcome", "Bienvenue", "Willkommen", "Bienvenido", "ようこそ", "مرحبا")
        private var idx = 0
        init {
            orientation = VERTICAL; setBackgroundColor(0xFF05060C.toInt())
            addView(label); addView(GlassButton(context, "Продолжить").apply {
                layoutParams = LayoutParams(dp(280), dp(64)).apply { gravity = Gravity.CENTER_HORIZONTAL; topMargin = dp(120) }
                alpha = 1f
                onClick = next
            })
            cycle()
        }
        private fun cycle() {
            label.text = langs[idx % langs.size]
            label.alpha = 0f
            label.translationY = dp(18).toFloat()
            label.animate().alpha(1f).translationY(0f).setDuration(420).start()
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                applyBlurEffect(label, 18f)
                label.postDelayed({ clearBlurEffect(label) }, 420)
            }
            idx++
            postDelayed({ if (parent != null) cycle() }, 1500)
        }
    }

    // ---------- Scene 3: two live phone cards ----------
    private inner class DesktopChoiceScene(next: () -> Unit) : LinearLayout(context) {
        init {
            orientation = VERTICAL; gravity = Gravity.CENTER; setBackgroundColor(0xFF06070D.toInt())
            val title = TextView(context).apply { text = "Как показать приложения?"; setTextColor(Color.WHITE); textSize = 22f; gravity = Gravity.CENTER; setTypeface(typeface, android.graphics.Typeface.BOLD) }
            addView(title)
            val row = LinearLayout(context).apply { orientation = HORIZONTAL; gravity = Gravity.CENTER }
            val all = PhoneCardView(context, false)
            val drawer = PhoneCardView(context, true)
            all.layoutParams = LayoutParams(dp(150), dp(280)).apply { setMargins(dp(8), dp(24), dp(8), 0) }
            drawer.layoutParams = LayoutParams(dp(150), dp(280)).apply { setMargins(dp(8), dp(24), dp(8), 0) }
            all.chosen = true
            all.onSelect = { all.chosen = true; drawer.chosen = false; prefs.homeIconsFromDrawer = false; invalidate() }
            drawer.onSelect = { drawer.chosen = true; all.chosen = false; prefs.homeIconsFromDrawer = true; invalidate() }
            row.addView(all); row.addView(drawer); addView(row)
            val captions = LinearLayout(context).apply { orientation = HORIZONTAL; gravity = Gravity.CENTER }
            val c1 = TextView(context).apply {
                text = "Все иконки на столах"; setTextColor(if (all.chosen) Color.WHITE else 0x99FFFFFF.toInt())
                textSize = 12f; gravity = Gravity.CENTER
                layoutParams = LayoutParams(dp(150), LayoutParams.WRAP_CONTENT).apply { setMargins(dp(8), dp(6), dp(8), 0) }
            }
            val c2 = TextView(context).apply {
                text = "Меню приложений"; setTextColor(if (drawer.chosen) Color.WHITE else 0x99FFFFFF.toInt())
                textSize = 12f; gravity = Gravity.CENTER
                layoutParams = LayoutParams(dp(150), LayoutParams.WRAP_CONTENT).apply { setMargins(dp(8), dp(6), dp(8), 0) }
            }
            all.onSelect = { all.chosen = true; drawer.chosen = false; prefs.homeIconsFromDrawer = false; c1.setTextColor(Color.WHITE); c2.setTextColor(0x99FFFFFF.toInt()); invalidate() }
            drawer.onSelect = { drawer.chosen = true; all.chosen = false; prefs.homeIconsFromDrawer = true; c2.setTextColor(Color.WHITE); c1.setTextColor(0x99FFFFFF.toInt()); invalidate() }
            captions.addView(c1); captions.addView(c2); addView(captions)
            addView(GlassButton(context, "Продолжить").apply {
                layoutParams = LayoutParams(dp(280), dp(62)).apply { gravity = Gravity.CENTER_HORIZONTAL; topMargin = dp(28) }
                alpha = 1f
                onClick = next
            })
        }
    }

    private inner class PhoneCardView(context: Context, private val withDrawer: Boolean) : View(context) {
        var chosen = false
        var onSelect: (() -> Unit)? = null
        private var page = 0f
        private val anim = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 1400; repeatCount = ValueAnimator.INFINITE
            addUpdateListener { page = it.animatedValue as Float; invalidate() }
        }
        init {
            setOnClickListener { onSelect?.invoke() }
            anim.start()
        }
        override fun onAttachedToWindow() { super.onAttachedToWindow(); if (!anim.isRunning) anim.start() }
        override fun onDetachedFromWindow() { anim.cancel(); super.onDetachedFromWindow() }
        override fun onDraw(c: Canvas) {
            super.onDraw(c)
            val p = Paint(Paint.ANTI_ALIAS_FLAG)
            val d = resources.displayMetrics.density
            p.color = if (chosen) 0xFF2962FF.toInt() else 0x33000000
            p.style = Paint.Style.STROKE; p.strokeWidth = 5f * d
            p.shader = if (chosen) android.graphics.LinearGradient(0f, 0f, width.toFloat(), height.toFloat(),
                intArrayOf(0xFF448AFF.toInt(), 0xFF7C4DFF.toInt()), null, android.graphics.Shader.TileMode.CLAMP) else null
            val r = RectF(4f, 4f, width - 4f, height - 4f)
            c.drawRoundRect(r, 26f * d, 26f * d, p)
            p.shader = null; p.style = Paint.Style.FILL
            p.color = 0xFF11131C.toInt(); c.drawRoundRect(RectF(14f, 14f, width - 14f, height - 14f), 22f * d, 22f * d, p)
            if (withDrawer) {
                for (i in 0..2) {
                    p.color = Color.HSVToColor(floatArrayOf(((i * 67) % 360).toFloat(), 0.6f, 0.95f))
                    c.drawRoundRect(32f * d + i * 38f * d, 72f * d, 56f * d + i * 38f * d, 96f * d, 8f * d, 8f * d, p)
                }
                val rise = (page % 1f) * 150f * d
                p.color = 0xDD151A26.toInt()
                c.drawRoundRect(18f * d, height - 20f * d - rise, width - 18f * d, height - 18f * d, 16f * d, 16f * d, p)
                for (i in 0..8) {
                    p.color = Color.HSVToColor(floatArrayOf(((i * 41) % 360).toFloat(), 0.5f, 0.9f))
                    val x = 30f * d + (i % 3) * 36f * d
                    val y = height - 14f * d - rise + (i / 3) * 28f * d
                    if (y < 0f) continue
                    c.drawCircle(x, y, 9f * d, p)
                }
            } else {
                val shift = (page % 1f) * 46f * d
                for (i in 0..11) {
                    val col = i % 3; val row = i / 3
                    val x = 28f * d + col * 36f * d - shift
                    val y = 66f * d + row * 40f * d
                    if (x < 18f * d || x > width - 40f * d) continue
                    p.color = Color.HSVToColor(floatArrayOf(((i * 47) % 360).toFloat(), 0.6f, 0.95f))
                    c.drawRoundRect(x, y, x + 26f * d, y + 26f * d, 8f * d, 8f * d, p)
                }
            }
            p.color = 0x55FFFFFF
            c.drawRoundRect(24f * d, height - 52f * d, width - 24f * d, height - 22f * d, 14f * d, 14f * d, p)
        }
    }

    // ---------- Scene 4: agreement, simplified for older devices ----------
    private inner class AgreementScene(next: () -> Unit) : LinearLayout(context) {
        init {
            orientation = VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setBackgroundColor(0xFF05120C.toInt())
            setPadding(dp(20), dp(24), dp(20), dp(24))

            val shield = VibeIconView(context).apply {
                kind = "shield"; tint = 0xFF69F0AE.toInt()
                layoutParams = LayoutParams(dp(72), dp(72)).apply { gravity = Gravity.CENTER_HORIZONTAL }
            }
            addView(shield)

            val title = TextView(context).apply {
                text = "Соглашение Vibe Launcher"
                setTextColor(Color.WHITE); textSize = 18f
                setTypeface(typeface, android.graphics.Typeface.BOLD)
                gravity = Gravity.CENTER
                layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply { topMargin = dp(14) }
            }
            addView(title)

            val document = (
                "Политика конфиденциальности. Настройки, раскладка иконок и стили хранятся только на этом устройстве и не отправляются на сервер.\n\n" +
                "Условия использования. Вы свободно настраиваете стол, обои и анимации.\n\n" +
                "Обрабатываемые данные. Уведомления — через разрешение Notification Listener. Доступ к камере и местоположению запрашивается только когда включена соответствующая функция.\n\n" +
                "Разрешения. Отказ от необязательных разрешений не блокирует работу лаунчера.\n"
                )
            val text = TextView(context).apply {
                this.text = document
                setTextColor(0xCCFFFFFF.toInt()); textSize = 13f
                layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, 0, 1f).apply { setMargins(0, dp(12), 0, dp(12)) }
            }
            addView(text)

            val btn = Button(context).apply {
                this.text = "Продолжить"
                setTextColor(Color.WHITE)
                background = android.graphics.drawable.GradientDrawable().apply {
                    cornerRadius = 28f * resources.displayMetrics.density
                    setColor(0xFF2E7D32.toInt())
                }
                layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, dp(56)).apply { gravity = Gravity.CENTER_HORIZONTAL }
                setOnClickListener { next() }
            }
            addView(btn)
        }
    }

    // ---------- Scene 5: three hand-drawn presentation cards ----------
    private inner class PresentationScene(next: () -> Unit) : FrameLayout(context) {
        private var idx = 0
        private val art = PresentationArtView(context)
        private val caption = TextView(context).apply { setTextColor(Color.WHITE); textSize = 19f; gravity = Gravity.CENTER; setTypeface(typeface, android.graphics.Typeface.BOLD) }
        init {
            setBackgroundColor(0xFF070B1A.toInt())
            val grad = View(context).apply { setBackgroundColor(0xFF121A3A.toInt()); layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT) }
            addView(grad)
            art.layoutParams = LayoutParams(dp(320), dp(200)).apply { gravity = Gravity.CENTER; topMargin = -dp(80) }
            addView(art)
            caption.layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply { gravity = Gravity.CENTER; topMargin = dp(150) }
            addView(caption)
            val btn = GlassButton(context, "Продолжить").apply {
                layoutParams = LayoutParams(dp(280), dp(62)).apply { gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL; bottomMargin = dp(70) }
                alpha = 1f; onClick = { idx++; if (idx >= 3) next() else update() }
            }
            addView(btn)
            update()
        }
        private fun update() {
            art.kind = idx
            caption.text = when (idx) {
                0 -> "Новые анимации opened приложений"
                1 -> "Новые стеклянные виджеты"
                else -> "Новый центр управления"
            }
        }
    }

    private inner class PresentationArtView(context: Context) : View(context) {
        var kind = 0
            set(value) { field = value; invalidate() }
        override fun onDraw(c: Canvas) {
            super.onDraw(c)
            val p = Paint(Paint.ANTI_ALIAS_FLAG)
            val d = resources.displayMetrics.density
            p.shader = android.graphics.LinearGradient(0f, 0f, width.toFloat(), height.toFloat(),
                intArrayOf(0xFF1A237E.toInt(), 0xFF7C4DFF.toInt(), 0xFFFF80AB.toInt()), null, android.graphics.Shader.TileMode.CLAMP)
            c.drawRoundRect(RectF(0f, 0f, width.toFloat(), height.toFloat()), 28f * d, 28f * d, p)
            p.shader = null
            when (kind) {
                0 -> {
                    val x = width * 0.42f; val y = height * 0.3f
                    p.color = 0xCCFFFFFF.toInt()
                    c.drawRoundRect(RectF(x, y, x + 90f * d, y + 130f * d), 18f * d, 18f * d, p)
                    p.color = 0xFF448AFF.toInt()
                    c.drawRoundRect(RectF(x + 12f * d, y + 14f * d, x + 78f * d, y + 60f * d), 10f * d, 10f * d, p)
                    for (i in 0..5) { p.color = Color.argb(120 - i * 15, 130, 180, 255); c.drawLine(x + 45f * d, y + 70f * d, x + (40 + i * 24) * d, y + (90 + i * 8) * d, p) }
                }
                1 -> {
                    for (i in 0..2) {
                        val x = 20f * d + i * 100f * d
                        p.color = 0x33FFFFFF; c.drawRoundRect(RectF(x, 40f * d, x + 88f * d, 150f * d), 16f * d, 16f * d, p)
                        p.color = Color.WHITE; c.drawCircle(x + 44f * d, 80f * d, 18f * d, p)
                    }
                }
                else -> {
                    p.color = 0x33FFFFFF; c.drawRoundRect(RectF(32f * d, 26f * d, width - 32f * d, height - 26f * d), 22f * d, 22f * d, p)
                    for (i in 0..5) {
                        val x = 48f * d + (i % 3) * 78f * d; val y = 60f * d + (i / 3) * 66f * d
                        p.color = if (i == 2) 0xFFFFD54F.toInt() else 0x99FFFFFF.toInt()
                        c.drawCircle(x, y, 18f * d, p)
                    }
                }
            }
        }
    }

    // ---------- Scene 6: final splash with Next easter egg ----------
    private inner class FinalScene(private val done: () -> Unit) : FrameLayout(context) {
        private val eye = EyeView(context).apply { layoutParams = LayoutParams(dp(96), dp(96)).apply { gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL; topMargin = dp(110) } }
        private val brand = TextView(context).apply {
            text = "Vibe Launcher"; setTextColor(Color.WHITE); textSize = 26f
            gravity = Gravity.CENTER; alpha = 0f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT).apply { gravity = Gravity.CENTER }
        }
        private val fireworks = FireworksView(context).apply { layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT) }
        private var taps = 0
        init {
            setBackgroundColor(0xFF000000.toInt())
            addView(eye); addView(brand); addView(fireworks)
            postDelayed({ eye.start { showBrand() } }, 400)
        }
        private fun showBrand() {
            brand.animate().alpha(1f).setDuration(700).start()
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                applyBlurEffect(brand, 20f)
                brand.postDelayed({ clearBlurEffect(brand) }, 700)
            }
            postDelayed({ next.animate().alpha(1f).translationY(0f).setDuration(500).start() }, 2000)
        }
        private val next = TextView(context).apply {
            text = "Next"; setTextColor(0xFF448AFF.toInt()); textSize = 22f; gravity = Gravity.CENTER
            setTypeface(typeface, android.graphics.Typeface.BOLD); alpha = 0f; translationY = dp(40).toFloat()
            layoutParams = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
                gravity = Gravity.CENTER; topMargin = dp(80)
            }
        }
        init {
            addView(next)
            val continueBtn = GlassButton(context, "Продолжить").apply {
                layoutParams = LayoutParams(dp(280), dp(62)).apply { gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL; bottomMargin = dp(70) }
                alpha = 1f
                onClick = done
            }
            addView(continueBtn)
            next.setOnClickListener {
                taps++
                next.animate().scaleX(0.9f).scaleY(0.9f).setDuration(80).withEndAction {
                    next.animate().scaleX(1f).scaleY(1f).setDuration(140).start()
                }.start()
                if (taps >= 5) {
                    fireworks.burst()
                    postDelayed(done, 900)
                } else if (taps == 4) {
                    android.widget.Toast.makeText(context, "Ещё один…", android.widget.Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private inner class FireworksView(context: Context) : View(context) {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        private var progress = 0f
        private var active = false
        fun burst() {
            active = true; progress = 0f
            ValueAnimator.ofFloat(0f, 1f).apply { duration = 1100; addUpdateListener { progress = it.animatedValue as Float; invalidate() } }.start()
        }
        override fun onDraw(c: Canvas) {
            super.onDraw(c)
            if (!active) return
            val cx = width / 2f; val cy = height * 0.72f
            for (i in 0..63) {
                val a = i * 0.098f
                val d = progress * (140f + (i % 5) * 40f) * resources.displayMetrics.density
                paint.color = Color.argb(((1f - progress) * 255).toInt().coerceIn(0, 255),
                    if (i % 2 == 0) 255 else 120, if (i % 3 == 0) 220 else 160, 120)
                c.drawCircle(cx + Math.cos(a.toDouble()).toFloat() * d, cy + Math.sin(a.toDouble()).toFloat() * d,
                    (3f + (1f - progress) * 4f) * resources.displayMetrics.density, paint)
            }
        }
    }
}
