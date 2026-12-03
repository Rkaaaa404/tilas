package id.tilas.demo.ui.ar

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.util.Log
import android.view.MotionEvent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas as ComposeCanvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size as UiSize
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.google.android.filament.Engine
import com.google.android.filament.TextureSampler
import com.google.ar.core.ArCoreApk
import com.google.ar.core.Config
import com.google.ar.core.Frame
import com.google.ar.core.Plane
import com.google.ar.core.TrackingFailureReason
import id.tilas.demo.Landmark
import id.tilas.demo.R
import id.tilas.demo.ui.*
import io.github.sceneview.ar.ARScene
import io.github.sceneview.ar.node.AnchorNode
import io.github.sceneview.ar.rememberARCameraNode
import io.github.sceneview.loaders.MaterialLoader
import io.github.sceneview.math.Direction
import io.github.sceneview.math.Position
import io.github.sceneview.math.Size
import io.github.sceneview.node.ImageNode
import io.github.sceneview.node.Node
import io.github.sceneview.rememberEngine
import io.github.sceneview.rememberMaterialLoader
import io.github.sceneview.rememberNodes
import kotlinx.coroutines.delay

private enum class Mode { CHECKING, AR, FLAT }

/**
 * ENVELOPE: the letter's sender stands on the real floor (ARCore) or on paper (2D fallback).
 * Any AR problem (unsupported, not installed, camera denied, session failure) lands on the same 2D scene.
 */
@Composable fun EnvelopeScene(landmark: Landmark, onOpen: () -> Unit, onClose: () -> Unit) {
    val context = LocalContext.current
    var mode by remember { mutableStateOf(Mode.CHECKING) }
    var note by remember { mutableStateOf<String?>(null) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        if (ok) mode = Mode.AR else { note = "Kamera tidak diizinkan, surat dibuka di kertas."; mode = Mode.FLAT }
    }
    LaunchedEffect(Unit) {
        var availability = ArCoreApk.getInstance().checkAvailability(context)
        repeat(10) { if (availability.isTransient) { delay(200); availability = ArCoreApk.getInstance().checkAvailability(context) } }
        Log.i("TilasAR", "availability=$availability")
        when {
            !availability.isSupported -> { note = "HP ini belum mendukung AR, surat dibuka di kertas."; mode = Mode.FLAT }
            // No surprise jump to the Play Store mid-letter: the 2D scene explains how to enable AR.
            availability != ArCoreApk.Availability.SUPPORTED_INSTALLED -> { note = "Pasang \"Google Play Services for AR\" dari Play Store untuk melihat pengirim surat di lantai nyata."; mode = Mode.FLAT }
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED -> mode = Mode.AR
            else -> permission.launch(Manifest.permission.CAMERA)
        }
    }
    val sender = remember(landmark.id) { senderSprite(context, landmark) }
    var delivering by remember(landmark.id) { mutableStateOf(false) }
    if (delivering) {
        LetterDelivery(landmark.keeperId != null, landmark.name, onOpen)
        return
    }
    val acceptLetter = { delivering = true }
    when (mode) {
        Mode.CHECKING -> Box(Modifier.fillMaxSize().background(Ink), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = PaperWhite) }
        Mode.AR -> ArEnvelope(sender, landmark, acceptLetter, onClose, toFlat = { reason -> note = reason; mode = Mode.FLAT })
        Mode.FLAT -> FlatEnvelope(sender, landmark, note, acceptLetter, onClose)
    }
}

/** Sender sprite: the place's Penjaga, or the Burung Pos when the place has none. */
private class Sender(val bitmap: Bitmap, val heightMetres: Float, val name: String)

