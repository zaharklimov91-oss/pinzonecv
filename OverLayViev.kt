package com.pinzone.cv

import android.content.Context
import android.graphics.*
import android.view.View

class OverlayView(ctx: Context) : View(ctx) {
    private var targets: List<Target> = emptyList()
    private var sw = 0; private var sh = 0

    private val boxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FF3B3B"); style = Paint.Style.STROKE; strokeWidth = 4f
    }
    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#00FF66") }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.YELLOW; textSize = 30f; typeface = Typeface.DEFAULT_BOLD
    }
    private val fovPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#55FF00FF"); style = Paint.Style.STROKE; strokeWidth = 3f
    }
    private val trigPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.CYAN; style = Paint.Style.STROKE; strokeWidth = 3f
    }
    private val crossPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#AAFFFFFF"); strokeWidth = 2f }

    fun setScreenSize(w: Int, h: Int) { sw = w; sh = h }
    fun updateTargets(list: List<Target>) { targets = list; postInvalidate() }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = sw / 2f; val cy = sh / 2f

        canvas.drawLine(cx - 20, cy, cx + 20, cy, crossPaint)
        canvas.drawLine(cx, cy - 20, cx, cy + 20, crossPaint)

        if (Settings.aimEnabled) {
            val f = Settings.aimFov.toFloat()
            canvas.drawRect(cx - f, cy - f, cx + f, cy + f, fovPaint)
        }
        if (Settings.trigEnabled) {
            canvas.drawCircle(cx, cy, Settings.trigRadius.toFloat(), trigPaint)
        }

        if (!Settings.espEnabled) return
        for (t in targets) {
            val l = t.x.toFloat(); val tp = t.y.toFloat()
            val r = (t.x + t.w).toFloat(); val b = (t.y + t.h).toFloat()
            canvas.drawRect(l, tp, r, b, boxPaint)
            canvas.drawCircle(t.keyX.toFloat(), t.keyY.toFloat(), 6f, dotPaint)
            canvas.drawText("%.0f м".format(t.dist), l, tp - 12f, textPaint)
        }
    }
}
