package id.tilas.demo.ui

import android.animation.ValueAnimator
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.unit.dp

/** Presentation only: the existing letter callback still owns progression. */
@Composable fun LetterDelivery(keeper: Boolean, placeName: String, onFinished: () -> Unit,
    animate: Boolean = ValueAnimator.areAnimatorsEnabled()) {
    val progress = remember { Animatable(0f) }
    val latestFinished by rememberUpdatedState(onFinished)
    var finished by remember { mutableStateOf(false) }
    fun finish() { if (!finished) { finished = true; latestFinished() } }
    LaunchedEffect(animate) {
        if (animate) progress.animateTo(1f, tween(1800, easing = FastOutSlowInEasing))
        finish()
    }
    BoxWithConstraints(Modifier.fillMaxSize().testTag("letter-delivery")
        .background(Brush.verticalGradient(listOf(Cream, Vellum)))) {
        val compact = maxHeight < 480.dp
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Sepucuk jejak untukmu", color = Ink, fontFamily = Fraunces)
            Text(placeName, color = Green, maxLines = 2)
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                val character = Modifier.fillMaxHeight(if (compact) .85f else .9f).aspectRatio(2f / 3f)
                    .graphicsLayer {
                        val arrival = (progress.value * 4f).coerceIn(0f, 1f)
                        alpha = arrival
                        translationY = (1f - arrival) * 24.dp.toPx()
                        scaleX = .94f + .06f * arrival; scaleY = scaleX
                    }
                if (keeper) KeeperPortrait(character, "Penjaga mengantar surat") else Postbird(character)
                Canvas(Modifier.size(if (compact) 100.dp else 160.dp, if (compact) 68.dp else 108.dp)
                    .align(Alignment.BottomCenter).graphicsLayer {
                        val delivery = ((progress.value - .25f) / .75f).coerceIn(0f, 1f)
                        alpha = (delivery * 5f).coerceIn(0f, 1f)
                        scaleX = .55f + .45f * delivery; scaleY = scaleX
                        translationY = -delivery * 30.dp.toPx()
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
            TextButton(onClick = { finish() }, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Lewati animasi", color = Ink)
            }
        }
    }
}
