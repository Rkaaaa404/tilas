package id.tilas.demo.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import androidx.compose.foundation.Canvas as ComposeCanvas
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import id.tilas.demo.Landmark

/**
 * Per-landmark pixel sprites from content/sprites/landmarks/<id>.png (drawn by scripts/draw_landmark_sprites.py),
 * falling back to the category grid. Decoded once per process; the bitmaps are small (≤ 42×38; the InfinITS sign is 64 wide) and never recycled.
 */
object LandmarkSprites {
    private val cache = HashMap<String, Bitmap>()

    fun of(context: Context, l: Landmark): Bitmap = synchronized(cache) {
        cache.getOrPut(l.id) {
            runCatching {
                context.assets.open("sprites/landmarks/${l.id}.png").use {
                    BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inPreferredConfig = Bitmap.Config.ARGB_8888 })
                }
            }.getOrNull() ?: gridBitmap(spriteFor(l.sprite))
        }
    }

    /** Not yet captured under Halimun: stone fill with the ink outline kept, like an empty Pokédex slot. */
    fun silhouette(src: Bitmap): Bitmap {
        val out = src.copy(Bitmap.Config.ARGB_8888, true)
        val ink = Ink.toArgb(); val stone = Stone.toArgb()
        for (y in 0 until out.height) for (x in 0 until out.width) {
            val p = out.getPixel(x, y)
            if (p ushr 24 != 0 && p != ink) out.setPixel(x, y, stone)
        }
        return out
    }
}

/**
 * Finished map/standee icons ([landmarkIcon] at scale 3), built once per look and shared by the map pins and every
 * [PixelStandee]. Never recycled: MapLibre copies the pixels and Compose may still be drawing them.
 */
object LandmarkIcons {
    private val cache = HashMap<String, Bitmap>()
    fun of(context: Context, l: Landmark, captured: Boolean, fogged: Boolean): Bitmap {
        val dark = fogged && !captured
        return synchronized(cache) {
            cache.getOrPut("${l.id}-$captured-$dark") { landmarkIcon(LandmarkSprites.of(context, l), captured, dark, scale = 3) }
        }
    }
}

/** Silhouette fill for landmarks not yet captured. */
val Stone = Color(0xFF8E8676)

/**
 * A landmark standing on a paper shadow with a progress badge: green check when captured, red envelope otherwise.
 * Uncaptured landmarks in a fogged kecamatan show as a silhouette. Scaled by whole pixels with no filtering.
 */
fun landmarkIcon(sprite: Bitmap, captured: Boolean, fogged: Boolean, scale: Int = 2): Bitmap {
    val art = if (fogged && !captured) LandmarkSprites.silhouette(sprite) else sprite
    val w = art.width * scale; val h = art.height * scale
    val pad = 6 * scale
    val out = Bitmap.createBitmap(w + pad * 2, h + pad * 2, Bitmap.Config.ARGB_8888)
    val c = Canvas(out)
    val paint = Paint().apply { isAntiAlias = false; isFilterBitmap = false }
    val base = h + pad * 1.4f
    paint.color = Ink.copy(alpha = .28f).toArgb()
    c.drawOval(pad * .4f, base - 2f * scale, out.width - pad * .4f, base + 4f * scale, paint)
    // drawBitmap multiplies by the paint's alpha: reset it, or the sprite inherits the 28% shadow and looks washed out.
    paint.color = android.graphics.Color.BLACK
    c.drawBitmap(art, null, Rect(pad, (base - h).toInt(), pad + w, base.toInt()), paint)
    if (art !== sprite) art.recycle()
    val r = 5f * scale; val cx = out.width - r - 1; val cy = r + 1
    paint.isAntiAlias = true
    paint.color = (if (captured) Green else Red).toArgb(); c.drawCircle(cx, cy, r, paint)
    paint.style = Paint.Style.STROKE; paint.strokeWidth = scale.toFloat()
    paint.color = Ink.toArgb(); c.drawCircle(cx, cy, r, paint)
    paint.color = PaperWhite.toArgb(); paint.strokeWidth = 1.2f * scale; paint.strokeCap = Paint.Cap.ROUND
    if (captured) {
        c.drawLine(cx - r * .45f, cy, cx - r * .1f, cy + r * .35f, paint); c.drawLine(cx - r * .1f, cy + r * .35f, cx + r * .5f, cy - r * .35f, paint)
    } else {
        c.drawRect(cx - r * .5f, cy - r * .35f, cx + r * .5f, cy + r * .35f, paint)
        c.drawLine(cx - r * .5f, cy - r * .35f, cx, cy + r * .05f, paint); c.drawLine(cx + r * .5f, cy - r * .35f, cx, cy + r * .05f, paint)
    }
    return out
}

/** The landmark's own sprite, bottom-centred at the largest whole-pixel scale that fits; [mono] tints it flat. */
@Composable fun LandmarkArt(l: Landmark, modifier: Modifier, mono: Color? = null, description: String? = null) {
    val context = LocalContext.current
    val image = remember(l.id) { LandmarkSprites.of(context, l).asImageBitmap() }
    ComposeCanvas(modifier.then(if (description != null) Modifier.semantics { contentDescription = description } else Modifier)) {
        val cell = minOf(size.width / image.width, size.height / image.height).toInt().coerceAtLeast(1)
        val w = image.width * cell; val h = image.height * cell
        drawImage(image, dstOffset = IntOffset(((size.width - w) / 2).toInt(), (size.height - h).toInt()), dstSize = IntSize(w, h),
            filterQuality = FilterQuality.None, colorFilter = mono?.let { ColorFilter.tint(it, BlendMode.SrcIn) })
    }
}

/** Card and list standee: the same icon as the map pin. [dark] = draw it as a silhouette unless [captured]. */
@Composable fun PixelStandee(l: Landmark, captured: Boolean, modifier: Modifier = Modifier, tilt: Float = 0f, dark: Boolean = false) {
    val context = LocalContext.current
    val image = remember(l.id, captured, dark) { LandmarkIcons.of(context, l, captured, dark).asImageBitmap() }
    Image(image, contentDescription = null, modifier = modifier.rotate(tilt), filterQuality = FilterQuality.None)
}