private fun senderSprite(context: Context, l: Landmark): Sender = if (l.keeperId != null) {
    Sender(BitmapFactory.decodeResource(context.resources, R.drawable.keeper_halimun), 1.0f, "Penjaga ${l.name.substringBefore(" (")}")
} else {
    val sheet = context.assets.open("sprites/postbird.png").use(BitmapFactory::decodeStream)
    Sender(Bitmap.createBitmap(sheet, 0, 0, 32, 32).also { if (it !== sheet) sheet.recycle() }, 0.6f, "Burung Pos")
}

@Composable private fun ArEnvelope(sender: Sender, landmark: Landmark, onOpen: () -> Unit, onClose: () -> Unit, toFlat: (String) -> Unit) {
    val engine = rememberEngine()
    val materialLoader = rememberMaterialLoader(engine)
    val cameraNode = rememberARCameraNode(engine)
    val nodes = rememberNodes()
    // rememberNodes destroys only top-level nodes; the sprite and shadow are children and must go before
    // the material loader is disposed, or Filament aborts ("MaterialInstance still in use").
    DisposableEffect(nodes) { onDispose { nodes.forEach(::destroyTree) } }
    var frame by remember { mutableStateOf<Frame?>(null) }
    var placed by remember { mutableStateOf(false) }
    var tracking by remember { mutableStateOf<TrackingFailureReason?>(null) }
    var planeSeen by remember { mutableStateOf(false) }

    Box(Modifier.fillMaxSize()) {
        ARScene(
            modifier = Modifier.fillMaxSize(),
            engine = engine, materialLoader = materialLoader, cameraNode = cameraNode, childNodes = nodes,
            planeRenderer = !placed,
            sessionConfiguration = { _, config ->
                config.planeFindingMode = Config.PlaneFindingMode.HORIZONTAL
                config.lightEstimationMode = Config.LightEstimationMode.DISABLED
                config.depthMode = Config.DepthMode.DISABLED
            },
            onSessionUpdated = { _, f ->
                frame = f
                if (!planeSeen) planeSeen = f.getUpdatedTrackables(Plane::class.java).any { it.type == Plane.Type.HORIZONTAL_UPWARD_FACING }
            },
            onSessionFailed = { e -> Log.w("TilasAR", "session failed", e); toFlat("AR tidak bisa dibuka, surat dibuka di kertas.") },
            onTrackingFailureChanged = { tracking = it },
            onTouchEvent = { e, _ ->
                if (!placed && e.action == MotionEvent.ACTION_UP) frame?.hitTest(e.x, e.y)?.firstOrNull { hit ->
                    val p = hit.trackable as? Plane
                    p != null && p.type == Plane.Type.HORIZONTAL_UPWARD_FACING && p.isPoseInPolygon(hit.hitPose)
                }?.let { hit ->
                    nodes += senderNode(engine, materialLoader, AnchorNode(engine, hit.createAnchor()), sender, cameraNode)
                    placed = true
                }
                true
            }
        )
        TextButton(onClose, Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(8.dp).heightIn(min = 48.dp)) { Text("Tutup", color = PaperWhite) }
        Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth().background(Color.Black.copy(alpha = .55f)).navigationBarsPadding().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(when {
                tracking != null && tracking != TrackingFailureReason.NONE -> "Gerakkan HP pelan-pelan agar lantai terbaca."
                placed -> "${sender.name} · surat siap diterima."
                planeSeen -> "Ketuk lantai yang bertitik untuk memanggil ${sender.name}."
                else -> "Arahkan kamera ke lantai dan gerakkan HP perlahan."
            }, color = PaperWhite)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton({ toFlat("") }, Modifier.weight(1f).heightIn(min = 48.dp)) { Text("Lanjut 2D", color = PaperWhite) }
                Button(onOpen, Modifier.weight(1f).heightIn(min = 48.dp), enabled = placed, colors = ButtonDefaults.buttonColors(containerColor = Red)) { Text("Terima surat", color = PaperWhite) }
            }
        }
    }
}

private fun destroyTree(node: Node) {
    node.childNodes.toList().forEach(::destroyTree)
    node.destroy()
}

/** Nearest filtering keeps pixel art crisp; clamp avoids bleeding at the quad edges. Built on use: Filament's native library loads with the engine. */
private fun pixelSampler() = TextureSampler(TextureSampler.MinFilter.NEAREST, TextureSampler.MagFilter.NEAREST, TextureSampler.WrapMode.CLAMP_TO_EDGE)

/**
 * Feet at the anchor; the sprite pivot turns around world Y only, so it never leans when the phone looks down.
 * A flat dark disc 2 mm above the floor sells "standing here".
 */
private fun senderNode(engine: Engine, loader: MaterialLoader, anchor: AnchorNode, sender: Sender, camera: Node): AnchorNode {
    val h = sender.heightMetres
    val w = h * sender.bitmap.width / sender.bitmap.height
    val pivot = Node(engine)
    pivot.addChildNode(ImageNode(loader, sender.bitmap, size = Size(w, h), center = Position(0f, h / 2, 0f), textureSampler = pixelSampler()))
    pivot.onFrame = {
        val toSprite = pivot.worldPosition - camera.worldPosition
        if (toSprite.x * toSprite.x + toSprite.z * toSprite.z > 1e-4f) pivot.lookTowards(Direction(toSprite.x, 0f, toSprite.z), smooth = false)
    }
    anchor.addChildNode(ImageNode(loader, shadowBitmap(), size = Size(w * 1.1f, w * 1.1f), center = Position(0f, 0.002f, 0f), normal = Direction(y = 1f)))
    anchor.addChildNode(pivot)
    return anchor
}

private fun shadowBitmap(): Bitmap = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888).also {
    Canvas(it).drawOval(4f, 16f, 60f, 48f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.argb(95, 32, 51, 61) })
}

@Composable private fun FlatEnvelope(sender: Sender, landmark: Landmark, note: String?, onOpen: () -> Unit, onClose: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Cream).statusBarsPadding().navigationBarsPadding().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Surat dari ${landmark.name}", Modifier.weight(1f), style = MaterialTheme.typography.titleLarge, color = Ink)
            TextButton(onClose, Modifier.heightIn(min = 48.dp)) { Text("Tutup") }
        }
        if (!note.isNullOrBlank()) Text(note, color = Ink, style = MaterialTheme.typography.bodySmall)
        Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.BottomCenter) {
            ComposeCanvas(Modifier.fillMaxWidth(.7f).height(28.dp)) { drawOval(Ink.copy(alpha = .3f), Offset(0f, 0f), UiSize(size.width, size.height)) }
            val sprite = Modifier.padding(bottom = 12.dp).fillMaxWidth(.75f).aspectRatio(sender.bitmap.width.toFloat() / sender.bitmap.height)
            if (landmark.keeperId != null) KeeperPortrait(sprite, description = sender.name)
            else Postbird(sprite)
        }
        Text("${sender.name} menunggu di ${landmark.name.substringBefore(" (")} dengan surat yang mulai pudar.", color = Ink)
        PostalAction("Terima surat", action = onOpen)
    }
}
