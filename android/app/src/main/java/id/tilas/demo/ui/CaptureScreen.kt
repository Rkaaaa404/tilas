package id.tilas.demo.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.boundsInRoot
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.tilas.demo.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.round
import kotlin.math.sin
import kotlin.random.Random

/** 04 Tangkap: fog tears, "Terdaftar di Album" with the landmark's number, card reveal with stamp slam, then the 3D card. Tap skips ahead. */
@Composable
fun CaptureScreen(content: DemoContent, captured: CapturedCard, capturedIds: Set<String>, onNote: (String) -> Unit, onAlbum: () -> Unit, onExplore: () -> Unit) {
    val l = content.landmark(captured.placeId)
    val region = content.regions[l.kecamatanId]!!
    val animate = remember { motionOn() }
    var stage by remember { mutableIntStateOf(if (animate) 0 else 3) }
    val haptics = LocalHapticFeedback.current
    LaunchedEffect(stage) {
        when (stage) { 0 -> { delay(1900); stage = 1 }; 1 -> { delay(2600); stage = 2 }; 2 -> { delay(2600); stage = 3 } }
    }
    Box(Modifier.fillMaxSize().clickable(remember { MutableInteractionSource() }, null, enabled = stage < 3) { stage++ }) {
        when (stage) {
            0 -> FogTear(l, region.name)
            1 -> Registered(content, l, region.name, capturedIds)
            2 -> Reveal(content, captured, l) { haptics.performHapticFeedback(HapticFeedbackType.LongPress) }
            else -> Inspect(content, captured, l, onNote, onAlbum, onExplore)
        }
    }
}

