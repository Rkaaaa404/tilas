package id.tilas.demo.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.tilas.demo.Region

enum class MicState { ACTIVE, INACTIVE }

/** Bottom map prompt for Tiup Halimun: blow into the mic or tap "Kibas kabut" 4 times. */
@Composable
fun BlowPrompt(
    region: Region,
    progress: Float,
    micState: MicState,
    onGust: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = progress.coerceIn(0f, 1f)
    PaperCard(modifier.fillMaxWidth().testTag("blow-prompt")) {
        AirmailStripe(Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)))
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                "Halimun masih menyelimuti Kec. ${region.name}",
                fontFamily = Fraunces,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = Ink,
            )
            Text(
                if (micState == MicState.ACTIVE) "Tiup ke mikrofon untuk mengusir kabut"
                else "Mikrofon tidak aktif · ketuk Kibas kabut 4 kali",
                fontSize = 12.sp,
                color = Ink.copy(alpha = .85f),
            )
            Box(
                Modifier.fillMaxWidth().height(10.dp)
                    .background(Track, RoundedCornerShape(50))
                    .border(1.dp, Ink.copy(alpha = .35f), RoundedCornerShape(50))
            ) {
                if (p > 0f) {
                    Box(Modifier.fillMaxWidth(p).fillMaxHeight().background(Green, RoundedCornerShape(50)))
                }
            }
            // Silent tap: no SFX here so the speaker never feeds back into the active mic.
            val shape = RoundedCornerShape(10.dp)
            val interaction = remember { MutableInteractionSource() }
            Button(
                onClick = onGust,
                interactionSource = interaction,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).paperPress(interaction).paperShadow(shape, 2.dp),
                shape = shape,
                colors = ButtonDefaults.buttonColors(containerColor = Red, contentColor = PaperWhite),
                border = BorderStroke(1.5.dp, Ink),
                contentPadding = PaddingValues(12.dp),
            ) {
                Text("Kibas kabut", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }
    }
}
