package com.vibe.launcher

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import android.view.animation.DecelerateInterpolator
import kotlin.math.cos
import kotlin.math.sin

/** Landing effects for the "new closing effects" beta category. */
class VibeCloseEffects @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    var effect: String = "wave"
    var intensity: Int = 70
    var speed: Int = 100
    var radius: Int = 120
    var wave: Int = 60
    var particles: Int = 24
    var fade: Int = 500
    var onDone: (() -> Unit)? = null

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var progress = 0f
    private var animator: ValueAnimator? = null
    private val seeds = FloatArray(64) { (it * 0.6180339887f) % 1f }

    fun start() {
        animator?.cancel()
        progress = 0f
        val dur = (fade.toFloat() * (100f / speed.coerceAtLeast(30))).toLong().coerceIn(150L, 2200L)
        animator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = dur
            interpolator = DecelerateInterpolator(1.8f)
            addUpdateListener { progress = it.animatedValue as Float; postInvalidateOnAnimation() }
            start()
        }
        postDelayed({ onDone?.invoke() }, dur + 60)
    }

    override fun onDetachedFromWindow() {
        animator?.cancel(); animator = null
        super.onDetachedFromWindow()
    }

    override fun onDraw(c: Canvas) {
        super.onDraw(c)
        val cx = width / 2f; val cy = height / 2f
        if (width <= 0 || height <= 0) return
        val p = progress
        val r = radius * resources.displayMetrics.density * (0.3f + p)
        val amp = intensity / 100f
        when (effect) {
            "fire", "thor", "shockwave", "liquid" -> {
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = (3f + wave / 20f) * resources.displayMetrics.density
                val color = when (effect) {
                    "fire" -> 0xFFFF7043.toInt(); "thor" -> 0xFFFFD54F.toInt()
                    "liquid" -> 0xFF82E9FF.toInt(); else -> 0xFFB388FF.toInt()
                }
                repeat(3) { i ->
                    paint.color = Color.argb(((1f - p) * 180).toInt().coerceIn(0, 255), Color.red(color), Color.green(color), Color.blue(color))
                    c.drawCircle(cx, cy, r * (0.5f + i * 0.3f), paint)
                }
                paint.style = Paint.Style.FILL
            }
            "ice" -> {
                repeat(particles.coerceAtMost(48)) { i ->
                    val a = seeds[i % seeds.size] * 6.28f
                    val d = r * seeds[(i + 7) % seeds.size]
                    val x = cx + cos(a) * d; val y = cy + sin(a) * d
                    paint.color = Color.argb(((1f - p) * 200).toInt().coerceIn(0, 255), 200, 235, 255)
                    c.drawCircle(x, y, (3f + amp * 4f) * resources.displayMetrics.density * (1f - p), paint)
                }
            }
            "scanner" -> {
                val y = cy - r + (2f * r) * p
                paint.color = Color.argb(((1f - p) * 220).toInt().coerceIn(0, 255), 130, 230, 255)
                c.drawRect(cx - r, y - 2f, cx + r, y + 2f, paint)
            }
            "electric" -> {
                paint.color = Color.argb(((1f - p) * 230).toInt().coerceIn(0, 255), 255, 240, 150)
                paint.strokeWidth = 2f * resources.displayMetrics.density
                paint.style = Paint.Style.STROKE
                repeat(particles.coerceAtMost(32)) { i ->
                    val a = seeds[i % seeds.size] * 6.28f
                    var x = cx; var y = cy
                    for (j in 1..4) {
                        val nx = cx + cos(a + j * 0.15f) * r * j / 4f + (seeds[(i + j) % seeds.size] - 0.5f) * 12f
                        val ny = cy + sin(a + j * 0.15f) * r * j / 4f
                        c.drawLine(x, y, nx, ny, paint)
                        x = nx; y = ny
                    }
                }
                paint.style = Paint.Style.FILL
            }
            "magnetic" -> {
                val d = r * (1f - p)
                paint.color = Color.argb(((1f - p) * 200).toInt().coerceIn(0, 255), 130, 180, 255)
                c.drawCircle(cx + d, cy + d * 0.3f, (6f + amp * 10f) * resources.displayMetrics.density * (1f - p), paint)
            }
            "pixel", "burst" -> {
                repeat(particles.coerceAtMost(60)) { i ->
                    val a = seeds[i % seeds.size] * 6.28f
                    val d = r * p * (0.4f + seeds[(i + 3) % seeds.size])
                    val s = (4f + amp * 7f) * resources.displayMetrics.density * (1f - p)
                    paint.color = Color.argb(((1f - p) * 255).toInt().coerceIn(0, 255), 255, 255, 255)
                    c.drawRect(cx + cos(a) * d, cy + sin(a) * d, cx + cos(a) * d + s, cy + sin(a) * d + s, paint)
                }
            }
            "wave", else -> {
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = (3f + wave / 15f) * resources.displayMetrics.density
                repeat(3) { i ->
                    val phase = p - i * 0.16f
                    if (phase <= 0f) return@repeat
                    paint.color = Color.argb(((1f - phase) * 170).toInt().coerceIn(0, 255), 140, 170, 255)
                    c.drawCircle(cx, cy, r * phase, paint)
                }
                paint.style = Paint.Style.FILL
            }
        }
    }
}
