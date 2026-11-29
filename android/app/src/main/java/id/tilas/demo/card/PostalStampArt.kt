package id.tilas.demo.card

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF

/** Shared stamp artwork for the Compose preview and exported postcard. */
fun drawPostalStamp(canvas: Canvas, bounds: RectF, path: String, variant: String) {
    val save = canvas.save()
    canvas.translate(bounds.left, bounds.top)
    canvas.scale(bounds.width() / 64f, bounds.height() / 64f)
    val ink = Color.rgb(32, 51, 61)
    val accent = when (variant) { "Sayap" -> Color.rgb(151, 101, 31); "Rapi" -> Color.rgb(73, 118, 107); else -> Color.rgb(162, 58, 53) }
    val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(244, 232, 206) }
    canvas.drawRect(5f, 3f, 59f, 61f, p)
    p.color = accent; p.style = Paint.Style.STROKE; p.strokeWidth = 2f
    canvas.drawRect(7f, 5f, 57f, 59f, p)
    p.strokeWidth = 1f
    canvas.drawRect(11f, 9f, 53f, 55f, p)
    for (i in 0..6) {
        val y = 8f + i * 8
        canvas.drawLine(3f,y,7f,y,p); canvas.drawLine(57f,y,61f,y,p)
    }
    val motif = canvas.save()
    if (variant == "Terbalik + panah") canvas.rotate(180f,32f,32f)
    p.color = ink; p.strokeWidth = 3f; p.style = Paint.Style.STROKE
    when(path.lowercase()) {
        "aksara" -> { canvas.drawRect(20f,20f,44f,42f,p); for(i in 0..2) canvas.drawLine(24f,25f+i*6,40f,25f+i*6,p) }
        "pilar" -> { val shape=Path().apply { moveTo(28f,18f); lineTo(36f,18f); lineTo(40f,43f); lineTo(24f,43f); close() }; canvas.drawPath(shape,p); canvas.drawLine(20f,47f,44f,47f,p) }
        "arus" -> { for(i in 0..2) { val wave=Path().apply { moveTo(18f,23f+i*9); cubicTo(28f,14f+i*9,36f,32f+i*9,46f,23f+i*9) }; canvas.drawPath(wave,p) } }
        "tepian" -> { canvas.drawLine(18f,43f,46f,19f,p); canvas.drawLine(24f,47f,49f,26f,p); canvas.drawLine(18f,20f,18f,32f,p) }
    }
    canvas.restoreToCount(motif)
    p.color=accent; p.strokeWidth=2f
    if (variant == "Sayap") {
        for(i in 0..2) { canvas.drawLine(8f,29f+i*5,0f,23f+i*4,p); canvas.drawLine(56f,29f+i*5,64f,23f+i*4,p) }
    } else if (variant == "Terbalik + panah") {
        canvas.drawLine(49f,48f,49f,36f,p); canvas.drawLine(49f,36f,45f,40f,p); canvas.drawLine(49f,36f,53f,40f,p)
    }
    canvas.restoreToCount(save)
}
