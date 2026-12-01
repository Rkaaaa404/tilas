package id.tilas.demo.ui

import android.animation.ValueAnimator
import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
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

fun observationResource(kind: String): Int = when(kind) {
    "sign", "aksara" -> R.drawable.observation_sign
    "pillar", "pilar" -> R.drawable.observation_pillar
    "flow", "arus" -> R.drawable.observation_flow
    "edge", "tepian" -> R.drawable.observation_edge
    else -> error("Unknown observation artwork: $kind")
}

@Composable fun Postbird(modifier: Modifier = Modifier, celebrate: Boolean = false) {
    PostalSprite("postbird", if(celebrate) "celebrate" else "idle", "Burung Pos, pendamping surat", modifier, if(celebrate) 2 else 0)
}

@Composable fun Halimun(modifier: Modifier = Modifier) {
    PostalSprite("halimun", "idle", "Halimun, kabut yang menunggu tera cap", modifier, 0)
}

@Composable private fun PostalSprite(asset: String, animationName: String, description: String, modifier: Modifier, stillFrame: Int) {
    val context=LocalContext.current
    val lifecycle=LocalLifecycleOwner.current.lifecycle
    val sheet=remember(context, asset) { context.assets.open("sprites/$asset.png").use { BitmapFactory.decodeStream(it).asImageBitmap() } }
    val manifest=remember(context, asset) { context.assets.open("sprites/$asset.json").bufferedReader().use { JSONObject(it.readText()) } }
    val animation=manifest.getJSONObject("animations").getJSONObject(animationName)
    val frames=animation.getJSONArray("frames")
    var frame by remember(asset, animationName) { mutableIntStateOf(stillFrame) }
    LaunchedEffect(asset, animationName, lifecycle) {
        if (ValueAnimator.areAnimatorsEnabled()) lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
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

@Composable fun PostalStamp(path: String, variant: String, compact: Boolean = false) {
    if (compact) {
        Canvas(Modifier.size(56.dp)) {
            drawIntoCanvas { drawPostalStamp(it.nativeCanvas,android.graphics.RectF(0f,0f,size.width,size.height),path,variant) }
        }
        return
    }
    Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)) {
        Canvas(Modifier.size(64.dp)) {
            drawIntoCanvas { drawPostalStamp(it.nativeCanvas,android.graphics.RectF(0f,0f,size.width,size.height),path,variant) }
        }
        Column {
            Text(path.replaceFirstChar { it.uppercase() },style=MaterialTheme.typography.titleMedium)
            Text(variant,style=MaterialTheme.typography.bodySmall,color=Green)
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
                val source=BitmapFactory.decodeResource(context.resources,observationResource(path))
                try {
                    val bytes=renderCard(CardEvidence.IllustratedSketch(source),placeName,path,variant)
                    BitmapFactory.decodeByteArray(bytes,0,bytes.size).asImageBitmap()
                } finally { source.recycle() }
            }
        }
        Box(modifier, contentAlignment=Alignment.Center) {
            val ready = bitmap
            if (ready == null) Text("Menyiapkan kartu…", style=MaterialTheme.typography.bodySmall)
            else Image(ready, "Kartu pos Demo $placeName, jejak $path, cap $variant", Modifier.fillMaxSize(),filterQuality=FilterQuality.None)
        }
    }
}
