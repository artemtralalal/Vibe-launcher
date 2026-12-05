package com.vibe.launcher

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import android.view.animation.DecelerateInterpolator
import java.util.Calendar
import kotlin.math.cos
import kotlin.math.sin

/**
 * Animated wallpaper used behind the launcher and the lock overlay.
 * All drawing is done by hand - no external images.
 */
class VibeWallpaperView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    var style: String = "coloros1"
        set(value) { field = value; unlockProgress = 0f; invalidate() }
    var lockMode: Boolean = false
        set(value) { field = value; invalidate() }
    var unlockProgress: Float = 0f
        private set
    var earthLocation: String = "mountains"
    var moonLocation: String = "craters"
    private var phase = 0f
    private var nudge = 0f
    private var unlockPulse = 0f
    private var ambient: ValueAnimator? = null

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val blurPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        maskFilter = BlurMaskFilter(26f, BlurMaskFilter.Blur.NORMAL)
    }

    private fun prefsPowerSaving(): Boolean = try {
        context.getSharedPreferences("launcher_prefs", android.content.Context.MODE_PRIVATE).getBoolean("power_saving", false)
    } catch (_: Exception) { false }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (ambient == null) {
            val lowRam = try {
                (context.getSystemService(android.content.Context.ACTIVITY_SERVICE) as? android.app.ActivityManager)?.isLowRamDevice == true
            } catch (_: Exception) { false }
            if (!lowRam && !prefsPowerSaving()) {
                ambient = ValueAnimator.ofFloat(0f, 1f).apply {
                    duration = 9000
                    repeatCount = ValueAnimator.INFINITE
                    addUpdateListener { phase = it.animatedValue as Float; postInvalidateOnAnimation() }
                    start()
                }
            }
        }
    }

    override fun onDetachedFromWindow() {
        ambient?.cancel(); ambient = null
        super.onDetachedFromWindow()
    }

    fun playUnlock() {
        ValueAnimator.ofFloat(unlockProgress, 1f).apply {
            duration = (if (style == "moon" || style == "earth") 1050 else 850).toLong()
            interpolator = DecelerateInterpolator(2.2f)
            addUpdateListener { unlockProgress = it.animatedValue as Float; postInvalidateOnAnimation() }
            start()
        }
        ValueAnimator.ofFloat(0f, 1f, 0f).apply {
            duration = 1250
            addUpdateListener { unlockPulse = it.animatedValue as Float; postInvalidateOnAnimation() }
            start()
        }
    }

    fun resetUnlock() { unlockProgress = 0f; unlockPulse = 0f; invalidate() }

    fun nudge(direction: Int) {
        nudge = direction * 16f
        ValueAnimator.ofFloat(nudge, 0f).apply {
            duration = 520
            interpolator = DecelerateInterpolator(2.5f)
            addUpdateListener { nudge = it.animatedValue as Float; postInvalidateOnAnimation() }
            start()
        }
    }

    private fun timeColors(): IntArray {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when {
            hour in 5..8 -> intArrayOf(0xFF11284A.toInt(), 0xFFFFB27A.toInt(), 0xFF7EC8E3.toInt()) // morning
            hour in 9..16 -> intArrayOf(0xFF3A7BD5.toInt(), 0xFF8FD3F4.toInt(), 0xFFF6F9FC.toInt()) // day
            hour in 17..20 -> intArrayOf(0xFF2B1B4A.toInt(), 0xFFFF7043.toInt(), 0xFF7B4B94.toInt()) // evening
            else -> intArrayOf(0xFF040711.toInt(), 0xFF243B6B.toInt(), 0xFF8EA9D8.toInt()) // night
        }
    }

    override fun onDraw(c: Canvas) {
        super.onDraw(c)
        drawAll(c, width, height)
    }

    fun snapshot(w: Int, h: Int): android.graphics.Bitmap {
        val maxSide = 1280
        val scale = (maxSide.toFloat() / maxOf(w, h).coerceAtLeast(1)).coerceAtMost(1f)
        val bw = (w * scale).toInt().coerceAtLeast(1)
        val bh = (h * scale).toInt().coerceAtLeast(1)
        val bmp = android.graphics.Bitmap.createBitmap(bw, bh, android.graphics.Bitmap.Config.ARGB_8888)
        drawAll(android.graphics.Canvas(bmp), bmp.width, bmp.height)
        return bmp
    }

    private fun drawAll(c: Canvas, w: Int, h: Int) {
        if (w <= 0 || h <= 0) return
        // Reset all paint state: otherwise Meizu's stroke/glow leaks into other styles.
        paint.shader = null; paint.alpha = 255; paint.style = Paint.Style.FILL
        paint.strokeWidth = 1f; paint.maskFilter = null; paint.color = Color.WHITE
        val t = phase
        val drift = sin(t * 6.2831853f) * 10f

        when (style) {
            "moon" -> drawMoon(c, w, h, drift)
            "earth" -> drawEarth(c, w, h, drift)
            "meizu" -> drawMeizu(c, w, h, drift)
            "saturn" -> drawSaturn(c, w, h, drift)
            "relief" -> drawRelief(c, w, h, drift)
            "coloros2" -> drawColorOs(c, w, h, drift, intArrayOf(0xFF0F2027.toInt(), 0xFF2C5364.toInt(), 0xFF7F00FF.toInt()))
            "coloros3" -> drawColorOs(c, w, h, drift, intArrayOf(0xFFFF9A9E.toInt(), 0xFFFECFEF.toInt(), 0xFFA18CD1.toInt()))
            "coloros4" -> drawColorOs(c, w, h, drift, intArrayOf(0xFF0B0F19.toInt(), 0xFF1D2B64.toInt(), 0xFFF8CDDA.toInt()))
            "galaxy", "underwater", "mountains", "waves", "tunnel", "iceplanet", "pinkspace",
            "city", "ocean", "particles", "darkmatter", "flowers", "spheres" -> drawPremium(c, w, h, style, drift)
            else -> drawColorOs(c, w, h, drift, intArrayOf(0xFF141E30.toInt(), 0xFF243B55.toInt(), 0xFF6A11CB.toInt()))
        }
        if (unlockPulse > 0f) drawUnlockSweep(c, w, h)
        if (lockMode) drawLiquidIce(c, w, h, drift)
    }

    private fun drawUnlockSweep(c: Canvas, w: Int, h: Int) {
        val p = unlockPulse
        paint.style = Paint.Style.STROKE
        paint.shader = null
        paint.color = Color.argb(((1f - p) * 90).toInt().coerceIn(0, 255), 255, 255, 255)
        paint.strokeWidth = (8f + 26f * p) * resources.displayMetrics.density
        val y = h * (1.15f - p * 1.3f)
        c.drawLine(-50f, y, w + 50f, y - h * 0.12f, paint)
        paint.color = Color.argb(((1f - p) * 60).toInt().coerceIn(0, 255), 180, 160, 255)
        paint.strokeWidth = 5f * resources.displayMetrics.density
        c.drawLine(-50f, y + 40f, w + 50f, y - h * 0.12f + 40f, paint)
        paint.style = Paint.Style.FILL
    }

    private fun background(c: Canvas, w: Int, h: Int, colors: IntArray) {
        paint.shader = LinearGradient(0f, 0f, w * 0.4f, h.toFloat(), colors, floatArrayOf(0f, 0.5f, 1f), Shader.TileMode.CLAMP)
        paint.alpha = 255
        c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), paint)
        paint.shader = null
    }

    private fun drawColorOs(c: Canvas, w: Int, h: Int, drift: Float, colors: IntArray) {
        background(c, w, h, colors)
        val blobs = intArrayOf(colors[2], colors[1], colors[0])
        for (i in 0..2) {
            val dx = w * (0.2f + i * 0.32f) + drift * (i + 1)
            val dy = h * (0.25f + (i % 2) * 0.4f) - drift
            val r = w * (0.42f + i * 0.05f)
            paint.shader = RadialGradient(dx - r * 0.25f, dy - r * 0.25f, r, intArrayOf(blobs[i], Color.TRANSPARENT), floatArrayOf(0f, 1f), Shader.TileMode.CLAMP)
            paint.alpha = 190
            c.drawCircle(dx, dy, r, paint)
        }
        paint.shader = null; paint.alpha = 255
    }

    private fun drawMoon(c: Canvas, w: Int, h: Int, drift: Float) {
        val cols = timeColors()
        background(c, w, h, intArrayOf(cols[0], cols[1], cols[0]))
        val p = ease(unlockProgress)
        val startX = w * 0.02f
        val endX = w * 0.52f
        val cx = startX + (endX - startX) * p + nudge + drift * (1f - p)
        val r0 = w * 0.78f
        val r1 = w * 0.32f
        val r = r0 + (r1 - r0) * p
        val cy = h * 0.52f

        paint.shader = RadialGradient(cx - r * 0.3f, cy - r * 0.3f, r,
            intArrayOf(0xFFFFF8E7.toInt(), 0xFFD9C9A3.toInt(), 0xFF8B7A5E.toInt()), floatArrayOf(0f, 0.6f, 1f), Shader.TileMode.CLAMP)
        c.drawCircle(cx, cy, r, paint)
        paint.shader = null

        val zoom = 1f + p * 2.1f
        val craters = if (moonLocation == "herodotus") arrayOf(
            floatArrayOf(-0.40f, -0.10f, 0.26f), floatArrayOf(0.10f, -0.30f, 0.18f),
            floatArrayOf(0.38f, 0.10f, 0.20f), floatArrayOf(-0.10f, 0.40f, 0.14f),
            floatArrayOf(0.22f, -0.02f, 0.09f)
        ) else arrayOf(
            floatArrayOf(-0.32f, -0.22f, 0.20f), floatArrayOf(0.18f, -0.38f, 0.13f),
            floatArrayOf(0.30f, 0.18f, 0.24f), floatArrayOf(-0.18f, 0.34f, 0.16f),
            floatArrayOf(0.02f, 0.02f, 0.10f)
        )
        craters.forEachIndexed { i, cr ->
            val x = cx + cr[0] * r * zoom * 0.55f
            val y = cy + cr[1] * r * zoom * 0.55f
            val rr = cr[2] * r * (0.55f + p * 0.45f)
            paint.shader = RadialGradient(x - rr * 0.22f, y - rr * 0.22f, rr,
                intArrayOf(0xFF6B5A43.toInt(), 0xFFA4936F.toInt(), 0xFFE8DCC0.toInt()), floatArrayOf(0f, 0.65f, 1f), Shader.TileMode.CLAMP)
            c.drawCircle(x, y, rr.coerceAtMost(r * 1.3f), paint)
            if (i % 2 == 0) {
                paint.alpha = 60
                c.drawCircle(x + rr * 0.35f, y + rr * 0.35f, rr * 0.9f, blurPaint.also { it.color = 0xFF3A2E1E.toInt() })
                paint.alpha = 255
            }
        }
        paint.shader = null
        paint.color = cols[2]; paint.alpha = 28
        c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), paint); paint.alpha = 255
    }

    private fun drawEarth(c: Canvas, w: Int, h: Int, drift: Float) {
        val cols = timeColors()
        background(c, w, h, intArrayOf(cols[0], cols[1], cols[0]))
        val p = ease(unlockProgress)
        val cx = w * 0.02f + (w * 0.52f - w * 0.02f) * p + nudge + drift * (1f - p)
        val r = w * 0.78f + (w * 0.32f - w * 0.78f) * p
        val cy = h * 0.52f
        paint.shader = RadialGradient(cx - r * 0.32f, cy - r * 0.32f, r,
            intArrayOf(0xFF9AD8FF.toInt(), 0xFF2D7DD2.toInt(), 0xFF0B2545.toInt()), floatArrayOf(0f, 0.55f, 1f), Shader.TileMode.CLAMP)
        c.drawCircle(cx, cy, r, paint)
        paint.shader = null

        // continents
        paint.color = 0xFF3E8E5A.toInt()
        val land = Path().apply {
            moveTo(cx - r * 0.55f, cy - r * 0.35f)
            quadTo(cx - r * 0.1f, cy - r * 0.75f, cx + r * 0.25f, cy - r * 0.4f)
            quadTo(cx + r * 0.6f, cy - r * 0.1f, cx + r * 0.2f, cy + r * 0.25f)
            quadTo(cx - r * 0.3f, cy + r * 0.5f, cx - r * 0.55f, cy - r * 0.35f)
            close()
        }
        c.drawPath(land, paint)

        if (p > 0.25f) {
            val zoom = (p - 0.25f) / 0.75f
            val baseY = cy + r * 0.3f
            if (earthLocation == "seaside") {
                paint.shader = LinearGradient(0f, baseY, 0f, h.toFloat(),
                    intArrayOf(0xFF26C6DA.toInt(), 0xFF006064.toInt()), null, Shader.TileMode.CLAMP)
                c.drawRect(0f, baseY, w.toFloat(), h.toFloat(), paint); paint.shader = null
                paint.color = 0xFFFFE082.toInt()
                c.drawOval(RectF(cx - r * 1.4f, baseY, cx + r * 0.4f, baseY + r * 0.28f), paint)
                repeat(4) { i ->
                    paint.color = Color.argb(70, 255, 255, 255)
                    val y = baseY + r * (0.12f + i * 0.09f)
                    c.drawLine(0f, y, w.toFloat(), y - 12f, paint)
                }
            } else {
                for (i in -2..2) {
                    val mx = cx + i * r * 0.24f
                    val mh = r * (0.24f + 0.14f * ((i + 2) % 2)) * (0.6f + zoom)
                    // shaded side face gives a 3D feel
                    paint.color = 0xFF37474F.toInt()
                    val side = Path().apply {
                        moveTo(mx, baseY - mh); lineTo(mx + r * 0.25f, baseY + mh); lineTo(mx + r * 0.05f, baseY + mh); close()
                    }
                    c.drawPath(side, paint)
                    paint.color = 0xFF78909C.toInt()
                    val mp = Path().apply {
                        moveTo(mx - r * 0.22f, baseY + mh)
                        lineTo(mx, baseY - mh)
                        lineTo(mx + r * 0.22f, baseY + mh)
                        close()
                    }
                    c.drawPath(mp, paint)
                    paint.color = 0xFFF4FAFF.toInt()
                    val cap = Path().apply {
                        moveTo(mx - r * 0.08f, baseY - mh + mh * 0.40f)
                        lineTo(mx, baseY - mh)
                        lineTo(mx + r * 0.08f, baseY - mh + mh * 0.40f)
                        close()
                    }
                    c.drawPath(cap, paint)
                }
            }
        }
        paint.color = cols[2]; paint.alpha = 26
        c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), paint); paint.alpha = 255
    }

    private fun drawMeizu(c: Canvas, w: Int, h: Int, drift: Float) {
        background(c, w, h, intArrayOf(0xFF05060B.toInt(), 0xFF101522.toInt(), 0xFF05060B.toInt()))
        val p = ease(unlockProgress)
        val bx = w / 2f + nudge
        val by = h * 0.42f + drift * 0.4f * (1f - unlockProgress)
        val br = w * 0.20f + (w * 0.95f - w * 0.20f) * p
        val inner = intArrayOf(0xFF7C4DFF.toInt(), 0xFF29B6F6.toInt(), 0xFFFF4081.toInt(), 0xFFFFD180.toInt())
        paint.shader = RadialGradient(bx - br * 0.22f, by - br * 0.22f, br,
            intArrayOf(inner[3], inner[1], inner[0], 0xFF05060B.toInt()), floatArrayOf(0f, 0.35f, 0.72f, 1f), Shader.TileMode.CLAMP)
        paint.alpha = 235
        c.drawCircle(bx, by, br, paint)
        paint.shader = null; paint.alpha = 255

        paint.color = 0xFFFFFFFF.toInt(); paint.alpha = 70
        c.drawArc(RectF(bx - br * 0.78f, by - br * 0.78f, bx + br * 0.78f, by + br * 0.78f), 200f, 80f, false,
            paint.also { it.style = Paint.Style.STROKE; it.strokeWidth = br * 0.035f })
        paint.style = Paint.Style.FILL; paint.alpha = 255

        if (p > 0.05f) {
            for (i in 0..7) {
                val a = i * 0.87f + tPhase() * 0.35f
                val d = br * (0.3f + 0.08f * i)
                val x = bx + Math.cos(a.toDouble()).toFloat() * d
                val y = by + Math.sin(a.toDouble()).toFloat() * d * 0.8f
                val rr = br * (0.08f + (i % 3) * 0.04f) * p
                paint.shader = RadialGradient(x, y, rr,
                    intArrayOf(0x66FFFFFF, inner[i % inner.size], Color.TRANSPARENT), floatArrayOf(0f, 0.6f, 1f), Shader.TileMode.CLAMP)
                c.drawCircle(x, y, rr, paint)
            }
            paint.shader = null
        }
    }

    private fun drawLiquidIce(c: Canvas, w: Int, h: Int, drift: Float) {
        val p = ease(unlockProgress)
        val blobs = arrayOf(
            floatArrayOf(0.28f, 0.42f, 0.34f), floatArrayOf(0.52f, 0.52f, 0.40f),
            floatArrayOf(0.74f, 0.36f, 0.30f), floatArrayOf(0.44f, 0.68f, 0.32f)
        )
        blobs.forEachIndexed { i, b ->
            val sep = p * (i - 1.5f) * 0.10f
            val x = (b[0] + sep + Math.sin(tPhase() * 2.0 + i).toFloat() * 0.01f) * w + drift
            val y = (b[1] + Math.cos(tPhase() * 1.6 + i).toFloat() * 0.015f) * h
            val r = b[2] * w * (1f - p * 0.25f)
            paint.shader = RadialGradient(x - r * 0.26f, y - r * 0.26f, r,
                intArrayOf(0x88FFFFFF.toInt(), 0x334A90FF, 0x00000000), floatArrayOf(0f, 0.55f, 1f), Shader.TileMode.CLAMP)
            c.drawCircle(x, y, r, paint)
            paint.shader = null
            paint.color = 0x33FFFFFF; paint.style = Paint.Style.STROKE
            paint.strokeWidth = 2f
            c.drawCircle(x, y, r * 0.86f, paint)
            paint.style = Paint.Style.FILL
        }
    }

    private fun drawSaturn(c: Canvas, w: Int, h: Int, drift: Float) {
        background(c, w, h, intArrayOf(0xFF03040C.toInt(), 0xFF141A33.toInt(), 0xFF2E2A55.toInt()))
        repeat(80) { i ->
            paint.color = Color.argb((60 + seeds(i) * 180).toInt(), 255, 255, 255)
            c.drawCircle(w * seeds(i + 3), h * seeds(i + 17), 1f + seeds(i + 29) * 2f, paint)
        }
        val p = unlockProgress
        val cx = w * (0.12f + 0.4f * p) + nudge + drift * (1f - p)
        val cy = h * (0.78f - 0.3f * p)
        val r = w * (0.24f + 0.05f * p)
        val rot = tPhase() * 70f + p * 160f

        // rings behind
        paint.style = Paint.Style.STROKE
        for (i in 0..3) {
            paint.color = Color.argb(170 - i * 25, 220, 205, 170)
            paint.strokeWidth = (10f + i * 3f) * resources.displayMetrics.density
            c.drawArc(RectF(cx - r * (1.5f + i * 0.12f), cy - r * (0.42f + i * 0.04f), cx + r * (1.5f + i * 0.12f), cy + r * (0.42f + i * 0.04f)), 0f, 360f, false, paint)
        }
        paint.style = Paint.Style.FILL
        paint.shader = RadialGradient(cx - r * 0.35f, cy - r * 0.35f, r,
            intArrayOf(0xFFFFE0B2.toInt(), 0xFFD9A066.toInt(), 0xFF6D4C41.toInt()), floatArrayOf(0f, 0.55f, 1f), Shader.TileMode.CLAMP)
        c.drawCircle(cx, cy, r, paint); paint.shader = null
        for (i in 0..6) {
            val a = rot + i * 0.9f
            paint.color = 0x44FFFFFF
            c.drawOval(RectF(cx + Math.cos(a.toDouble()).toFloat() * r * 0.4f - r * 0.25f,
                cy + Math.sin(a.toDouble()).toFloat() * r * 0.22f - r * 0.08f,
                cx + Math.cos(a.toDouble()).toFloat() * r * 0.4f + r * 0.25f,
                cy + Math.sin(a.toDouble()).toFloat() * r * 0.22f + r * 0.08f), paint)
        }
        // flying rocks
        repeat(12) { i ->
            val a = tPhase() * 6.28f + i * 0.52f
            val d = r * (1.8f + seeds(i + 5) * 2.4f) + p * 120f
            val x = cx + Math.cos(a.toDouble()).toFloat() * d
            val y = cy + Math.sin(a.toDouble()).toFloat() * d * 0.6f
            paint.color = Color.argb(200, 190, 180, 170)
            c.drawCircle(x, y, 3f + seeds(i + 11) * 7f, paint)
        }
        paint.style = Paint.Style.FILL
    }

    private fun drawRelief(c: Canvas, w: Int, h: Int, drift: Float) {
        paint.shader = LinearGradient(0f, 0f, w.toFloat(), h.toFloat(),
            intArrayOf(0xFFFFC107.toInt(), 0xFF3A2E1A.toInt(), 0xFF000000.toInt()), floatArrayOf(0f, 0.45f, 1f), Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), paint); paint.shader = null
        val t = tPhase()
        for (layer in 0..6) {
            paint.color = Color.argb(30 + layer * 12, 255, 200, 80)
            val base = h * (0.35f + layer * 0.09f)
            val wave = sin(t * 5f + layer) * 26f + drift
            val path = Path().apply {
                moveTo(0f, base + wave)
                for (x in 0..w step 40) {
                    val y = base + sin(x / 160f + t * 3f + layer) * (18f + layer * 6f) - unlockPulse * 90f
                    lineTo(x.toFloat(), y)
                }
                lineTo(w.toFloat(), h.toFloat()); lineTo(0f, h.toFloat()); close()
            }
            c.drawPath(path, paint)
        }
        if (unlockPulse > 0f) {
            paint.color = Color.argb((unlockPulse * 120).toInt().coerceIn(0, 255), 255, 235, 180)
            c.drawRect(0f, h * (1f - unlockPulse), w.toFloat(), h.toFloat(), paint)
        }
    }

    private fun drawPremium(c: Canvas, w: Int, h: Int, style: String, drift: Float) {
        val t = tPhase()
        val colors = when (style) {
            "galaxy" -> intArrayOf(0xFF050014.toInt(), 0xFF3A0088.toInt(), 0xFFFF4081.toInt())
            "underwater" -> intArrayOf(0xFF001B33.toInt(), 0xFF007B9E.toInt(), 0xFF00E5FF.toInt())
            "mountains" -> intArrayOf(0xFF0B1A2A.toInt(), 0xFF425466.toInt(), 0xFFB0C4DE.toInt())
            "waves" -> intArrayOf(0xFF0A1128.toInt(), 0xFF1B3B6F.toInt(), 0xFF64B5F6.toInt())
            "tunnel" -> intArrayOf(0xFF00000A.toInt(), 0xFF1A237E.toInt(), 0xFF7C4DFF.toInt())
            "iceplanet" -> intArrayOf(0xFF00121F.toInt(), 0xFF1E5A88.toInt(), 0xFFB3E5FC.toInt())
            "pinkspace" -> intArrayOf(0xFF1A0020.toInt(), 0xFF880E4F.toInt(), 0xFFFF80AB.toInt())
            "city" -> intArrayOf(0xFF04070F.toInt(), 0xFF101B3A.toInt(), 0xFF2962FF.toInt())
            "ocean" -> intArrayOf(0xFF001A2C.toInt(), 0xFF006064.toInt(), 0xFF4DD0E1.toInt())
            "particles" -> intArrayOf(0xFF050510.toInt(), 0xFF211B44.toInt(), 0xFFFFD180.toInt())
            "darkmatter" -> intArrayOf(0xFF000000.toInt(), 0xFF101018.toInt(), 0xFF5C6BC0.toInt())
            "flowers" -> intArrayOf(0xFF1B0820.toInt(), 0xFF6A1B9A.toInt(), 0xFFF48FB1.toInt())
            "spheres" -> intArrayOf(0xFF071018.toInt(), 0xFF1A3A5C.toInt(), 0xFF9FA8DA.toInt())
            else -> intArrayOf(0xFF0A0A18.toInt(), 0xFF2A1B4A.toInt(), 0xFF7C4DFF.toInt())
        }
        background(c, w, h, colors)
        when (style) {
            "galaxy", "pinkspace", "particles" -> {
                repeat(90) { i ->
                    val a = seeds(i) * 6.28f + t * 0.2f
                    val d = seeds(i + 11) * maxOf(w, h) * 0.7f
                    val x = w / 2f + cos(a) * d + drift
                    val y = h / 2f + sin(a) * d
                    paint.color = Color.argb((80 + seeds(i + 31) * 170).toInt(), 255, 255, 255)
                    c.drawCircle(x, y, 1f + seeds(i + 5) * 3f, paint)
                }
                paint.shader = RadialGradient(w * 0.65f, h * 0.35f, w * 0.4f,
                    intArrayOf(colors[2], Color.TRANSPARENT), floatArrayOf(0f, 1f), Shader.TileMode.CLAMP)
                c.drawCircle(w * 0.65f, h * 0.35f, w * 0.4f, paint); paint.shader = null
            }
            "waves", "ocean", "underwater" -> {
                for (i in 0..5) {
                    paint.color = Color.argb(60 + i * 18, 120, 200, 255)
                    val y = h * (0.35f + i * 0.11f) + sin(t * 6f + i) * 22f
                    c.drawRect(0f, y, w.toFloat(), y + 10f * resources.displayMetrics.density, paint)
                }
            }
            "mountains" -> {
                for (i in 0..3) {
                    paint.color = Color.argb(180 - i * 30, 160, 190, 220)
                    val base = h * (0.55f + i * 0.11f)
                    val p = Path().apply {
                        moveTo(-50f, base + 200f); lineTo(w * 0.3f, base - 120f - i * 30f)
                        lineTo(w * 0.62f, base + 40f); lineTo(w + 50f, base - 80f); lineTo(w + 50f, h + 50f); lineTo(-50f, h + 50f); close()
                    }
                    c.drawPath(p, paint)
                }
            }
            "tunnel" -> {
                paint.style = Paint.Style.STROKE
                for (i in 0..11) {
                    val r = (i * 0.09f + (t % 0.09f)) * maxOf(w, h)
                    paint.color = Color.argb((255 - i * 18).coerceAtLeast(0), 130, 120, 255)
                    paint.strokeWidth = 3f
                    c.drawCircle(w / 2f + drift, h / 2f, r, paint)
                }
                paint.style = Paint.Style.FILL
            }
            "iceplanet", "spheres" -> {
                repeat(7) { i ->
                    val x = w * seeds(i + 2) + drift * (i + 1)
                    val y = h * seeds(i + 9)
                    val r = w * (0.08f + seeds(i + 17) * 0.16f)
                    paint.shader = RadialGradient(x - r * 0.3f, y - r * 0.3f, r,
                        intArrayOf(0xFFFFFFFF.toInt(), colors[2], Color.TRANSPARENT), floatArrayOf(0f, 0.55f, 1f), Shader.TileMode.CLAMP)
                    c.drawCircle(x, y, r, paint); paint.shader = null
                }
            }
            "flowers" -> {
                repeat(9) { i ->
                    val x = w * seeds(i + 3); val y = h * seeds(i + 21)
                    for (j in 0..5) {
                        val a = j * 1.047f + t
                        paint.color = Color.argb(120 + i * 10, 244, 143, 177)
                        c.drawCircle(x + cos(a) * 30f, y + sin(a) * 30f, 16f, paint)
                    }
                }
            }
            "city" -> {
                for (i in 0..17) {
                    val bw = w / 18f
                    val bh = h * (0.15f + seeds(i + 4) * 0.5f)
                    paint.color = Color.argb(200, 20, 40, 90)
                    c.drawRect(i * bw, h - bh, bw - 4f, h.toFloat(), paint)
                    paint.color = 0xFFFFD54F.toInt()
                    if (i % 2 == 0) c.drawRect(i * bw + 8f, h - bh + 12f, i * bw + 18f, h - bh + 20f, paint)
                }
            }
            "darkmatter" -> {
                paint.shader = RadialGradient(w / 2f, h / 2f, maxOf(w, h) * 0.55f,
                    intArrayOf(Color.TRANSPARENT, 0xFF000000.toInt()), floatArrayOf(0.4f, 1f), Shader.TileMode.CLAMP)
                c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), paint); paint.shader = null
            }
        }
    }

    private fun seeds(i: Int): Float = ((i * 0.6180339887f) % 1f).coerceIn(0f, 1f)

    private fun tPhase(): Float = phase
    private fun ease(v: Float): Float {
        val x = v.coerceIn(0f, 1f)
        return 1f - (1f - x) * (1f - x) * (1f - x)
    }
}
