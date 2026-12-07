package id.tilas.demo.ui

import id.tilas.demo.motionOn
import android.graphics.BitmapFactory
import android.graphics.Bitmap
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import id.tilas.demo.EvidenceFiles
import id.tilas.demo.GameRules
import id.tilas.demo.Landmark
import id.tilas.demo.Postcard
import id.tilas.demo.card.STAMP_H
import id.tilas.demo.card.STAMP_W
import id.tilas.demo.card.StampFace
import id.tilas.demo.card.stampDate
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import id.tilas.demo.R
import id.tilas.demo.card.CardEvidence
import id.tilas.demo.card.drawPostalStamp
import id.tilas.demo.card.renderCard
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

/**
 * Sketch art for a path or sketch kind. Sosok (path id "tepian") is about the whole landmark, so given the [landmark] it
 * is that landmark's pixel sprite standing whole inside viewfinder corners, at the 640×320 size of the painted sketches.
 */
fun observationArt(context: android.content.Context, kind: String, landmark: Landmark?): Bitmap =
    if (landmark != null && (kind == "sosok" || kind == "tepian")) sosokSketch(LandmarkSprites.of(context, landmark))
    else BitmapFactory.decodeResource(context.resources, observationResource(kind))

private fun sosokSketch(sprite: Bitmap): Bitmap {
    val small = Bitmap.createBitmap(160, 80, Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(small)
    val paint = android.graphics.Paint().apply { isFilterBitmap = false }
    fun band(top: Int, bottom: Int, color: androidx.compose.ui.graphics.Color) {
        paint.color = color.toArgb(); canvas.drawRect(0f, top.toFloat(), 160f, bottom.toFloat(), paint)
    }
    band(0, 40, Vellum); band(40, 64, Cream); band(64, 80, Green); band(66, 67, Gold)
    val left = (160 - sprite.width) / 2; val top = 66 - sprite.height
    canvas.drawBitmap(sprite, left.toFloat(), top.toFloat(), paint)
    // Viewfinder corners: the whole landmark fits inside the frame.
    paint.color = Ink.toArgb()
    val l = left - 5f; val t = top - 5f; val r = left + sprite.width + 5f; val b = 70f
    for ((x, y, dx, dy) in listOf(listOf(l, t, 1f, 1f), listOf(r, t, -1f, 1f), listOf(l, b, 1f, -1f), listOf(r, b, -1f, -1f))) {
        canvas.drawRect(minOf(x, x + 6 * dx), minOf(y, y + dy), maxOf(x, x + 6 * dx), maxOf(y, y + dy), paint)
        canvas.drawRect(minOf(x, x + dx), minOf(y, y + 6 * dy), maxOf(x, x + dx), maxOf(y, y + 6 * dy), paint)
    }
    return Bitmap.createScaledBitmap(small, 640, 320, false).also { if (it !== small) small.recycle() }
}

fun observationResource(kind: String): Int = when(kind) {
    "sign", "aksara" -> R.drawable.observation_sign
    "pillar", "pilar" -> R.drawable.observation_pillar
    "flow", "arus" -> R.drawable.observation_flow
    "edge", "sosok", "tepian" -> R.drawable.observation_edge
    else -> error("Unknown observation artwork: $kind")
}

@Composable fun Postbird(modifier: Modifier = Modifier, celebrate: Boolean = false, reaction: String? = null) {
    val nod = rememberNod(reaction)
    PostalSprite("postbird", if(celebrate) "celebrate" else "idle", "Burung Pos, pendamping surat",
        modifier.graphicsLayer { rotationZ = nod.value }, if(celebrate) 2 else 0)
}

/** A small nod (degrees) each time [reaction] changes; stays 0 with motion off. */
@Composable internal fun rememberNod(reaction: String?): Animatable<Float, AnimationVector1D> {
    val nod = remember { Animatable(0f) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(reaction, lifecycle) {
        nod.snapTo(0f)
        if (reaction != null && motionOn()) lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            nod.animateTo(0f, keyframes {
                durationMillis = 700
                0f at 0 using FastOutSlowInEasing
                -5f at 220 using FastOutSlowInEasing
                3f at 450 using FastOutSlowInEasing
                0f at 700
            })
        }
    }
    return nod
}

@Composable internal fun PostalSprite(asset: String, animationName: String, description: String, modifier: Modifier, stillFrame: Int) {
    val context=LocalContext.current
    val lifecycle=LocalLifecycleOwner.current.lifecycle
    val sheet=remember(context, asset) { context.assets.open("sprites/$asset.png").use { BitmapFactory.decodeStream(it).asImageBitmap() } }
    val manifest=remember(context, asset) { context.assets.open("sprites/$asset.json").bufferedReader().use { JSONObject(it.readText()) } }
    val animation=manifest.getJSONObject("animations").getJSONObject(animationName)
    val frames=animation.getJSONArray("frames")
    var frame by remember(asset, animationName) { mutableIntStateOf(stillFrame) }
    LaunchedEffect(asset, animationName, lifecycle) {
        if (motionOn()) lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            do {
                for(i in 0 until frames.length()) { frame=frames.getInt(i); delay(1000L / animation.getInt("fps")) }
            } while(animation.getBoolean("loop"))
        }
    }
    Canvas(modifier.size(64.dp).semantics { contentDescription=description }) {
        val fw=manifest.getInt("frameWidth"); val fh=manifest.getInt("frameHeight")
        val scale=(minOf(size.width/fw,size.height/fh)).toInt().coerceAtLeast(1)
        drawImage(sheet,srcOffset=IntOffset(frame*fw,0),srcSize=IntSize(fw,fh),
            dstOffset=IntOffset((size.width.toInt()-fw*scale)/2,(size.height.toInt()-fh*scale)/2),
            dstSize=IntSize(fw*scale,fh*scale),filterQuality=FilterQuality.None)
    }
}

