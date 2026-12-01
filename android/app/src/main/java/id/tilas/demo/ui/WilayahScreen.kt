package id.tilas.demo.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.tilas.demo.*

/** 05 Menu Wilayah, Pokédex-style: one card per kecamatan; tabs for landmarks and stamps. */
@Composable
fun WilayahScreen(content: DemoContent, state: GameState, onLandmark: (String) -> Unit, onClose: () -> Unit) {
    var tab by rememberSaveable { mutableStateOf("KECAMATAN") }
    var query by rememberSaveable { mutableStateOf<String?>(null) }
    Box(Modifier.fillMaxSize().background(Cream)) {
        Canvas(Modifier.fillMaxSize()) { halftone(Ink.copy(alpha = .05f), 16f, 1.2f) }
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            Row(Modifier.padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(when (tab) { "LANDMARK" -> "LANDMARK"; "CAP" -> "CAP"; else -> "WILAYAH" }, Modifier.weight(1f), fontFamily = Fraunces, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = Red, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.width(12.dp))
                Text("Tertangkap: ${state.captured.size}", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Ink)
            }
            val bottomPad = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 170.dp)
            when (tab) {
                "LANDMARK" -> LazyVerticalGrid(GridCells.Fixed(3), contentPadding = bottomPad, horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    items(content.catalog.landmarks.sortedByDescending { it.id in state.capturedIds }, key = { it.id }) { l ->
                        val got = l.id in state.capturedIds
                        Column(Modifier.clickable { onLandmark(l.id) }, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            PixelStandee(l.category, got, Modifier.size(84.dp, 100.dp), tilt = if (l.id.hashCode() % 2 == 0) -3f else 3f)
                            Text(if (got) l.name.substringBefore(" (") else "???", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Ink, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
                "CAP" -> LazyColumn(contentPadding = bottomPad, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (state.captured.isEmpty()) item { EmptyNote("Belum ada cap. Tangkap landmark pertama untuk mengisi halaman ini.") }
                    items(state.captured.sortedByDescending { it.card.createdAt }, key = { it.card.id }) { c ->
                        val l = content.landmark(c.placeId)
                        PaperCard(Modifier.fillMaxWidth().clickable { onLandmark(l.id) }) {
                            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                PostalStamp(c.card.path, c.card.stampVariant)
                                Spacer(Modifier.weight(1f))
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(l.name.substringBefore(" ("), fontWeight = FontWeight.Bold, color = Ink)
                                    TierChip(c.card.stampVariant)
                                }
                            }
                        }
                    }
                }
                else -> LazyColumn(contentPadding = bottomPad, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    val rows = state.progress.filter { query == null || it.region.name.contains(query!!, ignoreCase = true) }
                    items(rows, key = { it.region.id }) { p -> RegionCard(p, state.capturedIds) { p.landmarks.firstOrNull()?.let { onLandmark(it.id) } } }
                }
            }
        }
        Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(170.dp).background(Brush.verticalGradient(listOf(Cream.copy(alpha = 0f), Cream, Cream))))
        Column(Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
            if (query != null && tab == "KECAMATAN") SearchField(query!!) { query = it }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { listOf("KECAMATAN", "LANDMARK", "CAP").forEach { PillTab(it, tab == it) { tab = it } } }
            Row(Modifier.fillMaxWidth().padding(horizontal = 40.dp)) {
                RoundPaperButton("Cari kecamatan", size = 46.dp, onClick = { tab = "KECAMATAN"; query = if (query == null) "" else null }) { Glyph("search") }
                Spacer(Modifier.weight(1f))
                RoundPaperButton("Tutup", size = 46.dp, onClick = onClose) { Glyph("close") }
            }
        }
    }
}

@Composable private fun SearchField(value: String, onChange: (String) -> Unit) {
    androidx.compose.foundation.text.BasicTextField(value, onChange, Modifier.width(260.dp).background(PaperWhite, RoundedCornerShape(50)).border(1.5.dp, Ink, RoundedCornerShape(50))
        .padding(horizontal = 16.dp, vertical = 12.dp), singleLine = true, decorationBox = { inner ->
        if (value.isEmpty()) Text("Cari kecamatan…", color = Ink.copy(alpha = .45f), fontSize = 14.sp); inner()
    })
}

@Composable private fun EmptyNote(text: String) { PaperCard(Modifier.fillMaxWidth()) { Text(text, Modifier.padding(16.dp), color = Ink) } }

@Composable fun TierChip(variant: String) {
    val tier = Progress.stampTier(variant)
    Text("★ $tier", Modifier.background(when (tier) { "Emas" -> Gold; "Perak" -> Color(0xFFC9CED2); else -> Color(0xFFC98E62) }, RoundedCornerShape(3.dp))
        .padding(horizontal = 7.dp, vertical = 2.dp), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Ink)
}

