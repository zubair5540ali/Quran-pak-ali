package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.IslamicLibraryCatalog
import com.example.data.local.NamazGuideSection
import com.example.data.local.QuranCatalog
import com.example.data.model.HadithBook
import com.example.ui.components.MainTab
import com.example.ui.components.MiniAudioPlayerBar
import com.example.ui.components.SakinahBottomNavBar
import com.example.ui.screens.AsmaUlHusnaScreen
import com.example.ui.screens.BookDetailScreen
import com.example.ui.screens.BooksScreen
import com.example.ui.screens.DailyKnowledgeScreen
import com.example.ui.screens.FullPlayerOverlay
import com.example.ui.screens.HadithReaderScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.IslamicAiScreen
import com.example.ui.screens.LegalScreen
import com.example.ui.screens.MushafReaderScreen
import com.example.ui.screens.NamazGuideScreen
import com.example.ui.screens.PhysicalTasbeehScreen
import com.example.ui.screens.PrayerScheduleScreen
import com.example.ui.screens.QiblaScreen
import com.example.ui.screens.QuranBookHubScreen
import com.example.ui.screens.QuranScreen
import com.example.ui.screens.RecitersScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.SukoonScreen
import com.example.ui.screens.SurahReaderScreen
import com.example.ui.screens.TasbihScreen
import com.example.data.ai.DetectedLanguage
import com.example.data.ai.TtsVoiceGender
import com.example.security.configureAppCheck
import com.example.utils.PrayerCalculator
import com.example.ui.tasbeeh.RotatingDhikrCatalog
import com.example.ui.theme.LocalSakinahColors
import com.example.ui.theme.SakinahTheme
import com.example.ui.viewmodel.SakinahViewModel