/** Pokédex-style "registered" beat: the landmark's own sprite, its Album number, and its kecamatan neighbours. */
@Composable private fun Registered(content: DemoContent, l: Landmark, kecamatan: String, capturedIds: Set<String>) {
    val pop = remember { Animatable(.5f) }
    LaunchedEffect(Unit) { pop.animateTo(1f, spring(dampingRatio = .45f, stiffness = 240f)) }
    val pulse = rememberInfiniteTransition(label = "rings").animateFloat(0f, 1f, infiniteRepeatable(tween(1800, easing = LinearEasing)), label = "p")
    val neighbours = content.catalog.landmarks.filter { it.kecamatanId == l.kecamatanId }
    Box(Modifier.fillMaxSize().background(Color(0xFFDCE3DD))) {
        Canvas(Modifier.fillMaxSize()) {
            val c = Offset(size.width / 2, size.height * .36f)
            for (i in 0 until 3) {
                val t = (pulse.value + i / 3f) % 1f
                drawCircle(Gold.copy(alpha = .5f * (1f - t)), size.width * (.22f + .3f * t), c, style = androidx.compose.ui.graphics.drawscope.Stroke(3.dp.toPx()))
            }
        }
        Column(Modifier.fillMaxSize().statusBarsPadding().padding(top = 40.dp, start = 24.dp, end = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("TERDAFTAR DI ALBUM", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Green, letterSpacing = 2.sp)
            Box(Modifier.padding(top = 36.dp).size(220.dp, 200.dp), contentAlignment = Alignment.BottomCenter) {
                Canvas(Modifier.size(150.dp, 26.dp)) { drawOval(Ink.copy(alpha = .18f)) }
                LandmarkArt(l, Modifier.padding(bottom = 10.dp).fillMaxSize().graphicsLayer { scaleX = pop.value; scaleY = pop.value; transformOrigin = androidx.compose.ui.graphics.TransformOrigin(.5f, 1f) },
                    description = l.name)
            }
            Text(albumNumber(content, l), Modifier.padding(top = 18.dp), fontFamily = Fraunces, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Red)
            Text(l.name, fontFamily = Fraunces, fontWeight = FontWeight.Bold, fontSize = 26.sp, color = Ink, textAlign = TextAlign.Center)
            Text("Kec. $kecamatan · ${neighbours.count { it.id in capturedIds }} / ${neighbours.size}", fontSize = 14.sp, color = Green)
            Row(Modifier.padding(top = 28.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                neighbours.take(5).forEach { n ->
                    val got = n.id in capturedIds
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.size(56.dp).background(if (n.id == l.id) PaperWhite else Color(0xFFE9E1CF), RoundedCornerShape(8.dp))
                            .border(if (n.id == l.id) 2.dp else 1.dp, if (n.id == l.id) Gold else Ink.copy(alpha = .3f), RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) {
                            LandmarkArt(n, Modifier.padding(7.dp).fillMaxSize(), mono = if (got) null else Stone)
                        }
                        Text(albumNumber(content, n), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Ink)
                    }
                }
            }
        }
    }
}

@Composable private fun FogTear(l: Landmark, kecamatan: String) {
    val t = remember { Animatable(0f) }
    LaunchedEffect(Unit) { delay(350); t.animateTo(1f, tween(1200, easing = FastOutSlowInEasing)) }
    Box(Modifier.fillMaxSize().background(Cream)) {
        Column(Modifier.align(Alignment.Center).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
            PixelStandee(l, true, Modifier.size(110.dp, 136.dp).graphicsLayer { scaleX = .8f + .2f * t.value; scaleY = .8f + .2f * t.value })
            Text("Kabut terangkat!", fontFamily = Fraunces, fontWeight = FontWeight.Bold, fontSize = 32.sp, color = Ink, textAlign = TextAlign.Center)
            Text("Kec. $kecamatan terbuka di peta", fontSize = 15.sp, color = Green)
        }
        // Two vellum halves with a torn edge slide apart.
        Canvas(Modifier.fillMaxSize()) {
            val shift = size.width * .6f * t.value
            val teeth = 14
            fun half(left: Boolean): Path = Path().apply {
                val mid = size.width / 2
                if (left) { moveTo(-shift, 0f); lineTo(mid - shift, 0f) } else { moveTo(size.width + shift, 0f); lineTo(mid + shift, 0f) }
                for (i in 1..teeth) {
                    val y = size.height * i / teeth
                    val jag = (if (i % 2 == 0) 18f else -18f) + (if (i % 3 == 0) 10f else 0f)
                    lineTo(mid + jag + if (left) -shift else shift, y)
                }
                if (left) { lineTo(-shift, size.height) } else { lineTo(size.width + shift, size.height) }
                close()
            }
            listOf(true, false).forEach { left ->
                drawPath(half(left), Vellum.copy(alpha = .97f))
                drawPath(half(left), Ink.copy(alpha = .25f), style = androidx.compose.ui.graphics.drawscope.Stroke(3f))
            }
        }
    }
}

private val REVEAL_GLITTER = List(18) { i ->
    Triple(Offset(((i * 53 + 17) % 89) / 89f, ((i * 37 + 29) % 83) / 83f), (6f + (i % 5) * 1.8f) to (i * 1.1f), i % 2 == 0)
}

@Composable private fun Reveal(content: DemoContent, captured: CapturedCard, l: Landmark, onSlam: () -> Unit) {
    val tier = cardTier(captured.card.stampVariant)
    val animate = remember { motionOn() }
    val spin = rememberInfiniteTransition(label = "rays").animateFloat(0f, 360f, infiniteRepeatable(tween(14000, easing = LinearEasing)), label = "r")
    val card = remember { Animatable(0.3f) }
    val stamp = remember { Animatable(3.2f) }
    val fall = rememberInfiniteTransition(label = "confetti").animateFloat(0f, 1f, infiniteRepeatable(tween(2600, easing = LinearEasing)), label = "c")
    val confetti = remember { List(26) { Triple(Random.nextFloat(), Random.nextFloat(), Random.nextInt(4)) } }
    var slamElapsedMs by remember { mutableLongStateOf(-1L) }
    LaunchedEffect(Unit) {
        Sfx.play(Sfx.Cue.CARD_REVEAL, if (tier == 2) 1.1f else 1f)
        launch { card.animateTo(1f, spring(dampingRatio = .55f, stiffness = 260f)) }
        delay(900); stamp.animateTo(1f, tween(260, easing = FastOutLinearInEasing)); Sfx.play(Sfx.Cue.CARD_SLAM); onSlam()
        if (animate) {
            val totalMs = 1600L + RevealJuice.glitterMs(tier)
            val startNanos = withFrameNanos { it }
            slamElapsedMs = 0L
            while (true) {
                val ms = (withFrameNanos { it } - startNanos) / 1_000_000L
                slamElapsedMs = ms
                if (ms >= totalMs) break
            }
        }
    }
    Box(Modifier.fillMaxSize().background(Ink)) {
        Canvas(Modifier.fillMaxSize()) {
            val c = Offset(size.width / 2, size.height * .5f); val r = size.maxDimension
            for (i in 0 until 16) {
                val a = Math.toRadians((spin.value + i * 22.5).toDouble()); val b = Math.toRadians((spin.value + i * 22.5 + 9).toDouble())
                drawPath(Path().apply { moveTo(c.x, c.y); lineTo(c.x + r * cos(a).toFloat(), c.y + r * sin(a).toFloat()); lineTo(c.x + r * cos(b).toFloat(), c.y + r * sin(b).toFloat()); close() },
                    Gold.copy(alpha = .16f))
            }
            // Confetti only in the side bands, so it never covers the title or the card.
            confetti.forEach { (x, phase, col) ->
                val px = if (x < .5f) x * size.width * .36f else size.width * (.64f + (x - .5f) * .72f)
                val py = ((fall.value + phase) % 1f) * size.height
                drawRect(listOf(Red, Gold, AirBlue, Cream)[col], Offset(px, py), Size(10f, 16f))
            }
        }
        Column(Modifier.fillMaxSize().graphicsLayer {
            if (animate) {
                val (sx, sy) = RevealJuice.shake(slamElapsedMs)
                translationX = sx.dp.toPx()
                translationY = sy.dp.toPx()
            }
        }.statusBarsPadding().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(36.dp))
            Text("LANDMARK TERTANGKAP", color = Gold, fontWeight = FontWeight.Bold, fontSize = 13.sp, letterSpacing = 3.sp)
            Text(l.name, fontFamily = Fraunces, fontWeight = FontWeight.Bold, fontSize = 32.sp, color = Cream, textAlign = TextAlign.Center, lineHeight = 36.sp)
            Text("Kec. ${content.regions[l.kecamatanId]!!.name}", color = Cream.copy(alpha = .75f), fontSize = 14.sp)
            Spacer(Modifier.height(28.dp))
            Box(Modifier.fillMaxWidth().graphicsLayer { scaleX = card.value; scaleY = card.value; rotationZ = (1 - card.value) * -14f }) {
                Box {
                    CardFace(content, captured, l, back = false)
                    if (animate) {
                        Canvas(Modifier.matchParentSize().clip(RoundedCornerShape(10.dp))) {
                            val ms = slamElapsedMs
                            if (ms < 0L) return@Canvas
                            val sweepTotalMs = RevealJuice.sweeps(tier) * RevealJuice.SWEEP_MS
                            if (ms < sweepTotalMs) {
                                val p = (ms % RevealJuice.SWEEP_MS) / RevealJuice.SWEEP_MS.toFloat()
                                val cx = RevealJuice.sweepX(p) * size.width
                                val cy = size.height * .5f
                                val half = size.width * .11f
                                val rad = Math.toRadians(20.0)
                                val nx = cos(rad).toFloat() * half
                                val ny = sin(rad).toFloat() * half
                                drawRect(Brush.linearGradient(
                                    listOf(Color.Transparent, Color.White.copy(alpha = .45f), Color.Transparent),
                                    Offset(cx - nx, cy - ny),
                                    Offset(cx + nx, cy + ny)
                                ))
                            }
                            val glitterTotalMs = RevealJuice.glitterMs(tier).toLong()
                            if (glitterTotalMs > 0L && ms < glitterTotalMs) {
                                val t = ms / 1000f
                                val dot = 3.dp.toPx()
                                REVEAL_GLITTER.forEach { (pos, timing, gold) ->
                                    val a = abs(sin(t * timing.first + timing.second))
                                    drawRect((if (gold) Gold else Color.White).copy(alpha = a), Offset(pos.x * size.width, pos.y * size.height), Size(dot, dot))
                                }
                            }
                        }
                    }
                }
                if (animate) {
                    Canvas(Modifier.matchParentSize()) {
                        val ms = slamElapsedMs
                        if (ms !in 0L until RevealJuice.DUST_MS) return@Canvas
                        val p = ms / RevealJuice.DUST_MS.toFloat()
                        val originX = size.width - 33.dp.toPx()
                        val originY = 21.dp.toPx()
                        val sq = 6.dp.toPx()
                        for (i in 0 until RevealJuice.DUST_COUNT) {
                            val (dx, dy, a) = RevealJuice.dust(i, p)
                            val sx = round(dx / 2f) * 2f
                            val sy = round(dy / 2f) * 2f
                            drawRect(Cream.copy(alpha = a), Offset(originX + sx.dp.toPx() - sq / 2f, originY + sy.dp.toPx() - sq / 2f), Size(sq, sq))
                        }
                    }
                }
                Box(Modifier.align(Alignment.TopEnd).offset(x = 6.dp, y = (-18).dp).graphicsLayer { scaleX = stamp.value; scaleY = stamp.value; alpha = if (stamp.value > 3f) 0f else 1f }) {
                    PostalStampBadge(content, captured.card, l)
                }
            }
            Spacer(Modifier.height(22.dp))
            Text("★ Kartu ${Progress.stampTier(captured.card.stampVariant)}" + listOf("", " · kilau", " · holo")[tier],
                Modifier.background(Gold, RoundedCornerShape(50)).padding(horizontal = 14.dp, vertical = 8.dp), fontWeight = FontWeight.Bold, color = Ink)
            Spacer(Modifier.weight(1f))
            Text("Ketuk untuk melihat kartu", color = Cream.copy(alpha = .6f), fontSize = 12.sp)
        }
    }
}

