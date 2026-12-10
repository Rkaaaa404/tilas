package id.tilas.demo.ui

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Matrix
import android.hardware.SensorManager
import android.hardware.camera2.CameraCharacteristics
import android.net.Uri
import android.os.SystemClock
import android.provider.Settings
import android.util.Log
import android.util.Size
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.camera2.interop.Camera2CameraInfo
import androidx.camera.camera2.interop.ExperimentalCamera2Interop
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import id.tilas.demo.Bearing
import id.tilas.demo.CameraFrame
import id.tilas.demo.EvidenceFiles
import id.tilas.demo.GeoPoint
import id.tilas.demo.HeadingCheck
import id.tilas.demo.HeadingReading
import id.tilas.demo.LensInfo
import id.tilas.demo.NewView
import id.tilas.demo.ObserveHeading
import id.tilas.demo.PhotoCheck
import id.tilas.demo.PhotoVerdict
import id.tilas.demo.PositionFix
import id.tilas.demo.ViewAim
import id.tilas.demo.ViewAimRules
import id.tilas.demo.ViewGate
import id.tilas.demo.ViewPose
import id.tilas.demo.ViewSector
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

private class Shot(
    val bitmap: Bitmap,
    val verdict: PhotoVerdict,
    val cardFile: File?,
    val view: NewView?,
    val aim: ViewAim,
    val fix: PositionFix?,
) {
    fun discard() {
        if (!bitmap.isRecycled) bitmap.recycle()
        view?.photoPath?.let { File(it).delete() }
    }
}

/**
 * Full-screen camera for OBSERVE (card photo + silent survey copy) and Sudut Pandang (survey copy with compass HUD).
 */
