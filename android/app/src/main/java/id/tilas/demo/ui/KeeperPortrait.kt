package id.tilas.demo.ui

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import id.tilas.demo.R

/** Shared illustrated Penjaga for dialogue and the non-AR encounter. */
@Composable fun KeeperPortrait(modifier: Modifier, description: String) {
    Image(painterResource(R.drawable.keeper_halimun), contentDescription = description, modifier = modifier)
}
