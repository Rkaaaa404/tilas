package id.tilas.demo.ui

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.animation.core.spring
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.StateFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.clickable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.tilas.demo.*

/** 01 Peta: the tilted paper diorama is home; everything else opens on top of it. */
@Composable
fun HomeScreen(
    content: DemoContent, state: GameState, selected: String?, positionFlow: StateFlow<PositionFix?>, arrival: ArrivalStatus, busy: Boolean,
    camera: CameraRequest?, onCamera: (CameraRequest) -> Unit, onSelect: (String?) -> Unit, onFix: (PositionFix) -> Unit,
    onTeleport: () -> Unit, onContinue: (String) -> Unit, onOpenCard: (String) -> Unit, onAlbum: () -> Unit,
    showSuggestions: Boolean = true, debugTools: Boolean = false, onToggleDebugTools: () -> Unit = {}, onSettings: () -> Unit = {},
    onClearFog: (String) -> Unit = {}, onNewView: (String) -> Unit = {}, onDaily: () -> Unit = {},
) {
    val position by positionFlow.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var permissionVersion by remember { mutableIntStateOf(0) }
    var granted by remember { mutableStateOf(hasLocationPermission(context)) }
    var rationale by remember { mutableStateOf(false) }
    var region by remember { mutableStateOf<Region?>(null) }
    val request = arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        permissionVersion++; granted = hasLocationPermission(context)
    }
    fun askLocation() {
        if ((context as? Activity)?.shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_FINE_LOCATION) == true) rationale = true
        else launcher.launch(request)
    }
    var gpsStatus by remember { mutableStateOf<String?>(null) }
    ObservePosition(permissionVersion, onStatus = { gpsStatus = it }, onFix = onFix)

    val target = if (showSuggestions && selected == null) state.progress.firstOrNull { it.awaitingBlow } else null
    val targetId = target?.region?.id
    LaunchedEffect(targetId) { target?.let { onCamera(CameraRequest(it.region.center, 14.2)) } }

    val hasMicHardware = remember(context) { context.packageManager.hasSystemFeature(PackageManager.FEATURE_MICROPHONE) }
    var micGranted by remember { mutableStateOf(hasMicPermission(context)) }
    var micRequested by remember { mutableStateOf(false) }
    val micLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        micGranted = ok || hasMicPermission(context)
    }
    LaunchedEffect(target != null) {
        if (target != null && hasMicHardware && !micGranted && !micRequested) {
            micRequested = true
            micLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }
    val micActive = hasMicHardware && micGranted

    val haptics = LocalHapticFeedback.current
    var opened by remember { mutableStateOf<RegionProgress?>(null) }
    var debugToast by remember { mutableStateOf<Boolean?>(null) }
    var regionShown by remember { mutableStateOf(false) }
    LaunchedEffect(region?.id) {
        if (region != null) {
            regionShown = true
            kotlinx.coroutines.delay(2500)
            regionShown = false
        } else {
            regionShown = false
        }
    }
    LaunchedEffect(debugToast) { if (debugToast != null) { kotlinx.coroutines.delay(1600); debugToast = null } }
    LaunchedEffect(opened) {
        if (opened != null) {
            Sfx.play(Sfx.Cue.FOG_WHOOSH)
            haptics.performHapticFeedback(HapticFeedbackType.Confirm)
            kotlinx.coroutines.delay(250)
            Sfx.play(Sfx.Cue.FOG_CHIME)
            kotlinx.coroutines.delay(2350)
            opened = null
        }
    }

    val detector = remember(targetId) { BlowDetector() }
    var liftProgress by remember(targetId) { mutableFloatStateOf(0f) }
    var blowLevel by remember(targetId) { mutableFloatStateOf(0f) }
    var lastTickStep by remember(targetId) { mutableIntStateOf(0) }
    var completedId by remember(targetId) { mutableStateOf<String?>(null) }
    fun syncBlow() {
        val t = target ?: return
        val p = detector.progress
        liftProgress = p
        blowLevel = detector.level
        val step = (p * 10f).toInt()
        if (step > lastTickStep && !detector.done) {
            lastTickStep = step
            haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
        } else if (step < lastTickStep) {
            lastTickStep = step
        }
        if (detector.done && completedId != t.region.id) {
            completedId = t.region.id
            onClearFog(t.region.id)
            opened = t.copy(cleared = true)
        }
    }
    ObserveBlow(enabled = target != null && micActive && completedId != targetId) { db ->
        detector.sample(db)
        syncBlow()
    }

    val fogged = remember(state.progress, targetId) {
        state.progress.filter { it.fogged || it.awaitingBlow }.map { it.region.id }.toSet() - setOfNotNull(targetId)
    }
    val total = content.catalog.landmarks.size
    val animationsOn by AppSettings.animations.collectAsStateWithLifecycle()
    Box(Modifier.fillMaxSize().background(Cream)) {
        DioramaMap(content, fogged, state.capturedIds, fullCircle = state.fullCircleIds, selected, position, camera, onSelect, { region = it }, Modifier.fillMaxSize(),
            lift = targetId, liftProgress = liftProgress)
        if (target != null && animationsOn && motionOn()) {
            WindOverlay(blowLevel, liftProgress, Modifier.fillMaxSize())
        }
        // Cream vignette so the diorama reads as a paper sheet and the header stays legible.
        Box(Modifier.fillMaxWidth().height(150.dp).background(Brush.verticalGradient(listOf(Cream.copy(alpha = .95f), Cream.copy(alpha = 0f)))))
        Column(Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)).padding(horizontal = 16.dp, vertical = 10.dp)) {
            Row(
                Modifier.fillMaxWidth().heightIn(min = 48.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Tilas", fontFamily = Fraunces, fontWeight = FontWeight.Bold, fontSize = 28.sp, color = Red)
                // One semantic text, so TalkBack (and tests) read "1/44 landmark" while the digit animates.
                Row(
                    Modifier.padding(start = 10.dp).clearAndSetSemantics { text = AnnotatedString("${state.captured.size}/$total landmark") },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TickingCount(state.captured.size)
                    Text("/$total landmark", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Ink)
                }
                DebugToggleTarget(debugTools, { debugToast = !debugTools; onToggleDebugTools() }, Modifier.weight(1f))
                Box(
                    Modifier.size(48.dp)
                        .clip(CircleShape)
                        .clickable(role = Role.Button) { Sfx.play(Sfx.Cue.TAP); onSettings() }
                        .semantics { contentDescription = "Pengaturan" },
                    contentAlignment = Alignment.Center,
                ) {
                    Glyph("gear")
                }
            }
            // Sits right under the title: the 48 dp title row already leaves a little air.
            Row(Modifier.fillMaxWidth().offset(y = (-2).dp), verticalAlignment = Alignment.CenterVertically) {
                // Fog-lift payoff: a short pop, then it settles back into the normal region chip.
                AnimatedVisibility(opened != null, enter = scaleIn(spring(dampingRatio = .45f, stiffness = 400f), initialScale = .6f) + fadeIn(),
                    exit = fadeOut() + shrinkVertically()) {
                    val o = opened ?: return@AnimatedVisibility
                    PaperChip("Kec. ${o.region.name} terbuka · ${o.got}/${o.total}", color = Green, textColor = PaperWhite)
                }
                AnimatedVisibility(
                    opened == null && regionShown && region != null,
                    enter = fadeIn() + scaleIn(),
                    exit = fadeOut(),
                ) {
                    val r = region ?: return@AnimatedVisibility
                    val p = state.progress.firstOrNull { it.region.id == r.id }
                    PaperChip("Kec. ${r.name}" + when { p == null -> ""; !p.cleared -> " · berkabut"; else -> " · ${p.got}/${p.total}" },
                        color = if (p?.cleared == true) Green else FogInk, textColor = PaperWhite)
                }
                Spacer(Modifier.weight(1f))
                // Shown at once with a quick pop (a slow fade read as lag), on the right of the kecamatan row.
                AnimatedVisibility(debugToast != null,
                    enter = fadeIn(androidx.compose.animation.core.tween(50)) + scaleIn(spring(dampingRatio = .5f, stiffness = 900f), initialScale = .7f),
                    exit = fadeOut()) {
                    PaperChip(if (debugToast == true) "Mode debug aktif" else "Mode debug nonaktif", color = Ink, textColor = PaperWhite)
                }
            }
        }
        if (showSuggestions && selected == null) {
            if (target != null) {
                BlowPrompt(
                    region = target.region,
                    progress = liftProgress,
                    micState = if (micActive) MicState.ACTIVE else MicState.INACTIVE,
                    onGust = { detector.gust(); syncBlow() },
                    modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(start = 16.dp, end = 16.dp, bottom = 88.dp),
                )
            } else {
                ExploreTray(content.catalog.landmarks, state.capturedIds, position,
                    Modifier.align(Alignment.BottomStart).navigationBarsPadding().padding(start = 16.dp, end = 16.dp, bottom = 88.dp)) { id ->
                    onSelect(id)
                    onCamera(CameraRequest(content.landmark(id).point, FOCUS_ZOOM))
                }
            }
        }
        // Bottom controls: Album (left), Pusatkan (centre, with GPS dot), Surat Harian (right, with badge), and plain-text map credit underneath.
        val done = state.todayLetters.count { it.completedAt != null }
        val totalDaily = state.todayLetters.size
        val remaining = totalDaily - done
        val dailyDesc = if (state.todayLetters.isEmpty()) "Surat Harian"
            else "Surat Harian, $done dari $totalDaily selesai" + if (state.teraWaiting) ", Tera Ulang menunggu" else ""
        val fix = position
        val locateLabel = "Pusatkan peta · " + (fix?.let {
            "GPS ±${it.accuracyM.toInt()} m" + if (it.mock) " simulasi" else ""
        } ?: if (granted) "mencari GPS" else "lokasi mati")
        val gpsDotColor = when {
            fix != null && !fix.mock && fix.accuracyM <= 25 -> Color(0xFF5FB37A)
            fix != null -> Gold
            else -> FogInk
        }
        Column(
            Modifier.align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(bottom = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(22.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RoundPaperButton("Album", onClick = onAlbum) { Glyph("album") }
                Box {
                    RoundPaperButton(locateLabel, size = 64.dp, color = Red, onClick = {
                        if (!granted) askLocation()
                        onCamera(CameraRequest(position?.point ?: content.catalog.center, if (position != null) USER_ZOOM else HOME_ZOOM))
                    }) { Glyph("pusat", PaperWhite) }
                    Box(
                        Modifier.align(Alignment.TopEnd)
                            .size(14.dp)
                            .background(gpsDotColor, CircleShape)
                            .border(2.dp, PaperWhite, CircleShape),
                    )
                }
                Box {
                    RoundPaperButton(dailyDesc, onClick = onDaily) { Glyph("envelope") }
                    if (remaining > 0) {
                        Box(
                            Modifier.align(Alignment.TopEnd)
                                .offset(x = 4.dp, y = (-4).dp)
                                .size(20.dp)
                                .background(Red, CircleShape)
                                .border(2.dp, PaperWhite, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("$remaining", fontSize = 11.sp, lineHeight = 11.sp, fontWeight = FontWeight.Bold, color = PaperWhite)
                        }
                    } else if (state.teraWaiting) {
                        Box(
                            Modifier.align(Alignment.TopEnd)
                                .offset(x = 4.dp, y = (-4).dp)
                                .size(12.dp)
                                .background(Red, CircleShape)
                                .border(2.dp, PaperWhite, CircleShape),
                        )
                    }
                }
            }
        }
        AnimatedVisibility(selected != null, Modifier.align(Alignment.BottomCenter), enter = slideInVertically { it } + fadeIn(), exit = slideOutVertically { it } + fadeOut()) {
            val id = selected ?: return@AnimatedVisibility
            LandmarkSheet(content, content.landmark(id), state, position, arrival, gpsStatus, busy, granted, debugTools, ::askLocation,
                { onCamera(CameraRequest(content.landmark(id).point, FOCUS_ZOOM)) }, onTeleport, { onContinue(id) }, { onOpenCard(id) }, { onNewView(id) }, { onSelect(null) })
        }
    }
    val guideSeen by AppSettings.guideSeen.collectAsStateWithLifecycle()
    if (!guideSeen && showSuggestions) HowToPlay(content) { AppSettings.setGuideSeen(true) }
    if (rationale) AlertDialog(onDismissRequest = { rationale = false }, title = { Text("Lokasi untuk kedatangan") },
        text = { Text("Lokasi presisi mengukur jarakmu ke landmark. Pembacaan berhenti saat app ditinggalkan dan tidak dikirim ke server. Tanpa lokasi, kamu tetap bisa melihat peta dan Album.") },
        confirmButton = { TextButton(onClick = { rationale = false; launcher.launch(request) }) { Text("Lanjutkan") } },
        dismissButton = { TextButton(onClick = { rationale = false; context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))) }) { Text("Pengaturan izin") } })
}

