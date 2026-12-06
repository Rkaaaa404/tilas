package id.tilas.demo.ui

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import id.tilas.demo.GameRules
import kotlin.math.sin

/** Tier index: 0 Perunggu, 1 Perak, 2 Emas. */
fun cardTier(stampVariant: String) = GameRules.VARIANTS.indexOf(stampVariant).coerceAtLeast(0)

/** Frame colour per tier, shared by the card face and the Album. */
fun tierFrame(tier: Int) = when (tier) { 2 -> Gold; 1 -> Color(0xFF9AA6B0); else -> Color(0xFF9C6B3E) }

private val RAINBOW = listOf(Color(0xFFFF7AB6), Color(0xFFFFD36E), Color(0xFF9DFFB0), Color(0xFF7AD7FF), Color(0xFFB48CFF), Color(0xFFFF7AB6))
private val SILVER = listOf(Color(0xFFC3CCD4), Color(0xFFF5F8FA), Color(0xFFA9B4BE), Color(0xFFEEF2F5), Color(0xFFC3CCD4))
// Fixed glitter positions so the sparkle pattern stays put while the light moves over it.
private val GLITTER = List(70) { i -> Offset(((i * 37) % 97) / 97f, ((i * 61) % 89) / 89f) }

/**
 * The tier finish, printed on the card paper *under* the content (drawBehind), so the photo and text on top keep
 * their own colours: Perunggu stays matte, Perak is brushed silver, Emas is rainbow foil with glitter. Light comes
 * from [rx]/[ry] in degrees.
 */
fun Modifier.cardFoil(tier: Int, rx: Float, ry: Float): Modifier {
    if (tier <= 0) return this
    return drawBehind {
        val lx = .5f + .5f * sin(Math.toRadians(ry.toDouble())).toFloat()
        val ly = .5f - .5f * sin(Math.toRadians(rx.toDouble())).toFloat()
        val shift = (lx - ly) * size.width * 1.4f
        val from = Offset(shift - size.width * .6f, 0f)
        val to = Offset(shift + size.width * .6f, size.height)
        if (tier == 1) drawRect(Brush.linearGradient(SILVER, from, to, TileMode.Mirror))
        if (tier >= 2) {
            drawRect(Brush.linearGradient(RAINBOW, from, to, TileMode.Mirror), alpha = .55f)
            val dot = size.minDimension / 70f
            GLITTER.forEachIndexed { i, g ->
                val twinkle = sin(i * 12.9f + (lx + ly) * 14f)
                if (twinkle > .4f) drawRect(Color.White, Offset(g.x * size.width, g.y * size.height), Size(dot, dot), alpha = ((twinkle - .4f) * 1.7f).coerceAtMost(1f))
            }
        }
        drawRect(Brush.radialGradient(listOf(Color.White.copy(alpha = .7f), Color.Transparent),
            Offset(size.width * lx, size.height * ly), size.maxDimension * .45f))
    }
}
