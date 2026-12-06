package id.tilas.demo.card

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import id.tilas.demo.GameRules
import kotlin.math.floor
import kotlin.math.round

/** What the Tera Cap shows besides its tier: the landmark's pixel sprite, its album number and the capture date. */
class StampFace(val sprite: Bitmap?, val number: String, val date: String)

/** Postmark date, e.g. "06·12·26". */
fun stampDate(ms: Long): String = java.text.SimpleDateFormat("dd·MM·yy", java.util.Locale.ROOT).format(java.util.Date(ms))

/** Ink, field and foil-frame stops per tier (Perunggu, Perak, Emas), as in the FigCraft "04 Cap Pos" mockup. */
private class StampTier(val ink: Int, val light: Int, val frame: IntArray, val stars: Int)
private val TIERS = listOf(
    StampTier(0xFF8A5A2E.toInt(), 0xFFE9D2B4.toInt(), intArrayOf(0xFF9C6B3E.toInt(), 0xFFC4935F.toInt(), 0xFF9C6B3E.toInt()), 1),
    StampTier(0xFF56646F.toInt(), 0xFFE4E9ED.toInt(), intArrayOf(0xFFA9B4BE.toInt(), 0xFFF5F8FA.toInt(), 0xFF8E9BA6.toInt()), 2),
    StampTier(0xFF94621A.toInt(), 0xFFF6E3B4.toInt(), intArrayOf(0xFFC8963E.toInt(), 0xFFFFF1C2.toInt(), 0xFFB07F2A.toInt()), 3),
)
private const val INK = 0xFF20333D.toInt()
private const val RED = 0xFFA23A35.toInt()
private const val VELLUM = 0xFFDCE3DD.toInt()

/** Design units: the stamp paper is 180×216 at (0, 10); the postmark pokes out above and to the right. */
const val STAMP_W = 200f
const val STAMP_H = 230f

/**
 * The Tera Cap: a perforated stamp with the landmark sprite under a tier foil frame, its album number, tier stars
 * and a dated postmark on the corner. Shared by the Compose stamp and the exported archive card. [bounds] should
 * have the [STAMP_W]:[STAMP_H] ratio; the sprite is scaled by whole device pixels so the pixel art stays sharp.
 */
fun drawPostalStamp(canvas: Canvas, bounds: RectF, variant: String, face: StampFace) {
    val tier = TIERS[GameRules.VARIANTS.indexOf(variant).coerceAtLeast(0)]
    val s = minOf(bounds.width() / STAMP_W, bounds.height() / STAMP_H)
    val save = canvas.save()
    canvas.translate(bounds.left, bounds.top + 10f * s)
    canvas.scale(s, s)
    val p = Paint(Paint.ANTI_ALIAS_FLAG)

    perforated(canvas, 2f, 3f, Color.argb(46, 32, 51, 61))
    perforated(canvas, 0f, 0f, Color.WHITE)
    p.shader = LinearGradient(12f, 12f, 168f, 204f, tier.frame, null, Shader.TileMode.CLAMP)
    canvas.drawRect(12f, 12f, 168f, 204f, p)
    p.shader = LinearGradient(0f, 18f, 0f, 198f, VELLUM, tier.light, Shader.TileMode.CLAMP)
    canvas.drawRect(18f, 18f, 162f, 198f, p)
    p.shader = null
    p.color = tier.light; canvas.drawRect(18f, 154f, 162f, 198f, p)
    p.color = tier.ink; p.strokeWidth = 1.5f; canvas.drawLine(18f, 154f, 162f, 154f, p)

    face.sprite?.let { sprite ->
        val (l, t, r, b) = stampSpriteBox(sprite.width, sprite.height, s).toList()
        canvas.drawBitmap(sprite, null, RectF(l, t, r, b), Paint().apply { isFilterBitmap = false })
    }

    val serif = Typeface.create(Typeface.SERIF, Typeface.BOLD)
    p.typeface = serif; p.color = tier.ink; p.textSize = 15f; p.letterSpacing = .13f
    canvas.drawText("SURABAYA", 27f, 39f, p)
    p.color = RED; p.textSize = 18f; p.letterSpacing = 0f
    canvas.drawText(face.number, 28f, 182f, p)
    p.color = tier.ink
    for (i in 0 until tier.stars) canvas.drawPath(star(150f - i * 13f, 176f, 7f), p)

    postmark(canvas, 168f, 20f, 28f, face.date, serif)
    canvas.restoreToCount(save)
}

