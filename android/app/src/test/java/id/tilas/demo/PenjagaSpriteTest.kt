package id.tilas.demo

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import javax.imageio.ImageIO

/** The Penjaga sheet must carry every animation KeeperPortrait asks for, with frames inside the sheet. */
class PenjagaSpriteTest {
    private val sprites = generateSequence(File("").absoluteFile) { it.parentFile }
        .first { File(it, "content/places").isDirectory }.resolve("content/sprites")

    @Test fun everyMoodAndItsTalkingLoopPointsAtRealFrames() {
        val manifest = JSONObject(sprites.resolve("penjaga.json").readText())
        val sheet = ImageIO.read(sprites.resolve("penjaga.png"))
        val fw = manifest.getInt("frameWidth"); val fh = manifest.getInt("frameHeight")
        assertEquals(fh, sheet.height)
        val frames = sheet.width / fw
        val animations = manifest.getJSONObject("animations")
        for (mood in listOf("idle", "hopeful", "sad")) for (name in listOf(mood, "$mood-talk")) {
            val list = animations.getJSONObject(name).getJSONArray("frames")
            assertTrue("$name has no frames", list.length() > 0)
            for (i in 0 until list.length()) assertTrue("$name frame ${list.getInt(i)} outside the sheet", list.getInt(i) in 0 until frames)
        }
    }

    @Test fun envelopeSheetHoldsThreeSquareFrames() {
        val env = ImageIO.read(sprites.resolve("envelope.png"))
        assertEquals(30, env.height)
        assertEquals(90, env.width)
    }
}
