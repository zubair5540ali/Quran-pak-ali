package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.MushafAyahBookmarkEntity
import com.example.data.local.MushafPageBookmarkEntity
import com.example.data.local.MushafReadingHistoryEntity
import com.example.data.local.OfflineQuranBookRepository
import com.example.data.model.AppPreferences
import com.example.data.model.MushafBookData
import com.example.data.model.MushafJuz
import com.example.data.model.MushafSurah
import com.example.data.model.MushafUiState
import com.example.ui.theme.AmiriFont
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldMid
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.LocalSakinahColors
import com.example.ui.theme.UrduNastaliqFont

private enum class BookHubTab(val label: String) {
    SURAHS("Surahs"),
    JUZ("Juz"),
    BOOKMARKS("Saved"),
    HISTORY("History")
}

private val MushafPaperTop = Color(0xFFFBF4E3)
private val MushafPaperBottom = Color(0xFFF2E5C6)
private val MushafGoldBorder = Color(0xFFC59B3E)

@Composable
fun QuranBookHubScreen(
    mushafState: MushafUiState,
    preferences: AppPreferences,
    pageBookmarks: List<MushafPageBookmarkEntity>,
    ayahBookmarks: List<MushafAyahBookmarkEntity>,
    readingHistory: List<MushafReadingHistoryEntity>,
    onOpenPage: (Int) -> Unit,
    onRetryLoad: () -> Unit,
    onRemovePageBookmark: (MushafPageBookmarkEntity) -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues
) {
    BackHandler { onBack() }

    val extras = LocalSakinahColors.current
    var selectedTab by remember { mutableStateOf(BookHubTab.SURAHS) }
    var searchQuery by remember { mutableStateOf("") }
    var showJumpPageDialog by remember { mutableStateOf(false) }
    var showJumpAyahDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(top = contentPadding.calculateTopPadding())
    ) {
        // Compact Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("quran_book_hub_back")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Complete Quran Pak",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "مکمل قرآن پاک · Offline Mushaf with Urdu",
                    style = MaterialTheme.typography.labelSmall,
                    color = extras.gold
                )
            }
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = extras.goldSoft,
                border = BorderStroke(1.dp, extras.gold.copy(alpha = 0.4f))
            ) {
                Text(
                    text = "604 Pages",
                    style = MaterialTheme.typography.labelSmall,
                    color = extras.gold,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
        }

        when (mushafState) {
            is MushafUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = contentPadding.calculateBottomPadding()),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        CircularProgressIndicator(color = extras.gold)
                        Text(
                            text = "Opening Complete Quran Pak...",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Preparing all 114 Surahs & 604 Mushaf pages offline",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            is MushafUiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                            contentDescription = null,
                            tint = extras.gold,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = "Unable to Open Quran Book",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = mushafState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = onRetryLoad,
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldMid),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("Retry", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            is MushafUiState.Ready -> {
                val book = mushafState.book
                val lastPage = preferences.mushafLastPage.coerceIn(1, book.totalPages)
                val lastSurah = book.surahs.firstOrNull { it.number == preferences.mushafLastSurah }
                    ?: book.surahs.first()
                val lastJuz = book.pages[lastPage]?.firstOrNull()?.juz ?: lastSurah.startJuz
                val bookmarkedPagesSet = remember(pageBookmarks) {
                    pageBookmarks.map { it.pageNumber }.toSet()
                }
                val filteredSurahs = remember(book.surahs, searchQuery) {
                    val q = searchQuery.trim().lowercase()
                    if (q.isEmpty()) book.surahs
                    else book.surahs.filter { s ->
                        s.englishName.lowercase().contains(q) ||
                            s.translation.lowercase().contains(q) ||
                            s.arabicName.contains(searchQuery.trim()) ||
                            s.number.toString() == q
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 6.dp,
                        bottom = contentPadding.calculateBottomPadding() + 24.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Cream & Emerald-Gold Printed Quran Hero Banner
                    item {
                        MushafHubHeroCard(
                            lastPage = lastPage,
                            lastSurah = lastSurah,
                            lastJuz = lastJuz,
                            totalPages = book.totalPages,
                            onContinue = { onOpenPage(lastPage) },
                            onOpenStart = { onOpenPage(1) }
                        )
                    }

                    // Quick Jump Row (Page / Ayah)
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { showJumpPageDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("jump_to_page_button"),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, extras.gold.copy(alpha = 0.55f))
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Tag,
                                    contentDescription = null,
                                    tint = extras.gold,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Jump Page",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 1
                                )
                            }
                            OutlinedButton(
                                onClick = { showJumpAyahDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("jump_to_ayah_button"),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, extras.gold.copy(alpha = 0.55f))
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                    contentDescription = null,
                                    tint = extras.gold,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Jump Ayah",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    // Navigation Tabs: Surahs | Juz | Bookmarks | History
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, extras.cardBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                BookHubTab.entries.forEach { tab ->
                                    val active = selectedTab == tab
                                    val badgeCount = when (tab) {
                                        BookHubTab.BOOKMARKS -> pageBookmarks.size + ayahBookmarks.size
                                        else -> 0
                                    }
                                    Surface(
                                        onClick = { selectedTab = tab },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (active) EmeraldDeep else Color.Transparent,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(44.dp)
                                            .testTag("mushaf_tab_${tab.name.lowercase()}")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Text(
                                                text = if (badgeCount > 0) "${tab.label} ($badgeCount)" else tab.label,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                                color = if (active) Color(0xFFF7E5B1) else MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    when (selectedTab) {
                        BookHubTab.SURAHS -> {
                            item {
                                OutlinedTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("mushaf_surah_search"),
                                    placeholder = {
                                        Text(
                                            text = "Search Surah by name or number (1–114)",
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.Search,
                                            contentDescription = "Search",
                                            tint = extras.gold
                                        )
                                    },
                                    trailingIcon = {
                                        if (searchQuery.isNotEmpty()) {
                                            IconButton(onClick = { searchQuery = "" }) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Close,
                                                    contentDescription = "Clear search",
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(16.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                        cursorColor = extras.gold,
                                        focusedBorderColor = extras.gold,
                                        unfocusedBorderColor = extras.cardBorder,
                                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                                    )
                                )
                            }

                            if (filteredSurahs.isEmpty()) {
                                item {
                                    EmptyBookSection(
                                        icon = Icons.Rounded.Search,
                                        title = "No Surah Found",
                                        subtitle = "Try searching by Surah number (e.g. 36), English name (Ya-Sin), or Arabic script."
                                    )
                                }
                            } else {
                                items(filteredSurahs, key = { it.number }) { surah ->
                                    MushafSurahRow(
                                        surah = surah,
                                        hasBookmarkOnStartPage = bookmarkedPagesSet.contains(surah.startPage),
                                        onClick = { onOpenPage(surah.startPage) }
                                    )
                                }
                            }
                        }

                        BookHubTab.JUZ -> {
                            items(book.juzList, key = { it.number }) { juz ->
                                MushafJuzRow(
                                    juz = juz,
                                    onClick = { onOpenPage(juz.startPage) }
                                )
                            }
                        }

                        BookHubTab.BOOKMARKS -> {
                            if (pageBookmarks.isEmpty() && ayahBookmarks.isEmpty()) {
                                item {
                                    EmptyBookSection(
                                        icon = Icons.Rounded.BookmarkBorder,
                                        title = "No Bookmarks Yet",
                                        subtitle = "Tap the bookmark icon on any Mushaf page or Ayah while reading to save your spot offline."
                                    )
                                }
                            } else {
                                if (pageBookmarks.isNotEmpty()) {
                                    item {
                                        Text(
                                            text = "Bookmarked Pages",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onBackground,
                                            modifier = Modifier.padding(top = 4.dp)
                                        )
                                    }
                                    items(pageBookmarks, key = { "pg_${it.pageNumber}" }) { bm ->
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { onOpenPage(bm.pageNumber) },
                                            shape = RoundedCornerShape(16.dp),
                                            color = MaterialTheme.colorScheme.surface,
                                            border = BorderStroke(1.dp, extras.gold.copy(alpha = 0.35f))
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(42.dp)
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .background(extras.goldSoft),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Bookmark,
                                                        contentDescription = null,
                                                        tint = extras.gold
                                                    )
                                                }
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = "Page ${bm.pageNumber} · ${bm.surahName}",
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                    Text(
                                                        text = "Juz ${bm.juzNumber}",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                IconButton(onClick = { onRemovePageBookmark(bm) }) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Close,
                                                        contentDescription = "Remove page bookmark",
                                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                if (ayahBookmarks.isNotEmpty()) {
                                    item {
                                        Text(
                                            text = "Bookmarked Ayahs",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onBackground,
                                            modifier = Modifier.padding(top = 6.dp)
                                        )
                                    }
                                    items(ayahBookmarks, key = { "ay_${it.ayahKey}" }) { ay ->
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { onOpenPage(ay.pageNumber) },
                                            shape = RoundedCornerShape(16.dp),
                                            color = MaterialTheme.colorScheme.surface,
                                            border = BorderStroke(1.dp, extras.cardBorder)
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(14.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = "${ay.surahName} · Ayah ${ay.ayahNumber}",
                                                        style = MaterialTheme.typography.labelLarge,
                                                        color = extras.gold,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    Text(
                                                        text = "Page ${ay.pageNumber} ›",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                                    Text(
                                                        text = ay.arabicSnippet,
                                                        fontFamily = AmiriFont,
                                                        fontSize = 18.sp,
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.fillMaxWidth()
                                                    )
                                                }
                                                if (ay.urduSnippet.isNotBlank()) {
                                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                                        Text(
                                                            text = ay.urduSnippet,
                                                            fontFamily = UrduNastaliqFont,
                                                            fontSize = 13.sp,
                                                            lineHeight = 24.sp,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                            maxLines = 2,
                                                            overflow = TextOverflow.Ellipsis,
                                                            modifier = Modifier.fillMaxWidth()
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        BookHubTab.HISTORY -> {
                            if (readingHistory.isEmpty()) {
                                item {
                                    EmptyBookSection(
                                        icon = Icons.Rounded.History,
                                        title = "No Reading History Yet",
                                        subtitle = "Pages you read inside Complete Quran Pak are saved automatically for instant resuming."
                                    )
                                }
                            } else {
                                items(readingHistory, key = { "hist_${it.pageNumber}" }) { entry ->
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onOpenPage(entry.pageNumber) },
                                        shape = RoundedCornerShape(16.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(1.dp, extras.cardBorder)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 14.dp, vertical = 12.dp),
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
                                                    text = "${entry.pageNumber}",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = Color(0xFFBFF1DC),
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = entry.surahName,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = "Page ${entry.pageNumber} of 604 · Juz ${entry.juzNumber}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Icon(
                                                imageVector = Icons.Rounded.ChevronRight,
                                                contentDescription = null,
                                                tint = extras.gold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (showJumpPageDialog) {
                    JumpToPageDialog(
                        currentPage = lastPage,
                        totalPages = book.totalPages,
                        onDismiss = { showJumpPageDialog = false },
                        onJump = { page ->
                            showJumpPageDialog = false
                            onOpenPage(page)
                        }
                    )
                }

                if (showJumpAyahDialog) {
                    JumpToAyahDialog(
                        book = book,
                        initialSurah = lastSurah.number,
                        onDismiss = { showJumpAyahDialog = false },
                        onJump = { page ->
                            showJumpAyahDialog = false
                            onOpenPage(page)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun MushafHubHeroCard(
    lastPage: Int,
    lastSurah: MushafSurah,
    lastJuz: Int,
    totalPages: Int,
    onContinue: () -> Unit,
    onOpenStart: () -> Unit
) {
    val progress = (lastPage.toFloat() / totalPages.toFloat()).coerceIn(0f, 1f)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("mushaf_continue_card"),
        shape = RoundedCornerShape(22.dp),
        color = EmeraldDeep,
        border = BorderStroke(1.5.dp, MushafGoldBorder.copy(alpha = 0.75f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(EmeraldDeep, EmeraldMid.copy(alpha = 0.92f))
                    )
                )
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "OFFLINE PRINTED MUSHAF",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFF3D785),
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Continue Reading",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "${lastSurah.englishName} · Page $lastPage / $totalPages · Juz $lastJuz",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFD6F2E4)
                    )
                }
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = "مکمل قرآن پاک",
                        fontFamily = UrduNastaliqFont,
                        fontSize = 17.sp,
                        lineHeight = 36.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFF7E09C)
                    )
                }
            }

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50)),
                color = Color(0xFFE7C262),
                trackColor = Color.White.copy(alpha = 0.18f)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onContinue,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFD8AF4F),
                        contentColor = Color(0xFF172C21)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("mushaf_continue_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (lastPage <= 1) "Open Quran Book" else "Resume p. $lastPage",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                if (lastPage > 1) {
                    Surface(
                        onClick = onOpenStart,
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, Color(0xFFF3D785).copy(alpha = 0.45f)),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Page 1",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(0xFFF7E5B1),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MushafSurahRow(
    surah: MushafSurah,
    hasBookmarkOnStartPage: Boolean,
    onClick: () -> Unit
) {
    val extras = LocalSakinahColors.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("mushaf_surah_${surah.number}"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, extras.cardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.linearGradient(listOf(MushafPaperTop, MushafPaperBottom))
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${surah.number}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = EmeraldDeep
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = surah.englishName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (hasBookmarkOnStartPage) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Rounded.Bookmark,
                            contentDescription = "Bookmarked",
                            tint = GoldPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                Text(
                    text = "${surah.revelationType} · ${surah.ayahCount} Ayahs · p. ${surah.startPage} · Juz ${surah.startJuz}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = surah.arabicName,
                fontFamily = AmiriFont,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = extras.gold
            )
        }
    }
}

@Composable
private fun MushafJuzRow(
    juz: MushafJuz,
    onClick: () -> Unit
) {
    val extras = LocalSakinahColors.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("mushaf_juz_${juz.number}"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, extras.cardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(extras.goldSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Layers,
                    contentDescription = null,
                    tint = extras.gold,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Juz ${juz.number} (${OfflineQuranBookRepository.toArabicIndicDigits(juz.number)})",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Starts at ${juz.startSurahName} ${juz.startSurahNumber}:${juz.startAyahNumber} · Page ${juz.startPage}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = juz.arabicLabel,
                fontFamily = AmiriFont,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = extras.gold
            )
        }
    }
}

@Composable
private fun EmptyBookSection(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String
) {
    val extras = LocalSakinahColors.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 20.dp),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, extras.cardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(icon, contentDescription = null, tint = extras.gold, modifier = Modifier.size(34.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
internal fun JumpToPageDialog(
    currentPage: Int,
    totalPages: Int,
    onDismiss: () -> Unit,
    onJump: (Int) -> Unit
) {
    val extras = LocalSakinahColors.current
    var pageInput by remember { mutableStateOf(currentPage.toString()) }
    val parsed = pageInput.toIntOrNull()
    val valid = parsed != null && parsed in 1..totalPages

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                text = "Jump to Page",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Enter a Mushaf page number between 1 and $totalPages.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = pageInput,
                    onValueChange = { if (it.length <= 3 && it.all(Char::isDigit)) pageInput = it },
                    label = { Text("Page (1–$totalPages)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = pageInput.isNotEmpty() && !valid,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("jump_page_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (parsed != null && valid) onJump(parsed) },
                enabled = valid,
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldMid)
            ) {
                Text("Go to Page", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = extras.gold)
            }
        }
    )
}

@Composable
internal fun JumpToAyahDialog(
    book: MushafBookData,
    initialSurah: Int,
    onDismiss: () -> Unit,
    onJump: (Int) -> Unit
) {
    val extras = LocalSakinahColors.current
    var surahInput by remember { mutableStateOf(initialSurah.toString()) }
    var ayahInput by remember { mutableStateOf("1") }

    val surahNum = surahInput.toIntOrNull()
    val matchedSurah = book.surahs.firstOrNull { it.number == surahNum }
    val ayahNum = ayahInput.toIntOrNull()
    val validAyah = matchedSurah != null && ayahNum != null && ayahNum in 1..matchedSurah.ayahCount

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("Jump to Surah & Ayah", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = surahInput,
                    onValueChange = {
                        if (it.length <= 3 && it.all(Char::isDigit)) {
                            surahInput = it
                        }
                    },
                    label = { Text("Surah Number (1–114)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = surahInput.isNotEmpty() && matchedSurah == null,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                        cursorColor = extras.gold,
                        focusedBorderColor = extras.gold,
                        unfocusedBorderColor = extras.cardBorder
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                if (matchedSurah != null) {
                    Text(
                        text = "${matchedSurah.englishName} (${matchedSurah.arabicName}) · ${matchedSurah.ayahCount} Ayahs",
                        style = MaterialTheme.typography.labelMedium,
                        color = extras.gold
                    )
                }
                OutlinedTextField(
                    value = ayahInput,
                    onValueChange = { if (it.length <= 3 && it.all(Char::isDigit)) ayahInput = it },
                    label = {
                        Text(
                            if (matchedSurah != null) "Ayah (1–${matchedSurah.ayahCount})"
                            else "Ayah Number"
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = ayahInput.isNotEmpty() && !validAyah,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                        cursorColor = extras.gold,
                        focusedBorderColor = extras.gold,
                        unfocusedBorderColor = extras.cardBorder
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val s = matchedSurah ?: return@Button
                    val a = ayahNum ?: return@Button
                    val page = OfflineQuranBookRepository.findPageForSurahAyah(book, s.number, a)
                    onJump(page)
                },
                enabled = validAyah,
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldMid)
            ) {
                Text("Open Ayah", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = extras.gold)
            }
        }
    )
}
