package id.tilas.demo.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.tilas.demo.R

private class GuidePage(val title: String, val body: String)

/** Cara bermain: three plain-language steps, shown on first launch and from Pengaturan. */
@Composable fun HowToPlay(total: Int, onDone: () -> Unit) {
    val pages = remember(total) { listOf(
        GuidePage("Kota tertutup kabut.", "Halimun, kabut lupa, menutupi setiap kecamatan di Surabaya. Pilih salah satu dari $total landmark di peta, lalu jalan ke sana."),
        GuidePage("Sampai? Ngobrol & foto.", "Di lokasi, Burung Pos mengantar surat. Ngobrol sebentar, lalu foto satu detail yang diminta. Foto hanya bisa diambil di lokasi."),
        GuidePage("Kocok untuk cap.", "Kocok HP tiga kali untuk memberi cap. Kartu pos masuk Album dan kabut kecamatan itu terangkat dari peta."),
    ) }
    var page by remember { mutableIntStateOf(0) }
    Box(Modifier.fillMaxSize().background(Ink.copy(alpha = .55f)).clickable(remember { MutableInteractionSource() }, null) { }, contentAlignment = Alignment.Center) {
        PaperCard(Modifier.padding(24.dp)) {
            AirmailStripe(Modifier.fillMaxWidth().height(7.dp))
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                AnimatedContent(page, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "guide") { i ->
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(Modifier.fillMaxWidth().aspectRatio(1.6f).clip(RoundedCornerShape(8.dp)).background(Cream), contentAlignment = Alignment.Center) {
                            when (i) {
                                0 -> Image(ImageBitmap.imageResource(R.drawable.postal_courtyard), "Ilustrasi pixel art kantor pos dan Burung Pos",
                                    Modifier.fillMaxSize(), contentScale = ContentScale.Crop, filterQuality = FilterQuality.None)
                                1 -> Postbird(Modifier.fillMaxHeight(.8f).aspectRatio(1f))
                                else -> Postbird(Modifier.fillMaxHeight(.8f).aspectRatio(1f), celebrate = true)
                            }
                        }
                        Text("${i + 1}/3 · ${pages[i].title}", fontFamily = Fraunces, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = Ink)
                        Text(pages[i].body, color = Ink, fontSize = 15.sp, lineHeight = 21.sp, minLines = 4)
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    pages.indices.forEach { i ->
                        Box(Modifier.padding(4.dp).size(8.dp).background(if (i == page) Red else Ink.copy(alpha = .25f), CircleShape))
                    }
                }
                val last = page == pages.lastIndex
                PostalAction(if (last) "Mulai menjelajah" else "Lanjut", action = { if (last) onDone() else page++ })
                if (!last) TextButton(onClick = onDone, Modifier.align(Alignment.CenterHorizontally).heightIn(min = 48.dp)) { Text("Lewati panduan", color = Ink) }
            }
        }
    }
}
