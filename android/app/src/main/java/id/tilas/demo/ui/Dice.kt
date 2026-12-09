package id.tilas.demo.ui

import id.tilas.demo.motionOn
import id.tilas.demo.AppSettings
import android.content.Context
import android.media.AudioAttributes
import android.os.Build
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import id.tilas.demo.ShakeDetector
import id.tilas.demo.ShakeHaptics
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

private val PIPS = mapOf(
    1 to listOf(6 to 6), 2 to listOf(3 to 3, 9 to 9), 3 to listOf(3 to 3, 6 to 6, 9 to 9),
    4 to listOf(3 to 3, 9 to 3, 3 to 9, 9 to 9), 5 to listOf(3 to 3, 9 to 3, 6 to 6, 3 to 9, 9 to 9),
    6 to listOf(3 to 3, 9 to 3, 3 to 6, 9 to 6, 3 to 9, 9 to 9),
)

/** 13×13 pixel die face in the shared palette: ink outline, cream face, shaded edge, 2×2 pips (red for one). */
fun diceGrid(n: Int): List<String> {
    val g = Array(13) { y -> CharArray(13) { x ->
        when {
            (x == 0 || x == 12) && (y == 0 || y == 12) -> '.'
            x == 0 || x == 12 || y == 0 || y == 12 -> 'k'
            x == 11 || y == 11 -> 't'
            else -> 'w'
        }
    } }
    PIPS.getValue(n).forEach { (px, py) -> for (dy in 0..1) for (dx in 0..1) g[py - 1 + dy][px - 1 + dx] = if (n == 1) 'r' else 'k' }
    return g.map { String(it) }
}

val SPARKLE = listOf("...y...", "...y...", "..yWy..", "yyWWWyy", "..yWy..", "...y...", "...y...")

/**
 * Shake n (1..3) buzzes longer and stronger each time; n = 0 is the landing burst after the spin.
 * Sent as game/media vibration: an attribute-less vibration counts as touch feedback, which many phones
 * (and silent mode) mute, so the shakes were not felt on the Xiaomi test phone.
 */
fun shakeBuzz(context: Context, n: Int) {
    if (!AppSettings.haptics.value) return // Getaran is off in Pengaturan
    val vibrator = if (Build.VERSION.SDK_INT >= 31) context.getSystemService(VibratorManager::class.java)?.defaultVibrator
        else @Suppress("DEPRECATION") context.getSystemService(Vibrator::class.java)
    if (vibrator == null || !vibrator.hasVibrator()) return
    val effect = if (n in 1..ShakeDetector.SHAKES) {
        val (ms, amp) = ShakeHaptics.pulse(n)
        VibrationEffect.createOneShot(ms, if (vibrator.hasAmplitudeControl()) amp else VibrationEffect.DEFAULT_AMPLITUDE)
    } else VibrationEffect.createWaveform(ShakeHaptics.LANDING_TIMINGS, ShakeHaptics.LANDING_AMPLITUDES, -1)
    if (Build.VERSION.SDK_INT >= 33) vibrator.vibrate(effect, VibrationAttributes.createForUsage(VibrationAttributes.USAGE_MEDIA))
    else @Suppress("DEPRECATION") vibrator.vibrate(effect, AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).build())
}

/**
 * The pixel die: wobbles harder on each shake, then (once [roll] arrives) spins through random faces, lands on the
 * roll, buzzes and bursts into sparkles. [onLanded] fires once the result is showing (immediately with animations off
 * or when the roll was already stored).
 */
@Composable
fun DiceStage(shakes: Int, roll: Int?, onLanded: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val animate = motionOn()
    val tilt = remember { Animatable(0f) }
    var face by remember { mutableIntStateOf(roll ?: 5) }
    var landed by remember { mutableStateOf(roll != null) }
    val burst = remember { Animatable(if (roll != null) 1f else 0f) }
    val landedNow by rememberUpdatedState(onLanded)
    // The roll owns tilt once available; a shake tween must not cancel its landing callback.
    LaunchedEffect(shakes, roll) {
        if (shakes == 0 || roll != null || !animate) return@LaunchedEffect
        val amp = 8f + 7f * shakes
        tilt.animateTo(amp, tween(70)); tilt.animateTo(-amp * .7f, tween(110)); tilt.animateTo(0f, spring(dampingRatio = .35f, stiffness = 300f))
    }
    LaunchedEffect(roll) {
        if (roll == null) return@LaunchedEffect
        if (!landed) {
            if (animate) {
                // Faces flip fast, then slow down: about 1.2 s in all.
                for (wait in listOf(40L, 40, 50, 60, 70, 90, 110, 140, 180, 230)) {
                    face = (1..6).filter { it != face }.random(Random)
                    tilt.snapTo(tilt.value + 90f)
                    delay(wait)
                }
            }
            face = roll
            launch { tilt.animateTo((tilt.value / 360f).toInt() * 360f + 360f, spring(dampingRatio = .5f, stiffness = 200f)); tilt.snapTo(0f) }
            shakeBuzz(context, 0)
            Sfx.play(Sfx.Cue.STAMP_THUD)
            landed = true
            if (animate) burst.animateTo(1f, spring(dampingRatio = .4f, stiffness = 220f)) else burst.snapTo(1f)
        }
        landedNow()
    }
    Box(modifier.size(150.dp), contentAlignment = Alignment.Center) {
        PixelArt(diceGrid(face), Modifier.size(104.dp).graphicsLayer { rotationZ = tilt.value }, description = "Dadu ${if (landed) face else "?"}")
        if (landed) listOf(Triple(-56, -50, 30), Triple(54, -58, 30), Triple(-46, 52, 18), Triple(58, 40, 22)).forEach { (x, y, s) ->
            PixelArt(SPARKLE, Modifier.offset(x.dp, y.dp).size(s.dp).graphicsLayer { scaleX = burst.value; scaleY = burst.value; alpha = burst.value.coerceIn(0f, 1f) })
        }
    }
}

/** Three dots that fill as shakes land. */
@Composable fun ShakeDots(shakes: Int) {
    Row(Modifier.semantics { contentDescription = "Kocokan $shakes dari ${ShakeDetector.SHAKES}" }, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        repeat(ShakeDetector.SHAKES) { i ->
            Box(Modifier.size(16.dp).background(if (i < shakes) Red else PaperWhite, CircleShape).border(1.5.dp, Ink, CircleShape))
        }
    }
}
