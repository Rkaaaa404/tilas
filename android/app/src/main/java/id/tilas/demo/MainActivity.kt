package id.tilas.demo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.core.view.WindowCompat
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType

private val Ink = Color(0xFF20333D)
private val Cream = Color(0xFFF4E8CE)
private val Red = Color(0xFFA23A35)
private val Green = Color(0xFF49766B)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = true
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = Red, secondary = Green, background = Cream, surface = Color(0xFFFFF8E9), onBackground = Ink, onSurface = Ink)) {
                if (BuildConfig.DEBUG) TilasApp()
                else Text("Tilas belum tersedia untuk produksi. Gunakan APK debug Demo untuk pengujian.")
            }
        }
    }
}

@Composable
fun TilasApp(vm: GameViewModel = viewModel()) {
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
    Surface(modifier = Modifier.fillMaxSize(), color = Cream) {
        Column(Modifier.safeDrawingPadding().verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Text("TILAS / KANTOR POS HALIMUN", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            Surface(color = Green, shape = RoundedCornerShape(6.dp)) {
                Text(if (page == "location") "PETA OSM · GPS PERANGKAT" else "DEMO · SURABAYA · OFFLINE", Modifier.padding(horizontal = 12.dp, vertical = 6.dp), color = Color.White, style = MaterialTheme.typography.labelMedium)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = { page = "map" }) { Text("Peta Demo") }
                TextButton(onClick = { page = "album" }) { Text("Album (${state.cards.size})") }
            }
            TextButton(onClick = { page = "location" }) { Text("Peta & GPS nyata") }
            if (error != null) Text(error!!, color = Red)
            if (!state.loaded) {
                CircularProgressIndicator()
                Text("Membuka meja pos…")
            } else if (page == "location") {
                LocationPanel()
                Action("Kembali ke Demo", !busy) { page = "game" }
            } else if (page == "album") {
                Heading("Album perjalanan")
                Text("Koleksi Demo tersimpan di perangkat ini. Menghapus data atau mencopot aplikasi akan menghapus koleksi.")
                if (state.cards.isEmpty()) {
                    Paper { Text("Belum ada kartu. Selesaikan surat pertama untuk mengisi album.") }
                }
                state.cards.forEach { card ->
                    Paper {
                        Text(c.title, style = MaterialTheme.typography.titleLarge)
                        Text("${c.prompt(card.path).stamp} · ${card.stampVariant}")
                        Text("Jejak sketsa · Demo")
                        Action("Baca kartu", !busy) { backOfCard = false; page = "card" }
                    }
                }
                Action("Kembali ke surat", !busy) { page = "game" }
            } else if (page == "map" || (page == "game" && e?.phase in listOf(Phase.MAP.name, Phase.ARRIVED.name))) {
                Heading("Sepucuk surat,\nsatu jejak kota.")
                DemoMap()
                Paper {
                    Text("01 / ${c.title}", style = MaterialTheme.typography.labelLarge, color = Red)
                    Text(c.placeName, style = MaterialTheme.typography.titleLarge)
                    Text(c.accessNote)
                    Text("Simulasi kedatangan • GPS tidak digunakan", color = Green)
                    if (e?.phase in listOf(Phase.MAP.name, Phase.ARRIVED.name)) {
                        Text(if (e?.phase == Phase.ARRIVED.name) "Kedatangan Demo tersimpan • surat tetap terbuka meski keluar radius" else arrival.message)
                        Text("Radius 50 m • jarak ${arrival.distanceM?.toInt() ?: "—"} m • akurasi ${arrival.accuracyM?.toInt() ?: "—"} m • ${arrival.count}/2 bacaan", style = MaterialTheme.typography.bodySmall)
                        OutlinedButton(onClick = { vm.simulatePosition("outside") }, enabled = !busy) { Text("Bacaan di luar (Demo)") }
                        OutlinedButton(onClick = { vm.simulatePosition("poor") }, enabled = !busy) { Text("Akurasi buruk (Demo)") }
                        OutlinedButton(onClick = { vm.simulatePosition("inside") }, enabled = !busy) { Text("Bacaan di dalam (Demo)") }
                    }
                    Action(if (e == null) "Ambil surat pertama" else if (e.phase in listOf(Phase.MAP.name, Phase.ARRIVED.name)) "Buka surat" else if (e.phase == Phase.CARD.name) "Lihat kartu tersimpan" else "Lanjutkan surat", !busy && e?.phase != Phase.MAP.name) {
                        page = "game"
                        if (e == null) vm.start() else if (e.phase == Phase.ARRIVED.name) vm.open()
                    }
                }
                Text("02 / Dua Bayang di Satu Kota\nBab kedua belum tersedia pada M2.", style = MaterialTheme.typography.bodySmall)
            } else if (page == "card" || e?.phase == Phase.CARD.name) {
                val card = state.cards.firstOrNull()
                if (card == null) Text("Membaca kartu tersimpan…") else {
                    Heading(if (backOfCard) "Cerita di baliknya." else "Surat telah sampai.")
                    Paper {
                        Text("KARTU POS / DEMO", style = MaterialTheme.typography.labelLarge, color = Red)
                        if (!backOfCard) {
                            Sketch(c.prompt(card.path).sketch)
                            Text(c.placeName, style = MaterialTheme.typography.headlineSmall, fontFamily = FontFamily.Serif)
                            Stamp(c.prompt(card.path).stamp, card.stampVariant)
                            Text("Dadu ${e?.roll} · lokal · jejak sketsa")
                        } else {
                            Text(c.title, style = MaterialTheme.typography.titleLarge)
                            Text(card.observation)
                            Text("Jenis jejak: sketsa Demo. Ini bukan bukti kunjungan lapangan.", color = Green)
                            Text(c.story)
                            HorizontalDivider()
                            Text("Sumber & status kurasi", fontWeight = FontWeight.Bold)
                            c.sources.forEach { Text(it, style = MaterialTheme.typography.bodySmall) }
                        }
                    }
                    Action(if (backOfCard) "Lihat depan" else "Balik kartu", true) { backOfCard = !backOfCard }
                    Text("Tersimpan di album Demo • dapat dibaca lagi setelah aplikasi ditutup.", style = MaterialTheme.typography.bodySmall)
                    OutlinedButton(onClick = { page = "map" }, modifier = Modifier.fillMaxWidth()) { Text("Kembali ke peta") }
                }
            } else when (e?.phase) {
                null -> {
                    Heading("Ada cerita\nyang menunggu\ndiantar.")
                    Sketch("pillar")
                    Text("Jadilah Lelana. Pilih satu jejak, lengkapi surat, lalu bawa pulang sebuah kartu pos.")
                    Text("M2 · satu surat Demo offline. GPS nyata tersedia terpisah; kamera dan AR belum tersedia.", style = MaterialTheme.typography.bodySmall)
                    Action("Ambil surat pertama", !busy, vm::start)
                }
                Phase.ENVELOPE.name -> {
                    Heading(c.title)
                    Paper { Text("SURAT 01 / PENERIMA: SURABAYA", color = Red); Text(c.narration) }
                    Text("Apa yang ingin kamu simpan?", style = MaterialTheme.typography.titleMedium)
                    c.prompts.forEach { p -> Action("${p.label} · Cap ${p.stamp}", !busy) { vm.choose(p.id) } }
                }
                Phase.OBSERVE.name -> {
                    val p = c.prompt(requireNotNull(e.path))
                    Heading("Amati satu detail.")
                    Text(p.instruction)
                    Paper { Sketch(p.sketch); Text("Sketsa Demo · ${p.stamp}", color = Red); Text(p.observation) }
                    Action("Gunakan sketsa ini", !busy, vm::sketch)
                    c.prompts.filter { it.id != p.id }.forEach { other ->
                        OutlinedButton(onClick = { vm.choose(other.id) }, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text("Ganti: ${other.label}") }
                    }
                }
                Phase.STAMP.name -> {
                    Heading("Tinggal satu cap.")
                    Text("Halimun menempel di amplop. Kocok HP atau ketuk dadu untuk menentukan rupa cap; semua hasil bernilai sama.")
                    if (e.roll == null) Text(shakeDebug, style = MaterialTheme.typography.bodySmall)
                    Paper {
                        Text(e.roll?.toString() ?: "?", style = MaterialTheme.typography.displayLarge, color = Red)
                        Text(e.roll?.let { GameRules.variant(it) } ?: "Dadu lokal • sekali per surat")
                    }
                    if (e.roll == null) Action("Lempar dadu", !busy, vm::roll)
                    else {
                        Text("Hasil sudah disimpan. Membuka ulang aplikasi tidak melempar lagi.")
                        Action("Cap & kirim surat", !busy, vm::resolve)
                    }
                }
            }
            Text("Kantor Pos Halimun / M2\nIlustrasi placeholder · titik interaksi live menunggu survei", style = MaterialTheme.typography.labelSmall, color = Ink.copy(alpha = .7f))
        }
    }
}

