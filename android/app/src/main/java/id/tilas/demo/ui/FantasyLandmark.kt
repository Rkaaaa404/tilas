package id.tilas.demo.ui

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import androidx.compose.ui.graphics.toArgb
import id.tilas.demo.R

fun landmarkArtResource(sprite: String): Int = when (sprite) {
    "taman" -> R.drawable.world_garden
    "jembatan" -> R.drawable.world_bridge
    "monumen", "menara" -> R.drawable.world_tower
    "gedung", "museum", "stasiun", "pasar" -> R.drawable.world_archive
    else -> R.drawable.postal_beacon
}

/** A 2D fantasy beacon shared by map markers and catalog cards, not an AR model. */
fun fantasyLandmarkBitmap(base: Bitmap, sprite: String, captured: Boolean, selected: Boolean, fogged: Boolean): Bitmap {
    val output = Bitmap.createBitmap(128, 160, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(output)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    paint.alpha = if (fogged && !captured && !selected) 205 else 255
    canvas.drawBitmap(base, null, Rect(0, 0, 128, 160), paint)
    paint.alpha = 255
    paint.isFilterBitmap = false
    val miniature = landmarkArtResource(sprite) != R.drawable.postal_beacon
    val glyphY = if (miniature) 127 else 68
    if (miniature) {
        paint.color = PaperWhite.toArgb()
        canvas.drawCircle(64f, glyphY.toFloat(), 16f, paint)
        paint.color = Gold.toArgb(); paint.style = Paint.Style.STROKE; paint.strokeWidth = 2f
        canvas.drawCircle(64f, glyphY.toFloat(), 16f, paint)
        paint.style = Paint.Style.FILL
    }
    val glyph = gridBitmap(spriteFor(sprite))
    try {
        val limit = if (miniature) 24 else 30
        val scale = minOf(34 / glyph.width, limit / glyph.height).coerceAtLeast(1)
        val w = glyph.width * scale; val h = glyph.height * scale
        canvas.drawBitmap(glyph, null, Rect(64-w/2, glyphY-h/2, 64-w/2+w, glyphY-h/2+h), paint)
    } finally { glyph.recycle() }
    if (selected) {
        paint.style = Paint.Style.STROKE; paint.strokeWidth = 3f; paint.color = Gold.toArgb()
        canvas.drawOval(14f, 138f, 114f, 155f, paint)
        paint.style = Paint.Style.FILL
    }
    canvas.save()
    if (sprite == "jembatan") canvas.translate(0f, 48f)
    // Shape plus colour distinguish completion without hiding the landmark category.
    paint.color = if (captured) Green.toArgb() else Red.toArgb()
    canvas.drawCircle(99f, 35f, 11f, paint)
    paint.color = PaperWhite.toArgb(); paint.strokeWidth = 2.5f; paint.strokeCap = Paint.Cap.ROUND
    if (captured) {
        canvas.drawLine(94f,35f,98f,39f,paint); canvas.drawLine(98f,39f,105f,31f,paint)
    } else {
        paint.style = Paint.Style.STROKE
        canvas.drawRect(93f,31f,105f,39f,paint)
        canvas.drawLine(93f,31f,99f,35f,paint); canvas.drawLine(105f,31f,99f,35f,paint)
    }
    canvas.restore()
    return output
}
