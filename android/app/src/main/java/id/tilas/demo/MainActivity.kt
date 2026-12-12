package id.tilas.demo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.tilas.demo.ui.*
import id.tilas.demo.ui.ar.EnvelopeScene

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        AppSettings.init(this)
        Sfx.init(this)
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = true
        setContent { PostalTheme {
            if (BuildConfig.DEMO) TilasApp()
            else Text("Tilas belum tersedia untuk produksi. Gunakan APK debug Demo untuk pengujian.")
        } }
    }
}

/** Map-first explorer. The map is home; dialogue, letter, capture and the Album open over it. */
@Composable fun TilasApp(vm: GameViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    val busy by vm.busy.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()
    val arrival by vm.arrival.collectAsStateWithLifecycle()
    val selected by vm.selected.collectAsStateWithLifecycle()
    val debugTools by vm.debugTools.collectAsStateWithLifecycle()
    val evidence by vm.evidence.collectAsStateWithLifecycle()
    val asks by vm.asks.collectAsStateWithLifecycle()
    val viewResult by vm.viewResult.collectAsStateWithLifecycle()
    val rankUp by vm.rankUp.collectAsStateWithLifecycle()
    val tera by vm.tera.collectAsStateWithLifecycle()
    val haptics by AppSettings.haptics.collectAsStateWithLifecycle()
    var guide by remember { mutableStateOf(false) }
    var route by rememberSaveable { mutableStateOf("map") }
    var albumOpen by rememberSaveable { mutableStateOf<String?>(null) }
    var camera by remember { mutableStateOf<CameraRequest?>(null) }
    var shakeDebug by remember { mutableStateOf("Sensor belum aktif") }
    val track = if (guide || route in CALM_ROUTES) "audio/theme_calm.ogg" else "audio/theme_map.ogg"
    ThemeMusic(track = track, allowed = route != "camera" && route != "view" && route != "envelope")
    val e = selected?.let { state.encounters[it] }

    // Phase changes drive the route: arriving opens the envelope scene, choosing a path opens the letter, resolving opens the capture.
    var last by remember { mutableStateOf<Pair<String?, String?>?>(null) }
    LaunchedEffect(selected, e?.phase) {
        val p = e?.phase
        val prev = last
        if (prev != null && prev.first == selected && prev.second != p) when (p) {
            Phase.ARRIVED.name -> if (route == "map") route = "envelope"
            Phase.OBSERVE.name -> if (route == "dialogue") route = "letter"
            Phase.CARD.name -> if (route == "letter") route = "capture"
        }
        last = selected to p
    }
    // Three shakes (sensor or button, counted together) roll the die; each one buzzes harder.
    val context = LocalContext.current
    var shakes by remember(selected, e?.phase) { mutableIntStateOf(0) }
    val addShake = {
        if (shakes < ShakeDetector.SHAKES) {
            shakes++
            shakeBuzz(context, shakes)
            Sfx.play(Sfx.Cue.SHAKE_RATTLE, rate = when (shakes) { 1 -> 1f; 2 -> 1.12f; else -> 1.25f })
            if (shakes == ShakeDetector.SHAKES) vm.roll()
        }
    }
    ObserveShake(route == "letter" && e?.phase == Phase.STAMP.name && e.roll == null && !busy && shakes < ShakeDetector.SHAKES, { shakeDebug = it }, addShake)
    BackHandler(route != "map") {
        route = when {
            route == "album" && albumOpen != null -> { albumOpen = null; route }
            route == "camera" -> "letter"
            route == "tera" -> { vm.closeTera(); "daily" }
            route == "daily" -> "map"
            else -> "map"
        }
    }

    if (!state.loaded) {
        Box(Modifier.fillMaxSize().background(Cream), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) { Postbird(Modifier.size(96.dp)); Text("Membuka meja pos…", color = Ink) }
        }
        return
    }
    val c = vm.content
    // Getaran off: every Compose haptic call becomes a no-op (shake buzz and map ticks check the setting themselves).
    CompositionLocalProvider(LocalHapticFeedback provides if (haptics) LocalHapticFeedback.current else NoHaptics) {
    Box(Modifier.fillMaxSize()) {
        // Position is collected inside HomeScreen so a GPS fix does not recompose the overlay screens.
        HomeScreen(c, state, selected, vm.position, arrival, busy, camera, { camera = it }, vm::select, vm::onFix, vm::teleport,
            onContinue = { id ->
                vm.select(id)
                route = when (state.encounters[id]?.phase) { Phase.OBSERVE.name, Phase.STAMP.name -> "letter"; else -> "envelope" }
            },
            onOpenCard = { id -> albumOpen = id; route = "album" },
            onAlbum = { albumOpen = null; route = "album" }, showSuggestions = route == "map",
            debugTools = debugTools, onToggleDebugTools = vm::toggleDebugTools, onSettings = { route = "settings" },
            onClearFog = vm::clearFog, onNewView = { id -> vm.select(id); route = "view" }, onDaily = { route = "daily" })
        AnimatedContent(route, transitionSpec = { routeTransition(initialState, targetState) }, label = "route") { r ->
            val id = selected
            // Overlay screens are drawn over the map in this Box, and a background alone lets taps through:
            // without this, tapping the envelope's "AR" label hit the map's settings gear underneath.
            Box(if (r == "map") Modifier else Modifier.fillMaxSize().pointerInput(Unit) { awaitPointerEventScope { while (true) awaitPointerEvent() } }) {
            when {
                r == "envelope" && id != null -> {
                    LaunchedEffect(id) { if (e?.phase == Phase.ARRIVED.name) vm.openLetter() }
                    EnvelopeScene(c.landmark(id), onOpen = { route = "dialogue" }) { route = "map" }
                }
                r == "dialogue" && id != null -> DialogueScreen(c, id, busy, if (vm.askEnabled) asks[id] ?: AskState() else null, { q -> vm.ask(id, q) }, vm::choose) { route = "map" }
                r == "letter" && id != null && e != null -> {
                    val l = c.landmark(id)
                    LetterStage(l, c.regions[l.kecamatanId]!!.name, e.phase, { route = "map" }) {
                        when (e.phase) {
                            Phase.OBSERVE.name -> Observation(c.chapter(e.chapterId), l, requireNotNull(e.path), busy, evidence, debugTools, vm::choose, { route = "camera" }, vm::sketch)
                            Phase.STAMP.name -> StampDesk(e, l, albumNumber(c, l), busy, shakeDebug.takeIf { debugTools }, shakes, addShake, vm::resolve)
                            else -> {}
                        }
                    }
                }
                r == "camera" && id != null && e?.phase == Phase.OBSERVE.name -> {
                    val pos by vm.position.collectAsStateWithLifecycle()
                    val l = c.landmark(id)
                    CameraObserve(
                        instruction = c.chapter(e.chapterId).prompt(requireNotNull(e.path)).instruction,
                        placeId = id,
                        landmark = l.point,
                        radiusM = l.radiusM,
                        position = pos,
                        doneSectors = emptySet(),
                        surveyMode = false,
                        busy = busy,
                        debug = debugTools,
                        onUse = { verdict, file, view, _ -> vm.usePhoto(verdict, requireNotNull(file), view); route = "letter" },
                        onClose = { route = "letter" },
                    )
                }
                r == "view" && id != null && state.cardFor(id) != null -> {
                    val pos by vm.position.collectAsStateWithLifecycle()
                    val l = c.landmark(id)
                    CameraObserve(
                        instruction = "Foto landmark dari sisi yang belum tercatat",
                        placeId = id,
                        landmark = l.point,
                        radiusM = l.radiusM,
                        position = pos,
                        doneSectors = state.sectorsFor(id),
                        surveyMode = true,
                        busy = busy,
                        debug = debugTools,
                        onUse = { _, _, view, fix -> if (view != null) vm.addView(view, fix); route = "map" },
                        onClose = { route = "map" },
                    )
                }
                r == "capture" && id != null && state.cardFor(id) != null -> CaptureScreen(c, state.cardFor(id)!!, state.capturedIds, onNote = { vm.saveNote(state.cardFor(id)!!.card.id, it) },
                    onAlbum = { albumOpen = id; route = "album" },
                    onExplore = {
                        val l = c.landmark(id)
                        val p = state.progress.firstOrNull { it.region.id == l.kecamatanId }
                        route = "map"
                        vm.select(null)
                        camera = if (p?.awaitingBlow == true) CameraRequest(c.regions[l.kecamatanId]!!.center, 14.2) else CameraRequest(l.point, FOCUS_ZOOM)
                    })
                r == "album" -> AlbumScreen(c, state, albumOpen, { albumOpen = it },
                    onLandmark = { lid -> vm.select(lid); camera = CameraRequest(c.landmark(lid).point, FOCUS_ZOOM); route = "map" }, onNote = vm::saveNote) { route = "map" }
                r == "daily" -> {
                    val pos by vm.position.collectAsStateWithLifecycle()
                    DailyScreen(
                        content = c,
                        state = state,
                        position = pos,
                        onFocus = { lid -> vm.select(lid); camera = CameraRequest(c.landmark(lid).point, FOCUS_ZOOM); route = "map" },
                        onTera = { row -> vm.openTera(row.date, row.slot); route = "tera" },
                        onClose = { route = "map" },
                    )
                }
                r == "tera" -> {
                    val t = tera
                    if (t == null) {
                        LaunchedEffect(Unit) { route = "daily" }
                    } else {
                        TeraScreen(c, state, t, busy, onRoll = vm::rollTera, onDone = { vm.closeTera(); route = "daily" })
                    }
                }
                r == "settings" -> SettingsScreen(busy, onGuide = { guide = true },
                    onReset = { vm.resetProgress(); albumOpen = null; route = "map"; camera = CameraRequest(c.catalog.center, HOME_ZOOM) }) { route = "map" }
                else -> Spacer(Modifier)
            }
            }
        }
        error?.let { msg ->
            Text(msg, Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(top = 64.dp, start = 16.dp, end = 16.dp)
                .background(Red, MaterialTheme.shapes.small).clickable { vm.clearError() }.padding(12.dp), color = PaperWhite)
        }
        if (guide) HowToPlay(c) { guide = false }
        viewResult?.let { res ->
            ViewResultDialog(
                result = res,
                doneSectors = state.sectorsFor(res.placeId) + res.sector,
                landmarkName = c.landmark(res.placeId).name,
                onClose = vm::clearViewResult,
            )
        }
        if (route == "map" && viewResult == null) {
            rankUp?.let { r -> RankUpDialog(r, state.rankProgress, onClose = vm::clearRankUp) }
        }
    }
    }
}

