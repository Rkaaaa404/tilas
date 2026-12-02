package id.tilas.demo.ui

import android.graphics.Bitmap
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.tilas.demo.LandmarkCategory
import id.tilas.demo.R
import android.graphics.Canvas as AndroidCanvas

// Palette from the FigCraft paper-diorama frames.
val Cream = Color(0xFFF4E8CE)
val Ink = Color(0xFF20333D)
val Red = Color(0xFFA23A35)
val Green = Color(0xFF416A5E)
val Gold = Color(0xFFC8963E)
val PaperWhite = Color(0xFFFBF6EA)
val AirBlue = Color(0xFF3E6A8A)
val Vellum = Color(0xFFDCE3DD)
val FogInk = Color(0xFF3A4B55)
/** Empty track behind progress bars. */
val Track = Color(0xFFE6DCC6)
val Fraunces = FontFamily(Font(R.font.fraunces))

/** Hard pixel shadow, the "cut paper" offset used across the frames. */
fun Modifier.paperShadow(shape: Shape, elevation: Dp = 3.dp) = this.shadow(elevation, shape, ambientColor = Ink, spotColor = Ink)

@Composable fun PaperCard(modifier: Modifier = Modifier, color: Color = PaperWhite, shape: Shape = RoundedCornerShape(12.dp), content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.paperShadow(shape).background(color, shape).border(1.2.dp, Ink.copy(alpha = .35f), shape), content = content)
}

@Composable fun PaperChip(text: String, modifier: Modifier = Modifier, color: Color = PaperWhite, textColor: Color = Ink) {
    Text(text, modifier.background(color, RoundedCornerShape(50)).border(1.dp, Ink.copy(alpha = .5f), RoundedCornerShape(50))
        .padding(horizontal = 12.dp, vertical = 6.dp), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = textColor,
        maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
}

@Composable fun PillTab(text: String, active: Boolean, onClick: () -> Unit) {
    Text(text, Modifier.paperShadow(RoundedCornerShape(50), 2.dp).background(if (active) Ink else PaperWhite, RoundedCornerShape(50))
        .border(1.5.dp, Ink, RoundedCornerShape(50)).clickable(role = Role.Tab, onClick = onClick)
        .padding(horizontal = 16.dp, vertical = 12.dp), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (active) Cream else Ink)
}

@Composable fun RoundPaperButton(label: String, modifier: Modifier = Modifier, size: Dp = 52.dp, color: Color = PaperWhite, onClick: () -> Unit, icon: @Composable () -> Unit) {
    Box(modifier.size(size).paperShadow(CircleShape, 3.dp).background(color, CircleShape).border(1.5.dp, Ink, CircleShape)
        .clickable(role = Role.Button, onClick = onClick).semantics { contentDescription = label }, contentAlignment = Alignment.Center) { icon() }
}

/** Red/blue airmail stripes along an edge. */
@Composable fun AirmailStripe(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val step = 14.dp.toPx()
        var x = -size.height
        var i = 0
        while (x < size.width) {
            val path = androidx.compose.ui.graphics.Path().apply {
                moveTo(x, size.height); lineTo(x + size.height, 0f); lineTo(x + size.height + step * .55f, 0f); lineTo(x + step * .55f, size.height); close()
            }
            drawPath(path, if (i % 2 == 0) Red else AirBlue)
            x += step; i++
        }
    }
}

/** Halftone dot field. */
fun DrawScope.halftone(color: Color, gap: Float = 12f, r: Float = 1.3f) {
    var y = gap / 2
    while (y < size.height) { var x = gap / 2; while (x < size.width) { drawCircle(color, r, Offset(x, y)); x += gap }; y += gap }
}

// ---- Pixel art: one char grid per sprite, drawn in Compose and as Android bitmaps for the map. ----

private val PALETTE = mapOf(
    't' to 0xFFB9B2A3, 's' to 0xFF8E8676, 'r' to 0xFFA23A35, 'g' to 0xFFC8963E, 'k' to 0xFF20333D, 'w' to 0xFFF4E8CE,
    'n' to 0xFF49766B, 'b' to 0xFF3E6A8A, 'l' to 0xFF9DCBC8, 'p' to 0xFFE7B9A0, 'o' to 0xFFE08A3C, 'y' to 0xFFF6D58E, 'W' to 0xFFFFFFFF
).mapValues { Color(it.value) }

