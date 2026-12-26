package com.pinzone.cv

import android.graphics.Bitmap
import android.media.ImageReader
import android.os.Handler
import android.os.HandlerThread

class ScreenCapturer(
    private val reader: ImageReader,
    private val w: Int, private val h: Int,
    private val onFrame: (Bitmap) -> Unit
) {
    private val thread = HandlerThread("cv-cap").apply { start() }
    private val handler = Handler(thread.looper)
    private var n = 0

    private val listener = ImageReader.OnImageAvailableListener { r ->
        val img = r.acquireLatestImage() ?: return@OnImageAvailableListener
        try {
            n++
            if (n % 3 != 0) return@OnImageAvailableListener
            val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            bmp.copyPixelsFromBuffer(img.planes[0].buffer)
            onFrame(bmp)
        } finally { img.close() }
    }

    fun start() { reader.setOnImageAvailableListener(listener, handler) }
    fun stop() { handler.removeCallbacksAndMessages(null); thread.quitSafely() }
}
