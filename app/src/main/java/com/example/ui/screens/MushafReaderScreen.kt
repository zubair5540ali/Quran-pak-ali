package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.NavigateBefore
import androidx.compose.material.icons.automirrored.rounded.NavigateNext
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material.icons.rounded.TextDecrease
import androidx.compose.material.icons.rounded.TextIncrease
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.MushafAyahBookmarkEntity
import com.example.data.local.MushafPageBookmarkEntity
import com.example.data.local.OfflineQuranBookRepository
import com.example.data.model.AppPreferences
import com.example.data.model.MushafAyah
import com.example.data.model.MushafBookData
import com.example.data.model.MushafSurah
import com.example.data.model.MushafUiState
import com.example.ui.theme.AmiriFont
import com.example.ui.theme.UrduNastaliqFont
import kotlinx.coroutines.launch
import kotlin.math.abs

// Authentic Cream Mushaf Printed Paper & Antique Gold Palette
private val ReaderTableBg = Color(0xFF14271E)
private val MushafPaperLight = Color(0xFFFCF6E8)
private val MushafPaperWarm = Color(0xFFF3E7C9)
private val MushafPaperEdge = Color(0xFFE7D6AD)
private val MushafGoldDeep = Color(0xFF9F7320)
private val MushafGoldMain = Color(0xFFC6993A)
private val MushafGoldSoft = Color(0xFFE7C875)
private val MushafEmerald = Color(0xFF0E442F)
private val MushafEmeraldSoft = Color(0xFF185B40)
private val MushafInk = Color(0xFF1E221D)
private val MushafUrduInk = Color(0xFF2D4336)
private val MushafMutedInk = Color(0xFF6B604A)

@Composable
fun MushafReaderScreen(
    initialPage: Int,
    mushafState: MushafUiState,
    preferences: AppPreferences,
    pageBookmarks: List<MushafPageBookmarkEntity>,
    ayahBookmarks: List<MushafAyahBookmarkEntity>,
    onPageChanged: (Int) -> Unit,
    onTogglePageBookmark: (pageNumber: Int, surahName: String, juzNumber: Int) -> Unit,
    onToggleAyahBookmark: (ayah: MushafAyah, surahName: String) -> Unit,
    onSetShowUrdu: (Boolean) -> Unit,
    onSetFontScale: (Float) -> Unit,
    onRetryLoad: () -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues
) {
    BackHandler { onBack() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ReaderTableBg)
            .padding(
                top = contentPadding.calculateTopPadding(),
                bottom = contentPadding.calculateBottomPadding()
            )
    ) {
        when (mushafState) {
            is MushafUiState.Loading -> {
                MushafSimpleTopBar(title = "Complete Quran Pak", onBack = onBack)
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        CircularProgressIndicator(color = MushafGoldSoft)
                        Text(
                            text = "Opening Holy Quran...",
                            style = MaterialTheme.typography.titleMedium,
                            color = MushafPaperLight
                        )
                        Text(
                            text = "Loading all 604 offline pages with Urdu translation",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFC4D8CC)
                        )
                    }
                }
            }

            is MushafUiState.Error -> {
                MushafSimpleTopBar(title = "Complete Quran Pak", onBack = onBack)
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
                        Text(
                            text = "Could not load offline Quran",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MushafPaperLight
                        )
                        Text(
                            text = mushafState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFC4D8CC),
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = onRetryLoad,
                            colors = ButtonDefaults.buttonColors(containerColor = MushafGoldMain)
                        ) {
                            Text("Retry", color = Color(0xFF1A261E), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            is MushafUiState.Ready -> {
                MushafBookContent(
                    initialPage = initialPage,
                    book = mushafState.book,
                    showUrdu = preferences.mushafShowUrdu,
                    fontScale = preferences.mushafFontScale,
                    pageBookmarks = pageBookmarks,
                    ayahBookmarks = ayahBookmarks,
                    onPageChanged = onPageChanged,
                    onTogglePageBookmark = onTogglePageBookmark,
                    onToggleAyahBookmark = onToggleAyahBookmark,
                    onSetShowUrdu = onSetShowUrdu,
                    onSetFontScale = onSetFontScale,
                    onBack = onBack
                )
            }
        }
    }
}

