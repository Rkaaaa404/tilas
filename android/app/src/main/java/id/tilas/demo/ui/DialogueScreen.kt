package id.tilas.demo.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.tilas.demo.*
import kotlinx.coroutines.delay

/**
 * 03 Dialog VN: who speaks at this landmark, then the path choice that opens OBSERVE.
 * [ask] null = Tanya Penjaga is off in this build; otherwise the speaker answers free questions (ADR-0007).
 */
@Composable
fun DialogueScreen(content: DemoContent, placeId: String, busy: Boolean, ask: AskState?, onAsk: (String) -> Unit,
                   onPath: (String) -> Unit, onBack: () -> Unit) {
    val l = content.landmark(placeId)
    val graph = remember(placeId) { content.dialogue(placeId) }
    var runner by remember(placeId) { mutableStateOf(DialogueRunner(graph)) }
    var auto by remember { mutableStateOf(false) }
    var showLog by remember { mutableStateOf(false) }
    val node = runner.node
    // Tanya Penjaga: the landmark's own speaker answers in the same box; [viewing] is the answer on screen.
    val turns = ask?.turns.orEmpty()
    var viewing by remember(placeId) { mutableStateOf<Int?>(null) }
    var asking by remember(placeId) { mutableStateOf(false) }
    var knownTurns by remember(placeId) { mutableIntStateOf(turns.size) }
    LaunchedEffect(turns.size) { if (turns.size > knownTurns) { knownTurns = turns.size; viewing = turns.lastIndex } }
    val turn = viewing?.let { turns.getOrNull(it) }
    val pending = ask?.pending
    var page by remember(placeId, viewing) { mutableIntStateOf(0) }
    val pages = remember(turn?.answer) { turn?.let { AskRules.answerPages(it.answer) }.orEmpty() }
    val askSpeaker = if (l.keeperId != null) "penjaga" else "burung-pos"
    val who = if (l.keeperId != null) "Penjaga" else "Burung Pos"
    val speaker = if (pending != null || turn != null) askSpeaker else node.speaker
    val line = when {
        pending != null -> "Sebentar… kabutnya kusibak dulu."
        turn != null -> pages.getOrElse(page) { turn.answer }
        else -> node.text
    }
    val lineKey = when { pending != null -> "ask-pending"; turn != null -> "ask-$viewing-$page"; else -> runner.current }
    val animate = remember { motionOn() }
    var shown by remember(lineKey) { mutableIntStateOf(if (animate) 0 else line.length) }
    LaunchedEffect(lineKey) {
        while (shown < line.length) {
            delay(18)
            if (shown < line.length) {
                val ch = line[shown]
                shown++
                if (shown % 4 == 0 && !ch.isWhitespace()) Sfx.play(Sfx.Cue.DIALOGUE_BLIP)
            }
        }
    }
    val complete = shown >= line.length
    val inDialogue = pending == null && turn == null
    val viewingAnswer = pending == null && turn != null
    val hasMorePages = viewingAnswer && page < pages.lastIndex
    LaunchedEffect(auto, complete, lineKey) { if (auto && complete && inDialogue && node.next != null) { delay(1300); runner = runner.advance() } }
    fun tap() {
        if (!complete) shown = line.length
        else if (hasMorePages) page++
        else if (inDialogue && node.next != null) runner = runner.advance()
    }

    val density = LocalDensity.current
    var boxHeight by remember { mutableStateOf(800.dp) }
    var headerBottom by remember { mutableStateOf(100.dp) }
    var panelHeight by remember { mutableStateOf(250.dp) }
    val portraitBottom by animateDpAsState(panelHeight, label = "portrait")
    val portraitSize by animateDpAsState((boxHeight - headerBottom - panelHeight - 8.dp).coerceIn(120.dp, 230.dp), label = "portraitSize")
    val bob = rememberInfiniteTransition(label = "bob").animateFloat(0f, if (animate) -6f else 0f, infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "y")
    Box(Modifier.fillMaxSize().onSizeChanged { boxHeight = with(density) { it.height.toDp() } }
        .background(Brush.verticalGradient(listOf(Color(0xFFE9DDC2), Cream)))
        .clickable(remember { MutableInteractionSource() }, null) { tap() }) {
        // Backdrop: the landmark's paper silhouette under thinning Halimun.
        Canvas(Modifier.fillMaxSize()) { halftone(Ink.copy(alpha = .06f), 18f, 1.6f) }
        LandmarkArt(l, Modifier.align(Alignment.TopCenter).padding(top = 120.dp).size(260.dp).alpha(.22f), mono = Ink)
        Row(Modifier.onSizeChanged { headerBottom = with(density) { it.height.toDp() } }
            .statusBarsPadding().padding(16.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            RoundPaperButton("Kembali ke peta", size = 44.dp, onClick = onBack) { Glyph("back") }
            Column(Modifier.weight(1f)) {
                Text(l.name, fontFamily = Fraunces, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Ink)
                Text("Kec. ${content.regions[l.kecamatanId]!!.name}", fontSize = 12.sp, color = Green)
            }
            Toggle("Auto", auto) { auto = !auto }
            Toggle("Log", showLog) { showLog = !showLog }
            Toggle("Lewati", false) { shown = Int.MAX_VALUE / 2; runner = runner.skip() }
        }
        // The speaker stands on top of the dialogue panel, which grows with choices and the ask button.
        val portraitMod = Modifier.align(Alignment.BottomCenter).padding(bottom = portraitBottom).size(portraitSize).graphicsLayer { translationY = bob.value.dp.toPx() }
        if (speaker == "penjaga") KeeperPortrait(portraitMod, description = "Penjaga ${l.name}, tokoh orisinal", mood = if (inDialogue) node.portrait else "hopeful",
            talking = !complete, reaction = lineKey)
        // The Postbird sheet has idle/celebrate only; surprised and worried are posed with the same frames.
        else Postbird(portraitMod.graphicsLayer {
            when (if (inDialogue) node.portrait else null) {
                "surprised" -> { scaleX = 1.06f; scaleY = 1.1f; translationY = -14.dp.toPx() }
                "worried" -> { rotationZ = -7f; translationX = -6.dp.toPx() }
            }
        }, celebrate = inDialogue && node.portrait == "happy", reaction = lineKey)
        Column(Modifier.align(Alignment.BottomCenter).onSizeChanged { panelHeight = with(density) { it.height.toDp() } }
            .navigationBarsPadding().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            PaperCard(Modifier.fillMaxWidth()) {
                AirmailStripe(Modifier.fillMaxWidth().height(6.dp))
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(if (speaker == "penjaga") "Penjaga ${l.name.substringBefore(" (")}" else "Burung Pos",
                        Modifier.background(if (speaker == "penjaga") Gold else Red, RoundedCornerShape(4.dp)).padding(horizontal = 8.dp, vertical = 3.dp),
                        fontWeight = FontWeight.Bold, fontSize = 12.sp, color = if (speaker == "penjaga") Ink else PaperWhite)
                    if (turn != null) Text("Kamu: ${turn.question}", fontSize = 12.sp, color = Ink.copy(alpha = .6f))
                    Text(line.take(shown), Modifier.heightIn(min = 72.dp).semantics { contentDescription = line }, fontSize = 17.sp, lineHeight = 24.sp, color = Ink)
                    val moreText = when {
                        complete && hasMorePages -> "▼ ketuk untuk lanjut · ${page + 1}/${pages.size}"
                        complete && inDialogue && node.next != null -> "▼ ketuk untuk lanjut"
                        else -> null
                    }
                    if (moreText != null) Text(moreText, Modifier.align(Alignment.End), fontSize = 11.sp, color = Ink.copy(alpha = .55f))
                }
            }
            val left = ask?.remaining ?: 0
            val askLabel = if (left > 0) "Tanya $who · sisa $left" else "Kabut menutup suaranya lagi"
            if (complete && viewingAnswer && !hasMorePages) {
                if (turn.local) Text("Pertanyaan ini tidak dihitung.", fontSize = 12.sp, color = Ink.copy(alpha = .6f))
                if (turn.sources.isNotEmpty()) AskSources(turn.sources)
                if (turn.suggestionHtml.isNotBlank()) SearchSuggestions(turn.suggestionHtml)
                ChoiceButton(askLabel, !busy && left > 0) { asking = true }
                ChoiceButton("Kembali ke surat", !busy) { viewing = null }
            } else if (complete && inDialogue) {
                node.choices.forEachIndexed { i, c -> ChoiceButton(c.label, !busy) { runner = runner.choose(i) } }
                node.path?.let { p ->
                    val prompt = content.chapter(l.chapterId).prompt(p)
                    ChoiceButton("Mulai mengamati · Cap ${prompt.stamp}", !busy, primary = true) { onPath(p) }
                }
                if (ask != null && (node.choices.isNotEmpty() || node.path != null)) ChoiceButton(askLabel, !busy && left > 0) { asking = true }
            }
        }
        if (showLog) PaperCard(Modifier.align(Alignment.Center).padding(24.dp).fillMaxWidth().heightIn(max = 360.dp)) {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Log dialog", fontFamily = Fraunces, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                (runner.log + runner.current).forEach { id -> graph[id].let { Text("${if (it.speaker == "penjaga") "Penjaga" else "Burung Pos"}: ${it.text}", fontSize = 13.sp) } }
                turns.forEach { Text("Kamu: ${it.question}", fontSize = 13.sp, fontWeight = FontWeight.Bold); Text("$who: ${it.answer}", fontSize = 13.sp) }
                Text("Tutup", Modifier.align(Alignment.End).clickable { showLog = false }.padding(8.dp), color = Red, fontWeight = FontWeight.Bold)
            }
        }
    }
    if (asking) AskDialog(who, AskRules.examples(l.category.name), onDismiss = { asking = false }) { asking = false; onAsk(it) }
}

