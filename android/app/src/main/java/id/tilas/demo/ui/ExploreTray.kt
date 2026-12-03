package id.tilas.demo.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.tilas.demo.Landmark
import id.tilas.demo.PositionFix

/** Selection only: proximity here never unlocks an encounter. */
@Composable fun ExploreTray(landmarks: List<Landmark>, captured: Set<String>, position: PositionFix?,
    modifier: Modifier = Modifier, onSelect: (String) -> Unit) {
    val choices = remember(landmarks, captured, position) {
        val remaining = landmarks.filter { it.id !in captured }.ifEmpty { landmarks }
        (position?.let { p -> remaining.sortedBy { p.point.distanceTo(it.point) } } ?: remaining).take(5)
    }
    Column(modifier.testTag("explore-tray"), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        PaperChip(when {
            position == null -> "Pilihan jelajah · lokasi belum tersedia"
            position.mock -> "Dekat posisi simulasi · Demo"
            else -> "Dekat posisi terakhir · Demo"
        })
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(end=4.dp)) {
            items(choices, key = { it.id }) { landmark ->
                PaperCard(Modifier.width(160.dp).clickable(role=Role.Button) { onSelect(landmark.id) }) {
                    Row(Modifier.padding(10.dp), horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                        PixelStandee(landmark.sprite, landmark.id in captured, Modifier.size(36.dp,48.dp))
                        Column(Modifier.weight(1f)) {
                            Text(landmark.name, maxLines=2, overflow=TextOverflow.Ellipsis,
                                fontSize=12.sp, fontWeight=FontWeight.Bold, color=Ink)
                            Text(if(landmark.id in captured) "Tersimpan" else "Temukan jejak",
                                fontSize=10.sp, color=Green)
                        }
                    }
                }
            }
        }
    }
}
