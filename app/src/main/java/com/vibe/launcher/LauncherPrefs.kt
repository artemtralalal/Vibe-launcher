package com.vibe.launcher

import android.content.Context
import org.json.JSONArray

class LauncherPrefs(context: Context) {
    private val prefs = context.getSharedPreferences("launcher_prefs", Context.MODE_PRIVATE)

    var flagshipAnimations: Boolean
        get() = prefs.getBoolean(KEY_FLAGSHIP, true)
        set(value) = prefs.edit().putBoolean(KEY_FLAGSHIP, value).apply()

    // Animation tuning (percent/scale factors kept simple)
    var openDuration: Int
        get() = prefs.getInt("open_duration", 380)
        set(v) = prefs.edit().putInt("open_duration", v).apply()
    var closeDuration: Int
        get() = prefs.getInt("close_duration", 340)
        set(v) = prefs.edit().putInt("close_duration", v).apply()
    var openScale: Float
        get() = prefs.getFloat("open_scale", 0.85f)
        set(v) = prefs.edit().putFloat("open_scale", v).apply()
    var closeScale: Float
        get() = prefs.getFloat("close_scale", 0.88f)
        set(v) = prefs.edit().putFloat("close_scale", v).apply()
    var openTranslateX: Float
        get() = prefs.getFloat("open_tx", 0f)
        set(v) = prefs.edit().putFloat("open_tx", v).apply()
    var openTranslateY: Float
        get() = prefs.getFloat("open_ty", 0f)
        set(v) = prefs.edit().putFloat("open_ty", v).apply()
    var closeTranslateX: Float
        get() = prefs.getFloat("close_tx", 0f)
        set(v) = prefs.edit().putFloat("close_tx", v).apply()
    var closeTranslateY: Float
        get() = prefs.getFloat("close_ty", -40f)
        set(v) = prefs.edit().putFloat("close_ty", v).apply()

    var closeArcHeight: Float
        get() = prefs.getFloat("close_arc_h", 280f)
        set(v) = prefs.edit().putFloat("close_arc_h", v).apply()

    var landscapeDockSide: String
        get() = prefs.getString("land_dock_side", "right") ?: "right"
        set(v) = prefs.edit().putString("land_dock_side", v).apply()
    var landscapeGridCols: Int
        get() = prefs.getInt("land_cols", 6)
        set(v) = prefs.edit().putInt("land_cols", v).apply()
    var landscapeIconScale: Int
        get() = prefs.getInt("land_icon_scale", 85)
        set(v) = prefs.edit().putInt("land_icon_scale", v).apply()
    var landscapeDockPadding: Int
        get() = prefs.getInt("land_dock_pad", 8)
        set(v) = prefs.edit().putInt("land_dock_pad", v).apply()
    var landscapeGridPadding: Int
        get() = prefs.getInt("land_grid_pad", 12)
        set(v) = prefs.edit().putInt("land_grid_pad", v).apply()
    var portraitGridCols: Int
        get() = prefs.getInt("port_cols", 4)
        set(v) = prefs.edit().putInt("port_cols", v).apply()
    var portraitGridPadding: Int
        get() = prefs.getInt("port_grid_pad", 16)
        set(v) = prefs.edit().putInt("port_grid_pad", v).apply()
    var gridSideMargin: Int
        get() = prefs.getInt("grid_side_margin", 16)
        set(v) = prefs.edit().putInt("grid_side_margin", v.coerceIn(0, 64)).apply()
    var gridTopPadding: Int
        get() = prefs.getInt("grid_top_pad", 0)
        set(v) = prefs.edit().putInt("grid_top_pad", v.coerceIn(0,200)).apply()
    var gridBottomPadding: Int
        get() = prefs.getInt("grid_bottom_pad", 0)
        set(v) = prefs.edit().putInt("grid_bottom_pad", v.coerceIn(0,200)).apply()
    var iconScale: Int
        get() = prefs.getInt("icon_scale", 100)
        set(v) = prefs.edit().putInt("icon_scale", v.coerceIn(60, 140)).apply()
    var iconTintMode: String
        get() = prefs.getString("icon_tint_mode", "default") ?: "default" // default,light,dark,transparent,color
        set(v) = prefs.edit().putString("icon_tint_mode", v).apply()
    var iconTintColor: Int
        get() = prefs.getInt("icon_tint_color", 0xFFFFFFFF.toInt())
        set(v) = prefs.edit().putInt("icon_tint_color", v).apply()
    var homeGridRows: Int
        get() = prefs.getInt("home_grid_rows", 6)
        set(v) = prefs.edit().putInt("home_grid_rows", v).apply()
    var openOvershoot: Float
        get() = prefs.getFloat("open_overshoot", 0.6f)
        set(v) = prefs.edit().putFloat("open_overshoot", v).apply()
    var closeOvershoot: Float
        get() = prefs.getFloat("close_overshoot", 0.4f)
        set(v) = prefs.edit().putFloat("close_overshoot", v).apply()

    var gestureBounce: Boolean
        get() = prefs.getBoolean("gesture_bounce", true)
        set(v) = prefs.edit().putBoolean("gesture_bounce", v).apply()

    var accountName: String
        get() = prefs.getString("account_name", "Гость") ?: "Гость"
        set(v) = prefs.edit().putString("account_name", v).apply()

    var monoWallpaperStyle: Int
        get() = prefs.getInt("mono_wallpaper_style", 0)
        set(v) = prefs.edit().putInt("mono_wallpaper_style", v).apply()

    var wallpaperStyle: String
        get() = prefs.getString("wallpaper_style", "coloros1") ?: "coloros1"
        set(v) = prefs.edit().putString("wallpaper_style", v).apply()

    var hyperos4Beta2: Boolean
        get() = prefs.getBoolean("hyperos4_beta2", false)
        set(v) = prefs.edit().putBoolean("hyperos4_beta2", v).apply()

    var volumePanelEnabled: Boolean
        get() = prefs.getBoolean("volume_panel_enabled", true)
        set(v) = prefs.edit().putBoolean("volume_panel_enabled", v).apply()

    var lightMode: Boolean
        get() = prefs.getBoolean("light_mode", false)
        set(v) = prefs.edit().putBoolean("light_mode", v).apply()