@Composable
private fun MushafSimpleTopBar(title: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back",
                tint = MushafPaperLight
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MushafPaperLight
        )
    }
}

@Composable
private fun ColumnScope.MushafBookContent(
    initialPage: Int,
    book: MushafBookData,
    showUrdu: Boolean,
    fontScale: Float,
    pageBookmarks: List<MushafPageBookmarkEntity>,
    ayahBookmarks: List<MushafAyahBookmarkEntity>,
    onPageChanged: (Int) -> Unit,
    onTogglePageBookmark: (Int, String, Int) -> Unit,
    onToggleAyahBookmark: (MushafAyah, String) -> Unit,
    onSetShowUrdu: (Boolean) -> Unit,
    onSetFontScale: (Float) -> Unit,
    onBack: () -> Unit
) {
    val safeStart = (initialPage.coerceIn(1, book.totalPages)) - 1
    // reverseLayout = false ensures swipe right-to-left goes to next page (and left-to-right returns to previous page)
    val pagerState = rememberPagerState(
        initialPage = safeStart,
        pageCount = { book.totalPages }
    )
    val scope = rememberCoroutineScope()
    var showJumpDialog by remember { mutableStateOf(false) }

    val currentPageNumber = pagerState.currentPage + 1
    val currentAyahs = book.pages[currentPageNumber].orEmpty()
    val currentFirstAyah = currentAyahs.firstOrNull()
    val surahMap = remember(book.surahs) { book.surahs.associateBy { it.number } }
    val currentSurah = surahMap[currentFirstAyah?.surahNumber ?: 1] ?: book.surahs.first()
    val currentJuz = currentFirstAyah?.juz ?: currentSurah.startJuz

    val bookmarkedPages = remember(pageBookmarks) { pageBookmarks.map { it.pageNumber }.toSet() }
    val bookmarkedAyahKeys = remember(ayahBookmarks) { ayahBookmarks.map { it.ayahKey }.toSet() }
    val isCurrentPageBookmarked = bookmarkedPages.contains(currentPageNumber)

    LaunchedEffect(pagerState.settledPage) {
        onPageChanged(pagerState.settledPage + 1)
    }

    // Compact Top Reader Controls Bar
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("mushaf_reader_back")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back to Quran Book Hub",
                    tint = MushafPaperLight
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = currentSurah.englishName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MushafPaperLight,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "p. $currentPageNumber/${book.totalPages} · Juz $currentJuz",
                    style = MaterialTheme.typography.labelSmall,
                    color = MushafGoldSoft,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            // Urdu translation visibility toggle
            Surface(
                onClick = { onSetShowUrdu(!showUrdu) },
                shape = RoundedCornerShape(10.dp),
                color = if (showUrdu) MushafGoldMain else Color.White.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, MushafGoldSoft.copy(alpha = 0.55f)),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("mushaf_urdu_toggle")
            ) {
                Text(
                    text = if (showUrdu) "اردو ✓" else "اردو",
                    fontFamily = AmiriFont,
                    fontSize = 13.sp,
                    color = if (showUrdu) Color(0xFF1A261E) else MushafPaperLight,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            // Font size controls
            IconButton(
                onClick = { onSetFontScale((fontScale - 0.1f).coerceAtLeast(0.85f)) },
                enabled = fontScale > 0.86f,
                modifier = Modifier.testTag("mushaf_font_dec")
            ) {
                Icon(
                    imageVector = Icons.Rounded.TextDecrease,
                    contentDescription = "Decrease text size",
                    tint = if (fontScale > 0.86f) MushafPaperLight else Color.Gray,
                    modifier = Modifier.size(20.dp)
                )
            }
            IconButton(
                onClick = { onSetFontScale((fontScale + 0.1f).coerceAtMost(1.35f)) },
                enabled = fontScale < 1.34f,
                modifier = Modifier.testTag("mushaf_font_inc")
            ) {
                Icon(
                    imageVector = Icons.Rounded.TextIncrease,
                    contentDescription = "Increase text size",
                    tint = if (fontScale < 1.34f) MushafPaperLight else Color.Gray,
                    modifier = Modifier.size(20.dp)
                )
            }

            // Jump to page
            IconButton(
                onClick = { showJumpDialog = true },
                modifier = Modifier.testTag("mushaf_reader_jump")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Tag,
                    contentDescription = "Jump to page",
                    tint = MushafGoldSoft,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }

    // Center Real Printed Book Pager with 3D Page-Turn Animation
    Box(
        modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        HorizontalPager(
            state = pagerState,
            reverseLayout = false,
            beyondViewportPageCount = 1,
            modifier = Modifier
                .fillMaxSize()
                .testTag("mushaf_horizontal_pager")
        ) { pageIndex ->
            val pageNumber = pageIndex + 1
            val pageAyahs = book.pages[pageNumber].orEmpty()
            val pageFirst = pageAyahs.firstOrNull()
            val pageSurah = surahMap[pageFirst?.surahNumber ?: 1] ?: book.surahs.first()
            val pageJuz = pageFirst?.juz ?: pageSurah.startJuz
            val pageBookmarked = bookmarkedPages.contains(pageNumber)

            // Smooth physical 3D book page-turn transform
            val pageOffset = (pagerState.currentPage - pageIndex) + pagerState.currentPageOffsetFraction
            val absOffset = abs(pageOffset).coerceIn(0f, 1f)

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        cameraDistance = 18f * density
                        // Pivot from left edge when turning away, right edge when entering
                        transformOrigin = if (pageOffset >= 0f) {
                            TransformOrigin(0f, 0.5f)
                        } else {
                            TransformOrigin(1f, 0.5f)
                        }
                        rotationY = (pageOffset * -26f).coerceIn(-32f, 32f)
                        val scale = 1f - (absOffset * 0.045f)
                        scaleX = scale
                        scaleY = scale
                        alpha = 1f - (absOffset * 0.14f)
                    }
            ) {
                MushafParchmentPage(
                    pageNumber = pageNumber,
                    totalPages = book.totalPages,
                    juzNumber = pageJuz,
                    headerSurah = pageSurah,
                    ayahs = pageAyahs,
                    surahMap = surahMap,
                    showUrdu = showUrdu,
                    fontScale = fontScale,
                    isPageBookmarked = pageBookmarked,
                    bookmarkedAyahKeys = bookmarkedAyahKeys,
                    onTogglePageBookmark = {
                        onTogglePageBookmark(pageNumber, pageSurah.englishName, pageJuz)
                    },
                    onToggleAyahBookmark = { ayah ->
                        val sName = surahMap[ayah.surahNumber]?.englishName ?: "Surah ${ayah.surahNumber}"
                        onToggleAyahBookmark(ayah, sName)
                    },
                    turnShadowFraction = absOffset,
                    turningForward = pageOffset >= 0f
                )
            }
        }
    }

    // Bottom Book Controls: Prev Surah | Prev Page | Page X/604 | Next Page | Next Surah
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF0E1D16),
        border = BorderStroke(1.dp, MushafGoldMain.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally)
        ) {
            // Previous Surah
            IconButton(
                onClick = {
                    val prevSurahNum = (currentSurah.number - 1).coerceAtLeast(1)
                    val targetPage = surahMap[prevSurahNum]?.startPage ?: 1
                    scope.launch { pagerState.animateScrollToPage((targetPage - 1).coerceIn(0, book.totalPages - 1)) }
                },
                enabled = currentSurah.number > 1,
                modifier = Modifier.testTag("mushaf_prev_surah")
            ) {
                Icon(
                    imageVector = Icons.Rounded.SkipPrevious,
                    contentDescription = "Previous Surah",
                    tint = if (currentSurah.number > 1) MushafGoldSoft else Color.Gray,
                    modifier = Modifier.size(22.dp)
                )
            }

            // Previous Page button
            Surface(
                onClick = {
                    if (pagerState.currentPage > 0) {
                        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
                    }
                },
                enabled = pagerState.currentPage > 0,
                shape = RoundedCornerShape(12.dp),
                color = if (pagerState.currentPage > 0) MushafEmeraldSoft else Color.White.copy(alpha = 0.05f),
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .minimumInteractiveComponentSize()
                    .testTag("mushaf_prev_page")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.NavigateBefore,
                        contentDescription = "Previous Page",
                        tint = if (pagerState.currentPage > 0) Color.White else Color.Gray,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Prev",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (pagerState.currentPage > 0) Color.White else Color.Gray,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }

            // Current Page Indicator Medallion (clickable to jump)
            Surface(
                onClick = { showJumpDialog = true },
                shape = RoundedCornerShape(20.dp),
                color = MushafGoldMain.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, MushafGoldSoft.copy(alpha = 0.6f)),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("mushaf_page_indicator")
            ) {
                Text(
                    text = "$currentPageNumber/${book.totalPages}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MushafGoldSoft,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }

            // Next Page button
            Surface(
                onClick = {
                    if (pagerState.currentPage < book.totalPages - 1) {
                        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                    }
                },
                enabled = pagerState.currentPage < book.totalPages - 1,
                shape = RoundedCornerShape(12.dp),
                color = if (pagerState.currentPage < book.totalPages - 1) MushafEmeraldSoft else Color.White.copy(alpha = 0.05f),
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .minimumInteractiveComponentSize()
                    .testTag("mushaf_next_page")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Next",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (pagerState.currentPage < book.totalPages - 1) Color.White else Color.Gray,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.NavigateNext,
                        contentDescription = "Next Page",
                        tint = if (pagerState.currentPage < book.totalPages - 1) Color.White else Color.Gray,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Next Surah
            IconButton(
                onClick = {
                    val nextSurahNum = (currentSurah.number + 1).coerceAtMost(114)
                    val targetPage = surahMap[nextSurahNum]?.startPage ?: 604
                    scope.launch { pagerState.animateScrollToPage((targetPage - 1).coerceIn(0, book.totalPages - 1)) }
                },
                enabled = currentSurah.number < 114,
                modifier = Modifier.testTag("mushaf_next_surah")
            ) {
                Icon(
                    imageVector = Icons.Rounded.SkipNext,
                    contentDescription = "Next Surah",
                    tint = if (currentSurah.number < 114) MushafGoldSoft else Color.Gray,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }

    if (showJumpDialog) {
        JumpToPageDialog(
            currentPage = currentPageNumber,
            totalPages = book.totalPages,
            onDismiss = { showJumpDialog = false },
            onJump = { page ->
                showJumpDialog = false
                scope.launch {
                    pagerState.animateScrollToPage((page - 1).coerceIn(0, book.totalPages - 1))
                }
            }
        )
    }

    // Keep unused read safe
    @Suppress("UNUSED_EXPRESSION")
    isCurrentPageBookmarked
}

@Composable
private fun MushafParchmentPage(
    pageNumber: Int,
    totalPages: Int,
    juzNumber: Int,
    headerSurah: MushafSurah,
    ayahs: List<MushafAyah>,
    surahMap: Map<Int, MushafSurah>,
    showUrdu: Boolean,
    fontScale: Float,
    isPageBookmarked: Boolean,
    bookmarkedAyahKeys: Set<String>,
    onTogglePageBookmark: () -> Unit,
    onToggleAyahBookmark: (MushafAyah) -> Unit,
    turnShadowFraction: Float,
    turningForward: Boolean
) {
    val isAlFatihahPage = pageNumber == 1
    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .shadow(elevation = 10.dp, shape = RoundedCornerShape(14.dp), clip = false)
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(MushafPaperEdge, MushafPaperLight, MushafPaperLight, MushafPaperWarm)
                )
            )
    ) {
        // Ornate Double Golden Islamic Border & Corner Rosettes
        MushafGoldBorderCanvas(modifier = Modifier.fillMaxSize())

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            // Printed Mushaf Page Header (Juz | Surah Name | Bookmark Ribbon)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "الجزء ${OfflineQuranBookRepository.toArabicIndicDigits(juzNumber)} · Juz $juzNumber",
                    fontFamily = AmiriFont,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MushafGoldDeep
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = headerSurah.arabicName,
                        fontFamily = AmiriFont,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MushafEmerald
                    )
                    IconButton(
                        onClick = onTogglePageBookmark,
                        modifier = Modifier.testTag("mushaf_page_bookmark_$pageNumber")
                    ) {
                        Icon(
                            imageVector = if (isPageBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = if (isPageBookmarked) "Remove page bookmark" else "Bookmark this page",
                            tint = if (isPageBookmarked) MushafGoldMain else MushafGoldDeep.copy(alpha = 0.7f),
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
            }

            HorizontalDivider(color = MushafGoldMain.copy(alpha = 0.45f), thickness = 1.dp)

            // Mushaf Printed Page Body
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
                    .padding(vertical = 8.dp, horizontal = 4.dp),
                verticalArrangement = if (isAlFatihahPage) Arrangement.Center else Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ayahs.forEach { ayah ->
                    val surahInfo = surahMap[ayah.surahNumber]
                    if (ayah.ayahNumber == 1 && surahInfo != null) {
                        Spacer(modifier = Modifier.height(if (isAlFatihahPage) 4.dp else 6.dp))
                        SurahOrnamentBanner(surah = surahInfo)
                        // Print Bismillah header before every Surah except Surah 1 (it is Ayah 1) and Surah 9 (At-Tawbah)
                        if (surahInfo.number != 1 && surahInfo.number != 9) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Text(
                                    text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                    fontFamily = AmiriFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = (22f * fontScale).sp,
                                    lineHeight = (38f * fontScale).sp,
                                    color = MushafEmerald,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 6.dp, bottom = 4.dp)
                                )
                            }
                        }
                    }

                    MushafAyahBlock(
                        ayah = ayah,
                        showUrdu = showUrdu,
                        fontScale = fontScale,
                        centered = isAlFatihahPage,
                        isBookmarked = bookmarkedAyahKeys.contains(ayah.key),
                        onToggleBookmark = { onToggleAyahBookmark(ayah) }
                    )
                }
            }

            // Printed Mushaf Page Footer
            HorizontalDivider(color = MushafGoldMain.copy(alpha = 0.45f), thickness = 1.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MushafPaperWarm,
                    border = BorderStroke(1.dp, MushafGoldMain.copy(alpha = 0.7f))
                ) {
                    Text(
                        text = "﴿ ${OfflineQuranBookRepository.toArabicIndicDigits(pageNumber)} ﴾  ·  $pageNumber / $totalPages",
                        fontFamily = AmiriFont,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MushafGoldDeep,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 2.dp)
                    )
                }
            }
        }

        // Dynamic Spine Fold Shadow Overlay during Page Turn Animation
        if (turnShadowFraction > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = if (turningForward) {
                                listOf(
                                    Color.Black.copy(alpha = 0.24f * turnShadowFraction),
                                    Color.Transparent,
                                    Color.Transparent
                                )
                            } else {
                                listOf(
                                    Color.Transparent,
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.24f * turnShadowFraction)
                                )
                            }
                        )
                    )
            )
        }
    }
}

