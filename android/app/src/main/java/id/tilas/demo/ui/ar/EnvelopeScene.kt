package id.tilas.demo.ui.ar

import android.Manifest
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.foundation.Image
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Animatable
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
import android.content.ContentValues
import android.os.Build
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.view.PixelCopy
import android.view.SurfaceView
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.coroutines.resume

/**
 * ENVELOPE: the letter's sender waits on a pixel 2D scene by default. The AR switch puts it on the real floor
 * (ARCore); availability and the camera permission are only checked when the player turns AR on, and any AR
 * problem turns the switch back off with a note. The camera button saves a screenshot of the scene (no HUD).
 */
@Composable fun EnvelopeScene(landmark: Landmark, onOpen: () -> Unit, onClose: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var ar by remember { mutableStateOf(false) }
    var checking by remember { mutableStateOf(false) }
    var placed by remember { mutableStateOf(false) }
    var note by remember { mutableStateOf<String?>(null) }
    var toast by remember { mutableStateOf<String?>(null) }
    var arView by remember { mutableStateOf<SurfaceView?>(null) }
    val flatLayer = rememberGraphicsLayer()
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        if (ok) ar = true else note = "Kamera tidak diizinkan, tetap di mode 2D."
    }
    val setAr: (Boolean) -> Unit = { on ->
        placed = false; note = null
        if (!on) ar = false else if (!checking) scope.launch {
            checking = true
            var availability = ArCoreApk.getInstance().checkAvailability(context)
            repeat(10) { if (availability.isTransient) { delay(200); availability = ArCoreApk.getInstance().checkAvailability(context) } }
            Log.i("TilasAR", "availability=$availability")
            when {
                !availability.isSupported -> note = "HP ini belum mendukung AR."
                // No surprise jump to the Play Store mid-letter: say how to enable AR instead.
                availability != ArCoreApk.Availability.SUPPORTED_INSTALLED -> note = "Pasang \"Google Play Services for AR\" dari Play Store untuk mode AR."
                ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED -> ar = true
                else -> permission.launch(Manifest.permission.CAMERA)
            }
            checking = false
        }
    }
    // Pokémon GO style: the shutter freezes the scene into a framed preview; the player keeps (✓) or bins it.
    var photo by remember { mutableStateOf<Bitmap?>(null) }
    val shoot: () -> Unit = {
        Sfx.play(Sfx.Cue.SHUTTER)
        scope.launch {
            photo = if (ar) arView?.let { pixelCopy(it) } else flatLayer.toImageBitmap().asAndroidBitmap().copy(Bitmap.Config.ARGB_8888, false)
            if (photo == null) { toast = "Foto gagal diambil"; delay(2200); toast = null }
        }
    }
    val keep: (Bitmap) -> Unit = { bitmap ->
        scope.launch {
            val where = withContext(Dispatchers.IO) { saveScreenshot(context, bitmap) }
            photo = null
            toast = where?.let { "Tersimpan · $it" } ?: "Foto gagal disimpan"
            delay(2200); toast = null
        }
    }
    val sender = remember(landmark.id) { senderSprite(context, landmark) }
    var delivering by remember(landmark.id) { mutableStateOf(false) }
    if (delivering) {
        LetterDelivery(landmark.keeperId, landmark.name, onOpen)
        return
    }
    Box(Modifier.fillMaxSize().background(Ink)) {
        if (ar) ArEnvelope(sender, placed, onPlaced = { placed = true }, onView = { arView = it },
            toFlat = { reason -> note = reason; ar = false; placed = false })
        else FlatEnvelope(sender, landmark, Modifier.fillMaxSize().drawWithContent {
            flatLayer.record { this@drawWithContent.drawContent() }
            drawLayer(flatLayer)
        })
        val shot = photo
        if (shot == null) EnvelopeHud(ar, checking, canOpen = !ar || placed, note, toast, setAr, shoot, onClose, onOpen = { Sfx.play(Sfx.Cue.ENVELOPE_OPEN); delivering = true })
        else PhotoReview(shot, onDelete = { photo = null }, onSave = { keep(shot) })
    }
}

