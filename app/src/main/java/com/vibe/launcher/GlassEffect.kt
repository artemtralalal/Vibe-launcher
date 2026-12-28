package com.vibe.launcher

import android.graphics.Color
import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.view.View
import kotlin.math.max

object GlassEffect {
    private const val SHADER = """
        uniform shader content;
        uniform float2 size;
        uniform float opacity;
        uniform float highlight;
        uniform float border;
        uniform float4 tint;
        half4 main(float2 coord) {
            float2 uv = coord / max(size, float2(1.0));
            float edge = smoothstep(0.0, 0.20, uv.x) * smoothstep(0.0, 0.20, uv.y) *
                         smoothstep(0.0, 0.20, 1.0-uv.x) * smoothstep(0.0, 0.20, 1.0-uv.y);
            float rim = 1.0 - edge;
            float2 dir = (uv - float2(0.5, 0.5)) * 2.0;
            float2 warp = dir * rim * 0.035 * size;
            half4 c = content.eval(coord + warp);
            float hl = (1.0 - uv.y) * highlight * 0.34 + rim * border * 0.28;
            float spec = pow(max(0.0, 1.0 - abs(uv.x + uv.y - 0.85) * 2.4), 3.0) * highlight * 0.16;
            half3 glass = mix(c.rgb, tint.rgb, opacity * 0.22);
            glass += half3(hl + spec, hl + spec * 0.85, hl + spec * 1.15);
            return half4(glass, c.a);
        }
    """

    fun apply(view: View, prefs: LauncherPrefs, radiusDp: Float = 20f, bgAlphaOverride: Int? = null) {
        val d = view.resources.displayMetrics.density
        val r = radiusDp * d
        if (!prefs.glassEnabled) return
        // RuntimeShader backdrop effect on supported devices (API 33+)
        if (Build.VERSION.SDK_INT >= 33) {
            try {
                val rs = RuntimeShader(SHADER)
                val c = prefs.glassColor
                rs.setFloatUniform("tint", Color.red(c)/255f, Color.green(c)/255f, Color.blue(c)/255f, 1f)
                rs.setFloatUniform("opacity", prefs.glassOpacity / 100f)
                rs.setFloatUniform("highlight", prefs.glassHighlight / 100f)
                rs.setFloatUniform("border", prefs.glassBorder / 100f)
                val w = view.width.coerceAtLeast(1).toFloat()
                val h = view.height.coerceAtLeast(1).toFloat()
                rs.setFloatUniform("size", w, h)
                view.setRenderEffect(RenderEffect.createRuntimeShaderEffect(rs, "content"))
            } catch (_: Exception) {
                // fallback below
            }
        }
        val alpha = bgAlphaOverride ?: (prefs.glassOpacity / 100f * 170).toInt().coerceIn(25, 210)
        val base = Color.argb(alpha, Color.red(prefs.glassColor), Color.green(prefs.glassColor), Color.blue(prefs.glassColor))
        val strokeA = (prefs.glassBorder / 100f * 140).toInt().coerceIn(20, 180)
        val topA = (alpha * 0.75f).toInt().coerceIn(20, 220)
        val bg = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(
                Color.argb(topA.coerceIn(20, 220), 238, 242, 255),
                Color.argb((alpha * 0.72f).toInt().coerceIn(20, 220), 196, 180, 255),
                base
            )
        ).apply {
            cornerRadius = r
            setStroke(max(1, (d*1.2f).toInt()), Color.argb(strokeA, 235, 240, 255))
        }
        view.background = bg
    }

    fun applyIconEdge(view: View, prefs: LauncherPrefs) {
        if (!prefs.glassEnabled || !prefs.glassIconEdges) return
        val d = view.resources.displayMetrics.density
        view.foreground = GradientDrawable().apply {
            cornerRadius = 14 * d
            setStroke(max(1, (d*1f).toInt()), Color.argb((prefs.glassBorder / 100f * 120).toInt().coerceIn(20,160), 255,255,255))
        }
    }
}
