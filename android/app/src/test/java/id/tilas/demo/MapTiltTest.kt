package id.tilas.demo

import org.junit.Assert.assertEquals
import org.junit.Test

class MapTiltTest {
    @Test fun farZoomIsFlatter25D() {
        assertEquals(20.0, MapTilt.forZoom(12.0), 0.01)
        assertEquals(20.0, MapTilt.forZoom(10.0), 0.01)
    }
    @Test fun tiltRisesWithZoom() {
        assertEquals(40.0, MapTilt.forZoom(14.0), 0.01)
        assertEquals(30.0, MapTilt.forZoom(13.0), 0.01)
        assertEquals(50.0, MapTilt.forZoom(15.0), 0.01)
    }
    @Test fun closeZoomIsFull3DAndCapped() {
        assertEquals(60.0, MapTilt.forZoom(16.0), 0.01)
        assertEquals(60.0, MapTilt.forZoom(18.5), 0.01)
    }
}