/** A paper pill as tall as the round HUD buttons; the whole pill (label included) toggles AR. */
@Composable private fun ArToggle(ar: Boolean, checking: Boolean, setAr: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    val interaction = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(50)
    Row(modifier.height(48.dp).paperPress(interaction, enabled = !checking).paperShadow(shape).background(if (ar) Gold else PaperWhite, shape)
        .border(1.5.dp, Ink, shape).clip(shape)
        .toggleable(ar, interaction, LocalIndication.current, enabled = !checking, role = Role.Switch, onValueChange = setAr)
        .semantics { contentDescription = "Mode AR" }.padding(start = 16.dp, end = 12.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("AR", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Ink, letterSpacing = 1.sp)
        if (checking) CircularProgressIndicator(Modifier.size(18.dp), color = Ink, strokeWidth = 2.dp)
        else Box(Modifier.size(18.dp).background(if (ar) Ink else Color.Transparent, CircleShape).border(2.dp, Ink, CircleShape), contentAlignment = Alignment.Center) {
            if (ar) Box(Modifier.size(6.dp).background(Gold, CircleShape))
        }
    }
}

/** Pokémon GO style chrome: close (left), shutter (centre), AR toggle (right), one round action. No place label over the scene. */
@Composable private fun EnvelopeHud(ar: Boolean, checking: Boolean, canOpen: Boolean, note: String?, toast: String?,
                                    setAr: (Boolean) -> Unit, shoot: () -> Unit, onClose: () -> Unit, onOpen: () -> Unit) {
    Box(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(16.dp)) {
        RoundPaperButton("Tutup", Modifier.align(Alignment.TopStart), size = 48.dp, onClick = onClose) { Glyph("close") }
        RoundPaperButton("Ambil screenshot", Modifier.align(Alignment.TopCenter), size = 48.dp, onClick = shoot) { Glyph("camera") }
        ArToggle(ar, checking, setAr, Modifier.align(Alignment.TopEnd))
        Column(Modifier.align(Alignment.TopCenter).padding(top = 64.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            toast?.let { PaperChip(it) }
            note?.let { Text(it, Modifier.background(PaperWhite.copy(alpha = .92f), RoundedCornerShape(12.dp)).padding(horizontal = 12.dp, vertical = 8.dp), color = Ink, fontSize = 12.sp) }
        }
        Column(Modifier.align(Alignment.BottomCenter).clickable(enabled = canOpen, role = Role.Button, onClick = onOpen),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(Modifier.size(84.dp).paperShadow(CircleShape).background(if (canOpen) Red else FogInk, CircleShape).border(2.dp, Ink, CircleShape),
                contentAlignment = Alignment.Center) { Box(Modifier.scale(1.6f)) { Glyph("envelope", PaperWhite) } }
            Text("Terima surat", fontWeight = FontWeight.Bold, color = if (ar) PaperWhite else Ink)
        }
    }
}

/**
 * The frozen shot: a white flash, then the photo settles into a white frame (scale 1 → .86) over a dim backdrop.
 * Trash slides it away; the check saves it. Nothing is written until the player chooses.
 */
@Composable private fun PhotoReview(photo: Bitmap, onDelete: () -> Unit, onSave: () -> Unit) {
    val image = remember(photo) { photo.asImageBitmap() }
    val flash = remember(photo) { Animatable(1f) }
    val settle = remember(photo) { Animatable(1f) }
    val leave = remember(photo) { Animatable(0f) }
    val scope = rememberCoroutineScope()
    var saving by remember(photo) { mutableStateOf(false) }
    LaunchedEffect(photo) {
        launch { flash.animateTo(0f, tween(380)) }
        settle.animateTo(.86f, spring(dampingRatio = .7f, stiffness = 300f))
    }
    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = .55f * (1f - leave.value)))) {
        Box(Modifier.align(Alignment.Center).fillMaxSize().graphicsLayer {
            scaleX = settle.value; scaleY = settle.value
            translationY = leave.value * size.height * .9f; rotationZ = -6f * leave.value; alpha = 1f - leave.value
        }.background(PaperWhite).padding(10.dp)) {
            Image(image, "Foto pratinjau", Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        }
        Row(Modifier.align(Alignment.BottomCenter).fillMaxWidth().navigationBarsPadding().padding(horizontal = 28.dp, vertical = 20.dp)) {
            RoundPaperButton("Hapus foto", size = 60.dp, onClick = {
                if (!saving) scope.launch { leave.animateTo(1f, tween(320)); onDelete() }
            }) { Glyph("trash") }
            Spacer(Modifier.weight(1f))
            RoundPaperButton("Simpan foto", size = 60.dp, color = Green, onClick = { if (!saving) { saving = true; onSave() } }) {
                if (saving) CircularProgressIndicator(Modifier.size(24.dp), color = PaperWhite, strokeWidth = 3.dp) else Glyph("check", PaperWhite)
            }
        }
        Box(Modifier.fillMaxSize().graphicsLayer { alpha = flash.value }.background(Color.White))
    }
}

/** Sender sprite: the place's Penjaga, or the Burung Pos when the place has none. */
private class Sender(val bitmap: Bitmap, val heightMetres: Float, val name: String)

