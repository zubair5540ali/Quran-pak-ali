package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.IslamicLibraryCatalog
import com.example.data.local.QuranCatalog
import com.example.data.model.AppPreferences
import com.example.data.model.Reciter
import com.example.data.model.Surah
import com.example.ui.theme.AmiriFont
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldText
import com.example.ui.theme.LocalSakinahColors
import com.example.ui.theme.QuickPurple

@Composable
fun TasbihScreen(
    preferences: AppPreferences,
    onIncrement: () -> Unit,
    onReset: () -> Unit,
    onSelectPhrase: (String) -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues
) {
    BackHandler(onBack = onBack)
    val extras = LocalSakinahColors.current
    val haptic = LocalHapticFeedback.current
    val phrase = IslamicLibraryCatalog.dhikrPhrases.firstOrNull { it.id == preferences.selectedDhikrId }
        ?: IslamicLibraryCatalog.dhikrPhrases.first()

    val count = preferences.dhikrCountToday
    val cycleCount = count % phrase.target
    val progress = cycleCount.toFloat() / phrase.target.toFloat()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(EmeraldDeep.copy(alpha = 0.7f), MaterialTheme.colorScheme.background)
                )
            )
            .padding(
                top = contentPadding.calculateTopPadding() + 8.dp,
                bottom = contentPadding.calculateBottomPadding() + 24.dp,
                start = 16.dp,
                end = 16.dp
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("tasbih_back")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = MaterialTheme.colorScheme.onBackground)
            }
            Text("Digital Tasbih", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
            IconButton(onClick = onReset, modifier = Modifier.testTag("tasbih_reset")) {
                Icon(Icons.Rounded.Refresh, "Reset counter", tint = extras.gold)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(IslamicLibraryCatalog.dhikrPhrases, key = { it.id }) { item ->
                val active = item.id == phrase.id
                Surface(
                    onClick = { onSelectPhrase(item.id) },
                    shape = RoundedCornerShape(50),
                    color = if (active) extras.goldSoft else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, if (active) extras.gold else extras.cardBorder),
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Text(
                        text = item.transliteration,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (active) extras.gold else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(26.dp))

        Text(
            text = phrase.arabic,
            fontFamily = AmiriFont,
            fontSize = 38.sp,
            fontWeight = FontWeight.Bold,
            color = extras.gold,
            textAlign = TextAlign.Center
        )
        Text(
            text = phrase.meaning,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.weight(1f))

        // Large Tactile Tap Ring
        Box(
            modifier = Modifier
                .size(240.dp)
                .clip(CircleShape)
                .clickable {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onIncrement()
                }
                .testTag("tasbih_tap_circle"),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = 12.dp.toPx()
                drawCircle(
                    color = extras.cardBorder.copy(alpha = 0.55f),
                    style = Stroke(width = stroke)
                )
                drawArc(
                    brush = Brush.sweepGradient(listOf(EmeraldBright, GoldPrimary, EmeraldBright)),
                    startAngle = -90f,
                    sweepAngle = 360f * progress.coerceIn(0f, 1f),
                    useCenter = false,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$count",
                    fontSize = 58.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "$cycleCount / ${phrase.target}",
                    style = MaterialTheme.typography.labelLarge,
                    color = extras.gold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Tap to count",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Text(
            text = "\"Verily, in the remembrance of Allah do hearts find rest.\" — Surah Ar-Ra'd 13:28",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
    }
}

@Composable
fun SukoonScreen(
    onPlaySurah: (Surah, Reciter) -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues
) {
    BackHandler(onBack = onBack)
    val extras = LocalSakinahColors.current
    val infiniteTransition = rememberInfiniteTransition(label = "breath")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    val calmingTracks = listOf(
        Triple(55, "dosari", "Surah Ar-Rahman · Mercy & Calm"),
        Triple(67, "kurdi", "Surah Al-Mulk · Nightly Peace"),
        Triple(36, "alafasy", "Surah Ya-Sin · Heart of the Quran"),
        Triple(18, "balushi", "Surah Al-Kahf · Friday Tranquility"),
        Triple(93, "noreen", "Surah Ad-Duhaa · Hope & Comfort")
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF281A46), MaterialTheme.colorScheme.background)
                )
            ),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = contentPadding.calculateTopPadding() + 8.dp,
            bottom = contentPadding.calculateBottomPadding() + 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("sukoon_back")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(4.dp))
                Column {
                    Text("Sukoon", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                    Text("Peaceful recitations for quiet reflection", style = MaterialTheme.typography.bodySmall, color = Color(0xFFD5C4FF))
                }
            }
        }

        // Breathing Tranquility Orb
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(164.dp)
                        .scale(pulse)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(QuickPurple.copy(alpha = 0.55f), Color.Transparent)
                            )
                        )
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "أَلَا بِذِكْرِ اللَّهِ",
                        fontFamily = AmiriFont,
                        fontSize = 26.sp,
                        color = GoldText
                    )
                    Text(
                        text = "تَطْمَئِنُّ الْقُلُوبُ",
                        fontFamily = AmiriFont,
                        fontSize = 26.sp,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Breathe deeply · Listen peacefully",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFFD5C4FF)
                    )
                }
            }
        }

        items(calmingTracks, key = { it.first }) { (surahNum, reciterId, subtitle) ->
            val surah = QuranCatalog.surahByNumber(surahNum)
            val reciter = QuranCatalog.reciterById(reciterId)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onPlaySurah(surah, reciter) },
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, extras.cardBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(QuickPurple.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${surah.number}",
                            style = MaterialTheme.typography.titleSmall,
                            color = QuickPurple,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(subtitle, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                        Text(reciter.name, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Icon(Icons.Rounded.PlayArrow, "Play", tint = extras.gold, modifier = Modifier.size(28.dp))
                }
            }
        }
    }
}
