package id.tilas.demo.ui

import id.tilas.demo.AppSettings
import id.tilas.demo.EnvelopeMotion
import id.tilas.demo.motionOn
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.semantics.Role
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.LinearEasing
import androidx.compose.foundation.Image
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import android.graphics.BitmapFactory
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import id.tilas.demo.R

/** Presentation only: the existing letter callback still owns progression. */
private const val ENVELOPE_PX = 30

@Composable fun LetterDelivery(keeperId: String?, placeName: String, onFinished: () -> Unit,
    animate: Boolean = motionOn()) {
    val progress = remember { Animatable(0f) }
    val context = LocalContext.current
    val envelope = remember(context) { context.assets.open("sprites/envelope.png").use { BitmapFactory.decodeStream(it).asImageBitmap() } }
    val latestFinished by rememberUpdatedState(onFinished)
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val settings = remember(context) { AppSettings.apply { init(context) } }
    // Sound is chosen in Pengaturan; the scene itself carries no buttons, a tap anywhere skips it.
    val sound by settings.sound.collectAsState()
    var finished by remember { mutableStateOf(false) }
    fun finish() { if (!finished) { finished = true; latestFinished() } }
    LaunchedEffect(animate, lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            if (animate) progress.animateTo(1f, tween(((1f-progress.value)*4200).toInt(), easing = LinearEasing))
            finish()
        }
    }
    DisposableEffect(lifecycle, sound, animate, finished) {
        val audio = if (sound && animate && !finished) DeliveryAudio(context) else null
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> audio?.playAt((progress.value * 4200).toInt())
                Lifecycle.Event.ON_PAUSE -> audio?.pause()
                else -> Unit
            }
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer); audio?.release() }
    }
    Box(Modifier.fillMaxSize().testTag("letter-delivery")
        .clickable(remember { MutableInteractionSource() }, null, onClickLabel = "Lewati", role = Role.Button) { finish() }
        .background(Brush.verticalGradient(listOf(Cream, Vellum)))) {
        Image(painterResource(R.drawable.postal_courtyard), null, contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize().graphicsLayer {
                scaleX = 1.04f + .05f * progress.value; scaleY = scaleX
                translationX = -progress.value * 12.dp.toPx(); alpha = .28f
            })
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Sepucuk jejak untukmu", color = Ink, fontFamily = Fraunces)
            Text(placeName, color = Green, maxLines = 2)
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                val character = Modifier.fillMaxHeight(.9f).aspectRatio(2f / 3f)
                    .graphicsLayer {
                        val arrival = FastOutSlowInEasing.transform((progress.value * 5f).coerceIn(0f, 1f))
                        alpha = arrival * (1f - ((progress.value-.82f)/.18f).coerceIn(0f,1f))
                        translationY = (1f - arrival) * 24.dp.toPx()
                        scaleX = .94f + .06f * arrival; scaleY = scaleX
                    }
                if (keeperId != null) KeeperPortrait(character, "Penjaga mengantar surat") else Postbird(character)
                // Pixel envelope (content/sprites/envelope.png: closed, flap open, letter out).
                Canvas(Modifier.size(192.dp).align(Alignment.BottomCenter).graphicsLayer {
                        val pose = EnvelopeMotion.at(progress.value)
                        alpha = pose.alpha
                        translationY = -pose.riseDp.dp.toPx()
                        rotationZ = pose.rotationDeg
                        transformOrigin = TransformOrigin(.5f, 1f)
                    }) {
                    val pose = EnvelopeMotion.at(progress.value)
                    val base = (size.width * .9f / ENVELOPE_PX).toInt().coerceAtLeast(1) * ENVELOPE_PX
                    val side = base * pose.scale
                    val w = side.roundToInt().coerceAtLeast(1)
                    val h = (side * pose.squashY).roundToInt().coerceAtLeast(1)
                    drawImage(
                        envelope,
                        IntOffset(pose.frame * ENVELOPE_PX, 0),
                        IntSize(ENVELOPE_PX, ENVELOPE_PX),
                        IntOffset(((size.width - w) / 2f).roundToInt(), (size.height - h).roundToInt()),
                        IntSize(w, h),
                        filterQuality = FilterQuality.None,
                    )
                    if (pose.sparks > 0f && pose.sparks < 1f) {
                        val cell = (base / ENVELOPE_PX).coerceAtLeast(2).toFloat()
                        val originX = size.width / 2f
                        val originY = size.height - h
                        val dist = pose.sparks * .6f * side
                        val sparkAlpha = 1f - pose.sparks
                        for (i in 0 until 8) {
                            val angle = -PI + PI * (i + .5) / 8.0
                            val cx = originX + cos(angle).toFloat() * dist
                            val cy = originY + sin(angle).toFloat() * dist
                            val color = if (i % 2 == 0) Gold else Cream
                            drawRect(
                                color = color.copy(alpha = sparkAlpha),
                                topLeft = Offset(cx - cell / 2f, cy - cell / 2f),
                                size = Size(cell, cell),
                            )
                        }
                    }
                }
            }
        }
        // The closing wipe is drawn on top but never intercepts input.
        Canvas(Modifier.fillMaxSize()) {
            drawRect(Cream.copy(alpha = ((progress.value - .88f) / .12f).coerceIn(0f, 1f)))
        }
    }
}
