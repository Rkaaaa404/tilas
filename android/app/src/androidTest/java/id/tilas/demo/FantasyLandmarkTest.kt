package id.tilas.demo

import android.graphics.BitmapFactory
import androidx.test.core.app.ApplicationProvider
import android.content.Context
import id.tilas.demo.ui.fantasyLandmarkBitmap
import org.junit.Assert.*
import org.junit.Test

class FantasyLandmarkTest {
    @Test fun categoryAndProgressRemainDistinctWithTransparentMargins() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val base = BitmapFactory.decodeResource(context.resources, R.drawable.postal_beacon)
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
}