@Composable private fun PostalStampBadge(content: DemoContent, card: Postcard, l: Landmark) {
    PostalStamp(l, albumNumber(content, l), card.stampVariant, card.createdAt, Modifier.rotate(12f).width(78.dp))
}

@Composable private fun Inspect(content: DemoContent, captured: CapturedCard, l: Landmark, onNote: (String) -> Unit, onAlbum: () -> Unit, onExplore: () -> Unit) {
    var sending by remember(l.id) { mutableStateOf(false) }
    var delivered by remember(l.id) { mutableStateOf(false) }
    val flight = remember { Animatable(0f) }
    var cardCenter by remember { mutableStateOf<Offset?>(null) }
    var albumCenter by remember { mutableStateOf<Offset?>(null) }
    val openAlbum by rememberUpdatedState(onAlbum)
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(sending, lifecycle) {
        if (sending) lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            flight.animateTo(1f, tween(500, easing = FastOutSlowInEasing))
            if (!delivered) { delivered = true; openAlbum() }
        }
    }
    Column(Modifier.fillMaxSize().background(Ink).statusBarsPadding().navigationBarsPadding().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Putar kartu", fontFamily = Fraunces, fontWeight = FontWeight.Bold, fontSize = 28.sp, color = Cream)
        Text("Seret ke mana saja · lepas = menetap di sisi terdekat", color = Cream.copy(alpha = .7f), fontSize = 13.sp)
        Box(Modifier.weight(1f).fillMaxWidth().onGloballyPositioned { cardCenter = it.boundsInRoot().center }) {
            CardInspector(content, captured, l, Modifier.fillMaxSize().graphicsLayer {
                val p = flight.value
                val delta = (albumCenter ?: Offset.Zero) - (cardCenter ?: Offset.Zero)
                translationX = delta.x * p
                translationY = delta.y * p
                scaleX = 1f - .92f * p; scaleY = scaleX
                alpha = 1f - p * p
                rotationZ = -8f * sin(p * Math.PI.toFloat())
            })
        }
        NoteButton(captured.card, onNote, enabled = !sending)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PostalAction("Lihat di Album", Modifier.weight(1f)
                .onGloballyPositioned { albumCenter = it.boundsInRoot().center }, enabled = !sending, action = {
                    if (motionOn() && cardCenter != null && albumCenter != null) sending = true else onAlbum()
                })
            PostalAction("Lanjut jelajah", Modifier.weight(1f), enabled = !sending, color = Gold, action = onExplore)
        }
    }
}

