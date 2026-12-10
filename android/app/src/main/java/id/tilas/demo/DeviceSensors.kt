package id.tilas.demo

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.GeomagneticField
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Bundle
import android.os.Looper
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicReference
import kotlin.math.log10
import kotlin.math.roundToInt
import kotlin.math.sqrt

fun hasLocationPermission(context: Context) =
    context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
        context.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

fun hasMicPermission(context: Context) =
    context.checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED

@Composable
fun ObservePosition(permissionVersion: Int, onStatus: (String) -> Unit, onFix: (PositionFix) -> Unit) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val status by rememberUpdatedState(onStatus)
    val fix by rememberUpdatedState(onFix)
    DisposableEffect(context, lifecycle, permissionVersion) {
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                fix(PositionFix(GeoPoint(location.latitude, location.longitude), location.accuracy.toDouble(), location.elapsedRealtimeNanos / 1_000_000, location.isFromMockProvider))
            }
            override fun onProviderEnabled(provider: String) { status("Lokasi aktif • menunggu bacaan baru") }
            override fun onProviderDisabled(provider: String) { status("Penyedia $provider nonaktif; aktifkan Lokasi di pengaturan HP") }
            @Deprecated("Legacy callback") override fun onStatusChanged(provider: String?, state: Int, extras: Bundle?) = Unit
        }
        fun stop() { manager.removeUpdates(listener) }
        fun start() {
            stop()
            val fine = context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
            if (!hasLocationPermission(context)) { status("Izin lokasi belum diberikan. Peta dan Album tetap bisa dibuka."); return }
            val providers = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
                .filter { (fine || it != LocationManager.GPS_PROVIDER) && manager.isProviderEnabled(it) }
            if (providers.isEmpty()) { status("Lokasi HP nonaktif atau penyedia tidak tersedia"); return }
            try {
                providers.forEach { manager.requestLocationUpdates(it, 1000L, 0f, listener, Looper.getMainLooper()) }
                status(if (fine) "GPS aktif • menunggu posisi segar" else "Lokasi perkiraan • mungkin belum cukup akurat untuk membuka surat")
            } catch (_: SecurityException) { stop(); status("Izin lokasi dicabut. Beri izin lagi di pengaturan HP.") }
        }
        val observer = LifecycleEventObserver { _, event ->
            when (event) { Lifecycle.Event.ON_RESUME -> start(); Lifecycle.Event.ON_PAUSE -> stop(); else -> Unit }
        }
        lifecycle.addObserver(observer)
        if (lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) start()
        onDispose { lifecycle.removeObserver(observer); stop() }
    }
}

@Composable
fun ObserveShake(enabled: Boolean, onDebug: (String) -> Unit, onShake: () -> Unit) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val debug by rememberUpdatedState(onDebug)
    val shake by rememberUpdatedState(onShake)
    DisposableEffect(enabled, lifecycle) {
        val manager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val sensor = manager.getDefaultSensor(Sensor.TYPE_LINEAR_ACCELERATION) ?: manager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val detector = ShakeDetector(linearSensor = sensor?.type == Sensor.TYPE_LINEAR_ACCELERATION)
        val listener = object : SensorEventListener {
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            override fun onSensorChanged(event: SensorEvent) {
                val n = detector.sample(event.values[0], event.values[1], event.values[2], event.timestamp / 1_000_000)
                if (n == 0) return
                debug("Kocokan $n/${ShakeDetector.SHAKES} terdeteksi")
                if (n >= ShakeDetector.SHAKES) manager.unregisterListener(this)
                shake()
            }
        }
        fun stop() { detector.disarm(); manager.unregisterListener(listener) }
        fun start() {
            stop()
            if (!enabled) return
            if (sensor == null) { debug("Akselerometer tidak tersedia • gunakan tombol lempar"); return }
            detector.arm()
            if (!manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_GAME)) debug("Sensor tidak dapat diaktifkan • gunakan tombol")
            else debug("Siap • kocok HP, berhenti sejenak, ulangi tiga kali")
        }
        val observer = LifecycleEventObserver { _, event ->
            when (event) { Lifecycle.Event.ON_RESUME -> start(); Lifecycle.Event.ON_PAUSE -> stop(); else -> Unit }
        }
        lifecycle.addObserver(observer)
        if (lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) start()
        onDispose { lifecycle.removeObserver(observer); stop() }
    }
}

private fun openAudioRecord(context: Context, source: Int, bufBytes: Int): AudioRecord? {
    if (context.checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) return null
    val r = try {
        AudioRecord(source, 16_000, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, bufBytes)
    } catch (_: SecurityException) { return null } catch (_: IllegalArgumentException) { return null }
    if (r.state == AudioRecord.STATE_INITIALIZED) return r
    r.release()
    return null
}

