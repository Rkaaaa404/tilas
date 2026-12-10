package id.tilas.demo

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Matrix
import id.tilas.demo.card.CardEvidence
import id.tilas.demo.card.StampFace
import id.tilas.demo.card.renderCard
import id.tilas.demo.ui.observationArt
import java.io.File
import java.util.UUID

/** Local evidence files. Photos are re-encoded from pixels, so no camera EXIF (time, GPS, device) survives. */
object EvidenceFiles {
    private const val PHOTO_MAX_SIDE = 1280
    const val SURVEY_MAX_SIDE = 2048

    /** Rotates by [rotationDegrees] and scales down to [maxSide]. Recycles [raw] when a new bitmap is made. */
    fun upright(raw: Bitmap, rotationDegrees: Int, maxSide: Int = PHOTO_MAX_SIDE): Bitmap {
        val scale = minOf(1f, maxSide.toFloat() / maxOf(raw.width, raw.height))
        if (rotationDegrees == 0 && scale == 1f) return raw
        val m = Matrix().apply { postScale(scale, scale); postRotate(rotationDegrees.toFloat()) }
        return Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, m, true).also { if (it !== raw) raw.recycle() }
    }

    /** Row-major luminance 0..255 at most [maxSide] px on the long side, for [PhotoCheck]. */
    fun grayscale(bitmap: Bitmap, maxSide: Int = 640): Triple<IntArray, Int, Int> {
        val scale = minOf(1f, maxSide.toFloat() / maxOf(bitmap.width, bitmap.height))
        val w = (bitmap.width * scale).toInt().coerceAtLeast(3)
        val h = (bitmap.height * scale).toInt().coerceAtLeast(3)
        val small = Bitmap.createScaledBitmap(bitmap, w, h, true)
        val px = IntArray(w * h).also { small.getPixels(it, 0, w, 0, 0, w, h) }
        if (small !== bitmap) small.recycle()
        for (i in px.indices) { val c = px[i]; px[i] = (Color.red(c) * 299 + Color.green(c) * 587 + Color.blue(c) * 114) / 1000 }
        return Triple(px, w, h)
    }

    fun savePhoto(context: Context, bitmap: Bitmap, placeId: String): File {
        val file = File(context.filesDir, "photos/$placeId.jpg").apply { parentFile?.mkdirs() }
        file.outputStream().use { check(bitmap.compress(Bitmap.CompressFormat.JPEG, 85, it)) }
        return file
    }

    /** Full uncropped frame for the 3D archive; kept on the phone only. */
    fun saveSurveyPhoto(context: Context, bitmap: Bitmap, placeId: String): File {
        val file = File(context.filesDir, "views/$placeId/${UUID.randomUUID()}.jpg").apply { parentFile?.mkdirs() }
        file.outputStream().use { check(bitmap.compress(Bitmap.CompressFormat.JPEG, 92, it)) }
        return file
    }

    /** Reset progres: removes every saved photo, view photo, and rendered card. */
    fun clearAll(context: Context) { listOf("photos", "cards", "views").forEach { File(context.filesDir, it).deleteRecursively() } }

    /** The clean photo shown on the card in the app (EXIF-free, kept on the phone only); the archive JPEG is separate. */
    fun cardPhoto(context: Context, cardId: String) = File(context.filesDir, "cards/$cardId-photo.jpg")

    /**
     * Renders the watermarked archive card (≤50 KB JPEG, the only image ever uploaded) and keeps the observation
     * photo it was made from as the card's clean photo ([cardPhoto]).
     */
    fun renderCardImage(context: Context, e: Encounter, card: Postcard, landmark: Landmark, stamp: StampFace): String {
        val placeName = landmark.name.substringBefore(" (")
        val photo = e.photoPath?.let(::File)?.takeIf { card.evidenceKind == "photo" && it.exists() }
        val source = if (photo != null) BitmapFactory.decodeFile(photo.path) else observationArt(context, card.path, landmark)
        val bytes = try {
            renderCard(if (photo != null) CardEvidence.Photo(source) else CardEvidence.IllustratedSketch(source), placeName, card.path, card.stampVariant, stamp)
        } finally { source.recycle() }
        val out = File(context.filesDir, "cards/${card.id}.jpg").apply { parentFile?.mkdirs() }
        out.writeBytes(bytes)
        photo?.let { kept -> cardPhoto(context, card.id).let { if (!kept.renameTo(it)) { kept.copyTo(it, overwrite = true); kept.delete() } } }
        return out.path
    }
}
