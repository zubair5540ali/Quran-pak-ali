package com.example.data.repository

import com.example.data.ai.DetectedLanguage
import com.example.data.ai.IslamicChatMessage
import com.example.data.local.FavoriteReciterEntity
import com.example.data.local.HadithBookmarkEntity
import com.example.data.local.HifzProgressEntity
import com.example.data.local.IslamicAiMessageEntity
import com.example.data.local.IslamicAiSessionEntity
import com.example.data.local.IslamicLibraryCatalog
import com.example.data.local.ListeningLogEntity
import com.example.data.local.MushafAyahBookmarkEntity
import com.example.data.local.MushafPageBookmarkEntity
import com.example.data.local.MushafReadingHistoryEntity
import com.example.data.local.PreferencesStore
import com.example.data.local.QuranCatalog
import com.example.data.local.SakinahDao
import com.example.data.local.SurahBookmarkEntity
import com.example.data.model.AppPreferences
import com.example.data.model.Ayah
import com.example.data.model.HadithItem
import com.example.data.model.MushafAyah
import com.example.data.model.PrayerSchedule
import com.example.data.network.NetworkModule
import com.example.security.AppSecurityGuard
import com.example.security.SecurityEventType
import com.example.utils.PrayerCalculator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class SakinahRepository(
    private val dao: SakinahDao,
    val prefs: PreferencesStore
) {
    val preferences: Flow<AppPreferences> = prefs.preferences
    val surahBookmarks: Flow<List<SurahBookmarkEntity>> = dao.observeSurahBookmarks()
    val favoriteReciters: Flow<List<FavoriteReciterEntity>> = dao.observeFavoriteReciters()
    val recentLogs: Flow<List<ListeningLogEntity>> = dao.observeRecentLogs()
    val hifzProgress: Flow<List<HifzProgressEntity>> = dao.observeHifzProgress()
    val hadithBookmarks: Flow<List<HadithBookmarkEntity>> = dao.observeHadithBookmarks()
    val mushafPageBookmarks: Flow<List<MushafPageBookmarkEntity>> = dao.observeMushafPageBookmarks()
    val mushafAyahBookmarks: Flow<List<MushafAyahBookmarkEntity>> = dao.observeMushafAyahBookmarks()
    val mushafReadingHistory: Flow<List<MushafReadingHistoryEntity>> = dao.observeMushafReadingHistory()
    val islamicAiSessions: Flow<List<IslamicAiSessionEntity>> = dao.observeIslamicAiSessions()

    fun observeIslamicAiMessages(sessionId: String): Flow<List<IslamicAiMessageEntity>> =
        dao.observeIslamicAiMessages(sessionId)

    suspend fun toggleSurahBookmark(surahNumber: Int, currentlyBookmarked: Boolean) {
        if (currentlyBookmarked) {
            dao.removeSurahBookmark(surahNumber)
        } else {
            dao.upsertSurahBookmark(SurahBookmarkEntity(surahNumber = surahNumber))
        }
    }

    suspend fun toggleFavoriteReciter(reciterId: String, currentlyFav: Boolean) {
        if (currentlyFav) {
            dao.removeFavoriteReciter(reciterId)
        } else {
            dao.insertFavoriteReciter(FavoriteReciterEntity(reciterId = reciterId))
        }
    }

    suspend fun addListeningMinute() {
        val key = PrayerCalculator.todayDateKey()
        val existing = dao.getLogByDate(key)
        dao.upsertListeningLog(
            ListeningLogEntity(
                dateKey = key,
                listeningMinutes = (existing?.listeningMinutes ?: 0) + 1,
                readingMinutes = existing?.readingMinutes ?: 0
            )
        )
    }

    suspend fun addReadingMinute() {
        val key = PrayerCalculator.todayDateKey()
        val existing = dao.getLogByDate(key)
        dao.upsertListeningLog(
            ListeningLogEntity(
                dateKey = key,
                listeningMinutes = existing?.listeningMinutes ?: 0,
                readingMinutes = (existing?.readingMinutes ?: 0) + 1
            )
        )
    }

    suspend fun updateHifzProgress(surahNumber: Int, memorizedAyahs: Int, totalAyahs: Int) {
        if (memorizedAyahs <= 0) {
            dao.deleteHifzProgress(surahNumber)
        } else {
            dao.upsertHifzProgress(
                HifzProgressEntity(
                    surahNumber = surahNumber,
                    memorizedAyahs = memorizedAyahs.coerceAtMost(totalAyahs),
                    isCompleted = memorizedAyahs >= totalAyahs
                )
            )
        }
    }

    suspend fun toggleHadithBookmark(hadith: HadithItem, bookTitle: String, isSaved: Boolean) {
        val id = "${hadith.bookId}_${hadith.number}"
        if (isSaved) {
            dao.removeHadithBookmark(id)
        } else {
            dao.insertHadithBookmark(
                HadithBookmarkEntity(
                    bookmarkId = id,
                    bookId = hadith.bookId,
                    number = hadith.number,
                    title = "$bookTitle #${hadith.number}",
                    englishPreview = hadith.englishText,
                    arabicText = hadith.arabicText,
                    narrator = hadith.narrator
                )
            )
        }
    }

    suspend fun toggleMushafPageBookmark(
        pageNumber: Int,
        surahName: String,
        juzNumber: Int,
        currentlyBookmarked: Boolean
    ) {
        if (currentlyBookmarked) {
            dao.removeMushafPageBookmark(pageNumber)
        } else {
            dao.upsertMushafPageBookmark(
                MushafPageBookmarkEntity(
                    pageNumber = pageNumber,
                    surahName = surahName,
                    juzNumber = juzNumber
                )
            )
        }
    }

    suspend fun toggleMushafAyahBookmark(
        ayah: MushafAyah,
        surahName: String,
        currentlyBookmarked: Boolean
    ) {
        if (currentlyBookmarked) {
            dao.removeMushafAyahBookmark(ayah.key)
        } else {
            dao.upsertMushafAyahBookmark(
                MushafAyahBookmarkEntity(
                    ayahKey = ayah.key,
                    surahNumber = ayah.surahNumber,
                    ayahNumber = ayah.ayahNumber,
                    pageNumber = ayah.page,
                    surahName = surahName,
                    arabicSnippet = ayah.arabicText.take(90),
                    urduSnippet = ayah.urduText.take(110)
                )
            )
        }
    }

    suspend fun recordMushafVisit(
        pageNumber: Int,
        surahNumber: Int,
        ayahNumber: Int,
        surahName: String,
        juzNumber: Int
    ) {
        prefs.setMushafLastPosition(pageNumber, surahNumber, ayahNumber)
        dao.upsertMushafReadingHistory(
            MushafReadingHistoryEntity(
                pageNumber = pageNumber,
                surahName = surahName,
                juzNumber = juzNumber
            )
        )
    }

    val favoriteIslamicAiMessages: Flow<List<IslamicAiMessageEntity>> = dao.observeFavoriteIslamicAiMessages()

    suspend fun saveIslamicAiMessage(sessionTitle: String, message: IslamicChatMessage) {
        val now = message.createdAt
        dao.upsertIslamicAiSession(
            IslamicAiSessionEntity(
                sessionId = message.sessionId,
                title = sessionTitle.take(60),
                createdAt = now,
                updatedAt = now
            )
        )
        dao.insertIslamicAiMessage(
            IslamicAiMessageEntity(
                sessionId = message.sessionId,
                isUser = message.isUser,
                text = message.text,
                referencesJoined = message.references.joinToString("\u001F"),
                languageCode = message.language.name,
                isPlaceholder = message.isPlaceholder,
                followUpsJoined = message.followUps.joinToString("\u001F"),
                createdAt = now,
                isFavorite = message.isFavorite,
                feedback = message.feedback,
                reportNote = message.reportNote,
                hasImage = message.hasImage
            )
        )
    }

    suspend fun renameIslamicAiSession(sessionId: String, newTitle: String) {
        val clean = newTitle.trim().take(60)
        if (clean.isNotEmpty()) {
            dao.renameIslamicAiSession(sessionId, clean, System.currentTimeMillis())
        }
    }

    suspend fun setIslamicAiMessageFavorite(messageId: Long, isFavorite: Boolean) {
        dao.setIslamicAiMessageFavorite(messageId, isFavorite)
    }

    suspend fun setIslamicAiMessageFeedback(messageId: Long, feedback: String, reportNote: String = "") {
        dao.setIslamicAiMessageFeedback(messageId, feedback, reportNote.trim().take(240))
    }

    suspend fun clearIslamicAiSessionMessages(sessionId: String) {
        dao.deleteIslamicAiMessages(sessionId)
    }

    suspend fun deleteIslamicAiSession(sessionId: String) {
        dao.deleteIslamicAiMessages(sessionId)
        dao.deleteIslamicAiSession(sessionId)
    }

    suspend fun clearAllIslamicAiHistory() {
        dao.clearAllIslamicAiMessages()
        dao.clearAllIslamicAiSessions()
    }

    suspend fun fetchPrayerSchedule(appPrefs: AppPreferences): PrayerSchedule = withContext(Dispatchers.IO) {
        val city = IslamicLibraryCatalog.cityById(appPrefs.selectedCityId)
        val rawLat = appPrefs.customLat ?: city.latitude
        val rawLon = appPrefs.customLon ?: city.longitude
        val validCoords = AppSecurityGuard.isValidCoordinates(rawLat, rawLon)
        if (!validCoords) {
            AppSecurityGuard.recordSecurityEvent(SecurityEventType.INVALID_INPUT_BLOCKED)
        }
        val lat = if (validCoords) rawLat else city.latitude
        val lon = if (validCoords) rawLon else city.longitude
        val displayCity = AppSecurityGuard.sanitizeUserInput(appPrefs.customCityName ?: city.name, 64)
            .ifBlank { city.name }
        val initialTzId = if (appPrefs.customLat != null) {
            appPrefs.customTimeZoneId ?: java.util.TimeZone.getDefault().id
        } else {
            city.timeZoneId
        }
        val method = if (AppSecurityGuard.isValidCalculationMethod(appPrefs.calculationMethod)) {
            appPrefs.calculationMethod
        } else {
            AppSecurityGuard.recordSecurityEvent(SecurityEventType.INVALID_INPUT_BLOCKED)
            city.defaultMethod
        }

        try {
            val apiDate = PrayerCalculator.apiDateString(initialTzId)
            val response = NetworkModule.alAdhanApi.getTimings(apiDate, lat, lon, method)
            val data = response.data
            val timings = data?.timings
            if (response.code == 200 && timings != null) {
                val resolvedTzId = data.meta?.timezone?.takeIf { it.isNotBlank() } ?: initialTzId
                if (appPrefs.customLat != null && resolvedTzId != appPrefs.customTimeZoneId) {
                    prefs.setCustomTimeZoneId(resolvedTzId)
                }
                val tz = PrayerCalculator.resolveTimeZone(resolvedTzId)
                val localCal = java.util.Calendar.getInstance(tz)
                val hijri = data.date?.hijri?.let {
                    "${it.day ?: ""} ${it.month?.en ?: ""} ${it.year ?: ""}".trim()
                }.orEmpty().ifBlank {
                    PrayerCalculator.approximateHijriDate(localCal)
                }
                val greg = PrayerCalculator.formatGregorianDate(tz, localCal.time)
                return@withContext PrayerCalculator.buildScheduleFromRawTimes(
                    cityName = displayCity,
                    hijriDate = hijri,
                    gregorianDate = greg,
                    fajr24 = timings.Fajr,
                    sunrise24 = timings.Sunrise,
                    dhuhr24 = timings.Dhuhr,
                    asr24 = timings.Asr,
                    maghrib24 = timings.Maghrib,
                    isha24 = timings.Isha,
                    source = "AlAdhan Live",
                    timeZoneId = tz.id,
                    nowCalendar = localCal
                )
            }
        } catch (_: Exception) {
            // Fall through to exact offline astronomical calculation
        }

        val tz = PrayerCalculator.resolveTimeZone(initialTzId)
        val localCal = java.util.Calendar.getInstance(tz)
        val offsetHours = tz.getOffset(localCal.timeInMillis) / 3_600_000.0
        PrayerCalculator.calculateLocalSchedule(
            cityName = displayCity,
            latitude = lat,
            longitude = lon,
            utcOffsetHours = offsetHours,
            method = method,
            timeZoneId = tz.id,
            nowOverride = localCal
        )
    }

    suspend fun fetchSurahAyahs(surahNumber: Int): Pair<List<Ayah>, Boolean> = withContext(Dispatchers.IO) {
        if (!AppSecurityGuard.isValidSurahNumber(surahNumber)) {
            AppSecurityGuard.recordSecurityEvent(SecurityEventType.INVALID_INPUT_BLOCKED)
            return@withContext emptyList<Ayah>() to true
        }
        try {
            val response = NetworkModule.alQuranApi.getSurahWithTranslation(surahNumber)
            val editions = response.data
            if (response.code == 200 && editions != null && editions.size >= 2) {
                val arabicAyahs = editions[0].ayahs.orEmpty()
                val engAyahs = editions[1].ayahs.orEmpty()
                val combined = arabicAyahs.mapIndexed { idx, ar ->
                    Ayah(
                        numberInSurah = ar.numberInSurah,
                        arabicText = ar.text,
                        englishText = engAyahs.getOrNull(idx)?.text.orEmpty()
                    )
                }
                if (combined.isNotEmpty()) {
                    return@withContext combined to false
                }
            }
        } catch (_: Exception) {
            // Fall back to bundled excerpts when offline
        }

        val bundled = QuranCatalog.bundledAyahs[surahNumber]
        if (bundled != null) {
            return@withContext bundled to true
        }
        emptyList<Ayah>() to true
    }
}
