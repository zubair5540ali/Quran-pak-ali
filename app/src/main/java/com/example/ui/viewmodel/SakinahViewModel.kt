package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.alarm.PrayerAlarmScheduler
import com.example.data.ai.DetectedLanguage
import com.example.data.ai.IslamicAiRepository
import com.example.data.ai.IslamicAiResult
import com.example.data.ai.IslamicChatMessage
import com.example.data.ai.PlaceholderIslamicAiRepository
import com.example.data.audio.QuranAudioPlayer
import com.example.data.local.HadithBookmarkEntity
import com.example.data.local.HadithLibraryRepository
import com.example.data.local.HadithSearchHit
import com.example.data.local.IslamicAiSessionEntity
import com.example.data.local.IslamicLibraryCatalog
import com.example.data.local.MushafAyahBookmarkEntity
import com.example.data.local.MushafPageBookmarkEntity
import com.example.data.local.MushafReadingHistoryEntity
import com.example.data.local.OfflineQuranBookRepository
import com.example.data.local.PreferencesStore
import com.example.data.local.QuranCatalog
import com.example.data.local.SakinahDatabase
import com.example.data.model.AppPreferences
import com.example.data.model.AudioPlaybackState
import com.example.data.model.HadithBook
import com.example.data.model.HadithChapter
import com.example.data.model.HadithChapterLoadState
import com.example.data.model.HadithItem
import com.example.data.model.ListeningDay
import com.example.data.model.MushafAyah
import com.example.data.model.MushafUiState
import com.example.data.model.PrayerSchedule
import com.example.data.model.ReaderUiState
import com.example.data.model.RecentHadithEntry
import com.example.data.model.Reciter
import com.example.data.model.Surah
import com.example.data.repository.SakinahRepository
import com.example.security.AppSecurityGuard
import com.example.security.SecurityEventType
import com.example.ui.tasbeeh.PhysicalTasbeehController
import com.example.ui.tasbeeh.RotatingDhikrCatalog
import com.example.utils.PrayerCalculator
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.UUID

class SakinahViewModel(application: Application) : AndroidViewModel(application) {

    private val database = SakinahDatabase.getInstance(application)
    private val preferencesStore = PreferencesStore(application)
    private val repository = SakinahRepository(database.sakinahDao(), preferencesStore)

    val audioPlayer = QuranAudioPlayer(
        onListeningMinuteTick = {
            viewModelScope.launch { repository.addListeningMinute() }
        },
        onTrackCompleted = { surah, reciter ->
            val nextNumber = if (surah.number < 114) surah.number + 1 else 1
            val nextSurah = QuranCatalog.surahByNumber(nextNumber)
            playSurah(nextSurah, reciter)
        }
    )

    val audioState: StateFlow<AudioPlaybackState> = audioPlayer.state

