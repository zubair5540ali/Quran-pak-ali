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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TextDecrease
import androidx.compose.material.icons.rounded.TextIncrease
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.example.data.model.HadithBook
import com.example.data.model.HadithChapter
import com.example.data.model.HadithChapterLoadState
import com.example.data.model.HadithItem
import com.example.ui.theme.AmiriFont
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldMid
import com.example.ui.theme.LocalSakinahColors
import com.example.ui.theme.UrduNastaliqFont

private val ReaderIvory = Color(0xFFFCF6E8)
private val ReaderIvoryWarm = Color(0xFFF3E6C6)
private val ReaderGold = Color(0xFFC49A2E)
private val ReaderGoldText = Color(0xFFF5D882)
private val ReaderEmerald = Color(0xFF0A4733)
private val ReaderInk = Color(0xFF1D2620)
private val ReaderInkMuted = Color(0xFF4F5D54)

@Composable
fun HadithReaderScreen(
    book: HadithBook,
    chapter: HadithChapter,
    loadState: HadithChapterLoadState,
    savedHadiths: List<HadithBookmarkEntity>,
    highlightHadithNumber: String? = null,
    onToggleHadithBookmark: (HadithItem, String) -> Unit,
    onRecordRecentHadith: (HadithItem, HadithChapter) -> Unit,
    onDownloadChapter: () -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val extras = LocalSakinahColors.current
    var searchQuery by remember { mutableStateOf("") }
    var fontScale by remember { mutableFloatStateOf(1.0f) }
    val listState = rememberLazyListState()

    val allHadiths = remember(loadState) {
        if (loadState is HadithChapterLoadState.Ready) loadState.hadiths else emptyList()
    }

    val filteredHadiths = remember(allHadiths, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) allHadiths
        else {
            val normQ = HadithLibraryRepository.normalizeArabic(q.lowercase())
            allHadiths.filter { h ->
                h.number == q ||
                    h.number.startsWith(q) ||
                    h.englishText.lowercase().contains(q.lowercase()) ||
                    h.urduText.contains(q) ||
                    HadithLibraryRepository.normalizeArabic(h.arabicText).contains(normQ)
            }
        }
    }

    LaunchedEffect(allHadiths, highlightHadithNumber) {
        if (allHadiths.isNotEmpty()) {
            val targetIdx = if (!highlightHadithNumber.isNullOrBlank()) {
                allHadiths.indexOfFirst { it.number == highlightHadithNumber.trim() }.coerceAtLeast(0)
            } else 0
            onRecordRecentHadith(allHadiths[targetIdx], chapter)
            if (targetIdx > 0) {
                listState.animateScrollToItem(targetIdx + 1)
            }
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
        // Top Header with Book Color Accent
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(book.coverColor.copy(alpha = 0.9f), MaterialTheme.colorScheme.background)
                    )
                )
                .padding(horizontal = 6.dp, vertical = 6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("hadith_reader_back")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back to chapters",
                        tint = Color.White
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = book.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ReaderGoldText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Ch. ${chapter.number}: ${chapter.title}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.88f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = { fontScale = (fontScale - 0.1f).coerceAtLeast(0.85f) },
                    modifier = Modifier.testTag("hadith_font_smaller")
                ) {
                    Icon(Icons.Rounded.TextDecrease, "Smaller text", tint = Color.White, modifier = Modifier.size(20.dp))
                }
                IconButton(
                    onClick = { fontScale = (fontScale + 0.1f).coerceAtMost(1.35f) },
                    modifier = Modifier.testTag("hadith_font_larger")
                ) {
                    Icon(Icons.Rounded.TextIncrease, "Larger text", tint = Color.White, modifier = Modifier.size(20.dp))
                }
                IconButton(
                    onClick = onDownloadChapter,
                    modifier = Modifier.testTag("hadith_download_chapter")
                ) {
                    val isCompleteOffline = loadState is HadithChapterLoadState.Ready && loadState.isComplete && loadState.isFromOfflineCache
                    Icon(
                        imageVector = if (isCompleteOffline) Icons.Rounded.OfflinePin else Icons.Rounded.CloudDownload,
                        contentDescription = if (isCompleteOffline) "Saved offline" else "Download chapter offline",
                        tint = if (isCompleteOffline) Color(0xFF9DF0C8) else ReaderGoldText
                    )
                }
            }

            // In-chapter Search Bar (Hadith #, Arabic, Urdu, English)
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 4.dp)
                    .testTag("hadith_reader_search"),
                placeholder = {
                    Text(
                        text = "Search Hadith #, Arabic, Urdu, or English...",
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, "Search Hadiths", tint = ReaderGoldText, modifier = Modifier.size(18.dp))
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ReaderGold,
                    unfocusedBorderColor = ReaderGold.copy(alpha = 0.45f),
                    focusedContainerColor = Color(0xFF0E1512),
                    unfocusedContainerColor = Color(0xFF0E1512),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )
        }

        // Content Body
        when (loadState) {
            is HadithChapterLoadState.Idle,
            is HadithChapterLoadState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(color = extras.gold)
                        Text(
                            text = "Loading verified Hadiths...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            is HadithChapterLoadState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, extras.gold.copy(alpha = 0.45f))
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = loadState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                            Surface(
                                onClick = onDownloadChapter,
                                shape = RoundedCornerShape(12.dp),
                                color = EmeraldMid
                            ) {
                                Text(
                                    text = "Retry Download",
                                    color = ReaderGoldText,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }
            }

            is HadithChapterLoadState.Ready -> {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Status Notice Banner
                    if (!loadState.sourceNotice.isNullOrBlank()) {
                        item {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = if (loadState.isComplete) EmeraldDeep else extras.goldSoft,
                                border = BorderStroke(
                                    0.9.dp,
                                    if (loadState.isComplete) ReaderGold.copy(alpha = 0.5f) else extras.gold
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = if (loadState.isComplete) Icons.Rounded.OfflinePin else Icons.Rounded.CloudDownload,
                                        contentDescription = null,
                                        tint = if (loadState.isComplete) Color(0xFF9DF0C8) else extras.gold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "${loadState.sourceNotice} (${filteredHadiths.size}/${allHadiths.size} shown)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (loadState.isComplete) Color(0xFFDDF5E9) else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (!loadState.isComplete) {
                                        Surface(
                                            onClick = onDownloadChapter,
                                            shape = RoundedCornerShape(8.dp),
                                            color = EmeraldMid
                                        ) {
                                            Text(
                                                text = "Download",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = ReaderGoldText,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (filteredHadiths.isEmpty()) {
                        item {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, extras.cardBorder)
                            ) {
                                Text(
                                    text = if (allHadiths.isEmpty()) {
                                        "Connect to the internet once to download Chapter ${chapter.number} (${chapter.title}) from the verified Hadith archive. Once loaded, it is saved locally for offline reading."
                                    } else {
                                        "No Hadiths in this chapter matched \"$searchQuery\"."
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(18.dp)
                                )
                            }
                        }
                    } else {
                        items(filteredHadiths, key = { "${it.bookId}_${it.chapterNumber}_${it.number}" }) { item ->
                            val isSaved = savedHadiths.any { it.bookmarkId == "${item.bookId}_${item.number}" }
                            val isHighlighted = !highlightHadithNumber.isNullOrBlank() && item.number == highlightHadithNumber.trim()
                            HadithReadingCard(
                                book = book,
                                chapterTitle = chapter.title,
                                item = item,
                                fontScale = fontScale,
                                isBookmarked = isSaved,
                                isHighlighted = isHighlighted,
                                onToggleBookmark = { onToggleHadithBookmark(item, book.title) },
                                onCopy = {
                                    val shareText = formatHadithForShare(book, chapter.title, item)
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                    clipboard?.setPrimaryClip(ClipData.newPlainText("${book.title} #${item.number}", shareText))
                                    Toast.makeText(context, "Hadith #${item.number} copied", Toast.LENGTH_SHORT).show()
                                },
                                onShare = {
                                    val shareText = formatHadithForShare(book, chapter.title, item)
                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_SUBJECT, "${book.title} — Hadith #${item.number}")
                                        putExtra(Intent.EXTRA_TEXT, shareText)
                                    }
                                    context.startActivity(Intent.createChooser(intent, "Share Hadith"))
                                },
                                onRead = { onRecordRecentHadith(item, chapter) }
                            )
                        }
                    }

                    item { Spacer(modifier = Modifier.height(16.dp)) }
                }
            }
        }
    }
}

