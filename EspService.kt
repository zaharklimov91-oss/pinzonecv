package com.pinzone.cv

import android.app.*
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.IBinder
import android.util.DisplayMetrics
import android.view.Gravity
import android.view.WindowManager
import androidx.core.app.NotificationCompat
import org.opencv.android.OpenCVLoader
class EspService : Service() {
    companion object {
        const val ACTION_START = "com.pinzone.cv.START"
        const val EXTRA_CODE = "code"; const val EXTRA_DATA = "data"
        private const val CH = "cv_ch"; private const val NID = 1
    }

    private var proj: MediaProjection? = null
    private var vd: VirtualDisplay? = null
    private var reader: ImageReader? = null
    private var overlay: OverlayView? = null
    private var menu: MenuOverlay? = null
    private var cap: ScreenCapturer? = null
    private lateinit var wm: WindowManager
    private var sw = 0; private var sh = 0

    private val cb = object : MediaProjection.Callback() { override fun onStop() = cleanup() }

    override fun onBind(i: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_START) {
            Settings.init(this)
            fg()
            val code = intent.getIntExtra(EXTRA_CODE, -1)
            val data = intent.getParcelableExtra<Intent>(EXTRA_DATA)
            if (code != -1 && data != null) start(code, data)
        }
        return START_STICKY
    }

    private fun fg() {
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel(CH, "PinzoneCV", NotificationManager.IMPORTANCE_LOW))
        val n = NotificationCompat.Builder(this, CH)
            .setContentTitle("PinzoneCV").setContentText("ESP + Aimbot + Trigger")
            .setSmallIcon(android.R.drawable.ic_menu_view).build()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q)
            startForeground(NID, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION)
        else startForeground(NID, n)
    }

    private fun start(code: Int, data: Intent) {
        if (!OpenCVLoader.initLocal()) return
        val mpm = getSystemService(MediaProjectionManager::class.java)
        proj = mpm.getMediaProjection(code, data)
        proj?.registerCallback(cb, null)

        val dm = DisplayMetrics().also { wm.defaultDisplay.getRealMetrics(it) }
        sw = dm.widthPixels; sh = dm.heightPixels
        reader = ImageReader.newInstance(sw, sh, PixelFormat.RGBA_8888, 2)
        vd = proj!!.createVirtualDisplay("cvcap", sw, sh, dm.densityDpi,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR, reader!!.surface, null, null)

        wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        overlay = OverlayView(this).apply { setScreenSize(sw, sh) }
        val p = WindowManager.LayoutParams(sw, sh,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else @Suppress("DEPRECATION") WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                    WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT)
        p.gravity = Gravity.TOP or Gravity.START
        wm.addView(overlay, p)

        menu = MenuOverlay(this, wm).also { it.show() }

        cap = ScreenCapturer(reader!!, sw, sh) { bmp ->
            val targets = Detector.detect(bmp, sw, sh)
            bmp.recycle()
            AutoAim.process(targets, sw, sh)
            TriggerBot.process(targets, sw, sh)
            overlay?.post { overlay?.updateTargets(targets) }
        }
        cap?.start()
    }

    private fun cleanup() {
        cap?.stop()
        menu?.hide(); menu = null
        overlay?.let { runCatching { wm.removeView(it) } }
        overlay = null
        vd?.release(); vd = null
        reader?.close(); reader = null
        proj?.unregisterCallback(cb); proj?.stop(); proj = null
        stopSelf()
    }

    override fun onDestroy() { cleanup(); super.onDestroy() }
}