/** The Tera Cap of [l]; the width sets the size and the height follows the stamp's ratio. */
@Composable fun PostalStamp(l: Landmark, number: String, variant: String, createdAt: Long, modifier: Modifier = Modifier.width(56.dp)) {
    val context = LocalContext.current
    val face = remember(l.id, number, createdAt) { StampFace(LandmarkSprites.of(context, l), number, stampDate(createdAt)) }
    Canvas(modifier.aspectRatio(STAMP_W / STAMP_H).semantics { contentDescription = "Cap pos ${GameRules.tier(variant)}" }) {
        drawIntoCanvas { drawPostalStamp(it.nativeCanvas, android.graphics.RectF(0f, 0f, size.width, size.height), variant, face) }
    }
}

/**
 * The picture on the card's face, never the archive card itself: the kept clean photo, the sketch art for sketch
 * cards, or for older photo cards (whose photo was deleted) the photo area cut out of their archive JPEG.
 */
@Composable fun CardPicture(card: Postcard, landmark: Landmark, modifier: Modifier = Modifier) {
    val placeName = landmark.name.substringBefore(" (")
    val context = LocalContext.current
    key(card.id, card.imagePath) {
        val picture by produceState<Pair<ImageBitmap, Boolean>?>(null) {
            value = withContext(Dispatchers.IO) {
                val clean = EvidenceFiles.cardPhoto(context, card.id)
                val photo = when {
                    clean.exists() -> BitmapFactory.decodeFile(clean.path)
                    card.evidenceKind != "photo" -> null
                    // CardRenderer puts the photo at (10, 10)–(310, 139) of its 320×200 card.
                    else -> card.imagePath?.let { BitmapFactory.decodeFile(it) }?.takeIf { it.width == 320 && it.height == 200 }
                        ?.let { archive -> Bitmap.createBitmap(archive, 10, 10, 300, 129).also { if (it !== archive) archive.recycle() } }
                }
                photo?.let { it.asImageBitmap() to false } ?: (observationArt(context, card.path, landmark).asImageBitmap() to true)
            }
        }
        Box(modifier, contentAlignment = Alignment.Center) {
            picture?.let { (image, pixelArt) ->
                Image(image, "Foto kartu $placeName", Modifier.fillMaxSize(), contentScale = ContentScale.Crop,
                    filterQuality = if (pixelArt) FilterQuality.None else FilterQuality.Medium)
                // The sign sketch is blank; the archive renderer letters it the same way.
                if (pixelArt && card.path == "aksara") Text("SURABAYA", fontFamily = Fraunces, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Ink)
            }
        }
    }
}

@Composable fun PostcardArtwork(path: String, variant: String, placeName: String, modifier: Modifier = Modifier.fillMaxWidth().aspectRatio(1.6f), imagePath: String? = null) {
    val context=LocalContext.current
    // Reset the loading state with the identity so a previous card is never labelled as the next one.
    key(path, variant, placeName, imagePath, context) {
        val bitmap by produceState<ImageBitmap?>(null) {
            value = withContext(Dispatchers.Default) {
                // A rendered card (photo or sketch) wins; older cards are drawn from the sketch art.
                imagePath?.let { BitmapFactory.decodeFile(it) }?.let { return@withContext it.asImageBitmap() }
                val source=observationArt(context, path, null)
                try {
                    val bytes=renderCard(CardEvidence.IllustratedSketch(source),placeName,path,variant)
                    BitmapFactory.decodeByteArray(bytes,0,bytes.size).asImageBitmap()
                } finally { source.recycle() }
            }
        }
        Box(modifier, contentAlignment=Alignment.Center) {
            val ready = bitmap
            if (ready == null) Text("Menyiapkan kartu…", style=MaterialTheme.typography.bodySmall)
            else Image(ready, "Kartu pos $placeName, jalur $path, cap $variant", Modifier.fillMaxSize(),filterQuality=FilterQuality.None)
        }
    }
}
