package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.NamazGuideCatalog
import com.example.data.local.NamazGuideSection
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldMid
import com.example.ui.theme.LocalSakinahColors
import com.example.ui.theme.UrduNastaliqFont

@Composable
fun NamazGuideScreen(
    initialSection: NamazGuideSection = NamazGuideSection.PRAYERS,
    completedSteps: Set<Int>,
    onToggleStepCompleted: (Int) -> Unit,
    onAskIslamicAi: (String) -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues
) {
    BackHandler { onBack() }

    val extras = LocalSakinahColors.current
    var activeSection by remember { mutableStateOf(initialSection) }
    var selectedLessonIndex by remember { mutableIntStateOf(0) }
    var duaQuery by remember { mutableStateOf("") }
    var selectedDuaCategory by remember { mutableStateOf("All") }

    LaunchedEffect(initialSection) {
        activeSection = initialSection
    }

    val duaCategories = remember {
        listOf("All") + NamazGuideCatalog.masnoonDuas.map { it.category }.distinct()
    }
    val filteredDuas = remember(duaQuery, selectedDuaCategory) {
        NamazGuideCatalog.masnoonDuas.filter { dua ->
            val matchesCat = selectedDuaCategory == "All" || dua.category == selectedDuaCategory
            val q = duaQuery.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                dua.occasion.lowercase().contains(q) ||
                dua.urduOccasion.contains(q) ||
                dua.urduTranslation.contains(q) ||
                dua.category.lowercase().contains(q) ||
                dua.reference.lowercase().contains(q)
            matchesCat && matchesQuery
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(
                top = contentPadding.calculateTopPadding(),
                bottom = contentPadding.calculateBottomPadding()
            )
    ) {
        // Top App Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("namaz_guide_back")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brush.linearGradient(listOf(EmeraldDeep, EmeraldMid))),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Mosque,
                    contentDescription = null,
                    tint = BookGoldText,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Namaz Guide",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "نماز گائیڈ · Complete Prayer & Duas",
                    style = MaterialTheme.typography.labelSmall,
                    color = extras.gold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = EmeraldDeep,
                border = BorderStroke(0.8.dp, extras.gold.copy(alpha = 0.5f)),
                modifier = Modifier.padding(end = 6.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.OfflinePin,
                        contentDescription = "100% Offline",
                        tint = BookGoldText,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "Offline",
                        style = MaterialTheme.typography.labelSmall,
                        color = BookGoldText,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Scrollable Section Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            NamazGuideSection.entries.forEach { section ->
                val selected = activeSection == section
                Surface(
                    onClick = { activeSection = section },
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) EmeraldMid else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        width = if (selected) 1.3.dp else 0.9.dp,
                        color = if (selected) BookAntiqueGold else extras.gold.copy(alpha = 0.35f)
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("namaz_tab_${section.name.lowercase()}")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = section.label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) BookGoldText else MaterialTheme.colorScheme.onSurface
                        )
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(
                                text = section.urduLabel,
                                fontFamily = UrduNastaliqFont,
                                fontSize = 10.sp,
                                lineHeight = 16.sp,
                                color = if (selected) Color(0xFFD9EFE3) else extras.gold
                            )
                        }
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Illustrated Book Hero Banner
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(148.dp)
                        .testTag("namaz_guide_hero"),
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.2.dp, BookAntiqueGold.copy(alpha = 0.65f))
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(id = R.drawable.namaz_guide_hero_1797659169142),
                            contentDescription = "Emerald mosque prayer arch banner",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color(0x33072A1E),
                                            Color(0xCC06261B)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Complete Namaz & Duas Book",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = BookGoldText
                            )
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Text(
                                    text = "پانچوں نمازیں، وضو، غسل، وتر، دعائے قنوت اور 18 مسنون دعائیں",
                                    fontFamily = UrduNastaliqFont,
                                    fontSize = 12.5.sp,
                                    lineHeight = 26.sp,
                                    color = Color(0xFFE7F5EE)
                                )
                            }
                        }
                    }
                }
            }

            when (activeSection) {
                NamazGuideSection.PRAYERS -> {
                    items(NamazGuideCatalog.dailyPrayers, key = { it.id }) { prayer ->
                        PrayerGuideCard(
                            prayer = prayer,
                            onAskAi = onAskIslamicAi
                        )
                    }
                    item {
                        MasnoonDuaCard(
                            dua = NamazGuideCatalog.duaEQunoot,
                            onAskAi = onAskIslamicAi,
                            isHighlighted = true
                        )
                    }
                    item {
                        PrayerCategoriesCard(
                            categories = NamazGuideCatalog.prayerCategories,
                            onAskAi = onAskIslamicAi
                        )
                    }
                }

                NamazGuideSection.LEARN -> {
                    item {
                        NamazLessonSection(
                            lessons = NamazGuideCatalog.namazLessons,
                            selectedLessonIndex = selectedLessonIndex,
                            completedSteps = completedSteps,
                            onSelectLesson = { selectedLessonIndex = it },
                            onToggleComplete = onToggleStepCompleted,
                            onAskAi = onAskIslamicAi
                        )
                    }
                    item {
                        Text(
                            text = "Essential Recitations Inside Salah",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = extras.gold,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                    items(NamazGuideCatalog.essentialPrayerRecitations, key = { it.id }) { rec ->
                        MasnoonDuaCard(
                            dua = rec,
                            onAskAi = onAskIslamicAi
                        )
                    }
                }

                NamazGuideSection.WUDU -> {
                    item {
                        WuduAndGhuslSection(
                            steps = NamazGuideCatalog.wuduSteps,
                            wuduInvalidators = NamazGuideCatalog.wuduInvalidators,
                            ghuslFardList = NamazGuideCatalog.ghuslFardList,
                            onAskAi = onAskIslamicAi
                        )
                    }
                }

                NamazGuideSection.DUAS -> {
                    item {
                        DuasFilterHeader(
                            query = duaQuery,
                            selectedCategory = selectedDuaCategory,
                            categories = duaCategories,
                            onQueryChange = { duaQuery = it },
                            onSelectCategory = { selectedDuaCategory = it }
                        )
                    }
                    if (filteredDuas.isEmpty()) {
                        item {
                            IvoryBookCard {
                                Text(
                                    text = "No Masnoon Duas matched \"$duaQuery\". Try clearing the search filter.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = BookInkMuted
                                )
                            }
                        }
                    } else {
                        items(filteredDuas, key = { it.id }) { dua ->
                            MasnoonDuaCard(
                                dua = dua,
                                onAskAi = onAskIslamicAi
                            )
                        }
                    }
                }

                NamazGuideSection.RULES -> {
                    items(NamazGuideCatalog.namazRuleGroups, key = { it.category }) { group ->
                        NamazRuleGroupCard(
                            group = group,
                            onAskAi = onAskIslamicAi
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
