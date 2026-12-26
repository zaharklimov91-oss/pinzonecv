package com.pinzone.cv

import kotlin.math.abs

object AutoAim {
    private var last = 0L

    fun process(targets: List<Target>, sw: Int, sh: Int) {
        if (!Settings.aimEnabled) return
        val svc = TapService.instance ?: return
        val cx = sw / 2f; val cy = sh / 2f
        val f = Settings.aimFov.toFloat()

        val t = targets
            .filter { abs(it.keyX - cx) <= f && abs(it.keyY - cy) <= f }
            .minByOrNull { (it.keyX - cx) * (it.keyX - cx) + (it.keyY - cy) * (it.keyY - cy) }
            ?: return

        val now = System.currentTimeMillis()
        if (now - last < Settings.aimDelay) return
        last = now

        val dx = t.keyX - cx
        val dy = t.keyY - cy

        if (Settings.aimModeTap) {
            svc.tap(t.keyX.toFloat(), t.keyY.toFloat(), 40L)
        } else {
            val ex = cx + dx * Settings.aimSens
            val ey = cy + dy * Settings.aimSens
            svc.swipe(cx, cy, ex, ey, 50L)
        }
    }
}
