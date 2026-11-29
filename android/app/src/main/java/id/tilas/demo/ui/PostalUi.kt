package id.tilas.demo.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.tilas.demo.*
import id.tilas.demo.R

val PostalInk = Color(0xFF20333D)
val PostalCream = Color(0xFFF4E8CE)
val PostalRed = Color(0xFFA23A35)
val PostalGreen = Color(0xFF376357)
private val Paper = Color(0xFFFFFAEE)
private val DisplayFace = FontFamily(Font(R.font.fraunces))

@Composable fun PostalTheme(content: @Composable () -> Unit) {
    val base = Typography()
    MaterialTheme(colorScheme = lightColorScheme(primary = PostalRed, onPrimary = Color.White,
        secondary = PostalGreen, background = PostalCream, surface = Paper, onSurface = PostalInk,
        onBackground = PostalInk, outline = Color(0xFF887F6A)),
        typography = base.copy(headlineLarge = base.headlineLarge.copy(fontFamily = DisplayFace, fontSize = 36.sp, lineHeight = 40.sp),
            headlineMedium = base.headlineMedium.copy(fontFamily = DisplayFace, fontSize = 28.sp, lineHeight = 33.sp)), content = content)
}

@Composable fun PostalShell(page: String, phase: String?, count: Int, onPage: (String) -> Unit, cardBack: Boolean = false, content: @Composable ColumnScope.() -> Unit) {
    Scaffold(containerColor = PostalCream, topBar = {
        Column(Modifier.statusBarsPadding().windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("tilas", fontFamily = DisplayFace, fontSize = 32.sp, color = PostalInk)
                Spacer(Modifier.width(12.dp))
                Text(if (page == "location") "Peta perangkat" else "Demo · Surabaya", modifier=Modifier.weight(1f), textAlign=TextAlign.End, style = MaterialTheme.typography.labelMedium, color = PostalGreen)
            }
            HorizontalDivider(color = PostalInk.copy(alpha = .15f))
        }
    }, bottomBar = {
        NavigationBar(containerColor = Paper, tonalElevation = 0.dp) {
            listOf(Triple("game", "Surat", "Surat"), Triple("location", "Peta", "Peta & GPS nyata"), Triple("album", "Album ($count)", "Album ($count)")).forEachIndexed { i, item ->
                NavigationBarItem(selected = if (item.first == "game") page !in listOf("location", "album") else page == item.first,
                    onClick = { onPage(item.first) }, icon = { PostalIcon(i) }, label = { Text(item.second) },
                    modifier = Modifier.semantics { contentDescription = item.third },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = PostalRed, selectedTextColor = PostalRed, indicatorColor = PostalCream))
            }
        }
    }) { padding ->
        // A new stage starts at its heading; long text remains scrollable at large font sizes.
        key(page, if (phase == "ARRIVED") "MAP" else phase, cardBack) {
            Column(Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 20.dp), verticalArrangement = Arrangement.spacedBy(18.dp), content = content)
        }
    }
}

@Composable private fun PostalIcon(kind: Int) {
    Canvas(Modifier.size(24.dp)) {
        val c = PostalInk; val s = 1.7.dp.toPx(); val w = size.width; val h = size.height
        if (kind == 0) {
            drawRect(c, Offset(w*.1f,h*.2f), Size(w*.8f,h*.6f), style = Stroke(s))
            drawLine(c,Offset(w*.1f,h*.2f),Offset(w*.5f,h*.52f),s); drawLine(c,Offset(w*.9f,h*.2f),Offset(w*.5f,h*.52f),s)
        } else if (kind == 1) {
            drawCircle(c,w*.28f,Offset(w*.5f,h*.38f),style=Stroke(s)); drawCircle(c,w*.07f,Offset(w*.5f,h*.38f))
            drawLine(c,Offset(w*.25f,h*.53f),Offset(w*.5f,h*.92f),s); drawLine(c,Offset(w*.75f,h*.53f),Offset(w*.5f,h*.92f),s)
        } else {
            drawRect(c,Offset(w*.2f,h*.1f),Size(w*.65f,h*.8f),style=Stroke(s))
            drawLine(c,Offset(w*.35f,h*.1f),Offset(w*.35f,h*.9f),s)
        }
    }
}

