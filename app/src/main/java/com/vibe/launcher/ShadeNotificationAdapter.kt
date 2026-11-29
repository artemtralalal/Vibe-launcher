package com.vibe.launcher

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ShadeNotificationAdapter(
    private val prefs: LauncherPrefs,
    private val onClear: (ShadeNotification) -> Unit
) : RecyclerView.Adapter<ShadeNotificationAdapter.VH>() {
    var items: List<ShadeNotification> = emptyList()
        set(value) { field = value; notifyDataSetChanged() }

    class VH(val root: LinearLayout, val icon: ImageView, val app: TextView, val title: TextView, val text: TextView, val time: TextView, val card: LinearLayout) : RecyclerView.ViewHolder(root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val d = parent.resources.displayMetrics.density
        val root = LinearLayout(parent.context).apply { orientation = LinearLayout.VERTICAL; layoutParams = RecyclerView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT) }
        val card = LinearLayout(parent.context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding((14*d).toInt(), (12*d).toInt(), (14*d).toInt(), (12*d).toInt())
            background = GradientDrawable().apply { cornerRadius = 20*d; setColor(0x55FFFFFF); setStroke((1*d).toInt(), 0x66FFFFFF) }
        }
        val top = LinearLayout(parent.context).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val icon = ImageView(parent.context).apply { layoutParams = LinearLayout.LayoutParams((28*d).toInt(), (28*d).toInt()) }
        val app = TextView(parent.context).apply { setTextColor(Color.WHITE); textSize = 12f; setPadding((8*d).toInt(),0,0,0); layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f) }
        val time = TextView(parent.context).apply { setTextColor(0xCCFFFFFF.toInt()); textSize = 11f }
        top.addView(icon); top.addView(app); top.addView(time)
        val title = TextView(parent.context).apply { setTextColor(Color.WHITE); textSize = 15f; setTypeface(typeface, android.graphics.Typeface.BOLD); setPadding(0,(6*d).toInt(),0,0) }
        val text = TextView(parent.context).apply { setTextColor(0xDDFFFFFF.toInt()); textSize = 13f; setPadding(0,(2*d).toInt(),0,0) }
        card.addView(top); card.addView(title); card.addView(text)
        val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        lp.bottomMargin = (10*d).toInt()
        root.addView(card, lp)
        return VH(root, icon, app, title, text, time, card)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(h: VH, position: Int) {
        val n = items[position]
        h.app.text = n.appLabel
        h.title.text = n.title
        h.text.text = n.text
        h.time.text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(n.time))
        try {
            val icon = h.itemView.context.packageManager.getApplicationIcon(n.pkg)
            h.icon.setImageDrawable(icon)
        } catch (_: Exception) { h.icon.setImageResource(android.R.drawable.ic_dialog_info) }
        val d = h.itemView.resources.displayMetrics.density
        val alpha = if (prefs.shadeGlassCards) (prefs.glassOpacity / 100f * 150).toInt().coerceIn(35,180) else 90
        h.card.background = GradientDrawable().apply { cornerRadius = 20*d; setColor(Color.argb(alpha, 255,255,255)); setStroke((1*d).toInt(), Color.argb(90,255,255,255)) }
        h.card.setOnLongClickListener { onClear(n); true }
    }
}