    var fineWindowScale: Int
        get() = prefs.getInt("fine_window_scale", 100)
        set(v) = prefs.edit().putInt("fine_window_scale", v.coerceIn(60, 140)).apply()
    var fineCloseBounce: Int
        get() = prefs.getInt("fine_close_bounce", 60)
        set(v) = prefs.edit().putInt("fine_close_bounce", v.coerceIn(0, 150)).apply()
    var fineGestureBounce: Int
        get() = prefs.getInt("fine_gesture_bounce", 60)
        set(v) = prefs.edit().putInt("fine_gesture_bounce", v.coerceIn(0, 150)).apply()
    var finePreviewSpeed: Int
        get() = prefs.getInt("fine_preview_speed", 100)
        set(v) = prefs.edit().putInt("fine_preview_speed", v.coerceIn(40, 180)).apply()

    var tweakPressBreath: Boolean
        get() = prefs.getBoolean("tweak_press_breath", true)
        set(v) = prefs.edit().putBoolean("tweak_press_breath", v).apply()
    var tweakPlaceWave: Boolean
        get() = prefs.getBoolean("tweak_place_wave", true)
        set(v) = prefs.edit().putBoolean("tweak_place_wave", v).apply()
    var tweakCloseSpark: Boolean
        get() = prefs.getBoolean("tweak_close_spark", true)
        set(v) = prefs.edit().putBoolean("tweak_close_spark", v).apply()

    var closeGearSpin: Boolean
        get() = prefs.getBoolean("close_gear_spin", false)
        set(v) = prefs.edit().putBoolean("close_gear_spin", v).apply()
    var closeGearDuration: Int
        get() = prefs.getInt("close_gear_duration", 420)
        set(v) = prefs.edit().putInt("close_gear_duration", v.coerceIn(120, 1200)).apply()
    var closeCustomPhone: Boolean
        get() = prefs.getBoolean("close_custom_phone", false)
        set(v) = prefs.edit().putBoolean("close_custom_phone", v).apply()
    var closeCustomCamera: Boolean
        get() = prefs.getBoolean("close_custom_camera", false)
        set(v) = prefs.edit().putBoolean("close_custom_camera", v).apply()
    var closeCustomGallery: Boolean
        get() = prefs.getBoolean("close_custom_gallery", false)
        set(v) = prefs.edit().putBoolean("close_custom_gallery", v).apply()
    var closeCustomWeather: Boolean
        get() = prefs.getBoolean("close_custom_weather", false)
        set(v) = prefs.edit().putBoolean("close_custom_weather", v).apply()
    var closeCustomMessages: Boolean
        get() = prefs.getBoolean("close_custom_messages", false)
        set(v) = prefs.edit().putBoolean("close_custom_messages", v).apply()
    var closeCustomSecurity: Boolean
        get() = prefs.getBoolean("close_custom_security", false)
        set(v) = prefs.edit().putBoolean("close_custom_security", v).apply()

    var advancedTextures: Boolean
        get() = prefs.getBoolean("advanced_textures", true)
        set(v) = prefs.edit().putBoolean("advanced_textures", v).apply()

    var quickRadius: Int
        get() = prefs.getInt("quick_radius", 26)
        set(v) = prefs.edit().putInt("quick_radius", v.coerceIn(0, 48)).apply()
    var quickPanelAlpha: Int
        get() = prefs.getInt("quick_panel_alpha", 88)
        set(v) = prefs.edit().putInt("quick_panel_alpha", v.coerceIn(20, 100)).apply()
    var quickTileAlpha: Int
        get() = prefs.getInt("quick_tile_alpha", 90)
        set(v) = prefs.edit().putInt("quick_tile_alpha", v.coerceIn(20, 100)).apply()
    var quickBlur: Int
        get() = prefs.getInt("quick_blur", 28)
        set(v) = prefs.edit().putInt("quick_blur", v.coerceIn(0, 80)).apply()
    var quickBgColor: Int
        get() = prefs.getInt("quick_bg_color", 0xFF111827.toInt())
        set(v) = prefs.edit().putInt("quick_bg_color", v).apply()
    var quickAccent: Int
        get() = prefs.getInt("quick_accent", 0xFF448AFF.toInt())
        set(v) = prefs.edit().putInt("quick_accent", v).apply()
    var quickIconSize: Int
        get() = prefs.getInt("quick_icon_size", 28)
        set(v) = prefs.edit().putInt("quick_icon_size", v.coerceIn(18, 44)).apply()
    var quickSpacing: Int
        get() = prefs.getInt("quick_spacing", 10)
        set(v) = prefs.edit().putInt("quick_spacing", v.coerceIn(4, 24)).apply()
    var quickAnimSpeed: Int
        get() = prefs.getInt("quick_anim_speed", 100)
        set(v) = prefs.edit().putInt("quick_anim_speed", v.coerceIn(40, 200)).apply()
    var quickPhysics: Int
        get() = prefs.getInt("quick_physics", 100)
        set(v) = prefs.edit().putInt("quick_physics", v.coerceIn(0, 200)).apply()

    var closeEffectsEnabled: Boolean
        get() = prefs.getBoolean("close_effects_enabled", false)
        set(v) = prefs.edit().putBoolean("close_effects_enabled", v).apply()
    var closeEffect: String
        get() = prefs.getString("close_effect", "wave") ?: "wave"
        set(v) = prefs.edit().putString("close_effect", v).apply()
    var closeEffectIntensity: Int
        get() = prefs.getInt("close_effect_intensity", 70)
        set(v) = prefs.edit().putInt("close_effect_intensity", v.coerceIn(0, 100)).apply()
    var closeEffectSpeed: Int
        get() = prefs.getInt("close_effect_speed", 100)
        set(v) = prefs.edit().putInt("close_effect_speed", v.coerceIn(30, 200)).apply()
    var closeEffectRadius: Int
        get() = prefs.getInt("close_effect_radius", 120)
        set(v) = prefs.edit().putInt("close_effect_radius", v.coerceIn(40, 280)).apply()
    var closeEffectWave: Int
        get() = prefs.getInt("close_effect_wave", 60)
        set(v) = prefs.edit().putInt("close_effect_wave", v.coerceIn(0, 100)).apply()
    var closeEffectParticles: Int
        get() = prefs.getInt("close_effect_particles", 24)
        set(v) = prefs.edit().putInt("close_effect_particles", v.coerceIn(4, 60)).apply()
    var closeEffectFade: Int
        get() = prefs.getInt("close_effect_fade", 500)
        set(v) = prefs.edit().putInt("close_effect_fade", v.coerceIn(150, 1500)).apply()

    var lockedApps: String
        get() = prefs.getString("locked_apps", "") ?: ""
        set(v) = prefs.edit().putString("locked_apps", v).apply()
    var appLockTimeout: Int
        get() = prefs.getInt("app_lock_timeout", 0)
        set(v) = prefs.edit().putInt("app_lock_timeout", v.coerceIn(0, 60)).apply()

