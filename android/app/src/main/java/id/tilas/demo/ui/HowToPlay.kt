package id.tilas.demo.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import id.tilas.demo.DemoContent
import id.tilas.demo.GameRules
import id.tilas.demo.Landmark
import id.tilas.demo.R
import id.tilas.demo.motionOn
import id.tilas.demo.ObserveShake
import id.tilas.demo.ShakeDetector

private class GuidePage(val title: String, val body: String)

/** A rehearsal only: none of these interactions writes encounter or Album progress. */
@Composable fun HowToPlay(content: DemoContent, onDone: () -> Unit) {
    val total = content.catalog.landmarks.size
    val landmark = remember(content) { content.landmark("tugu-pahlawan") }
    val pages = remember(total) { listOf(
        GuidePage("Sepucuk surat untukmu.", "Psst, Lelana! Cerita Surabaya mulai menghilang di balik Halimun. Aku Burung Pos. Bantu aku mengantarnya pulang, ya?"),
        GuidePage("Kota tertutup kabut.", "Ketuk miniatur Tugu Pahlawan di atas, lalu pilih Lanjut. Saat bermain, pilih salah satu dari $total landmark di peta dan berjalan mendekatinya untuk membuka surat."),
        GuidePage("Sampai? Ngobrol & foto.", "Sentuh papan SURABAYA di atas untuk latihan mengamati. Saat bermain, baca surat lalu foto detail yang diminta di lokasi. Kamera tidak tersedia? Pilih sketsa."),
        GuidePage("Kocok untuk cap.", "Pegang HP dengan aman. Kocok sekali, diamkan sebentar, lalu ulangi hingga tiga. Atau tekan tombol Lempar dadu tiga kali. Getaran menandai kocokan yang masuk jika Getaran aktif."),
    ) }
    var page by rememberSaveable { mutableIntStateOf(0) }
    var found by rememberSaveable { mutableStateOf(false) }
    var observed by rememberSaveable { mutableStateOf(false) }
    var practice by rememberSaveable { mutableIntStateOf(0) }
    var practiceRound by rememberSaveable { mutableIntStateOf(0) }
    var practiceLanded by rememberSaveable { mutableStateOf(false) }
    var sensorHint by remember { mutableStateOf("Kocok, jeda, ulangi · atau gunakan tombol") }
    val context = LocalContext.current
    val addShake: () -> Unit = {
        if (page == 3 && practice < ShakeDetector.SHAKES) {
            practice++
            shakeBuzz(context, practice)
        }
    }
    ObserveShake(page == 3 && practice < ShakeDetector.SHAKES, { sensorHint = it }, addShake)
    val ready = when (page) { 1 -> found; 2 -> observed; 3 -> practiceLanded; else -> true }
    BackHandler { if (page > 0) page-- else onDone() }
    Box(Modifier.fillMaxSize().background(Cream).clickable(remember { MutableInteractionSource() }, null) { }) {
        Image(ImageBitmap.imageResource(R.drawable.postal_courtyard), null, Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop, filterQuality = FilterQuality.None)
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Cream.copy(alpha = .15f), Cream.copy(alpha = .92f)))))
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Tilas", fontFamily = Fraunces, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Red)
                    Text("KANTOR POS HALIMUN", fontSize = 10.sp, color = Ink)
                }
                TextButton(onClick = onDone) { Text("Lewati panduan", color = Ink) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Surat", "Tujuan", "Amati", "Cap").forEachIndexed { i, label ->
                    PaperChip(label, Modifier.weight(1f), if (i == page) Green else PaperWhite, if (i == page) PaperWhite else Ink)
                }
            }
            AnimatedContent(page, transitionSpec = {
                fadeIn(tween(if (motionOn()) 220 else 0)) togetherWith fadeOut(tween(if (motionOn()) 160 else 0))
            }, label = "guide-stage") { i ->
                GuideStage(i, landmark, found, observed, practice, practiceRound, practiceLanded,
                    { found = true }, { observed = true }, addShake, { practiceLanded = true },
                    { practice = 0; practiceLanded = false; practiceRound++ })
            }
            PaperCard(Modifier.fillMaxWidth()) {
                AirmailStripe(Modifier.fillMaxWidth().height(6.dp))
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(Modifier.size(8.dp).background(Green, CircleShape))
                        Text("BURUNG POS", color = Green, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text(if (page == 0) "Surat untuk Lelana" else "Latihan $page/3", color = Ink.copy(alpha = .65f), fontSize = 11.sp)
                    }
                    Text(pages[page].title, fontFamily = Fraunces, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = Ink)
                    Text(pages[page].body, color = Ink, fontSize = 15.sp, lineHeight = 22.sp)
                    if (page == 3) Text(if (practiceLanded)
                        "Latihan selesai! Saat bermain, tekan Cap & simpan kartu setelah dadu berhenti. Kartu masuk Album dan kabut wilayah terbuka."
                        else sensorHint, color = Green, fontSize = 13.sp)
                    PostalAction(if (page == 3) "Mulai menjelajah" else if (page == 0) "Buka surat" else "Lanjut", enabled = ready,
                        action = { if (page == 3) onDone() else page++ })
                    if (page > 0) TextButton(onClick = { page-- }, Modifier.align(Alignment.CenterHorizontally)) { Text("Sebelumnya", color = Ink) }
                }
            }
            Text("Latihan cerita · tidak memakai lokasi atau menyimpan kartu", color = Ink, fontSize = 11.sp)
        }
    }
}

