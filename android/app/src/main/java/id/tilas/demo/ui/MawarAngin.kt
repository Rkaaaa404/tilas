package id.tilas.demo.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import id.tilas.demo.ViewResult
import id.tilas.demo.ViewSector
import kotlin.math.cos
import kotlin.math.sin

/**
 * 8-point compass rose ("Mawar Angin") showing which Sudut Pandang sides of a landmark are done.
 * Sector 0 points north (top) and runs clockwise in 45-degree steps.
 */
@Composable
fun MawarAngin(done: Set<Int>, modifier: Modifier = Modifier, highlight: Int? = null) {
    val validDone = remember(done) { done.filter { it in 0 until ViewSector.COUNT }.sorted() }
    val description = remember(validDone) {
        val sides = if (validDone.isEmpty()) "belum ada" else validDone.joinToString(", ") { ViewSector.NAMES[it] }
        "Sudut pandang ${validDone.size} dari ${ViewSector.COUNT}: $sides"
    }
    val petal = remember { Path() }
    Box(modifier.clearAndSetSemantics { contentDescription = description }) {
        Text(
            text = "U",
            modifier = Modifier.align(Alignment.TopCenter),
            fontSize = 10.sp,
            lineHeight = 10.sp,
            fontWeight = FontWeight.Bold,
            color = Ink,
        )
        Canvas(Modifier.fillMaxSize().padding(top = 12.dp, start = 2.dp, end = 2.dp, bottom = 2.dp)) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val r = minOf(size.width, size.height) / 2f
            val innerR = r * 0.22f
            val shoulderR = r * 0.72f
            val outerR = r * 0.96f
            val strokePx = 1.2.dp.toPx()

            fun pt(rad: Float, deg: Double): Offset {
                val a = Math.toRadians(deg)
                return Offset(cx + rad * cos(a).toFloat(), cy + rad * sin(a).toFloat())
            }

            for (sector in 0 until ViewSector.COUNT) {
                val centerDeg = sector * 45.0 - 90.0
                val baseLeft = pt(innerR, centerDeg - 10.0)
                val shoulderLeft = pt(shoulderR, centerDeg - 16.0)
                val tip = pt(outerR, centerDeg)
                val shoulderRight = pt(shoulderR, centerDeg + 16.0)
                val baseRight = pt(innerR, centerDeg + 10.0)

                petal.reset()
                petal.moveTo(baseLeft.x, baseLeft.y)
                petal.lineTo(shoulderLeft.x, shoulderLeft.y)
                petal.lineTo(tip.x, tip.y)
                petal.lineTo(shoulderRight.x, shoulderRight.y)
                petal.lineTo(baseRight.x, baseRight.y)
                petal.close()

                when {
                    sector == highlight -> {
                        drawPath(petal, Gold)
                        drawPath(petal, Ink.copy(alpha = 0.65f), style = Stroke(strokePx, join = StrokeJoin.Round))
                    }
                    sector in done -> {
                        drawPath(petal, Green)
                        drawPath(petal, Ink.copy(alpha = 0.55f), style = Stroke(strokePx, join = StrokeJoin.Round))
                    }
                    else -> {
                        drawPath(petal, Ink.copy(alpha = 0.45f), style = Stroke(strokePx, join = StrokeJoin.Round))
                    }
                }
            }
            drawCircle(PaperWhite, r * 0.14f, Offset(cx, cy))
            drawCircle(Ink.copy(alpha = 0.45f), r * 0.14f, Offset(cx, cy), style = Stroke(strokePx))
        }
    }
}

/** Paper confirmation dialog shown right after a Sudut Pandang photo is recorded. */
@Composable
fun ViewResultDialog(result: ViewResult, doneSectors: Set<Int>, landmarkName: String, onClose: () -> Unit) {
    LaunchedEffect(result) {
        when {
            result.full -> Sfx.play(Sfx.Cue.FOG_CHIME)
            result.newSide -> Sfx.play(Sfx.Cue.STAMP_THUD)
        }
    }
    val sectorName = ViewSector.NAMES.getOrElse(result.sector) { "" }
    val title = when {
        result.full -> "Lingkar Penuh!"
        result.newSide -> "Sisi $sectorName tercatat!"
        else -> "Sisi ini sudah tercatat"
    }
    Dialog(onDismissRequest = onClose) {
        val shape = RoundedCornerShape(16.dp)
        Column(
            Modifier
                .fillMaxWidth()
                .paperShadow(shape, 6.dp)
                .background(PaperWhite, shape)
                .border(1.5.dp, Ink.copy(alpha = 0.4f), shape)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MawarAngin(doneSectors, Modifier.size(120.dp), highlight = result.sector)
            Text(
                text = title,
                fontFamily = Fraunces,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                lineHeight = 26.sp,
                color = if (result.full || result.newSide) Green else Ink,
                textAlign = TextAlign.Center,
            )
            when {
                result.full -> {
                    Text(
                        text = "Semua ${ViewSector.COUNT} sisi $landmarkName tercatat.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Ink,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = "${result.count}/${ViewSector.COUNT} sisi",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Green,
                    )
                }
                result.newSide -> {
                    Text(
                        text = "${result.count}/${ViewSector.COUNT} sisi",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Ink,
                    )
                }
                else -> {
                    Text(
                        text = "Sisi ini sudah tercatat. Foto tetap disimpan untuk arsip.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Ink,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = "${result.count}/${ViewSector.COUNT} sisi",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = Ink.copy(alpha = 0.75f),
                    )
                }
            }
            if (result.finishedDaily > 0) {
                Text(
                    text = "Surat Harian selesai! Tera Ulang menunggu di panel Surat Harian.",
                    modifier = Modifier.fillMaxWidth().background(Gold.copy(alpha = 0.22f), RoundedCornerShape(8.dp)).padding(10.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = Ink,
                    textAlign = TextAlign.Center,
                )
            }
            PostalAction("Lanjut", action = onClose)
        }
    }
}
