package id.tilas.demo.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.tilas.demo.*
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

private val ID_LOCALE = Locale("id", "ID")
private val DATE_FMT = DateTimeFormatter.ofPattern("EEEE, d MMMM", ID_LOCALE)

private fun formatDailyDistance(meters: Double): String =
    if (meters < 1000.0) "${meters.roundToInt()} m"
    else String.format(Locale.US, "%.1f km", meters / 1000.0).replace('.', ',')

/** Surat Harian: three daily letter targets, Rantai Pos streak, and Tera Ulang entry points. */
@Composable
fun DailyScreen(
    content: DemoContent,
    state: GameState,
    position: PositionFix?,
    onFocus: (String) -> Unit,
    onTera: (DailyLetter) -> Unit,
    onClose: () -> Unit,
) {
    val dateText = remember(state.today) {
        state.today.format(DATE_FMT).replaceFirstChar { it.uppercase(ID_LOCALE) }
    }
    val nextMilestone = RantaiPos.nextMilestone(state.streak)

    Box(Modifier.fillMaxSize().background(Cream)) {
        Canvas(Modifier.fillMaxSize()) { halftone(Ink.copy(alpha = .05f), 16f, 1.2f) }
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
            Row(
                Modifier.fillMaxWidth().padding(start = 20.dp, end = 16.dp, top = 16.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        "SURAT HARIAN",
                        fontFamily = Fraunces,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = Red,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(dateText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Ink)
                }
                RoundPaperButton("Tutup", size = 48.dp, onClick = onClose) { Glyph("close") }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item(key = "streak") {
                    PaperCard(Modifier.fillMaxWidth(), color = PaperWhite) {
                        AirmailStripe(Modifier.fillMaxWidth().height(5.dp))
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                "Rantai Pos ${state.streak} hari",
                                fontFamily = Fraunces,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = Ink,
                            )
                            Text(
                                if (nextMilestone != null) "Menuju $nextMilestone hari: ${nextMilestone - state.streak} lagi"
                                else "Semua tonggak tercapai",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Green,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }

                if (state.todayLetters.isEmpty()) {
                    item(key = "empty") {
                        PaperCard(Modifier.fillMaxWidth()) {
                            Text(
                                "Menyiapkan surat hari ini…",
                                Modifier.padding(20.dp),
                                style = MaterialTheme.typography.bodyLarge,
                                color = Ink,
                            )
                        }
                    }
                } else {
                    items(state.todayLetters, key = { "${it.date}-${it.slot}" }) { row ->
                        DailyLetterCard(
                            content = content,
                            state = state,
                            row = row,
                            position = position,
                            onFocus = { onFocus(row.placeId) },
                            onTera = { onTera(row) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyLetterCard(
    content: DemoContent,
    state: GameState,
    row: DailyLetter,
    position: PositionFix?,
    onFocus: () -> Unit,
    onTera: () -> Unit,
) {
    val l = content.landmark(row.placeId)
    val kec = content.regions[l.kecamatanId]?.name ?: l.kecamatanId
    val task = row.sector?.let { "Potret dari sisi ${ViewSector.NAMES.getOrElse(it) { "" }}" } ?: "Tangkap landmark ini"
    val completed = row.completedAt != null
    val rerolled = completed && row.rerollRoll != null

    val cardModifier = if (rerolled) {
        Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onTera)
    } else {
        Modifier.fillMaxWidth()
    }

    PaperCard(cardModifier) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(l.name, fontFamily = Fraunces, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Ink)
                    Text("Kec. $kec", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Green)
                }
                if (!completed && position != null) {
                    PaperChip(formatDailyDistance(position.point.distanceTo(l.point)), color = Vellum, textColor = Ink)
                }
            }

            Text(task, style = MaterialTheme.typography.bodyMedium, color = Ink)

            when {
                !completed -> {
                    OutlinedButton(
                        onClick = { Sfx.play(Sfx.Cue.TAP); onFocus() },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                        shape = RoundedCornerShape(10.dp),
                    ) {
                        Text("Lihat di peta", fontWeight = FontWeight.Bold)
                    }
                }
                !rerolled -> {
                    Text("Selesai ✓", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Green)
                    PostalAction("Tera Ulang", color = Gold, action = onTera)
                }
                else -> {
                    val roll = row.rerollRoll!!
                    val from = row.rerollFrom ?: state.cardFor(row.placeId)?.card?.stampVariant ?: GameRules.VARIANTS.first()
                    val to = TeraUlang.upgrade(from, roll) ?: from
                    val summary = if (to != from) {
                        "Selesai ✓ · Tera Ulang: dadu $roll · ${Progress.stampTier(from)} → ${Progress.stampTier(to)}"
                    } else {
                        "Selesai ✓ · Tera Ulang: dadu $roll · cap tetap ${Progress.stampTier(from)}"
                    }
                    Text(
                        summary,
                        modifier = Modifier.fillMaxWidth().background(Vellum.copy(alpha = .55f), RoundedCornerShape(8.dp))
                            .border(1.dp, Ink.copy(alpha = .2f), RoundedCornerShape(8.dp)).padding(10.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (to != from) Green else Ink,
                    )
                }
            }
        }
    }
}
