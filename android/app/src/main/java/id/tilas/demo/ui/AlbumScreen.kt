package id.tilas.demo.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import kotlin.math.floor
import kotlin.math.roundToInt
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.tilas.demo.*

/**
 * Album, Pokédex style (Wilayah and Album merged): a card per kecamatan; tapping one opens a single continuous
 * #01–#44 grid scrolled to that kecamatan, with a heading before each kecamatan. Captured landmarks open their 3D card,
 * the others jump to the map.
 */
@Composable
fun AlbumScreen(content: DemoContent, state: GameState, open: String?, onOpen: (String?) -> Unit, onLandmark: (String) -> Unit, onNote: (String, String) -> Unit = { _, _ -> }, onClose: () -> Unit) {
    var kecamatan by rememberSaveable { mutableStateOf<String?>(null) }
    BackHandler(kecamatan != null && open == null) { kecamatan = null }
    BackHandler(open != null) { onOpen(null) }
    Box(Modifier.fillMaxSize().background(Cream)) {
        Canvas(Modifier.fillMaxSize()) { halftone(Ink.copy(alpha = .05f), 16f, 1.2f) }
        val k = kecamatan
        if (k == null) RegionList(content, state, { kecamatan = it }, onClose)
        else DexGrid(content, state, k, { kecamatan = null }, onOpen, onLandmark)
        val c = open?.let { state.cardFor(it) }
        LaunchedEffect(c?.card?.id) { if (c != null) Sfx.play(Sfx.Cue.ALBUM_FLIP) }
        if (c != null) Box(Modifier.fillMaxSize().background(Ink).clickable(remember { androidx.compose.foundation.interaction.MutableInteractionSource() }, null) { }) {
            Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(content.landmark(c.placeId).name, fontFamily = Fraunces, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = Cream)
                val sectors = state.sectorsFor(c.placeId)
                val full = c.placeId in state.fullCircleIds
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MawarAngin(sectors, Modifier.size(48.dp))
                    Text(
                        if (full) "Lingkar Penuh ✓" else "Sudut pandang ${sectors.size}/${ViewSector.COUNT}",
                        color = Cream,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text("Seret untuk memutar · lepas = menetap di sisi terdekat", color = Cream.copy(alpha = .7f), fontSize = 12.sp)
                CardInspector(content, c, content.landmark(c.placeId), Modifier.weight(1f).paperEntrance(c.card.id))
                NoteButton(c.card, { onNote(c.card.id, it) })
                PostalAction("Tutup", action = { onOpen(null) })
            }
        }
    }
}

@Composable private fun RegionList(content: DemoContent, state: GameState, onRegion: (String) -> Unit, onClose: () -> Unit) {
    var query by rememberSaveable { mutableStateOf<String?>(null) }
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            Row(Modifier.padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("ALBUM", Modifier.weight(1f), fontFamily = Fraunces, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = Red, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.width(12.dp))
                Text("Tertangkap: ${state.captured.size}", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.width(10.dp))
                Text("Sisi: ${state.sidesTotal}/${content.catalog.landmarks.size * ViewSector.COUNT}", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 170.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (query == null) {
                    item("lelana") { LelanaCard(state) }
                    item("koleksi") { KoleksiSection(state, Modifier.padding(top = 4.dp, bottom = 4.dp)) }
                }
                val rows = state.progress.filter { query == null || it.region.name.contains(query!!, ignoreCase = true) }
                items(rows, key = { it.region.id }) { p -> RegionCard(p, state.capturedIds) { onRegion(p.region.id) } }
            }
        }
        Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(150.dp).background(Brush.verticalGradient(listOf(Cream.copy(alpha = 0f), Cream, Cream))))
        Column(Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
            if (query != null) SearchField(query!!) { query = it }
            Row(Modifier.fillMaxWidth().padding(horizontal = 40.dp)) {
                RoundPaperButton("Cari kecamatan", size = 46.dp, onClick = { query = if (query == null) "" else null }) { Glyph("search") }
                Spacer(Modifier.weight(1f))
                RoundPaperButton("Tutup", size = 46.dp, onClick = onClose) { Glyph("close") }
            }
        }
    }
}

private sealed interface DexItem {
    data class Heading(val region: RegionProgress) : DexItem
    data class Entry(val number: Int, val landmark: Landmark) : DexItem
}

/** The landmark's Album number: its position in the catalog, which is grouped by kecamatan. */
fun albumNumber(content: DemoContent, l: Landmark) = "#%02d".format(content.catalog.landmarks.indexOf(l) + 1)

