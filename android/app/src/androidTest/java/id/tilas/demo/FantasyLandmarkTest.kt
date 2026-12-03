package id.tilas.demo

import android.graphics.BitmapFactory
import androidx.test.core.app.ApplicationProvider
import android.content.Context
import id.tilas.demo.ui.fantasyLandmarkBitmap
import id.tilas.demo.ui.landmarkArtResource
import org.junit.Assert.*
import org.junit.Test

class FantasyLandmarkTest {
    @Test fun categoryAndProgressRemainDistinctWithTransparentMargins() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val base = BitmapFactory.decodeResource(context.resources, landmarkArtResource("monumen"))
        val pending = fantasyLandmarkBitmap(base, "monumen", false, false, false)
        val captured = fantasyLandmarkBitmap(base, "monumen", true, false, false)
        val selected = fantasyLandmarkBitmap(base, "monumen", false, true, false)
        val fogged = fantasyLandmarkBitmap(base, "monumen", false, false, true)
        val garden = fantasyLandmarkBitmap(base, "taman", false, false, false)
        try {
            assertEquals(128, pending.width)
            assertEquals(160, pending.height)
            assertEquals(0, pending.getPixel(0, 0))
            assertFalse(pending.sameAs(captured))
            assertFalse(pending.sameAs(selected))
            assertFalse(pending.sameAs(fogged))
            assertFalse(pending.sameAs(garden))
            assertFalse(base.isRecycled)
        } finally {
            listOf(base, pending, captured, selected, fogged, garden).forEach { it.recycle() }
        }
    }

    @Test fun allWorldFamiliesDecodeAndHaveDistinctSilhouettes() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val categories = listOf("taman", "jembatan", "menara", "museum", "kapal")
        val images = categories.map { BitmapFactory.decodeResource(context.resources, landmarkArtResource(it)) }
        try {
            assertEquals(5, categories.map(::landmarkArtResource).distinct().size)
            images.forEach { assertEquals(128, it.width); assertEquals(160, it.height); assertEquals(0, it.getPixel(0, 0)) }
            images.forEachIndexed { i, a -> images.drop(i + 1).forEach { b -> assertFalse(a.sameAs(b)) } }
            assertEquals(R.drawable.postal_beacon, landmarkArtResource("unknown"))
        } finally { images.forEach { it.recycle() } }
    }
}
