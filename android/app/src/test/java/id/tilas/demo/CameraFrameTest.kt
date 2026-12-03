package id.tilas.demo

import org.junit.Assert.assertEquals
import org.junit.Test

class CameraFrameTest {
    @Test fun portraitPhoneKeepsOnlyWhatThePreviewShowed() {
        // 4:3 sensor buffer, rotated 90° into a tall 1280×2772 screen: the sides of the upright image are cut.
        val c = CameraFrame.visibleCrop(1280, 960, 90, 1280, 2772)
        // Upright the image is 960×1280; the screen aspect keeps 1280 × (1280/2772) ≈ 591 px of its width.
        assertEquals(Crop(0, 184, 1280, 591), c)
        assertEquals(1280.0 / 2772, c.height.toDouble() / c.width, 0.01)
    }
    @Test fun matchingAspectKeepsTheWholeFrame() {
        assertEquals(Crop(0, 0, 1280, 960), CameraFrame.visibleCrop(1280, 960, 0, 400, 300))
        assertEquals(Crop(0, 0, 1280, 960), CameraFrame.visibleCrop(1280, 960, 90, 300, 400))
    }
    @Test fun unknownViewSizeFallsBackToFullFrame() {
        assertEquals(Crop(0, 0, 1280, 960), CameraFrame.visibleCrop(1280, 960, 90, 0, 0))
    }
}