    var assistantEnabled: Boolean
        get() = prefs.getBoolean("assistant_enabled", true)
        set(v) = prefs.edit().putBoolean("assistant_enabled", v).apply()
    var assistantCameraPackage: String
        get() = prefs.getString("assistant_camera_package", "") ?: ""
        set(v) = prefs.edit().putString("assistant_camera_package", v).apply()

    var earthLocation: String
        get() = prefs.getString("earth_location", "mountains") ?: "mountains"
        set(v) = prefs.edit().putString("earth_location", v).apply()
    var moonLocation: String
        get() = prefs.getString("moon_location", "craters") ?: "craters"
        set(v) = prefs.edit().putString("moon_location", v).apply()
    var aodClockWeight: Int
        get() = prefs.getInt("aod_clock_weight", 400)
        set(v) = prefs.edit().putInt("aod_clock_weight", v.coerceIn(100, 900)).apply()
    var aodClockColor: Int
        get() = prefs.getInt("aod_clock_color", 0xFFFFFFFF.toInt())
        set(v) = prefs.edit().putInt("aod_clock_color", v).apply()
    var aodShowWeather: Boolean
        get() = prefs.getBoolean("aod_show_weather", false)
        set(v) = prefs.edit().putBoolean("aod_show_weather", v).apply()
    var aodDoubleTapMoveClock: Boolean
        get() = prefs.getBoolean("aod_double_tap_move_clock", true)
        set(v) = prefs.edit().putBoolean("aod_double_tap_move_clock", v).apply()

    var settingsTheme: String
        get() = prefs.getString("settings_theme", "vibe") ?: "vibe"
        set(v) = prefs.edit().putString("settings_theme", v).apply()
    var miuiGearAnim: Boolean
        get() = prefs.getBoolean("miui_gear_anim", false)
        set(v) = prefs.edit().putBoolean("miui_gear_anim", v).apply()

    var newCloseAnim: Boolean
        get() = prefs.getBoolean("new_close_anim", true)
        set(v) = prefs.edit().putBoolean("new_close_anim", v).apply()
    var closeStrength: Int
        get() = prefs.getInt("close_strength", 50)
        set(v) = prefs.edit().putInt("close_strength", v.coerceIn(0, 100)).apply()
    var closeRandomStrength: Boolean
        get() = prefs.getBoolean("close_random_strength", false)
        set(v) = prefs.edit().putBoolean("close_random_strength", v).apply()
    var closeIconScale: Int
        get() = prefs.getInt("close_icon_scale", 100)
        set(v) = prefs.edit().putInt("close_icon_scale", v.coerceIn(50, 100)).apply()

    var openZoomMode: String
        get() = prefs.getString("open_zoom_mode", "none") ?: "none" // none|in|out
        set(v) = prefs.edit().putString("open_zoom_mode", v).apply()
    var openZoomAmount: Int
        get() = prefs.getInt("open_zoom_amount", 20)
        set(v) = prefs.edit().putInt("open_zoom_amount", v.coerceIn(0, 100)).apply()
    var openZoomSpeed: Int
        get() = prefs.getInt("open_zoom_speed", 100)
        set(v) = prefs.edit().putInt("open_zoom_speed", v.coerceIn(20, 200)).apply()
    var closeZoomMode: String
        get() = prefs.getString("close_zoom_mode", "none") ?: "none"
        set(v) = prefs.edit().putString("close_zoom_mode", v).apply()
    var closeZoomAmount: Int
        get() = prefs.getInt("close_zoom_amount", 20)
        set(v) = prefs.edit().putInt("close_zoom_amount", v.coerceIn(0, 100)).apply()

    // Animation Studio
    var animStudioEnabled: Boolean
        get() = prefs.getBoolean("anim_studio_on", false)
        set(v) = prefs.edit().putBoolean("anim_studio_on", v).apply()
    var animStudioPressure: Int
        get() = prefs.getInt("anim_studio_pressure", 0)
        set(v) = prefs.edit().putInt("anim_studio_pressure", v.coerceIn(0, 200)).apply()
    var animStudioWindowPoints: String
        get() = prefs.getString("anim_studio_win_pts", "") ?: ""
        set(v) = prefs.edit().putString("anim_studio_win_pts", v).apply()
    var animStudioIconPoints: String
        get() = prefs.getString("anim_studio_icon_pts", "") ?: ""
        set(v) = prefs.edit().putString("anim_studio_icon_pts", v).apply()
    var animStudioPerspX: Int
        get() = prefs.getInt("anim_studio_px", 0)
        set(v) = prefs.edit().putInt("anim_studio_px", v.coerceIn(-100, 100)).apply()
    var animStudioPerspY: Int
        get() = prefs.getInt("anim_studio_py", 0)
        set(v) = prefs.edit().putInt("anim_studio_py", v.coerceIn(-100, 100)).apply()
    var animStudioPerspZ: Int
        get() = prefs.getInt("anim_studio_pz", 0)
        set(v) = prefs.edit().putInt("anim_studio_pz", v.coerceIn(-100, 100)).apply()
    var animStudioSpeed: Int
        get() = prefs.getInt("anim_studio_speed", 100)
        set(v) = prefs.edit().putInt("anim_studio_speed", v.coerceIn(20, 200)).apply()
    var animStudioScale: Int
        get() = prefs.getInt("anim_studio_scale", 100)
        set(v) = prefs.edit().putInt("anim_studio_scale", v.coerceIn(50, 200)).apply()
    var animStudioOffsetX: Int
        get() = prefs.getInt("anim_studio_ox", 100)
        set(v) = prefs.edit().putInt("anim_studio_ox", v.coerceIn(0, 200)).apply()
    var animStudioOffsetY: Int
        get() = prefs.getInt("anim_studio_oy", 100)
        set(v) = prefs.edit().putInt("anim_studio_oy", v.coerceIn(0, 200)).apply()
    var animStudioSyncCorners: Boolean
        get() = prefs.getBoolean("anim_studio_sync", true)
        set(v) = prefs.edit().putBoolean("anim_studio_sync", v).apply()
    var animStudioFullscreen: Boolean
        get() = prefs.getBoolean("anim_studio_full", true)
        set(v) = prefs.edit().putBoolean("anim_studio_full", v).apply()
    var animStudioWindowCorners: String
        get() = prefs.getString("anim_studio_win_c", "") ?: ""
        set(v) = prefs.edit().putString("anim_studio_win_c", v).apply()
    var animStudioIconCorners: String
        get() = prefs.getString("anim_studio_icon_c", "") ?: ""
        set(v) = prefs.edit().putString("anim_studio_icon_c", v).apply()
    var animStudioPreset: String
        get() = prefs.getString("anim_studio_preset", "close") ?: "close"
        set(v) = prefs.edit().putString("anim_studio_preset", v).apply()

