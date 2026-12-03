package id.tilas.demo

import org.junit.Assert.*
import org.junit.Test

class RegionLookTest {
    @Test fun fogIsAVisibleVeilNotATint() = assertTrue(RegionLook.FOGGED.fillOpacity >= .35f)
    @Test fun unlockedAndFoggedDifferInEveryChannel() {
        val f = RegionLook.FOGGED; val u = RegionLook.UNLOCKED
        assertNotEquals(f.fill, u.fill); assertNotEquals(f.line, u.line)
        assertTrue("fog must cover far more than the unlocked wash", f.fillOpacity - u.fillOpacity >= .25f)
        assertTrue("the unlocked border must be the bolder one", u.lineWidth >= 2 * f.lineWidth)
        assertTrue(RegionLook.HALO_WIDTH > u.lineWidth)
    }
}
