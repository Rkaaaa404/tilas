package id.tilas.demo.ui

import androidx.compose.foundation.Canvas
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.tilas.demo.*


@Composable fun PostalTheme(content: @Composable () -> Unit) {
    val base = Typography()
    MaterialTheme(colorScheme = lightColorScheme(primary = Red, onPrimary = Color.White,
        secondary = Green, background = Cream, surface = PaperWhite, onSurface = Ink,
        onBackground = Ink, outline = Color(0xFF887F6A)),
        typography = base.copy(headlineMedium = base.headlineMedium.copy(fontFamily = Fraunces, fontSize = 28.sp, lineHeight = 33.sp)), content = content)
}

@Composable fun PostalHeading(text: String) { Text(text, style = MaterialTheme.typography.headlineMedium) }

/** The primary paper button: cut-paper shadow, ink edge. */
@Composable fun PostalAction(text: String, modifier: Modifier = Modifier.fillMaxWidth(), enabled: Boolean = true, color: Color = Red, action: () -> Unit) {
    val shape = RoundedCornerShape(10.dp)
    val interaction = remember { MutableInteractionSource() }
    Button(onClick = action, enabled = enabled, interactionSource = interaction,
        modifier = modifier.heightIn(min = 54.dp).paperPress(interaction, enabled).paperShadow(shape, 2.dp), shape = shape,
        colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = if (color == Gold) Ink else Color.White),
        border = androidx.compose.foundation.BorderStroke(1.5.dp, Ink), contentPadding = PaddingValues(14.dp)) {
        Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    }
}

@Composable fun LetterPaper(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().paperShadow(RoundedCornerShape(8.dp), 2.dp).background(PaperWhite, RoundedCornerShape(8.dp)).border(1.dp, Color(0xFFCCBFA5), RoundedCornerShape(8.dp))) {
        AirmailStripe(Modifier.fillMaxWidth().height(6.dp))
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp), content = content)
    }
}

@Composable fun JourneyProgress(phase: String) {
    val current = when (phase) { "MAP", "ARRIVED", "ENVELOPE" -> 0; "OBSERVE" -> 1; "STAMP" -> 2; else -> 3 }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf("Ngobrol", "Foto", "Kocok cap", "Kartu").forEachIndexed { i, label ->
            val trackColor by animateColorAsState(
                if (i <= current) Red else Track, tween(300), label = "journey $label",
            )
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(Modifier.fillMaxWidth().height(4.dp).background(trackColor, RoundedCornerShape(50)))
                Text(label, style = MaterialTheme.typography.labelSmall, color = if (i == current) Red else Ink)
            }
        }
    }
}

/** Full-screen paper frame for the letter stages (OBSERVE, STAMP), with a way back to the map. */
@Composable fun LetterStage(l: Landmark, kecamatan: String, phase: String, onBack: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Box(Modifier.fillMaxSize().background(Cream)) {
        Canvas(Modifier.fillMaxSize()) { halftone(Ink.copy(alpha = .05f), 16f, 1.2f) }
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                RoundPaperButton("Kembali ke peta", size = 44.dp, onClick = onBack) { Glyph("back") }
                Column(Modifier.weight(1f)) {
                    Text(l.name, fontFamily = Fraunces, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Ink)
                    Text("Kec. $kecamatan", fontSize = 12.sp, color = Green)
                }
                LandmarkGreeting(l, false, Modifier.size(40.dp, 48.dp), tilt = 4f)
            }
            Box(Modifier.padding(horizontal = 20.dp)) { JourneyProgress(phase) }
            key(phase) {
                Column(Modifier.fillMaxSize().paperEntrance(phase).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp), content = content)
            }
        }
    }
}