@Composable
private fun HadithReadingCard(
    book: HadithBook,
    chapterTitle: String,
    item: HadithItem,
    fontScale: Float,
    isBookmarked: Boolean,
    isHighlighted: Boolean,
    onToggleBookmark: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onRead: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onRead() }
            .testTag("hadith_item_${item.number}"),
        shape = RoundedCornerShape(20.dp),
        color = ReaderIvory,
        border = BorderStroke(
            width = if (isHighlighted) 2.4.dp else 1.2.dp,
            color = if (isHighlighted) ReaderEmerald else ReaderGold.copy(alpha = 0.72f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(ReaderIvory, ReaderIvoryWarm)))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Reference & Number Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = book.coverColor
                    ) {
                        Text(
                            text = "#${item.number}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = ReaderGoldText,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                    Column {
                        Text(
                            text = book.title,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = ReaderEmerald,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = item.reference.ifBlank { chapterTitle },
                            style = MaterialTheme.typography.labelSmall,
                            color = ReaderInkMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier.testTag("hadith_bookmark_${item.number}")
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = "Bookmark Hadith",
                        tint = if (isBookmarked) ReaderGold else ReaderEmerald
                    )
                }
            }

            // Scholar Authenticity Grading Pills
            HadithGradeRow(bookId = book.id, primaryGrade = item.grade, grades = item.grades)

            HorizontalDivider(color = ReaderGold.copy(alpha = 0.35f))

            // 1. Arabic Hadith at Top (RTL)
            if (item.arabicText.isNotBlank()) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = item.arabicText,
                        fontFamily = AmiriFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = (20f * fontScale).sp,
                        lineHeight = (36f * fontScale).sp,
                        color = ReaderEmerald,
                        textAlign = TextAlign.Right,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // 2. Urdu Translation Underneath (RTL Nastaliq)
            if (item.urduText.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFEAF3EE),
                    border = BorderStroke(0.7.dp, ReaderEmerald.copy(alpha = 0.25f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Urdu Translation · اردو ترجمہ",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = ReaderEmerald
                        )
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(
                                text = item.urduText,
                                fontFamily = UrduNastaliqFont,
                                fontSize = (14f * fontScale).sp,
                                lineHeight = (32f * fontScale).sp,
                                color = ReaderInk,
                                textAlign = TextAlign.Right,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            } else if (!book.hasUrduEdition) {
                Text(
                    text = "Urdu translation is not included in the verified open-source edition of ${book.title} — showing authentic Arabic & English.",
                    style = MaterialTheme.typography.labelSmall,
                    color = ReaderInkMuted
                )
            }

            // 3. English Translation Underneath
            if (item.englishText.isNotBlank()) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "English Translation",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = ReaderGold
                    )
                    Text(
                        text = item.englishText,
                        style = MaterialTheme.typography.bodyMedium,
                        fontSize = (14f * fontScale).sp,
                        lineHeight = (22f * fontScale).sp,
                        color = ReaderInk
                    )
                }
            }

            HorizontalDivider(color = ReaderGold.copy(alpha = 0.28f))

            // Action Bar: Copy & Share
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onCopy,
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFE3F1EA),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("hadith_copy_${item.number}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Rounded.ContentCopy, "Copy Hadith", tint = ReaderEmerald, modifier = Modifier.size(14.dp))
                        Text("Copy", style = MaterialTheme.typography.labelSmall, color = ReaderEmerald, fontWeight = FontWeight.Bold)
                    }
                }
                Surface(
                    onClick = onShare,
                    shape = RoundedCornerShape(10.dp),
                    color = EmeraldDeep,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("hadith_share_${item.number}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Rounded.Share, "Share Hadith", tint = ReaderGoldText, modifier = Modifier.size(14.dp))
                        Text("Share", style = MaterialTheme.typography.labelSmall, color = ReaderGoldText, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun HadithGradeRow(
    bookId: String,
    primaryGrade: String,
    grades: List<com.example.data.model.HadithGrade>
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (grades.isNotEmpty()) {
            grades.take(4).forEach { g ->
                val (bg, fg) = gradeColors(g.grade)
                Surface(
                    shape = RoundedCornerShape(50),
                    color = bg,
                    border = BorderStroke(0.6.dp, fg.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.Verified, null, tint = fg, modifier = Modifier.size(11.dp))
                        Text(
                            text = if (g.scholar.isNotBlank()) "${g.grade} · ${g.scholar}" else g.grade,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = fg
                        )
                    }
                }
            }
        } else {
            val label = when (bookId) {
                "bukhari", "muslim" -> "Sahih (Agreed Collection)"
                else -> primaryGrade.ifBlank { "Grading not listed in edition" }
            }
            val (bg, fg) = gradeColors(label)
            Surface(
                shape = RoundedCornerShape(50),
                color = bg,
                border = BorderStroke(0.6.dp, fg.copy(alpha = 0.4f))
            ) {
                Text(
                    text = label,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = fg,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
    }
}

private fun gradeColors(grade: String): Pair<Color, Color> {
    val g = grade.lowercase()
    return when {
        g.contains("sahih") -> Color(0xFFD9F2E6) to Color(0xFF0A4733)
        g.contains("hasan") -> Color(0xFFF9EDD0) to Color(0xFF8A5E08)
        g.contains("daif") || g.contains("weak") || g.contains("munkar") || g.contains("maudu") || g.contains("fabricated") ->
            Color(0xFFFCE2E4) to Color(0xFF8C1D28)
        else -> Color(0xFFE7EAE8) to Color(0xFF425148)
    }
}

private fun formatHadithForShare(book: HadithBook, chapterTitle: String, item: HadithItem): String {
    val sb = StringBuilder()
    sb.append("${book.title} (${book.arabicTitle})\n")
    sb.append("Chapter: $chapterTitle | Hadith #${item.number}")
    if (item.reference.isNotBlank()) sb.append(" (${item.reference})")
    sb.append("\n\n")
    if (item.arabicText.isNotBlank()) sb.append("${item.arabicText}\n\n")
    if (item.urduText.isNotBlank()) sb.append("اردو:\n${item.urduText}\n\n")
    if (item.englishText.isNotBlank()) sb.append("English:\n${item.englishText}\n\n")
    val gradeSummary = if (item.grades.isNotEmpty()) {
        item.grades.joinToString(" | ") { "${it.grade} (${it.scholar})" }
    } else item.grade
    if (gradeSummary.isNotBlank()) sb.append("Grading: $gradeSummary\n")
    sb.append("— Noor-ul-Hadayah")
    return sb.toString()
}