private fun senderSprite(context: Context, l: Landmark): Sender = if (l.keeperId != null) {
    // Frame 4 of the Penjaga sheet: the hopeful still (scripts/draw_penjaga_sprites.py).
    val sheet = context.assets.open("sprites/penjaga.png").use(BitmapFactory::decodeStream)
    Sender(Bitmap.createBitmap(sheet, 4 * 32, 0, 32, 44).also { if (it !== sheet) sheet.recycle() }, 1.0f, "Penjaga ${l.name.substringBefore(" (")}")
} else {
    val sheet = context.assets.open("sprites/postbird.png").use(BitmapFactory::decodeStream)
    Sender(Bitmap.createBitmap(sheet, 0, 0, 32, 32).also { if (it !== sheet) sheet.recycle() }, 0.6f, "Burung Pos")
}

@Composable private fun ArEnvelope(sender: Sender, placed: Boolean, onPlaced: () -> Unit, onView: (SurfaceView) -> Unit, toFlat: (String) -> Unit) {
    val engine = rememberEngine()
    val materialLoader = rememberMaterialLoader(engine)
    val cameraNode = rememberARCameraNode(engine)
    val nodes = rememberNodes()
    // rememberNodes destroys only top-level nodes; the sprite and shadow are children and must go before
    // the material loader is disposed, or Filament aborts ("MaterialInstance still in use").
    DisposableEffect(nodes) { onDispose { nodes.forEach(::destroyTree) } }
    var frame by remember { mutableStateOf<Frame?>(null) }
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
            onSessionFailed = { e -> Log.w("TilasAR", "session failed", e); toFlat("AR tidak bisa dibuka, kembali ke 2D.") },
            onTrackingFailureChanged = { tracking = it },
            onTouchEvent = { e, _ ->
                if (!placed && e.action == MotionEvent.ACTION_UP) frame?.hitTest(e.x, e.y)?.firstOrNull { hit ->
                    val p = hit.trackable as? Plane
                    p != null && p.type == Plane.Type.HORIZONTAL_UPWARD_FACING && p.isPoseInPolygon(hit.hitPose)
                }?.let { hit ->
                    nodes += senderNode(engine, materialLoader, AnchorNode(engine, hit.createAnchor()), sender, cameraNode)
                    onPlaced()
                }
                true
            },
            onViewCreated = { onView(this) }
        )
        Text(when {
            tracking != null && tracking != TrackingFailureReason.NONE -> "Gerakkan HP pelan-pelan agar lantai terbaca."
            placed -> "${sender.name} · surat siap diterima."
            planeSeen -> "Ketuk lantai yang bertitik untuk memanggil ${sender.name}."
            else -> "Arahkan kamera ke lantai dan gerakkan HP perlahan."
        }, Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(start = 24.dp, end = 24.dp, bottom = 150.dp)
            .background(Color.Black.copy(alpha = .55f), RoundedCornerShape(12.dp)).padding(horizontal = 12.dp, vertical = 8.dp), color = PaperWhite)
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

/** The 2D scene: the place drawn as faded pixel art on paper sky, the sender standing on a grassy mound. */
@Composable private fun FlatEnvelope(sender: Sender, landmark: Landmark, modifier: Modifier) {
    Box(modifier.background(Brush.verticalGradient(listOf(Vellum, Cream)))) {
        LandmarkArt(landmark, Modifier.align(Alignment.TopCenter).padding(top = 110.dp).fillMaxWidth(.55f).aspectRatio(1f).alpha(.35f))
        ComposeCanvas(Modifier.fillMaxSize()) {
            val top = size.height * .56f
            drawPath(Path().apply { moveTo(0f, top + 60f); quadraticTo(size.width / 2, top - 40f, size.width, top + 60f); lineTo(size.width, size.height); lineTo(0f, size.height); close() }, Color(0xFFCFD9B8))
        }
        Box(Modifier.align(Alignment.Center).offset(y = 120.dp).fillMaxWidth(.5f), contentAlignment = Alignment.BottomCenter) {
            ComposeCanvas(Modifier.fillMaxWidth(.8f).height(22.dp)) { drawOval(Ink.copy(alpha = .25f), Offset(0f, 0f), UiSize(size.width, size.height)) }
            val sprite = Modifier.padding(bottom = 10.dp).fillMaxWidth().aspectRatio(sender.bitmap.width.toFloat() / sender.bitmap.height)
            if (landmark.keeperId != null) KeeperPortrait(sprite, description = sender.name) else Postbird(sprite)
        }
    }
}

private suspend fun pixelCopy(view: SurfaceView): Bitmap? = suspendCancellableCoroutine { cont ->
    if (view.width == 0 || view.height == 0) { cont.resume(null); return@suspendCancellableCoroutine }
    val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
    PixelCopy.request(view, bitmap, { result -> cont.resume(if (result == PixelCopy.SUCCESS) bitmap else null) }, Handler(Looper.getMainLooper()))
}

/** Saves a PNG to Pictures/Tilas (API 29+, no permission) or the app's own pictures folder below that. Returns where, or null. */
private fun saveScreenshot(context: Context, bitmap: Bitmap): String? = runCatching {
    val name = "tilas-${System.currentTimeMillis()}.png"
    if (Build.VERSION.SDK_INT >= 29) {
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, name); put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/Tilas"); put(MediaStore.Images.Media.IS_PENDING, 1)
        }
        val uri = requireNotNull(resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values))
        try {
            requireNotNull(resolver.openOutputStream(uri)).use { check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
            resolver.update(uri, ContentValues().apply { put(MediaStore.Images.Media.IS_PENDING, 0) }, null, null)
        } catch (e: Exception) { resolver.delete(uri, null, null); throw e }
        "Pictures/Tilas"
    } else {
        val dir = requireNotNull(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES))
        File(dir, name).outputStream().use { check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
        "folder aplikasi"
    }
}.onFailure { Log.w("TilasAR", "screenshot failed", it) }.getOrNull()
