package id.tilas.demo.ui

import android.animation.ValueAnimator
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.tilas.demo.*
import kotlinx.coroutines.delay

/** 03 Dialog VN: who speaks at this landmark, then the path choice that opens OBSERVE. */
@Composable
fun DialogueScreen(content: DemoContent, placeId: String, busy: Boolean, onPath: (String) -> Unit, onBack: () -> Unit) {
    val l = content.landmark(placeId)
    val graph = remember(placeId) { content.dialogue(placeId) }
    var runner by remember(placeId) { mutableStateOf(DialogueRunner(graph)) }
    var auto by remember { mutableStateOf(false) }
    var showLog by remember { mutableStateOf(false) }
    val node = runner.node
    val animate = remember { ValueAnimator.areAnimatorsEnabled() }
    var shown by remember(runner.current) { mutableIntStateOf(if (animate) 0 else node.text.length) }
    LaunchedEffect(runner.current) { while (shown < node.text.length) { delay(18); shown++ } }
    val complete = shown >= node.text.length
    LaunchedEffect(auto, complete, runner.current) { if (auto && complete && node.next != null) { delay(1300); runner = runner.advance() } }
    fun tap() { if (!complete) shown = node.text.length else if (node.next != null) runner = runner.advance() }

    val bob = rememberInfiniteTransition(label = "bob").animateFloat(0f, if (animate) -6f else 0f, infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "y")
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFFE9DDC2), Cream)))
        .clickable(remember { MutableInteractionSource() }, null) { tap() }) {
        // Backdrop: the landmark's paper silhouette under thinning Halimun.
        Canvas(Modifier.fillMaxSize()) { halftone(Ink.copy(alpha = .06f), 18f, 1.6f) }
        LandmarkArt(l, Modifier.align(Alignment.TopCenter).padding(top = 120.dp).size(260.dp).alpha(.22f), mono = Ink)
        Row(Modifier.statusBarsPadding().padding(16.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            RoundPaperButton("Kembali ke peta", size = 44.dp, onClick = onBack) { Glyph("back") }
            Column(Modifier.weight(1f)) {
                Text(l.name, fontFamily = Fraunces, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Ink)
                Text("Kec. ${content.regions[l.kecamatanId]!!.name}", fontSize = 12.sp, color = Green)
            }
            Toggle("Auto", auto) { auto = !auto }
            Toggle("Log", showLog) { showLog = !showLog }
            Toggle("Lewati", false) { shown = Int.MAX_VALUE / 2; runner = runner.skip() }
        }
        val portraitMod = Modifier.align(Alignment.BottomCenter).padding(bottom = 250.dp).size(230.dp).graphicsLayer { translationY = bob.value.dp.toPx() }
        if (node.speaker == "penjaga") KeeperPortrait(l.keeperId ?: "penjaga-tugu", portraitMod, description = "Penjaga ${l.name}, tokoh orisinal", mood = node.portrait)
        // The Postbird sheet has idle/celebrate only; surprised and worried are posed with the same frames.
        else Postbird(portraitMod.graphicsLayer {
            when (node.portrait) {
                "surprised" -> { scaleX = 1.06f; scaleY = 1.1f; translationY = -14.dp.toPx() }
                "worried" -> { rotationZ = -7f; translationX = -6.dp.toPx() }
            }
        }, celebrate = node.portrait == "happy")
        Column(Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            PaperCard(Modifier.fillMaxWidth()) {
                AirmailStripe(Modifier.fillMaxWidth().height(6.dp))
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(if (node.speaker == "penjaga") "Penjaga ${l.name.substringBefore(" (")}" else "Burung Pos",
                        Modifier.background(if (node.speaker == "penjaga") Gold else Red, RoundedCornerShape(4.dp)).padding(horizontal = 8.dp, vertical = 3.dp),
                        fontWeight = FontWeight.Bold, fontSize = 12.sp, color = if (node.speaker == "penjaga") Ink else PaperWhite)
                    Text(node.text.take(shown), Modifier.heightIn(min = 72.dp).semantics { contentDescription = node.text }, fontSize = 17.sp, lineHeight = 24.sp, color = Ink)
                    if (complete && node.next != null) Text("▼ ketuk untuk lanjut", Modifier.align(Alignment.End), fontSize = 11.sp, color = Ink.copy(alpha = .55f))
                }
            }
            if (complete) {
                node.choices.forEachIndexed { i, c -> ChoiceButton(c.label, !busy) { runner = runner.choose(i) } }
                node.path?.let { p ->
                    val prompt = content.chapter(l.chapterId).prompt(p)
                    ChoiceButton("Mulai mengamati · Cap ${prompt.stamp}", !busy, primary = true) { onPath(p) }
                }
            }
        }
        if (showLog) PaperCard(Modifier.align(Alignment.Center).padding(24.dp).fillMaxWidth().heightIn(max = 360.dp)) {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Log dialog", fontFamily = Fraunces, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                (runner.log + runner.current).forEach { id -> graph[id].let { Text("${if (it.speaker == "penjaga") "Penjaga" else "Burung Pos"}: ${it.text}", fontSize = 13.sp) } }
                Text("Tutup", Modifier.align(Alignment.End).clickable { showLog = false }.padding(8.dp), color = Red, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable private fun Toggle(label: String, on: Boolean, onClick: () -> Unit) {
    Text(label, Modifier.background(if (on) Ink else PaperWhite, RoundedCornerShape(50)).border(1.dp, Ink, RoundedCornerShape(50))
        .clickable(role = Role.Button, onClick = onClick).padding(horizontal = 10.dp, vertical = 7.dp), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (on) Cream else Ink)
}

@Composable private fun ChoiceButton(label: String, enabled: Boolean, primary: Boolean = false, onClick: () -> Unit) {
    val shape = RoundedCornerShape(10.dp)
    val interaction = remember { MutableInteractionSource() }
    Row(Modifier.fillMaxWidth().heightIn(min = 52.dp).paperEntrance(label).paperPress(interaction, enabled)
        .paperShadow(shape, 2.dp).background(if (primary) Red else PaperWhite, shape).border(1.5.dp, Ink, shape)
        .clickable(interactionSource = interaction, indication = LocalIndication.current, enabled = enabled,
            role = Role.Button, onClick = onClick).padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        Text("✉", color = if (primary) PaperWhite else Red, fontSize = 16.sp)
        Spacer(Modifier.width(10.dp))
        Text(label, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = if (primary) PaperWhite else Ink)
    }
}
