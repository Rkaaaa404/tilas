package id.tilas.demo

import org.junit.Assert.*
import org.junit.Test
import kotlin.math.hypot

class RevealJuiceTest {
    @Test fun shakeIsZeroOutOfRangeAndBoundedThroughout() {
        for (ms in listOf(-100L, -1L, 250L, 251L, 1000L)) {
            assertEquals(0f to 0f, RevealJuice.shake(ms))
        }
        var maxMag = 0f
        for (ms in 0L until 250L) {
            val (x, y) = RevealJuice.shake(ms)
            val mag = hypot(x, y)
            assertTrue("Shake magnitude $mag exceeded 2.2 dp at ${ms}ms", mag <= 2.2f)
            if (mag > maxMag) maxMag = mag
        }
        assertTrue("Expected non-zero shake during 0..249ms", maxMag > 1f)
    }

    @Test fun sweepsAndGlitterMatchTier() {
        assertEquals(1, RevealJuice.sweeps(0))
        assertEquals(2, RevealJuice.sweeps(1))
        assertEquals(2, RevealJuice.sweeps(2))

        assertEquals(0, RevealJuice.glitterMs(0))
        assertEquals(0, RevealJuice.glitterMs(1))
        assertEquals(1400, RevealJuice.glitterMs(2))
    }

    @Test fun sweepXEndpointsAndMonotonic() {
        assertEquals(-0.3f, RevealJuice.sweepX(0f), 1e-5f)
        assertEquals(1.3f, RevealJuice.sweepX(1f), 1e-5f)
        var prev = RevealJuice.sweepX(0f)
        for (i in 1..100) {
            val cur = RevealJuice.sweepX(i / 100f)
            assertTrue("sweepX decreased at ${i / 100f}: $prev -> $cur", cur >= prev)
            prev = cur
        }
    }

    @Test fun dustAlphaAndRadiusBounds() {
        for (i in 0 until RevealJuice.DUST_COUNT) {
            val (x0, y0, a0) = RevealJuice.dust(i, 0f)
            assertEquals(0f, x0, 1e-5f)
            assertEquals(0f, y0, 1e-5f)
            assertEquals(1f, a0, 1e-5f)

            val (x1, y1, a1) = RevealJuice.dust(i, 1f)
            assertEquals(0f, a1, 1e-5f)
            val dist = hypot(x1, y1)
            assertTrue("Dust $i distance $dist exceeded 46 dp", dist <= 46f + 1e-4f)
            assertTrue("Dust $i did not move outward", dist > 0f)
        }
    }
}
