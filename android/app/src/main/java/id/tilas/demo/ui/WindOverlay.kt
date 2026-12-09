package id.tilas.demo.ui

import androidx.compose.animation.core.withInfiniteAnimationFrameNanos
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import id.tilas.demo.motionOn
import kotlin.math.floor
import kotlin.random.Random

private class WindStreak(
    var x: Float,
    val y: Float,
    val lenDp: Float,
    val heightDp: Float,
    val speed: Float,
    val alpha: Float,
    val cream: Boolean,
)

private class FogPuff(
    var x: Float,
    val y: Float,
    val cells: Int,
    val speed: Float,
    val alpha: Float,
)

private val FogLight = Color(0xFFE7E2D4)
private val FogShade = Color(0xFFD5D0C3)

/** Full-screen wind streaks and pixel-snapped fog puffs drawn over the map during Tiup Halimun. */
@Composable
fun WindOverlay(level: Float, progress: Float, modifier: Modifier = Modifier) {
    if (!motionOn()) return
    val currentLevel by rememberUpdatedState(level.coerceIn(0f, 1f))
    val currentProgress by rememberUpdatedState(progress.coerceIn(0f, 1f))
    val streaks = remember {
        val rng = Random(42)
        Array(18) {
            WindStreak(
                x = rng.nextFloat() * 1.3f - 0.2f,
                y = 0.10f + rng.nextFloat() * 0.72f,
                lenDp = 40f + rng.nextFloat() * 64f,
                heightDp = if (it % 2 == 0) 3f else 4f,
                speed = 0.75f + rng.nextFloat() * 0.55f,
                alpha = 0.40f + rng.nextFloat() * 0.30f,
                cream = it % 2 == 0,
            )
        }
    }
    val puffs = remember {
        val rng = Random(99)
        Array(24) {
            FogPuff(
                x = rng.nextFloat() * 1.25f - 0.15f,
                y = 0.08f + rng.nextFloat() * 0.76f,
                cells = 3 + rng.nextInt(4),
                speed = 0.55f + rng.nextFloat() * 0.65f,
                alpha = 0.26f + rng.nextFloat() * 0.22f,
            )
        }
    }
    var frameTick by remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) {
        var lastNanos = 0L
        while (true) {
            withInfiniteAnimationFrameNanos { now ->
                if (lastNanos != 0L) {
                    val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    val lvl = currentLevel
                    val streakSpeed = 0.20f + 1.25f * lvl
                    val puffSpeed = 0.07f + 0.55f * lvl
                    for (s in streaks) {
                        s.x += streakSpeed * s.speed * dt
                        if (s.x > 1.15f) s.x -= 1.35f
                    }
                    for (p in puffs) {
                        p.x += puffSpeed * p.speed * dt
                        if (p.x > 1.15f) p.x -= 1.30f
                    }
                }
                lastNanos = now
                frameTick = now
            }
        }
    }
    Canvas(modifier) {
        // Read frameTick in the draw phase so animation never triggers recomposition.
        @Suppress("UNUSED_EXPRESSION")
        frameTick
        val grid = 4.dp.toPx()
        val fade = (1f - currentProgress).coerceIn(0f, 1f)
        if (fade > 0.01f) {
            for (p in puffs) {
                val gx = floor(p.x * size.width / grid) * grid
                val gy = floor(p.y * size.height / grid) * grid
                val side = p.cells * grid
                val a = p.alpha * fade
                drawRect(FogShade, Offset(gx, gy), Size(side, side), alpha = a * 0.75f)
                drawRect(FogLight, Offset(gx + grid, gy - grid), Size(side, side), alpha = a)
            }
        }
        val count = (4 + (14f * currentLevel).toInt()).coerceIn(4, 18)
        for (i in 0 until count) {
            val s = streaks[i]
            val h = s.heightDp.dp.toPx()
            val w = s.lenDp.dp.toPx()
            drawRoundRect(
                color = if (s.cream) Cream else PaperWhite,
                topLeft = Offset(s.x * size.width, s.y * size.height),
                size = Size(w, h),
                cornerRadius = CornerRadius(h / 2f, h / 2f),
                alpha = s.alpha,
            )
        }
    }
}
