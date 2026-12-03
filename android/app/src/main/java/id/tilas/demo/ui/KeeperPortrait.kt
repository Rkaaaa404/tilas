package id.tilas.demo.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** The place's Penjaga as pixel art (original paper-lantern spirit); [mood] follows the dialogue portrait. */
@Composable fun KeeperPortrait(keeperId: String, modifier: Modifier, description: String, mood: String = "hopeful") {
    PixelArt(penjagaGrid(keeperId, mood), modifier, description = description)
}