@Composable private fun AskDialog(who: String, examples: List<String>, onDismiss: () -> Unit, onSend: (String) -> Unit) {
    var text by remember { mutableStateOf("") }
    var problem by remember { mutableStateOf<String?>(null) }
    androidx.compose.material3.AlertDialog(onDismissRequest = onDismiss,
        title = { Text("Tanya $who", fontFamily = Fraunces) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                androidx.compose.material3.OutlinedTextField(text, { text = it.take(AskRules.MAX_CHARS); problem = null }, Modifier.fillMaxWidth(),
                    placeholder = { Text("Apa yang ingin kamu ketahui tentang tempat ini?") }, isError = problem != null,
                    supportingText = { Text(problem ?: "${text.length} / ${AskRules.MAX_CHARS}") }, minLines = 2, maxLines = 4)
                examples.forEach { ex ->
                    Text(ex, Modifier.fillMaxWidth().border(1.dp, Ink.copy(alpha = .4f), RoundedCornerShape(50))
                        .clickable(role = Role.Button) { text = ex; problem = null }.padding(horizontal = 12.dp, vertical = 8.dp), fontSize = 13.sp, color = Ink)
                }
                Text("Pertanyaanmu dikirim ke server Tilas dan Google Gemini. Lokasimu tidak dikirim.", fontSize = 11.sp, color = Ink.copy(alpha = .65f))
            }
        },
        confirmButton = { androidx.compose.material3.TextButton({ AskRules.problem(text)?.let { problem = it } ?: onSend(text.trim()) }) { Text("Kirim") } },
        dismissButton = { androidx.compose.material3.TextButton(onDismiss) { Text("Batal") } })
}