sealed interface SakinahRoute {
    data object MainTabs : SakinahRoute
    data class SurahReader(val surahNumber: Int) : SakinahRoute
    data class BookDetail(val book: HadithBook) : SakinahRoute
    data class HadithReader(
        val bookId: String,
        val chapterNumber: Int,
        val highlightHadithNumber: String? = null,
        val returnToBookDetail: Boolean = true
    ) : SakinahRoute
    data object Qibla : SakinahRoute
    data object Schedule : SakinahRoute
    data object Sukoon : SakinahRoute
    data object Tasbih : SakinahRoute
    data object AsmaUlHusna : SakinahRoute
    data object QuranBookHub : SakinahRoute
    data class MushafReader(val initialPage: Int) : SakinahRoute
    data class IslamicAi(val suggestedQuestion: String? = null) : SakinahRoute
    data object DailyKnowledge : SakinahRoute
    data class NamazGuide(val initialSection: NamazGuideSection = NamazGuideSection.PRAYERS) : SakinahRoute
    data object Terms : SakinahRoute
    data object Privacy : SakinahRoute
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Must run before setContent, ViewModels, or any Firebase AI call.
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            val viewModel: SakinahViewModel = viewModel()
            val prefs by viewModel.preferences.collectAsState()
            val isDark = when (prefs.themeMode) {
                "Night" -> true
                "Day" -> false
                else -> isSystemInDarkTheme()
            }
            SakinahTheme(darkTheme = isDark) {
                SakinahApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun SakinahApp(viewModel: SakinahViewModel) {
    val prefs by viewModel.preferences.collectAsState()
    val preferencesLoaded by viewModel.preferencesLoaded.collectAsState()
    val schedule by viewModel.prayerSchedule.collectAsState()
    val audioState by viewModel.audioState.collectAsState()
    val bookmarkedSurahs by viewModel.bookmarkedSurahNumbers.collectAsState()
    val favoriteReciters by viewModel.favoriteReciterIds.collectAsState()
    val hifzProgress by viewModel.hifzProgressMap.collectAsState()
    val savedHadiths by viewModel.savedHadithBookmarks.collectAsState()
    val hadithBooksIndex by viewModel.hadithBooksIndex.collectAsState()
    val downloadedHadithChapters by viewModel.downloadedHadithChapters.collectAsState()
    val recentHadiths by viewModel.recentHadiths.collectAsState()
    val hadithChapterLoadState by viewModel.hadithChapterLoadState.collectAsState()
    val hadithSearchResults by viewModel.hadithSearchResults.collectAsState()
    val weeklyListening by viewModel.weeklyListening.collectAsState()
    val streakDays by viewModel.currentStreakDays.collectAsState()
    val readerState by viewModel.readerState.collectAsState()
    val mushafState by viewModel.mushafState.collectAsState()
    val mushafPageBookmarks by viewModel.mushafPageBookmarks.collectAsState()
    val mushafAyahBookmarks by viewModel.mushafAyahBookmarks.collectAsState()
    val mushafReadingHistory by viewModel.mushafReadingHistory.collectAsState()
    val islamicAiSessions by viewModel.islamicAiSessions.collectAsState()
    val favoriteAiMessages by viewModel.favoriteAiMessages.collectAsState()
    val activeAiSessionId by viewModel.activeAiSessionId.collectAsState()
    val activeAiMessages by viewModel.activeAiMessages.collectAsState()
    val isAiThinking by viewModel.isAiThinking.collectAsState()
    val streamingAiText by viewModel.streamingAiText.collectAsState()
    val streamingAiLanguage by viewModel.streamingAiLanguage.collectAsState()
    val voiceState by viewModel.voiceState.collectAsState()
    val aiError by viewModel.aiError.collectAsState()
    val aiCanRetry by viewModel.aiCanRetry.collectAsState()
    val aiRemainingRequests by viewModel.aiRemainingRequests.collectAsState()
    val isRefreshingPrayers by viewModel.isRefreshingPrayers.collectAsState()

    val isSplashFinished by viewModel.isSplashFinished.collectAsState()
    val isSessionUnlocked by viewModel.isSessionUnlocked.collectAsState()
    val activeUnlockDhikrIndex by viewModel.activeUnlockDhikrIndex.collectAsState()
    val activeUnlockCount by viewModel.activeUnlockCount.collectAsState()

    var currentTab by remember { mutableStateOf(MainTab.HOME) }
    var currentRoute by remember { mutableStateOf<SakinahRoute>(SakinahRoute.MainTabs) }
    var showFullPlayer by remember { mutableStateOf(false) }
    var showCityPicker by remember { mutableStateOf(false) }
    var showPlusDialog by remember { mutableStateOf(false) }

    val openReader: (Int) -> Unit = { surahNum ->
        viewModel.loadSurahForReader(surahNum)
        currentRoute = SakinahRoute.SurahReader(surahNum)
    }

    val activeDhikrIndex = activeUnlockDhikrIndex
    val shouldShowTasbeehGate = isSplashFinished &&
        preferencesLoaded &&
        activeDhikrIndex != null &&
        !isSessionUnlocked

    if (shouldShowTasbeehGate) {
        BackHandler {
            // Keep Home inaccessible until all 7 beads are completed.
        }
    } else if (showFullPlayer) {
        BackHandler { showFullPlayer = false }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Scaffold(
            contentWindowInsets = if (currentRoute is SakinahRoute.IslamicAi) {
                WindowInsets(0, 0, 0, 0)
            } else {
                WindowInsets.safeDrawing
            },
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (currentRoute !is SakinahRoute.MushafReader &&
                    currentRoute !is SakinahRoute.IslamicAi &&
                    currentRoute !is SakinahRoute.DailyKnowledge &&
                    currentRoute !is SakinahRoute.NamazGuide &&
                    currentRoute !is SakinahRoute.HadithReader
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        if (audioState.isMiniPlayerVisible && currentRoute != SakinahRoute.Qibla) {
                            MiniAudioPlayerBar(
                                audioState = audioState,
                                onExpand = { showFullPlayer = true },
                                onPlayPause = { viewModel.audioPlayer.togglePlayPause() },
                                onDismiss = { viewModel.audioPlayer.dismissMiniPlayer() }
                            )
                        }
                        SakinahBottomNavBar(
                            currentTab = currentTab,
                            onSelectTab = { tab ->
                                currentTab = tab
                                currentRoute = SakinahRoute.MainTabs
                            }
                        )
                    }
                }
            }
        ) { innerPadding ->
            val cleanTopPadding = PaddingValues(
                top = innerPadding.calculateTopPadding(),
                bottom = innerPadding.calculateBottomPadding()
            )
            when (val route = currentRoute) {
                is SakinahRoute.MainTabs -> {
                    when (currentTab) {
                        MainTab.HOME -> HomeScreen(
                            schedule = schedule,
                            preferences = prefs,
                            audioState = audioState,
                            weeklyListening = weeklyListening,
                            streakDays = streakDays,
                            onOpenPlusSheet = { showPlusDialog = true },
                            onOpenSchedule = { currentRoute = SakinahRoute.Schedule },
                            onOpenQibla = { currentRoute = SakinahRoute.Qibla },
                            onOpenSukoon = { currentRoute = SakinahRoute.Sukoon },
                            onOpenTasbih = { currentRoute = SakinahRoute.Tasbih },
                            onOpenCompleteQuran = {
                                viewModel.ensureMushafLoaded()
                                currentRoute = SakinahRoute.QuranBookHub
                            },
                            onOpenAsmaUlHusna = { currentRoute = SakinahRoute.AsmaUlHusna },
                            onOpenIslamicAi = { currentRoute = SakinahRoute.IslamicAi() },
                            onOpenNamazGuide = { currentRoute = SakinahRoute.NamazGuide() },
                            onOpenDailyKnowledge = { currentRoute = SakinahRoute.DailyKnowledge },
                            onOpenCityPicker = { showCityPicker = true },
                            onPlaySurah = { surah, reciter -> viewModel.playSurah(surah, reciter) },
                            onOpenSurahReader = openReader,
                            onSeeAllReciters = {
                                currentTab = MainTab.RECITERS
                                currentRoute = SakinahRoute.MainTabs
                            },
                            onIncrementDhikr = { viewModel.incrementDhikr() },
                            contentPadding = cleanTopPadding
                        )
                        MainTab.QURAN -> QuranScreen(
                            preferences = prefs,
                            audioState = audioState,
                            bookmarkedSurahs = bookmarkedSurahs,
                            hifzProgress = hifzProgress,
                            onOpenSurahReader = openReader,
                            onPlaySurah = { surah -> viewModel.playSurah(surah) },
                            onToggleBookmark = { viewModel.toggleSurahBookmark(it) },
                            onToggleHifz = { viewModel.toggleHifzComplete(it) },
                            contentPadding = cleanTopPadding
                        )
                        MainTab.RECITERS -> RecitersScreen(
                            preferences = prefs,
                            audioState = audioState,
                            favoriteReciterIds = favoriteReciters,
                            onPlayWithReciter = { surah, reciter ->
                                viewModel.playSurah(surah, reciter)
                            },
                            onToggleFavorite = { viewModel.toggleFavoriteReciter(it) },
                            contentPadding = cleanTopPadding
                        )
                        MainTab.BOOKS -> BooksScreen(
                            booksIndex = hadithBooksIndex,
                            downloadedChapters = downloadedHadithChapters,
                            recentHadiths = recentHadiths,
                            searchResults = hadithSearchResults,
                            savedHadiths = savedHadiths,
                            onSearchQueryChanged = { query, bookIdFilter ->
                                viewModel.searchHadithLibrary(query, bookIdFilter)
                            },
                            onOpenHadithDirect = { bookId, chapterNumber, highlightNum ->
                                viewModel.openHadithChapter(bookId, chapterNumber)
                                currentRoute = SakinahRoute.HadithReader(
                                    bookId = bookId,
                                    chapterNumber = chapterNumber,
                                    highlightHadithNumber = highlightNum,
                                    returnToBookDetail = false
                                )
                            },
                            onRemoveHadithBookmark = { viewModel.removeHadithBookmark(it) },
                            onOpenBook = { book -> currentRoute = SakinahRoute.BookDetail(book) },
                            contentPadding = cleanTopPadding
                        )
                        MainTab.SETTINGS -> SettingsScreen(
                            preferences = prefs,
                            onSelectThemeMode = { viewModel.setThemeMode(it) },
                            onSelectLanguage = { viewModel.setLanguage(it) },
                            onSelectAudioQuality = { viewModel.setAudioQuality(it) },
                            onToggleSurahReminders = { viewModel.setSurahReminders(it) },
                            onOpenPlusSheet = { showPlusDialog = true },
                            onOpenTerms = { currentRoute = SakinahRoute.Terms },
                            onOpenPrivacy = { currentRoute = SakinahRoute.Privacy },
                            onReplayTasbeehUnlock = {
                                viewModel.replayDhikrUnlock()
                            },
                            onClearAiHistory = { viewModel.clearAllIslamicAiHistory() },
                            onClearHadithCache = { viewModel.clearHadithOfflineCache() },
                            contentPadding = cleanTopPadding
                        )
                    }
                }
                is SakinahRoute.SurahReader -> {
                    val surah = QuranCatalog.surahByNumber(route.surahNumber)
                    SurahReaderScreen(
                        surah = surah,
                        readerState = readerState,
                        audioState = audioState,
                        isBookmarked = bookmarkedSurahs.contains(surah.number),
                        isMemorized = (hifzProgress[surah.number] ?: 0) >= surah.ayahCount,
                        onBack = { currentRoute = SakinahRoute.MainTabs },
                        onPlaySurah = { viewModel.playSurah(it) },
                        onToggleBookmark = { viewModel.toggleSurahBookmark(surah.number) },
                        onToggleMemorized = { viewModel.toggleHifzComplete(surah) },
                        onRetry = { viewModel.loadSurahForReader(surah.number) },
                        contentPadding = cleanTopPadding
                    )
                }
                is SakinahRoute.BookDetail -> {
                    BookDetailScreen(
                        book = route.book,
                        chapters = hadithBooksIndex[route.book.id].orEmpty(),
                        downloadedChapterNumbers = downloadedHadithChapters[route.book.id].orEmpty(),
                        savedHadiths = savedHadiths,
                        onOpenChapter = { chapter, highlightNum ->
                            viewModel.openHadithChapter(route.book.id, chapter.number)
                            currentRoute = SakinahRoute.HadithReader(
                                bookId = route.book.id,
                                chapterNumber = chapter.number,
                                highlightHadithNumber = highlightNum,
                                returnToBookDetail = true
                            )
                        },
                        onRemoveHadithBookmark = { viewModel.removeHadithBookmark(it) },
                        onBack = { currentRoute = SakinahRoute.MainTabs },
                        contentPadding = cleanTopPadding
                    )
                }
                is SakinahRoute.HadithReader -> {
                    val book = IslamicLibraryCatalog.hadithBooks.firstOrNull { it.id == route.bookId }
                        ?: IslamicLibraryCatalog.hadithBooks.first()
                    val chapters = hadithBooksIndex[book.id].orEmpty()
                    val chapter = chapters.firstOrNull { it.number == route.chapterNumber }
                        ?: book.chapters.firstOrNull { it.number == route.chapterNumber }
                        ?: com.example.data.model.HadithChapter(
                            number = route.chapterNumber,
                            title = "Chapter ${route.chapterNumber}",
                            arabicTitle = book.arabicTitle,
                            rangeLabel = "Chapter ${route.chapterNumber}",
                            hadithCount = 0,
                            hadiths = emptyList()
                        )
                    HadithReaderScreen(
                        book = book,
                        chapter = chapter,
                        loadState = hadithChapterLoadState,
                        savedHadiths = savedHadiths,
                        highlightHadithNumber = route.highlightHadithNumber,
                        onToggleHadithBookmark = { item, title ->
                            viewModel.toggleHadithBookmark(item, title)
                        },
                        onRecordRecentHadith = { item, ch ->
                            viewModel.recordRecentHadith(book, ch, item)
                        },
                        onDownloadChapter = {
                            viewModel.openHadithChapter(book.id, chapter.number, forceDownload = true)
                        },
                        onBack = {
                            currentRoute = if (route.returnToBookDetail) {
                                SakinahRoute.BookDetail(book)
                            } else {
                                currentTab = MainTab.BOOKS
                                SakinahRoute.MainTabs
                            }
                        },
                        contentPadding = cleanTopPadding
                    )
                }
                is SakinahRoute.Qibla -> {
                    QiblaScreen(
                        preferences = prefs,
                        onUpdateGpsLocation = { name, lat, lon ->
                            viewModel.setCustomLocation(name, lat, lon)
                        },
                        onOpenCityPicker = { showCityPicker = true },
                        onBack = { currentRoute = SakinahRoute.MainTabs },
                        contentPadding = cleanTopPadding
                    )
                }
                is SakinahRoute.Schedule -> {
                    PrayerScheduleScreen(
                        schedule = schedule,
                        preferences = prefs,
                        isRefreshing = isRefreshingPrayers,
                        onRefresh = { viewModel.refreshPrayerSchedule() },
                        onSelectMethod = { viewModel.setCalculationMethod(it) },
                        onOpenCityPicker = { showCityPicker = true },
                        onUpdateGpsLocation = { name, lat, lon ->
                            viewModel.setCustomLocation(name, lat, lon)
                        },
                        onTogglePrayerAlarm = { viewModel.togglePrayerAlarm(it) },
                        onSetAllPrayerAlarms = { viewModel.setAllPrayerAlarms(it) },
                        onTestAlarm = { viewModel.sendTestPrayerAlarm() },
                        onBack = { currentRoute = SakinahRoute.MainTabs },
                        contentPadding = cleanTopPadding
                    )
                }
                is SakinahRoute.Sukoon -> {
                    SukoonScreen(
                        onPlaySurah = { surah, reciter ->
                            viewModel.playSurah(surah, reciter)
                        },
                        onBack = { currentRoute = SakinahRoute.MainTabs },
                        contentPadding = cleanTopPadding
                    )
                }
                is SakinahRoute.Tasbih -> {
                    TasbihScreen(
                        preferences = prefs,
                        onIncrement = { viewModel.incrementDhikr() },
                        onReset = { viewModel.resetDhikr() },
                        onSelectPhrase = { viewModel.selectDhikr(it) },
                        onBack = { currentRoute = SakinahRoute.MainTabs },
                        contentPadding = cleanTopPadding
                    )
                }
                is SakinahRoute.AsmaUlHusna -> {
                    AsmaUlHusnaScreen(
                        onBack = { currentRoute = SakinahRoute.MainTabs },
                        contentPadding = cleanTopPadding
                    )
                }
                is SakinahRoute.QuranBookHub -> {
                    QuranBookHubScreen(
                        mushafState = mushafState,
                        preferences = prefs,
                        pageBookmarks = mushafPageBookmarks,
                        ayahBookmarks = mushafAyahBookmarks,
                        readingHistory = mushafReadingHistory,
                        onOpenPage = { page ->
                            viewModel.ensureMushafLoaded()
                            currentRoute = SakinahRoute.MushafReader(page)
                        },
                        onRetryLoad = { viewModel.ensureMushafLoaded(forceRetry = true) },
                        onRemovePageBookmark = { bm ->
                            viewModel.toggleMushafPageBookmark(bm.pageNumber, bm.surahName, bm.juzNumber)
                        },
                        onBack = { currentRoute = SakinahRoute.MainTabs },
                        contentPadding = cleanTopPadding
                    )
                }
                is SakinahRoute.MushafReader -> {
                    MushafReaderScreen(
                        initialPage = route.initialPage,
                        mushafState = mushafState,
                        preferences = prefs,
                        pageBookmarks = mushafPageBookmarks,
                        ayahBookmarks = mushafAyahBookmarks,
                        onPageChanged = { page -> viewModel.saveMushafPage(page) },
                        onTogglePageBookmark = { page, surahName, juz ->
                            viewModel.toggleMushafPageBookmark(page, surahName, juz)
                        },
                        onToggleAyahBookmark = { ayah, surahName ->
                            viewModel.toggleMushafAyahBookmark(ayah, surahName)
                        },
                        onSetShowUrdu = { viewModel.setMushafShowUrdu(it) },
                        onSetFontScale = { viewModel.setMushafFontScale(it) },
                        onRetryLoad = { viewModel.ensureMushafLoaded(forceRetry = true) },
                        onBack = { currentRoute = SakinahRoute.QuranBookHub },
                        contentPadding = cleanTopPadding
                    )
                }
                is SakinahRoute.IslamicAi -> {
                    IslamicAiScreen(
                        messages = activeAiMessages,
                        sessions = islamicAiSessions,
                        favoriteMessages = favoriteAiMessages,
                        activeSessionId = activeAiSessionId,
                        isThinking = isAiThinking,
                        streamingText = streamingAiText,
                        streamingLanguage = streamingAiLanguage,
                        preferredLanguage = DetectedLanguage.fromCode(prefs.aiPreferredLanguage),
                        beginnerMode = prefs.aiBeginnerMode,
                        ttsSpeed = prefs.aiTtsSpeed,
                        ttsVoiceGender = TtsVoiceGender.fromCode(prefs.aiTtsVoiceGender),
                        voiceState = voiceState,
                        errorMessage = aiError,
                        canRetry = aiCanRetry,
                        remainingRequests = aiRemainingRequests,
                        maxRequests = viewModel.islamicAiRepository.maxRequestsPerWindow,
                        suggestedQuestion = route.suggestedQuestion,
                        onOpenNamazGuide = { section ->
                            currentRoute = SakinahRoute.NamazGuide(initialSection = section)
                        },
                        onOpenDailyKnowledge = {
                            currentRoute = SakinahRoute.DailyKnowledge
                        },
                        onSelectPreferredLanguage = { viewModel.setAiPreferredLanguage(it) },
                        onToggleBeginnerMode = { viewModel.setAiBeginnerMode(it) },
                        onSelectTtsSpeed = { viewModel.setAiTtsSpeed(it) },
                        onSelectTtsVoiceGender = { viewModel.setAiTtsVoiceGender(it) },
                        onStartVoiceInput = { onPartial, onFinal, onErr ->
                            viewModel.voiceAssistant.startListening(
                                preferredLanguage = DetectedLanguage.fromCode(prefs.aiPreferredLanguage),
                                onPartialResult = onPartial,
                                onFinalResult = onFinal,
                                onError = onErr
                            )
                        },
                        onStopVoiceInput = { viewModel.voiceAssistant.stopListening() },
                        onPlayPauseMessageAudio = { msg ->
                            viewModel.voiceAssistant.playMessage(
                                messageId = msg.id,
                                text = msg.text,
                                language = msg.language,
                                speed = prefs.aiTtsSpeed,
                                gender = TtsVoiceGender.fromCode(prefs.aiTtsVoiceGender)
                            )
                        },
                        onStopMessageAudio = { viewModel.voiceAssistant.stopSpeaking() },
                        onToggleFavoriteMessage = { msg ->
                            viewModel.toggleAiMessageFavorite(msg.id, msg.isFavorite)
                        },
                        onSubmitFeedback = { id, fb, note ->
                            viewModel.submitAiMessageFeedback(id, fb, note)
                        },
                        onSendQuestion = { q, img -> viewModel.sendIslamicAiQuestion(q, img) },
                        onRetryLastQuestion = { viewModel.retryLastIslamicAiQuestion() },
                        onNewChat = { viewModel.startNewIslamicAiChat() },
                        onClearCurrentChat = { viewModel.clearCurrentIslamicAiChat() },
                        onRenameSession = { sid, title -> viewModel.renameIslamicAiSession(sid, title) },
                        onSelectSession = { viewModel.selectIslamicAiSession(it) },
                        onDeleteSession = { viewModel.deleteIslamicAiSession(it) },
                        onClearAllHistory = { viewModel.clearAllIslamicAiHistory() },
                        onDismissError = { viewModel.clearIslamicAiError() },
                        onBack = { currentRoute = SakinahRoute.MainTabs },
                        contentPadding = cleanTopPadding
                    )
                }
                is SakinahRoute.DailyKnowledge -> {
                    DailyKnowledgeScreen(
                        streakDays = prefs.dailyLearningStreak,
                        completedToday = prefs.dailyLearningLastDateKey == PrayerCalculator.todayDateKey(),
                        reminderEnabled = prefs.dailyKnowledgeReminderEnabled,
                        onMarkCompletedToday = { viewModel.recordDailyLearningCompleted() },
                        onToggleReminder = { viewModel.setDailyKnowledgeReminderEnabled(it) },
                        onAskAi = { prompt ->
                            currentRoute = SakinahRoute.IslamicAi(suggestedQuestion = prompt)
                        },
                        onBack = { currentRoute = SakinahRoute.MainTabs },
                        contentPadding = cleanTopPadding
                    )
                }
                is SakinahRoute.NamazGuide -> {
                    NamazGuideScreen(
                        initialSection = route.initialSection,
                        completedSteps = prefs.namazCompletedSteps,
                        onToggleStepCompleted = { step -> viewModel.toggleNamazStepCompleted(step) },
                        onAskIslamicAi = { prompt ->
                            currentRoute = SakinahRoute.IslamicAi(suggestedQuestion = prompt)
                        },
                        onBack = { currentRoute = SakinahRoute.MainTabs },
                        contentPadding = cleanTopPadding
                    )
                }
                is SakinahRoute.Terms -> {
                    LegalScreen(
                        title = "Terms and Conditions",
                        badgeText = "LEGAL AGREEMENT · LAST UPDATED: DECEMBER 2026",
                        sections = IslamicLibraryCatalog.termsSections,
                        onBack = { currentRoute = SakinahRoute.MainTabs },
                        contentPadding = cleanTopPadding
                    )
                }
                is SakinahRoute.Privacy -> {
                    LegalScreen(
                        title = "Privacy Policy",
                        badgeText = "PRIVACY FIRST · ZERO TRACKING",
                        sections = IslamicLibraryCatalog.privacySections,
                        onBack = { currentRoute = SakinahRoute.MainTabs },
                        contentPadding = cleanTopPadding
                    )
                }
            }
        }

        // Full Expanding Audio Player Overlay
        AnimatedVisibility(
            visible = showFullPlayer,
            enter = slideInVertically { it },
            exit = slideOutVertically { it }
        ) {
            FullPlayerOverlay(
                audioState = audioState,
                onCollapse = { showFullPlayer = false },
                onPlayPause = { viewModel.audioPlayer.togglePlayPause() },
                onPrevious = { viewModel.playPreviousSurah() },
                onNext = { viewModel.playNextSurah() },
                onSeek = { viewModel.audioPlayer.seekTo(it) },
                onToggleRepeat = { viewModel.audioPlayer.toggleRepeat() },
                onOpenReader = { surahNum ->
                    showFullPlayer = false
                    openReader(surahNum)
                }
            )
        }
        // Rotating 6-Dhikr 7-Bead Physical Tasbih Unlock Gate (shown on every fresh launch until 7/7 completed)
        AnimatedVisibility(
            visible = shouldShowTasbeehGate,
            enter = fadeIn(tween(420)),
            exit = fadeOut(tween(520))
        ) {
            val resolvedIndex = activeDhikrIndex ?: 0
            androidx.compose.runtime.key(resolvedIndex) {
                PhysicalTasbeehScreen(
                    dhikr = RotatingDhikrCatalog.dhikrAt(resolvedIndex),
                    initialCount = activeUnlockCount,
                    soundEnabled = prefs.dhikrUnlockSoundEnabled,
                    onToggleSound = {
                        viewModel.setDhikrUnlockSoundEnabled(!prefs.dhikrUnlockSoundEnabled)
                    },
                    onCountChanged = { count -> viewModel.updateActiveUnlockCount(count) },
                    onCompleted = {
                        viewModel.completeSessionUnlock()
                        currentTab = MainTab.HOME
                        currentRoute = SakinahRoute.MainTabs
                    }
                )
            }
        }

        // Full-bleed Emerald & Gold Opening Splash Screen with full Bismillah
        AnimatedVisibility(
            visible = !isSplashFinished,
            enter = fadeIn(tween(150)),
            exit = fadeOut(tween(550))
        ) {
            SplashScreen(
                onFinished = { viewModel.markSplashFinished() }
            )
        }
    }

