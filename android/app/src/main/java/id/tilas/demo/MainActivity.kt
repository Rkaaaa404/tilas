package id.tilas.demo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.core.view.WindowCompat
import id.tilas.demo.ui.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = true
        setContent { PostalTheme {
            if (BuildConfig.DEBUG) TilasApp()
            else Text("Tilas belum tersedia untuk produksi. Gunakan APK debug Demo untuk pengujian.")
        } }
    }
}

@Composable fun TilasApp(vm: GameViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    val busy by vm.busy.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()
    val arrival by vm.arrival.collectAsStateWithLifecycle()
    var page by rememberSaveable { mutableStateOf("game") }
    var backOfCard by rememberSaveable { mutableStateOf(false) }
    var shakeDebug by remember { mutableStateOf("Sensor belum aktif") }
    val c = vm.content
    val e = state.encounter
    val haptics = LocalHapticFeedback.current
    var previousRoll by remember { mutableStateOf(e?.roll) }
    LaunchedEffect(e?.roll) {
        if (previousRoll == null && e?.roll != null && page == "game" && e.phase == Phase.STAMP.name) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        previousRoll = e?.roll
    }
    ObserveShake(page == "game" && e?.phase == Phase.STAMP.name && e.roll == null && !busy, { shakeDebug = it }, vm::roll)
    BackHandler(page != "game") { page = "game" }
    PostalShell(page, e?.phase, state.cards.size, { page = it }, backOfCard) {
        if(error!=null) Text(error!!,color=MaterialTheme.colorScheme.error)
        if(!state.loaded) { CircularProgressIndicator(); Text("Membuka meja pos…") }
        else if(page=="location") { LocationPanel(); PostalAction("Kembali ke Demo",!busy) { page="game" } }
        else if(page=="album") Album(c,state.cards,busy,{backOfCard=false;page="card"},{page="game"})
        else {
            if(e!=null) JourneyProgress(e.phase)
            if(page=="map" || e?.phase in listOf(Phase.MAP.name,Phase.ARRIVED.name)) {
                DemoArrival(c,e,arrival,busy,vm::simulatePosition) {
                    page="game"
                    if(e==null) vm.start() else if(e.phase==Phase.ARRIVED.name) vm.open()
                }
            } else if(page=="card" || e?.phase==Phase.CARD.name) {
                val card=state.cards.firstOrNull()
                if(card==null) Text("Membaca kartu tersimpan…")
                else PostcardView(c,card,e?.roll,backOfCard,{backOfCard=!backOfCard},{page="map"})
            } else when(e?.phase) {
                null -> Welcome(busy,vm::start)
                Phase.ENVELOPE.name -> Envelope(c,busy,vm::choose)
                Phase.OBSERVE.name -> Observation(c,requireNotNull(e.path),busy,vm::choose,vm::sketch)
                Phase.STAMP.name -> StampDesk(e,busy,shakeDebug,vm::roll,vm::resolve)
            }
        }
    }
}
