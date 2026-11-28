package id.tilas.demo

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import id.tilas.demo.card.CardEvidence
import id.tilas.demo.card.renderCard
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CardRendererTest {
    @Test fun sketchAndPhotoProduceSmallOpaqueJpeg() {
        val photo = Bitmap.createBitmap(800, 600, Bitmap.Config.ARGB_8888)
        val random = java.util.Random(7)
        val pixels = IntArray(800 * 600) { random.nextInt() or (0xff shl 24) }
        photo.setPixels(pixels, 0, 800, 0, 0, 800, 600)
        for (evidence in listOf(CardEvidence.Sketch, CardEvidence.Photo(photo))) {
            val bytes = renderCard(evidence, "Surabaya Demo", "aksara", "Sayap")
            assertTrue(bytes.size <= 50 * 1024)
            assertEquals(0xff, bytes[0].toInt() and 0xff)
            val decoded = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            assertNotNull(decoded)
            assertEquals(320, decoded.width)
            assertEquals(200, decoded.height)
            assertFalse(decoded.hasAlpha())
            assertFalse(bytes.toString(Charsets.ISO_8859_1).contains("Exif\u0000\u0000"))
            decoded.recycle()
        }
        assertFalse(photo.isRecycled)
        photo.recycle()
    }
}
