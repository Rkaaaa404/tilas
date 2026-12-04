package id.tilas.demo.ui

import android.animation.ValueAnimator
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer

/** Visual feedback only: the button still owns clicks, cancellation and its touch target. */
@Composable
fun Modifier.paperPress(source: InteractionSource, enabled: Boolean = true): Modifier {
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(
        if (enabled && pressed && ValueAnimator.areAnimatorsEnabled()) .97f else 1f,
        animationSpec = spring(dampingRatio = 1f, stiffness = 700f), label = "paper press",
    )
    return graphicsLayer { scaleX = scale; scaleY = scale }
}