@Composable
fun CameraObserve(
    instruction: String,
    placeId: String,
    landmark: GeoPoint,
    radiusM: Double,
    position: PositionFix?,
    doneSectors: Set<Int>,
    surveyMode: Boolean,
    busy: Boolean,
    debug: Boolean,
    onUse: (verdict: PhotoVerdict, cardPhoto: File?, view: NewView?, fix: PositionFix?) -> Unit,
    onClose: () -> Unit,
) {
    val context = LocalContext.current
    var granted by remember { mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) }
    var asked by remember { mutableStateOf(false) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted = it; asked = true }
    LaunchedEffect(Unit) { if (!granted) launcher.launch(Manifest.permission.CAMERA) }
    var shot by remember { mutableStateOf<Shot?>(null) }
    var usedShot by remember { mutableStateOf<Shot?>(null) }
    var working by remember { mutableStateOf(false) }
    var failure by remember { mutableStateOf<String?>(null) }
    var heading by remember { mutableStateOf<HeadingReading?>(null) }
    var everReliable by remember { mutableStateOf(false) }
    var sensorUnavailable by remember { mutableStateOf(false) }
    var compassTimedOut by remember { mutableStateOf(false) }
    var lens by remember { mutableStateOf<LensInfo?>(null) }
    var nowMs by remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }
    val scope = rememberCoroutineScope()
    val capture = remember {
        ImageCapture.Builder().setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .setResolutionSelector(ResolutionSelector.Builder().setResolutionStrategy(
                ResolutionStrategy(Size(2048, 1536), ResolutionStrategy.FALLBACK_RULE_CLOSEST_LOWER_THEN_HIGHER)).build())
            .build()
    }

    ObserveHeading(
        enabled = granted && shot == null,
        at = position?.point,
        onUnavailable = { sensorUnavailable = true },
        onReading = {
            heading = it
            if (it.accuracy >= SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM) everReliable = true
        },
    )
    LaunchedEffect(Unit) {
        delay(ViewAimRules.COMPASS_GIVE_UP_MS)
        if (!everReliable) compassTimedOut = true
    }
    LaunchedEffect(shot == null) {
        if (shot == null) {
            while (true) {
                nowMs = SystemClock.elapsedRealtime()
                delay(1000L)
            }
        }
    }
    DisposableEffect(Unit) {
        onDispose {
            val s = shot
            if (s != null && s !== usedShot) s.discard()
            else if (s != null && !s.bitmap.isRecycled) s.bitmap.recycle()
        }
    }

    val compassReliable = heading != null && heading!!.accuracy >= SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM
    val compassGaveUp = sensorUnavailable || compassTimedOut
    val gate = ViewGate.check(position, landmark, radiusM, nowMs, allowMock = debug)
    var pickedDebugSector by remember(placeId, doneSectors) {
        mutableIntStateOf((0 until ViewSector.COUNT).firstOrNull { it !in doneSectors } ?: 0)
    }
    val debugSector = if (debug && !gate.allowed) pickedDebugSector else null
    val aim = ViewAimRules.aim(gate, position, landmark, heading?.azimuthDeg, compassReliable, compassGaveUp, debugSector)

    var viewSize by remember { mutableStateOf(IntSize.Zero) }
    Box(Modifier.fillMaxSize().background(Color.Black).onSizeChanged { viewSize = it }) {
        val current = shot
        when {
            !granted -> Column(Modifier.align(Alignment.Center).padding(24.dp).background(Cream, RoundedCornerShape(14.dp)).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Kamera belum diizinkan", style = MaterialTheme.typography.titleLarge, color = Ink)
                Text(if (debug) "Foto hanya diperiksa di HP ini. Tanpa kamera, sketsa tetap bisa dipakai." else "Izinkan kamera untuk memotret jejak di lokasi.", color = Ink)
                if (asked) PostalAction("Izinkan kamera") { launcher.launch(Manifest.permission.CAMERA) }
                // A permanently denied permission can only be changed in the system settings.
                if (asked && !debug) OutlinedButton(onClick = {
                    context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}")))
                }, Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Pengaturan izin") }
                OutlinedButton(onClose, Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text(if (debug) "Kembali ke sketsa" else "Kembali") }
            }
            current != null -> ShotResult(
                shot = current,
                surveyMode = surveyMode,
                busy = busy,
                retake = { current.discard(); shot = null; usedShot = null },
                use = {
                    usedShot = current
                    onUse(current.verdict, current.cardFile, current.view, current.fix)
                },
            )
            else -> {
                CameraPreview(capture) { lens = it }
                if (surveyMode) {
                    SurveyHud(
                        modifier = Modifier.align(Alignment.TopCenter),
                        aim = aim,
                        position = position,
                        landmark = landmark,
                        heading = heading,
                        compassReliable = compassReliable,
                        doneSectors = doneSectors,
                        debugSector = debugSector,
                        onPickDebugSector = { pickedDebugSector = it },
                    )
                }
                Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth().background(Color.Black.copy(alpha = .55f)).navigationBarsPadding().padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(instruction, color = PaperWhite, style = MaterialTheme.typography.bodyMedium)
                    failure?.let { Text(it, color = Gold, style = MaterialTheme.typography.bodySmall) }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(28.dp)) {
                        TextButton(onClose, Modifier.heightIn(min = 48.dp)) { Text(if (debug) "Pakai sketsa" else "Kembali", color = PaperWhite) }
                        Button(
                            onClick = {
                                working = true; failure = null
                                Sfx.play(Sfx.Cue.SHUTTER)
                                val snapAim = aim
                                val snapFix = position
                                val snapHeading = heading
                                val snapLens = lens
                                val snapViewSize = viewSize
                                capture.takePicture(ContextCompat.getMainExecutor(context), object : ImageCapture.OnImageCapturedCallback() {
                                    override fun onCaptureSuccess(image: ImageProxy) {
                                        val rotation = image.imageInfo.rotationDegrees
                                        val full = image.toBitmap(); image.close()
                                        scope.launch {
                                            try {
                                                val result = analyze(
                                                    context = context,
                                                    full = full,
                                                    rotation = rotation,
                                                    viewSize = snapViewSize,
                                                    placeId = placeId,
                                                    surveyMode = surveyMode,
                                                    aim = snapAim,
                                                    fix = snapFix,
                                                    heading = snapHeading,
                                                    lens = snapLens,
                                                )
                                                if (isActive) shot = result else result.discard()
                                            } catch (e: CancellationException) {
                                                throw e
                                            } catch (e: Exception) {
                                                Log.w("TilasPhoto", "analysis failed", e)
                                                failure = "Foto gagal diperiksa. Coba lagi."
                                            } finally {
                                                working = false
                                            }
                                        }
                                    }
                                    override fun onError(exception: ImageCaptureException) { working = false; failure = "Kamera gagal mengambil foto. Coba lagi." }
                                })
                            },
                            enabled = !working,
                            modifier = Modifier.size(76.dp).border(4.dp, PaperWhite, CircleShape).semantics { contentDescription = "Potret" },
                            shape = CircleShape, colors = ButtonDefaults.buttonColors(containerColor = Red)
                        ) { if (working) CircularProgressIndicator(Modifier.size(24.dp), color = PaperWhite, strokeWidth = 3.dp) }
                        Spacer(Modifier.width(72.dp))
                    }
                }
                IconClose(Modifier.align(Alignment.TopEnd), onClose)
            }
        }
    }
}

