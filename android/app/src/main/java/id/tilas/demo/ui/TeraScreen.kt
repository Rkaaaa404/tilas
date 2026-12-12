package id.tilas.demo.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.tilas.demo.*

/** Tera Ulang: three-shake 1d6 stamp re-roll granted by a finished Surat Harian. */
@Composable
fun TeraScreen(
    content: DemoContent,
    state: GameState,
    tera: TeraState,
    busy: Boolean,
    onRoll: () -> Unit,
    onDone: () -> Unit,
) {
    val row = state.daily.firstOrNull { it.date == tera.date && it.slot == tera.slot }
    if (row == null) {
        LaunchedEffect(Unit) { onDone() }
        return
    }
    val l = content.landmark(row.placeId)
    val kec = content.regions[l.kecamatanId]?.name ?: l.kecamatanId
    val card = state.cardFor(row.placeId)?.card
    val currentVariant = tera.result?.from ?: card?.stampVariant ?: GameRules.VARIANTS.first()
    val currentTier = Progress.stampTier(currentVariant)

    val alreadyRolled = remember(tera.date, tera.slot) { tera.result != null }
    var shakes by remember(tera.date, tera.slot) {
        mutableIntStateOf(if (alreadyRolled) ShakeDetector.SHAKES else 0)
    }
    var landed by remember(tera.date, tera.slot) { mutableStateOf(alreadyRolled) }
    var revealed by remember(tera.date, tera.slot) { mutableStateOf(alreadyRolled) }
    val context = LocalContext.current

    val addShake = {
        if (tera.result == null && !busy && shakes < ShakeDetector.SHAKES) {
            shakes++
            shakeBuzz(context, shakes)
            Sfx.play(Sfx.Cue.SHAKE_RATTLE, rate = when (shakes) { 1 -> 1f; 2 -> 1.12f; else -> 1.25f })
            if (shakes == ShakeDetector.SHAKES) onRoll()
        }
    }

    ObserveShake(
        enabled = tera.result == null && !busy && shakes < ShakeDetector.SHAKES,
        onDebug = {},
        onShake = addShake,
    )

    LaunchedEffect(landed, tera.result) {
        val res = tera.result
        if (landed && res != null && res.upgraded && !revealed) {
            revealed = true
            Sfx.play(Sfx.Cue.CARD_REVEAL)
        }
    }

    Box(Modifier.fillMaxSize().background(Cream)) {
        Canvas(Modifier.fillMaxSize()) { halftone(Ink.copy(alpha = .05f), 16f, 1.2f) }
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
            Row(
                Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                RoundPaperButton("Kembali ke Surat Harian", size = 48.dp, onClick = onDone) { Glyph("back") }
                Column(Modifier.weight(1f)) {
                    Text(l.name, fontFamily = Fraunces, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Ink)
                    Text("Kec. $kec · Tera Ulang", fontSize = 12.sp, color = Green)
                }
                LandmarkGreeting(l, true, Modifier.size(40.dp, 48.dp), tilt = 4f)
            }

            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                PostalHeading(if (!landed) "Tera Ulang" else if (tera.result?.upgraded == true) "Cap Naik!" else "Hasil Tera Ulang")
                Text("Cap saat ini: $currentTier", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Green)
                Text(
                    when {
                        tera.result == null -> "Kocok HP tiga kali, satu per satu, atau ketuk tombol tiga kali."
                        !landed -> "Dadu berputar…"
                        tera.result.upgraded -> "Cap naik: ${Progress.stampTier(tera.result.from)} → ${Progress.stampTier(tera.result.to)}!"
                        else -> "Cap tetap ${Progress.stampTier(tera.result.to)}. Selesaikan Surat Harian besok untuk mencoba lagi."
                    },
                    color = Ink,
                )

                LetterPaper {
                    Column(
                        Modifier.fillMaxWidth().padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        DiceStage(shakes, tera.result?.roll, onLanded = { landed = true })
                        val res = tera.result
                        if (res == null) {
                            ShakeDots(shakes)
                            Text("Kocok HP 3× untuk mencoba naikkan cap.", style = MaterialTheme.typography.bodySmall, color = Green)
                        } else if (landed) {
                            Text(
                                if (res.upgraded) "Cap naik: ${Progress.stampTier(res.from)} → ${Progress.stampTier(res.to)}!"
                                else "Cap tetap ${Progress.stampTier(res.to)}. Selesaikan Surat Harian besok untuk mencoba lagi.",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (res.upgraded) Green else Ink,
                                textAlign = TextAlign.Center,
                            )
                            PostalStamp(
                                l = l,
                                number = albumNumber(content, l),
                                variant = res.to,
                                createdAt = card?.createdAt ?: remember(tera.date, tera.slot) { System.currentTimeMillis() },
                                modifier = Modifier.width(96.dp),
                            )
                        }
                    }
                }

                if (tera.result == null) {
                    PostalAction("Lempar dadu", enabled = !busy, action = addShake)
                } else if (landed) {
                    PostalAction("Selesai", enabled = !busy, color = Gold, action = onDone)
                }
            }
        }
    }
}