/** 02 Lembar landmark. */
@Composable
private fun LandmarkSheet(
    content: DemoContent, l: Landmark, state: GameState, position: PositionFix?, arrival: ArrivalStatus, gpsStatus: String?, busy: Boolean, granted: Boolean,
    debugTools: Boolean,
    askLocation: () -> Unit, onFocus: () -> Unit, onTeleport: () -> Unit, onContinue: () -> Unit, onOpenCard: () -> Unit, onNewView: () -> Unit, onClose: () -> Unit,
) {
    val captured = l.id in state.capturedIds
    val phase = state.encounters[l.id]?.phase
    val region = content.regions[l.kecamatanId]!!
    val shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
    Column(Modifier.fillMaxWidth().paperShadow(shape, 8.dp).background(PaperWhite, shape).border(1.5.dp, Ink.copy(alpha = .4f), shape)
        .heightIn(max = androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp.dp * .72f)
        .navigationBarsPadding().verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("SURABAYA · KEC. ${region.name.uppercase()}", fontSize = 10.sp, letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold, color = Green)
                Text(if (captured) "Jejak dalam album" else "Sepucuk cerita menantimu", fontSize = 12.sp, color = Ink)
            }
            RoundPaperButton("Tutup detail landmark", size = 48.dp, onClick = onClose) { Glyph("close") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(88.dp, 104.dp).background(Cream, RoundedCornerShape(12.dp))
                .border(1.dp, Gold.copy(alpha = .45f), RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                LandmarkGreeting(l, captured, Modifier.size(80.dp, 96.dp), replayable = true, tilt = -4f)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(l.name, fontFamily = Fraunces, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = Ink, lineHeight = 26.sp)
                @OptIn(ExperimentalLayoutApi::class)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    PaperChip("Kec. ${region.name}", color = Green, textColor = PaperWhite)
                    PaperChip(l.category.name.replaceFirstChar { it.uppercase() })
                }
            }
        }
        Text(l.blurb, fontSize = 13.sp, lineHeight = 19.sp, color = Ink.copy(alpha = .85f))
        if (captured) {
            val card = state.cardFor(l.id)!!.card
            Text("Tertangkap · Kartu ${Progress.stampTier(card.stampVariant)}", fontWeight = FontWeight.Bold, color = Green)
            val sectors = state.sectorsFor(l.id)
            val n = sectors.size
            Row(
                Modifier.fillMaxWidth().background(Vellum.copy(alpha = .55f), RoundedCornerShape(10.dp)).padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MawarAngin(sectors, Modifier.size(56.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Sudut pandang $n/${ViewSector.COUNT}", fontWeight = FontWeight.Bold, color = Ink)
                    Text(
                        if (n < ViewSector.COUNT) "Berdiri di sisi lain landmark dan potret ke arahnya." else "Lingkar Penuh ✓",
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        color = if (n < ViewSector.COUNT) Ink.copy(alpha = .85f) else Green,
                        fontWeight = if (n < ViewSector.COUNT) FontWeight.Normal else FontWeight.SemiBold,
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                PostalAction("Foto sisi baru", Modifier.weight(1f), action = onNewView)
                OutlinedButton(onClick = onOpenCard, Modifier.heightIn(min = 52.dp)) { Text("Lihat kartu") }
            }
        } else if (phase != null && phase != Phase.MAP.name) {
            Text("Progres tersimpan. Foto hanya bisa diambil di lokasi.", fontSize = 13.sp, color = Green)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PostalAction(if (phase == Phase.ARRIVED.name) "Buka surat" else "Lanjutkan surat", Modifier.weight(1f), enabled = !busy, action = onContinue)
                OutlinedButton(onClick = onClose, Modifier.heightIn(min = 52.dp)) { Text("Tutup") }
            }
        } else {
            Column(Modifier.fillMaxWidth().background(Vellum.copy(alpha = .55f), RoundedCornerShape(10.dp)).padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (position == null) {
                    Text(if (granted) "Menunggu lokasi…" else "Mulai dari lokasimu", fontWeight = FontWeight.Bold, color = Ink)
                    Text(gpsStatus ?: if (debugTools) "Aktifkan lokasi untuk mengukur jarak, atau pakai Teleport (debug)." else "Aktifkan lokasi untuk mengukur jarak ke landmark.",
                        fontSize = 12.sp, lineHeight = 17.sp, color = Ink.copy(alpha = .85f))
                } else DistanceBar(arrival, l.radiusM, true, debugTools)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (!granted) PostalAction("Aktifkan lokasi", Modifier.weight(1f), action = askLocation)
                else OutlinedButton(onClick = onFocus, Modifier.weight(1f).heightIn(min = 52.dp), shape = RoundedCornerShape(8.dp)) { Text("Lihat di peta") }
                if (debugTools) Button(onClick = onTeleport, enabled = !busy, modifier = Modifier.weight(1f).heightIn(min = 52.dp), shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Ink)) { Text("Teleport · debug") }
            }
        }
    }
}

