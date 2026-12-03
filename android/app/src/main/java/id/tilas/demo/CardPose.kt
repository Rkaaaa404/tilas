package id.tilas.demo

import kotlin.math.cos
import kotlin.math.roundToInt

/** Pose math for the draggable postcard. Angles are degrees and may grow past ±360 while dragging. */
object CardPose {
    private fun c(deg: Float) = cos(Math.toRadians(deg.toDouble()))

    /** The card's normal points away from the viewer: the back side is visible. */
    fun showsBack(rx: Float, ry: Float) = c(rx) * c(ry) < 0

    /** On release the card rests flat on whichever side is nearest. */
    fun settle(deg: Float) = (deg / 180f).roundToInt() * 180f

    /** Extra (x, y) rotation for the face so it reads upright whichever way the card was turned over. */
    fun faceCorrection(rx: Float, ry: Float) = (if (c(rx) < 0) 180f else 0f) to (if (c(ry) < 0) 180f else 0f)
}