    var unlockSound: Boolean
        get() = prefs.getBoolean("unlock_sound", false)
        set(v) = prefs.edit().putBoolean("unlock_sound", v).apply()
    var uiSoundVolume: Int
        get() = prefs.getInt("ui_sound_vol", 70)
        set(v) = prefs.edit().putInt("ui_sound_vol", v.coerceIn(0,100)).apply()
    var touchFxEnabled: Boolean
        get() = prefs.getBoolean("touch_fx", false)
        set(v) = prefs.edit().putBoolean("touch_fx", v).apply()
    var touchFxStyle: String
        get() = prefs.getString("touch_fx_style", "android") ?: "android"
        set(v) = prefs.edit().putString("touch_fx_style", v).apply()
    var touchFxEnd: String
        get() = prefs.getString("touch_fx_end", "shrink") ?: "shrink"
        set(v) = prefs.edit().putString("touch_fx_end", v).apply()
    var touchFxSize: Int
        get() = prefs.getInt("touch_fx_size", 50)
        set(v) = prefs.edit().putInt("touch_fx_size", v.coerceIn(10,100)).apply()
    var touchFxSpeed: Int
        get() = prefs.getInt("touch_fx_speed", 50)
        set(v) = prefs.edit().putInt("touch_fx_speed", v.coerceIn(10,100)).apply()
    var motionBlurBeta: Boolean
        get() = prefs.getBoolean("motion_blur_beta", false)
        set(v) = prefs.edit().putBoolean("motion_blur_beta", v).apply()

    var wallUnlockBlurMode: String
        get() = prefs.getString("wall_unlock_blur_mode", "from") ?: "from" // from|to
        set(v) = prefs.edit().putString("wall_unlock_blur_mode", v).apply()
    var wallUnlockBlur: Int
        get() = prefs.getInt("wall_unlock_blur", 40)
        set(v) = prefs.edit().putInt("wall_unlock_blur", v.coerceIn(0,100)).apply()
    var wallZoomMode: String
        get() = prefs.getString("wall_zoom_mode", "in") ?: "in"
        set(v) = prefs.edit().putString("wall_zoom_mode", v).apply()
    var wallZoom: Int
        get() = prefs.getInt("wall_zoom", 20)
        set(v) = prefs.edit().putInt("wall_zoom", v.coerceIn(0,100)).apply()
    var wallVideoUri: String
        get() = prefs.getString("wall_video_uri", "") ?: ""
        set(v) = prefs.edit().putString("wall_video_uri", v).apply()
    var wallLockVideoUri: String
        get() = prefs.getString("wall_lock_video_uri", "") ?: ""
        set(v) = prefs.edit().putString("wall_lock_video_uri", v).apply()

    var islandEnabled: Boolean
        get() = prefs.getBoolean("island_enabled", false)
        set(v) = prefs.edit().putBoolean("island_enabled", v).apply()
    var islandAlways: Boolean
        get() = prefs.getBoolean("island_always", false)
        set(v) = prefs.edit().putBoolean("island_always", v).apply()
    var islandRightHand: Boolean
        get() = prefs.getBoolean("island_right", false)
        set(v) = prefs.edit().putBoolean("island_right", v).apply()
    var islandX: Int
        get() = prefs.getInt("island_x", 100)
        set(v) = prefs.edit().putInt("island_x", v.coerceIn(0,200)).apply()
    var islandY: Int
        get() = prefs.getInt("island_y", 20)
        set(v) = prefs.edit().putInt("island_y", v.coerceIn(0,200)).apply()
    var islandW: Int
        get() = prefs.getInt("island_w", 100)
        set(v) = prefs.edit().putInt("island_w", v.coerceIn(20,200)).apply()
    var islandH: Int
        get() = prefs.getInt("island_h", 100)
        set(v) = prefs.edit().putInt("island_h", v.coerceIn(20,200)).apply()
    var islandPress: Int
        get() = prefs.getInt("island_press", 50)
        set(v) = prefs.edit().putInt("island_press", v.coerceIn(0,100)).apply()
    var blurEnabled: Boolean
        get() = prefs.getBoolean("blur_enabled", true)
        set(v) = prefs.edit().putBoolean("blur_enabled", v).apply()

    var themePreset: String
        get() = prefs.getString("theme_preset", "android") ?: "android"
        set(v) = prefs.edit().putString("theme_preset", v).apply()

    var liquidGlass: Boolean
        get() = prefs.getBoolean("liquid_glass", false)
        set(v) = prefs.edit().putBoolean("liquid_glass", v).apply()

    var liquidWobble: Boolean
        get() = prefs.getBoolean("liquid_wobble", true)
        set(v) = prefs.edit().putBoolean("liquid_wobble", v).apply()

    var liquidWobbleIntensity: Int
        get() = prefs.getInt("liquid_wobble_i", 50)
        set(v) = prefs.edit().putInt("liquid_wobble_i", v.coerceIn(0, 100)).apply()

    var homeIconsFromDrawer: Boolean
        get() = prefs.getBoolean("home_icons_from_drawer", true)
        set(v) = prefs.edit().putBoolean("home_icons_from_drawer", v).apply()

    var animPreset: String
        get() = prefs.getString("anim_preset", "custom") ?: "custom" // custom | genie
        set(v) = prefs.edit().putString("anim_preset", v).apply()

    var dockStyle: String
        get() = prefs.getString("dock_style", "blur") ?: "blur" // legacy
        set(v) = prefs.edit().putString("dock_style", v).apply()

    var dockLayout: String
        get() {
            val v = prefs.getString("dock_layout", null)
            if (v != null) return if (v == "macos") "harbor" else if (v == "fold_right") "orbit" else v
            return when (dockStyle) { "macos" -> "harbor"; "fold_right" -> "orbit"; else -> "standard" }
        }
        set(v) = prefs.edit().putString("dock_layout", v).apply()

    var dockBg: String
        get() {
            val v = prefs.getString("dock_bg", null)
            if (v != null) return v
            return when (dockStyle) { "glass","solid","transparent","blur" -> dockStyle; else -> "blur" }
        }
        set(v) = prefs.edit().putString("dock_bg", v).apply()

    var dockTransparency: Int
        get() = prefs.getInt("dock_transparency", 40) // 0=opaque,100=transparent
        set(v) = prefs.edit().putInt("dock_transparency", v.coerceIn(0, 100)).apply()