    // City Picker Dialog
    if (showCityPicker) {
        val extras = LocalSakinahColors.current
        AlertDialog(
            onDismissRequest = { showCityPicker = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.LocationOn, null, tint = extras.gold)
                    Text("Select City")
                }
            },
            text = {
                LazyColumn(
                    modifier = Modifier.height(320.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(IslamicLibraryCatalog.cities, key = { it.id }) { city ->
                        val active = prefs.customCityName == null && prefs.selectedCityId == city.id
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.selectCity(city.id)
                                    showCityPicker = false
                                },
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) extras.goldSoft else MaterialTheme.colorScheme.surfaceVariant,
                            border = if (active) BorderStroke(1.dp, extras.gold) else null
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = city.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (active) extras.gold else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = city.country,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (active) {
                                    Icon(Icons.Rounded.CheckCircle, null, tint = extras.gold, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCityPicker = false }) {
                    Text("Close", color = extras.gold)
                }
            }
        )
    }

    // Sakinah Plus Overview Dialog (Honest — all features free & ad-free!)
    if (showPlusDialog) {
        val extras = LocalSakinahColors.current
        AlertDialog(
            onDismissRequest = { showPlusDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.AutoAwesome, null, tint = extras.gold)
                    Text("NOOR-UL-HADAYAH", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Every spiritual tool inside Noor-ul-Hadayah is completely free with zero ads or subscriptions required:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    listOf(
                        "All 114 Surahs with Uthmani Arabic & Sahih translation",
                        "18+ renowned reciters streaming in Standard & High quality",
                        "Live AlAdhan prayer times & exact offline astronomical fallback",
                        "Real sensor Qibla compass with great-circle bearing",
                        "9 Hadith library collections & bookmarking",
                        "Digital Tasbih, Sukoon mode & weekly listening insights"
                    ).forEach { feature ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.CheckCircle, null, tint = extras.emerald, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(feature, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showPlusDialog = false }) {
                    Text("Alhamdulillah", color = extras.gold, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}
