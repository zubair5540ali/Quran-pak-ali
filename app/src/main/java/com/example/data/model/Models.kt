package com.example.data.model

import androidx.compose.ui.graphics.Color

data class Surah(
    val number: Int,
    val englishName: String,
    val englishTranslation: String,
    val arabicName: String,
    val revelationType: String,
    val ayahCount: Int,
    val juzStart: Int
)

data class Ayah(
    val numberInSurah: Int,
    val arabicText: String,
    val englishText: String
)

data class Reciter(
    val id: String,
    val name: String,
    val arabicName: String,
    val country: String,
    val style: String,
    val editionId: String,
    val audioBaseUrl: String,
    val accentColor: Color,
    val initials: String,
    val imageUrl: String? = null,
    val isPopular: Boolean = false,
    val isFeatured: Boolean = false
)

data class HadithBook(
    val id: String,
    val title: String,
    val arabicTitle: String,
    val author: String,
    val badge: String,
    val chaptersCount: Int,
    val hadithCount: Int,
    val coverColor: Color,
    val accentGold: Color,
    val chapters: List<HadithChapter>,
    val urduTitle: String = "",
    val apiSlug: String = id,
    val hasUrduEdition: Boolean = true,
    val isCompleteOfflineBundle: Boolean = false
)

data class HadithChapter(
    val number: Int,
    val title: String,
    val arabicTitle: String,
    val rangeLabel: String,
    val hadithCount: Int,
    val hadiths: List<HadithItem>,
    val firstNumber: Int = 0,
    val lastNumber: Int = 0
)

data class HadithGrade(
    val scholar: String,
    val grade: String
)

data class HadithItem(
    val number: String,
    val bookId: String,
    val narrator: String,
    val arabicText: String,
    val englishText: String,
    val grade: String,
    val chapterNumber: Int = 1,
    val urduText: String = "",
    val reference: String = "",
    val grades: List<HadithGrade> = emptyList()
)

data class RecentHadithEntry(
    val bookmarkId: String,
    val bookId: String,
    val bookTitle: String,
    val chapterNumber: Int,
    val chapterTitle: String,
    val number: String,
    val arabicPreview: String,
    val urduPreview: String,
    val englishPreview: String,
    val readAt: Long = System.currentTimeMillis()
)

sealed interface HadithChapterLoadState {
    data object Idle : HadithChapterLoadState
    data object Loading : HadithChapterLoadState
    data class Ready(
        val bookId: String,
        val chapterNumber: Int,
        val hadiths: List<HadithItem>,
        val isComplete: Boolean,
        val isFromOfflineCache: Boolean,
        val sourceNotice: String? = null
    ) : HadithChapterLoadState
    data class Error(val message: String) : HadithChapterLoadState
}

data class CityLocation(
    val id: String,
    val name: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val utcOffsetHours: Double,
    val defaultMethod: Int = 1, // 1 = Karachi, 2 = ISNA, 3 = MWL, 4 = Umm al-Qura
    val timeZoneId: String = "UTC"
)

data class PrayerEntry(
    val name: String,
    val arabicName: String,
    val time24: String,
    val time12: String,
    val isNext: Boolean = false,
    val isCurrent: Boolean = false
)

data class PrayerSchedule(
    val cityName: String,
    val hijriDate: String,
    val gregorianDate: String,
    val prayers: List<PrayerEntry>,
    val nextPrayer: PrayerEntry,
    val currentPrayerLabel: String,
    val countdownText: String,
    val progressFraction: Float,
    val isFriday: Boolean,
    val source: String, // "AlAdhan Live" or "Astronomical"
    val localTimeText: String = "",
    val timeZoneId: String = "UTC"
)

data class ListeningDay(
    val label: String,
    val dateKey: String,
    val listeningMinutes: Int,
    val readingMinutes: Int,
    val isToday: Boolean
)

data class DhikrPhrase(
    val id: String,
    val transliteration: String,
    val arabic: String,
    val meaning: String,
    val target: Int
)

data class AudioPlaybackState(
    val currentSurah: Surah? = null,
    val currentReciter: Reciter? = null,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val isMiniPlayerVisible: Boolean = false,
    val currentPositionMs: Long = 0L,
    val durationMs: Long = 0L,
    val repeatEnabled: Boolean = false,
    val errorMessage: String? = null
)