@Composable
private fun Heading(text: String) = Text(text, style = MaterialTheme.typography.headlineLarge, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold)

@Composable
private fun Action(text: String, enabled: Boolean, action: () -> Unit) {
    Button(onClick = action, enabled = enabled, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp), shape = RoundedCornerShape(10.dp)) { Text(text) }
}

@Composable
private fun Paper(content: @Composable ColumnScope.() -> Unit) {
    Surface(shape = RoundedCornerShape(16.dp), color = Color(0xFFFFF8E9), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp), content = content)
    }
}

@Composable
private fun DemoMap() {
    Column(Modifier.background(Color(0xFFDCE3D2), RoundedCornerShape(16.dp)).padding(16.dp)) {
        Text("SURABAYA / DIAGRAM DEMO", color = Green, style = MaterialTheme.typography.labelLarge)
        Canvas(Modifier.fillMaxWidth().height(120.dp).semantics { contentDescription = "Diagram ilustratif: titik surat Tugu Pahlawan. Bukan peta geografis." }) {
            val w = size.width; val h = size.height
            drawLine(Color(0xFFABCBC3), Offset(0f, h * .8f), Offset(w, h * .1f), 24.dp.toPx())
            drawLine(Cream, Offset(0f, h * .2f), Offset(w, h * .7f), 12.dp.toPx())
            drawCircle(Red, 16.dp.toPx(), Offset(w * .45f, h * .42f))
            drawCircle(Cream, 6.dp.toPx(), Offset(w * .45f, h * .42f))
        }
        Text("01  Tugu Pahlawan\nTitik simulasi tersedia", fontWeight = FontWeight.Bold, color = Ink)
    }
}

