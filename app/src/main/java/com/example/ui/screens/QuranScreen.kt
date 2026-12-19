package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.QuranCatalog
import com.example.data.model.AppPreferences
import com.example.data.model.AudioPlaybackState
import com.example.data.model.Surah
import com.example.ui.components.SakinahSearchBar
import com.example.ui.theme.AmiriFont
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldMid
import com.example.ui.theme.LocalSakinahColors

@Composable
fun QuranScreen(
    preferences: AppPreferences,
    audioState: AudioPlaybackState,
    bookmarkedSurahs: Set<Int>,
    hifzProgress: Map<Int, Int>,
    onOpenSurahReader: (Int) -> Unit,
    onPlaySurah: (Surah) -> Unit,
    onToggleBookmark: (Int) -> Unit,
    onToggleHifz: (Surah) -> Unit,
    contentPadding: PaddingValues
) {
    val extras = LocalSakinahColors.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedTab by remember { mutableIntStateOf(0) } // 0=Surahs, 1=Juz, 2=Saved, 3=Hifz
    val tabs = listOf("Surahs", "Juz", "Saved", "Hifz")

    val lastSurah = QuranCatalog.surahByNumber(preferences.lastSurahNumber)
    val completedHifzCount = remember(hifzProgress) {
        QuranCatalog.allSurahs.count { (hifzProgress[it.number] ?: 0) >= it.ayahCount }
    }
    val khatamPercent = remember(completedHifzCount) {
        ((completedHifzCount.toFloat() / 114f) * 100f).toInt()
    }

    val filteredSurahs by remember(searchQuery, selectedTab, bookmarkedSurahs) {
        derivedStateOf {
            val base = when (selectedTab) {
                2 -> QuranCatalog.allSurahs.filter { bookmarkedSurahs.contains(it.number) }
                else -> QuranCatalog.allSurahs
            }
            if (searchQuery.isBlank()) base
            else {
                val q = searchQuery.trim().lowercase()
                base.filter {
                    it.englishName.lowercase().contains(q) ||
                        it.englishTranslation.lowercase().contains(q) ||
                        it.arabicName.contains(q) ||
                        it.number.toString() == q
                }
            }
        }
    }

    val juzGroups = remember(searchQuery) {
        (1..30).map { juz ->
            val surahsInJuz = QuranCatalog.allSurahs.filter { it.juzStart == juz }
            juz to (surahsInJuz.firstOrNull() ?: QuranCatalog.allSurahs.first())
        }.filter { (juz, surah) ->
            searchQuery.isBlank() || "juz $juz".contains(searchQuery.lowercase()) ||
                surah.englishName.lowercase().contains(searchQuery.lowercase())
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = contentPadding.calculateTopPadding() + 10.dp,
            bottom = contentPadding.calculateBottomPadding() + 18.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header
        item {
            Column {
                Text(
                    text = "Quran",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "القرآن الكريم",
                    fontFamily = AmiriFont,
                    fontSize = 20.sp,
                    color = extras.emerald,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Search
        item {
            SakinahSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = "Search surahs, meanings, or number...",
                modifier = Modifier.testTag("quran_search_bar")
            )
        }

        // Continue Reading Emerald Card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenSurahReader(lastSurah.number) }
                    .testTag("quran_continue_card"),
                shape = RoundedCornerShape(20.dp),
                color = EmeraldDeep,
                border = BorderStroke(1.dp, EmeraldBright.copy(alpha = 0.35f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(EmeraldDeep, EmeraldMid)
                            )
                        )
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "● CONTINUE READING · JUZ ${lastSurah.juzStart}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFA7F0CE),
                            fontWeight = FontWeight.Bold
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = extras.goldSoft
                        ) {
                            Text(
                                text = "Last",
                                style = MaterialTheme.typography.labelSmall,
                                color = extras.gold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = lastSurah.englishName,
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White
                            )
                            Text(
                                text = "${lastSurah.englishTranslation} · ${lastSurah.ayahCount} verses",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFD0F5E4)
                            )
                        }
                        Surface(
                            onClick = { onPlaySurah(lastSurah) },
                            shape = CircleShape,
                            color = Color.White,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Box(
                                modifier = Modifier.size(44.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                val isPlayingThis = audioState.isPlaying && audioState.currentSurah?.number == lastSurah.number
                                Icon(
                                    imageVector = if (isPlayingThis) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = "Play Surah",
                                    tint = EmeraldDeep,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { (lastSurah.number.toFloat() / 114f).coerceIn(0.04f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(50)),
                        color = Color.White,
                        trackColor = Color.White.copy(alpha = 0.25f)
                    )
                }
            }
        }

        // Bookmarks & Khatam Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { selectedTab = 2 }
                        .testTag("quran_bookmarks_tile"),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, extras.cardBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.Bookmark,
                            contentDescription = null,
                            tint = extras.gold,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Bookmarks",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${bookmarkedSurahs.size} saved",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { selectedTab = 3 }
                        .testTag("quran_khatam_tile"),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, extras.cardBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.WorkspacePremium,
                            contentDescription = null,
                            tint = extras.emerald,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Hifz / Khatam",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "$completedHifzCount / 114 ($khatamPercent%)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Segmented Tabs
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                tabs.forEachIndexed { idx, label ->
                    val active = selectedTab == idx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (active) extras.goldSoft else Color.Transparent)
                            .clickable { selectedTab = idx }
                            .padding(vertical = 8.dp)
                            .testTag("quran_tab_${label.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (active) extras.gold else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }

        // List Content
        when (selectedTab) {
            1 -> {
                items(juzGroups, key = { "juz_${it.first}" }) { (juz, startSurah) ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenSurahReader(startSurah.number) },
                        shape = RoundedCornerShape(16.dp),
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
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(extras.emeraldDeep),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$juz",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = extras.emerald,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Juz $juz",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Starts at Surah ${startSurah.englishName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = startSurah.arabicName,
                                fontFamily = AmiriFont,
                                fontSize = 20.sp,
                                color = extras.gold
                            )
                        }
                    }
                }
            }
            else -> {
                if (filteredSurahs.isEmpty()) {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, extras.cardBorder)
                        ) {
                            Column(
                                modifier = Modifier.padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.BookmarkBorder,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(36.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = if (selectedTab == 2) "No saved surahs yet" else "No matching surahs",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (selectedTab == 2) "Tap the bookmark icon beside any surah to keep it handy." else "Try searching by Surah name or number (1–114).",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(filteredSurahs, key = { it.number }) { surah ->
                        val isSaved = bookmarkedSurahs.contains(surah.number)
                        val isMemorized = (hifzProgress[surah.number] ?: 0) >= surah.ayahCount
                        val isPlaying = audioState.isPlaying && audioState.currentSurah?.number == surah.number

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenSurahReader(surah.number) }
                                .testTag("surah_row_${surah.number}"),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                if (isPlaying) extras.gold.copy(alpha = 0.6f) else extras.cardBorder
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 12.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(if (isMemorized) extras.emeraldDeep else MaterialTheme.colorScheme.surfaceVariant),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${surah.number}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (isMemorized) extras.emerald else extras.gold,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = surah.englishName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${surah.revelationType} · ${surah.ayahCount} verses",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = surah.arabicName,
                                    fontFamily = AmiriFont,
                                    fontSize = 20.sp,
                                    color = if (isPlaying) extras.gold else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )
                                if (selectedTab == 3) {
                                    IconButton(onClick = { onToggleHifz(surah) }) {
                                        Icon(
                                            imageVector = if (isMemorized) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                            contentDescription = "Mark memorized",
                                            tint = if (isMemorized) extras.emerald else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                } else {
                                    IconButton(onClick = { onToggleBookmark(surah.number) }) {
                                        Icon(
                                            imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                            contentDescription = "Bookmark surah",
                                            tint = if (isSaved) extras.gold else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                IconButton(onClick = { onPlaySurah(surah) }) {
                                    Icon(
                                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = "Play surah",
                                        tint = if (isPlaying) extras.gold else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(22.dp)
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
