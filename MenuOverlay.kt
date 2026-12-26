package com.pinzone.cv

import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.*

class MenuOverlay(private val ctx: Context, private val wm: WindowManager) {

    private var root: LinearLayout? = null
    private var panel: LinearLayout? = null
    private var collapsed = false

    private val params = WindowManager.LayoutParams(
        WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT,
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        else @Suppress("DEPRECATION") WindowManager.LayoutParams.TYPE_PHONE,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
        PixelFormat.TRANSLUCENT
    ).apply { gravity = Gravity.TOP or Gravity.START; x = 20; y = 140 }

    fun show() {
        val rootL = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#CC101418"))
            setPadding(16, 12, 16, 12)
        }

        val header = LinearLayout(ctx).apply { orientation = LinearLayout.HORIZONTAL }
        header.addView(TextView(ctx).apply {
            text = "PinzoneCV"; setTextColor(Color.WHITE); textSize = 15f
        }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        header.addView(Button(ctx).apply {
            text = "−"; setTextColor(Color.WHITE)
            setOnClickListener { toggle() }
        }, LinearLayout.LayoutParams(90, 70))
        rootL.addView(header)

        val p = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL }
        panel = p

        addSwitch("ESP", Settings.espEnabled) { Settings.espEnabled = it; Settings.save() }
        addSwitch("Aimbot", Settings.aimEnabled) { Settings.aimEnabled = it; Settings.save() }
        addSlider("FOV", 50, 600, Settings.aimFov) { Settings.aimFov = it; Settings.save() }
        addSlider("Sens ×100", 5, 100, (Settings.aimSens * 100).toInt()) { Settings.aimSens = it / 100f; Settings.save() }
        addSlider("Aim delay", 0, 500, Settings.aimDelay.toInt()) { Settings.aimDelay = it.toLong(); Settings.save() }
        addSwitch("Aim: tap-режим", Settings.aimModeTap) { Settings.aimModeTap = it; Settings.save() }

        addSwitch("Triggerbot", Settings.trigEnabled) { Settings.trigEnabled = it; Settings.save() }
        addSlider("Trig radius", 10, 200, Settings.trigRadius) { Settings.trigRadius = it; Settings.save() }
        addSlider("Trig delay", 0, 300, Settings.trigDelay.toInt()) { Settings.trigDelay = it.toLong(); Settings.save() }
        addSlider("Fire X", 0, 2400, Settings.trigX.coerceAtLeast(0f).toInt()) { Settings.trigX = it.toFloat(); Settings.save() }
        addSlider("Fire Y", 0, 1080, Settings.trigY.coerceAtLeast(0f).toInt()) { Settings.trigY = it.toFloat(); Settings.save() }

        rootL.addView(p)
        root = rootL
        wm.addView(rootL, params)
    }

    private fun addSwitch(label: String, initial: Boolean, onChange: (Boolean) -> Unit) {
        panel?.addView(Switch(ctx).apply {
            text = label; setTextColor(Color.WHITE); isChecked = initial
            setOnCheckedChangeListener { _, b -> onChange(b) }
        })
    }

    private fun addSlider(label: String, min: Int, max: Int, initial: Int, onChange: (Int) -> Unit) {
        val tv = TextView(ctx).apply { text = "$label: $initial"; setTextColor(Color.WHITE); textSize = 13f }
        val sb = SeekBar(ctx).apply {
            this.max = max - min
            progress = (initial - min).coerceIn(0, this.max)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(s: SeekBar?, v: Int, fromUser: Boolean) {
                    val val_ = v + min
                    tv.text = "$label: $val_"
                    onChange(val_)
                }
                override fun onStartTrackingTouch(s: SeekBar?) {}
                override fun onStopTrackingTouch(s: SeekBar?) {}
            })
        }
        panel?.addView(tv); panel?.addView(sb)
    }

    private fun toggle() {
        collapsed = !collapsed
        panel?.visibility = if (collapsed) View.GONE else View.VISIBLE
    }

    fun hide() {
        root?.let { runCatching { wm.removeView(it) } }
        root = null
    }
}
