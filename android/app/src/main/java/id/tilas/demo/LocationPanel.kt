package id.tilas.demo

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.SystemClock
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.delay
import java.util.Locale
import android.app.Activity
import android.content.pm.PackageManager

@Composable
fun LocationPanel() {
    val context = LocalContext.current
    var permissionVersion by remember { mutableIntStateOf(0) }
    var message by remember { mutableStateOf("Lokasi hanya dipakai selama layar ini aktif.") }
    var position by remember { mutableStateOf<PositionFix?>(null) }
    var now by remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }
    var showMap by remember { mutableStateOf(false) }
    var rationale by remember { mutableStateOf(false) }
    val catalog = remember { runCatching { SurveyCatalog.load(context) }.getOrElse { SurveyCatalog(emptyList(), listOf("Katalog tidak valid; titik live dinonaktifkan.")) } }
    val gates = remember(catalog) { catalog.places.associate { it.id to ArrivalGate(it.center, it.radiusM) } }
    val arrivals = remember { mutableStateMapOf<String, ArrivalStatus>() }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        permissionVersion++; position = null
        if (result.values.none { it }) message = "Izin ditolak. Demo tetap tersedia; bila dialog tidak muncul lagi, buka Pengaturan izin aplikasi."
    }
    ObservePosition(permissionVersion, onStatus = { message = it; position = null }) { fix ->
        position = fix
        val tick = SystemClock.elapsedRealtime()
        gates.forEach { (id, gate) -> arrivals[id] = gate.update(fix, tick) }
    }
    LaunchedEffect(Unit) { while (true) { now = SystemClock.elapsedRealtime(); delay(1000) } }
    val fresh = position?.takeIf { now - it.elapsedMs in 0..10_000 }
    Text("Peta & GPS nyata", style = MaterialTheme.typography.headlineMedium)
    Text("Tidak mengubah progres Demo. Lokasi tidak dikirim ke backend. Saat memuat peta, penyedia tile menerima permintaan area peta yang ditampilkan.")
    Text(message)
    Button(onClick = {
        if (context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) permissionVersion++
        else if ((context as? Activity)?.shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_FINE_LOCATION) == true) rationale = true
        else launcher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
    }) { Text("Aktifkan lokasi") }
    if (rationale) AlertDialog(onDismissRequest = { rationale = false }, title = { Text("Lokasi untuk kedatangan") },
        text = { Text("Lokasi presisi membantu mengukur jarak ke titik survei. Pembacaan berhenti saat layar peta ditinggalkan. Anda tetap bisa bermain Demo tanpa izin ini.") },
        confirmButton = { TextButton(onClick = { rationale = false; launcher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)) }) { Text("Lanjutkan") } },
        dismissButton = { TextButton(onClick = { rationale = false }) { Text("Tetap tanpa lokasi") } })
    TextButton(onClick = { context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))) }) { Text("Pengaturan izin aplikasi") }
    if (fresh != null) {
        Text(String.format(Locale.ROOT, "Posisi %.6f, %.6f\nAkurasi ±%.1f m • usia %d dtk", fresh.point.lat, fresh.point.lon, fresh.accuracyM, (now - fresh.elapsedMs).coerceAtLeast(0) / 1000))
        if (fresh.mock) Text("Lokasi mock/simulasi • tidak berlaku untuk surat live")
        if (fresh.accuracyM > 25) Text("Menunggu posisi lebih akurat (target ≤25 m)")
    } else Text("Belum ada posisi segar (maksimal 10 detik). Tidak ada surat live yang dibuka.")
    if (showMap) OsmMap(fresh, catalog.places)
    else OutlinedButton(onClick = { showMap = true }, modifier = Modifier.fillMaxWidth()) { Text("Muat peta OSM (internet)") }
    Text("Daftar titik live", style = MaterialTheme.typography.titleLarge)
    if (catalog.places.isEmpty()) Text("0 titik diterbitkan. Koordinat, akses, batas kota, dan sumber masih menunggu survei. Gunakan Peta Demo untuk bermain.")
    catalog.review.forEach { Text(it, style = MaterialTheme.typography.bodySmall) }
    catalog.places.forEach { place ->
        Text(place.name, style = MaterialTheme.typography.titleMedium)
        Text(place.accessNote)
        val arrival = arrivals[place.id]
        Text(arrival?.let { "${it.message} • ${it.distanceM?.toInt()} m • ${it.count}/2" } ?: "Menunggu posisi")
        Text("Penerbitan pertemuan live menunggu konten produksi M3; M2 hanya memvalidasi kedatangan.", style = MaterialTheme.typography.bodySmall)
    }
    val fixtureAliases = mapOf("tugu-pahlawan" to listOf("Tugu Pahlawan", "Monumen Tugu Pahlawan"))
    Text("Contoh pencocokan alias (Demo): MONUMEN TUGU PAHLAWAN → ${AliasMatcher.match("MONUMEN TUGU PAHLAWAN", fixtureAliases).single()}. chapterId tematis tetap terpisah dari identitas tokoh.", style = MaterialTheme.typography.bodySmall)
}
