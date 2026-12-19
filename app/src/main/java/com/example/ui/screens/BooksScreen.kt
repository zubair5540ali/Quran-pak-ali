package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.HadithBookmarkEntity
import com.example.data.local.HadithLibraryRepository
import com.example.data.local.HadithSearchHit
import com.example.data.local.IslamicLibraryCatalog
import com.example.data.model.HadithBook
import com.example.data.model.HadithChapter
import com.example.data.model.RecentHadithEntry
import com.example.ui.components.HadithBookCover
import com.example.ui.theme.AmiriFont
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.LocalSakinahColors
import com.example.ui.theme.UrduNastaliqFont

private enum class HadithCollectionFilter(val label: String) {
    ALL("All (9)"),
    SAHIH("Sahih"),
    SUNAN("Sunan"),
    JAMI("Jami'"),
    MUWATTA("Muwatta"),
    ARBAIN("Arba'in"),
    OFFLINE("Offline Ready")
}

@Composable
fun BooksScreen(
    booksIndex: Map<String, List<HadithChapter>>,
    downloadedChapters: Map<String, Set<Int>>,
    recentHadiths: List<RecentHadithEntry>,
    searchResults: List<HadithSearchHit>,
    savedHadiths: List<HadithBookmarkEntity>,
    onSearchQueryChanged: (query: String, bookIdFilter: String?) -> Unit,
    onOpenHadithDirect: (bookId: String, chapterNumber: Int, highlightNumber: String?) -> Unit,
    onRemoveHadithBookmark: (HadithBookmarkEntity) -> Unit,
    onOpenBook: (HadithBook) -> Unit,
    contentPadding: PaddingValues
) {
    val context = LocalContext.current
    val extras = LocalSakinahColors.current
    var hadithQuery by remember { mutableStateOf("") }
    var selectedBookFilter by remember { mutableStateOf<HadithBook?>(null) }
    var dropdownExpanded by remember { mutableStateOf(false) }
    var showBookmarksDialog by remember { mutableStateOf(false) }
    var activeFilter by remember { mutableStateOf(HadithCollectionFilter.ALL) }

    LaunchedEffect(hadithQuery, selectedBookFilter) {
        onSearchQueryChanged(hadithQuery, selectedBookFilter?.id)
    }

    val filteredBooks = remember(activeFilter, downloadedChapters, booksIndex) {
        IslamicLibraryCatalog.hadithBooks.filter { book ->
            val savedCount = downloadedChapters[book.id]?.size ?: 0
            when (activeFilter) {
                HadithCollectionFilter.ALL -> true
                HadithCollectionFilter.SAHIH -> book.id == "bukhari" || book.id == "muslim"
                HadithCollectionFilter.SUNAN -> book.id == "abudawood" || book.id == "nasai" || book.id == "ibnmajah"
                HadithCollectionFilter.JAMI -> book.id == "tirmidhi"
                HadithCollectionFilter.MUWATTA -> book.id == "muwatta"
                HadithCollectionFilter.ARBAIN -> book.id == "nawawi" || book.id == "dehlawi"
                HadithCollectionFilter.OFFLINE -> book.isCompleteOfflineBundle || savedCount > 0
            }
        }
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = contentPadding.calculateTopPadding() + 10.dp,
            bottom = contentPadding.calculateBottomPadding() + 20.dp
        ),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header: English + Arabic + Urdu titles & Bookmarks pill
        item(span = { GridItemSpan(2) }) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Hadith Library",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "كُتُبُ الحَدِيثِ النَّبَوِيّ",
                            fontFamily = AmiriFont,
                            fontSize = 19.sp,
                            color = extras.gold,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = EmeraldDeep,
                            border = BorderStroke(0.8.dp, extras.gold.copy(alpha = 0.4f))
                        ) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Text(
                                    text = "کتبِ حدیث",
                                    fontFamily = UrduNastaliqFont,
                                    fontSize = 11.sp,
                                    lineHeight = 20.sp,
                                    color = Color(0xFFF5D882),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, extras.cardBorder)
                ) {
                    Box {
                        IconButton(
                            onClick = { showBookmarksDialog = true },
                            modifier = Modifier.testTag("hadith_bookmarks_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bookmark,
                                contentDescription = "Saved Hadiths (${savedHadiths.size})",
                                tint = extras.gold
                            )
                        }
                        if (savedHadiths.isNotEmpty()) {
                            Surface(
                                shape = CircleShape,
                                color = extras.emerald,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 4.dp, end = 4.dp)
                            ) {
                                Text(
                                    text = savedHadiths.size.coerceAtMost(99).toString(),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Quick Search & Hadith # Lookup Bar
        item(span = { GridItemSpan(2) }) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, extras.gold.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 12.dp, end = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search Hadiths",
                        tint = extras.gold,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (hadithQuery.isEmpty()) {
                            Text(
                                text = "Hadith #, Arabic, Urdu...",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = hadithQuery,
                            onValueChange = { hadithQuery = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            cursorBrush = SolidColor(extras.gold),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("hadith_search_input")
                        )
                    }
                    if (hadithQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { hadithQuery = "" },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear search",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Box {
                        Surface(
                            onClick = { dropdownExpanded = true },
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Text(
                                text = (selectedBookFilter?.title?.substringAfter(" ")?.take(9) ?: "All") + " ▾",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                            )
                        }
                        DropdownMenu(
                            expanded = dropdownExpanded,
                            onDismissRequest = { dropdownExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("All Collections") },
                                onClick = {
                                    selectedBookFilter = null
                                    dropdownExpanded = false
                                }
                            )
                            IslamicLibraryCatalog.hadithBooks.forEach { book ->
                                DropdownMenuItem(
                                    text = { Text(book.title) },
                                    onClick = {
                                        selectedBookFilter = book
                                        dropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(6.dp))
                    Button(
                        onClick = {
                            val digits = hadithQuery.trim().filter { it.isDigit() }
                            val targetBook = selectedBookFilter ?: IslamicLibraryCatalog.hadithBooks.first()
                            if (digits.isNotEmpty()) {
                                val chapters = booksIndex[targetBook.id].orEmpty()
                                val match = HadithLibraryRepository.findChapterForHadithNumber(chapters, digits)
                                if (match != null) {
                                    onOpenHadithDirect(targetBook.id, match.number, digits)
                                } else {
                                    Toast.makeText(
                                        context,
                                        "Hadith #$digits not in ${targetBook.title} index — opening collection",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    onOpenBook(targetBook)
                                }
                            } else if (searchResults.isNotEmpty()) {
                                val first = searchResults.first()
                                onOpenHadithDirect(first.book.id, first.chapterNumber, first.hadith.number)
                            } else {
                                onOpenBook(targetBook)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = extras.gold,
                            contentColor = Color(0xFF121A15)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 13.dp, vertical = 0.dp),
                        modifier = Modifier
                            .height(38.dp)
                            .testTag("hadith_go_button")
                    ) {
                        Text("Go", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Inline Live Search Hits (when typing)
        if (hadithQuery.isNotBlank()) {
            val digitsOnly = hadithQuery.trim().filter { it.isDigit() }
            if (digitsOnly.isNotEmpty() && digitsOnly == hadithQuery.trim()) {
                val targetBook = selectedBookFilter ?: IslamicLibraryCatalog.hadithBooks.first()
                val matchChapter = HadithLibraryRepository.findChapterForHadithNumber(
                    booksIndex[targetBook.id].orEmpty(),
                    digitsOnly
                )
                if (matchChapter != null) {
                    item(span = { GridItemSpan(2) }) {
                        Surface(
                            onClick = { onOpenHadithDirect(targetBook.id, matchChapter.number, digitsOnly) },
                            shape = RoundedCornerShape(14.dp),
                            color = EmeraldDeep,
                            border = BorderStroke(1.dp, extras.gold.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("hadith_direct_jump_card")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = targetBook.coverColor
                                ) {
                                    Text(
                                        text = "#$digitsOnly",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFF5D882),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Jump to ${targetBook.title} #$digitsOnly",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color(0xFFF5D882)
                                    )
                                    Text(
                                        text = "Ch. ${matchChapter.number}: ${matchChapter.title}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.85f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Icon(Icons.Rounded.ChevronRight, null, tint = Color(0xFFF5D882))
                            }
                        }
                    }
                }
            }

            if (searchResults.isNotEmpty()) {
                item(span = { GridItemSpan(2) }) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Offline Search Matches (${searchResults.size})",
                            style = MaterialTheme.typography.labelLarge,
                            color = extras.gold
                        )
                        searchResults.take(8).forEach { hit ->
                            Surface(
                                onClick = {
                                    onOpenHadithDirect(hit.book.id, hit.chapterNumber, hit.hadith.number)
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, extras.cardBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${hit.book.title} · #${hit.hadith.number}",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = extras.gold
                                        )
                                        Text(
                                            text = hit.hadith.grade,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = extras.emerald
                                        )
                                    }
                                    if (hit.hadith.arabicText.isNotBlank()) {
                                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                            Text(
                                                text = hit.hadith.arabicText,
                                                fontFamily = AmiriFont,
                                                fontSize = 15.sp,
                                                lineHeight = 25.sp,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }
                                    Text(
                                        text = hit.hadith.englishText.ifBlank { hit.hadith.urduText },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            } else if (digitsOnly.isEmpty()) {
                item(span = { GridItemSpan(2) }) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, extras.cardBorder)
                    ) {
                        Text(
                            text = "No offline matches for \"$hadithQuery\". Search scans bundled & downloaded chapters — open any collection below to download more chapters offline.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }

        // Collection Filter Chips
        item(span = { GridItemSpan(2) }) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HadithCollectionFilter.entries.forEach { filter ->
                    val selected = activeFilter == filter
                    FilterChip(
                        selected = selected,
                        onClick = { activeFilter = filter },
                        label = {
                            Text(
                                text = filter.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldDeep,
                            selectedLabelColor = Color(0xFFF5D882),
                            containerColor = MaterialTheme.colorScheme.surface,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = extras.cardBorder,
                            selectedBorderColor = extras.gold.copy(alpha = 0.65f)
                        ),
                        modifier = Modifier.testTag("hadith_filter_${filter.name.lowercase()}")
                    )
                }
            }
        }

        // Recently Read Horizontal Strip
        if (recentHadiths.isNotEmpty() && hadithQuery.isBlank()) {
            item(span = { GridItemSpan(2) }) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = null,
                            tint = extras.gold,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Recently Read",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(recentHadiths.take(10), key = { it.bookmarkId }) { recent ->
                            val book = HadithLibraryRepository.bookById(recent.bookId)
                            Surface(
                                onClick = {
                                    onOpenHadithDirect(recent.bookId, recent.chapterNumber, recent.number)
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, book.coverColor.copy(alpha = 0.6f)),
                                modifier = Modifier
                                    .width(210.dp)
                                    .testTag("recent_hadith_${recent.bookmarkId}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = recent.bookTitle,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = extras.gold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = "#${recent.number}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = extras.emerald
                                        )
                                    }
                                    if (recent.arabicPreview.isNotBlank()) {
                                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                            Text(
                                                text = recent.arabicPreview,
                                                fontFamily = AmiriFont,
                                                fontSize = 13.sp,
                                                lineHeight = 20.sp,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }
                                    Text(
                                        text = recent.englishPreview.ifBlank { recent.urduPreview },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2-Column Grid of All 9 Hardcover Books
        items(filteredBooks, key = { it.id }) { book ->
            val realChaptersCount = booksIndex[book.id]?.size ?: book.chaptersCount
            val savedCount = downloadedChapters[book.id]?.size ?: 0
            val isFullyOffline = book.isCompleteOfflineBundle || (realChaptersCount > 0 && savedCount >= realChaptersCount)
            val statusLabel = when {
                book.isCompleteOfflineBundle -> "Complete Offline"
                isFullyOffline -> "All $realChaptersCount ch. saved"
                savedCount > 0 -> "$savedCount/$realChaptersCount ch. saved"
                else -> "Ch. 1 offline"
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenBook(book) }
                    .testTag("book_card_${book.id}")
            ) {
                HadithBookCover(
                    book = book,
                    showDownloadBadge = true,
                    isOfflineReady = isFullyOffline || savedCount > 0,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = book.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (book.urduTitle.isNotBlank()) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = book.urduTitle,
                            fontFamily = UrduNastaliqFont,
                            fontSize = 12.sp,
                            lineHeight = 20.sp,
                            color = extras.gold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Right
                        )
                    }
                }
                Text(
                    text = "$realChaptersCount chapters · ${book.hadithCount} hadith",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isFullyOffline || savedCount > 0) EmeraldDeep else extras.goldSoft,
                    border = BorderStroke(
                        0.7.dp,
                        if (isFullyOffline || savedCount > 0) extras.emerald.copy(alpha = 0.6f) else extras.gold.copy(alpha = 0.45f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.OfflinePin,
                            contentDescription = null,
                            tint = if (isFullyOffline || savedCount > 0) Color(0xFF9DF0C8) else extras.gold,
                            modifier = Modifier.size(11.dp)
                        )
                        Text(
                            text = statusLabel,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isFullyOffline || savedCount > 0) Color(0xFFDDF5E9) else extras.gold,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }

    // Enhanced Saved Hadiths Dialog (Copy, Share, Open, Remove)
    if (showBookmarksDialog) {
        AlertDialog(
            onDismissRequest = { showBookmarksDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = "Saved Hadiths (${savedHadiths.size})",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                if (savedHadiths.isEmpty()) {
                    Text(
                        text = "No bookmarked Hadiths yet. Open any book and tap the bookmark icon on a Hadith to save it for later reflection.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 380.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(savedHadiths, key = { it.bookmarkId }) { saved ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(0.8.dp, extras.cardBorder)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = saved.title,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = extras.gold,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (saved.arabicText.isNotBlank()) {
                                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                            Text(
                                                text = saved.arabicText,
                                                fontFamily = AmiriFont,
                                                fontSize = 15.sp,
                                                lineHeight = 24.sp,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }
                                    Text(
                                        text = saved.englishPreview,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        TextButton(
                                            onClick = {
                                                val chapters = booksIndex[saved.bookId].orEmpty()
                                                val ch = HadithLibraryRepository.findChapterForHadithNumber(
                                                    chapters,
                                                    saved.number
                                                )?.number ?: 1
                                                showBookmarksDialog = false
                                                onOpenHadithDirect(saved.bookId, ch, saved.number)
                                            }
                                        ) {
                                            Text("Open", color = extras.gold, fontWeight = FontWeight.Bold)
                                        }
                                        IconButton(
                                            onClick = {
                                                val text = "${saved.title}\n\n${saved.arabicText}\n\n${saved.englishPreview}\n— Noor-ul-Hadayah"
                                                val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                                cb?.setPrimaryClip(ClipData.newPlainText(saved.title, text))
                                                Toast.makeText(context, "Copied", Toast.LENGTH_SHORT).show()
                                            }
                                        ) {
                                            Icon(Icons.Rounded.ContentCopy, "Copy Hadith", tint = extras.emerald, modifier = Modifier.size(18.dp))
                                        }
                                        IconButton(
                                            onClick = {
                                                val text = "${saved.title}\n\n${saved.arabicText}\n\n${saved.englishPreview}\n— Noor-ul-Hadayah"
                                                val intent = Intent(Intent.ACTION_SEND).apply {
                                                    type = "text/plain"
                                                    putExtra(Intent.EXTRA_SUBJECT, saved.title)
                                                    putExtra(Intent.EXTRA_TEXT, text)
                                                }
                                                context.startActivity(Intent.createChooser(intent, "Share Hadith"))
                                            }
                                        ) {
                                            Icon(Icons.Rounded.Share, "Share Hadith", tint = extras.gold, modifier = Modifier.size(18.dp))
                                        }
                                        IconButton(
                                            onClick = { onRemoveHadithBookmark(saved) }
                                        ) {
                                            Icon(Icons.Rounded.DeleteOutline, "Remove bookmark", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showBookmarksDialog = false }) {
                    Text("Close", color = extras.gold)
                }
            }
        )
    }
}
