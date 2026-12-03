package id.tilas.demo

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import id.tilas.demo.ui.KeeperPortrait
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class KeeperPortraitTest {
    @get:Rule val ui = createComposeRule()

    @Test fun illustratedKeeperDecodesAndFitsThePortrait() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val bitmap = BitmapFactory.decodeResource(context.resources, R.drawable.keeper_halimun)
        try {
            assertEquals(512, bitmap.width)
            assertEquals(768, bitmap.height)
            assertTrue(bitmap.hasAlpha())
            assertEquals(0, bitmap.getPixel(0, 0))
        } finally { bitmap.recycle() }
        ui.setContent { KeeperPortrait(Modifier.size(230.dp), "Penjaga Halimun") }
        ui.onNodeWithContentDescription("Penjaga Halimun").assertIsDisplayed()
    }
}
