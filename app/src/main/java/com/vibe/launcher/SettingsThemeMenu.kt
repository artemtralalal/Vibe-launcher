package com.vibe.launcher

import android.content.Context
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.view.animation.DecelerateInterpolator

/** Custom (non-Android) popup used by the "Settings themes" category. */
class SettingsThemeMenu(
    context: Context,
    private val anchor: View,
    private val accent: Int,
    private val onPick: (String) -> Unit
) : FrameLayout(context) {

    private val items = listOf(
        Triple("miui14", "HyperOS 4 / MIUI 14", "style"),
        Triple("miui13", "Xiaomi MIUI 13", "themes"),
        Triple("light", "Светлый стиль", "brightness"),
        Triple("dark", "Тёмный стиль", "powerToggle"),
        Triple("vibe", "Vibe Standard", "gear")
    )

    private val card: LinearLayout

    init {
        val dim = View(context).apply {
            setBackgroundColor(0x99000000.toInt())
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)
            alpha = 0f
            setOnClickListener { dismiss() }
        }
        addView(dim, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))

        card = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(8), dp(8), dp(8), dp(8))
            background = android.graphics.drawable.GradientDrawable().apply {
                cornerRadius = dp(20).toFloat()
                setColor(0xF01C1C20.toInt())
                setStroke(dp(1), 0x55FFFFFF)
            }
            elevation = 140f
            alpha = 0f
            scaleX = 0.9f; scaleY = 0.9f
        }
        items.forEach { (key, label, icon) ->
            val iv = VibeIconView(context).apply {
                this.kind = icon
                tint = if (key == "vibe") 0xFF82E9FF.toInt() else accent
                layoutParams = LinearLayout.LayoutParams(dp(30), dp(30)).apply { marginEnd = dp(12) }
            }
            val tv = TextView(context).apply {
                text = label
                setTextColor(Color.WHITE)
                textSize = 14f
            }
            val row = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(12), dp(12), dp(12), dp(12))
                minimumHeight = dp(50)
                setOnClickListener { onPick(key); dismiss() }
                addView(iv); addView(tv)
            }
            card.addView(row)
        }
        val lp = LayoutParams(dp(240), LayoutParams.WRAP_CONTENT)
        val loc = IntArray(2); anchor.getLocationOnScreen(loc)
        lp.leftMargin = loc[0].coerceAtMost(resources.displayMetrics.widthPixels - dp(250))
        lp.topMargin = if (loc[1] > resources.displayMetrics.heightPixels / 2) loc[1] - card.dpHeight() - dp(10) else loc[1] + anchor.height + dp(8)
        addView(card, lp)
        dim.animate().alpha(1f).setDuration(160).start()
        card.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(220)
            .setInterpolator(DecelerateInterpolator(2f)).start()
        for (i in 0 until card.childCount) {
            val child = card.getChildAt(i)
            child.alpha = 0f; child.translationY = dp(10).toFloat()
            child.animate().alpha(1f).translationY(0f).setStartDelay(40L + i * 26L).setDuration(180).start()
        }
    }

    private fun View.dpHeight(): Int {
        measure(
            MeasureSpec.makeMeasureSpec(dp(240), MeasureSpec.EXACTLY),
            MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)
        )
        return measuredHeight
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    fun dismiss() {
        card.animate().alpha(0f).scaleX(0.94f).setDuration(140).withEndAction {
            try { (parent as? FrameLayout)?.removeView(this) } catch (_: Exception) {}
        }.start()
    }
}
