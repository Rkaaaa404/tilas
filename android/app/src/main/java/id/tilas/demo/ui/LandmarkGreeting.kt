package id.tilas.demo.ui

import id.tilas.demo.motionOn
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.foundation.clickable
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import id.tilas.demo.Landmark
import kotlin.math.roundToInt

/** A brief paper-toy greeting, then rest. Never changes selection or encounter state. */
@Composable fun LandmarkGreeting(
    landmark: Landmark, captured: Boolean, modifier: Modifier = Modifier,
    replayable: Boolean = false, tilt: Float = 0f,
    animate: Boolean = motionOn(),
    dark: Boolean = false,
) {
    var replay by remember(landmark.id) { mutableIntStateOf(0) }
    val hop = remember(landmark.id) { Animatable(0f) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(landmark.id, replay, animate, lifecycle) {
        hop.snapTo(0f)
        if (animate) lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            // Stagger the small tray greetings so they do not all jump in unison.
            val pause = if (replayable) 150 else 100 + (landmark.id.hashCode() and 255)
            hop.snapTo(0f)
            hop.animateTo(0f, keyframes {
                durationMillis = pause + 800
                0f at 0
                0f at pause using LinearOutSlowInEasing
                1f at pause + 200 using FastOutSlowInEasing
                0f at pause + 400 using LinearOutSlowInEasing
                .35f at pause + 550 using FastOutSlowInEasing
                0f at pause + 800
            })
        }
    }
    val interaction = if (replayable) Modifier.clickable(
        role = Role.Button, onClickLabel = "Putar ulang animasi",
    ) { replay++ }.semantics { contentDescription = "Animasi ${landmark.name}" } else Modifier
    PixelStandee(landmark, captured, modifier.then(interaction).drawWithContent {
        drawContent()
        if (replayable && hop.value > .05f) {
            // Four tiny paper flecks, driven by the same finite greeting clock.
            val lift = hop.value.coerceIn(0f, 1f)
            val cell = 2.dp.toPx()
            repeat(4) { i ->
                val side = if (i % 2 == 0) -1f else 1f
                val x = size.width * .5f + side * size.width * (.30f + .12f * lift)
                val y = size.height * (if (i < 2) .28f else .55f) - 8.dp.toPx() * lift
                drawRect((if (i < 2) Gold else Green).copy(alpha = lift * .8f),
                    Offset(x, y), Size(cell, cell))
            }
        }
    }.graphicsLayer {
        // Integer translations retain crisp pixel edges; no bitmap resizing per frame.
        translationY = (-6.dp.toPx() * hop.value).roundToInt().toFloat()
        rotationZ = tilt + (if (captured) -3f else 3f) * hop.value
    }, dark = dark)
}
