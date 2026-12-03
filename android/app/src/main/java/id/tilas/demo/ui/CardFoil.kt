package id.tilas.demo.ui

import android.os.Build
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import id.tilas.demo.GameRules
import kotlin.math.sin

/** Tier index: 0 Perunggu, 1 Perak, 2 Emas. */
fun cardTier(stampVariant: String) = GameRules.VARIANTS.indexOf(stampVariant).coerceAtLeast(0)

/** Frame colour per tier, shared by the card face and the Album. */
fun tierFrame(tier: Int) = when (tier) { 2 -> Gold; 1 -> Color(0xFF9AA6B0); else -> Color(0xFF9C6B3E) }

private val RAINBOW = listOf(Color(0xFFFF7AB6), Color(0xFFFFD36E), Color(0xFF9DFFB0), Color(0xFF7AD7FF), Color(0xFFB48CFF), Color(0xFFFF7AB6))
// Fixed glitter positions so the sparkle pattern stays put while the light moves over it.
private val GLITTER = List(70) { i -> Offset(((i * 37) % 97) / 97f, ((i * 61) % 89) / 89f) }

/**
 * The tier finish, drawn over the card's own pixels: Perunggu stays matte, Perak gets a glare that follows the tilt,
 * Emas adds sliding rainbow foil and glitter. Light comes from [rx]/[ry] in degrees. Brush-only, so it runs on API 26;
 * the colour-dodge blend needs API 29 and falls back to overlay below that.
 */
fun Modifier.cardFoil(tier: Int, rx: Float, ry: Float): Modifier {
    if (tier <= 0) return this
    return graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }.drawWithContent {
        drawContent()
        val lx = .5f + .5f * sin(Math.toRadians(ry.toDouble())).toFloat()
        val ly = .5f - .5f * sin(Math.toRadians(rx.toDouble())).toFloat()
        if (tier >= 2) {
            val shift = (lx - ly) * size.width * 1.4f
            drawRect(Brush.linearGradient(RAINBOW, Offset(shift - size.width * .6f, 0f), Offset(shift + size.width * .6f, size.height), TileMode.Mirror),
                alpha = .42f, blendMode = if (Build.VERSION.SDK_INT >= 29) BlendMode.ColorDodge else BlendMode.Overlay)
            val dot = size.minDimension / 90f
            GLITTER.forEachIndexed { i, g ->
                val twinkle = sin(i * 12.9f + (lx + ly) * 14f)
                if (twinkle > .55f) drawRect(Color.White, Offset(g.x * size.width, g.y * size.height), Size(dot, dot), alpha = (twinkle - .55f) * 2f)
            }
        }
        drawRect(Brush.radialGradient(listOf(Color.White.copy(alpha = if (tier >= 2) .5f else .55f), Color.Transparent),
            Offset(size.width * lx, size.height * ly), size.maxDimension * .55f))
    }
}
