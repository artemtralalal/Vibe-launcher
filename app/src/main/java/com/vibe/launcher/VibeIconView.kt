package com.vibe.launcher

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import kotlin.math.min

/**
 * Small hand-drawn icons. No emoji and no external assets.
 * kind selects the drawing, ghost=true draws a transparent outline icon.
 */
class VibeIconView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    var kind: String = "style"
        set(value) { field = value; invalidate() }
    var tint: Int = Color.WHITE
        set(value) { field = value; invalidate() }
    var ghost: Boolean = false
        set(value) { field = value; invalidate() }

    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    override fun onDraw(c: Canvas) {
        super.onDraw(c)
        val s = min(width, height).toFloat()
        if (s <= 0f) return
        val pad = s * 0.12f
        val cx = width / 2f
        val cy = height / 2f
        val r = s / 2f - pad
        arrowLen = s * 0.26f
        val col = if (ghost) tint else tint
        fill.color = col
        stroke.color = col
        stroke.strokeWidth = (s * 0.09f).coerceAtLeast(1.5f)

        if (ghost) {
            drawGhost(c, cx, cy, r)
        } else {
            drawFilled(c, cx, cy, r)
        }
    }

    private fun drawFilled(c: Canvas, cx: Float, cy: Float, r: Float) {
        when (kind) {
            "palette" -> {
                val cr = r * 0.34f
                c.drawCircle(cx - r * 0.34f, cy - r * 0.24f, cr, fill)
                fill.color = blend(tint, Color.WHITE, 0.55f); c.drawCircle(cx + r * 0.34f, cy - r * 0.24f, cr, fill)
                fill.color = blend(tint, Color.BLACK, 0.25f); c.drawCircle(cx, cy + r * 0.36f, cr, fill)
                fill.color = tint
                fill.alpha = 60
                c.drawCircle(cx, cy, r * 0.92f, fill)
                fill.alpha = 255
            }
            "glass" -> {
                val p = Path().apply {
                    moveTo(cx, cy - r); lineTo(cx + r, cy); lineTo(cx, cy + r); lineTo(cx - r, cy); close()
                }
                c.drawPath(p, fill)
                fill.alpha = 70; fill.color = Color.WHITE
                val p2 = Path().apply { moveTo(cx, cy - r * 0.6f); lineTo(cx + r * 0.6f, cy); lineTo(cx, cy + r * 0.6f); lineTo(cx - r * 0.6f, cy); close() }
                c.drawPath(p2, fill)
                fill.alpha = 255
            }
            "shade" -> {
                val p = Path().apply {
                    moveTo(cx - r * 0.62f, cy + r * 0.5f)
                    lineTo(cx - r * 0.44f, cy + r * 0.18f)
                    lineTo(cx - r * 0.44f, cy - r * 0.18f)
                    quadTo(cx - r * 0.44f, cy - r * 0.9f, cx, cy - r * 0.9f)
                    quadTo(cx + r * 0.44f, cy - r * 0.9f, cx + r * 0.44f, cy - r * 0.18f)
                    lineTo(cx + r * 0.44f, cy + r * 0.18f)
                    lineTo(cx + r * 0.62f, cy + r * 0.5f)
                    close()
                }
                c.drawPath(p, fill)
                c.drawRoundRect(RectF(cx - r * 0.2f, cy + r * 0.5f, cx + r * 0.2f, cy + r * 0.8f), r * 0.1f, r * 0.1f, fill)
            }
            "themes" -> {
                for (i in 0..3) {
                    fill.color = Color.HSVToColor(floatArrayOf((i * 70f + 200f) % 360f, 0.75f, 1f))
                    c.drawArc(RectF(cx - r + i * r * 0.16f, cy - r + i * r * 0.16f, cx + r - i * r * 0.16f, cy + r - i * r * 0.16f), 200f, 140f, false, stroke.also { it.color = fill.color })
                }
            }
            "anim" -> {
                val p = Path().apply {
                    moveTo(cx + r * 0.15f, cy - r); lineTo(cx - r * 0.55f, cy + r * 0.12f)
                    lineTo(cx - r * 0.02f, cy + r * 0.12f); lineTo(cx - r * 0.2f, cy + r)
                    lineTo(cx + r * 0.6f, cy - r * 0.18f); lineTo(cx + r * 0.05f, cy - r * 0.18f)
                    close()
                }
                c.drawPath(p, fill)
            }
            "home" -> {
                val p = Path().apply {
                    moveTo(cx, cy - r); lineTo(cx + r, cy - r * 0.05f)
                    lineTo(cx + r * 0.78f, cy + r * 0.7f); lineTo(cx - r * 0.78f, cy + r * 0.7f)
                    lineTo(cx - r, cy - r * 0.05f); close()
                }
                c.drawPath(p, fill)
                fill.color = Color.WHITE; fill.alpha = 100
                c.drawRoundRect(RectF(cx - r * 0.22f, cy + r * 0.15f, cx + r * 0.22f, cy + r * 0.7f), r * 0.06f, r * 0.06f, fill)
                fill.alpha = 255
            }
            "dock" -> {
                c.drawRoundRect(RectF(cx - r, cy - r * 0.35f, cx + r, cy + r * 0.6f), r * 0.28f, r * 0.28f, fill)
                fill.color = Color.WHITE; fill.alpha = 150
                for (i in -1..1) c.drawCircle(cx + i * r * 0.45f, cy + r * 0.12f, r * 0.12f, fill)
                fill.alpha = 255
            }
            "screen" -> {
                c.drawRoundRect(RectF(cx - r * 0.62f, cy - r, cx + r * 0.62f, cy + r), r * 0.2f, r * 0.2f, fill)
                fill.color = Color.WHITE; fill.alpha = 90
                c.drawRoundRect(RectF(cx - r * 0.46f, cy - r * 0.72f, cx + r * 0.46f, cy + r * 0.66f), r * 0.08f, r * 0.08f, fill)
                fill.alpha = 255
            }
            "drawer" -> {
                val p = Path().apply {
                    moveTo(cx - r, cy - r * 0.45f); lineTo(cx, cy - r); lineTo(cx + r, cy - r * 0.45f)
                    lineTo(cx + r * 0.8f, cy + r * 0.75f); lineTo(cx - r * 0.8f, cy + r * 0.75f); close()
                }
                c.drawPath(p, fill)
                fill.color = Color.WHITE; fill.alpha = 110
                c.drawRect(RectF(cx - r * 0.7f, cy - r * 0.28f, cx + r * 0.7f, cy - r * 0.1f), fill)
                fill.alpha = 255
            }
            "power" -> {
                c.drawRoundRect(RectF(cx - r, cy - r * 0.62f, cx + r, cy + r * 0.62f), r * 0.18f, r * 0.18f, stroke)
                c.drawRoundRect(RectF(cx - r * 0.82f, cy - r * 0.44f, cx + r * 0.6f, cy + r * 0.44f), r * 0.08f, r * 0.08f, fill)
                c.drawRoundRect(RectF(cx + r * 0.74f, cy - r * 0.2f, cx + r * 0.92f, cy + r * 0.2f), r * 0.05f, r * 0.05f, fill)
            }
            "sound" -> {
                val p = Path().apply {
                    moveTo(cx - r, cy - r * 0.3f); lineTo(cx - r * 0.45f, cy - r * 0.3f)
                    lineTo(cx + r * 0.1f, cy - r * 0.85f); lineTo(cx + r * 0.1f, cy + r * 0.85f)
                    lineTo(cx - r * 0.45f, cy + r * 0.3f); lineTo(cx - r, cy + r * 0.3f); close()
                }
                c.drawPath(p, fill)
                stroke.color = fill.color
                c.drawArc(RectF(cx + r * 0.18f, cy - r * 0.5f, cx + r * 0.9f, cy + r * 0.5f), -45f, 90f, false, stroke)
                c.drawArc(RectF(cx + r * 0.35f, cy - r * 0.78f, cx + r * 1.1f, cy + r * 0.78f), -45f, 90f, false, stroke)
            }
            "touch" -> {
                c.drawRoundRect(RectF(cx - r * 0.42f, cy - r * 0.95f, cx + r * 0.42f, cy + r * 0.35f), r * 0.42f, r * 0.42f, stroke)
                c.drawArc(RectF(cx - r * 0.2f, cy - r * 0.15f, cx + r * 0.75f, cy + r * 0.9f), 90f, 130f, false, stroke)
                fill.alpha = 90; c.drawCircle(cx, cy, r * 0.9f, fill); fill.alpha = 255
            }
            "desktop" -> {
                c.drawRoundRect(RectF(cx - r, cy - r * 0.8f, cx + r, cy + r * 0.8f), r * 0.16f, r * 0.16f, fill)
                fill.color = Color.WHITE; fill.alpha = 120
                c.drawCircle(cx + r * 0.45f, cy - r * 0.4f, r * 0.16f, fill)
                val p = Path().apply {
                    moveTo(cx - r * 0.85f, cy + r * 0.65f); lineTo(cx - r * 0.2f, cy - r * 0.1f)
                    lineTo(cx + r * 0.25f, cy + r * 0.4f); lineTo(cx + r * 0.55f, cy + r * 0.05f)
                    lineTo(cx + r * 0.85f, cy + r * 0.65f); close()
                }
                c.drawPath(p, fill); fill.alpha = 255
            }
            "lock" -> {
                stroke.color = fill.color
                c.drawArc(RectF(cx - r * 0.55f, cy - r * 0.9f, cx + r * 0.55f, cy + r * 0.15f), 180f, 180f, false, stroke)
                c.drawRoundRect(RectF(cx - r * 0.72f, cy - r * 0.2f, cx + r * 0.72f, cy + r * 0.82f), r * 0.16f, r * 0.16f, fill)
                fill.color = Color.WHITE; c.drawCircle(cx, cy + r * 0.25f, r * 0.13f, fill)
            }
            "about" -> {
                c.drawCircle(cx, cy, r * 0.92f, fill)
                fill.color = Color.WHITE
                c.drawCircle(cx, cy - r * 0.45f, r * 0.11f, fill)
                c.drawRoundRect(RectF(cx - r * 0.1f, cy - r * 0.15f, cx + r * 0.1f, cy + r * 0.6f), r * 0.06f, r * 0.06f, fill)
            }
            "style" -> {
                val p = starPath(cx, cy, r * 0.95f, r * 0.4f, 5)
                c.drawPath(p, fill)
                fill.alpha = 140; c.drawCircle(cx + r * 0.7f, cy - r * 0.65f, r * 0.2f, fill); fill.alpha = 255
            }
            "miuiGear" -> {
                fill.color = 0xFF9E9E9E.toInt()
                c.drawRoundRect(RectF(cx - r, cy - r, cx + r, cy + r), r * 0.22f, r * 0.22f, fill)
                fill.color = 0xFFFF6B00.toInt()
                val p = Path()
                for (i in 0 until 24) {
                    val a = Math.toRadians(i * 15.0)
                    val rr = if (i % 2 == 0) r * 0.78f else r * 0.58f
                    val x = cx + Math.cos(a).toFloat() * rr
                    val y = cy + Math.sin(a).toFloat() * rr
                    if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
                }
                p.close(); c.drawPath(p, fill)
                fill.color = 0xFFE0E0E0.toInt(); c.drawCircle(cx, cy, r * 0.24f, fill)
            }
            "gear" -> {
                val p = Path()
                for (i in 0 until 24) {
                    val a = Math.toRadians(i * 15.0)
                    val rr = if (i % 2 == 0) r else r * 0.72f
                    val x = cx + Math.cos(a).toFloat() * rr
                    val y = cy + Math.sin(a).toFloat() * rr
                    if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
                }
                p.close(); c.drawPath(p, fill)
                fill.color = Color.WHITE; fill.alpha = 60
                c.drawCircle(cx, cy, r * 0.34f, fill); fill.alpha = 255
            }
            "phone" -> {
                c.drawRoundRect(RectF(cx - r * 0.55f, cy - r, cx + r * 0.55f, cy + r), r * 0.18f, r * 0.18f, fill)
                fill.color = Color.WHITE; fill.alpha = 90
                c.drawRoundRect(RectF(cx - r * 0.4f, cy - r * 0.75f, cx + r * 0.4f, cy + r * 0.7f), r * 0.06f, r * 0.06f, fill)
                fill.alpha = 255
            }
            "camera" -> {
                c.drawRoundRect(RectF(cx - r, cy - r * 0.62f, cx + r, cy + r * 0.72f), r * 0.18f, r * 0.18f, fill)
                fill.color = Color.WHITE; fill.alpha = 80
                c.drawCircle(cx, cy, r * 0.42f, fill); fill.alpha = 255
                fill.color = tint
                c.drawCircle(cx, cy, r * 0.24f, fill)
            }
            "gallery" -> {
                c.drawRoundRect(RectF(cx - r, cy - r * 0.75f, cx + r, cy + r * 0.8f), r * 0.14f, r * 0.14f, fill)
                fill.color = 0xFF7C4DFF.toInt()
                c.drawCircle(cx + r * 0.45f, cy - r * 0.35f, r * 0.15f, fill)
                fill.color = Color.WHITE
                val m = Path().apply {
                    moveTo(cx - r * 0.85f, cy + r * 0.65f); lineTo(cx - r * 0.2f, cy - r * 0.15f)
                    lineTo(cx + r * 0.85f, cy + r * 0.65f); close()
                }
                c.drawPath(m, fill)
            }
            "weather" -> {
                fill.color = Color.WHITE
                c.drawCircle(cx + r * 0.15f, cy - r * 0.15f, r * 0.38f, fill)
                fill.color = tint
                c.drawRoundRect(RectF(cx - r * 0.85f, cy + r * 0.2f, cx + r * 0.5f, cy + r * 0.55f), r * 0.18f, r * 0.18f, fill)
                c.drawRoundRect(RectF(cx - r * 0.55f, cy + r * 0.45f, cx + r * 0.8f, cy + r * 0.8f), r * 0.18f, r * 0.18f, fill)
            }
            "messages" -> {
                val p = Path().apply {
                    moveTo(cx - r, cy - r * 0.7f); lineTo(cx + r, cy - r * 0.7f)
                    lineTo(cx + r * 0.6f, cy + r * 0.5f); lineTo(cx - r * 0.6f, cy + r * 0.5f); close()
                }
                c.drawPath(p, fill)
                fill.color = Color.WHITE; fill.alpha = 100
                for (i in -1..1) c.drawCircle(cx + i * r * 0.42f, cy - r * 0.05f, r * 0.10f, fill)
                fill.alpha = 255
            }
            "wifi" -> {
                c.drawCircle(cx, cy + r * 0.55f, r * 0.11f, fill)
                for (i in 0..2) {
                    stroke.color = tint; stroke.strokeWidth = r * 0.13f
                    c.drawArc(RectF(cx - r * (0.45f + i * 0.28f), cy + r * (0.1f - i * 0.22f), cx + r * (0.45f + i * 0.28f), cy + r * (0.95f + i * 0.22f)), 200f, 140f, false, stroke)
                }
            }
            "bluetooth" -> {
                c.drawLine(cx - r * 0.2f, cy - r, cx - r * 0.2f, cy + r, stroke)
                c.drawLine(cx - r * 0.2f, cy - r, cx + r * 0.55f, cy - r * 0.1f, stroke)
                c.drawLine(cx - r * 0.2f, cy - r * 0.1f, cx + r * 0.55f, cy - r, stroke)
                c.drawLine(cx - r * 0.2f, cy + r, cx + r * 0.55f, cy + r * 0.1f, stroke)
                c.drawLine(cx - r * 0.2f, cy + r * 0.1f, cx + r * 0.55f, cy + r, stroke)
            }
            "flashlight" -> {
                c.drawRoundRect(RectF(cx - r * 0.34f, cy - r * 0.2f, cx + r * 0.34f, cy + r), r * 0.12f, r * 0.12f, fill)
                fill.color = 0xFFFFD54F.toInt()
                c.drawRoundRect(RectF(cx - r * 0.42f, cy - r * 0.75f, cx + r * 0.42f, cy - r * 0.15f), r * 0.1f, r * 0.1f, fill)
            }
            "rotate" -> {
                stroke.color = tint
                c.drawArc(RectF(cx - r, cy - r, cx + r, cy + r), -40f, 280f, false, stroke)
                val p = Path().apply { moveTo(cx + r * 0.8f, cy - r * 0.55f); lineTo(cx + r, cy - r * 0.05f); lineTo(cx + r * 0.45f, cy - r * 0.2f); close() }
                c.drawPath(p, fill)
            }
            "airplane" -> {
                val p = Path().apply {
                    moveTo(cx, cy - r); lineTo(cx + r * 0.2f, cy - r * 0.1f); lineTo(cx + r, cy + r * 0.25f)
                    lineTo(cx + r, cy + r * 0.45f); lineTo(cx + r * 0.1f, cy + r * 0.2f); lineTo(cx + r * 0.1f, cy + r * 0.7f)
                    lineTo(cx + r * 0.45f, cy + r); lineTo(cx - r * 0.45f, cy + r); lineTo(cx - r * 0.1f, cy + r * 0.7f)
                    lineTo(cx - r * 0.1f, cy + r * 0.2f); lineTo(cx - r, cy + r * 0.45f); lineTo(cx - r, cy + r * 0.25f)
                    lineTo(cx - r * 0.2f, cy - r * 0.1f); close()
                }
                c.drawPath(p, fill)
            }
            "mobile" -> {
                c.drawRoundRect(RectF(cx - r, cy - r * 0.55f, cx + r * 0.45f, cy + r * 0.55f), r * 0.12f, r * 0.12f, stroke)
                c.drawRoundRect(RectF(cx + r * 0.5f, cy - r * 0.3f, cx + r, cy + r * 0.3f), r * 0.08f, r * 0.08f, fill)
                c.drawLine(cx - r * 0.7f, cy + r * 0.1f, cx + r * 0.2f, cy + r * 0.1f, stroke)
            }
            "powerToggle" -> {
                stroke.color = tint; stroke.strokeWidth = r * 0.16f
                c.drawArc(RectF(cx - r * 0.7f, cy - r * 0.7f, cx + r * 0.7f, cy + r * 0.7f), -60f, 300f, false, stroke)
                c.drawLine(cx, cy - r, cx, cy, stroke)
            }
            "dnd" -> {
                c.drawCircle(cx, cy, r * 0.85f, fill)
                fill.color = Color.WHITE
                c.drawRoundRect(RectF(cx - r * 0.5f, cy - r * 0.12f, cx + r * 0.5f, cy + r * 0.12f), r * 0.06f, r * 0.06f, fill)
            }
            "location" -> {
                val p = Path().apply {
                    moveTo(cx, cy + r); quadTo(cx - r * 0.9f, cy - r * 0.2f, cx, cy - r)
                    quadTo(cx + r * 0.9f, cy - r * 0.2f, cx, cy + r); close()
                }
                c.drawPath(p, fill)
                fill.color = Color.WHITE; c.drawCircle(cx, cy - r * 0.15f, r * 0.22f, fill)
            }
            "brightness" -> {
                c.drawCircle(cx, cy, r * 0.35f, fill)
                stroke.color = tint; stroke.strokeWidth = r * 0.1f
                for (i in 0 until 8) {
                    val a = Math.toRadians(i * 45.0)
                    c.drawLine(cx + Math.cos(a).toFloat() * r * 0.55f, cy + Math.sin(a).toFloat() * r * 0.55f,
                        cx + Math.cos(a).toFloat() * r * 0.9f, cy + Math.sin(a).toFloat() * r * 0.9f, stroke)
                }
            }
            "security", "shield" -> {
                val p = Path().apply {
                    moveTo(cx, cy - r); lineTo(cx + r * 0.8f, cy - r * 0.6f)
                    lineTo(cx + r * 0.6f, cy + r * 0.5f); lineTo(cx, cy + r)
                    lineTo(cx - r * 0.6f, cy + r * 0.5f); lineTo(cx - r * 0.8f, cy - r * 0.6f); close()
                }
                c.drawPath(p, fill)
                fill.color = Color.WHITE
                val b = Path().apply {
                    moveTo(cx + r * 0.1f, cy - r * 0.5f); lineTo(cx - r * 0.35f, cy + r * 0.05f)
                    lineTo(cx - r * 0.02f, cy + r * 0.05f); lineTo(cx - r * 0.15f, cy + r * 0.55f)
                    lineTo(cx + r * 0.4f, cy - r * 0.08f); lineTo(cx + r * 0.06f, cy - r * 0.08f); close()
                }
                c.drawPath(b, fill)
            }
            else -> c.drawCircle(cx, cy, r * 0.6f, fill)
        }
    }

    private fun drawGhost(c: Canvas, cx: Float, cy: Float, r: Float) {
        stroke.color = tint
        when (kind) {
            "move" -> {
                c.drawLine(cx - r, cy, cx + r, cy, stroke)
                arrow(c, cx + r, cy, -45f); arrow(c, cx + r, cy, 45f)
                c.drawLine(cx, cy - r, cx, cy + r, stroke)
                arrow(c, cx, cy - r, 45f); arrow(c, cx, cy - r, 135f)
            }
            "page" -> {
                c.drawRoundRect(RectF(cx - r, cy - r * 0.7f, cx + r * 0.35f, cy + r * 0.7f), r * 0.12f, r * 0.12f, stroke)
                c.drawRoundRect(RectF(cx - r * 0.2f, cy - r * 0.55f, cx + r, cy + r * 0.85f), r * 0.12f, r * 0.12f, stroke)
                c.drawLine(cx + r * 0.1f, cy, cx + r * 0.75f, cy, stroke)
                arrow(c, cx + r * 0.75f, cy, 45f)
            }
            "edit" -> {
                val p = Path().apply {
                    moveTo(cx - r * 0.7f, cy + r * 0.65f); lineTo(cx - r * 0.2f, cy + r * 0.72f)
                    lineTo(cx + r * 0.75f, cy - r * 0.25f); lineTo(cx + r * 0.2f, cy - r * 0.8f)
                    close()
                }
                c.drawPath(p, stroke)
            }
            "magic" -> c.drawPath(starPath(cx, cy, r, r * 0.34f, 4), stroke)
            "close" -> {
                c.drawCircle(cx - r * 0.12f, cy, r * 0.62f, stroke)
                c.drawLine(cx - r * 0.85f, cy + r * 0.85f, cx + r * 0.85f, cy - r * 0.85f, stroke)
            }
            "trash" -> {
                c.drawLine(cx - r * 0.75f, cy - r * 0.55f, cx + r * 0.75f, cy - r * 0.55f, stroke)
                c.drawRoundRect(RectF(cx - r * 0.55f, cy - r * 0.35f, cx + r * 0.55f, cy + r * 0.85f), r * 0.1f, r * 0.1f, stroke)
                c.drawLine(cx - r * 0.25f, cy - r * 0.1f, cx - r * 0.25f, cy + r * 0.6f, stroke)
                c.drawLine(cx + r * 0.25f, cy - r * 0.1f, cx + r * 0.25f, cy + r * 0.6f, stroke)
            }
            "folder" -> {
                val p = Path().apply {
                    moveTo(cx - r, cy - r * 0.55f); lineTo(cx - r * 0.2f, cy - r * 0.55f)
                    lineTo(cx, cy - r * 0.25f); lineTo(cx + r, cy - r * 0.25f)
                    lineTo(cx + r * 0.75f, cy + r * 0.75f); lineTo(cx - r * 0.9f, cy + r * 0.75f); close()
                }
                c.drawPath(p, stroke)
            }
            "rename" -> {
                c.drawCircle(cx, cy, r * 0.8f, stroke)
                c.drawLine(cx - r * 0.35f, cy + r * 0.35f, cx + r * 0.35f, cy - r * 0.35f, stroke)
            }
            "size" -> {
                c.drawRoundRect(RectF(cx - r * 0.5f, cy - r * 0.5f, cx + r * 0.5f, cy + r * 0.5f), r * 0.12f, r * 0.12f, stroke)
                arrow(c, cx + r, cy - r, 45f); arrow(c, cx - r, cy + r, 225f)
            }
            "style" -> c.drawPath(starPath(cx, cy, r, r * 0.36f, 5), stroke)
            "gear" -> {
                c.drawCircle(cx, cy, r * 0.72f, stroke)
                c.drawCircle(cx, cy, r * 0.3f, stroke)
                for (i in 0 until 8) {
                    val a = Math.toRadians(i * 45.0)
                    c.drawLine(cx + Math.cos(a).toFloat() * r * 0.72f, cy + Math.sin(a).toFloat() * r * 0.72f,
                        cx + Math.cos(a).toFloat() * r, cy + Math.sin(a).toFloat() * r, stroke)
                }
            }
            "shield" -> {
                val p = Path().apply {
                    moveTo(cx, cy - r); lineTo(cx + r * 0.8f, cy - r * 0.55f)
                    lineTo(cx + r * 0.6f, cy + r * 0.5f); lineTo(cx, cy + r)
                    lineTo(cx - r * 0.6f, cy + r * 0.5f); lineTo(cx - r * 0.8f, cy - r * 0.55f); close()
                }
                c.drawPath(p, stroke)
                c.drawLine(cx + r * 0.15f, cy - r * 0.45f, cx - r * 0.35f, cy + r * 0.1f, stroke)
            }
            else -> c.drawCircle(cx, cy, r * 0.7f, stroke)
        }
    }

    private fun arrow(c: Canvas, x: Float, y: Float, angle: Float) {
        val rad = Math.toRadians(angle.toDouble())
        val a = rLen(x, y, rad, 0.22f)
        val b = rLen(x, y, rad + 0.6, 0.22f)
        val p = rLen(x, y, rad - 0.6, 0.22f)
        c.drawLine(x, y, a.first, a.second, stroke)
        c.drawLine(x, y, b.first, b.second, stroke)
        c.drawLine(x, y, p.first, p.second, stroke)
    }

    private var arrowLen = 20f
    private fun rLen(x: Float, y: Float, rad: Double, fraction: Float): Pair<Float, Float> {
        return Pair(x - Math.cos(rad).toFloat() * arrowLen * fraction, y - Math.sin(rad).toFloat() * arrowLen * fraction)
    }

    private fun starPath(cx: Float, cy: Float, outer: Float, inner: Float, points: Int): Path {
        val p = Path()
        for (i in 0 until points * 2) {
            val a = Math.toRadians((i * 180.0 / points) - 90.0)
            val r = if (i % 2 == 0) outer else inner
            val x = cx + Math.cos(a).toFloat() * r
            val y = cy + Math.sin(a).toFloat() * r
            if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
        }
        p.close()
        return p
    }

    private fun blend(a: Int, b: Int, t: Float): Int {
        fun part(shift: Int): Int {
            val av = (a shr shift) and 0xFF
            val bv = (b shr shift) and 0xFF
            return (av + (bv - av) * t).toInt().coerceIn(0, 255)
        }
        return (part(16) shl 16) or (part(8) shl 8) or part(0) or (0xFF shl 24)
    }
}