/**
 * Where a [spriteW]×[spriteH] sprite sits in stamp units (left, top, right, bottom) at [pxPerUnit] device pixels per
 * unit: in the 128×116 field above the number band, centred on a whole pixel, standing on the ground line (y 154).
 * It is scaled by the largest whole number of device pixels that fits; a stamp too small for 1× (the 48 px archive
 * stamp) shrinks it to fit instead.
 */
fun stampSpriteBox(spriteW: Int, spriteH: Int, pxPerUnit: Float): FloatArray {
    val fit = minOf(128f * pxPerUnit / spriteW, 116f * pxPerUnit / spriteH)
    val k = if (fit >= 1f) floor(fit) else fit
    val w = spriteW * k / pxPerUnit; val h = spriteH * k / pxPerUnit
    val left = round((90f - w / 2) * pxPerUnit) / pxPerUnit
    return floatArrayOf(left, 154f - h, left + w, 154f)
}

/** Stamp paper with perforation holes punched out of its edges. */
private fun perforated(canvas: Canvas, dx: Float, dy: Float, color: Int) {
    val layer = canvas.saveLayer(dx - 8f, dy - 8f, dx + 188f, dy + 224f, null)
    val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }
    canvas.drawRect(dx, dy, dx + 180f, dy + 216f, p)
    p.xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR)
    for (i in 0..10) { val x = dx + i * 18f; canvas.drawCircle(x, dy, 6f, p); canvas.drawCircle(x, dy + 216f, 6f, p) }
    for (j in 0..12) { val y = dy + j * 18f; canvas.drawCircle(dx, y, 6f, p); canvas.drawCircle(dx + 180f, y, 6f, p) }
    canvas.restoreToCount(layer)
}

private fun star(cx: Float, cy: Float, r: Float) = Path().apply {
    for (k in 0 until 10) {
        val a = -Math.PI / 2 + k * Math.PI / 5
        val rr = if (k % 2 == 0) r else r * .45f
        val x = cx + (rr * kotlin.math.cos(a)).toFloat(); val y = cy + (rr * kotlin.math.sin(a)).toFloat()
        if (k == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

/** The round TILAS date cancel, half-transparent ink like a real postmark. */
private fun postmark(canvas: Canvas, cx: Float, cy: Float, r: Float, date: String, serif: Typeface) {
    val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = INK; alpha = 128; style = Paint.Style.STROKE }
    p.strokeWidth = 2.6f; canvas.drawCircle(cx, cy, r, p)
    p.strokeWidth = 1.2f; canvas.drawCircle(cx, cy, r - 6f, p)
    canvas.drawLine(cx - r * .62f, cy - r * .22f, cx + r * .62f, cy - r * .22f, p)
    canvas.drawLine(cx - r * .62f, cy + r * .26f, cx + r * .62f, cy + r * .26f, p)
    p.style = Paint.Style.FILL; p.textAlign = Paint.Align.CENTER
    p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD); p.textSize = r * .24f; p.letterSpacing = .1f
    canvas.drawText("TILAS", cx, cy - r * .42f, p)
    p.textSize = r * .2f; canvas.drawText("SBY", cx, cy + r * .55f, p)
    p.typeface = serif; p.textSize = r * .3f; p.letterSpacing = 0f
    canvas.drawText(date, cx, cy + r * .12f, p)
}
