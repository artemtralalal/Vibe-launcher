package com.vibe.launcher

import android.content.Context
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Premium quick settings panel, opened by swiping down from the top-right corner. */
class VibeQuickSettings(
    context: Context,
    private val prefs: LauncherPrefs,
    private val states: Set<String>,
    private val onAction: (String) -> Unit
) : FrameLayout(context) {

    private val tiles = mutableListOf<LinearLayout>()
    private val tileIcons = mutableListOf<VibeIconView>()
    private val dim = View(context).apply {
        setBackgroundColor(0x99000000.toInt())
        layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)
        setOnClickListener { dismiss() }
    }

    private val items = listOf(
        Triple("wifi", "Wi-Fi", "wifi"),
        Triple("bluetooth", "Bluetooth", "bluetooth"),
        Triple("flashlight", "Фонарик", "flashlight"),
        Triple("rotate", "Автоповорот", "rotate"),
        Triple("airplane", "Режим полёта", "airplane"),
        Triple("mobile", "Мобильная сеть", "mobile"),
        Triple("power", "Энергосбережение", "powerToggle"),
        Triple("dnd", "Не беспокоить", "dnd"),
        Triple("location", "Геолокация", "location"),
        Triple("brightness", "Яркость", "brightness")
    )

    var onDismiss: (() -> Unit)? = null

    init {
        val d = resources.displayMetrics.density
        addView(dim)
        val panel = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding((18 * d).toInt(), (18 * d).toInt(), (18 * d).toInt(), (18 * d).toInt())
            background = android.graphics.drawable.GradientDrawable().apply {
                cornerRadius = prefs.quickRadius * d
                setColor(withAlpha(prefs.quickBgColor, prefs.quickPanelAlpha))
                setStroke((1 * d).toInt(), 0x55FFFFFF)
            }
            elevation = 120f
            alpha = 0f
            translationY = -(160 * d)
            scaleX = 0.94f; scaleY = 0.94f
        }
        val header = TextView(context).apply {
            val now = Date()
            text = "${SimpleDateFormat("HH:mm", Locale.getDefault()).format(now)}  •  ${SimpleDateFormat("d MMMM", Locale.getDefault()).format(now)}"
            setTextColor(Color.WHITE)
            textSize = 20f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
        }
        val status = TextView(context).apply {
            val battery = try {
                val i = context.registerReceiver(null, android.content.IntentFilter(android.content.Intent.ACTION_BATTERY_CHANGED))
                val level = i?.getIntExtra("level", 0) ?: 0
                val scale = i?.getIntExtra("scale", 100) ?: 100
                "${level * 100 / scale}%"
            } catch (_: Exception) { "—" }
            text = "Заряд $battery   •   Wi-Fi ${if ("wifi" in states) "вкл" else "выкл"}   •   BT ${if ("bluetooth" in states) "вкл" else "выкл"}"
            setTextColor(0xCCFFFFFF.toInt())
            textSize = 12f
        }
        panel.addView(header); panel.addView(status)

        val grid = GridLayout(context).apply { columnCount = 4 }
        val gap = (prefs.quickSpacing * d).toInt()
        items.forEach { (key, label, iconKind) ->
            val active = key in states
            val icon = VibeIconView(context).apply {
                kind = iconKind
                tint = if (active) (if (key == "flashlight") 0xFFFFD54F.toInt() else prefs.quickAccent) else 0xDDFFFFFF.toInt()
                layoutParams = LinearLayout.LayoutParams((prefs.quickIconSize * d).toInt(), (prefs.quickIconSize * d).toInt())
            }
            val text = TextView(context).apply {
                this.text = label
                setTextColor(if (active) Color.WHITE else 0xAAFFFFFF.toInt())
                textSize = 10f
            }
            val tile = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(gap, gap * 2, gap, gap * 2)
                background = android.graphics.drawable.GradientDrawable().apply {
                    cornerRadius = prefs.quickRadius * d * 0.6f
                    setColor(if (active) withAlpha(if (key == "flashlight") 0xFFFFD54F.toInt() else prefs.quickAccent, prefs.quickTileAlpha)
                            else withAlpha(Color.WHITE, 16))
                }
                layoutParams = GridLayout.LayoutParams().apply {
                    width = (74 * d).toInt(); height = (78 * d).toInt()
                    setMargins(gap / 2, gap, gap / 2, gap)
                }
                setOnClickListener { onAction(key) }
                setOnLongClickListener {
                    if (key == "flashlight") { onAction("flashlight_long"); true } else false
                }
                addView(icon); addView(text)
                alpha = 0f; translationY = -(24 * d)
            }
            tileIcons.add(icon); tiles.add(tile); grid.addView(tile)
        }
        panel.addView(grid)
        val lp = LayoutParams((resources.displayMetrics.widthPixels * 0.92f).toInt(), LayoutParams.WRAP_CONTENT).apply {
            gravity = Gravity.TOP or Gravity.END
            topMargin = (28 * d).toInt()
            marginEnd = (10 * d).toInt()
        }
        panel.layoutParams = lp
        addView(panel)
        val speed = 100f / prefs.quickAnimSpeed.coerceAtLeast(40)
        panel.animate().alpha(1f).translationY(0f).scaleX(1f).scaleY(1f)
            .setDuration((280 * speed).toLong()).setInterpolator(android.view.animation.DecelerateInterpolator(2f)).start()
        tiles.forEachIndexed { i, t ->
            t.animate().alpha(1f).translationY(0f).setStartDelay((40L + i * 26L * speed.toLong()))
                .setDuration((260 * speed).toLong()).setInterpolator(android.view.animation.OvershootInterpolator(1.1f * prefs.quickPhysics / 100f)).start()
        }
    }

    private fun withAlpha(color: Int, pct: Int): Int =
        (color and 0xFFFFFF) or ((pct.coerceIn(0, 100) * 255 / 100) shl 24)

    fun dismiss() {
        val speed = 100f / prefs.quickAnimSpeed.coerceAtLeast(40)
        animate().alpha(0f).setDuration((180 * speed).toLong()).withEndAction {
            try { (parent as? FrameLayout)?.removeView(this) } catch (_: Exception) {}
            onDismiss?.invoke()
        }.start()
    }
}