    var dockRadius: Int
        get() = prefs.getInt("dock_radius", 28)
        set(v) = prefs.edit().putInt("dock_radius", v.coerceIn(0, 50)).apply()

    var dockCornerMode: String
        get() = prefs.getString("dock_corner_mode", "bottom") ?: "bottom" // bottom | bottom-left | bottom-right
        set(v) = prefs.edit().putString("dock_corner_mode", v).apply()

    private fun dockOffsetKey(axis: String): String = "dock_${axis}_offset_${dockStyle}"
    var dockXOffset: Int
        get() = prefs.getInt(dockOffsetKey("x"), prefs.getInt("dock_x_offset", 0))
        set(v) = prefs.edit().putInt(dockOffsetKey("x"), v.coerceIn(-200, 200)).apply()

    var dockYOffset: Int
        get() = prefs.getInt(dockOffsetKey("y"), prefs.getInt("dock_y_offset", 0))
        set(v) = prefs.edit().putInt(dockOffsetKey("y"), v.coerceIn(-200, 200)).apply()

    var dockHideOnOpen: Boolean
        get() = prefs.getBoolean("dock_hide_open", true)
        set(v) = prefs.edit().putBoolean("dock_hide_open", v).apply()

    var dockHideStyle: String
        get() = prefs.getString("dock_hide_style", "slide") ?: "slide" // slide | genie
        set(v) = prefs.edit().putString("dock_hide_style", v).apply()

    var dockBounceMs: Int
        get() = prefs.getInt("dock_bounce_ms", 450)
        set(v) = prefs.edit().putInt("dock_bounce_ms", v.coerceIn(0, 2000)).apply()

    var desktopMode: Boolean
        get() = prefs.getBoolean("desktop_mode", false)
        set(v) = prefs.edit().putBoolean("desktop_mode", v).apply()

    var landscapeDockPosition: String
        get() = prefs.getString("land_dock_pos", "right") ?: "right" // right | left | bottom
        set(v) = prefs.edit().putString("land_dock_pos", v).apply()

    var screenScale: Int
        get() = prefs.getInt("screen_scale", 100)
        set(v) = prefs.edit().putInt("screen_scale", v.coerceIn(50, 200)).apply()
    var screenInsetTop: Int
        get() = prefs.getInt("screen_inset_top", 0)
        set(v) = prefs.edit().putInt("screen_inset_top", v.coerceIn(0,200)).apply()
    var screenInsetBottom: Int
        get() = prefs.getInt("screen_inset_bottom", 0)
        set(v) = prefs.edit().putInt("screen_inset_bottom", v.coerceIn(0,200)).apply()
    var screenInsetLeft: Int
        get() = prefs.getInt("screen_inset_left", 0)
        set(v) = prefs.edit().putInt("screen_inset_left", v.coerceIn(0,200)).apply()
    var screenInsetRight: Int
        get() = prefs.getInt("screen_inset_right", 0)
        set(v) = prefs.edit().putInt("screen_inset_right", v.coerceIn(0,200)).apply()
    var virtualStatusBar: Boolean
        get() = prefs.getBoolean("virtual_status_bar", false)
        set(v) = prefs.edit().putBoolean("virtual_status_bar", v).apply()
    var virtualStatusClockCenter: Boolean
        get() = prefs.getBoolean("vsb_clock_center", false)
        set(v) = prefs.edit().putBoolean("vsb_clock_center", v).apply()
    var virtualStatusBatteryPercent: Boolean
        get() = prefs.getBoolean("vsb_batt_pct", true)
        set(v) = prefs.edit().putBoolean("vsb_batt_pct", v).apply()
    var virtualStatusShowWeather: Boolean
        get() = prefs.getBoolean("vsb_weather", false)
        set(v) = prefs.edit().putBoolean("vsb_weather", v).apply()
    var virtualStatusHeight: Int
        get() = prefs.getInt("vsb_height", 28)
        set(v) = prefs.edit().putInt("vsb_height", v.coerceIn(20,60)).apply()
    var virtualStatusOffsetX: Int
        get() = prefs.getInt("vsb_ox", 0)
        set(v) = prefs.edit().putInt("vsb_ox", v.coerceIn(-200,200)).apply()
    var virtualStatusOffsetY: Int
        get() = prefs.getInt("vsb_oy", 0)
        set(v) = prefs.edit().putInt("vsb_oy", v.coerceIn(-200,200)).apply()
    var virtualStatusBalance: String
        get() = prefs.getString("vsb_balance", "") ?: ""
        set(v) = prefs.edit().putString("vsb_balance", v).apply()

    var refreshRatePref: Int
        get() = prefs.getInt("refresh_rate_pref", 0) // 0 auto
        set(v) = prefs.edit().putInt("refresh_rate_pref", v).apply()

    var dockScale: Int
        get() = prefs.getInt("dock_scale", 100)
        set(v) = prefs.edit().putInt("dock_scale", v.coerceIn(70, 140)).apply()
    var dockWidth: Int
        get() = prefs.getInt("dock_width", 100) // percent
        set(v) = prefs.edit().putInt("dock_width", v.coerceIn(40, 100)).apply()
    var dockHeight: Int
        get() = prefs.getInt("dock_height", 72) // dp-ish units
        set(v) = prefs.edit().putInt("dock_height", v.coerceIn(56, 140)).apply()

    var doubleTapLock: Boolean
        get() = prefs.getBoolean("double_tap_lock", true)
        set(v) = prefs.edit().putBoolean("double_tap_lock", v).apply()

    var lockAnimation: String
        get() = prefs.getString("lock_animation", "pixel") ?: "pixel"
        set(v) = prefs.edit().putString("lock_animation", v).apply()

    var aodEnabled: Boolean
        get() = prefs.getBoolean("aod_enabled", false)
        set(v) = prefs.edit().putBoolean("aod_enabled", v).apply()
    var lockScreenEnabled: Boolean
        get() = prefs.getBoolean("lock_screen_enabled", false)
        set(v) = prefs.edit().putBoolean("lock_screen_enabled", v).apply()
    var lockScreenSwipeUnlock: Boolean
        get() = prefs.getBoolean("lock_swipe_unlock", true)
        set(v) = prefs.edit().putBoolean("lock_swipe_unlock", v).apply()
    var lockScreenShortcuts: Boolean
        get() = prefs.getBoolean("lock_shortcuts", true)
        set(v) = prefs.edit().putBoolean("lock_shortcuts", v).apply()

    var fullscreenMode: Boolean
        get() = prefs.getBoolean("fullscreen_mode", false)
        set(v) = prefs.edit().putBoolean("fullscreen_mode", v).apply()

