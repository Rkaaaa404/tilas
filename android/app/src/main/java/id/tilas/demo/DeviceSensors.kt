package id.tilas.demo

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

fun hasLocationPermission(context: Context) =
    context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
        context.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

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
            if (!hasLocationPermission(context)) { status("Izin lokasi belum diberikan. Album dan Demo tetap tersedia."); return }
            val providers = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
                .filter { (fine || it != LocationManager.GPS_PROVIDER) && manager.isProviderEnabled(it) }
            if (providers.isEmpty()) { status("Lokasi HP nonaktif atau penyedia tidak tersedia"); return }
            try {
                providers.forEach { manager.requestLocationUpdates(it, 1000L, 0f, listener, Looper.getMainLooper()) }
                status(if (fine) "GPS aktif • menunggu posisi segar" else "Lokasi perkiraan • mungkin belum cukup akurat untuk membuka surat")
            } catch (_: SecurityException) { stop(); status("Izin lokasi dicabut. Beri izin lagi atau gunakan Demo.") }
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
        var lastCount = -1
        val listener = object : SensorEventListener {
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            override fun onSensorChanged(event: SensorEvent) {
                val fired = detector.sample(event.values[0], event.values[1], event.values[2], event.timestamp / 1_000_000)
                if (lastCount != detector.peakCount) { lastCount = detector.peakCount; debug("Sensor aktif • puncak ${detector.peakCount}/3") }
                if (fired) { debug("Satu kocokan terdeteksi • hasil sedang disimpan"); manager.unregisterListener(this); shake() }
            }
        }
        fun stop() { detector.disarm(); manager.unregisterListener(listener) }
        fun start() {
            stop()
            if (!enabled) return
            if (sensor == null) { debug("Akselerometer tidak tersedia • gunakan tombol lempar"); return }
            detector.arm(); lastCount = -1
            if (!manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_GAME)) debug("Sensor tidak dapat diaktifkan • gunakan tombol")
            else debug("Siap • kocok tiga kali singkat atau ketuk Lempar dadu")
        }
        val observer = LifecycleEventObserver { _, event ->
            when (event) { Lifecycle.Event.ON_RESUME -> start(); Lifecycle.Event.ON_PAUSE -> stop(); else -> Unit }
        }
        lifecycle.addObserver(observer)
        if (lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) start()
        onDispose { lifecycle.removeObserver(observer); stop() }
    }
}