@Composable fun PostalHeading(text: String) { Text(text, style = MaterialTheme.typography.headlineMedium) }
@Composable fun PostalAction(text: String, enabled: Boolean = true, action: () -> Unit) {
    Button(onClick = action, enabled = enabled, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp), shape = RoundedCornerShape(8.dp), contentPadding = PaddingValues(16.dp)) {
        Text(text, style = MaterialTheme.typography.titleMedium)
    }
}
@Composable fun LetterPaper(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().background(Paper, RoundedCornerShape(6.dp)).border(1.dp, Color(0xFFCCBFA5), RoundedCornerShape(6.dp))) {
        Canvas(Modifier.fillMaxWidth().height(5.dp)) {
            val step = 14.dp.toPx()
            repeat((size.width/step).toInt()+1) { drawRect(if (it%2==0) PostalRed else PostalGreen, Offset(it*step,0f),Size(step*.55f,size.height)) }
        }
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp), content = content)
    }
}
@Composable fun JourneyProgress(phase: String) {
    val current = when(phase) { "MAP", "ARRIVED" -> 0; "ENVELOPE", "OBSERVE" -> 1; "STAMP" -> 2; else -> 3 }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf("Temukan", "Amati", "Tera cap", "Simpan").forEachIndexed { i, label ->
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(Modifier.fillMaxWidth().height(3.dp).background(if(i<=current) PostalRed else Color(0xFFD5C9B0)))
                Text(label, style=MaterialTheme.typography.labelSmall, color=if(i==current) PostalRed else PostalInk)
            }
        }
    }
}
@Composable fun Welcome(busy: Boolean, onStart: () -> Unit) {
    Image(painterResource(R.drawable.postal_courtyard), "Ilustrasi pixel art kantor pos imajinatif dan Burung Pos", Modifier.fillMaxWidth().aspectRatio(1.5f).clip(RoundedCornerShape(8.dp)), contentScale = ContentScale.Crop)
    Text("Cerita kota,\nmenunggu diantar.", style = MaterialTheme.typography.headlineLarge)
    Text("Jadilah Lelana. Temukan jejak yang memudar, lalu simpan ceritanya dalam sebuah kartu pos.", style = MaterialTheme.typography.bodyLarge)
    PostalAction("Ambil surat pertama", !busy, onStart)
    Text("Satu surat · sekitar 3 menit · bisa offline", style = MaterialTheme.typography.bodySmall, color = PostalGreen)
}
@Composable fun DemoArrival(c: DemoContent, e: Encounter?, arrival: ArrivalStatus, busy: Boolean, simulate: (String) -> Unit, onOpen: () -> Unit) {
    PostalHeading(c.title)
    Text(c.placeName, style = MaterialTheme.typography.titleMedium, color = PostalGreen)
    PostalSketch("pillar")
    var controls by rememberSaveable { mutableStateOf(false) }
    if (e?.phase in listOf("MAP", "ARRIVED")) {
        Text(if(e?.phase=="ARRIVED") "Kedatangan Demo tersimpan • surat tetap terbuka meski keluar radius" else "Surat masih terkunci. Buka kontrol Demo untuk mencoba kedatangan.", style=MaterialTheme.typography.bodyMedium)
        OutlinedButton(onClick={ controls=!controls }, modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)) { Text(if(controls) "Tutup kontrol Demo" else "Kontrol Demo") }
        if(controls) LetterPaper {
            Text("Simulasi, bukan GPS nyata", style=MaterialTheme.typography.titleSmall)
            Text("${arrival.message}\nRadius 50 m · jarak ${arrival.distanceM?.toInt() ?: "—"} m · akurasi ${arrival.accuracyM?.toInt() ?: "—"} m · ${arrival.count}/2 bacaan", style=MaterialTheme.typography.bodySmall)
            listOf("outside" to "Bacaan di luar (Demo)", "poor" to "Akurasi buruk (Demo)", "inside" to "Bacaan di dalam (Demo)").forEach { (kind,label) ->
                OutlinedButton(onClick={simulate(kind)}, enabled=!busy,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)) { Text(label) }
            }
        }
    }
    PostalAction(if(e==null) "Ambil surat pertama" else if(e.phase in listOf("MAP","ARRIVED")) "Buka surat" else if(e.phase=="CARD") "Lihat kartu tersimpan" else "Lanjutkan surat", !busy && e?.phase!="MAP", onOpen)
    Text("Ilustrasi & sketsa Demo. Titik nyata menunggu survei; bukan petunjuk navigasi.", style=MaterialTheme.typography.bodySmall)
}
@Composable fun Envelope(c: DemoContent, busy: Boolean, choose:(String)->Unit) {
    PostalHeading(c.title)
    LetterPaper {
        Text("Untuk Surabaya", fontFamily=DisplayFace, fontSize=24.sp, color=PostalRed)
        Text(c.narration, style=MaterialTheme.typography.bodyLarge)
        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)) {
            Postbird(); Text("Dari meja Burung Pos", style=MaterialTheme.typography.labelMedium, color=PostalGreen)
        }
    }
    Text("Jejak apa yang ingin kamu simpan?", style=MaterialTheme.typography.titleMedium)
    c.prompts.forEach { p -> PostalAction("${p.label} · Cap ${p.stamp}", !busy) { choose(p.id) } }
}
@Composable fun Observation(c:DemoContent, path:String, busy:Boolean, choose:(String)->Unit, sketch:()->Unit) {
    val p=c.prompt(path)
    PostalHeading("Amati satu detail.")
    Text(p.instruction)
    LetterPaper { PostalSketch(p.sketch); Text(p.observation); Text("Sketsa Demo · ${p.stamp}",color=PostalGreen,style=MaterialTheme.typography.labelMedium) }
    PostalAction("Gunakan sketsa ini", !busy, sketch)
    c.prompts.filter{it.id!=path}.forEach { other -> OutlinedButton(onClick={choose(other.id)}, enabled=!busy,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)) { Text("Ganti: ${other.label}") } }
}
@Composable fun StampDesk(e:Encounter, busy:Boolean, debug:String, roll:()->Unit, resolve:()->Unit) {
    PostalHeading(if(e.roll==null) "Beri cerita ini\nsebuah cap." else "Capmu sudah siap.")
    Text(if(e.roll==null) "Kocok tiga kali atau ketuk tombol. Setiap rupa cap membawa cerita yang sama berharganya." else "Hasil tersimpan. Tinggal kirim surat untuk memasukkannya ke album.")
    LetterPaper {
        Box(Modifier.fillMaxWidth().padding(vertical=22.dp),contentAlignment=Alignment.Center) {
            Column(horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(12.dp)) {
                Box(Modifier.fillMaxWidth().height(80.dp), contentAlignment=Alignment.Center) {
                    Canvas(Modifier.width(52.dp).height(8.dp).align(Alignment.BottomCenter)) {
                        drawOval(PostalInk.copy(alpha=.3f))
                    }
                    Postbird(Modifier.align(Alignment.BottomCenter),celebrate=e.roll!=null)
                    if(e.roll==null) {
                        Halimun(Modifier.align(Alignment.BottomStart))
                        Halimun(Modifier.align(Alignment.BottomEnd))
                    }
                }
                Text(e.roll?.toString() ?: "?",fontFamily=DisplayFace,fontSize=80.sp,color=PostalRed)
                Text(e.roll?.let{GameRules.variant(it)} ?: "Menunggu tera cap",style=MaterialTheme.typography.titleMedium)
                if(e.roll==null) Text("Halimun menunggu capmu.",style=MaterialTheme.typography.bodySmall,color=PostalGreen)
                else PostalStamp(requireNotNull(e.path),GameRules.variant(e.roll))
            }
        }
    }
    if(e.roll==null) { PostalAction("Lempar dadu", !busy, roll); Text(debug,style=MaterialTheme.typography.bodySmall,color=PostalGreen) }
    else PostalAction("Cap & kirim surat",!busy,resolve)
}
@Composable fun PostcardView(c:DemoContent, card:Postcard, roll:Int?, back:Boolean, onFlip:()->Unit, onMap:()->Unit) {
    PostalHeading(if(back) "Cerita di baliknya." else "Surat telah sampai.")
    LetterPaper {
        if(!back) {
            PostcardArtwork(card.path,card.stampVariant,"Surabaya · Demo")
            Text(c.title,style=MaterialTheme.typography.titleMedium)
            PostalStamp(card.path,card.stampVariant)
            Text("Dadu $roll · lokal · jejak sketsa",style=MaterialTheme.typography.bodySmall)
        } else {
            Text(c.title,style=MaterialTheme.typography.titleLarge)
            Text(card.observation); Text(c.story)
            HorizontalDivider()
            Text("Sumber & status kurasi",style=MaterialTheme.typography.titleSmall)
            c.sources.forEach { Text(it,style=MaterialTheme.typography.bodySmall) }
        }
        Text("TILAS · KANTOR POS HALIMUN / DEMO",style=MaterialTheme.typography.labelSmall,color=PostalGreen)
    }
    PostalAction(if(back) "Lihat depan" else "Balik kartu",action=onFlip)
    Text("Tersimpan di album perangkat ini.",color=PostalGreen,style=MaterialTheme.typography.bodyMedium)
    TextButton(onClick=onMap,modifier=Modifier.heightIn(min=48.dp)) { Text("Kembali ke peta") }
}
@Composable fun Album(c:DemoContent,cards:List<Postcard>,busy:Boolean,onRead:()->Unit,onReturn:()->Unit) {
    PostalHeading("Album perjalanan")
    Text("Jejak kecil yang kamu bawa pulang.")
    if(cards.isEmpty()) {
        PostalSketch("sign")
        Text("Halaman pertama masih kosong.",style=MaterialTheme.typography.titleLarge)
        Text("Selesaikan satu surat untuk menyimpan kartu pertamamu di sini.")
        PostalAction("Kembali ke surat",!busy,onReturn)
    } else cards.forEach { card -> LetterPaper {
        PostcardArtwork(card.path,card.stampVariant,"Surabaya · Demo")
        Text(c.title,style=MaterialTheme.typography.titleLarge)
        Text("${c.prompt(card.path).stamp} · ${card.stampVariant} · Demo",color=PostalGreen)
        PostalAction("Baca kartu",!busy,onRead)
    } }
    Text("Koleksi tersimpan lokal. Menghapus data aplikasi akan menghapus album.",style=MaterialTheme.typography.bodySmall)
}
@Composable fun PostalSketch(kind:String) {
    Box(Modifier.fillMaxWidth().aspectRatio(2f).clip(RoundedCornerShape(4.dp))) {
        Image(ImageBitmap.imageResource(observationResource(kind)), "Sketsa Demo, bukan foto lokasi",
            Modifier.fillMaxSize(), contentScale=ContentScale.Fit, filterQuality=FilterQuality.None)
        if(kind=="sign") Text("SURABAYA",Modifier.align(Alignment.Center),fontFamily=DisplayFace,
            fontSize=20.sp,color=PostalInk)
    }
}
