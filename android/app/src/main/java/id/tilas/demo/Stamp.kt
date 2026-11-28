package id.tilas.demo

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun Stamp(label: String, variant: String) {
    val color = Color(0xFFA23A35)
    Column(Modifier.padding(vertical = 12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (variant == "Sayap") Text("❮❮", color = color)
            Text(label.uppercase(), fontWeight = FontWeight.Bold, color = color,
                modifier = Modifier.rotate(if (variant == "Terbalik + panah") 180f else 0f)
                    .border(2.dp, color, RoundedCornerShape(4.dp)).padding(12.dp))
            if (variant == "Sayap") Text("❯❯", color = color)
            if (variant == "Terbalik + panah") Text("↑", color = color)
        }
        Text(variant, color = color)
    }
}
