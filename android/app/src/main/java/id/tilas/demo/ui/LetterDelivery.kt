package id.tilas.demo.ui

import android.animation.ValueAnimator
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.LinearEasing
import androidx.compose.foundation.Image
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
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
@Composable fun LetterDelivery(keeper: Boolean, placeName: String, onFinished: () -> Unit,
    animate: Boolean = ValueAnimator.areAnimatorsEnabled()) {
    val progress = remember { Animatable(0f) }
    val latestFinished by rememberUpdatedState(onFinished)
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val preferences = remember(context) { context.getSharedPreferences("tilas-presentation", 0) }
    var sound by remember { mutableStateOf(preferences.getBoolean("delivery-sound", true)) }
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
    BoxWithConstraints(Modifier.fillMaxSize().testTag("letter-delivery")
        .background(Brush.verticalGradient(listOf(Cream, Vellum)))) {
        val compact = maxHeight < 480.dp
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
                val character = Modifier.fillMaxHeight(if (compact) .85f else .9f).aspectRatio(2f / 3f)
                    .graphicsLayer {
                        val arrival = FastOutSlowInEasing.transform((progress.value * 5f).coerceIn(0f, 1f))
                        alpha = arrival * (1f - ((progress.value-.82f)/.18f).coerceIn(0f,1f))
                        translationY = (1f - arrival) * 24.dp.toPx()
                        scaleX = .94f + .06f * arrival; scaleY = scaleX
                    }
                if (keeper) KeeperPortrait(character, "Penjaga mengantar surat") else Postbird(character)
                Canvas(Modifier.size(if (compact) 100.dp else 160.dp, if (compact) 68.dp else 108.dp)
                    .align(Alignment.BottomCenter).graphicsLayer {
                        val delivery = FastOutSlowInEasing.transform(((progress.value - .3f) / .55f).coerceIn(0f, 1f))
                        alpha = (delivery * 5f).coerceIn(0f, 1f)
                        scaleX = .55f + .65f * delivery; scaleY = scaleX
                        translationY = -delivery * 45.dp.toPx()
                        rotationZ = -8f * (1f - delivery)
                    }) {
                    drawRoundRect(PaperWhite, cornerRadius = androidx.compose.ui.geometry.CornerRadius(8.dp.toPx()))
                    val flap = Path().apply {
                        moveTo(0f, 0f); lineTo(size.width / 2, size.height * .55f); lineTo(size.width, 0f)
                    }
                    drawPath(flap, Gold, style = androidx.compose.ui.graphics.drawscope.Stroke(2.dp.toPx()))
                    drawCircle(Red, size.height * .13f, Offset(size.width / 2, size.height * .55f))
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TextButton(onClick = {
                    sound = !sound
                    preferences.edit().putBoolean("delivery-sound", sound).apply()
                }, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text(if (sound) "Suara: aktif" else "Suara: mati", color = Ink)
                }
                TextButton(onClick = { finish() }, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text("Lewati animasi", color = Ink)
                }
            }
        }
        // The wipe stays below the controls semantically and never intercepts input.
        Canvas(Modifier.fillMaxSize()) {
            drawRect(Cream.copy(alpha = ((progress.value - .88f) / .12f).coerceIn(0f, 1f)))
        }
    }
}
