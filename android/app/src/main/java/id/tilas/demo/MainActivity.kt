package id.tilas.demo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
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
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = true
        setContent { PostalTheme {
            if (BuildConfig.DEBUG) TilasApp()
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
    val position by vm.position.collectAsStateWithLifecycle()
    var route by rememberSaveable { mutableStateOf("map") }
    var albumOpen by rememberSaveable { mutableStateOf<String?>(null) }
    var camera by remember { mutableStateOf<CameraRequest?>(null) }
    var shakeDebug by remember { mutableStateOf("Sensor belum aktif") }
    val c = vm.content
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
            if (shakes == ShakeDetector.SHAKES) vm.roll()
        }
    }
    ObserveShake(route == "letter" && e?.phase == Phase.STAMP.name && e.roll == null && !busy && shakes < ShakeDetector.SHAKES, { shakeDebug = it }, addShake)
    BackHandler(route != "map") { route = when { route == "album" && albumOpen != null -> { albumOpen = null; route }; route == "camera" -> "letter"; else -> "map" } }

    if (!state.loaded) {
        Box(Modifier.fillMaxSize().background(Cream), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) { Postbird(Modifier.size(96.dp)); Text("Membuka meja pos…", color = Ink) }
        }
        return
    }
    Box(Modifier.fillMaxSize()) {
        HomeScreen(c, state, selected, position, arrival, busy, camera, { camera = it }, vm::select, vm::onFix, vm::teleport,
            onContinue = { id ->
                vm.select(id)
                route = when (state.encounters[id]?.phase) { Phase.OBSERVE.name, Phase.STAMP.name -> "letter"; else -> "envelope" }
            },
            onOpenCard = { id -> albumOpen = id; route = "album" },
            onAlbum = { albumOpen = null; route = "album" }, showSuggestions = route == "map")
        AnimatedContent(route, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "route") { r ->
            val id = selected
            when {
                r == "envelope" && id != null -> {
                    LaunchedEffect(id) { if (e?.phase == Phase.ARRIVED.name) vm.openLetter() }
                    EnvelopeScene(c.landmark(id), onOpen = { route = "dialogue" }) { route = "map" }
                }
                r == "dialogue" && id != null -> DialogueScreen(c, id, busy, vm::choose) { route = "map" }
                r == "letter" && id != null && e != null -> {
                    val l = c.landmark(id)
                    LetterStage(l, c.regions[l.kecamatanId]!!.name, e.phase, { route = "map" }) {
                        when (e.phase) {
                            Phase.OBSERVE.name -> Observation(c.chapter(e.chapterId), requireNotNull(e.path), busy, vm::choose, { route = "camera" }, vm::sketch)
                            Phase.STAMP.name -> StampDesk(e, busy, shakeDebug, shakes, addShake, vm::resolve)
                            else -> {}
                        }
                    }
                }
                r == "camera" && id != null && e?.phase == Phase.OBSERVE.name -> CameraObserve(c.chapter(e.chapterId).prompt(requireNotNull(e.path)), id, busy,
                    onUse = { verdict, file -> vm.usePhoto(verdict, file); route = "letter" }) { route = "letter" }
                r == "capture" && id != null && state.cardFor(id) != null -> CaptureScreen(c, state.cardFor(id)!!, state.capturedIds, onNote = { vm.saveNote(state.cardFor(id)!!.card.id, it) },
                    onAlbum = { albumOpen = id; route = "album" },
                    onExplore = { route = "map"; vm.select(null); camera = CameraRequest(c.regions[c.landmark(id).kecamatanId]!!.center, 14.2) })
                r == "album" -> AlbumScreen(c, state, albumOpen, { albumOpen = it },
                    onLandmark = { lid -> vm.select(lid); camera = CameraRequest(c.landmark(lid).point, FOCUS_ZOOM); route = "map" }, onNote = vm::saveNote) { route = "map" }
                else -> Spacer(Modifier)
            }
        }
        error?.let { msg ->
            Text(msg, Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(top = 64.dp, start = 16.dp, end = 16.dp)
                .background(Red, MaterialTheme.shapes.small).clickable { vm.clearError() }.padding(12.dp), color = PaperWhite)
        }
    }
}
