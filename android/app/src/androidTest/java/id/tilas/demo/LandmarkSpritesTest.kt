package id.tilas.demo

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import id.tilas.demo.ui.LandmarkSprites
import id.tilas.demo.ui.landmarkIcon
import org.junit.Assert.*
import org.junit.Test

class LandmarkSpritesTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Test fun everyLandmarkHasItsOwnSprite() {
        val catalog = DemoContent.load(context).catalog.landmarks
        val sprites = catalog.map { LandmarkSprites.of(context, it) }
        sprites.forEach { assertTrue(it.width in 8..42 && it.height in 8..38); assertEquals(0, it.getPixel(0, 0)) }
        sprites.forEachIndexed { i, a -> sprites.drop(i + 1).forEach { b -> assertFalse(a.sameAs(b)) } }
    }

    @Test fun iconStatesDiffer() {
        val sprite = LandmarkSprites.of(context, DemoContent.load(context).catalog.landmarks.first())
        val open = landmarkIcon(sprite, captured = false, fogged = false)
        val captured = landmarkIcon(sprite, captured = true, fogged = false)
        val silhouette = landmarkIcon(sprite, captured = false, fogged = true)
        assertFalse(open.sameAs(captured)); assertFalse(open.sameAs(silhouette))
        assertEquals(0, open.getPixel(0, 0))
        assertFalse(sprite.isRecycled)
    }
}
