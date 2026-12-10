package id.tilas.demo.ui

import android.app.Activity
import android.content.Context
import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.foundation.background
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import id.tilas.demo.*
import id.tilas.demo.R
import okhttp3.Cache
import okhttp3.OkHttpClient
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.geometry.LatLngBounds
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.module.http.HttpRequestUtil
import org.maplibre.android.style.expressions.Expression
import org.maplibre.android.style.layers.*
import org.maplibre.android.style.layers.PropertyFactory.*
import org.maplibre.android.style.sources.GeoJsonSource
import java.io.File
import kotlin.math.cos
import kotlin.math.sin

private object MapNetworking {
    private var initialized = false
    @Synchronized fun initialize(context: Context) {
        if (initialized) return
        MapLibre.getInstance(context.applicationContext)
        val client = OkHttpClient.Builder()
            .cache(Cache(File(context.applicationContext.cacheDir, "osm-http"), 64L * 1024 * 1024))
            .addInterceptor { chain ->
                chain.proceed(chain.request().newBuilder().header("User-Agent", "Tilas/${BuildConfig.VERSION_NAME} (Android; https://github.com/Rkaaaa404/tilas)").build())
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

private const val EMPTY = """{"type":"FeatureCollection","features":[]}"""
/** A filter that matches no kecamatan. */
private val NONE = Expression.literal(false)

private class MapPrep(val styleJson: String, val maskJson: String, val icons: HashMap<String, Bitmap>)

/** Per-landmark pin scale for sprites that read too large on the map (the Album keeps the full sprite). */
private val PIN_SCALE = mapOf("taman-pelangi" to 0.9, "infinits-park" to 0.85)

/** Pin size by zoom, times the landmark's [PIN_SCALE]; the selected pin is drawn [selectedScale] times larger. */
private fun pinSize(selectedScale: Float) = Expression.product(
    Expression.interpolate(Expression.linear(), Expression.zoom(), Expression.stop(12, 0.5f), Expression.stop(15, 0.9f), Expression.stop(17, 1.55f)),
    Expression.switchCase(Expression.get("sel"), Expression.literal(selectedScale), Expression.literal(1f)),
    Expression.get("s"))
const val HOME_ZOOM = 14.4
const val FOCUS_ZOOM = 16.4
/** The Pusatkan button: close in on the player. */
const val USER_ZOOM = 18.0

/** Where the camera should go next; a new [nonce] re-triggers the same target. */
data class CameraRequest(val target: GeoPoint, val zoom: Double, val nonce: Long = System.nanoTime())

/** Three looks per landmark: captured, open (uncaptured and selected), or silhouette (uncaptured and not selected). */
private fun iconId(l: Landmark, captured: Boolean, selected: Boolean) =
    "lm-${l.id}-${if (captured) "c" else if (selected) "o" else "f"}"

private fun ring(center: GeoPoint, radiusM: Double): String {
    val dLat = radiusM / 111_320.0
    val dLon = radiusM / (111_320.0 * cos(Math.toRadians(center.lat)))
    val pts = (0..48).map { i -> val a = 2 * Math.PI * i / 48; "[${center.lon + dLon * cos(a)},${center.lat + dLat * sin(a)}]" }
    return """{"type":"Polygon","coordinates":[[${pts.joinToString(",")}]]}"""
}

private fun playerBitmap(context: Context): Bitmap {
    val sheet = context.assets.open("sprites/postbird.png").use { BitmapFactory.decodeStream(it) }
    val frame = Bitmap.createBitmap(sheet, 0, 0, 32, 32)
    return Bitmap.createScaledBitmap(frame, 112, 112, false).also { if (it !== frame) frame.recycle(); sheet.recycle() }
}

/**
 * The home map: OpenFreeMap vector tiles restyled as a paper diorama with extruded paper blocks. Zoom drives the tilt
 * ([MapTilt]: 2.5D far out, 3D close in); two-finger tilt is off, rotation stays. The camera stays over Surabaya and
 * a paper mask covers everything outside the city.
 * Halimun fog covers every kecamatan without a capture; landmarks stand on it as pixel standees.
 * Fog and standees are local GeoJSON, so the map stays playable when tiles cannot load.
 */
@Composable
fun DioramaMap(
    content: DemoContent, fogged: Set<String>, captured: Set<String>, fullCircle: Set<String> = emptySet(), selected: String?, position: PositionFix?,
    camera: CameraRequest?, onSelect: (String?) -> Unit, onCenterRegion: (Region?) -> Unit, modifier: Modifier = Modifier,
    lift: String? = null, liftProgress: Float = 0f,
) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val uri = LocalUriHandler.current
    val select by rememberUpdatedState(onSelect)
    val centerRegion by rememberUpdatedState(onCenterRegion)
    var style by remember { mutableStateOf<Style?>(null) }
    var map by remember { mutableStateOf<MapLibreMap?>(null) }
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
        // Assets and the 132 pin bitmaps are prepared off the main thread; the style callback only hands them over.
        val prep = withContext(Dispatchers.Default) {
            fun read(path: String) = context.assets.open(path).bufferedReader().use { it.readText() }
            val icons = HashMap<String, Bitmap>()
            content.catalog.landmarks.forEach { l ->
                icons[iconId(l, captured = true, selected = false)] = LandmarkIcons.of(context, l, captured = true, fogged = false)
                icons[iconId(l, captured = false, selected = true)] = LandmarkIcons.of(context, l, captured = false, fogged = false)
                icons[iconId(l, captured = false, selected = false)] = LandmarkIcons.of(context, l, captured = false, fogged = true)
            }
            icons["player"] = playerBitmap(context)
            MapPrep(read("maps/tilas-postal.json"), read("maps/surabaya-mask.geojson"), icons)
        }
        // getMapAsync may invoke its callback immediately; explicitly return to Android's UI thread after preparation.
        withContext(Dispatchers.Main.immediate) {
            mapView.getMapAsync { m ->
                val home = content.catalog.center.let { LatLng(it.lat, it.lon) }
                m.cameraPosition = CameraPosition.Builder().target(home).zoom(HOME_ZOOM).tilt(MapTilt.forZoom(HOME_ZOOM)).bearing(-12.0).build()
                m.setMinZoomPreference(11.5); m.setMaxZoomPreference(18.5)
                m.setLatLngBoundsForCameraTarget(content.regions.bounds.let { (sw, ne) -> LatLngBounds.from(ne.lat, ne.lon, sw.lat, sw.lon) })
                m.uiSettings.isTiltGesturesEnabled = false
                // Follow the zoom with the pitch during finger gestures only. A moveCamera() during animateCamera() cancels the
                // animation (the Pusatkan button stopped partway); programmatic moves already carry their final tilt.
                // Steps of 2°, not 0.5°: every extra camera move costs a frame plan, and finer steps measurably janked pinch zoom.
                var gesture = false
                m.addOnCameraMoveStartedListener { reason -> gesture = reason == MapLibreMap.OnCameraMoveStartedListener.REASON_API_GESTURE }
                m.addOnCameraMoveListener {
                    if (!gesture) return@addOnCameraMoveListener
                    val want = MapTilt.forZoom(m.cameraPosition.zoom)
                    if (kotlin.math.abs(m.cameraPosition.tilt - want) > 2.0) m.moveCamera(CameraUpdateFactory.tiltTo(want))
                }
                m.uiSettings.isAttributionEnabled = false
                m.uiSettings.isLogoEnabled = false
                m.uiSettings.isCompassEnabled = false
                m.addOnMapClickListener { ll ->
                    val id = m.queryRenderedFeatures(m.projection.toScreenLocation(ll), "landmarks").firstOrNull()?.getStringProperty("id")
                    if (id != null) {
                        if (AppSettings.haptics.value) mapView.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                        Sfx.play(Sfx.Cue.PIN_SELECT)
                    }
                    select(id)
                    true
                }
                m.addOnCameraIdleListener {
                    val t = m.cameraPosition.target ?: return@addOnCameraIdleListener
                    centerRegion(content.regions.at(GeoPoint(t.latitude, t.longitude)))
                }
                m.setStyle(Style.Builder().fromJson(prep.styleJson)) { ready ->
                    ready.addImages(prep.icons)
                    ready.addSource(GeoJsonSource("kecamatan", content.regions.geoJson))
                    ready.addSource(GeoJsonSource("outside", prep.maskJson))
                    ready.addLayer(FillLayer("outside-paper", "outside").withProperties(fillColor("#EFE6D2"), fillOpacity(0.97f)))
                    ready.addLayer(LineLayer("outside-edge", "outside").withProperties(lineColor("#20333D"), lineOpacity(0.45f), lineWidth(2f)))
                    val fog = RegionLook.FOGGED; val open = RegionLook.UNLOCKED
                    ready.addLayer(FillLayer("clear-fill", "kecamatan").withProperties(fillColor(open.fill), fillOpacity(open.fillOpacity)))
                    ready.addLayer(FillLayer("fog-fill", "kecamatan").withProperties(fillColor(fog.fill), fillOpacity(fog.fillOpacity)))
                    ready.addLayer(LineLayer("fog-edge", "kecamatan").withProperties(lineColor(fog.line), lineOpacity(0.6f), lineWidth(fog.lineWidth), lineDasharray(arrayOf(3f, 2f))))
                    ready.addSource(GeoJsonSource("clear-outline", EMPTY))
                    ready.addLayer(LineLayer("clear-halo", "clear-outline").withProperties(
                        lineColor("#FFFAEE"), lineOpacity(0.85f), lineWidth(RegionLook.HALO_WIDTH),
                        lineJoin(Property.LINE_JOIN_ROUND), lineCap(Property.LINE_CAP_ROUND)))
                    ready.addLayer(LineLayer("clear-edge", "clear-outline").withProperties(
                        lineColor(open.line), lineWidth(open.lineWidth),
                        lineJoin(Property.LINE_JOIN_ROUND), lineCap(Property.LINE_CAP_ROUND)))
                    // Fog-lift: the newly unlocked kecamatan keeps its fog here, above the clear look, until it fades on the map.
                    ready.addLayer(FillLayer("fog-lift", "kecamatan").withProperties(fillColor(fog.fill), fillOpacity(fog.fillOpacity)).withFilter(NONE))
                    ready.addLayer(LineLayer("fog-lift-edge", "kecamatan").withProperties(lineColor(fog.line), lineOpacity(0.6f), lineWidth(fog.lineWidth),
                        lineDasharray(arrayOf(3f, 2f))).withFilter(NONE))
                    ready.addSource(GeoJsonSource("unlock-ring", EMPTY))
                    ready.addLayer(FillLayer("ring-fill", "unlock-ring").withProperties(fillColor("#A23A35"), fillOpacity(0.12f)))
                    ready.addLayer(LineLayer("ring-line", "unlock-ring").withProperties(lineColor("#A23A35"), lineWidth(2.5f), lineDasharray(arrayOf(2f, 1.5f))))
                    ready.addSource(GeoJsonSource("device", EMPTY))
                    ready.addLayer(CircleLayer("device-halo", "device").withProperties(circleRadius(24f), circleColor("#49766B"), circleOpacity(0.22f),
                        circlePitchAlignment(Property.CIRCLE_PITCH_ALIGNMENT_MAP)))
                    ready.addLayer(SymbolLayer("player", "device").withProperties(iconImage("player"), iconAnchor("bottom"), iconAllowOverlap(true), iconIgnorePlacement(true)))
                    ready.addSource(GeoJsonSource("selected-pulse", EMPTY))
                    ready.addLayer(CircleLayer("selected-pulse", "selected-pulse").withProperties(circleRadius(0f), circleColor("#A23A35"), circleOpacity(0f),
                        circlePitchAlignment(Property.CIRCLE_PITCH_ALIGNMENT_MAP)))
                    ready.addSource(GeoJsonSource("full-circle", EMPTY))
                    ready.addLayer(CircleLayer("full-circle-halo", "full-circle").withProperties(
                        circleRadius(16f), circleColor("#C8963E"), circleOpacity(0.35f),
                        circleStrokeColor("#C8963E"), circleStrokeWidth(2.5f), circleStrokeOpacity(0.9f),
                        circlePitchAlignment(Property.CIRCLE_PITCH_ALIGNMENT_MAP)))
                    ready.addSource(GeoJsonSource("landmark-points", EMPTY))
                    ready.addLayer(SymbolLayer("landmarks", "landmark-points").withProperties(
                        iconImage(Expression.get("icon")), iconAnchor("bottom"), iconAllowOverlap(true), iconIgnorePlacement(true),
                        iconPitchAlignment(Property.ICON_PITCH_ALIGNMENT_VIEWPORT), symbolSortKey(Expression.get("z")),
                        iconSize(pinSize(1.3f))))
                    style = ready; map = m
                    (context as? Activity)?.reportFullyDrawn()
                }
            }
        }
    }
    LaunchedEffect(fogged, style) {
        val s = style ?: return@LaunchedEffect
        val ids = Expression.literal(fogged.toTypedArray())
        val clearRegions = content.regions.list.filter { it.id !in fogged }
        val clear = Expression.literal(clearRegions.map { it.id }.toTypedArray())
        s.getLayerAs<FillLayer>("fog-fill")?.setFilter(Expression.`in`(Expression.get("id"), ids))
        s.getLayerAs<LineLayer>("fog-edge")?.setFilter(Expression.`in`(Expression.get("id"), ids))
        s.getLayerAs<FillLayer>("clear-fill")?.setFilter(Expression.`in`(Expression.get("id"), clear))
        val outlineJson = withContext(Dispatchers.Default) {
            val lines = RegionOutline.of(clearRegions)
            if (lines.isEmpty()) EMPTY else {
                val coords = lines.joinToString(",") { line ->
                    "[${line.joinToString(",") { "[${it.lon},${it.lat}]" }}]"
                }
                """{"type":"MultiLineString","coordinates":[$coords]}"""
            }
        }
        s.getSourceAs<GeoJsonSource>("clear-outline")?.setGeoJson(outlineJson)
    }
    LaunchedEffect(captured, selected, style) {
        val s = style ?: return@LaunchedEffect
        val features = content.catalog.landmarks.joinToString(",") { l ->
            val sel = l.id == selected
            """{"type":"Feature","properties":{"id":"${l.id}","icon":"${iconId(l, l.id in captured, sel)}","sel":$sel,"s":${PIN_SCALE[l.id] ?: 1.0},"z":${if (sel) 2 else if (l.id in captured) 1 else 0}},""" +
                """"geometry":{"type":"Point","coordinates":[${l.point.lon},${l.point.lat}]}}"""
        }
        s.getSourceAs<GeoJsonSource>("landmark-points")?.setGeoJson("""{"type":"FeatureCollection","features":[$features]}""")
        s.getSourceAs<GeoJsonSource>("unlock-ring")?.setGeoJson(selected?.let { content.catalog[it] }?.let { ring(it.point, it.radiusM) } ?: EMPTY)
    }
    LaunchedEffect(fullCircle, style) {
        val s = style ?: return@LaunchedEffect
        val features = content.catalog.landmarks.filter { it.id in fullCircle }.joinToString(",") { l ->
            """{"type":"Feature","properties":{"id":"${l.id}"},"geometry":{"type":"Point","coordinates":[${l.point.lon},${l.point.lat}]}}"""
        }
        s.getSourceAs<GeoJsonSource>("full-circle")?.setGeoJson("""{"type":"FeatureCollection","features":[$features]}""")
    }
    // Selection feedback, all one-shot: the pin pops, the unlock ring fades in, and three pulses ring out, then stop.
    LaunchedEffect(selected, style) {
        val s = style ?: return@LaunchedEffect
        val l = selected?.let { content.catalog[it] }
        s.getSourceAs<GeoJsonSource>("selected-pulse")?.setGeoJson(l?.let { """{"type":"Point","coordinates":[${it.point.lon},${it.point.lat}]}""" } ?: EMPTY)
        val pin = s.getLayerAs<SymbolLayer>("landmarks"); val ringFill = s.getLayerAs<FillLayer>("ring-fill")
        val ringLine = s.getLayerAs<LineLayer>("ring-line"); val pulse = s.getLayerAs<CircleLayer>("selected-pulse")
        if (l == null || !motionOn()) {
            pin?.setProperties(iconSize(pinSize(1.3f))); ringFill?.setProperties(fillOpacity(0.12f)); ringLine?.setProperties(lineOpacity(1f))
            pulse?.setProperties(circleOpacity(0f)); return@LaunchedEffect
        }
        coroutineScope {
            launch { Animatable(1f).animateTo(1.3f, spring(dampingRatio = .4f, stiffness = 500f)) { pin?.setProperties(iconSize(pinSize(value))) } }
            launch { Animatable(0f).animateTo(1f, tween(320)) { ringFill?.setProperties(fillOpacity(0.12f * value)); ringLine?.setProperties(lineOpacity(value)) } }
            launch {
                repeat(3) {
                    Animatable(0f).animateTo(1f, tween(700, easing = LinearOutSlowInEasing)) {
                        pulse?.setProperties(circleRadius(10f + 34f * value), circleOpacity(.45f * (1f - value)))
                    }
                }
            }
        }
    }
    // Tiup Halimun: the active kecamatan stays on fog-lift and thins directly with liftProgress.
    LaunchedEffect(lift, style) {
        val s = style ?: return@LaunchedEffect
        val fill = s.getLayerAs<FillLayer>("fog-lift"); val edge = s.getLayerAs<LineLayer>("fog-lift-edge")
        val filter = if (lift == null) NONE else Expression.eq(Expression.get("id"), Expression.literal(lift))
        fill?.setFilter(filter); edge?.setFilter(filter)
    }
    LaunchedEffect(lift, liftProgress, style) {
        val s = style ?: return@LaunchedEffect
        if (lift == null) return@LaunchedEffect
        val alpha = (1f - liftProgress).coerceIn(0f, 1f)
        s.getLayerAs<FillLayer>("fog-lift")?.setProperties(fillOpacity(RegionLook.FOGGED.fillOpacity * alpha))
        s.getLayerAs<LineLayer>("fog-lift-edge")?.setProperties(lineOpacity(0.6f * alpha))
    }
    LaunchedEffect(position, style) {
        style?.getSourceAs<GeoJsonSource>("device")?.setGeoJson(position?.let { """{"type":"Point","coordinates":[${it.point.lon},${it.point.lat}]}""" } ?: EMPTY)
    }
    LaunchedEffect(camera, map) {
        val m = map ?: return@LaunchedEffect
        val c = camera ?: return@LaunchedEffect
        m.animateCamera(CameraUpdateFactory.newCameraPosition(CameraPosition.Builder().target(LatLng(c.target.lat, c.target.lon))
            .zoom(c.zoom).tilt(MapTilt.forZoom(c.zoom)).bearing(m.cameraPosition.bearing).build()), 900)
    }
    Box(modifier) {
        AndroidView(factory = { mapView }, modifier = Modifier.fillMaxSize())
        // Compact credit in the corner: tap to expand, ✕ (or a few seconds) to collapse; the expanded line links to OSM copyright.
        var credits by remember { mutableStateOf(false) }
        LaunchedEffect(credits) { if (credits) { kotlinx.coroutines.delay(8000); credits = false } }
        Row(Modifier.align(Alignment.BottomEnd).navigationBarsPadding().offset(y = 6.dp).padding(end = 6.dp)
            .background(PaperWhite.copy(alpha = .7f), RoundedCornerShape(50)), verticalAlignment = Alignment.CenterVertically) {
            if (credits) {
                Text("© OpenFreeMap · © OpenMapTiles · © OpenStreetMap ↗", Modifier.clickable { uri.openUri("https://www.openstreetmap.org/copyright") }
                    .padding(start = 8.dp, top = 3.dp, bottom = 3.dp, end = 4.dp), fontSize = 8.sp, color = Ink.copy(alpha = .75f))
                Text("✕", Modifier.semantics { contentDescription = "Tutup kredit peta" }.clickable { credits = false }
                    .padding(horizontal = 8.dp, vertical = 3.dp), fontSize = 9.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = Ink.copy(alpha = .75f))
            } else Text("© OpenStreetMap", Modifier.clickable { credits = true }.padding(horizontal = 7.dp, vertical = 3.dp), fontSize = 8.sp, color = Ink.copy(alpha = .6f))
        }
    }
}