@Composable
private fun Sketch(kind: String) {
    Column {
        Canvas(Modifier.fillMaxWidth().height(150.dp).semantics { contentDescription = if (kind == "sign") "Sketsa papan tulisan Surabaya" else "Sketsa siluet monumen bergaris tegak" }) {
            val w = size.width; val h = size.height
            drawLine(Green, Offset(w * .1f, h * .9f), Offset(w * .9f, h * .9f), 3.dp.toPx())
            if (kind == "sign") {
                drawRect(Ink, Offset(w * .2f, h * .2f), Size(w * .6f, h * .4f))
                drawLine(Ink, Offset(w * .35f, h * .6f), Offset(w * .35f, h * .9f), 5.dp.toPx())
                drawLine(Ink, Offset(w * .65f, h * .6f), Offset(w * .65f, h * .9f), 5.dp.toPx())
                repeat(6) { i -> drawRect(Cream, Offset(w * (.26f + .085f * i), h * .32f), Size(w * .04f, h * .12f)) }
            } else {
                val silhouette = Path().apply {
                    moveTo(w * .5f, h * .08f); lineTo(w * .57f, h * .75f)
                    lineTo(w * .66f, h * .82f); lineTo(w * .66f, h * .9f)
                    lineTo(w * .34f, h * .9f); lineTo(w * .34f, h * .82f)
                    lineTo(w * .43f, h * .75f); close()
                }
                drawPath(silhouette, Ink)
                drawLine(Cream, Offset(w * .5f, h * .3f), Offset(w * .5f, h * .75f), 2.dp.toPx())
            }
        }
        if (kind == "sign") Text("SURABAYA", fontWeight = FontWeight.Bold, color = Ink)
    }
}