@Composable private fun GuideStage(page: Int, landmark: Landmark, found: Boolean, observed: Boolean, practice: Int,
    practiceRound: Int, practiceLanded: Boolean, onFind: () -> Unit, onObserve: () -> Unit, onStamp: () -> Unit,
    onLanded: () -> Unit, onRetry: () -> Unit) {
    val entrance = remember(page) { Animatable(if (motionOn()) 0f else 1f) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(page, lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            entrance.animateTo(1f, tween(if (motionOn()) 850 else 0, easing = FastOutSlowInEasing))
        }
    }
    val cleared by animateFloatAsState(if (found) 1f else 0f, tween(if (motionOn()) 650 else 0), label = "practice-fog")
    Box(Modifier.fillMaxWidth().height(if (page == 3) 340.dp else 285.dp).clip(RoundedCornerShape(14.dp)).background(Cream)
        .border(1.dp, Ink.copy(alpha = .25f), RoundedCornerShape(14.dp))) {
        Image(ImageBitmap.imageResource(R.drawable.postal_courtyard), null, Modifier.fillMaxSize().graphicsLayer {
            scaleX = 1.06f - entrance.value * .06f; scaleY = scaleX
        }, contentScale = ContentScale.Crop, filterQuality = FilterQuality.None)
        when (page) {
            0 -> {
                Canvas(Modifier.fillMaxSize()) {
                    repeat(3) { i ->
                        val x = size.width * (i * .42f - .15f + entrance.value * .45f)
                        drawOval(PaperWhite.copy(alpha = .55f * (1f - entrance.value * .8f)),
                            Offset(x, size.height * (.12f + i * .2f)), androidx.compose.ui.geometry.Size(size.width * .85f, size.height * .35f))
                    }
                }
                Postbird(Modifier.align(Alignment.BottomEnd).padding(end = 12.dp, bottom = 12.dp).size(170.dp).graphicsLayer {
                    translationX = (1f - entrance.value) * 180.dp.toPx()
                    translationY = -(kotlin.math.sin(entrance.value * Math.PI) * 24.dp.toPx()).toFloat()
                    rotationZ = (1f - entrance.value) * -10f
                }, reaction = "arrival")
                PaperChip("Sepucuk cerita!", Modifier.align(Alignment.TopStart).padding(12.dp))
            }
            1 -> {
                Box(Modifier.fillMaxSize().background(FogInk.copy(alpha = .65f * (1f - cleared))))
                Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                    RoundPaperButton("Pilih landmark latihan", size = 100.dp, onClick = onFind) {
                        LandmarkArt(landmark, Modifier.size(72.dp), description = null)
                    }
                    PaperChip(if (found) "Tujuan ditemukan!" else "↑ Ketuk miniatur Tugu", Modifier.padding(top = 10.dp), if (found) Green else PaperWhite,
                        if (found) PaperWhite else Ink)
                }
                PaperChip("1 · Pilih tujuan", Modifier.align(Alignment.TopStart).padding(12.dp), Red, PaperWhite)
            }
            2 -> {
                Column(Modifier.align(Alignment.Center).padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(contentAlignment = Alignment.Center) {
                        Image(ImageBitmap.imageResource(R.drawable.observation_sign), "Amati tulisan latihan",
                            Modifier.size(180.dp).background(PaperWhite, RoundedCornerShape(12.dp))
                            .border(if (observed) 4.dp else 2.dp, if (observed) Green else Gold, RoundedCornerShape(12.dp))
                            .clickable(role = Role.Button, onClick = onObserve).padding(12.dp),
                            contentScale = ContentScale.Fit, filterQuality = FilterQuality.None)
                        Text("SURABAYA", fontFamily = Fraunces, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Ink)
                    }
                    PaperChip(if (observed) "Detail ditemukan!" else "↑ Sentuh tulisan", Modifier.padding(top = 8.dp))
                }
            }
            else -> {
                Column(Modifier.align(Alignment.Center).padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PaperChip("3 · Coba kocok HP", color = Green, textColor = PaperWhite)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        key(practiceRound) {
                            DiceStage(practice, if (practice == ShakeDetector.SHAKES) 4 else null, onLanded, Modifier.size(132.dp))
                        }
                        if (practiceLanded) PostalStamp(landmark, "#01", GameRules.variant(4),
                            remember { System.currentTimeMillis() }, Modifier.width(52.dp))
                        else Postbird(Modifier.size(64.dp), reaction = "stamp-$practice")
                    }
                    ShakeDots(practice)
                    Text(if (practiceLanded) "Latihan selesai · cap siap!" else if (practice == 3) "Dadu berputar…" else "Kocokan masuk · $practice/3", color = Ink,
                        modifier = Modifier.background(PaperWhite, RoundedCornerShape(6.dp)).padding(6.dp), fontSize = 13.sp)
                    if (practice < 3) PostalAction("Lempar dadu", Modifier.width(220.dp), action = onStamp)
                    else if (practiceLanded) TextButton(onClick = onRetry) { Text("Coba lagi", color = Ink) }
                }
            }
        }
        if (page == 3) Text("Dadu latihan: 4 · bukan hadiah", Modifier.align(Alignment.BottomEnd).padding(4.dp),
            fontSize = 9.sp, color = Ink)
    }
}
