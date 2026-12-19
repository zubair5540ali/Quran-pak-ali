package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AudioPlaybackState
import com.example.ui.components.ReciterAvatar
import com.example.ui.theme.AmiriFont
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldText
import com.example.ui.theme.LocalSakinahColors
import com.example.ui.theme.SapphireBottom
import com.example.ui.theme.SapphireMid
import com.example.ui.theme.SapphireTop
import com.example.utils.PrayerCalculator
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun FullPlayerOverlay(
    audioState: AudioPlaybackState,
    onCollapse: () -> Unit,
    onPlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSeek: (Long) -> Unit,
    onToggleRepeat: () -> Unit,
    onOpenReader: (Int) -> Unit
) {
    val surah = audioState.currentSurah ?: return
    val reciter = audioState.currentReciter ?: return
    val extras = LocalSakinahColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(SapphireTop, SapphireMid, Color(0xFF090D16))
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onCollapse,
                modifier = Modifier.testTag("full_player_collapse")
            ) {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "Minimize player",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "NOW RECITING",
                    style = MaterialTheme.typography.labelSmall,
                    color = GoldText,
                    letterSpacing = 1.6.sp
                )
                Text(
                    text = "Juz ${surah.juzStart} · ${surah.revelationType}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.72f)
                )
            }
            IconButton(onClick = { onOpenReader(surah.number) }) {
                Icon(
                    imageVector = Icons.Rounded.AutoStories,
                    contentDescription = "Open Quran reader",
                    tint = GoldText
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Ornamental Octagonal Medallion
        Box(
            modifier = Modifier.size(250.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val outer = size.minDimension * 0.46f
                val p1 = Path()
                val p2 = Path()
                for (i in 0 until 4) {
                    val a1 = Math.toRadians((i * 90).toDouble())
                    val a2 = Math.toRadians((i * 90 + 45).toDouble())
                    val x1 = cx + outer * cos(a1).toFloat()
                    val y1 = cy + outer * sin(a1).toFloat()
                    val x2 = cx + outer * cos(a2).toFloat()
                    val y2 = cy + outer * sin(a2).toFloat()
                    if (i == 0) {
                        p1.moveTo(x1, y1); p2.moveTo(x2, y2)
                    } else {
                        p1.lineTo(x1, y1); p2.lineTo(x2, y2)
                    }
                }
                p1.close(); p2.close()
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(GoldPrimary.copy(alpha = 0.16f), Color.Transparent)
                    ),
                    radius = outer * 1.1f
                )
                drawPath(p1, GoldPrimary.copy(alpha = 0.35f), style = Stroke(width = 2.5f))
                drawPath(p2, GoldPrimary.copy(alpha = 0.35f), style = Stroke(width = 2.5f))
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = surah.arabicName,
                    fontFamily = AmiriFont,
                    fontSize = 46.sp,
                    fontWeight = FontWeight.Bold,
                    color = GoldText,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${surah.ayahCount} verses",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.72f)
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Surah & Reciter Info
        Text(
            text = "${surah.number}. ${surah.englishName}",
            style = MaterialTheme.typography.headlineLarge,
            color = Color.White,
            textAlign = TextAlign.Center
        )
        Text(
            text = surah.englishTranslation,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.75f)
        )
        Spacer(modifier = Modifier.height(14.dp))
        Surface(
            shape = RoundedCornerShape(50),
            color = Color.White.copy(alpha = 0.08f),
            border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.25f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ReciterAvatar(reciter = reciter, size = 26.dp, isCircular = true)
                Text(
                    text = "${reciter.name} · ${reciter.style}",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White
                )
            }
        }

        if (audioState.errorMessage != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = audioState.errorMessage,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Seek Slider
        val duration = audioState.durationMs.coerceAtLeast(1L).toFloat()
        val position = audioState.currentPositionMs.coerceIn(0L, audioState.durationMs.coerceAtLeast(1L)).toFloat()
        Slider(
            value = if (audioState.durationMs > 0) position else 0f,
            onValueChange = { onSeek(it.toLong()) },
            valueRange = 0f..duration,
            colors = SliderDefaults.colors(
                thumbColor = GoldPrimary,
                activeTrackColor = GoldPrimary,
                inactiveTrackColor = Color.White.copy(alpha = 0.18f)
            ),
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = PrayerCalculator.formatDuration(audioState.currentPositionMs),
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.72f)
            )
            Text(
                text = PrayerCalculator.formatDuration(audioState.durationMs),
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.72f)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Transport Controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onToggleRepeat) {
                Icon(
                    imageVector = if (audioState.repeatEnabled) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                    contentDescription = "Toggle repeat",
                    tint = if (audioState.repeatEnabled) GoldPrimary else Color.White.copy(alpha = 0.6f),
                    modifier = Modifier.size(26.dp)
                )
            }
            IconButton(onClick = onPrevious) {
                Icon(
                    imageVector = Icons.Rounded.SkipPrevious,
                    contentDescription = "Previous surah",
                    tint = Color.White,
                    modifier = Modifier.size(36.dp)
                )
            }
            Surface(
                onClick = onPlayPause,
                shape = CircleShape,
                color = GoldPrimary,
                modifier = Modifier
                    .size(72.dp)
                    .testTag("full_player_play_pause")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (audioState.isBuffering) {
                        CircularProgressIndicator(
                            color = SapphireBottom,
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(30.dp)
                        )
                    } else {
                        Icon(
                            imageVector = if (audioState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = "Play or pause",
                            tint = SapphireBottom,
                            modifier = Modifier.size(38.dp)
                        )
                    }
                }
            }
            IconButton(onClick = onNext) {
                Icon(
                    imageVector = Icons.Rounded.SkipNext,
                    contentDescription = "Next surah",
                    tint = Color.White,
                    modifier = Modifier.size(36.dp)
                )
            }
            Spacer(modifier = Modifier.width(48.dp))
        }

        Spacer(modifier = Modifier.height(22.dp))
    }
}
