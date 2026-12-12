package id.tilas.demo.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import id.tilas.demo.GameState
import id.tilas.demo.Koleksi
import id.tilas.demo.KoleksiSet
import id.tilas.demo.Rank
import id.tilas.demo.RankProgress
import id.tilas.demo.SetKind
import id.tilas.demo.motionOn
import java.util.Locale

private val ID_LOCALE: Locale = Locale.forLanguageTag("id-ID")

private fun formatXp(xp: Int): String = "%,d".format(ID_LOCALE, xp)

private fun rankHint(progress: RankProgress): String {
    val next = progress.next
    val span = progress.span
    return if (next != null && span != null) {
        "${formatXp((span - progress.into).coerceAtLeast(0))} XP lagi menuju ${next.title}"
    } else {
        "Pangkat tertinggi"
    }
}

/** Player rank, XP progress bar, and Rantai Pos streak summary at the top of the Album. */
@Composable
fun LelanaCard(state: GameState, modifier: Modifier = Modifier) {
    val progress = state.rankProgress
    val xpText = formatXp(state.xp)
    val hint = rankHint(progress)
    PaperCard(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {
                contentDescription = "Pangkat ${progress.rank.title}, $xpText XP, $hint"
            },
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "PANGKAT LELANA",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp,
                color = Green,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = progress.rank.title,
                    modifier = Modifier.weight(1f),
                    fontFamily = Fraunces,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = Red,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "$xpText XP",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Ink,
                    maxLines = 1,
                )
            }
            Box(Modifier.fillMaxWidth().height(8.dp).background(Track, RoundedCornerShape(50))) {
                if (progress.fraction > 0f) {
                    Box(Modifier.fillMaxWidth(progress.fraction).fillMaxHeight().background(Red, RoundedCornerShape(50)))
                }
            }
            Text(
                text = hint,
                fontSize = 12.sp,
                color = Ink.copy(alpha = 0.75f),
            )
            Text(
                text = "Rantai Pos ${state.streak} hari · Rekor ${state.bestStreak} hari",
                fontSize = 12.sp,
                color = Ink,
            )
        }
    }
}

/** Collection badges (11 categories + 3 story chapters) displayed under the Lelana card. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun KoleksiSection(state: GameState, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "KOLEKSI",
                modifier = Modifier.weight(1f),
                fontFamily = Fraunces,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = Ink,
            )
            Text(
                text = "${state.koleksiDone.size}/${state.koleksiSets.size}",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Green,
            )
        }
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            state.koleksiSets.forEach { set ->
                val captured = Koleksi.count(set, state.capturedIds)
                val done = set.landmarkIds.isNotEmpty() && captured == set.landmarkIds.size
                KoleksiBadge(set, captured, done)
            }
        }
    }
}

@Composable
private fun KoleksiBadge(set: KoleksiSet, captured: Int, done: Boolean) {
    val shape = RoundedCornerShape(12.dp)
    val bg = if (done) Gold else PaperWhite
    val borderWidth = if (done) 1.5.dp else 1.dp
    val borderColor = if (done) Ink else Ink.copy(alpha = 0.35f)
    val textColor = if (done) Ink else Ink.copy(alpha = 0.8f)
    val kindLabel = if (set.kind == SetKind.BAB) "BAB" else "KATEGORI"
    Column(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .background(bg, shape)
            .border(borderWidth, borderColor, shape)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = kindLabel,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = if (done) Ink else Green,
            maxLines = 1,
        )
        Text(
            text = set.title,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = if (done) "✓ Lengkap" else "$captured/${set.landmarkIds.size}",
            fontSize = 11.sp,
            color = textColor,
            maxLines = 1,
        )
    }
}

/** Celebration dialog shown on the map when the player's rank increases during a session. */
@Composable
fun RankUpDialog(rank: Rank, progress: RankProgress, onClose: () -> Unit) {
    LaunchedEffect(rank) { Sfx.play(Sfx.Cue.FOG_CHIME) }
    val animate = remember { motionOn() }
    val scale = remember(rank) { Animatable(if (animate) 0.6f else 1f) }
    LaunchedEffect(rank, animate) {
        if (animate) {
            scale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow,
                ),
            )
        }
    }
    Dialog(onDismissRequest = onClose) {
        val shape = RoundedCornerShape(16.dp)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .paperShadow(shape, 6.dp)
                .background(PaperWhite, shape)
                .border(1.5.dp, Ink.copy(alpha = 0.4f), shape)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "NAIK PANGKAT!",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp,
                color = Green,
            )
            Text(
                text = rank.title,
                modifier = Modifier.graphicsLayer {
                    scaleX = scale.value
                    scaleY = scale.value
                },
                fontFamily = Fraunces,
                fontWeight = FontWeight.Bold,
                fontSize = 30.sp,
                lineHeight = 34.sp,
                color = Red,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "Kantor Pos Halimun mengakui langkahmu, ${rank.title}.",
                fontSize = 13.sp,
                color = Ink,
                textAlign = TextAlign.Center,
            )
            Text(
                text = rankHint(progress),
                fontSize = 12.sp,
                color = Ink.copy(alpha = 0.75f),
                textAlign = TextAlign.Center,
            )
            PostalAction("Lanjut", action = onClose)
        }
    }
}
