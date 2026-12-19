package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.TextDecrease
import androidx.compose.material.icons.rounded.TextIncrease
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AudioPlaybackState
import com.example.data.model.ReaderUiState
import com.example.data.model.Surah
import com.example.ui.theme.AmiriFont
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.LocalSakinahColors

@Composable
fun SurahReaderScreen(
    surah: Surah,
    readerState: ReaderUiState,
    audioState: AudioPlaybackState,
    isBookmarked: Boolean,
    isMemorized: Boolean,
    onBack: () -> Unit,
    onPlaySurah: (Surah) -> Unit,
    onToggleBookmark: () -> Unit,
    onToggleMemorized: () -> Unit,
    onRetry: () -> Unit,
    contentPadding: PaddingValues
) {
    BackHandler(onBack = onBack)
    val extras = LocalSakinahColors.current
    var arabicFontSize by remember { mutableFloatStateOf(26f) }
    var showTranslation by remember { mutableStateOf(true) }
    val isPlayingThis = audioState.isPlaying && audioState.currentSurah?.number == surah.number

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(top = contentPadding.calculateTopPadding())
    ) {
        // Top App Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("reader_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = surah.englishName,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "${surah.englishTranslation} · ${surah.revelationType} · ${surah.ayahCount} verses",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = { showTranslation = !showTranslation }) {
                Icon(
                    imageVector = Icons.Rounded.Translate,
                    contentDescription = "Toggle translation",
                    tint = if (showTranslation) extras.gold else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onToggleBookmark) {
                Icon(
                    imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                    contentDescription = "Bookmark surah",
                    tint = if (isBookmarked) extras.gold else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Control Strip: Font size + Play Audio + Mark Memorized
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = { onPlaySurah(surah) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmeraldBright,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("reader_play_button")
            ) {
                Icon(
                    imageVector = if (isPlayingThis) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = if (isPlayingThis) "Pause Recitation" else "Listen Audio")
            }

            Surface(
                onClick = onToggleMemorized,
                shape = RoundedCornerShape(12.dp),
                color = if (isMemorized) extras.emeraldDeep else MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, if (isMemorized) extras.emerald else extras.cardBorder),
                modifier = Modifier.height(48.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Hifz complete",
                        tint = if (isMemorized) extras.emerald else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (isMemorized) "Done" else "Hifz",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isMemorized) extras.emerald else MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            IconButton(
                onClick = { arabicFontSize = (arabicFontSize - 2f).coerceAtLeast(18f) }
            ) {
                Icon(
                    imageVector = Icons.Rounded.TextDecrease,
                    contentDescription = "Decrease Arabic font",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = { arabicFontSize = (arabicFontSize + 2f).coerceAtMost(40f) }
            ) {
                Icon(
                    imageVector = Icons.Rounded.TextIncrease,
                    contentDescription = "Increase Arabic font",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Body Content
        when (readerState) {
            is ReaderUiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = extras.gold)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Loading Surah ${surah.englishName}...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            is ReaderUiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, extras.cardBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = surah.arabicName,
                                fontFamily = AmiriFont,
                                fontSize = 36.sp,
                                color = extras.gold
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = readerState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = onRetry,
                                colors = ButtonDefaults.buttonColors(containerColor = extras.gold)
                            ) {
                                Text("Try Again", color = MaterialTheme.colorScheme.onPrimary)
                            }
                        }
                    }
                }
            }
            is ReaderUiState.Success -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 8.dp,
                        bottom = contentPadding.calculateBottomPadding() + 24.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Surah Ornamental Banner + Bismillah
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            color = EmeraldDeep,
                            border = BorderStroke(1.dp, extras.gold.copy(alpha = 0.45f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(EmeraldDeep, Color(0xFF0A2A22))
                                        )
                                    )
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = surah.arabicName,
                                    fontFamily = AmiriFont,
                                    fontSize = 36.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = extras.gold
                                )
                                Text(
                                    text = "${surah.englishName} · ${surah.englishTranslation}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                                if (surah.number != 1 && surah.number != 9) {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    HorizontalDivider(color = extras.gold.copy(alpha = 0.25f))
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                        fontFamily = AmiriFont,
                                        fontSize = 24.sp,
                                        color = Color.White
                                    )
                                }
                                if (readerState.isFromCacheOrBundled) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Showing offline highlighted verses · Connect to load all ${surah.ayahCount} verses",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF9EE8C8),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }

                    items(readerState.ayahs, key = { it.numberInSurah }) { ayah ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, extras.cardBorder)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Start
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(CircleShape)
                                            .background(extras.goldSoft),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${ayah.numberInSurah}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = extras.gold,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = ayah.arabicText,
                                    fontFamily = AmiriFont,
                                    fontSize = arabicFontSize.sp,
                                    lineHeight = (arabicFontSize * 1.9f).sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                if (showTranslation && ayah.englishText.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    HorizontalDivider(color = extras.cardBorder.copy(alpha = 0.7f))
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = ayah.englishText,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        lineHeight = 23.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
