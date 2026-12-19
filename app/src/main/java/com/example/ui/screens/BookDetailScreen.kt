package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.HadithBookmarkEntity
import com.example.data.local.HadithLibraryRepository
import com.example.data.model.HadithBook
import com.example.data.model.HadithChapter
import com.example.ui.components.HadithBookCover
import com.example.ui.components.SakinahSearchBar
import com.example.ui.theme.AmiriFont
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.LocalSakinahColors
import com.example.ui.theme.UrduNastaliqFont

@Composable
fun BookDetailScreen(
    book: HadithBook,
    chapters: List<HadithChapter>,
    downloadedChapterNumbers: Set<Int>,
    savedHadiths: List<HadithBookmarkEntity>,
    onOpenChapter: (HadithChapter, String?) -> Unit,
    onRemoveHadithBookmark: (HadithBookmarkEntity) -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val extras = LocalSakinahColors.current

    val effectiveChapters = if (chapters.isNotEmpty()) chapters else book.chapters
    val bookSavedHadiths = remember(savedHadiths, book.id) {
        savedHadiths.filter { it.bookId == book.id }
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var lookupNumber by remember { mutableStateOf("") }

    val filteredChapters = remember(searchQuery, effectiveChapters) {
        val q = searchQuery.trim()
        if (q.isEmpty()) effectiveChapters
        else {
            val ql = q.lowercase()
            effectiveChapters.filter {
                it.title.lowercase().contains(ql) ||
                    it.arabicTitle.contains(q) ||
                    it.number.toString() == q ||
                    it.rangeLabel.lowercase().contains(ql)
            }
        }
    }

    val numericMatchChapter = remember(searchQuery, effectiveChapters) {
        val digits = searchQuery.trim().filter { it.isDigit() }
        if (digits.isNotEmpty() && digits == searchQuery.trim()) {
            HadithLibraryRepository.findChapterForHadithNumber(effectiveChapters, digits)
        } else null
    }

    val lookupMatchChapter = remember(lookupNumber, effectiveChapters) {
        HadithLibraryRepository.findChapterForHadithNumber(effectiveChapters, lookupNumber)
    }

    val isFullyOffline = book.isCompleteOfflineBundle ||
        (effectiveChapters.isNotEmpty() && downloadedChapterNumbers.size >= effectiveChapters.size)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = contentPadding.calculateBottomPadding() + 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Colored Hardcover Header Gradient
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                book.coverColor,
                                book.coverColor.copy(alpha = 0.55f),
                                MaterialTheme.colorScheme.background
                            )
                        )
                    )
                    .padding(
                        top = contentPadding.calculateTopPadding() + 6.dp,
                        start = 16.dp,
                        end = 16.dp,
                        bottom = 12.dp
                    )
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("book_detail_back")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HadithBookCover(
                        book = book,
                        showDownloadBadge = true,
                        isOfflineReady = isFullyOffline || downloadedChapterNumbers.isNotEmpty(),
                        modifier = Modifier.width(92.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = book.badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = book.accentGold,
                            letterSpacing = 1.4.sp
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = book.title,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = book.arabicTitle,
                            fontFamily = AmiriFont,
                            fontSize = 21.sp,
                            color = book.accentGold
                        )
                        if (book.urduTitle.isNotBlank()) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Text(
                                    text = book.urduTitle,
                                    fontFamily = UrduNastaliqFont,
                                    fontSize = 14.sp,
                                    lineHeight = 24.sp,
                                    color = Color(0xFFFAF1DA)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = book.author,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        Text(
                            text = "${effectiveChapters.size} chapters · ${book.hadithCount} hadith",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = EmeraldDeep.copy(alpha = 0.9f),
                            border = BorderStroke(0.7.dp, book.accentGold.copy(alpha = 0.55f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.OfflinePin,
                                    contentDescription = null,
                                    tint = Color(0xFF9DF0C8),
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = when {
                                        book.isCompleteOfflineBundle -> "Complete Offline Bundle"
                                        isFullyOffline -> "All Chapters Saved Offline"
                                        downloadedChapterNumbers.isNotEmpty() ->
                                            "${downloadedChapterNumbers.size}/${effectiveChapters.size} saved offline"
                                        else -> "Ch. 1 starter offline"
                                    },
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFFDDF5E9)
                                )
                            }
                        }
                    }
                }
                if (!book.hasUrduEdition) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Note: Verified open-source edition of ${book.title} contains authentic Arabic & English text (no Urdu edition published in source archive).",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.78f)
                    )
                }
            }
        }

        // Tabs: Chapters | Hadith # Lookup | Saved
        item {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = extras.gold,
                indicator = { tabPositions ->
                    SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = extras.gold
                    )
                }
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = {
                        Text(
                            text = "Chapters (${effectiveChapters.size})",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.labelMedium
                        )
                    },
                    modifier = Modifier.testTag("book_tab_chapters")
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = {
                        Text(
                            text = "Hadith #",
                            maxLines = 1,
                            style = MaterialTheme.typography.labelMedium
                        )
                    },
                    modifier = Modifier.testTag("book_tab_lookup")
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = {
                        Text(
                            text = "Saved (${bookSavedHadiths.size})",
                            maxLines = 1,
                            style = MaterialTheme.typography.labelMedium
                        )
                    },
                    modifier = Modifier.testTag("book_tab_saved")
                )
            }
        }

        when (selectedTab) {
            0 -> {
                // Chapter Search
                item {
                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                        SakinahSearchBar(
                            query = searchQuery,
                            onQueryChange = { searchQuery = it },
                            placeholder = "Search chapters or Hadith #..."
                        )
                    }
                }

                // Direct Jump card when numeric Hadith # entered
                if (numericMatchChapter != null) {
                    val digits = searchQuery.trim().filter { it.isDigit() }
                    item {
                        Surface(
                            onClick = { onOpenChapter(numericMatchChapter, digits) },
                            shape = RoundedCornerShape(14.dp),
                            color = EmeraldDeep,
                            border = BorderStroke(1.dp, extras.gold.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .testTag("chapter_jump_hadith_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "#$digits",
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFF5D882)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Jump to Hadith #$digits",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color(0xFFF5D882)
                                    )
                                    Text(
                                        text = "Ch. ${numericMatchChapter.number}: ${numericMatchChapter.title}",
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

                // Chapter Cards
                items(filteredChapters, key = { it.number }) { chapter ->
                    val isOffline = book.isCompleteOfflineBundle || chapter.number in downloadedChapterNumbers
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clickable { onOpenChapter(chapter, null) }
                            .testTag("chapter_row_${chapter.number}"),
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
                                    .background(book.coverColor.copy(alpha = 0.35f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${chapter.number}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = book.accentGold,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = chapter.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${chapter.rangeLabel} · ${chapter.hadithCount} hadith",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = if (isOffline) Icons.Rounded.OfflinePin else Icons.Rounded.CloudDownload,
                                contentDescription = if (isOffline) "Saved offline" else "Download on open",
                                tint = if (isOffline) extras.emerald else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                modifier = Modifier.size(18.dp)
                            )
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = "Open chapter",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            1 -> {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Jump to a Verified Hadith Number",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Enter any Hadith number from ${book.title} (e.g., 1, 5, 42) to open its exact verified chapter and highlight that narration.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedTextField(
                            value = lookupNumber,
                            onValueChange = { lookupNumber = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Hadith Number") },
                            leadingIcon = { Icon(Icons.Rounded.Search, null, tint = extras.gold) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = extras.gold,
                                unfocusedBorderColor = extras.cardBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("book_lookup_input")
                        )

                        val matched = lookupMatchChapter
                        if (lookupNumber.isNotBlank()) {
                            if (matched != null) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = EmeraldDeep,
                                    border = BorderStroke(1.dp, extras.gold.copy(alpha = 0.55f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = "Found in Chapter ${matched.number}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color(0xFFF5D882)
                                        )
                                        Text(
                                            text = matched.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Color.White
                                        )
                                        Text(
                                            text = "${matched.rangeLabel} · ${matched.hadithCount} hadith",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.8f)
                                        )
                                        Button(
                                            onClick = { onOpenChapter(matched, lookupNumber) },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = extras.gold,
                                                contentColor = Color(0xFF141D18)
                                            ),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.testTag("book_lookup_open_button")
                                        ) {
                                            Text("Open Hadith #$lookupNumber", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            } else {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, extras.cardBorder)
                                ) {
                                    Text(
                                        text = "Hadith #$lookupNumber is outside the verified chapter ranges indexed for ${book.title}.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                if (bookSavedHadiths.isEmpty()) {
                    item {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, extras.cardBorder)
                        ) {
                            Text(
                                text = "No bookmarked Hadiths in ${book.title} yet. Open any chapter and tap the bookmark icon on a narration to save it here.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(18.dp)
                            )
                        }
                    }
                } else {
                    items(bookSavedHadiths, key = { it.bookmarkId }) { saved ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, extras.cardBorder)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = saved.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = extras.gold,
                                    fontWeight = FontWeight.Bold
                                )
                                if (saved.arabicText.isNotBlank()) {
                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                        Text(
                                            text = saved.arabicText,
                                            fontFamily = AmiriFont,
                                            fontSize = 17.sp,
                                            lineHeight = 28.sp,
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
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TextButton(
                                        onClick = {
                                            val ch = HadithLibraryRepository.findChapterForHadithNumber(
                                                effectiveChapters,
                                                saved.number
                                            ) ?: effectiveChapters.firstOrNull()
                                            if (ch != null) onOpenChapter(ch, saved.number)
                                        }
                                    ) {
                                        Text("Read", color = extras.gold, fontWeight = FontWeight.Bold)
                                    }
                                    IconButton(
                                        onClick = {
                                            val text = "${saved.title}\n\n${saved.arabicText}\n\n${saved.englishPreview}\n— Noor-ul-Hadayah"
                                            val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                            cb?.setPrimaryClip(ClipData.newPlainText(saved.title, text))
                                            Toast.makeText(context, "Copied", Toast.LENGTH_SHORT).show()
                                        }
                                    ) {
                                        Icon(Icons.Rounded.ContentCopy, "Copy", tint = extras.emerald, modifier = Modifier.size(18.dp))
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
                                        Icon(Icons.Rounded.Share, "Share", tint = extras.gold, modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(onClick = { onRemoveHadithBookmark(saved) }) {
                                        Icon(Icons.Rounded.DeleteOutline, "Remove", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
