package id.tilas.demo

import id.tilas.demo.card.stampSpriteBox
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import javax.imageio.ImageIO
import kotlin.math.abs

class StampSpriteTest {
    private val sprites = generateSequence(File("").absoluteFile) { it.parentFile }
        .first { File(it, "content/places").isDirectory }.resolve("content/sprites/landmarks").listFiles { f -> f.extension == "png" }!!

    /** The stamp field above the number band, in stamp units. */
    private fun assertInField(name: String, b: FloatArray) {
        val (l, t, r, bottom) = b.toList()
        assertTrue("$name sticks out: ${b.toList()}", l >= 18f && r <= 162f && t >= 18f && bottom <= 154f)
        assertEquals("$name is not on the ground line", 154f, bottom, 1e-3f)
        assertEquals("$name is not centred", 90f, (l + r) / 2, 1f)
    }

    @Test fun everyLandmarkSpriteFitsOnPhoneStampsAtWholePixels() {
        assertEquals(44, sprites.size)
        // 56dp and 96dp stamps on a 2.75x phone, 78dp on a 3x phone.
        for (px in listOf(56 * 2.75f, 96 * 2.75f, 78 * 3f)) for (f in sprites) {
            val img = ImageIO.read(f)
            val s = px / 200f
            val b = stampSpriteBox(img.width, img.height, s)
            assertInField(f.name, b)
            val k = (b[2] - b[0]) * s / img.width
            assertEquals("${f.name} is not scaled by whole pixels at ${px}px", Math.round(k).toFloat(), k, 1e-3f)
        }
    }

    @Test fun theTinyArchiveStampShrinksSpritesToFit() {
        for (f in sprites) {
            val img = ImageIO.read(f)
            assertInField(f.name, stampSpriteBox(img.width, img.height, 48f / 200f))
        }
    }

    @Test fun wideAndTallExtremesUseTheirBestWholeScale() {
        val s = 56 * 2.75f / 200f // 128x116 units = 98.6x89.3 px
        val tall = stampSpriteBox(25, 36, s); val wide = stampSpriteBox(64, 21, s)
        assertTrue(abs((tall[3] - tall[1]) * s - 72f) < 1e-3f) // 2x of 36
        assertTrue(abs((wide[2] - wide[0]) * s - 64f) < 1e-3f) // 1x of 64
    }
}