    var aodStyle: String
        get() = prefs.getString("aod_style", "hyperos") ?: "hyperos"
        set(v) = prefs.edit().putString("aod_style", v).apply()

    var aodTapToWake: String
        get() = prefs.getString("aod_tap_wake", "double") ?: "double"
        set(v) = prefs.edit().putString("aod_tap_wake", v).apply()

    var aodClockSize: Int
        get() = prefs.getInt("aod_clock_size", 56)
        set(v) = prefs.edit().putInt("aod_clock_size", v.coerceIn(24, 96)).apply()
    var aodClockX: Int
        get() = prefs.getInt("aod_clock_x", 50) // percent
        set(v) = prefs.edit().putInt("aod_clock_x", v.coerceIn(0, 100)).apply()
    var aodClockY: Int
        get() = prefs.getInt("aod_clock_y", 45)
        set(v) = prefs.edit().putInt("aod_clock_y", v.coerceIn(0, 100)).apply()
    var aodFontBold: Boolean
        get() = prefs.getBoolean("aod_font_bold", true)
        set(v) = prefs.edit().putBoolean("aod_font_bold", v).apply()
    var aodShowDate: Boolean
        get() = prefs.getBoolean("aod_show_date", true)
        set(v) = prefs.edit().putBoolean("aod_show_date", v).apply()
    var aodFpEnabled: Boolean
        get() = prefs.getBoolean("aod_fp_enabled", true)
        set(v) = prefs.edit().putBoolean("aod_fp_enabled", v).apply()
    var aodFpStyle: String
        get() = prefs.getString("aod_fp_style", "xiaomi") ?: "xiaomi"
        set(v) = prefs.edit().putString("aod_fp_style", v).apply()
    var aodFpX: Int
        get() = prefs.getInt("aod_fp_x", 50)
        set(v) = prefs.edit().putInt("aod_fp_x", v.coerceIn(0, 100)).apply()
    var aodFpY: Int
        get() = prefs.getInt("aod_fp_y", 78)
        set(v) = prefs.edit().putInt("aod_fp_y", v.coerceIn(0, 100)).apply()

    var powerSaving: Boolean
        get() = prefs.getBoolean("power_saving", false)
        set(v) = prefs.edit().putBoolean("power_saving", v).apply()

    var tiltAnimation: Boolean
        get() = prefs.getBoolean("tilt_anim", false)
        set(v) = prefs.edit().putBoolean("tilt_anim", v).apply()

    var tiltIntensity: Int
        get() = prefs.getInt("tilt_intensity", 50)
        set(v) = prefs.edit().putInt("tilt_intensity", v.coerceIn(0, 100)).apply()

    var windowCornerRadius: Int
        get() = prefs.getInt("window_corner", 32)
        set(v) = prefs.edit().putInt("window_corner", v.coerceIn(0, 60)).apply()

    var devMode: Boolean
        get() = prefs.getBoolean("dev_mode", false)
        set(v) = prefs.edit().putBoolean("dev_mode", v).apply()
    var blurRadius: Float
        get() = prefs.getFloat("blur_radius", 24f)
        set(v) = prefs.edit().putFloat("blur_radius", v).apply()
    var iconPackPackage: String
        get() = prefs.getString("icon_pack", "") ?: ""
        set(v) = prefs.edit().putString("icon_pack", v).apply()

    var welcomeDone: Boolean
        get() = prefs.getBoolean("welcome_done", false)
        set(v) = prefs.edit().putBoolean("welcome_done", v).apply()

    var iconShape: String
        get() = prefs.getString("icon_shape", "squircle") ?: "squircle"
        set(v) = prefs.edit().putString("icon_shape", v).apply()

    var unlockAnim: String
        get() = prefs.getString("unlock_anim", "pixel") ?: "pixel"
        set(v) = prefs.edit().putString("unlock_anim", v).apply()
    var iosOldTopScale: Int
        get() = prefs.getInt("ios_old_top_scale", 300)
        set(v) = prefs.edit().putInt("ios_old_top_scale", v.coerceIn(120, 400)).apply()
    var iosOldBottomScale: Int
        get() = prefs.getInt("ios_old_bottom_scale", 112)
        set(v) = prefs.edit().putInt("ios_old_bottom_scale", v.coerceIn(100, 180)).apply()
    var iosOldSpeed: Int
        get() = prefs.getInt("ios_old_speed", 100)
        set(v) = prefs.edit().putInt("ios_old_speed", v.coerceIn(40, 220)).apply()
    var settingsGearSpin: Int
        get() = prefs.getInt("settings_gear_spin", 100)
        set(v) = prefs.edit().putInt("settings_gear_spin", v.coerceIn(0, 300)).apply()

    var closeAnimIntensity: Int
        get() = prefs.getInt("close_anim_intensity", 100)
        set(v) = prefs.edit().putInt("close_anim_intensity", v.coerceIn(0, 300)).apply()

    var shatterStrength: Int
        get() = prefs.getInt("shatter_strength", 100)
        set(v) = prefs.edit().putInt("shatter_strength", v.coerceIn(0, 200)).apply()
    var hyperosTheme: Boolean
        get() = prefs.getBoolean("hyperos_theme", false)
        set(v) = prefs.edit().putBoolean("hyperos_theme", v).apply()
    var devNewMenu: Boolean
        get() = prefs.getBoolean("dev_new_menu", false)
        set(v) = prefs.edit().putBoolean("dev_new_menu", v).apply()
    var recentsStyle: String
        get() = prefs.getString("recents_style", "vertical") ?: "vertical" // vertical|horizontal|stack
        set(v) = prefs.edit().putString("recents_style", v).apply()
    var gestureNav: Boolean
        get() = prefs.getBoolean("gesture_nav", false)
        set(v) = prefs.edit().putBoolean("gesture_nav", v).apply()
    var gestureBarOverlay: Boolean
        get() = prefs.getBoolean("gesture_bar_overlay", false)
        set(v) = prefs.edit().putBoolean("gesture_bar_overlay", v).apply()
    var gestureBarColor: Int
        get() = prefs.getInt("gesture_bar_color", 0xE6FFFFFF.toInt())
        set(v) = prefs.edit().putInt("gesture_bar_color", v).apply()
    var gestureBarHeightDp: Int
        get() = prefs.getInt("gesture_bar_height_dp", 5)
        set(v) = prefs.edit().putInt("gesture_bar_height_dp", v.coerceIn(2, 16)).apply()
    var gestureBarWidthDp: Int
        get() = prefs.getInt("gesture_bar_width_dp", 140)
        set(v) = prefs.edit().putInt("gesture_bar_width_dp", v.coerceIn(60, 260)).apply()
    var gestureBarOffsetX: Int
        get() = prefs.getInt("gesture_bar_offset_x", 0)
        set(v) = prefs.edit().putInt("gesture_bar_offset_x", v.coerceIn(-200, 200)).apply()
    var gestureBarOffsetY: Int
        get() = prefs.getInt("gesture_bar_offset_y", 0)
        set(v) = prefs.edit().putInt("gesture_bar_offset_y", v.coerceIn(-120, 120)).apply()
    var sidebarEnabled: Boolean
        get() = prefs.getBoolean("sidebar_enabled", false)
        set(v) = prefs.edit().putBoolean("sidebar_enabled", v).apply()
    var sidebarSide: String
        get() = prefs.getString("sidebar_side", "left") ?: "left" // left|right
        set(v) = prefs.edit().putString("sidebar_side", v).apply()
    var sidebarApps: String
        get() = prefs.getString("sidebar_apps", "") ?: ""
        set(v) = prefs.edit().putString("sidebar_apps", v).apply()
    var gestureRecentSlots: String
        get() = prefs.getString("gesture_recent_slots", "") ?: ""
        set(v) = prefs.edit().putString("gesture_recent_slots", v).apply()

