package com.pinzone.cv

import android.graphics.Bitmap
import org.opencv.android.Utils
import org.opencv.core.*
import org.opencv.imgproc.Imgproc

object Detector {
    private val low  = Scalar(8.0, 140.0, 150.0)
    private val high = Scalar(28.0, 255.0, 255.0)
    private const val MIN_AREA = 25.0
    private const val MAX_AREA = 5000.0

    fun detect(bitmap: Bitmap, sw: Int, sh: Int): List<Target> {
        val rgba = Mat(); Utils.bitmapToMat(bitmap, rgba)
        val hsv = Mat()
        Imgproc.cvtColor(rgba, hsv, Imgproc.COLOR_RGBA2RGB)
        Imgproc.cvtColor(hsv, hsv, Imgproc.COLOR_RGB2HSV)
        val mask = Mat(); Core.inRange(hsv, low, high, mask)

        val k = Imgproc.getStructuringElement(Imgproc.MORPH_RECT, Size(3.0, 3.0))
        Imgproc.morphologyEx(mask, mask, Imgproc.MORPH_OPEN, k)
        Imgproc.morphologyEx(mask, mask, Imgproc.MORPH_CLOSE, k)

        val contours = ArrayList<MatOfPoint>()
        Imgproc.findContours(mask, contours, Mat(), Imgproc.RETR_EXTERNAL, Imgproc.CHAIN_APPROX_SIMPLE)

        val out = ArrayList<Target>()
        for (c in contours) {
            val area = Imgproc.contourArea(c)
            if (area < MIN_AREA || area > MAX_AREA) continue
            val r = Imgproc.boundingRect(c)
            val ar = r.width.toFloat() / r.height.coerceAtLeast(1)
            if (ar < 0.6f || ar > 4.0f) continue

            val cx = r.x + r.width / 2
            val cy = r.y + r.height / 2
            val bw = (r.width * 3.2f).toInt().coerceAtLeast(40)
            val bh = (bw * 1.6f).toInt()
            val bx = (cx - bw / 2).coerceIn(0, sw - 1)
            val by = (cy - bh / 2).coerceIn(0, sh - 1)
            val dist = (2500f / r.width).coerceIn(5f, 200f)
            out.add(Target(bx, by, bw, bh, dist, cx, cy))
        }
        rgba.release(); hsv.release(); mask.release()
        return out
    }
}
