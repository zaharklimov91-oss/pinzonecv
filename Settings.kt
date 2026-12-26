package com.pinzone.cv

import android.content.Context
import android.content.SharedPreferences

object Settings {
    private const val PREFS = "pinzone_cv"
    private var sp: SharedPreferences? = null

    var espEnabled = true
    var aimEnabled = false
    var aimFov = 250
    var aimSens = 0.35f
    var aimDelay = 120L
    var aimModeTap = false

    var trigEnabled = false
    var trigRadius = 40
    var trigDelay = 60L
    var trigX = -1f
    var trigY = -1f

    fun init(ctx: Context) {
        sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val s = sp!!
        espEnabled = s.getBoolean("esp", true)
        aimEnabled = s.getBoolean("aim", false)
        aimFov = s.getInt("aim_fov", 250)
        aimSens = s.getFloat("aim_sens", 0.35f)
        aimDelay = s.getLong("aim_delay", 120L)
        aimModeTap = s.getBoolean("aim_tap", false)
        trigEnabled = s.getBoolean("trig", false)
        trigRadius = s.getInt("trig_r", 40)
        trigDelay = s.getLong("trig_d", 60L)
        trigX = s.getFloat("trig_x", -1f)
        trigY = s.getFloat("trig_y", -1f)
    }

    fun save() {
        val s = sp ?: return
        s.edit()
            .putBoolean("esp", espEnabled)
            .putBoolean("aim", aimEnabled)
            .putInt("aim_fov", aimFov)
            .putFloat("aim_sens", aimSens)
            .putLong("aim_delay", aimDelay)
            .putBoolean("aim_tap", aimModeTap)
            .putBoolean("trig", trigEnabled)
            .putInt("trig_r", trigRadius)
            .putLong("trig_d", trigDelay)
            .putFloat("trig_x", trigX)
            .putFloat("trig_y", trigY)
            .apply()
    }
}