    // Liquid Glass
    var glassEnabled: Boolean
        get() = prefs.getBoolean("glass_enabled", true)
        set(v) = prefs.edit().putBoolean("glass_enabled", v).apply()
    var glassIconEdges: Boolean
        get() = prefs.getBoolean("glass_icon_edges", true)
        set(v) = prefs.edit().putBoolean("glass_icon_edges", v).apply()
    var glassOpacity: Int
        get() = prefs.getInt("glass_opacity", 45)
        set(v) = prefs.edit().putInt("glass_opacity", v.coerceIn(5, 95)).apply()
    var glassBlur: Int
        get() = prefs.getInt("glass_blur", 40)
        set(v) = prefs.edit().putInt("glass_blur", v.coerceIn(0, 100)).apply()
    var glassHighlight: Int
        get() = prefs.getInt("glass_highlight", 55)
        set(v) = prefs.edit().putInt("glass_highlight", v.coerceIn(0, 100)).apply()
    var glassBorder: Int
        get() = prefs.getInt("glass_border", 40)
        set(v) = prefs.edit().putInt("glass_border", v.coerceIn(0, 100)).apply()
    var glassColor: Int
        get() = prefs.getInt("glass_color", 0xFFFFFFFF.toInt())
        set(v) = prefs.edit().putInt("glass_color", v).apply()

    // Notification shade
    var shadeEnabled: Boolean
        get() = prefs.getBoolean("shade_enabled", true)
        set(v) = prefs.edit().putBoolean("shade_enabled", v).apply()
    var shadeGlassCards: Boolean
        get() = prefs.getBoolean("shade_glass_cards", true)
        set(v) = prefs.edit().putBoolean("shade_glass_cards", v).apply()
    var shadeGrouping: Boolean
        get() = prefs.getBoolean("shade_grouping", true)
        set(v) = prefs.edit().putBoolean("shade_grouping", v).apply()
    var shadeStacking: Boolean
        get() = prefs.getBoolean("shade_stacking", true)
        set(v) = prefs.edit().putBoolean("shade_stacking", v).apply()
    var shadeAnimSpeed: Int
        get() = prefs.getInt("shade_anim_speed", 100)
        set(v) = prefs.edit().putInt("shade_anim_speed", v.coerceIn(40, 200)).apply()
    var shadeBlur: Int
        get() = prefs.getInt("shade_blur", 50)
        set(v) = prefs.edit().putInt("shade_blur", v.coerceIn(0, 100)).apply()
    var shadeSwipeSensitivity: Int
        get() = prefs.getInt("shade_swipe_sensitivity", 100)
        set(v) = prefs.edit().putInt("shade_swipe_sensitivity", v.coerceIn(40, 200)).apply()

    // Vibe Duo Mode
    var duoModeEnabled: Boolean
        get() = prefs.getBoolean("duo_mode_enabled", false)
        set(v) = prefs.edit().putBoolean("duo_mode_enabled", v).apply()
    var duoFabX: Int
        get() = prefs.getInt("duo_fab_x", 24)
        set(v) = prefs.edit().putInt("duo_fab_x", v).apply()
    var duoFabY: Int
        get() = prefs.getInt("duo_fab_y", 200)
        set(v) = prefs.edit().putInt("duo_fab_y", v).apply()
    var duoFabSize: Int
        get() = prefs.getInt("duo_fab_size", 52)
        set(v) = prefs.edit().putInt("duo_fab_size", v.coerceIn(36, 96)).apply()
    var duoFabAlpha: Int
        get() = prefs.getInt("duo_fab_alpha", 85)
        set(v) = prefs.edit().putInt("duo_fab_alpha", v.coerceIn(20, 100)).apply()
    var duoFabEdge: String
        get() = prefs.getString("duo_fab_edge", "right") ?: "right"
        set(v) = prefs.edit().putString("duo_fab_edge", v).apply()
    var duoPendingOrientation: String
        get() = prefs.getString("duo_pending_orientation", "") ?: "" // "landscape"|"portrait"|""
        set(v) = prefs.edit().putString("duo_pending_orientation", v).apply()

    fun getCloseAnim(key: String): String = prefs.getString("close_anim_$key", "") ?: ""
    fun setCloseAnim(key: String, value: String) { prefs.edit().putString("close_anim_$key", value).apply() }
    fun getOpenAnim(key: String): String = prefs.getString("open_anim_$key", "") ?: ""
    fun setOpenAnim(key: String, value: String) { prefs.edit().putString("open_anim_$key", value).apply() }
    var settingsIconStyle: String
        get() = prefs.getString("settings_icon_style", "default") ?: "default"
        set(v) = prefs.edit().putString("settings_icon_style", v).apply()

    var layoutInitialized: Boolean
        get() = prefs.getBoolean("layout_initialized", false)
        set(v) = prefs.edit().putBoolean("layout_initialized", v).apply()

    var showLabels: Boolean
        get() = prefs.getBoolean("show_labels", true)
        set(v) = prefs.edit().putBoolean("show_labels", v).apply()

    var drawerStyle: String
        get() = prefs.getString("drawer_style", "swipe") ?: "swipe"
        set(v) = prefs.edit().putString("drawer_style", v).apply()

