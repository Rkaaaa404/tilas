package id.tilas.demo

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import okhttp3.Cache
import okhttp3.OkHttpClient
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.module.http.HttpRequestUtil
import org.maplibre.android.style.layers.CircleLayer
import org.maplibre.android.style.layers.PropertyFactory.*
import org.maplibre.android.style.sources.GeoJsonSource
import java.io.File

private object MapNetworking {
    private var initialized = false
    @Synchronized fun initialize(context: Context) {
        if (initialized) return
        MapLibre.getInstance(context.applicationContext)
        val client = OkHttpClient.Builder()
            .cache(Cache(File(context.applicationContext.cacheDir, "osm-http"), 32L * 1024 * 1024))
            .addInterceptor { chain ->
                chain.proceed(chain.request().newBuilder()
                    .header("User-Agent", "Tilas/0.2.0 (Android; https://github.com/Rkaaaa404/tilas)").build())
            }
            .addNetworkInterceptor { chain ->
                val response = chain.proceed(chain.request())
                if (response.header("Cache-Control") == null && response.header("Expires") == null)
                    response.newBuilder().header("Cache-Control", "public, max-age=604800").build()
                else response
            }.build()
        HttpRequestUtil.setOkHttpClient(client)
        initialized = true
    }
}

@Composable
fun OsmMap(position: PositionFix?, places: List<SurveyPlace>) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val uri = LocalUriHandler.current
    var status by remember { mutableStateOf("Memuat peta OSM… Jika tile gagal, daftar lokasi di bawah tetap dapat dibaca.") }
    var style by remember { mutableStateOf<Style?>(null) }
    val mapView = remember {
        MapNetworking.initialize(context)
        MapView(context).apply { onCreate(null) }
    }
    DisposableEffect(mapView, lifecycle) {
        var started = false
        var resumed = false
        fun sync() {
            val shouldStart = lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)
            val shouldResume = lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
            if (resumed && !shouldResume) { mapView.onPause(); resumed = false }
            if (started && !shouldStart) { mapView.onStop(); started = false }
            if (!started && shouldStart) { mapView.onStart(); started = true }
            if (!resumed && shouldResume) { mapView.onResume(); resumed = true }
        }
        val observer = LifecycleEventObserver { _, _ -> sync() }
        lifecycle.addObserver(observer); sync()
        onDispose {
            lifecycle.removeObserver(observer)
            if (resumed) mapView.onPause()
            if (started) mapView.onStop()
            mapView.onDestroy()
        }
    }
    LaunchedEffect(mapView) {
        mapView.addOnDidFailLoadingMapListener { status = "Peta gagal dimuat. Gunakan daftar lokasi atau kembali ke Demo." }
        mapView.getMapAsync { map ->
            // City viewport only. It is NOT an interaction/survey coordinate.
            map.cameraPosition = CameraPosition.Builder().target(LatLng(-7.25, 112.75)).zoom(11.0).build()
            map.setMaxZoomPreference(19.0)
            map.setStyle(Style.Builder().fromJson(context.assets.open("maps/osm-raster.json").bufferedReader().use { it.readText() })) { ready ->
                ready.addSource(GeoJsonSource("device-position", "{\"type\":\"FeatureCollection\",\"features\":[]}"))
                ready.addLayer(CircleLayer("device-dot", "device-position").withProperties(circleRadius(7f), circleColor("#49766B"), circleStrokeColor("#FFFFFF"), circleStrokeWidth(2f)))
                val points = places.joinToString(",") { "{\"type\":\"Feature\",\"properties\":{},\"geometry\":{\"type\":\"Point\",\"coordinates\":[${it.center.lon},${it.center.lat}]}}" }
                ready.addSource(GeoJsonSource("survey-points", "{\"type\":\"FeatureCollection\",\"features\":[$points]}"))
                ready.addLayer(CircleLayer("survey-dots", "survey-points").withProperties(circleRadius(9f), circleColor("#A23A35")))
                style = ready
                status = "Peta OSM • geser/perbesar untuk menjelajah. Tile memerlukan internet; daftar tetap tersedia bila tile kosong."
            }
        }
    }
    LaunchedEffect(position, style) {
        val json = position?.let { "{\"type\":\"Point\",\"coordinates\":[${it.point.lon},${it.point.lat}]}" }
            ?: "{\"type\":\"FeatureCollection\",\"features\":[]}"
        style?.getSourceAs<GeoJsonSource>("device-position")?.setGeoJson(json)
    }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        AndroidView(factory = { mapView }, modifier = Modifier.fillMaxWidth().height(280.dp))
        TextButton(onClick = { uri.openUri("https://www.openstreetmap.org/copyright") }) { Text("© OpenStreetMap contributors") }
        Text(status, style = MaterialTheme.typography.bodySmall)
        if (position != null) OutlinedButton(onClick = {
            mapView.getMapAsync { it.cameraPosition = CameraPosition.Builder().target(LatLng(position.point.lat, position.point.lon)).zoom(16.0).build() }
        }) { Text("Pusatkan posisi saya") }
    }
}