@Composable private fun RegionCard(p: RegionProgress, capturedIds: Set<String>, onClick: () -> Unit) {
    val empty = p.total == 0
    val fog = !empty && p.fogged
    val shape = RoundedCornerShape(14.dp)
    val bg = when { fog -> FogInk; empty -> Color(0xFFE3D8C0); else -> Color.White }
    val panel = when { fog -> Color(0xFF2C3B44); empty -> Color(0xFFD6CAAE); else -> Color(0xFFF2E6CB) }
    val text = if (fog) Color(0xFF8FA0A8) else Ink
    Box(Modifier.fillMaxWidth().heightIn(min = 116.dp).alpha(if (empty) .75f else 1f).paperShadow(shape, if (fog) 4.dp else 3.dp).clip(shape).background(bg)
        .border(1.2.dp, Ink.copy(alpha = if (fog) .6f else .35f), shape).clickable(enabled = !empty, role = Role.Button, onClick = onClick)) {
        // Diagonal panel with halftone and the airmail edge.
        Canvas(Modifier.matchParentSize()) {
            val x0 = size.width * .46f
            val panelPath = Path().apply { moveTo(x0 + 40.dp.toPx(), 0f); lineTo(size.width, 0f); lineTo(size.width, size.height); lineTo(x0, size.height); close() }
            drawPath(panelPath, panel)
            var y = 8.dp.toPx()
            while (y < size.height) { var x = x0 + 60.dp.toPx(); while (x < size.width) { drawCircle(if (fog) Color(0xFF4A5D68) else Color(0xFFE3D3AE), 1.3.dp.toPx(), Offset(x, y)); x += 12.dp.toPx() }; y += 10.dp.toPx() }
            if (!fog && !empty) {
                val band = 10.dp.toPx(); val n = (size.height / band).toInt() + 1
                for (i in 0 until n) {
                    val yy = i * band; val xx = x0 + 40.dp.toPx() * (1 - yy / size.height) - 4.dp.toPx()
                    drawPath(Path().apply { moveTo(xx + 4.dp.toPx(), yy); lineTo(xx + 14.dp.toPx(), yy); lineTo(xx + 10.dp.toPx(), yy + band); lineTo(xx, yy + band); close() }, if (i % 2 == 0) Red else AirBlue)
                }
            }
        }
        Row(Modifier.align(Alignment.CenterEnd).padding(end = 10.dp), horizontalArrangement = Arrangement.spacedBy((-14).dp)) {
            p.landmarks.take(3).forEachIndexed { i, l ->
                PixelStandee(l.category, l.id in capturedIds, Modifier.padding(top = if (i % 2 == 1) 22.dp else 0.dp).size(56.dp, 68.dp), tilt = if (i % 2 == 1) 5f else -4f, dark = fog)
            }
        }
        Column(Modifier.padding(16.dp).fillMaxWidth(.52f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(p.region.name.uppercase(), fontFamily = Fraunces, fontWeight = FontWeight.Bold, fontSize = if (p.region.name.length > 11) 15.sp else 17.sp, color = text, maxLines = 1)
            if (empty) Text("Belum ada landmark", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Ink)
            else {
                Box(Modifier.fillMaxWidth().height(7.dp).background(if (fog) Color(0xFF4A5D68) else Color(0xFFE6DCC6), RoundedCornerShape(50))) {
                    if (p.got > 0) Box(Modifier.fillMaxWidth(p.got.toFloat() / p.total).fillMaxHeight().background(Green, RoundedCornerShape(50)))
                }
                Text("${p.got} / ${p.total}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = text)
                if (fog) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(Modifier.size(26.dp).border(1.5.dp, text, CircleShape), contentAlignment = Alignment.Center) { Lock(text) }
                    Text("Berkabut", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = text)
                } else p.bestStamp?.let { TierChip(it) }
            }
        }
    }
}

@Composable private fun Lock(color: Color) {
    Canvas(Modifier.size(14.dp)) {
        val s = 1.6.dp.toPx()
        drawRect(color, Offset(size.width * .15f, size.height * .45f), Size(size.width * .7f, size.height * .5f))
        drawArc(color, 180f, 180f, false, Offset(size.width * .28f, size.height * .05f), Size(size.width * .44f, size.height * .7f), style = androidx.compose.ui.graphics.drawscope.Stroke(s))
    }
}

/** Album: captured postcards; tapping one opens the 3D inspector. */
@Composable
fun AlbumScreen(content: DemoContent, state: GameState, open: String?, onOpen: (String?) -> Unit, onClose: () -> Unit) {
    Box(Modifier.fillMaxSize().background(Cream)) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                RoundPaperButton("Kembali ke peta", size = 44.dp, onClick = onClose) { Glyph("back") }
                Column {
                    Text("Album perjalanan", fontFamily = Fraunces, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = Ink)
                    Text("${state.captured.size} kartu · tersimpan di perangkat ini", fontSize = 12.sp, color = Green)
                }
            }
            if (state.captured.isEmpty()) Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                PostalSketch("sign")
                Text("Halaman pertama masih kosong.", fontFamily = Fraunces, fontSize = 22.sp, color = Ink)
                Text("Tangkap satu landmark di peta untuk menyimpan kartu pertamamu di sini.", color = Ink)
            } else LazyVerticalGrid(GridCells.Fixed(2), contentPadding = PaddingValues(16.dp), horizontalArrangement = Arrangement.spacedBy(14.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                items(state.captured.sortedByDescending { it.card.createdAt }, key = { it.card.id }) { c ->
                    val l = content.landmark(c.placeId)
                    Column(Modifier.clickable { onOpen(c.placeId) }, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(Modifier.rotate(if (c.card.id.hashCode() % 2 == 0) -2f else 2f)) { CardFace(content, c, l, back = false, compact = true) }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(l.name.substringBefore(" ("), Modifier.weight(1f), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            TierChip(c.card.stampVariant)
                        }
                    }
                }
            }
        }
        val c = open?.let { state.cardFor(it) }
        if (c != null) Box(Modifier.fillMaxSize().background(Ink).clickable(remember { androidx.compose.foundation.interaction.MutableInteractionSource() }, null) { }) {
            Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(content.landmark(c.placeId).name, fontFamily = Fraunces, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = Cream)
                Text("Seret untuk memutar · ketuk 2× untuk membalik", color = Cream.copy(alpha = .7f), fontSize = 12.sp)
                CardInspector(content, c, content.landmark(c.placeId), Modifier.weight(1f))
                PostalAction("Tutup", action = { onOpen(null) })
            }
        }
    }
}