private val PAPER_ROUTES = setOf("envelope", "dialogue", "letter", "capture", "settings", "daily", "tera")
private val CALM_ROUTES = setOf("album", "dialogue", "letter", "daily", "tera")

private object NoHaptics : androidx.compose.ui.hapticfeedback.HapticFeedback {
    override fun performHapticFeedback(hapticFeedbackType: androidx.compose.ui.hapticfeedback.HapticFeedbackType) = Unit
}

/** Paper screens slide up onto the desk, the Album slides in from the side, the camera only fades. Short, one-shot. */
private fun routeTransition(from: String, to: String): ContentTransform {
    val fade = tween<Float>(220)
    val enter = tween<androidx.compose.ui.unit.IntOffset>(300, easing = FastOutSlowInEasing)
    val exit = tween<androidx.compose.ui.unit.IntOffset>(240)
    return when {
        from == "camera" || to == "camera" || from == "view" || to == "view" -> fadeIn(fade) togetherWith fadeOut(fade)
        to == "album" -> (slideInHorizontally(enter) { it / 3 } + fadeIn(fade)) togetherWith fadeOut(fade)
        from == "album" -> fadeIn(fade) togetherWith (slideOutHorizontally(exit) { it / 3 } + fadeOut(fade))
        to in PAPER_ROUTES -> (slideInVertically(enter) { it / 4 } + fadeIn(fade)) togetherWith fadeOut(fade)
        from in PAPER_ROUTES -> fadeIn(fade) togetherWith (slideOutVertically(exit) { it / 4 } + fadeOut(fade))
        else -> fadeIn(fade) togetherWith fadeOut(fade)
    }
}
