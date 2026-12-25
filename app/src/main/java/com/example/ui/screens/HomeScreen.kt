package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AsmaUlHusnaCatalog
import com.example.data.local.IslamicLibraryCatalog
import com.example.data.local.QuranCatalog
import com.example.data.model.AppPreferences
import com.example.data.model.AudioPlaybackState
import com.example.data.model.ListeningDay
import com.example.data.model.PrayerSchedule
import com.example.data.model.Reciter
import com.example.data.model.Surah
import com.example.ui.components.GoldPlusBadge
import com.example.ui.components.PrayerHeroCard
import com.example.ui.components.ReciterAvatar
import com.example.ui.components.SakinahBrandMark
import com.example.ui.theme.AmiriFont
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldMid
import com.example.ui.theme.LocalSakinahColors
import com.example.ui.theme.QuickAmber
import com.example.ui.theme.QuickEmerald
import com.example.ui.theme.QuickPurple
import com.example.ui.theme.QuickSky
import com.example.ui.theme.UrduNastaliqFont

@Composable
fun HomeScreen(
    schedule: PrayerSchedule,
    preferences: AppPreferences,
    audioState: AudioPlaybackState,
    weeklyListening: List<ListeningDay>,
    streakDays: Int,
    onOpenPlusSheet: () -> Unit,
    onOpenSchedule: () -> Unit,
    onOpenQibla: () -> Unit,
    onOpenSukoon: () -> Unit,
    onOpenTasbih: () -> Unit,
    onOpenCompleteQuran: () -> Unit,
    onOpenAsmaUlHusna: () -> Unit,
    onOpenIslamicAi: () -> Unit,
    onOpenNamazGuide: () -> Unit,
    onOpenDailyKnowledge: () -> Unit = {},
    onOpenCityPicker: () -> Unit,
    onPlaySurah: (Surah, Reciter) -> Unit,
    onOpenSurahReader: (Int) -> Unit,
    onSeeAllReciters: () -> Unit,
    onIncrementDhikr: () -> Unit,
    contentPadding: PaddingValues
) {
    val extras = LocalSakinahColors.current
    val lastSurah = audioState.currentSurah ?: QuranCatalog.surahByNumber(preferences.lastSurahNumber)
    val lastReciter = audioState.currentReciter ?: QuranCatalog.reciterById(preferences.lastReciterId)
    val popularReciters = QuranCatalog.reciters.filter { it.isPopular }
    val activeDhikr = IslamicLibraryCatalog.dhikrPhrases.firstOrNull { it.id == preferences.selectedDhikrId }
        ?: IslamicLibraryCatalog.dhikrPhrases.first()

    val todayListening = weeklyListening.lastOrNull()?.listeningMinutes ?: 0
    val weekListening = weeklyListening.sumOf { it.listeningMinutes }
    val todayReading = weeklyListening.lastOrNull()?.readingMinutes ?: 0
    val weekReading = weeklyListening.sumOf { it.readingMinutes }
    val maxBarValue = (weeklyListening.maxOfOrNull { it.listeningMinutes + it.readingMinutes } ?: 1).coerceAtLeast(1)

    val featuredSurah = if (schedule.isFriday) QuranCatalog.surahByNumber(18) else QuranCatalog.surahByNumber(67)
    val bannerTitle = if (schedule.isFriday) "Jummah Mubarak" else "Evening Reflection"
    val bannerSubtitle = if (schedule.isFriday) "Sunnah of Friday: Surah Al-Kahf" else "Nightly protection: Surah Al-Mulk"

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = contentPadding.calculateTopPadding() + 8.dp,
            bottom = contentPadding.calculateBottomPadding() + 18.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Sacred Bismillah Banner at the very top
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp, bottom = 0.dp)
                    .testTag("home_bismillah_header"),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                    fontFamily = AmiriFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 23.sp,
                    color = extras.gold,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Top Brand Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SakinahBrandMark()
                GoldPlusBadge(onClick = onOpenPlusSheet)
            }
        }

        // Sapphire Prayer Time Hero Card
        item {
            PrayerHeroCard(
                schedule = schedule,
                onLocationClick = onOpenCityPicker,
                onScheduleClick = onOpenSchedule
            )
        }

        // 4 Quick Action Cards (Qibla, Sukoon, Tasbih, Schedule)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionTile(
                    label = "Qibla",
                    icon = Icons.Rounded.Explore,
                    accent = QuickAmber,
                    onClick = onOpenQibla,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_qibla")
                )
                QuickActionTile(
                    label = "Sukoon",
                    icon = Icons.Rounded.SelfImprovement,
                    accent = QuickPurple,
                    onClick = onOpenSukoon,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_sukoon")
                )
                QuickActionTile(
                    label = "Tasbih",
                    icon = Icons.Rounded.TouchApp,
                    accent = QuickEmerald,
                    onClick = onOpenTasbih,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_tasbih")
                )
                QuickActionTile(
                    label = "Schedule",
                    icon = Icons.Rounded.CalendarMonth,
                    accent = QuickSky,
                    onClick = onOpenSchedule,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_schedule")
                )
            }
        }

        // Daily Islamic Knowledge banner (Ayah, Hadith, Dua, Azkar & Streak)
        item {
            Surface(
                onClick = onOpenDailyKnowledge,
                shape = RoundedCornerShape(18.dp),
                color = EmeraldDeep,
                border = BorderStroke(1.dp, extras.gold.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_daily_knowledge_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(EmeraldDeep, EmeraldMid.copy(alpha = 0.88f))))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.Black.copy(alpha = 0.24f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoStories,
                            contentDescription = "Daily Islamic Knowledge",
                            tint = Color(0xFFF5D882),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Daily Islamic Knowledge",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFF7E09C)
                        )
                        Text(
                            text = "Ayah, Hadith, Dua & Morning/Evening Azkar",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFD9EFE3),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (preferences.dailyLearningStreak > 0) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.Black.copy(alpha = 0.25f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(Icons.Rounded.LocalFireDepartment, null, tint = Color(0xFFF7D674), modifier = Modifier.size(14.dp))
                                Text(
                                    text = "${preferences.dailyLearningStreak}d",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFF7E09C),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = Color(0xFFF5D882)
                    )
                }
            }
        }

        // Second Quick Action Row (responsive: 4 across when room allows, 2x2 wrap on narrow widths)
        item {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val useFourColumns = maxWidth >= 320.dp
                val tileHeight = 102.dp
                val gap = 8.dp

                val quranCard: @Composable (Modifier) -> Unit = { mod ->
                    QuickActionTile(
                        label = "Quran Pak",
                        icon = Icons.AutoMirrored.Rounded.MenuBook,
                        accent = EmeraldMid,
                        iconTint = Color(0xFFF5D882),
                        borderColor = extras.gold.copy(alpha = 0.45f),
                        onClick = onOpenCompleteQuran,
                        modifier = mod
                            .height(tileHeight)
                            .testTag("home_complete_quran_card")
                    )
                }
                val namesCard: @Composable (Modifier) -> Unit = { mod ->
                    QuickActionTile(
                        label = "99 Names",
                        icon = Icons.Rounded.AutoAwesome,
                        accent = extras.gold,
                        iconTint = Color(0xFF1A241E),
                        borderColor = extras.gold.copy(alpha = 0.45f),
                        onClick = onOpenAsmaUlHusna,
                        modifier = mod
                            .height(tileHeight)
                            .testTag("home_asma_ul_husna_card")
                    )
                }
                val aiCard: @Composable (Modifier) -> Unit = { mod ->
                    Surface(
                        onClick = onOpenIslamicAi,
                        modifier = mod
                            .height(tileHeight)
                            .testTag("home_islamic_ai_card"),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, extras.gold.copy(alpha = 0.45f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 3.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(EmeraldDeep, EmeraldMid)
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                IslamicAiBrainIcon(size = 26.dp)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Islamic AI",
                                style = MaterialTheme.typography.labelMedium,
                                fontSize = if (useFourColumns) 10.sp else 12.sp,
                                letterSpacing = (-0.2).sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Ask Islam",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = if (useFourColumns) 8.5.sp else 10.sp,
                                color = extras.gold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                val namazCard: @Composable (Modifier) -> Unit = { mod ->
                    Surface(
                        onClick = onOpenNamazGuide,
                        modifier = mod
                            .height(tileHeight)
                            .testTag("home_namaz_guide_card"),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, extras.gold.copy(alpha = 0.45f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 3.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(EmeraldDeep, EmeraldMid)
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Mosque,
                                    contentDescription = "Namaz Guide — Complete Prayer Guide",
                                    tint = Color(0xFFF5D882),
                                    modifier = Modifier.size(25.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Namaz Guide",
                                style = MaterialTheme.typography.labelMedium,
                                fontSize = if (useFourColumns) 9.5.sp else 12.sp,
                                letterSpacing = (-0.25).sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                textAlign = TextAlign.Center,
                                overflow = TextOverflow.Ellipsis
                            )
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Text(
                                    text = "نماز گائیڈ",
                                    fontFamily = UrduNastaliqFont,
                                    fontSize = if (useFourColumns) 9.5.sp else 11.sp,
                                    lineHeight = if (useFourColumns) 18.sp else 20.sp,
                                    color = extras.gold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                if (useFourColumns) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(gap)
                    ) {
                        quranCard(Modifier.weight(1f))
                        namesCard(Modifier.weight(1f))
                        aiCard(Modifier.weight(1f))
                        namazCard(Modifier.weight(1f))
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(gap)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(gap)
                        ) {
                            quranCard(Modifier.weight(1f))
                            namesCard(Modifier.weight(1f))
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(gap)
                        ) {
                            aiCard(Modifier.weight(1f))
                            namazCard(Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Continue Listening Card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenSurahReader(lastSurah.number) }
                    .testTag("continue_listening_card"),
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
                    ReciterAvatar(reciter = lastReciter, size = 48.dp, isCircular = true)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "● CONTINUE LISTENING",
                            style = MaterialTheme.typography.labelSmall,
                            color = extras.gold,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = lastSurah.englishName,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = lastReciter.name,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        onClick = { onPlaySurah(lastSurah, lastReciter) },
                        shape = CircleShape,
                        color = extras.goldSoft,
                        border = BorderStroke(1.dp, extras.gold.copy(alpha = 0.5f)),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Box(
                            modifier = Modifier.size(44.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            val isThisPlaying = audioState.isPlaying && audioState.currentSurah?.number == lastSurah.number
                            Icon(
                                imageVector = if (isThisPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (isThisPlaying) "Pause" else "Play",
                                tint = extras.gold,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }
        }

        // Jummah / Daily Sunnah Banner Card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("sunnah_banner_card"),
                shape = RoundedCornerShape(20.dp),
                color = EmeraldDeep,
                border = BorderStroke(1.dp, EmeraldBright.copy(alpha = 0.35f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(EmeraldDeep, EmeraldMid.copy(alpha = 0.85f))
                            )
                        )
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(EmeraldBright.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Mosque,
                                contentDescription = null,
                                tint = EmeraldBright,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = bannerTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = bannerSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFBFF1DC)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = { onOpenSurahReader(featuredSurah.number) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldBright,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("sunnah_cta_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoStories,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Surah ${featuredSurah.englishName}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Popular Reciters Carousel
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Popular reciters",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "See all ›",
                        style = MaterialTheme.typography.labelLarge,
                        color = extras.gold,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onSeeAllReciters() }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                            .testTag("see_all_reciters")
                    )
                }

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(popularReciters, key = { it.id }) { reciter ->
                        Surface(
                            modifier = Modifier
                                .width(126.dp)
                                .clickable { onPlaySurah(lastSurah, reciter) },
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, extras.cardBorder)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                ReciterAvatar(
                                    reciter = reciter,
                                    size = 76.dp,
                                    isCircular = false
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = reciter.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    minLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = reciter.style,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Daily Dhikr Goal Card (Functional replacement for Daily Ad-Free card)
        item {
            val target = activeDhikr.target
            val progress = ((preferences.dhikrCountToday % target).toFloat() / target.toFloat()).coerceIn(0f, 1f)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("daily_dhikr_card"),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, extras.cardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(extras.goldSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.TouchApp,
                                    contentDescription = null,
                                    tint = extras.gold,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Daily Dhikr Goal",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${preferences.dhikrCountToday} counted today · ${activeDhikr.transliteration}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Text(
                            text = activeDhikr.arabic,
                            fontFamily = AmiriFont,
                            fontSize = 18.sp,
                            color = extras.gold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50)),
                        color = extras.gold,
                        trackColor = extras.cardBorder
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            onClick = onIncrementDhikr,
                            shape = RoundedCornerShape(12.dp),
                            color = extras.goldSoft,
                            border = BorderStroke(1.dp, extras.gold.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("quick_dhikr_plus_one")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    tint = extras.gold,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Count Dhikr (+1)",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = extras.gold
                                )
                            }
                        }
                        Surface(
                            onClick = onOpenTasbih,
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("open_full_tasbih")
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Open Tasbih",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        // Your Listening Weekly Bar Chart Card
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Your listening",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("listening_stats_card"),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, extras.cardBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            StatColumn(label = "Today", value = "$todayListening min")
                            Column(horizontalAlignment = Alignment.Start) {
                                Text(
                                    text = "Streak",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocalFireDepartment,
                                        contentDescription = null,
                                        tint = if (streakDays > 0) QuickAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "$streakDays days",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                            StatColumn(label = "This week", value = "$weekListening min")
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // 7-day bar chart
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(86.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            weeklyListening.forEach { day ->
                                val total = day.listeningMinutes + day.readingMinutes
                                val fraction = if (total == 0) 0.08f else (total.toFloat() / maxBarValue.toFloat()).coerceIn(0.18f, 1f)
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Bottom
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(26.dp)
                                            .height((58 * fraction).dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(
                                                if (total > 0) extras.emerald
                                                else extras.cardBorder.copy(alpha = 0.7f)
                                            )
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = day.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (day.isToday) extras.gold else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = if (day.isToday) FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(color = extras.cardBorder)
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(extras.emeraldDeep),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoStories,
                                        contentDescription = null,
                                        tint = extras.emerald,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Text(
                                    text = "Reading",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            StatColumn(label = "Today", value = "$todayReading min")
                            StatColumn(label = "This week", value = "$weekReading min")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    label: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconTint: Color = Color.White,
    borderColor: Color? = null
) {
    val extras = LocalSakinahColors.current
    Surface(
        onClick = onClick,
        modifier = modifier.height(92.dp),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, borderColor ?: extras.cardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconTint,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun StatColumn(label: String, value: String) {
    Column(horizontalAlignment = Alignment.Start) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
