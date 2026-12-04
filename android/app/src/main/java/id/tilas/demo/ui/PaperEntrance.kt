package id.tilas.demo.ui

import android.animation.ValueAnimator
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle

/** Short paper arrival; content remains readable and interactive throughout. */
@Composable fun Modifier.paperEntrance(key: Any, animate: Boolean = ValueAnimator.areAnimatorsEnabled()): Modifier {
    val progress = remember(key, animate) { Animatable(if (animate) 0f else 1f) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(key, animate, lifecycle) {
        if (animate) lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            progress.animateTo(1f, tween(400, easing = FastOutSlowInEasing))
        }
    }
    return graphicsLayer {
        translationY = 12.dp.toPx() * (1f - progress.value)
        alpha = .65f + .35f * progress.value
    }
}
