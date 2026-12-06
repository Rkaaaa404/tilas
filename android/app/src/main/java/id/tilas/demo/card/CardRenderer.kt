package id.tilas.demo.card

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import id.tilas.demo.GameRules
import java.io.ByteArrayOutputStream

sealed interface CardEvidence {
    data object Sketch : CardEvidence
    data class IllustratedSketch(val bitmap: Bitmap) : CardEvidence
    /** Caller owns the source bitmap and must remove its temporary photo after use. */
    data class Photo(val bitmap: Bitmap) : CardEvidence
}

/** B-owned S3. Call after a successful roll. Returns a new opaque JPEG, never source EXIF. */
fun renderCard(evidence: CardEvidence, placeName: String, path: String, stampVariant: String, stamp: StampFace = StampFace(null, "", "")): ByteArray {
    require(path in GameRules.PATHS)
    require(stampVariant in GameRules.VARIANTS)
    require(placeName.isNotBlank())
    val bitmap = Bitmap.createBitmap(320, 200, Bitmap.Config.ARGB_8888)
    try {
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        canvas.drawColor(Color.rgb(244, 232, 206))
        val target = Rect(10, 10, 310, 139)
        if (evidence is CardEvidence.Photo || evidence is CardEvidence.IllustratedSketch) {
            val source = if (evidence is CardEvidence.Photo) evidence.bitmap else (evidence as CardEvidence.IllustratedSketch).bitmap
            require(!source.isRecycled && source.width > 0 && source.height > 0)
            if (evidence is CardEvidence.IllustratedSketch) {
                // Keep the complete focal object: a center crop cut off the monument tip.
                val scale = minOf(300f / source.width, 129f / source.height)
                val width = (source.width * scale).toInt()
                val height = (source.height * scale).toInt()
                val left = 10 + (300 - width) / 2
                val top = 10 + (129 - height) / 2
                paint.isFilterBitmap = false
                canvas.drawBitmap(source, null, Rect(left, top, left + width, top + height), paint)
            } else {
                val scale = maxOf(300f / source.width, 129f / source.height)
                val width = (300 / scale).toInt().coerceAtLeast(1)
                val height = (129 / scale).toInt().coerceAtLeast(1)
                val left = (source.width - width) / 2
                val top = (source.height - height) / 2
                paint.isFilterBitmap = true
                canvas.drawBitmap(source, Rect(left, top, left + width, top + height), target, paint)
            }
        } else {
            paint.color = Color.rgb(73, 118, 107)
            canvas.drawRect(target, paint)
            paint.color = Color.rgb(244, 232, 206)
            if (path == "aksara") {
                canvas.drawRect(86f, 32f, 234f, 93f, paint)
                canvas.drawRect(102f, 93f, 109f, 129f, paint)
                canvas.drawRect(211f, 93f, 218f, 129f, paint)
                paint.color = Color.rgb(32, 51, 61)
                paint.textSize = 17f
                canvas.drawText("SURABAYA", 111f, 68f, paint)
            } else if (path == "pilar") {
                canvas.drawRect(153f, 24f, 167f, 113f, paint)
                canvas.drawRect(127f, 113f, 193f, 125f, paint)
            } else {
                paint.strokeWidth = 4f
                for (i in 0..3) canvas.drawLine(35f, 42f + i * 20, 285f, 60f + i * 20, paint)
            }
        }
        if (evidence is CardEvidence.IllustratedSketch && path == "aksara") {
            paint.color=Color.rgb(32,51,61); paint.textSize=16f
            paint.typeface=Typeface.create(Typeface.SERIF,Typeface.BOLD)
            paint.textAlign=Paint.Align.CENTER
            canvas.drawText("SURABAYA",160f,77f,paint)
            paint.textAlign=Paint.Align.LEFT
        }
        // One shared frame and stamp family for the UI preview and uploaded JPEG.
        for(i in 0..21) {
            paint.color=if(i%2==0) Color.rgb(162,58,53) else Color.rgb(73,118,107)
            canvas.drawRect(10f+i*14,4f,18f+i*14,7f,paint)
        }
        paint.color = Color.rgb(32, 51, 61)
        paint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        paint.textSize = 16f
        val count = paint.breakText(placeName, true, 225f, null)
        canvas.drawText(placeName.take(count), 12f, 158f, paint)
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        paint.textSize = 9f
        canvas.drawText("${path.uppercase()} / ${GameRules.tier(stampVariant)}", 12f, 174f, paint)
        paint.textSize = 8f
        canvas.drawText("TILAS · KANTOR POS HALIMUN", 12f, 190f, paint)
        drawPostalStamp(canvas, android.graphics.RectF(254f, 141f, 302f, 196f), stampVariant, stamp)
        for (quality in listOf(90, 75, 60, 40)) {
            val bytes = ByteArrayOutputStream().use { stream ->
                check(bitmap.compress(Bitmap.CompressFormat.JPEG, quality, stream))
                stream.toByteArray()
            }
            if (bytes.size <= 50 * 1024) return bytes
        }
        error("Kartu melampaui 50 KB")
    } finally {
        bitmap.recycle()
    }
}