/** The grounded answer's web sources (Google redirect links), opened in the browser. */
@Composable private fun AskSources(sources: List<AskSource>) {
    val uri = LocalUriHandler.current
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        Text("Rujukan", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Ink)
        sources.forEach { s ->
            Text("↗ ${s.title}", Modifier.background(PaperWhite, RoundedCornerShape(50)).border(1.dp, Ink.copy(alpha = .4f), RoundedCornerShape(50))
                .clickable(role = Role.Button) { uri.openUri(s.uri) }.padding(horizontal = 10.dp, vertical = 6.dp), fontSize = 12.sp, color = Ink)
        }
    }
}

/**
 * Google Search Suggestions, required next to every grounded answer and shown unmodified (Gemini API terms).
 * JavaScript stays off; a tapped suggestion opens google.com in the browser, untracked.
 */
@Composable private fun SearchSuggestions(html: String) {
    AndroidView(factory = { ctx ->
        android.webkit.WebView(ctx).apply {
            settings.javaScriptEnabled = false
            setBackgroundColor(android.graphics.Color.TRANSPARENT)
            webViewClient = object : android.webkit.WebViewClient() {
                override fun shouldOverrideUrlLoading(view: android.webkit.WebView, request: android.webkit.WebResourceRequest): Boolean {
                    runCatching { ctx.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, request.url)) }
                    return true
                }
            }
        }
    }, update = { it.loadDataWithBaseURL(null, html, "text/html", "utf-8", null) },
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp))
}

@Composable private fun Toggle(label: String, on: Boolean, onClick: () -> Unit) {
    Text(label, Modifier.background(if (on) Ink else PaperWhite, RoundedCornerShape(50)).border(1.dp, Ink, RoundedCornerShape(50))
        .clickable(role = Role.Button, onClick = onClick).padding(horizontal = 10.dp, vertical = 7.dp), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (on) Cream else Ink)
}

@Composable private fun ChoiceButton(label: String, enabled: Boolean, primary: Boolean = false, onClick: () -> Unit) {
    val shape = RoundedCornerShape(10.dp)
    val interaction = remember { MutableInteractionSource() }
    Row(Modifier.fillMaxWidth().heightIn(min = 52.dp).alpha(if (enabled) 1f else .55f).paperEntrance(label).paperPress(interaction, enabled)
        .paperShadow(shape, 2.dp).background(if (primary) Red else PaperWhite, shape).border(1.5.dp, Ink, shape)
        .clickable(interactionSource = interaction, indication = LocalIndication.current, enabled = enabled,
            role = Role.Button, onClick = onClick).padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        Text("✉", color = if (primary) PaperWhite else Red, fontSize = 16.sp)
        Spacer(Modifier.width(10.dp))
        Text(label, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = if (primary) PaperWhite else Ink)
    }
}