/** A postcard you can turn freely on both axes by dragging; it rests on the nearest side on release, double-tap flips it. */
@Composable
fun CardInspector(content: DemoContent, captured: CapturedCard, l: Landmark, modifier: Modifier = Modifier) {
    val rx = remember { Animatable(0f) }
    val ry = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val rest = spring<Float>(dampingRatio = .6f, stiffness = 120f)
    val settle = {
        scope.launch { rx.animateTo(CardPose.settle(rx.value), rest) }
        scope.launch { ry.animateTo(CardPose.settle(ry.value), rest) }
    }
    val idle = rememberInfiniteTransition(label = "idle").animateFloat(-4f, 4f, infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "w")
    val resting = !rx.isRunning && !ry.isRunning && rx.value % 180f == 0f && ry.value % 180f == 0f
    val wobble = if (motionOn() && resting) idle.value else 0f
    Box(modifier.fillMaxWidth().pointerInput(Unit) {
        detectDragGestures(onDragEnd = { settle() }, onDragCancel = { settle() }) { change, d ->
            change.consume()
            scope.launch { rx.snapTo(rx.value - d.y * .4f) }
            scope.launch { ry.snapTo(ry.value + d.x * .4f) }
        }
    }.pointerInput(Unit) {
        detectTapGestures(onDoubleTap = { Sfx.play(Sfx.Cue.ALBUM_FLIP); scope.launch { ry.animateTo(CardPose.settle(ry.value) + 180f, spring(dampingRatio = .7f, stiffness = 180f)) } })
    }, contentAlignment = Alignment.Center) {
        val x = rx.value; val y = ry.value + wobble
        CardShadow(x, y, Modifier.matchParentSize())
        val (fx, fy) = CardPose.faceCorrection(x, y)
        Box(Modifier.graphicsLayer { rotationX = x; rotationY = y; cameraDistance = 14f * density }) {
            Box(Modifier.graphicsLayer { rotationX = fx; rotationY = fy }) {
                CardFace(content, captured, l, back = CardPose.showsBack(x, y), tilt = x to y)
            }
        }
    }
}