@Composable
private fun SurveyHud(
    modifier: Modifier,
    aim: ViewAim,
    position: PositionFix?,
    landmark: GeoPoint,
    heading: HeadingReading?,
    compassReliable: Boolean,
    doneSectors: Set<Int>,
    debugSector: Int?,
    onPickDebugSector: (Int) -> Unit,
) {
    val line1 = when (aim) {
        is ViewAim.Ready -> {
            val name = ViewSector.NAMES[aim.sector]
            if (aim.sector !in doneSectors) "Sisi $name · baru!"
            else "Sisi $name · sudah tercatat (foto tetap disimpan)"
        }
        is ViewAim.Blocked -> aim.message
    }
    val line1Color = if (aim is ViewAim.Ready && aim.sector !in doneSectors) Green else Ink
    val hasDirection = compassReliable && heading != null && position != null
    val bearing = if (hasDirection) Bearing.initial(position!!.point, landmark) else 0.0
    val facing = hasDirection && HeadingCheck.facing(heading!!.azimuthDeg, bearing)
    Column(
        modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(top = 60.dp, start = 12.dp, end = 12.dp)
            .background(Cream.copy(alpha = 0.94f), RoundedCornerShape(12.dp))
            .border(1.dp, Ink.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (hasDirection) {
                CompassArrow(Bearing.signedDiff(bearing, heading!!.azimuthDeg).toFloat(), facing)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(line1, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = line1Color)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("${doneSectors.size}/${ViewSector.COUNT} sisi tercatat", style = MaterialTheme.typography.bodySmall, color = Ink)
                    if (facing) {
                        Text("Menghadap landmark ✓", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = Green)
                    }
                }
            }
        }
        if (debugSector != null) {
            Text("Sisi (debug)", style = MaterialTheme.typography.labelSmall, color = Ink)
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                for (sector in 0 until ViewSector.COUNT) {
                    val selected = sector == debugSector
                    Box(
                        Modifier
                            .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onPickDebugSector(sector) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            Modifier
                                .background(if (selected) Red else PaperWhite, RoundedCornerShape(8.dp))
                                .border(1.dp, if (selected) Red else Ink.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                        ) {
                            Text(
                                ViewSector.SHORT[sector],
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                color = if (selected) PaperWhite else Ink,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompassArrow(degrees: Float, facing: Boolean) {
    val color = if (facing) Green else Red
    val description = if (facing) "Menghadap landmark" else "Putar HP ke arah panah"
    val path = remember { Path() }
    Box(
        Modifier
            .size(36.dp)
            .background(PaperWhite, CircleShape)
            .border(1.5.dp, color, CircleShape)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(20.dp)) {
            rotate(degrees) {
                path.reset()
                path.moveTo(size.width / 2f, size.height * 0.1f)
                path.lineTo(size.width * 0.85f, size.height * 0.85f)
                path.lineTo(size.width / 2f, size.height * 0.68f)
                path.lineTo(size.width * 0.15f, size.height * 0.85f)
                path.close()
                drawPath(path, color)
            }
        }
    }
}

@Composable private fun IconClose(modifier: Modifier, onClose: () -> Unit) {
    TextButton(onClose, modifier.statusBarsPadding().padding(8.dp).heightIn(min = 48.dp)) { Text("Tutup", color = PaperWhite) }
}

@androidx.annotation.OptIn(ExperimentalCamera2Interop::class)
private fun readLensInfo(camera: Camera): LensInfo? {
    val info = Camera2CameraInfo.from(camera.cameraInfo)
    val focal = info.getCameraCharacteristic(CameraCharacteristics.LENS_INFO_AVAILABLE_FOCAL_LENGTHS)?.firstOrNull() ?: return null
    val sensor = info.getCameraCharacteristic(CameraCharacteristics.SENSOR_INFO_PHYSICAL_SIZE) ?: return null
    if (!focal.isFinite() || focal <= 0f || !sensor.width.isFinite() || sensor.width <= 0f || !sensor.height.isFinite() || sensor.height <= 0f) return null
    return LensInfo(focal.toDouble(), sensor.width.toDouble(), sensor.height.toDouble())
}

@Composable private fun CameraPreview(capture: ImageCapture, onLens: (LensInfo?) -> Unit) {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    val reportLens by rememberUpdatedState(onLens)
    AndroidView({ ctx ->
        PreviewView(ctx).also { view ->
            val future = ProcessCameraProvider.getInstance(ctx)
            future.addListener({
                val preview = Preview.Builder().build().also { it.setSurfaceProvider(view.surfaceProvider) }
                val camera = future.get().run { unbindAll(); bindToLifecycle(owner, CameraSelector.DEFAULT_BACK_CAMERA, preview, capture) }
                reportLens(readLensInfo(camera))
            }, ContextCompat.getMainExecutor(ctx))
        }
    }, Modifier.fillMaxSize())
    // Release the camera on leave so the AR scene or another app can open it.
    DisposableEffect(Unit) { onDispose { ProcessCameraProvider.getInstance(context).let { f -> f.addListener({ f.get().unbindAll() }, ContextCompat.getMainExecutor(context)) } } }
}

@Composable
private fun ShotResult(shot: Shot, surveyMode: Boolean, busy: Boolean, retake: () -> Unit, use: () -> Unit) {
    val v = shot.verdict
    val blocked = if (surveyMode) shot.aim as? ViewAim.Blocked else null
    val canUse = v.usable && blocked == null
    LaunchedEffect(shot) { Sfx.play(if (canUse) Sfx.Cue.PHOTO_OK else Sfx.Cue.PHOTO_RETAKE) }
    Column(Modifier.fillMaxSize().background(Cream).statusBarsPadding().navigationBarsPadding().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Image(shot.bitmap.asImageBitmap(), "Foto jejak yang baru diambil", Modifier.fillMaxWidth().weight(1f).background(Ink, RoundedCornerShape(10.dp)), contentScale = ContentScale.Fit)
        Text(when {
            !v.usable -> "Foto belum jelas"
            blocked != null -> "Belum bisa dicatat"
            else -> "Foto jelas ✓"
        }, style = MaterialTheme.typography.titleLarge, color = if (canUse) Green else Ink)
        Text(when {
            !v.usable && blocked != null -> v.reasons.joinToString(" · ") + ". Belum bisa dicatat: ${blocked.message}. Ambil ulang."
            !v.usable -> v.reasons.joinToString(" · ") + ". Ambil ulang dengan cahaya cukup dan tangan diam."
            blocked != null -> "Belum bisa dicatat: ${blocked.message}. Ambil ulang."
            else -> "Cukup terang dan tidak buram. Foto ini bisa dipakai."
        }, color = Ink)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(retake, Modifier.weight(1f).heightIn(min = 48.dp)) { Text("Ambil ulang") }
            Button(use, Modifier.weight(1f).heightIn(min = 48.dp), enabled = canUse && !busy,
                colors = ButtonDefaults.buttonColors(containerColor = Red)) { Text("Pakai foto ini", color = PaperWhite) }
        }
    }
}

private suspend fun analyze(
    context: Context,
    full: Bitmap,
    rotation: Int,
    viewSize: IntSize,
    placeId: String,
    surveyMode: Boolean,
    aim: ViewAim,
    fix: PositionFix?,
    heading: HeadingReading?,
    lens: LensInfo?,
): Shot = withContext(Dispatchers.Default) {
    val start = SystemClock.elapsedRealtime()
    var surveyFile: File? = null
    var view: NewView? = null
    var rawCrop: Bitmap? = null
    try {
        if (aim is ViewAim.Ready) {
            val scale = minOf(1f, EvidenceFiles.SURVEY_MAX_SIDE.toFloat() / maxOf(full.width, full.height))
            val surveyBitmap = if (rotation == 0 && scale == 1f) full else {
                val m = Matrix().apply { postScale(scale, scale); postRotate(rotation.toFloat()) }
                Bitmap.createBitmap(full, 0, 0, full.width, full.height, m, true)
            }
            val surveyW = surveyBitmap.width
            val surveyH = surveyBitmap.height
            try {
                surveyFile = withContext(Dispatchers.IO) { EvidenceFiles.saveSurveyPhoto(context, surveyBitmap, placeId) }
            } finally {
                if (surveyBitmap !== full) surveyBitmap.recycle()
            }
            val pose = when {
                heading != null -> ViewPose(heading.azimuthDeg, heading.pitchDeg, heading.rollDeg, heading.accuracy, aim.source)
                aim.source == "debug" -> ViewPose(0.0, 0.0, 0.0, 0, "debug")
                else -> null
            }
            view = NewView(aim.sector, surveyFile.path, surveyW, surveyH, pose, lens)
        }
        // Keep only what the preview showed (it centre-crops the 4:3 frame to fill the screen).
        val crop = CameraFrame.visibleCrop(full.width, full.height, rotation, viewSize.width, viewSize.height)
        rawCrop = if (crop.width == full.width && crop.height == full.height) full
            else Bitmap.createBitmap(full, crop.left, crop.top, crop.width, crop.height)
    } catch (e: Throwable) {
        surveyFile?.delete()
        throw e
    } finally {
        if (rawCrop !== full) full.recycle()
    }

    val cropped = rawCrop!!
    val bitmap = try {
        EvidenceFiles.upright(cropped, rotation)
    } catch (e: Throwable) {
        if (!cropped.isRecycled) cropped.recycle()
        surveyFile?.delete()
        throw e
    }
    try {
        val (gray, w, h) = EvidenceFiles.grayscale(bitmap)
        val verdict = PhotoCheck.analyze(gray, w, h)
        val cardFile = if (surveyMode) null else withContext(Dispatchers.IO) { EvidenceFiles.savePhoto(context, bitmap, placeId) }
        Log.i("TilasPhoto", "survey=$surveyMode usable=${verdict.usable} reasons=${verdict.reasons} ${bitmap.width}x${bitmap.height} aim=$aim ${SystemClock.elapsedRealtime() - start}ms")
        Shot(bitmap, verdict, cardFile, view, aim, fix)
    } catch (e: Throwable) {
        if (!bitmap.isRecycled) bitmap.recycle()
        surveyFile?.delete()
        throw e
    }
}
