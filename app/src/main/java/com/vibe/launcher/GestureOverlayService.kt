package com.vibe.launcher

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import kotlin.math.abs

class GestureOverlayService : Service() {
    private var wm: WindowManager? = null
    private var barView: View? = null
    private lateinit var prefs: LauncherPrefs

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        prefs = LauncherPrefs(this)
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        if (Settings.canDrawOverlays(this)) showBar()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (Settings.canDrawOverlays(this)) showBar() else stopSelf()
        return START_STICKY
    }

    private fun showBar() {
        try { barView?.let { wm?.removeView(it) } } catch (_: Exception) {}
        val d = resources.displayMetrics.density
        val w = (prefs.gestureBarWidthDp * d).toInt()
        val h = (prefs.gestureBarHeightDp * d).toInt()
        val bar = View(this).apply {
            background = GradientDrawable().apply {
                cornerRadius = h / 2f
                setColor(prefs.gestureBarColor)
            }
            alpha = 0.95f
        }
        var startY = 0f
        var startX = 0f
        bar.setOnTouchListener { v, ev ->
            when (ev.actionMasked) {
                MotionEvent.ACTION_DOWN -> { startY = ev.rawY; startX = ev.rawX; true }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    val dy = startY - ev.rawY
                    val dx = abs(ev.rawX - startX)
                    if (dy > 24 * d && dy > dx) {
                        try {
                            val home = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            startActivity(home)
                        } catch (_: Exception) {}
                    }
                    true
                }
                else -> true
            }
        }
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE
        val lp = WindowManager.LayoutParams(
            w, h, type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        )
        lp.gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
        lp.y = (8 * d).toInt()
        try {
            wm?.addView(bar, lp)
            barView = bar
        } catch (_: Exception) {}
    }

    override fun onDestroy() {
        try { barView?.let { wm?.removeView(it) } } catch (_: Exception) {}
        barView = null
        super.onDestroy()
    }
}