/** Soft contact shadow on the "table" under the card. It never rotates; it only narrows as the card turns edge-on. */
@Composable private fun CardShadow(rx: Float, ry: Float, modifier: Modifier) {
    Canvas(modifier) {
        val cardH = size.width / 1.42f
        val c = Offset(size.width / 2, size.height / 2 + cardH / 2 + 22.dp.toPx())
        val w = size.width * .82f * abs(cos(Math.toRadians(ry.toDouble()))).toFloat().coerceAtLeast(.18f)
        val h = 24.dp.toPx() * (.6f + .4f * abs(cos(Math.toRadians(rx.toDouble()))).toFloat())
        scale(1f, h / w, c) {
            drawCircle(Brush.radialGradient(listOf(Color.Black.copy(alpha = .5f), Color.Transparent), c, w / 2), w / 2, c)
        }
    }
}

@Composable fun CardFace(content: DemoContent, captured: CapturedCard, l: Landmark, back: Boolean, compact: Boolean = false, tilt: Pair<Float, Float> = 0f to 0f) {
    val chapter = content.chapter(captured.card.chapterId)
    val shape = RoundedCornerShape(10.dp)
    val tier = cardTier(captured.card.stampVariant)
    val kecamatan = content.regions[l.kecamatanId]!!.name
    val name = l.name.substringBefore(" (")
    // The foil is printed on the paper under the content; the photo sits in a solid window on top and keeps its colours.
    Column(Modifier.fillMaxWidth().aspectRatio(1.42f).clip(shape).background(PaperWhite, shape)
        .cardFoil(if (back) 0 else tier, tilt.first, tilt.second).border(2.dp, tierFrame(tier), shape)) {
        AirmailStripe(Modifier.fillMaxWidth().height(if (compact) 5.dp else 7.dp))
        if (!back) {
            Box(Modifier.weight(1f).padding(horizontal = if (compact) 6.dp else 10.dp, vertical = if (compact) 5.dp else 8.dp)) {
                CardPicture(captured.card, l, Modifier.fillMaxSize().background(PaperWhite).border(1.dp, Ink.copy(alpha = .6f)).padding(1.dp))
            }
            if (!compact) Row(Modifier.padding(start = 12.dp, end = 12.dp, bottom = 8.dp), verticalAlignment = Alignment.Bottom) {
                Column(Modifier.weight(1f)) {
                    Text(albumNumber(content, l), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Red, letterSpacing = 1.sp)
                    Text(name, fontFamily = Fraunces, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Kec. $kecamatan", fontSize = 10.sp, color = Green, maxLines = 1)
                    Text("${GameRules.tier(captured.card.stampVariant)} · dadu ${captured.roll ?: "–"}", Modifier.padding(top = 3.dp).background(Ink, RoundedCornerShape(50))
                        .padding(horizontal = 9.dp, vertical = 2.dp), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PaperWhite)
                }
            }
        } else {
            Row(Modifier.padding(start = 12.dp, end = 12.dp, top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("KARTU POS · TILAS", Modifier.weight(1f), fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Green, letterSpacing = 1.5.sp)
                Text(albumNumber(content, l), fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Red)
            }
            Row(Modifier.weight(1f).padding(horizontal = 12.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(Modifier.weight(1.35f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(chapter.title, fontFamily = Fraunces, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Red, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(l.blurb, fontSize = 9.sp, lineHeight = 12.sp, color = Ink, maxLines = 4, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.weight(1f))
                    NoteLines(captured.card.note)
                }
                Box(Modifier.width(1.dp).fillMaxHeight().background(Ink.copy(alpha = .2f)))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopEnd) { PostalStamp(l, albumNumber(content, l), captured.card.stampVariant, captured.card.createdAt) }
                    AddressLine("Kepada: Arsip Kota")
                    AddressLine("Surabaya · Kec. $kecamatan")
                    AddressLine(cardDate(captured.card.createdAt))
                }
            }
            // ADR-0006: where the evidence was taken, when it was recorded (older cards and debug runs may have none).
            val taken = captured.evidenceLat?.let { lat -> captured.evidenceLon?.let { lon -> GeoPoint(lat, lon).latLonText() } }
            Text(taken?.let { "Dipotret di $it" } ?: "Titik foto tidak tercatat",
                Modifier.padding(start = 12.dp, bottom = 5.dp), fontSize = 7.sp, color = Ink.copy(alpha = .55f))
        }
    }
}

/** The player's note in handwriting-like italics on ruled lines; empty lines invite one. */
@Composable private fun NoteLines(note: String?) {
    Box(Modifier.fillMaxWidth().height(38.dp)) {
        Canvas(Modifier.matchParentSize()) {
            for (i in 1..3) drawLine(Ink.copy(alpha = .18f), Offset(0f, size.height * i / 3f - 1f), Offset(size.width, size.height * i / 3f - 1f), 1f)
        }
        Text(note ?: "Catatan: …", fontFamily = Fraunces, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic, fontSize = 10.sp, lineHeight = 12.6.sp,
            color = if (note == null) Ink.copy(alpha = .35f) else AirBlue, maxLines = 3, overflow = TextOverflow.Ellipsis)
    }
}

@Composable private fun AddressLine(text: String) {
    Column {
        Text(text, fontSize = 9.sp, color = Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Box(Modifier.fillMaxWidth().height(1.dp).background(Ink.copy(alpha = .25f)))
    }
}

private fun cardDate(ms: Long): String = java.text.SimpleDateFormat("d MMMM yyyy", java.util.Locale("id", "ID")).format(java.util.Date(ms))

/** "Tulis catatan" opens a small dialog; saving writes the cleaned note to the card (blank clears it). */
@Composable fun NoteButton(card: Postcard, onSave: (String) -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    var open by remember { mutableStateOf(false) }
    androidx.compose.material3.OutlinedButton({ open = true }, modifier.heightIn(min = 48.dp), enabled = enabled) {
        Text(if (card.note == null) "✎ Tulis catatan" else "✎ Ubah catatan", color = Cream)
    }
    if (open) {
        var text by remember { mutableStateOf(card.note ?: "") }
        androidx.compose.material3.AlertDialog(onDismissRequest = { open = false },
            title = { Text("Catatan di kartu", fontFamily = Fraunces) },
            text = {
                androidx.compose.material3.OutlinedTextField(text, { text = it.take(CardNote.MAX) }, Modifier.fillMaxWidth(),
                    placeholder = { Text("Apa yang kamu lihat di sini?") },
                    supportingText = { Text("${text.length} / ${CardNote.MAX}") }, minLines = 2, maxLines = 4)
            },
            confirmButton = { androidx.compose.material3.TextButton({ onSave(text); open = false }) { Text("Simpan") } },
            dismissButton = { androidx.compose.material3.TextButton({ open = false }) { Text("Batal") } })
    }
}
