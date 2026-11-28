package id.tilas.demo.card

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import java.io.ByteArrayOutputStream

sealed interface CardEvidence {
    data object Sketch : CardEvidence
    /** Caller owns the source bitmap and must remove its temporary photo after use. */
    data class Photo(val bitmap: Bitmap) : CardEvidence
}

/** B-owned S3. Call after a successful roll. Returns a new opaque JPEG, never source EXIF. */
fun renderCard(evidence: CardEvidence, placeName: String, path: String, stampVariant: String): ByteArray {
    require(path in setOf("aksara", "pilar", "arus", "tepian"))
    require(stampVariant in setOf("Terbalik + panah", "Rapi", "Sayap"))
    require(placeName.isNotBlank())
    val bitmap = Bitmap.createBitmap(320, 200, Bitmap.Config.ARGB_8888)
    try {
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        canvas.drawColor(Color.rgb(244, 232, 206))
        val target = Rect(10, 10, 310, 139)
        if (evidence is CardEvidence.Photo) {
            val source = evidence.bitmap
            require(!source.isRecycled && source.width > 0 && source.height > 0)
            val scale = maxOf(300f / source.width, 129f / source.height)
            val width = (300 / scale).toInt().coerceAtLeast(1)
            val height = (129 / scale).toInt().coerceAtLeast(1)
            val left = (source.width - width) / 2
            val top = (source.height - height) / 2
            paint.isFilterBitmap = true
            canvas.drawBitmap(source, Rect(left, top, left + width, top + height), target, paint)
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
        paint.color = Color.rgb(32, 51, 61)
        paint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        paint.textSize = 17f
        val count = paint.breakText(placeName, true, 290f, null)
        canvas.drawText(placeName.take(count), 12f, 159f, paint)
        paint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        paint.textSize = 10f
        paint.color = Color.rgb(162, 58, 53)
        canvas.drawText("${path.uppercase()} / $stampVariant", 12f, 176f, paint)
        paint.color = Color.rgb(32, 51, 61)
        paint.textSize = 9f
        canvas.drawText("TILAS · KANTOR POS HALIMUN", 12f, 191f, paint)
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