    var drawerLayout: String
        get() = prefs.getString("drawer_layout", "grid") ?: "grid"
        set(v) = prefs.edit().putString("drawer_layout", v).apply()
    var iosLibraryOpenMode: String
        get() = prefs.getString("ios_lib_open", "page") ?: "page" // page | swipe_up
        set(v) = prefs.edit().putString("ios_lib_open", v).apply()
    var homeWidgetIds: String
        get() = prefs.getString("home_widget_ids", "") ?: ""
        set(v) = prefs.edit().putString("home_widget_ids", v).apply()
    var drawerBlur: Int
        get() = prefs.getInt("drawer_blur", 20)
        set(v) = prefs.edit().putInt("drawer_blur", v.coerceIn(0,100)).apply()
    var drawerDim: Int
        get() = prefs.getInt("drawer_dim", 40)
        set(v) = prefs.edit().putInt("drawer_dim", v.coerceIn(0,100)).apply()
    var drawerFolderRadius: Int
        get() = prefs.getInt("drawer_folder_radius", 24)
        set(v) = prefs.edit().putInt("drawer_folder_radius", v.coerceIn(0,40)).apply()
    var drawerFolderStyle: String
        get() = prefs.getString("drawer_folder_style", "large") ?: "large" // large|small
        set(v) = prefs.edit().putString("drawer_folder_style", v).apply()
    var drawerGridCols: Int
        get() = prefs.getInt("drawer_grid_cols", 4)
        set(v) = prefs.edit().putInt("drawer_grid_cols", v.coerceIn(3,6)).apply()

    var drawerIpadMode: Boolean
        get() = prefs.getBoolean("drawer_ipad", false)
        set(v) = prefs.edit().putBoolean("drawer_ipad", v).apply()

    var musicAnimEnabled: Boolean
        get() = prefs.getBoolean("music_anim_enabled", false)
        set(v) = prefs.edit().putBoolean("music_anim_enabled", v).apply()

    var musicPermissionAsked: Boolean
        get() = prefs.getBoolean("music_perm_asked", false)
        set(v) = prefs.edit().putBoolean("music_perm_asked", v).apply()

    fun saveFolders(json: String) { prefs.edit().putString("folders_json", json).apply() }
    fun loadFolders(): String = prefs.getString("folders_json", "[]") ?: "[]"

    fun setIconOverride(key: String, uri: String) { prefs.edit().putString("icon_ovr_$key", uri).apply() }
    fun getIconOverride(key: String): String = prefs.getString("icon_ovr_$key", "") ?: ""
    fun clearIconOverride(key: String) { prefs.edit().remove("icon_ovr_$key").apply() }

    var accentColor: Int
        get() = prefs.getInt("accent_color", 0xFF7C4DFF.toInt())
        set(v) = prefs.edit().putInt("accent_color", v).apply()

    var iconRadius: Int
        get() = prefs.getInt("icon_radius", 50)
        set(v) = prefs.edit().putInt("icon_radius", v.coerceIn(0, 100)).apply()

    var iconRadiusTL: Int
        get() = prefs.getInt("icon_r_tl", -1)
        set(v) = prefs.edit().putInt("icon_r_tl", v).apply()
    var iconRadiusTR: Int
        get() = prefs.getInt("icon_r_tr", -1)
        set(v) = prefs.edit().putInt("icon_r_tr", v).apply()
    var iconRadiusBL: Int
        get() = prefs.getInt("icon_r_bl", -1)
        set(v) = prefs.edit().putInt("icon_r_bl", v).apply()
    var iconRadiusBR: Int
        get() = prefs.getInt("icon_r_br", -1)
        set(v) = prefs.edit().putInt("icon_r_br", v).apply()

    var currentPage: Int
        get() = prefs.getInt("current_page", 0)
        set(v) = prefs.edit().putInt("current_page", v).apply()

    var iconPressAnim: Boolean
        get() = prefs.getBoolean("icon_press_anim", true)
        set(v) = prefs.edit().putBoolean("icon_press_anim", v).apply()

    fun savePages(pages: List<List<String?>>, mode: String = "portrait") {
        val arr = JSONArray()
        pages.forEach { page ->
            val p = JSONArray()
            page.forEach { p.put(it ?: "") }
            arr.put(p)
        }
        prefs.edit().putString(KEY_PAGES + "_" + mode, arr.toString()).apply()
        if (mode == "portrait") prefs.edit().putString(KEY_PAGES, arr.toString()).apply()
    }

    fun loadPages(mode: String = "portrait"): List<List<String?>> {
        val raw = prefs.getString(KEY_PAGES + "_" + mode, null) ?: if (mode == "portrait") prefs.getString(KEY_PAGES, null) else null
        if (raw != null) {
            return try {
                val arr = JSONArray(raw)
                List(arr.length()) { i ->
                    val p = arr.optJSONArray(i) ?: JSONArray()
                    MutableList(p.length()) { j -> p.optString(j).takeIf { it.isNotBlank() } }
                }
            } catch (_: Exception) { emptyList() }
        }
        if (mode != "portrait") return emptyList()
        val old = loadList(KEY_GRID)
        if (old.isEmpty()) return emptyList()
        val slots = MutableList<String?>(24) { null }
        old.forEachIndexed { i, k -> if (i < 24) slots[i] = k }
        return listOf(slots)
    }

    fun saveGridOrder(keys: List<String>) {
        // legacy compat: save as single page
        savePages(listOf(keys))
    }

    fun saveDockOrder(keys: List<String>, mode: String = "portrait") {
        prefs.edit().putString(KEY_DOCK + "_" + mode, JSONArray(keys).toString()).apply()
        if (mode == "portrait") prefs.edit().putString(KEY_DOCK, JSONArray(keys).toString()).apply()
    }

    fun loadGridOrder(): List<String> = loadPages().firstOrNull()?.filterNotNull() ?: emptyList()
    fun loadDockOrder(mode: String = "portrait"): List<String> {
        val raw = prefs.getString(KEY_DOCK + "_" + mode, null) ?: if (mode == "portrait") prefs.getString(KEY_DOCK, null) else null
        if (raw == null) return emptyList()
        return try { val arr = JSONArray(raw); List(arr.length()) { i -> arr.optString(i) }.filter { it.isNotBlank() } } catch (_: Exception) { emptyList() }
    }

    private fun loadList(key: String): List<String> {
        val raw = prefs.getString(key, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            List(arr.length()) { i -> arr.optString(i) }.filter { it.isNotBlank() }
        } catch (_: Exception) {
            emptyList()
        }
    }

    companion object {
        private const val KEY_FLAGSHIP = "flagship_animations"
        private const val KEY_GRID = "grid_order"
        private const val KEY_DOCK = "dock_order"
        private const val KEY_PAGES = "home_pages"
    }
}
