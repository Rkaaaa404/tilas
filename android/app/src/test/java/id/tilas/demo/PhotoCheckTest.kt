package id.tilas.demo

import org.junit.Assert.*
import org.junit.Test

class PhotoCheckTest {
    private val w = 320
    private val h = 240
    private fun stripes(dark: Int, light: Int) = IntArray(w * h) { if (((it % w) / 8) % 2 == 0) dark else light }

    @Test fun darkPhotoMustBeRetaken() {
        val v = PhotoCheck.analyze(stripes(5, 30), w, h)
        assertFalse(v.usable)
        assertTrue(v.reasons.contains(PhotoCheck.TOO_DARK))
    }

    @Test fun glaringPhotoMustBeRetaken() {
        val v = PhotoCheck.analyze(stripes(220, 250), w, h)
        assertFalse(v.usable)
        assertTrue(v.reasons.contains(PhotoCheck.TOO_BRIGHT))
    }

    @Test fun blurryPhotoMustBeRetaken() {
        val v = PhotoCheck.analyze(IntArray(w * h) { 128 }, w, h)
        assertFalse(v.usable)
        assertTrue(v.reasons.contains(PhotoCheck.BLURRY))
    }

    @Test fun clearPhotoIsUsable() {
        for ((dark, light) in listOf(30 to 90, 60 to 180, 170 to 230)) {
            val v = PhotoCheck.analyze(stripes(dark, light), w, h)
            assertTrue("$dark/$light ${v.reasons}", v.usable)
        }
    }
}
