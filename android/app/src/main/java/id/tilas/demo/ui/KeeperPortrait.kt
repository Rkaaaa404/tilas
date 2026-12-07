package id.tilas.demo.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer

/** Still frame per mood in content/sprites/penjaga.json (drawn by scripts/draw_penjaga_sprites.py). */
private val MOOD_FRAME = mapOf("idle" to 0, "hopeful" to 4, "sad" to 5)

/**
 * The place's Penjaga (an original spirit in a white beskap and blangkon, never a real person). [mood] follows the
 * dialogue portrait; while [talking] only the mouth moves. A new [reaction] key nods the sprite, as the Burung Pos does.
 */
@Composable fun KeeperPortrait(modifier: Modifier, description: String, mood: String = "hopeful", talking: Boolean = false, reaction: String? = null) {
    val base = if (mood in MOOD_FRAME) mood else "idle"
    val nod = rememberNod(reaction)
    PostalSprite("penjaga", if (talking) "$base-talk" else base, description, modifier.graphicsLayer { rotationZ = nod.value }, MOOD_FRAME.getValue(base))
}
