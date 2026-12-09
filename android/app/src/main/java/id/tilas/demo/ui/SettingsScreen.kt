package id.tilas.demo.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.tilas.demo.AppSettings
import id.tilas.demo.BuildConfig

/** Pengaturan: player toggles, the guide, credits, and a guarded progress reset. */
@Composable fun SettingsScreen(busy: Boolean, onGuide: () -> Unit, onReset: () -> Unit, onClose: () -> Unit) {
    val music by AppSettings.music.collectAsState()
    val effects by AppSettings.effects.collectAsState()
    val animations by AppSettings.animations.collectAsState()
    val haptics by AppSettings.haptics.collectAsState()
    var confirm by remember { mutableIntStateOf(0) }
    val uri = LocalUriHandler.current
    Box(Modifier.fillMaxSize().background(Cream)) {
        Canvas(Modifier.fillMaxSize()) { halftone(Ink.copy(alpha = .05f), 16f, 1.2f) }
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                RoundPaperButton("Kembali ke peta", size = 44.dp, onClick = onClose) { Glyph("back") }
                Text("Pengaturan", fontFamily = Fraunces, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = Ink)
            }
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)) {
                LetterPaper {
                    Toggle("Musik", "Lagu latar dan musik pengantar surat", music, AppSettings::setMusic)
                    Toggle("Efek suara", "Bunyi tombol, kamera, cap, kartu, dan kabut", effects, AppSettings::setEffects)
                    Toggle("Animasi", "Mati: surat langsung terbuka, peta dan kartu tidak bergerak", animations, AppSettings::setAnimations)
                    Toggle("Getaran", "Getar saat kocok cap, memilih landmark, dan kabut terangkat", haptics, AppSettings::setHaptics)
                }
                LetterPaper {
                    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable(role = Role.Button, onClick = onGuide), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Cara bermain", fontWeight = FontWeight.Bold, color = Ink)
                            Text("Putar kembali intro dan panduan bermain", fontSize = 12.sp, color = Ink.copy(alpha = .7f))
                        }
                        Text("›", fontSize = 22.sp, color = Ink)
                    }
                }
                LetterPaper {
                    Text("Kredit & sumber", fontWeight = FontWeight.Bold, color = Ink)
                    Text("Peta OpenFreeMap · OpenMapTiles ↗", Modifier.clickable { uri.openUri("https://openfreemap.org") }, fontSize = 12.sp, color = AirBlue)
                    Text("© OpenStreetMap kontributor (ODbL) ↗", Modifier.clickable { uri.openUri("https://www.openstreetmap.org/copyright") }, fontSize = 12.sp, color = AirBlue)
                    Text("Tim Tilas", fontSize = 12.sp, color = Ink.copy(alpha = .8f))
                    Text("Musik: Google Lyria · Efek suara: ElevenLabs", fontSize = 12.sp, color = Ink.copy(alpha = .8f))
                    Text("Tilas · Kantor Pos Halimun · versi ${BuildConfig.VERSION_NAME}", fontSize = 11.sp, color = Green)
                }
                LetterPaper {
                    Text("Reset progres", fontWeight = FontWeight.Bold, color = Ink)
                    Text("Menghapus semua kartu pos, foto, dan catatan. Kabut kembali menutupi kota.", fontSize = 12.sp, color = Ink.copy(alpha = .8f))
                    OutlinedButton(onClick = { confirm = 1 }, enabled = !busy, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                        shape = RoundedCornerShape(10.dp)) { Text("Reset progres", color = Red) }
                }
            }
        }
    }
    // Two steps: a slip of the thumb never wipes the Album.
    if (confirm > 0) AlertDialog(onDismissRequest = { confirm = 0 },
        title = { Text(if (confirm == 1) "Hapus semua progres?" else "Yakin? Ini tidak bisa dibatalkan.") },
        text = { Text(if (confirm == 1) "Semua kartu pos di Album, foto, dan catatan akan dihapus." else "Album kosong dan semua kecamatan kembali berkabut.") },
        confirmButton = { TextButton(onClick = { if (confirm == 1) confirm = 2 else { confirm = 0; onReset() } }) {
            Text(if (confirm == 1) "Lanjut" else "Hapus semua", color = Red) } },
        dismissButton = { TextButton(onClick = { confirm = 0 }) { Text("Batal") } })
}

@Composable private fun Toggle(title: String, detail: String, on: Boolean, set: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Bold, color = Ink)
            Text(detail, fontSize = 12.sp, color = Ink.copy(alpha = .7f))
        }
        Switch(on, set, colors = SwitchDefaults.colors(checkedTrackColor = Green))
    }
}
