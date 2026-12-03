package id.tilas.demo

import kotlin.math.roundToInt

/** A crop rectangle in sensor-buffer pixels. */
data class Crop(val left: Int, val top: Int, val width: Int, val height: Int)

/**
 * What the camera preview actually showed. PreviewView (FILL_CENTER) fills the screen by cropping the centre of the
 * 4:3 sensor frame, but ImageCapture returns the whole frame, so the saved photo looked wider than the screen.
 * This returns the same centre crop in buffer coordinates (the buffer is still unrotated by [rotationDegrees]).
 */
object CameraFrame {
    fun visibleCrop(bufferW: Int, bufferH: Int, rotationDegrees: Int, viewW: Int, viewH: Int): Crop {
        if (viewW <= 0 || viewH <= 0) return Crop(0, 0, bufferW, bufferH)
        val sideways = rotationDegrees % 180 != 0
        val uprightW = if (sideways) bufferH else bufferW
        val uprightH = if (sideways) bufferW else bufferH
        val target = viewW.toDouble() / viewH
        var w = uprightW; var h = uprightH
        if (uprightW.toDouble() / uprightH > target) w = (uprightH * target).roundToInt() else h = (uprightW / target).roundToInt()
        val bw = if (sideways) h else w
        val bh = if (sideways) w else h
        return Crop((bufferW - bw) / 2, (bufferH - bh) / 2, bw, bh)
    }
}
