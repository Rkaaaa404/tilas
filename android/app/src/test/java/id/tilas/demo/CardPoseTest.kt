package id.tilas.demo

import org.junit.Assert.*
import org.junit.Test

class CardPoseTest {
    @Test fun frontFacesViewerUntilEitherAxisPassesNinety() {
        assertFalse(CardPose.showsBack(0f, 0f))
        assertFalse(CardPose.showsBack(60f, -80f))
        assertTrue(CardPose.showsBack(0f, 100f))
        assertTrue(CardPose.showsBack(-120f, 0f))
    }
    @Test fun flippingBothAxesShowsFrontAgain() {
        assertFalse(CardPose.showsBack(180f, 180f))
        assertTrue(CardPose.showsBack(180f, 360f))
    }
    @Test fun releaseSettlesOnNearestSide() {
        assertEquals(0f, CardPose.settle(70f), 0f)
        assertEquals(180f, CardPose.settle(100f), 0f)
        assertEquals(-180f, CardPose.settle(-140f), 0f)
        assertEquals(360f, CardPose.settle(300f), 0f)
    }
    @Test fun faceContentIsCounterRotatedSoTextReadsUpright() {
        assertEquals(0f to 0f, CardPose.faceCorrection(10f, 20f))
        assertEquals(0f to 180f, CardPose.faceCorrection(0f, 180f))  // flipped sideways: undo the mirror on Y
        assertEquals(180f to 0f, CardPose.faceCorrection(180f, 0f))  // flipped vertically: undo it on X
        assertEquals(180f to 180f, CardPose.faceCorrection(180f, 180f)) // upside-down front: rotate it back
    }
}