val SPRITES: Map<String, List<String>> = mapOf(
    "monumen" to listOf("....g....", "...www...", "...tst...", "...tst...", "...tst...", "...tst...", "..ttstt..", ".rrrrrrr.", "kkkkkkkkk"),
    "jembatan" to listOf(".........", "rrrrrrrrr", "r.r.r.r.r", "rrrrrrrrr", "b.k...k.b", "bbbbbbbbb"),
    "gedung" to listOf("..rrrrr..", ".rrrrrrr.", "wkwkwkwkw", "wkwkwkwkw", "wwwwwwwww", "kkkkkkkkk"),
    "kapal" to listOf("....k....", "...kkk...", "kkkkkkkkk", ".sssssss.", "bbbbbbbbb"),
    "museum" to listOf("...rrr...", "..rrrrr..", ".rrrrrrr.", "wkwwkwwkw", "wkwwkwwkw", "kkkkkkkkk"),
    "taman" to listOf("...nnn...", "..nnnnn..", ".nnnnnnn.", "...ss....", "...ss....", "nnnnnnnnn"),
    "stasiun" to listOf("..kkkkk..", ".kwwgwwk.", "rrrrrrrrr", "wkwwkwwkw", "wkwwkwwkw", "kkkkkkkkk", "s.s.s.s.s"),
    "stadion" to listOf(".........", "..rrrrr..", ".rwwwwwr.", "rwnnnnnwr", "rwnnwnnwr", ".rwwwwwr.", "kkkkkkkkk"),
    "pasar" to listOf("rwrwrwrwr", "rwrwrwrwr", ".k.....k.", ".k.ogy.k.", ".kssssskk", "kkkkkkkkk"),
    "air" to listOf(".........", "..nn.....", ".nnnn..n.", "bbbbbbbbb", "blbbblbbb", "bbbblbbbl", "bbbbbbbbb"),
    "menara" to listOf("...yyy...", "...kgk...", "...rrr...", "...www...", "...rrr...", "..wwwww..", "..rrrrr..", "kkkkkkkkk"),
    "garuda" to listOf("....g....", "g..ggg..g", "gg.gkg.gg", ".ggggggg.", "...ggg...", "..g.g.g..", "...www...", ".kkkkkkk."),
)

fun spriteFor(sprite: String): List<String> = SPRITES[sprite] ?: SPRITES.getValue("monumen")

/** Penjaga: an original paper-lantern spirit of the place (never a real or religious figure). Mood swaps the face rows. */
fun penjagaGrid(keeperId: String, mood: String): List<String> {
    val crown = when (keeperId) {
        "penjaga-tugu" -> listOf(".......gg.......", "......wwww......", "......tsst......")
        "penjaga-jembatan" -> listOf("................", "...rrrrrrrrrr...", "...r.r.r.r.r....")
        else -> listOf("................", "....nnnnnnnn....", "....wkwkwkwk....")
    }
    val b = if (keeperId == "penjaga-balai") "n" else "r"
    val eyes = when (mood) { "sad" -> "..kykWyyyyWkyk.."; "hopeful" -> "..kyWWyyyyWWyk.."; else -> "..kyWkyyyykWyk.." }
    val cheeks = if (mood == "hopeful") "..kpyyyyyyyypk.." else "..kyyyyyyyyyyk.."
    val (m1, m2) = if (mood == "sad") "..kyyykkkkyyyk.." to "..kyykyyyykyyk.." else "..kyykyyyykyyk.." to "..kyyykkkkyyyk.."
    return crown + listOf(
        "....kkkkkkkk....", "...kyyyyyyyyk...", "..kyyyyyyyyyyk..", eyes, cheeks, m1, m2, "...kyyyyyyyyk...",
        "...k${b.repeat(8)}k...", "..k${b}${b}w${b.repeat(4)}w${b}${b}k..", "..k${b.repeat(10)}k..", "...k${b.repeat(8)}k...",
        "....kkkkkkkk....", ".....ss..ss.....", "....kk....kk...."
    )
}

/** One texel per grid cell, transparent background. Scaled up with nearest filtering by the caller. */
fun gridBitmap(grid: List<String>): Bitmap {
    val bmp = Bitmap.createBitmap(grid.maxOf { it.length }, grid.size, Bitmap.Config.ARGB_8888)
    grid.forEachIndexed { y, row -> row.forEachIndexed { x, ch -> PALETTE[ch]?.let { bmp.setPixel(x, y, it.toArgb()) } } }
    return bmp
}

fun DrawScope.drawPixels(grid: List<String>, cell: Float, origin: Offset, mono: Color? = null) {
    grid.forEachIndexed { y, row -> row.forEachIndexed { x, ch ->
        val c = PALETTE[ch] ?: return@forEachIndexed
        drawRect(mono ?: c, Offset(origin.x + x * cell, origin.y + y * cell), Size(cell + .5f, cell + .5f))
    } }
}