data class AppPreferences(
    val themeMode: String = "System", // "Night", "Day", or "System"
    val language: String = "English",
    val audioQuality: String = "Standard", // "Standard" or "High (Studio HD)"
    val selectedCityId: String = "raiwind",
    val customLat: Double? = null,
    val customLon: Double? = null,
    val customCityName: String? = null,
    val customTimeZoneId: String? = null,
    val calculationMethod: Int = 1,
    val lastSurahNumber: Int = 2,
    val lastReciterId: String = "alafasy",
    val lastAyahNumber: Int = 1,
    val surahRemindersEnabled: Boolean = true,
    val fridayKahfReminder: Boolean = true,
    val fajrAlarmEnabled: Boolean = false,
    val dhuhrAlarmEnabled: Boolean = false,
    val asrAlarmEnabled: Boolean = false,
    val maghribAlarmEnabled: Boolean = false,
    val ishaAlarmEnabled: Boolean = false,
    val dailyGoalMinutes: Int = 20,
    val dhikrCountToday: Int = 0,
    val selectedDhikrId: String = "subhanallah",
    val tasbeehUnlockCount: Int = 0,
    val tasbeehUnlockCompleted: Boolean = false,
    val lastCompletedDhikrIndex: Int = -1,
    val dhikrUnlockSoundEnabled: Boolean = true,
    val mushafLastPage: Int = 1,
    val mushafLastSurah: Int = 1,
    val mushafLastAyah: Int = 1,
    val mushafShowUrdu: Boolean = true,
    val mushafFontScale: Float = 1.0f,
    val namazCompletedSteps: Set<Int> = emptySet(),
    val aiPreferredLanguage: String = "AUTO",
    val aiBeginnerMode: Boolean = false,
    val aiTtsSpeed: Float = 1.0f,
    val aiTtsVoiceGender: String = "AUTO", // "AUTO", "MALE", "FEMALE"
    val dailyKnowledgeReminderEnabled: Boolean = false,
    val dailyLearningStreak: Int = 0,
    val dailyLearningLastDateKey: String = ""
) {
    fun isPrayerAlarmEnabled(prayerName: String): Boolean = when (prayerName) {
        "Fajr" -> fajrAlarmEnabled
        "Dhuhr", "Jumu'ah" -> dhuhrAlarmEnabled
        "Asr" -> asrAlarmEnabled
        "Maghrib" -> maghribAlarmEnabled
        "Isha" -> ishaAlarmEnabled
        else -> false
    }

    val enabledAlarmCount: Int
        get() = listOf(
            fajrAlarmEnabled,
            dhuhrAlarmEnabled,
            asrAlarmEnabled,
            maghribAlarmEnabled,
            ishaAlarmEnabled
        ).count { it }
}

sealed class ReaderUiState {
    data object Loading : ReaderUiState()
    data class Success(
        val surah: Surah,
        val ayahs: List<Ayah>,
        val isFromCacheOrBundled: Boolean = false
    ) : ReaderUiState()
    data class Error(val message: String) : ReaderUiState()
}

data class TermsSection(
    val number: Int,
    val title: String,
    val intro: String,
    val bullets: List<String> = emptyList()
)

data class AllahName(
    val number: Int,
    val arabic: String,
    val transliteration: String,
    val meaning: String,
    val urduMeaning: String,
    val description: String
)

data class MushafSurah(
    val number: Int,
    val englishName: String,
    val translation: String,
    val arabicName: String,
    val revelationType: String,
    val ayahCount: Int,
    val startPage: Int,
    val startJuz: Int
)

data class MushafAyah(
    val surahNumber: Int,
    val ayahNumber: Int,
    val page: Int,
    val juz: Int,
    val arabicText: String,
    val urduText: String
) {
    val key: String get() = "${surahNumber}_${ayahNumber}"
}

data class MushafJuz(
    val number: Int,
    val arabicLabel: String,
    val startPage: Int,
    val startSurahNumber: Int,
    val startSurahName: String,
    val startAyahNumber: Int
)

data class MushafBookData(
    val source: String,
    val surahs: List<MushafSurah>,
    val juzList: List<MushafJuz>,
    val pages: Map<Int, List<MushafAyah>>,
    val totalPages: Int = 604
)

sealed interface MushafUiState {
    data object Loading : MushafUiState
    data class Ready(val book: MushafBookData) : MushafUiState
    data class Error(val message: String) : MushafUiState
}