@Composable
private fun SurahOrnamentBanner(surah: MushafSurah) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(12.dp),
        color = MushafEmerald,
        border = BorderStroke(1.5.dp, MushafGoldMain)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(MushafEmerald, MushafEmeraldSoft, MushafEmerald)
                    )
                )
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = surah.revelationType.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MushafGoldSoft,
                fontWeight = FontWeight.Bold
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = surah.arabicName,
                    fontFamily = AmiriFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 21.sp,
                    color = Color(0xFFFFF3C7)
                )
                Text(
                    text = "${surah.number}. ${surah.englishName}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFD9EFE3)
                )
            }
            Text(
                text = "${surah.ayahCount} Ayat",
                style = MaterialTheme.typography.labelSmall,
                color = MushafGoldSoft,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun MushafAyahBlock(
    ayah: MushafAyah,
    showUrdu: Boolean,
    fontScale: Float,
    centered: Boolean,
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit
) {
    val arabicMarker = " ﴿${OfflineQuranBookRepository.toArabicIndicDigits(ayah.ayahNumber)}﴾"
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(if (isBookmarked) MushafGoldSoft.copy(alpha = 0.22f) else Color.Transparent)
            .clickable { onToggleBookmark() }
            .padding(horizontal = 6.dp, vertical = 6.dp)
            .testTag("mushaf_ayah_${ayah.surahNumber}_${ayah.ayahNumber}"),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Text(
                text = "${ayah.arabicText}$arabicMarker",
                fontFamily = AmiriFont,
                fontWeight = FontWeight.Normal,
                fontSize = (21f * fontScale).sp,
                lineHeight = (38f * fontScale).sp,
                color = MushafInk,
                textAlign = if (centered) TextAlign.Center else TextAlign.Start,
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (showUrdu && ayah.urduText.isNotBlank()) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = ayah.urduText,
                    fontFamily = UrduNastaliqFont,
                    fontSize = (14.5f * fontScale).sp,
                    lineHeight = (33f * fontScale).sp,
                    color = MushafUrduInk,
                    textAlign = if (centered) TextAlign.Center else TextAlign.Start,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isBookmarked) {
                Text(
                    text = "Bookmarked",
                    style = MaterialTheme.typography.labelSmall,
                    color = MushafGoldDeep,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Rounded.Bookmark,
                    contentDescription = "Bookmarked Ayah",
                    tint = MushafGoldMain,
                    modifier = Modifier.size(14.dp)
                )
            } else {
                Text(
                    text = "${ayah.surahNumber}:${ayah.ayahNumber}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MushafMutedInk.copy(alpha = 0.65f)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Rounded.BookmarkBorder,
                    contentDescription = "Bookmark Ayah",
                    tint = MushafMutedInk.copy(alpha = 0.5f),
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        HorizontalDivider(color = MushafGoldMain.copy(alpha = 0.18f), thickness = 0.6.dp)
    }
}

@Composable
private fun MushafGoldBorderCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val outerInset = 6.dp.toPx()
        val innerInset = 11.dp.toPx()
        val cornerOuter = 10.dp.toPx()
        val cornerInner = 7.dp.toPx()

        // Outer antique gold frame
        drawRoundRect(
            color = MushafGoldDeep.copy(alpha = 0.72f),
            topLeft = Offset(outerInset, outerInset),
            size = Size(size.width - outerInset * 2, size.height - outerInset * 2),
            cornerRadius = CornerRadius(cornerOuter, cornerOuter),
            style = Stroke(width = 1.6.dp.toPx())
        )

        // Inner fine gold frame
        drawRoundRect(
            color = MushafGoldMain.copy(alpha = 0.58f),
            topLeft = Offset(innerInset, innerInset),
            size = Size(size.width - innerInset * 2, size.height - innerInset * 2),
            cornerRadius = CornerRadius(cornerInner, cornerInner),
            style = Stroke(width = 0.9.dp.toPx())
        )

        // 4 Islamic 8-point corner rosettes
        val r = 5.5.dp.toPx()
        val corners = listOf(
            Offset(innerInset, innerInset),
            Offset(size.width - innerInset, innerInset),
            Offset(innerInset, size.height - innerInset),
            Offset(size.width - innerInset, size.height - innerInset)
        )
        corners.forEach { center ->
            drawCircle(color = MushafPaperLight, radius = r + 1.dp.toPx(), center = center)
            rotate(degrees = 45f, pivot = center) {
                drawRect(
                    color = MushafGoldMain,
                    topLeft = Offset(center.x - r * 0.65f, center.y - r * 0.65f),
                    size = Size(r * 1.3f, r * 1.3f)
                )
            }
            drawRect(
                color = MushafEmerald.copy(alpha = 0.85f),
                topLeft = Offset(center.x - r * 0.45f, center.y - r * 0.45f),
                size = Size(r * 0.9f, r * 0.9f)
            )
            drawCircle(color = MushafGoldSoft, radius = 1.6.dp.toPx(), center = center)
        }
    }
}