/** A sprite centred in its box, at the largest whole-pixel scale that fits. */
@Composable fun PixelArt(grid: List<String>, modifier: Modifier, mono: Color? = null, description: String? = null) {
    Canvas(modifier.then(if (description != null) Modifier.semantics { contentDescription = description } else Modifier)) {
        val cols = grid.maxOf { it.length }; val rows = grid.size
        val cell = minOf(size.width / cols, size.height / rows).toInt().coerceAtLeast(1).toFloat()
        drawPixels(grid, cell, Offset((size.width - cols * cell) / 2, size.height - rows * cell), mono)
    }
}

/** A paper standee: white card, sprite, tilt. Grey silhouette with "?" until captured. */
@Composable fun PixelStandee(sprite: String, captured: Boolean, modifier: Modifier = Modifier, tilt: Float = 0f, dark: Boolean = false) {
    val shape = RoundedCornerShape(6.dp)
    Box(modifier.rotate(tilt).then(if (dark) Modifier else Modifier.paperShadow(shape, 2.dp))
        .background(if (dark) Color(0xFF4A5D68) else Color.White, shape).border(1.dp, Ink.copy(alpha = if (dark) .5f else .4f), shape)
        .padding(5.dp)) {
        PixelArt(spriteFor(sprite), Modifier.fillMaxSize().padding(top = 10.dp), mono = when { captured -> null; dark -> Color(0xFF5E717C); else -> Color(0xFFC9C2B2) })
        if (!captured && !dark) Text("?", Modifier.align(Alignment.TopCenter), fontFamily = Fraunces, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Ink.copy(alpha = .45f))
    }
}

/** Map icon bitmap of the same standee (MapLibre needs Android bitmaps). */
fun standeeBitmap(sprite: String, captured: Boolean, selected: Boolean, fogged: Boolean): Bitmap {
    val s = if (selected) 7 else 5
    val grid = spriteFor(sprite)
    val cols = 9; val pad = 2 * s; val top = 3 * s
    val w = cols * s + pad * 2; val h = grid.size * s + pad + top + 3 * s
    val bmp = Bitmap.createBitmap(w + 6, h + 6, Bitmap.Config.ARGB_8888)
    val c = AndroidCanvas(bmp)
    val p = Paint(Paint.ANTI_ALIAS_FLAG)
    p.color = Ink.copy(alpha = .35f).toArgb(); c.drawRoundRect(RectF(4f, 5f, w + 4f, h - 3 * s + 5f), 8f, 8f, p)
    p.color = if (fogged && !captured) 0xFFDCE3DD.toInt() else android.graphics.Color.WHITE
    c.drawRoundRect(RectF(0f, 0f, w.toFloat(), (h - 3 * s).toFloat()), 8f, 8f, p)
    p.style = Paint.Style.STROKE; p.strokeWidth = if (selected) 4f else 2.5f; p.color = (if (selected) Red else Ink).toArgb()
    c.drawRoundRect(RectF(0f, 0f, w.toFloat(), (h - 3 * s).toFloat()), 8f, 8f, p); p.style = Paint.Style.FILL
    p.isAntiAlias = false
    val grey = if (fogged) 0xFF9AA6A8.toInt() else 0xFFC9C2B2.toInt()
    grid.forEachIndexed { y, row -> row.forEachIndexed { x, ch ->
        val col = PALETTE[ch] ?: return@forEachIndexed
        p.color = if (captured) col.toArgb() else grey
        val l = pad + x * s; val t = top + y * s
        c.drawRect(l.toFloat(), t.toFloat(), (l + s).toFloat(), (t + s).toFloat(), p)
    } }
    p.isAntiAlias = true
    if (!captured) {
        p.color = Ink.copy(alpha = .55f).toArgb(); p.textAlign = Paint.Align.CENTER; p.typeface = Typeface.DEFAULT_BOLD; p.textSize = top * .95f
        c.drawText("?", w / 2f, top * .9f, p)
    } else {
        p.color = Gold.toArgb(); c.drawCircle(w - 6f, 6f, 6f, p)
    }
    // Stand: a little paper foot so it reads as a standee on the diorama.
    p.color = Ink.toArgb(); c.drawRect(w / 2f - 2f, (h - 3 * s).toFloat(), w / 2f + 2f, (h - s).toFloat(), p)
    p.color = Ink.copy(alpha = .3f).toArgb(); c.drawOval(RectF(w / 2f - 3 * s, (h - 2 * s).toFloat(), w / 2f + 3 * s, h.toFloat()), p)
    return bmp
}
