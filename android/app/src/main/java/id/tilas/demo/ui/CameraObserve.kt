package id.tilas.demo.ui

import id.tilas.demo.CameraFrame
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.layout.onSizeChanged
import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.SystemClock
import android.util.Log
import android.util.Size
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.android.gms.tasks.Task
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import id.tilas.demo.EvidenceFiles
import id.tilas.demo.PhotoCheck
import id.tilas.demo.PhotoTier
import id.tilas.demo.PhotoVerdict
import id.tilas.demo.Prompt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

private class Shot(val bitmap: Bitmap, val verdict: PhotoVerdict, val file: File)

/** Full-screen OBSERVE camera. Denying the permission or closing returns to the sketch fallback. */
@Composable fun CameraObserve(prompt: Prompt, placeId: String, busy: Boolean, onUse: (PhotoVerdict, File) -> Unit, onClose: () -> Unit) {
    val context = LocalContext.current
    var granted by remember { mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) }
    var asked by remember { mutableStateOf(false) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted = it; asked = true }
    LaunchedEffect(Unit) { if (!granted) launcher.launch(Manifest.permission.CAMERA) }
    var shot by remember { mutableStateOf<Shot?>(null) }
    var working by remember { mutableStateOf(false) }
    var failure by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val capture = remember {
        ImageCapture.Builder().setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .setResolutionSelector(ResolutionSelector.Builder().setResolutionStrategy(
                ResolutionStrategy(Size(1280, 960), ResolutionStrategy.FALLBACK_RULE_CLOSEST_LOWER_THEN_HIGHER)).build())
            .build()
    }

    var viewSize by remember { mutableStateOf(IntSize.Zero) }
    Box(Modifier.fillMaxSize().background(Color.Black).onSizeChanged { viewSize = it }) {
        val current = shot
        when {
            !granted -> Column(Modifier.align(Alignment.Center).padding(24.dp).background(Cream, RoundedCornerShape(14.dp)).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Kamera belum diizinkan", style = MaterialTheme.typography.titleLarge, color = Ink)
                Text("Foto hanya diperiksa di HP ini. Tanpa kamera, sketsa tetap bisa dipakai.", color = Ink)
                if (asked) PostalAction("Izinkan kamera") { launcher.launch(Manifest.permission.CAMERA) }
                OutlinedButton(onClose, Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Kembali ke sketsa") }
            }
            current != null -> ShotResult(current, prompt, busy, retake = { current.bitmap.recycle(); shot = null }, use = { onUse(current.verdict, current.file) })
            else -> {
                CameraPreview(capture)
                Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth().background(Color.Black.copy(alpha = .55f)).navigationBarsPadding().padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(prompt.instruction, color = PaperWhite, style = MaterialTheme.typography.bodyMedium)
                    failure?.let { Text(it, color = Gold, style = MaterialTheme.typography.bodySmall) }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(28.dp)) {
                        TextButton(onClose, Modifier.heightIn(min = 48.dp)) { Text("Pakai sketsa", color = PaperWhite) }
                        Button(
                            onClick = {
                                working = true; failure = null
                                capture.takePicture(ContextCompat.getMainExecutor(context), object : ImageCapture.OnImageCapturedCallback() {
                                    override fun onCaptureSuccess(image: ImageProxy) {
                                        val rotation = image.imageInfo.rotationDegrees
                                        // Keep only what the preview showed (it centre-crops the 4:3 frame to fill the screen).
                                        val full = image.toBitmap(); image.close()
                                        val crop = CameraFrame.visibleCrop(full.width, full.height, rotation, viewSize.width, viewSize.height)
                                        val raw = if (crop.width == full.width && crop.height == full.height) full
                                            else Bitmap.createBitmap(full, crop.left, crop.top, crop.width, crop.height).also { full.recycle() }
                                        scope.launch {
                                            try { shot = analyze(context, raw, rotation, prompt.id, placeId) }
                                            catch (e: Exception) { Log.w("TilasPhoto", "analysis failed", e); failure = "Foto gagal diperiksa. Coba lagi." }
                                            finally { working = false }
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

@Composable private fun IconClose(modifier: Modifier, onClose: () -> Unit) {
    TextButton(onClose, modifier.statusBarsPadding().padding(8.dp).heightIn(min = 48.dp)) { Text("Tutup", color = PaperWhite) }
}

@Composable private fun CameraPreview(capture: ImageCapture) {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    AndroidView({ ctx ->
        PreviewView(ctx).also { view ->
            val future = ProcessCameraProvider.getInstance(ctx)
            future.addListener({
                val preview = Preview.Builder().build().also { it.setSurfaceProvider(view.surfaceProvider) }
                future.get().run { unbindAll(); bindToLifecycle(owner, CameraSelector.DEFAULT_BACK_CAMERA, preview, capture) }
            }, ContextCompat.getMainExecutor(ctx))
        }
    }, Modifier.fillMaxSize())
    // Release the camera on leave so the AR scene or another app can open it.
    DisposableEffect(Unit) { onDispose { ProcessCameraProvider.getInstance(context).let { f -> f.addListener({ f.get().unbindAll() }, ContextCompat.getMainExecutor(context)) } } }
}

@Composable private fun ShotResult(shot: Shot, prompt: Prompt, busy: Boolean, retake: () -> Unit, use: () -> Unit) {
    val v = shot.verdict
    val trace = "Jejak " + prompt.id.replaceFirstChar { it.uppercase() }
    Column(Modifier.fillMaxSize().background(Cream).statusBarsPadding().navigationBarsPadding().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Image(shot.bitmap.asImageBitmap(), "Foto jejak yang baru diambil", Modifier.fillMaxWidth().weight(1f).background(Ink, RoundedCornerShape(10.dp)), contentScale = ContentScale.Fit)
        Text(when {
            v.tier == PhotoTier.REJECT -> "Foto belum bisa dipakai"
            v.diceBonus > 0 -> "Jejak sangat jelas ★ · +1 dadu"
            v.tier == PhotoTier.SHARP -> "Foto tajam"
            else -> "Foto cukup jelas"
        }, style = MaterialTheme.typography.titleLarge, color = if (v.diceBonus > 0) Green else Ink)
        Text(when {
            v.tier == PhotoTier.REJECT -> v.reasons.joinToString(" · ") + ". Ambil ulang dengan cahaya cukup dan tangan diam."
            v.diceBonus > 0 -> "$trace terbaca. Dadumu nanti ditambah 1 (maksimal 6)."
            v.signalMatched -> "$trace terbaca, tetapi foto kurang tajam untuk bonus."
            else -> "$trace belum terbaca dari foto ini. Foto tetap bisa dipakai tanpa bonus."
        }, color = Ink)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(retake, Modifier.weight(1f).heightIn(min = 48.dp)) { Text("Ambil ulang") }
            Button(use, Modifier.weight(1f).heightIn(min = 48.dp), enabled = v.tier != PhotoTier.REJECT && !busy,
                colors = ButtonDefaults.buttonColors(containerColor = Red)) { Text("Pakai foto ini", color = PaperWhite) }
        }
    }
}

private suspend fun analyze(context: Context, raw: Bitmap, rotation: Int, path: String, placeId: String): Shot = withContext(Dispatchers.Default) {
    val start = SystemClock.elapsedRealtime()
    val bitmap = EvidenceFiles.upright(raw, rotation)
    val (gray, w, h) = EvidenceFiles.grayscale(bitmap)
    val text = if (path == "aksara") recognise(bitmap) else null
    val verdict = PhotoCheck.analyze(gray, w, h, path, text)
    val file = withContext(Dispatchers.IO) { EvidenceFiles.savePhoto(context, bitmap, placeId) }
    Log.i("TilasPhoto", "path=$path tier=${verdict.tier} matched=${verdict.signalMatched} reasons=${verdict.reasons} ${bitmap.width}x${bitmap.height} ${SystemClock.elapsedRealtime() - start}ms")
    Shot(bitmap, verdict, file)
}

/** Bundled ML Kit model: runs offline, no Play Services. A failure means "no text", never a crash. */
private suspend fun recognise(bitmap: Bitmap): String? {
    val client = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    return try { client.process(InputImage.fromBitmap(bitmap, 0)).await().text } catch (e: Exception) { Log.w("TilasPhoto", "ocr failed", e); null } finally { client.close() }
}

private suspend fun <T> Task<T>.await(): T = suspendCancellableCoroutine { c ->
    addOnSuccessListener { c.resume(it) }
    addOnFailureListener { c.resumeWithException(it) }
}