@Composable private fun DistanceBar(a: ArrivalStatus, radius: Double, hasFix: Boolean, debug: Boolean) {
    val d = a.distanceM
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row {
            Text(if (d == null || !hasFix) "Jarak belum diketahui" else if (d < 1000) "${d.toInt()} m lagi" else "%.1f km lagi".format(d / 1000),
                Modifier.weight(1f), fontWeight = FontWeight.Bold, color = Ink)
            Text("Radius ${radius.toInt()} m", fontSize = 12.sp, color = Ink.copy(alpha = .7f))
        }
        val frac = if (d == null) 0f else (1f - ((d - radius) / 1500.0).toFloat()).coerceIn(0.02f, 1f)
        Box(Modifier.fillMaxWidth().height(8.dp).background(Track, RoundedCornerShape(50))) {
            Box(Modifier.fillMaxWidth(frac).fillMaxHeight().background(if (d != null && d <= radius) Green else Red, RoundedCornerShape(50)))
        }
        Text(a.message + if (debug) " · ${a.count}/2 bacaan" else "", fontSize = 11.sp, color = Ink.copy(alpha = .7f))
    }
}


/** Tiny ink glyphs for the round buttons. */
@Composable fun Glyph(kind: String, color: androidx.compose.ui.graphics.Color = Ink) {
    Canvas(Modifier.size(24.dp)) {
        val s = 2.dp.toPx(); val w = size.width; val h = size.height
        when (kind) {
            "wilayah" -> { drawRect(color, Offset(w * .12f, h * .15f), Size(w * .76f, h * .7f), style = Stroke(s))
                drawLine(color, Offset(w * .4f, h * .15f), Offset(w * .4f, h * .85f), s); drawLine(color, Offset(w * .12f, h * .5f), Offset(w * .88f, h * .5f), s) }
            "pusat" -> { drawCircle(color, w * .3f, style = Stroke(s)); drawCircle(color, w * .09f)
                drawLine(color, Offset(w * .5f, 0f), Offset(w * .5f, h * .18f), s); drawLine(color, Offset(w * .5f, h * .82f), Offset(w * .5f, h), s)
                drawLine(color, Offset(0f, h * .5f), Offset(w * .18f, h * .5f), s); drawLine(color, Offset(w * .82f, h * .5f), Offset(w, h * .5f), s) }
            "album" -> { drawRect(color, Offset(w * .2f, h * .1f), Size(w * .62f, h * .8f), style = Stroke(s)); drawLine(color, Offset(w * .34f, h * .1f), Offset(w * .34f, h * .9f), s) }
            "back" -> { drawLine(color, Offset(w * .7f, h * .15f), Offset(w * .3f, h * .5f), s * 1.2f); drawLine(color, Offset(w * .3f, h * .5f), Offset(w * .7f, h * .85f), s * 1.2f) }
            "camera" -> { drawRect(color, Offset(w * .1f, h * .3f), Size(w * .8f, h * .55f), style = Stroke(s)); drawRect(color, Offset(w * .34f, h * .16f), Size(w * .32f, h * .14f))
                drawCircle(color, w * .16f, Offset(w * .5f, h * .575f), style = Stroke(s)) }
            "envelope" -> { drawRect(color, Offset(w * .08f, h * .22f), Size(w * .84f, h * .56f), style = Stroke(s))
                drawLine(color, Offset(w * .08f, h * .22f), Offset(w * .5f, h * .55f), s); drawLine(color, Offset(w * .92f, h * .22f), Offset(w * .5f, h * .55f), s) }
            "trash" -> { drawRect(color, Offset(w * .22f, h * .3f), Size(w * .56f, h * .6f), style = Stroke(s)); drawLine(color, Offset(w * .12f, h * .22f), Offset(w * .88f, h * .22f), s)
                drawRect(color, Offset(w * .38f, h * .1f), Size(w * .24f, h * .12f), style = Stroke(s))
                drawLine(color, Offset(w * .4f, h * .42f), Offset(w * .4f, h * .78f), s); drawLine(color, Offset(w * .6f, h * .42f), Offset(w * .6f, h * .78f), s) }
            "check" -> { drawLine(color, Offset(w * .18f, h * .52f), Offset(w * .42f, h * .76f), s * 1.4f); drawLine(color, Offset(w * .42f, h * .76f), Offset(w * .84f, h * .26f), s * 1.4f) }
            "close" -> { drawLine(color, Offset(w * .2f, h * .2f), Offset(w * .8f, h * .8f), s * 1.2f); drawLine(color, Offset(w * .8f, h * .2f), Offset(w * .2f, h * .8f), s * 1.2f) }
            // A cog: eight square teeth on a ring with a hole, so it never reads as a sun.
            "gear" -> {
                val cx = w / 2; val cy = h / 2; val outer = w * .47f; val inner = w * .34f
                fun pt(r: Float, deg: Double) = Offset(cx + r * kotlin.math.cos(Math.toRadians(deg)).toFloat(), cy + r * kotlin.math.sin(Math.toRadians(deg)).toFloat())
                val cog = androidx.compose.ui.graphics.Path()
                for (k in 0 until 8) {
                    val a = k * 45.0
                    listOf(pt(inner, a - 15), pt(outer, a - 10), pt(outer, a + 10), pt(inner, a + 15)).forEachIndexed { n, o ->
                        if (k == 0 && n == 0) cog.moveTo(o.x, o.y) else cog.lineTo(o.x, o.y)
                    }
                }
                cog.close()
                drawPath(cog, color, style = Stroke(s, join = androidx.compose.ui.graphics.StrokeJoin.Round))
                drawCircle(color, w * .13f, style = Stroke(s))
            }
            "search" -> { drawCircle(color, w * .26f, Offset(w * .42f, h * .42f), style = Stroke(s)); drawLine(color, Offset(w * .62f, h * .62f), Offset(w * .88f, h * .88f), s * 1.3f) }
        }
    }
}

/** Invisible top-centre target: three quick taps switch the Demo debug tools (Teleport, shake readout) on or off. */
@Composable private fun DebugToggleTarget(on: Boolean, onToggle: () -> Unit, modifier: Modifier) {
    val haptics = LocalHapticFeedback.current
    val toggle by rememberUpdatedState(onToggle)
    Box(modifier.height(48.dp).testTag("debug-toggle").pointerInput(Unit) {
        var taps = 0; var last = 0L
        detectTapGestures { _ ->
            val now = System.currentTimeMillis()
            taps = if (now - last <= 600) taps + 1 else 1
            last = now
            if (taps == 3) { taps = 0; haptics.performHapticFeedback(HapticFeedbackType.LongPress); toggle() }
        }
    })
}

/** The capture counter: a new number slides up into place; reduce-motion swaps it instantly. */
@Composable private fun TickingCount(n: Int) {
    AnimatedContent(n, transitionSpec = {
        (slideInVertically(spring(dampingRatio = .6f, stiffness = 500f)) { it } + fadeIn()) togetherWith (slideOutVertically { -it } + fadeOut())
    }, label = "count") { v -> Text("$v", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Ink) }
}