@Composable fun Observation(c: Chapter, l: Landmark, path: String, busy: Boolean, gate: EvidenceStatus, choose: (String) -> Unit, camera: () -> Unit, sketch: () -> Unit) {
    val p = c.prompt(path)
    PostalHeading(if (path == "tepian") "Foto sosok utuhnya." else "Foto satu detail.")
    Text(p.instruction, color = Ink)
    LetterPaper { PostalSketch(p.sketch, l); Text(p.observation, color = Ink); Text("Contoh sketsa · cap ${p.stamp}", color = Green, style = MaterialTheme.typography.labelMedium) }
    // ADR-0006: the evidence is taken at the place, even when the letter was opened earlier.
    if (!gate.allowed) Text(gate.message, Modifier.fillMaxWidth().background(Vellum, RoundedCornerShape(8.dp)).padding(12.dp),
        color = Red, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
    PostalAction("Ambil foto", enabled = !busy && gate.allowed, action = camera)
    OutlinedButton(onClick = sketch, enabled = !busy && gate.allowed, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp), shape = RoundedCornerShape(10.dp)) { Text("Pakai sketsa saja") }
    c.prompts.filter { it.id != path }.forEach { other ->
        OutlinedButton(onClick = { choose(other.id) }, enabled = !busy, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp), shape = RoundedCornerShape(10.dp)) { Text("Ganti ke: ${other.label}") }
    }
    Text("Foto diperiksa di HP ini saja. Foto tajam yang cocok dengan jalur memberi +1 dadu (maksimal 6).", style = MaterialTheme.typography.bodySmall, color = Ink.copy(alpha = .7f))
}

@Composable fun StampDesk(e: Encounter, l: Landmark, number: String, busy: Boolean, debug: String?, shakes: Int, tap: () -> Unit, resolve: () -> Unit) {
    var landed by remember(e.id) { mutableStateOf(e.roll != null) }
    PostalHeading(if (!landed) "Beri cerita ini\nsebuah cap." else "Tercap!")
    Text(if (e.roll == null) "Kocok HP tiga kali, satu per satu, atau ketuk tombol tiga kali." else if (!landed) "Dadu berputar…" else "Tinggal beri cap untuk menyimpan kartu pos ini.", color = Ink)
    LetterPaper {
        Column(Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            DiceStage(shakes, e.roll, onLanded = { landed = true })
            if (e.roll == null) {
                ShakeDots(shakes)
                Text(if (e.diceBonus > 0) "Jejak jelas ★ · dadumu nanti +1" else "Kocok HP 3× untuk memberi cap.", style = MaterialTheme.typography.bodySmall, color = Green)
            } else if (landed) {
                val variant = GameRules.variant(e.roll)
                Text("Dadu ${e.roll} · Kartu ${Progress.stampTier(variant)}" + listOf("", " · kilau", " · holo")[cardTier(variant)], style = MaterialTheme.typography.titleMedium, color = Ink)
                if (e.diceBonus > 0) Text("Dadu ${e.baseRoll} + 1 jejak jelas", style = MaterialTheme.typography.bodySmall, color = Green)
                PostalStamp(l, number, variant, remember(e.id) { System.currentTimeMillis() }, Modifier.width(96.dp))
            }
        }
    }
    if (e.roll == null) { PostalAction("Lempar dadu", enabled = !busy, action = tap); if (debug != null) Text(debug, style = MaterialTheme.typography.bodySmall, color = Green) }
    else if (landed) PostalAction("Cap & simpan kartu", enabled = !busy, color = Gold, action = resolve)
}

@Composable fun PostalSketch(kind: String, l: Landmark) {
    val context = LocalContext.current
    val art = remember(kind, l.id) { observationArt(context, kind, l).asImageBitmap() }
    Box(Modifier.fillMaxWidth().aspectRatio(2f).clip(RoundedCornerShape(4.dp))) {
        Image(art, "Contoh sketsa, bukan foto lokasi",
            Modifier.fillMaxSize(), contentScale = ContentScale.Fit, filterQuality = FilterQuality.None)
        if (kind == "sign") Text("SURABAYA", Modifier.align(Alignment.Center), fontFamily = Fraunces, fontSize = 20.sp, color = Ink)
    }
}