    val preferences: StateFlow<AppPreferences> = repository.preferences.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = AppPreferences()
    )

    private val _preferencesLoaded = MutableStateFlow(false)
    val preferencesLoaded: StateFlow<Boolean> = _preferencesLoaded.asStateFlow()

    // Session-scoped rotating 6-Dhikr unlock state (survives config changes/navigation, resets on fresh launch)
    private val _isSplashFinished = MutableStateFlow(false)
    val isSplashFinished: StateFlow<Boolean> = _isSplashFinished.asStateFlow()

    private val _isSessionUnlocked = MutableStateFlow(false)
    val isSessionUnlocked: StateFlow<Boolean> = _isSessionUnlocked.asStateFlow()

    private val _activeUnlockDhikrIndex = MutableStateFlow<Int?>(null)
    val activeUnlockDhikrIndex: StateFlow<Int?> = _activeUnlockDhikrIndex.asStateFlow()

    private val _activeUnlockCount = MutableStateFlow(0)
    val activeUnlockCount: StateFlow<Int> = _activeUnlockCount.asStateFlow()

    private var sessionUnlockCommitDone = false

    val bookmarkedSurahNumbers: StateFlow<Set<Int>> = repository.surahBookmarks
        .map { list -> list.map { it.surahNumber }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val favoriteReciterIds: StateFlow<Set<String>> = repository.favoriteReciters
        .map { list -> list.map { it.reciterId }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val hifzProgressMap: StateFlow<Map<Int, Int>> = repository.hifzProgress
        .map { list -> list.associate { it.surahNumber to it.memorizedAyahs } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val savedHadithBookmarks = repository.hadithBookmarks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val mushafPageBookmarks: StateFlow<List<MushafPageBookmarkEntity>> = repository.mushafPageBookmarks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val mushafAyahBookmarks: StateFlow<List<MushafAyahBookmarkEntity>> = repository.mushafAyahBookmarks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val mushafReadingHistory: StateFlow<List<MushafReadingHistoryEntity>> = repository.mushafReadingHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _mushafState = MutableStateFlow<MushafUiState>(MushafUiState.Loading)
    val mushafState: StateFlow<MushafUiState> = _mushafState.asStateFlow()

    // Verified Hadith Library state
    private val _hadithBooksIndex = MutableStateFlow<Map<String, List<HadithChapter>>>(emptyMap())
    val hadithBooksIndex: StateFlow<Map<String, List<HadithChapter>>> = _hadithBooksIndex.asStateFlow()

    private val _downloadedHadithChapters = MutableStateFlow<Map<String, Set<Int>>>(emptyMap())
    val downloadedHadithChapters: StateFlow<Map<String, Set<Int>>> = _downloadedHadithChapters.asStateFlow()

    private val _recentHadiths = MutableStateFlow<List<RecentHadithEntry>>(emptyList())
    val recentHadiths: StateFlow<List<RecentHadithEntry>> = _recentHadiths.asStateFlow()

    private val _hadithChapterLoadState = MutableStateFlow<HadithChapterLoadState>(HadithChapterLoadState.Idle)
    val hadithChapterLoadState: StateFlow<HadithChapterLoadState> = _hadithChapterLoadState.asStateFlow()

    private val _hadithSearchResults = MutableStateFlow<List<HadithSearchHit>>(emptyList())
    val hadithSearchResults: StateFlow<List<HadithSearchHit>> = _hadithSearchResults.asStateFlow()

    private var hadithSearchJob: Job? = null

    // Islamic AI Assistant (routed through single interface; Firebase AI Logic declined -> placeholder impl)
    val islamicAiRepository: IslamicAiRepository = PlaceholderIslamicAiRepository()

    val islamicAiSessions: StateFlow<List<IslamicAiSessionEntity>> = repository.islamicAiSessions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _activeAiSessionId = MutableStateFlow(UUID.randomUUID().toString())
    val activeAiSessionId: StateFlow<String> = _activeAiSessionId.asStateFlow()

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val activeAiMessages: StateFlow<List<IslamicChatMessage>> = _activeAiSessionId
        .flatMapLatest { sid ->
            repository.observeIslamicAiMessages(sid).map { rows ->
                rows.map { r ->
                    IslamicChatMessage(
                        id = r.messageId,
                        sessionId = r.sessionId,
                        isUser = r.isUser,
                        text = r.text,
                        references = r.referencesJoined.split("\u001F").filter { it.isNotBlank() },
                        language = runCatching { DetectedLanguage.valueOf(r.languageCode) }
                            .getOrDefault(DetectedLanguage.ENGLISH),
                        isPlaceholder = r.isPlaceholder,
                        followUps = r.followUpsJoined.split("\u001F").filter { it.isNotBlank() },
                        createdAt = r.createdAt
                    )
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isAiThinking = MutableStateFlow(false)
    val isAiThinking: StateFlow<Boolean> = _isAiThinking.asStateFlow()

    private val _aiError = MutableStateFlow<String?>(null)
    val aiError: StateFlow<String?> = _aiError.asStateFlow()

    private val _aiRemainingRequests = MutableStateFlow(islamicAiRepository.maxRequestsPerWindow)
    val aiRemainingRequests: StateFlow<Int> = _aiRemainingRequests.asStateFlow()

    private var lastRecordedMushafMinuteAt = 0L

    val weeklyListening: StateFlow<List<ListeningDay>> = repository.recentLogs
        .map { logs ->
            val byDate = logs.associateBy { it.dateKey }
            val dayFormat = SimpleDateFormat("EEEEE", Locale.ENGLISH)
            val result = mutableListOf<ListeningDay>()
            for (daysAgo in 6 downTo 0) {
                val cal = Calendar.getInstance()
                cal.add(Calendar.DAY_OF_YEAR, -daysAgo)
                val key = PrayerCalculator.todayDateKey(cal)
                val entry = byDate[key]
                result.add(
                    ListeningDay(
                        label = dayFormat.format(cal.time).uppercase(Locale.ENGLISH),
                        dateKey = key,
                        listeningMinutes = entry?.listeningMinutes ?: 0,
                        readingMinutes = entry?.readingMinutes ?: 0,
                        isToday = daysAgo == 0
                    )
                )
            }
            result
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currentStreakDays: StateFlow<Int> = repository.recentLogs
        .map { logs ->
            val activeKeys = logs.filter { it.listeningMinutes > 0 || it.readingMinutes > 0 }
                .map { it.dateKey }
                .toSet()
            var streak = 0
            val cal = Calendar.getInstance()
            while (true) {
                val key = PrayerCalculator.todayDateKey(cal)
                if (activeKeys.contains(key)) {
                    streak += 1
                    cal.add(Calendar.DAY_OF_YEAR, -1)
                } else if (streak == 0) {
                    // Allow streak to continue if yesterday was active
                    cal.add(Calendar.DAY_OF_YEAR, -1)
                    val yesterdayKey = PrayerCalculator.todayDateKey(cal)
                    if (activeKeys.contains(yesterdayKey)) {
                        streak += 1
                        cal.add(Calendar.DAY_OF_YEAR, -1)
                    } else {
                        break
                    }
                } else {
                    break
                }
            }
            streak
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    private val _prayerSchedule = MutableStateFlow(
        IslamicLibraryCatalog.cityById("raiwind").let { city ->
            PrayerCalculator.calculateLocalSchedule(
                cityName = city.name,
                latitude = city.latitude,
                longitude = city.longitude,
                utcOffsetHours = city.utcOffsetHours,
                method = city.defaultMethod,
                timeZoneId = city.timeZoneId
            )
        }
    )
    val prayerSchedule: StateFlow<PrayerSchedule> = _prayerSchedule.asStateFlow()

    private val _readerState = MutableStateFlow<ReaderUiState>(ReaderUiState.Loading)
    val readerState: StateFlow<ReaderUiState> = _readerState.asStateFlow()

    private val _isRefreshingPrayers = MutableStateFlow(false)
    val isRefreshingPrayers: StateFlow<Boolean> = _isRefreshingPrayers.asStateFlow()

    private val _lastLoadedPrayerKey = MutableStateFlow("")

    init {
        viewModelScope.launch {
            val ctx = getApplication<Application>()
            _hadithBooksIndex.value = HadithLibraryRepository.loadBooksIndex(ctx)
            _downloadedHadithChapters.value = HadithLibraryRepository.getDownloadedChaptersMap(ctx)
            _recentHadiths.value = HadithLibraryRepository.loadRecentHadiths(ctx)
        }
        viewModelScope.launch {
            repository.preferences.collectLatest { prefs ->
                _preferencesLoaded.value = true
                // Lock in the rotating Dhikr ONCE per fresh process launch so finishing
                // never flips the active phrase during the same session.
                if (_activeUnlockDhikrIndex.value == null) {
                    _activeUnlockDhikrIndex.value =
                        RotatingDhikrCatalog.nextIndexAfter(prefs.lastCompletedDhikrIndex)
                }
                audioPlayer.seedLastTrack(
                    QuranCatalog.surahByNumber(prefs.lastSurahNumber),
                    QuranCatalog.reciterById(prefs.lastReciterId)
                )
                val prayerKey = "${prefs.selectedCityId}_${prefs.customLat}_${prefs.customLon}_${prefs.calculationMethod}_${prefs.customCityName}"
                if (prayerKey != _lastLoadedPrayerKey.value) {
                    _lastLoadedPrayerKey.value = prayerKey
                    refreshPrayerSchedule(prefs)
                } else {
                    PrayerAlarmScheduler.syncAllAlarms(getApplication(), _prayerSchedule.value, prefs)
                }
            }
        }
        // Refresh countdown, local clock time, and current prayer every 30 seconds
        viewModelScope.launch {
            while (true) {
                delay(30_000L)
                val current = _prayerSchedule.value
                val fajr = current.prayers.firstOrNull { it.name == "Fajr" }?.time24 ?: continue
                val sunrise = current.prayers.firstOrNull { it.name == "Sunrise" }?.time24 ?: continue
                val dhuhr = current.prayers.firstOrNull { it.name == "Dhuhr" || it.name == "Jumu'ah" }?.time24 ?: continue
                val asr = current.prayers.firstOrNull { it.name == "Asr" }?.time24 ?: continue
                val maghrib = current.prayers.firstOrNull { it.name == "Maghrib" }?.time24 ?: continue
                val isha = current.prayers.firstOrNull { it.name == "Isha" }?.time24 ?: continue
                val tz = PrayerCalculator.resolveTimeZone(current.timeZoneId)
                val localCal = Calendar.getInstance(tz)
                val updated = PrayerCalculator.buildScheduleFromRawTimes(
                    cityName = current.cityName,
                    hijriDate = current.hijriDate,
                    gregorianDate = current.gregorianDate,
                    fajr24 = fajr,
                    sunrise24 = sunrise,
                    dhuhr24 = dhuhr,
                    asr24 = asr,
                    maghrib24 = maghrib,
                    isha24 = isha,
                    source = current.source,
                    timeZoneId = tz.id,
                    nowCalendar = localCal
                )
                _prayerSchedule.value = updated
            }
        }
    }

    fun refreshPrayerSchedule(targetPrefs: AppPreferences = preferences.value) {
        val city = IslamicLibraryCatalog.cityById(targetPrefs.selectedCityId)
        val lat = targetPrefs.customLat ?: city.latitude
        val lon = targetPrefs.customLon ?: city.longitude
        val name = targetPrefs.customCityName ?: city.name
        val tzId = if (targetPrefs.customLat != null) {
            targetPrefs.customTimeZoneId ?: java.util.TimeZone.getDefault().id
        } else {
            city.timeZoneId
        }
        val tz = PrayerCalculator.resolveTimeZone(tzId)
        val offset = tz.getOffset(Calendar.getInstance(tz).timeInMillis) / 3_600_000.0

        // Immediate offline astronomical update for zero-lag UI in the location's exact timezone
        val localSchedule = PrayerCalculator.calculateLocalSchedule(
            cityName = name,
            latitude = lat,
            longitude = lon,
            utcOffsetHours = offset,
            method = targetPrefs.calculationMethod,
            timeZoneId = tz.id
        )
        _prayerSchedule.value = localSchedule
        PrayerAlarmScheduler.syncAllAlarms(getApplication(), localSchedule, targetPrefs)

        viewModelScope.launch {
            _isRefreshingPrayers.value = true
            val updated = repository.fetchPrayerSchedule(targetPrefs)
            _prayerSchedule.value = updated
            PrayerAlarmScheduler.syncAllAlarms(getApplication(), updated, preferences.value)
            _isRefreshingPrayers.value = false
        }
    }

    fun loadSurahForReader(surahNumber: Int) {
        val surah = QuranCatalog.surahByNumber(surahNumber)
        _readerState.value = ReaderUiState.Loading
        viewModelScope.launch {
            val (ayahs, isFallback) = repository.fetchSurahAyahs(surahNumber)
            if (ayahs.isNotEmpty()) {
                _readerState.value = ReaderUiState.Success(
                    surah = surah,
                    ayahs = ayahs,
                    isFromCacheOrBundled = isFallback
                )
                repository.addReadingMinute()
                repository.prefs.setLastPlayback(surahNumber, preferences.value.lastReciterId, 1)
            } else {
                _readerState.value = ReaderUiState.Error(
                    "Connect to the internet to load the full Arabic text and translation of Surah ${surah.englishName}. You can still stream its audio recitation above."
                )
            }
        }
    }

    fun playSurah(surah: Surah, reciter: Reciter = QuranCatalog.reciterById(preferences.value.lastReciterId)) {
        val highQuality = preferences.value.audioQuality.startsWith("High")
        audioPlayer.playSurah(surah, reciter, highQuality)
        viewModelScope.launch {
            repository.prefs.setLastPlayback(surah.number, reciter.id, 1)
        }
    }

    fun playNextSurah() {
        val current = audioState.value.currentSurah ?: return
        val reciter = audioState.value.currentReciter ?: QuranCatalog.reciterById(preferences.value.lastReciterId)
        val next = QuranCatalog.surahByNumber(if (current.number < 114) current.number + 1 else 1)
        playSurah(next, reciter)
    }

    fun playPreviousSurah() {
        val current = audioState.value.currentSurah ?: return
        val reciter = audioState.value.currentReciter ?: QuranCatalog.reciterById(preferences.value.lastReciterId)
        val prev = QuranCatalog.surahByNumber(if (current.number > 1) current.number - 1 else 114)
        playSurah(prev, reciter)
    }

    fun toggleSurahBookmark(surahNumber: Int) {
        viewModelScope.launch {
            repository.toggleSurahBookmark(surahNumber, bookmarkedSurahNumbers.value.contains(surahNumber))
        }
    }

    fun toggleFavoriteReciter(reciterId: String) {
        viewModelScope.launch {
            repository.toggleFavoriteReciter(reciterId, favoriteReciterIds.value.contains(reciterId))
        }
    }

    fun toggleHifzComplete(surah: Surah) {
        viewModelScope.launch {
            val current = hifzProgressMap.value[surah.number] ?: 0
            val next = if (current >= surah.ayahCount) 0 else surah.ayahCount
            repository.updateHifzProgress(surah.number, next, surah.ayahCount)
        }
    }

    fun toggleHadithBookmark(hadith: HadithItem, bookTitle: String) {
        val id = "${hadith.bookId}_${hadith.number}"
        val exists = savedHadithBookmarks.value.any { it.bookmarkId == id }
        viewModelScope.launch {
            repository.toggleHadithBookmark(hadith, bookTitle, exists)
        }
    }

    fun removeHadithBookmark(bookmark: HadithBookmarkEntity) {
        viewModelScope.launch {
            repository.toggleHadithBookmark(
                hadith = HadithItem(
                    number = bookmark.number,
                    bookId = bookmark.bookId,
                    narrator = bookmark.narrator,
                    arabicText = bookmark.arabicText,
                    englishText = bookmark.englishPreview,
                    grade = ""
                ),
                bookTitle = bookmark.title,
                isSaved = true
            )
        }
    }

    fun openHadithChapter(bookId: String, chapterNumber: Int, forceDownload: Boolean = false) {
        _hadithChapterLoadState.value = HadithChapterLoadState.Loading
        viewModelScope.launch {
            try {
                val ctx = getApplication<Application>()
                val res = HadithLibraryRepository.loadChapter(
                    context = ctx,
                    bookId = bookId,
                    chapterNumber = chapterNumber,
                    forceDownload = forceDownload
                )
                _downloadedHadithChapters.value = HadithLibraryRepository.getDownloadedChaptersMap(ctx)
                _hadithChapterLoadState.value = HadithChapterLoadState.Ready(
                    bookId = bookId,
                    chapterNumber = chapterNumber,
                    hadiths = res.hadiths,
                    isComplete = res.isComplete,
                    isFromOfflineCache = res.isFromOfflineCache,
                    sourceNotice = res.sourceNotice
                )
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                _hadithChapterLoadState.value = HadithChapterLoadState.Error(
                    e.localizedMessage ?: "Unable to load this chapter right now. Check your internet connection and retry."
                )
            }
        }
    }

    fun recordRecentHadith(book: HadithBook, chapter: HadithChapter, item: HadithItem) {
        viewModelScope.launch {
            val entry = RecentHadithEntry(
                bookmarkId = "${book.id}_${item.number}",
                bookId = book.id,
                bookTitle = book.title,
                chapterNumber = chapter.number,
                chapterTitle = chapter.title,
                number = item.number,
                arabicPreview = item.arabicText.take(90),
                urduPreview = item.urduText.take(100),
                englishPreview = item.englishText.take(120),
                readAt = System.currentTimeMillis()
            )
            _recentHadiths.value = HadithLibraryRepository.recordRecentHadith(getApplication(), entry)
        }
    }

    fun searchHadithLibrary(query: String, bookIdFilter: String? = null) {
        hadithSearchJob?.cancel()
        val clean = query.trim()
        if (clean.isEmpty()) {
            _hadithSearchResults.value = emptyList()
            return
        }
        hadithSearchJob = viewModelScope.launch {
            delay(160L)
            _hadithSearchResults.value = HadithLibraryRepository.searchOfflineHadiths(
                context = getApplication(),
                query = clean,
                bookIdFilter = bookIdFilter
            )
        }
    }

    fun setThemeMode(mode: String) {
        viewModelScope.launch { repository.prefs.setThemeMode(mode) }
    }

    fun setLanguage(language: String) {
        viewModelScope.launch { repository.prefs.setLanguage(language) }
    }

    fun setAudioQuality(quality: String) {
        viewModelScope.launch { repository.prefs.setAudioQuality(quality) }
    }

    fun selectCity(cityId: String) {
        val city = IslamicLibraryCatalog.cityById(cityId)
        viewModelScope.launch { repository.prefs.setSelectedCity(cityId, city.defaultMethod) }
    }

    fun setCustomLocation(name: String, lat: Double, lon: Double) {
        if (!AppSecurityGuard.isValidCoordinates(lat, lon)) {
            AppSecurityGuard.recordSecurityEvent(SecurityEventType.INVALID_INPUT_BLOCKED)
            return
        }
        val cleanName = AppSecurityGuard.sanitizeUserInput(name, 64).ifBlank { "Custom Location" }
        viewModelScope.launch { repository.prefs.setCustomLocation(cleanName, lat, lon, java.util.TimeZone.getDefault().id) }
    }

    fun setCalculationMethod(method: Int) {
        viewModelScope.launch { repository.prefs.setCalculationMethod(method) }
    }

    fun setSurahReminders(enabled: Boolean) {
        viewModelScope.launch { repository.prefs.setSurahReminders(enabled) }
    }

    fun setFridayKahfReminder(enabled: Boolean) {
        viewModelScope.launch { repository.prefs.setFridayKahfReminder(enabled) }
    }

    fun togglePrayerAlarm(prayerName: String) {
        val currentlyEnabled = preferences.value.isPrayerAlarmEnabled(prayerName)
        val nextEnabled = !currentlyEnabled
        val schedule = _prayerSchedule.value
        val entry = schedule.prayers.firstOrNull {
            PrayerCalculator.canonicalPrayerKey(it.name) == PrayerCalculator.canonicalPrayerKey(prayerName)
        }
        if (nextEnabled && entry != null) {
            PrayerAlarmScheduler.scheduleAlarmForPrayer(
                context = getApplication(),
                entry = entry,
                cityName = schedule.cityName,
                timeZoneId = schedule.timeZoneId
            )
        } else {
            PrayerAlarmScheduler.cancelAlarmForPrayer(getApplication(), prayerName)
        }
        viewModelScope.launch {
            repository.prefs.setPrayerAlarmEnabled(prayerName, nextEnabled)
        }
    }

    fun setAllPrayerAlarms(enabled: Boolean) {
        val schedule = _prayerSchedule.value
        val updatedPrefs = preferences.value.copy(
            fajrAlarmEnabled = enabled,
            dhuhrAlarmEnabled = enabled,
            asrAlarmEnabled = enabled,
            maghribAlarmEnabled = enabled,
            ishaAlarmEnabled = enabled
        )
        PrayerAlarmScheduler.syncAllAlarms(getApplication(), schedule, updatedPrefs)
        viewModelScope.launch {
            repository.prefs.setAllPrayerAlarms(enabled)
        }
    }

    fun sendTestPrayerAlarm() {
        val schedule = _prayerSchedule.value
        val next = schedule.nextPrayer
        PrayerAlarmScheduler.sendNotificationNow(
            context = getApplication(),
            prayerName = next.name,
            prayerArabic = next.arabicName,
            prayerTime12 = next.time12,
            cityName = schedule.cityName,
            isTest = true
        )
    }

    fun incrementDhikr() {
        viewModelScope.launch {
            repository.prefs.setDhikrCount(preferences.value.dhikrCountToday + 1)
        }
    }

    fun resetDhikr() {
        viewModelScope.launch {
            repository.prefs.setDhikrCount(0)
        }
    }

    fun selectDhikr(dhikrId: String) {
        viewModelScope.launch {
            repository.prefs.setSelectedDhikr(dhikrId)
        }
    }

    fun markSplashFinished() {
        _isSplashFinished.value = true
    }

    fun updateActiveUnlockCount(count: Int) {
        val safe = count.coerceIn(0, PhysicalTasbeehController.TOTAL_BEADS)
        // Monotonic update prevents screen recreation or stale callbacks from rolling back or duplicating counts
        if (safe > _activeUnlockCount.value) {
            _activeUnlockCount.value = safe
        }
        viewModelScope.launch {
            repository.prefs.setTasbeehUnlockCount(_activeUnlockCount.value)
        }
    }

    fun completeSessionUnlock() {
        if (sessionUnlockCommitDone) return
        if (_activeUnlockCount.value < PhysicalTasbeehController.TOTAL_BEADS) return
        sessionUnlockCommitDone = true
        val completedIndex = _activeUnlockDhikrIndex.value ?: 0
        _isSessionUnlocked.value = true
        viewModelScope.launch {
            repository.prefs.setLastCompletedDhikrIndex(completedIndex)
        }
    }

    fun replayDhikrUnlock() {
        val currentIdx = _activeUnlockDhikrIndex.value ?: preferences.value.lastCompletedDhikrIndex
        val nextIdx = RotatingDhikrCatalog.nextIndexAfter(currentIdx)
        sessionUnlockCommitDone = false
        _activeUnlockCount.value = 0
        _activeUnlockDhikrIndex.value = nextIdx
        _isSessionUnlocked.value = false
        viewModelScope.launch {
            repository.prefs.setTasbeehUnlockCount(0)
        }
    }

    fun setDhikrUnlockSoundEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.prefs.setDhikrUnlockSoundEnabled(enabled)
        }
    }

    fun updateTasbeehUnlockCount(count: Int) {
        updateActiveUnlockCount(count)
    }

    fun completeTasbeehUnlock() {
        completeSessionUnlock()
    }

    fun resetTasbeehUnlock() {
        replayDhikrUnlock()
    }

    fun ensureMushafLoaded(forceRetry: Boolean = false) {
        if (!forceRetry && _mushafState.value is MushafUiState.Ready) return
        _mushafState.value = MushafUiState.Loading
        viewModelScope.launch {
            try {
                val book = OfflineQuranBookRepository.loadCompleteQuran(getApplication())
                _mushafState.value = MushafUiState.Ready(book)
            } catch (e: Exception) {
                _mushafState.value = MushafUiState.Error(
                    e.message ?: "Unable to open the offline Quran book. Please try again."
                )
            }
        }
    }

    fun saveMushafPage(pageNumber: Int) {
        val ready = _mushafState.value as? MushafUiState.Ready ?: return
        val safePage = pageNumber.coerceIn(1, ready.book.totalPages)
        val pageAyahs = ready.book.pages[safePage].orEmpty()
        val firstAyah = pageAyahs.firstOrNull() ?: return
        val surahName = ready.book.surahs.firstOrNull { it.number == firstAyah.surahNumber }?.englishName
            ?: "Surah ${firstAyah.surahNumber}"
        viewModelScope.launch {
            repository.recordMushafVisit(
                pageNumber = safePage,
                surahNumber = firstAyah.surahNumber,
                ayahNumber = firstAyah.ayahNumber,
                surahName = surahName,
                juzNumber = firstAyah.juz
            )
            val now = System.currentTimeMillis()
            if (now - lastRecordedMushafMinuteAt >= 45_000L) {
                lastRecordedMushafMinuteAt = now
                repository.addReadingMinute()
            }
        }
    }

    fun toggleMushafPageBookmark(pageNumber: Int, surahName: String, juzNumber: Int) {
        val exists = mushafPageBookmarks.value.any { it.pageNumber == pageNumber }
        viewModelScope.launch {
            repository.toggleMushafPageBookmark(pageNumber, surahName, juzNumber, exists)
        }
    }

    fun toggleMushafAyahBookmark(ayah: MushafAyah, surahName: String) {
        val exists = mushafAyahBookmarks.value.any { it.ayahKey == ayah.key }
        viewModelScope.launch {
            repository.toggleMushafAyahBookmark(ayah, surahName, exists)
        }
    }

    fun setMushafShowUrdu(show: Boolean) {
        viewModelScope.launch {
            repository.prefs.setMushafShowUrdu(show)
        }
    }

    fun setMushafFontScale(scale: Float) {
        viewModelScope.launch {
            repository.prefs.setMushafFontScale(scale)
        }
    }

    fun toggleNamazStepCompleted(stepNumber: Int) {
        viewModelScope.launch {
            repository.prefs.toggleNamazStepCompleted(stepNumber)
        }
    }

    fun startNewIslamicAiChat() {
        _activeAiSessionId.value = UUID.randomUUID().toString()
        _aiError.value = null
    }

    fun selectIslamicAiSession(sessionId: String) {
        _activeAiSessionId.value = sessionId
        _aiError.value = null
    }

    fun deleteIslamicAiSession(sessionId: String) {
        viewModelScope.launch {
            repository.deleteIslamicAiSession(sessionId)
            if (_activeAiSessionId.value == sessionId) {
                startNewIslamicAiChat()
            }
        }
    }

    fun clearAllIslamicAiHistory() {
        viewModelScope.launch {
            repository.clearAllIslamicAiHistory()
            startNewIslamicAiChat()
        }
    }

    fun clearHadithOfflineCache() {
        viewModelScope.launch {
            val ctx = getApplication<Application>()
            HadithLibraryRepository.clearOfflineCache(ctx)
            _downloadedHadithChapters.value = HadithLibraryRepository.getDownloadedChaptersMap(ctx)
            _recentHadiths.value = emptyList()
        }
    }

    fun clearIslamicAiError() {
        _aiError.value = null
    }

    fun sendIslamicAiQuestion(rawQuestion: String) {
        val question = rawQuestion.trim()
        if (question.isEmpty() || _isAiThinking.value) return
        val sessionId = _activeAiSessionId.value
        val existingHistory = activeAiMessages.value
        val sessionTitle = existingHistory.firstOrNull { it.isUser }?.text
            ?: islamicAiSessions.value.firstOrNull { it.sessionId == sessionId }?.title
            ?: question.take(48)
        val userLang = PlaceholderIslamicAiRepository.detectLanguage(question)

        _aiError.value = null
        _isAiThinking.value = true

        viewModelScope.launch {
            try {
                val userMessage = IslamicChatMessage(
                    sessionId = sessionId,
                    isUser = true,
                    text = question,
                    language = userLang,
                    isPlaceholder = false
                )
                repository.saveIslamicAiMessage(sessionTitle, userMessage)

                val result = islamicAiRepository.askQuestion(question, existingHistory)
                _aiRemainingRequests.value = islamicAiRepository.remainingRequestsInWindow

                when (result) {
                    is IslamicAiResult.Success -> {
                        val reply = result.reply
                        repository.saveIslamicAiMessage(
                            sessionTitle,
                            IslamicChatMessage(
                                sessionId = sessionId,
                                isUser = false,
                                text = reply.text,
                                references = reply.references,
                                language = reply.language,
                                isPlaceholder = reply.isPlaceholder,
                                followUps = reply.followUps
                            )
                        )
                    }
                    is IslamicAiResult.RateLimited -> {
                        _aiError.value = result.message
                    }
                    is IslamicAiResult.Error -> {
                        _aiError.value = result.message
                    }
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                _aiError.value = e.localizedMessage ?: "Unable to answer right now. Please try again."
            } finally {
                _isAiThinking.value = false
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioPlayer.releasePlayer()
    }
}