/** Streams 20 ms microphone loudness frames (dBFS); audio is never written to disk or sent over the network. */
@Composable
fun ObserveBlow(enabled: Boolean, onFrame: (Float) -> Unit) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val deliver by rememberUpdatedState(onFrame)
    val scope = rememberCoroutineScope()
    DisposableEffect(enabled, lifecycle) {
        var job: Job? = null
        val active = AtomicReference<AudioRecord?>(null)
        fun stop() {
            job?.cancel()
            active.getAndSet(null)?.let { try { it.stop() } catch (_: IllegalStateException) {} }
        }
        fun start() {
            stop()
            if (!enabled || !hasMicPermission(context)) return
            val minBuf = AudioRecord.getMinBufferSize(16_000, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT)
            if (minBuf <= 0) return
            val bufBytes = maxOf(minBuf, 320 * 2 * 4)
            val prev = job
            job = scope.launch(Dispatchers.IO) {
                prev?.cancelAndJoin()
                val rec = openAudioRecord(context, MediaRecorder.AudioSource.VOICE_RECOGNITION, bufBytes)
                    ?: openAudioRecord(context, MediaRecorder.AudioSource.MIC, bufBytes) ?: return@launch
                active.set(rec)
                try {
                    if (!isActive) return@launch
                    rec.startRecording()
                    val frame = ShortArray(320)
                    while (isActive) {
                        val n = rec.read(frame, 0, frame.size)
                        if (n < 0) break
                        if (n == 0) continue
                        var sumSq = 0.0
                        for (i in 0 until n) { val s = frame[i].toDouble(); sumSq += s * s }
                        val rms = sqrt(sumSq / n)
                        val db = if (rms <= 0.0) -90f else (20.0 * log10(rms / 32768.0)).toFloat().coerceIn(-90f, 0f)
                        withContext(Dispatchers.Main) { if (isActive) deliver(db) }
                    }
                } catch (_: SecurityException) {
                } catch (_: IllegalStateException) {
                } finally {
                    active.compareAndSet(rec, null)
                    try { rec.stop() } catch (_: IllegalStateException) {}
                    rec.release()
                }
            }
        }
        val observer = LifecycleEventObserver { _, event ->
            when (event) { Lifecycle.Event.ON_RESUME -> start(); Lifecycle.Event.ON_PAUSE -> stop(); else -> Unit }
        }
        lifecycle.addObserver(observer)
        if (lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) start()
        onDispose { lifecycle.removeObserver(observer); stop() }
    }
}

data class HeadingReading(
    val azimuthDeg: Double,
    val pitchDeg: Double,
    val rollDeg: Double,
    val accuracy: Int,
)

/** Compass heading where the back camera points in portrait, corrected for magnetic declination and smoothed. */
@Composable
fun ObserveHeading(enabled: Boolean, at: GeoPoint?, onUnavailable: () -> Unit, onReading: (HeadingReading) -> Unit) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val unavailable by rememberUpdatedState(onUnavailable)
    val deliver by rememberUpdatedState(onReading)
    val fieldKey = at?.let { (it.lat * 100.0).roundToInt() to (it.lon * 100.0).roundToInt() }
    val declination = remember(fieldKey) {
        at?.let { GeomagneticField(it.lat.toFloat(), it.lon.toFloat(), 0f, System.currentTimeMillis()).declination.toDouble() } ?: 0.0
    }
    val currentDeclination by rememberUpdatedState(declination)
    DisposableEffect(enabled, lifecycle) {
        val manager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val sensor = manager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val rotation = FloatArray(9)
        val remapped = FloatArray(9)
        val orientation = FloatArray(3)
        var smoothedAzimuth: Double? = null
        var lastEmitMs = Long.MIN_VALUE
        val listener = object : SensorEventListener {
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            override fun onSensorChanged(event: SensorEvent) {
                SensorManager.getRotationMatrixFromVector(rotation, event.values)
                // Remap so azimuth tracks the back camera axis when the phone is held upright in portrait.
                SensorManager.remapCoordinateSystem(rotation, SensorManager.AXIS_X, SensorManager.AXIS_Z, remapped)
                SensorManager.getOrientation(remapped, orientation)
                val rawAzimuth = Math.toDegrees(orientation[0].toDouble()) + currentDeclination
                val azimuth = HeadingCheck.smooth(smoothedAzimuth, rawAzimuth)
                smoothedAzimuth = azimuth
                val nowMs = event.timestamp / 1_000_000L
                if (lastEmitMs != Long.MIN_VALUE && nowMs - lastEmitMs < 100L) return
                lastEmitMs = nowMs
                deliver(
                    HeadingReading(
                        azimuthDeg = azimuth,
                        pitchDeg = Math.toDegrees(orientation[1].toDouble()),
                        rollDeg = Math.toDegrees(orientation[2].toDouble()),
                        accuracy = event.accuracy,
                    )
                )
            }
        }
        fun stop() {
            manager.unregisterListener(listener)
            smoothedAzimuth = null
            lastEmitMs = Long.MIN_VALUE
        }
        fun start() {
            stop()
            if (!enabled) return
            if (sensor == null || !manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)) {
                unavailable()
            }
        }
        val observer = LifecycleEventObserver { _, event ->
            when (event) { Lifecycle.Event.ON_RESUME -> start(); Lifecycle.Event.ON_PAUSE -> stop(); else -> Unit }
        }
        lifecycle.addObserver(observer)
        if (lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) start()
        onDispose { lifecycle.removeObserver(observer); stop() }
    }
}