@Composable private fun DexGrid(content: DemoContent, state: GameState, start: String, onBack: () -> Unit, onOpen: (String?) -> Unit, onLandmark: (String) -> Unit) {
    val items = remember(content, state.progress) {
        val byRegion = state.progress.associateBy { it.region.id }
        buildList {
            content.catalog.landmarks.withIndex().groupBy { it.value.kecamatanId }.forEach { (rid, entries) ->
                byRegion[rid]?.let { add(DexItem.Heading(it)) }
                entries.forEach { add(DexItem.Entry(it.index + 1, it.value)) }
            }
        }
    }
    val startIndex = remember(start) { items.indexOfFirst { it is DexItem.Heading && it.region.region.id == start }.coerceAtLeast(0) }
    val grid = rememberLazyGridState(initialFirstVisibleItemIndex = startIndex)
    // The top bar names the kecamatan being scrolled through (a sticky heading for the grid).
    val current by remember { derivedStateOf { items.take(grid.firstVisibleItemIndex + 1).lastOrNull { it is DexItem.Heading } as DexItem.Heading? } }
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            RoundPaperButton("Kembali ke daftar kecamatan", size = 44.dp, onClick = onBack) { Glyph("back") }
            Column(Modifier.weight(1f)) {
                Text("ALBUM · #01–#${items.count { it is DexItem.Entry }}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Green, letterSpacing = 1.5.sp)
                Text(current?.region?.region?.name?.let { "Kec. $it" } ?: "", fontFamily = Fraunces, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Text("${state.captured.size} / ${items.count { it is DexItem.Entry }}", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Ink)
        }
        LazyVerticalGrid(GridCells.Fixed(3), state = grid, contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 32.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            itemsIndexed(items, key = { _, it -> if (it is DexItem.Heading) "h-${it.region.region.id}" else "e-${(it as DexItem.Entry).landmark.id}" },
                span = { _, it -> GridItemSpan(if (it is DexItem.Heading) maxLineSpan else 1) }) { _, item ->
                when (item) {
                    is DexItem.Heading -> RegionHeading(item.region)
                    is DexItem.Entry -> DexCell(
                        item.number,
                        item.landmark,
                        item.landmark.id in state.capturedIds,
                        state.sectorsFor(item.landmark.id),
                        item.landmark.id in state.fullCircleIds,
                    ) {
                        if (item.landmark.id in state.capturedIds) onOpen(item.landmark.id) else onLandmark(item.landmark.id)
                    }
                }
            }
        }
    }
}

@Composable private fun RegionHeading(p: RegionProgress) {
    Column(Modifier.fillMaxWidth().padding(top = 14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(p.region.name.uppercase(), Modifier.weight(1f), fontFamily = Fraunces, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = if (p.fogged) FogInk else Red)
            if (p.fogged) Lock(FogInk)
            Text("${p.got} / ${p.total}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Ink)
        }
        AirmailStripe(Modifier.fillMaxWidth().height(4.dp))
    }
}

@Composable private fun DexCell(number: Int, l: Landmark, captured: Boolean, sectors: Set<Int>, fullCircle: Boolean, onClick: () -> Unit) {
    val name = l.name.substringBefore(" (")
    val touch = remember(l.id) { MutableInteractionSource() }
    Column(Modifier.paperPress(touch).clickable(interactionSource = touch, indication = LocalIndication.current, role = Role.Button, onClick = onClick).semantics(mergeDescendants = true) {
            contentDescription = "#%02d $name".format(number)
            stateDescription = if (captured) "tertangkap, ${sectors.size} dari ${ViewSector.COUNT} sisi" + if (fullCircle) ", Lingkar Penuh" else "" else "belum tertangkap"
        }, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(Modifier.fillMaxWidth().aspectRatio(1.1f).background(if (captured) PaperWhite else Color(0xFFE9E1CF), RoundedCornerShape(10.dp))
            .border(if (fullCircle) 2.dp else 1.5.dp, if (fullCircle) Gold else Ink.copy(alpha = if (captured) .8f else .3f), RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) {
            LandmarkArt(l, Modifier.padding(10.dp).fillMaxSize(), mono = if (captured) null else Stone)
            Text("#%02d".format(number), Modifier.align(Alignment.TopStart).padding(5.dp), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (captured) Red else FogInk)
            if (captured) MawarAngin(sectors, Modifier.align(Alignment.TopEnd).padding(4.dp).size(20.dp))
        }
        Text(if (captured) name else "???", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Ink, maxLines = 2, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
    }
}

@Composable private fun SearchField(value: String, onChange: (String) -> Unit) {
    androidx.compose.foundation.text.BasicTextField(value, onChange, Modifier.width(260.dp).background(PaperWhite, RoundedCornerShape(50)).border(1.5.dp, Ink, RoundedCornerShape(50))
        .padding(horizontal = 16.dp, vertical = 12.dp), singleLine = true, decorationBox = { inner ->
        if (value.isEmpty()) Text("Cari kecamatan…", color = Ink.copy(alpha = .45f), fontSize = 14.sp); inner()
    })
}

@Composable fun TierChip(variant: String) {
    val tier = Progress.stampTier(variant)
    Text("★ $tier", Modifier.background(when (tier) { "Emas" -> Gold; "Perak" -> Color(0xFFC9CED2); else -> Color(0xFFC98E62) }, RoundedCornerShape(3.dp))
        .padding(horizontal = 7.dp, vertical = 2.dp), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Ink)
}

/** One motif repeat as paths in whole device pixels: full-ink cells and half-ink ('o') cells. */
private class MotifTile(val ink: Path, val half: Path, val size: Size)

private fun motifTile(tile: List<String>, px: Float): MotifTile {
    val ink = Path(); val half = Path()
    tile.forEachIndexed { y, row ->
        row.forEachIndexed { x, c ->
            val cell = Rect(x * px, y * px, (x + 1) * px, (y + 1) * px)
            if (c == '#') ink.addRect(cell) else if (c == 'o') half.addRect(cell)
        }
    }
    return MotifTile(ink, half, Size(tile[0].length * px, tile.size * px))
}

/** Repeats [t] from [fromX] rightwards in staggered rows, snapped to whole pixels so the pixel art stays crisp. */
private fun DrawScope.drawMotif(t: MotifTile, color: Color, fromX: Float, gap: Float) {
    var row = 0
    var y = -t.size.height
    while (y < size.height) {
        var x = fromX - t.size.width + (row % 2) * (t.size.width + gap) / 2
        while (x < size.width) {
            translate(floor(x), floor(y)) { drawPath(t.ink, color); drawPath(t.half, color, alpha = .5f) }
            x += t.size.width + gap
        }
        y += t.size.height + gap; row++
    }
}

@Composable private fun RegionCard(p: RegionProgress, capturedIds: Set<String>, onClick: () -> Unit) {
    val touch = remember(p.region.id) { MutableInteractionSource() }
    val fog = p.fogged
    val shape = RoundedCornerShape(14.dp)
    val bg = if (fog) FogInk else Color.White
    val motif = RegionMotif.of(p.region.id)
    val accent = Color(motif.accent)
    val panel = if (fog) Color(0xFF2C3B44) else lerp(Color(0xFFF2E6CB), accent, .10f)
    val ink = if (fog) Color(0xFF4A5D68) else lerp(Color(0xFFF2E6CB), accent, .32f)
    val density = LocalDensity.current
    val tile = remember(motif, density) { motifTile(motif.tile, with(density) { 1.5.dp.toPx() }.roundToInt().coerceAtLeast(1).toFloat()) }
    val text = if (fog) Color(0xFF8FA0A8) else Ink
    Box(Modifier.fillMaxWidth().heightIn(min = 116.dp).paperPress(touch).paperShadow(shape, if (fog) 4.dp else 3.dp).clip(shape).background(bg)
        .border(1.2.dp, Ink.copy(alpha = if (fog) .6f else .35f), shape).clickable(interactionSource = touch, indication = LocalIndication.current, role = Role.Button, onClick = onClick)) {
        // Diagonal panel with the kecamatan's pixel motif and the airmail edge.
        Canvas(Modifier.matchParentSize()) {
            val x0 = size.width * .46f
            val panelPath = Path().apply { moveTo(x0 + 40.dp.toPx(), 0f); lineTo(size.width, 0f); lineTo(size.width, size.height); lineTo(x0, size.height); close() }
            drawPath(panelPath, panel)
            clipPath(panelPath) { drawMotif(tile, ink, x0, 5.dp.toPx()) }
            if (!fog) {
                val band = 10.dp.toPx(); val n = (size.height / band).toInt() + 1
                for (i in 0 until n) {
                    val yy = i * band; val xx = x0 + 40.dp.toPx() * (1 - yy / size.height) - 4.dp.toPx()
                    drawPath(Path().apply { moveTo(xx + 4.dp.toPx(), yy); lineTo(xx + 14.dp.toPx(), yy); lineTo(xx + 10.dp.toPx(), yy + band); lineTo(xx, yy + band); close() }, if (i % 2 == 0) Red else AirBlue)
                }
            }
        }
        Row(Modifier.align(Alignment.CenterEnd).padding(end = 10.dp), horizontalArrangement = Arrangement.spacedBy((-14).dp)) {
            p.landmarks.take(3).forEachIndexed { i, l ->
                PixelStandee(l, l.id in capturedIds, Modifier.padding(top = if (i % 2 == 1) 22.dp else 0.dp).size(56.dp, 68.dp), tilt = if (i % 2 == 1) 5f else -4f, dark = true)
            }
        }
        Column(Modifier.padding(16.dp).fillMaxWidth(.52f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(p.region.name.uppercase(), fontFamily = Fraunces, fontWeight = FontWeight.Bold, fontSize = if (p.region.name.length > 11) 15.sp else 17.sp, color = text, maxLines = 1)
            Box(Modifier.fillMaxWidth().height(7.dp).background(if (fog) Color(0xFF4A5D68) else Track, RoundedCornerShape(50))) {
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

@Composable private fun Lock(color: Color) {
    Canvas(Modifier.size(14.dp)) {
        val s = 1.6.dp.toPx()
        drawRect(color, Offset(size.width * .15f, size.height * .45f), Size(size.width * .7f, size.height * .5f))
        drawArc(color, 180f, 180f, false, Offset(size.width * .28f, size.height * .05f), Size(size.width * .44f, size.height * .7f), style = androidx.compose.ui.graphics.drawscope.Stroke(s))
    }
}
