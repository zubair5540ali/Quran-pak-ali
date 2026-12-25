package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppPreferences
import com.example.ui.tasbeeh.RotatingDhikrCatalog
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sakinahDataStore by preferencesDataStore(name = "sakinah_preferences")

class PreferencesStore(private val context: Context) {

    private object Keys {
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val LANGUAGE = stringPreferencesKey("language")
        val AUDIO_QUALITY = stringPreferencesKey("audio_quality")
        val SELECTED_CITY_ID = stringPreferencesKey("selected_city_id")
        val CUSTOM_LAT = doublePreferencesKey("custom_lat")
        val CUSTOM_LON = doublePreferencesKey("custom_lon")
        val CUSTOM_CITY_NAME = stringPreferencesKey("custom_city_name")
        val CUSTOM_TIME_ZONE_ID = stringPreferencesKey("custom_time_zone_id")
        val CALCULATION_METHOD = intPreferencesKey("calculation_method")
        val LAST_SURAH_NUMBER = intPreferencesKey("last_surah_number")
        val LAST_RECITER_ID = stringPreferencesKey("last_reciter_id")
        val LAST_AYAH_NUMBER = intPreferencesKey("last_ayah_number")
        val SURAH_REMINDERS = booleanPreferencesKey("surah_reminders")
        val FRIDAY_KAHF_REMINDER = booleanPreferencesKey("friday_kahf_reminder")
        val FAJR_ALARM = booleanPreferencesKey("fajr_alarm_enabled")
        val DHUHR_ALARM = booleanPreferencesKey("dhuhr_alarm_enabled")
        val ASR_ALARM = booleanPreferencesKey("asr_alarm_enabled")
        val MAGHRIB_ALARM = booleanPreferencesKey("maghrib_alarm_enabled")
        val ISHA_ALARM = booleanPreferencesKey("isha_alarm_enabled")
        val DAILY_GOAL_MINUTES = intPreferencesKey("daily_goal_minutes")
        val DHIKR_COUNT_TODAY = intPreferencesKey("dhikr_count_today")
        val SELECTED_DHIKR_ID = stringPreferencesKey("selected_dhikr_id")
        val TASBEEH_UNLOCK_COUNT = intPreferencesKey("tasbeeh_unlock_count")
        val TASBEEH_UNLOCK_COMPLETED = booleanPreferencesKey("tasbeeh_unlock_completed")
        val LAST_COMPLETED_DHIKR_INDEX = intPreferencesKey("last_completed_dhikr_index")
        val DHIKR_UNLOCK_SOUND_ENABLED = booleanPreferencesKey("dhikr_unlock_sound_enabled")
        val MUSHAF_LAST_PAGE = intPreferencesKey("mushaf_last_page")
        val MUSHAF_LAST_SURAH = intPreferencesKey("mushaf_last_surah")
        val MUSHAF_LAST_AYAH = intPreferencesKey("mushaf_last_ayah")
        val MUSHAF_SHOW_URDU = booleanPreferencesKey("mushaf_show_urdu")
        val MUSHAF_FONT_SCALE = floatPreferencesKey("mushaf_font_scale")
        val NAMAZ_COMPLETED_STEPS = stringPreferencesKey("namaz_completed_steps")
        val AI_PREFERRED_LANGUAGE = stringPreferencesKey("ai_preferred_language")
        val AI_BEGINNER_MODE = booleanPreferencesKey("ai_beginner_mode")
        val AI_TTS_SPEED = floatPreferencesKey("ai_tts_speed")
        val AI_TTS_VOICE_GENDER = stringPreferencesKey("ai_tts_voice_gender")
        val DAILY_KNOWLEDGE_REMINDER = booleanPreferencesKey("daily_knowledge_reminder")
        val DAILY_LEARNING_STREAK = intPreferencesKey("daily_learning_streak")
        val DAILY_LEARNING_LAST_DATE = stringPreferencesKey("daily_learning_last_date")
    }

    val preferences: Flow<AppPreferences> = context.sakinahDataStore.data.map { prefs ->
        val resolvedThemeMode = prefs[Keys.THEME_MODE] ?: when (prefs[Keys.DARK_THEME]) {
            false -> "Day"
            true -> "Night"
            null -> "System"
        }
        AppPreferences(
            themeMode = resolvedThemeMode,
            language = prefs[Keys.LANGUAGE] ?: "English",
            audioQuality = prefs[Keys.AUDIO_QUALITY] ?: "Standard",
            selectedCityId = prefs[Keys.SELECTED_CITY_ID] ?: "raiwind",
            customLat = prefs[Keys.CUSTOM_LAT],
            customLon = prefs[Keys.CUSTOM_LON],
            customCityName = prefs[Keys.CUSTOM_CITY_NAME],
            customTimeZoneId = prefs[Keys.CUSTOM_TIME_ZONE_ID],
            calculationMethod = prefs[Keys.CALCULATION_METHOD] ?: 1,
            lastSurahNumber = prefs[Keys.LAST_SURAH_NUMBER] ?: 2,
            lastReciterId = prefs[Keys.LAST_RECITER_ID] ?: "alafasy",
            lastAyahNumber = prefs[Keys.LAST_AYAH_NUMBER] ?: 1,
            surahRemindersEnabled = prefs[Keys.SURAH_REMINDERS] ?: true,
            fridayKahfReminder = prefs[Keys.FRIDAY_KAHF_REMINDER] ?: true,
            fajrAlarmEnabled = prefs[Keys.FAJR_ALARM] ?: false,
            dhuhrAlarmEnabled = prefs[Keys.DHUHR_ALARM] ?: false,
            asrAlarmEnabled = prefs[Keys.ASR_ALARM] ?: false,
            maghribAlarmEnabled = prefs[Keys.MAGHRIB_ALARM] ?: false,
            ishaAlarmEnabled = prefs[Keys.ISHA_ALARM] ?: false,
            dailyGoalMinutes = prefs[Keys.DAILY_GOAL_MINUTES] ?: 20,
            dhikrCountToday = prefs[Keys.DHIKR_COUNT_TODAY] ?: 0,
            selectedDhikrId = prefs[Keys.SELECTED_DHIKR_ID] ?: "subhanallah",
            tasbeehUnlockCount = (prefs[Keys.TASBEEH_UNLOCK_COUNT] ?: 0).coerceIn(0, 7),
            tasbeehUnlockCompleted = prefs[Keys.TASBEEH_UNLOCK_COMPLETED] ?: false,
            lastCompletedDhikrIndex = (prefs[Keys.LAST_COMPLETED_DHIKR_INDEX] ?: -1)
                .coerceIn(-1, RotatingDhikrCatalog.TOTAL_COUNT - 1),
            dhikrUnlockSoundEnabled = prefs[Keys.DHIKR_UNLOCK_SOUND_ENABLED] ?: true,
            mushafLastPage = (prefs[Keys.MUSHAF_LAST_PAGE] ?: 1).coerceIn(1, 604),
            mushafLastSurah = (prefs[Keys.MUSHAF_LAST_SURAH] ?: 1).coerceIn(1, 114),
            mushafLastAyah = (prefs[Keys.MUSHAF_LAST_AYAH] ?: 1).coerceAtLeast(1),
            mushafShowUrdu = prefs[Keys.MUSHAF_SHOW_URDU] ?: true,
            mushafFontScale = (prefs[Keys.MUSHAF_FONT_SCALE] ?: 1.0f).coerceIn(0.85f, 1.35f),
            namazCompletedSteps = prefs[Keys.NAMAZ_COMPLETED_STEPS]
                ?.split(",")
                ?.mapNotNull { it.toIntOrNull() }
                ?.toSet()
                ?: emptySet(),
            aiPreferredLanguage = prefs[Keys.AI_PREFERRED_LANGUAGE] ?: "AUTO",
            aiBeginnerMode = prefs[Keys.AI_BEGINNER_MODE] ?: false,
            aiTtsSpeed = (prefs[Keys.AI_TTS_SPEED] ?: 1.0f).coerceIn(0.6f, 1.75f),
            aiTtsVoiceGender = prefs[Keys.AI_TTS_VOICE_GENDER] ?: "AUTO",
            dailyKnowledgeReminderEnabled = prefs[Keys.DAILY_KNOWLEDGE_REMINDER] ?: false,
            dailyLearningStreak = (prefs[Keys.DAILY_LEARNING_STREAK] ?: 0).coerceAtLeast(0),
            dailyLearningLastDateKey = prefs[Keys.DAILY_LEARNING_LAST_DATE] ?: ""
        )
    }

    suspend fun setThemeMode(mode: String) {
        context.sakinahDataStore.edit {
            it[Keys.THEME_MODE] = mode
            if (mode == "Night") it[Keys.DARK_THEME] = true
            else if (mode == "Day") it[Keys.DARK_THEME] = false
        }
    }

    suspend fun setLanguage(language: String) {
        context.sakinahDataStore.edit { it[Keys.LANGUAGE] = language }
    }

    suspend fun setAudioQuality(quality: String) {
        context.sakinahDataStore.edit { it[Keys.AUDIO_QUALITY] = quality }
    }

    suspend fun setSelectedCity(cityId: String, defaultMethod: Int? = null) {
        context.sakinahDataStore.edit {
            it[Keys.SELECTED_CITY_ID] = cityId
            it.remove(Keys.CUSTOM_LAT)
            it.remove(Keys.CUSTOM_LON)
            it.remove(Keys.CUSTOM_CITY_NAME)
            it.remove(Keys.CUSTOM_TIME_ZONE_ID)
            if (defaultMethod != null) {
                it[Keys.CALCULATION_METHOD] = defaultMethod
            }
        }
    }

    suspend fun setCustomLocation(name: String, lat: Double, lon: Double, timeZoneId: String? = null) {
        context.sakinahDataStore.edit {
            it[Keys.CUSTOM_CITY_NAME] = name
            it[Keys.CUSTOM_LAT] = lat
            it[Keys.CUSTOM_LON] = lon
            if (!timeZoneId.isNullOrBlank()) {
                it[Keys.CUSTOM_TIME_ZONE_ID] = timeZoneId
            } else {
                it.remove(Keys.CUSTOM_TIME_ZONE_ID)
            }
        }
    }

    suspend fun setCustomTimeZoneId(timeZoneId: String) {
        context.sakinahDataStore.edit { it[Keys.CUSTOM_TIME_ZONE_ID] = timeZoneId }
    }

    suspend fun setCalculationMethod(method: Int) {
        context.sakinahDataStore.edit { it[Keys.CALCULATION_METHOD] = method }
    }

    suspend fun setLastPlayback(surahNumber: Int, reciterId: String, ayahNumber: Int = 1) {
        context.sakinahDataStore.edit {
            it[Keys.LAST_SURAH_NUMBER] = surahNumber
            it[Keys.LAST_RECITER_ID] = reciterId
            it[Keys.LAST_AYAH_NUMBER] = ayahNumber
        }
    }

    suspend fun setSurahReminders(enabled: Boolean) {
        context.sakinahDataStore.edit { it[Keys.SURAH_REMINDERS] = enabled }
    }

    suspend fun setFridayKahfReminder(enabled: Boolean) {
        context.sakinahDataStore.edit { it[Keys.FRIDAY_KAHF_REMINDER] = enabled }
    }

    suspend fun setPrayerAlarmEnabled(prayerName: String, enabled: Boolean) {
        context.sakinahDataStore.edit {
            when (prayerName) {
                "Fajr" -> it[Keys.FAJR_ALARM] = enabled
                "Dhuhr", "Jumu'ah" -> it[Keys.DHUHR_ALARM] = enabled
                "Asr" -> it[Keys.ASR_ALARM] = enabled
                "Maghrib" -> it[Keys.MAGHRIB_ALARM] = enabled
                "Isha" -> it[Keys.ISHA_ALARM] = enabled
            }
        }
    }

    suspend fun setAllPrayerAlarms(enabled: Boolean) {
        context.sakinahDataStore.edit {
            it[Keys.FAJR_ALARM] = enabled
            it[Keys.DHUHR_ALARM] = enabled
            it[Keys.ASR_ALARM] = enabled
            it[Keys.MAGHRIB_ALARM] = enabled
            it[Keys.ISHA_ALARM] = enabled
        }
    }

    suspend fun setDailyGoalMinutes(minutes: Int) {
        context.sakinahDataStore.edit { it[Keys.DAILY_GOAL_MINUTES] = minutes }
    }

    suspend fun setDhikrCount(count: Int) {
        context.sakinahDataStore.edit { it[Keys.DHIKR_COUNT_TODAY] = count }
    }

    suspend fun setSelectedDhikr(dhikrId: String) {
        context.sakinahDataStore.edit { it[Keys.SELECTED_DHIKR_ID] = dhikrId }
    }

    suspend fun setTasbeehUnlockCount(count: Int) {
        context.sakinahDataStore.edit {
            it[Keys.TASBEEH_UNLOCK_COUNT] = count.coerceIn(0, 7)
        }
    }

    suspend fun setTasbeehUnlockCompleted(completed: Boolean) {
        context.sakinahDataStore.edit {
            it[Keys.TASBEEH_UNLOCK_COMPLETED] = completed
            if (completed) it[Keys.TASBEEH_UNLOCK_COUNT] = 7
        }
    }

    suspend fun resetTasbeehUnlock() {
        context.sakinahDataStore.edit {
            it[Keys.TASBEEH_UNLOCK_COUNT] = 0
            it[Keys.TASBEEH_UNLOCK_COMPLETED] = false
        }
    }

    suspend fun setLastCompletedDhikrIndex(index: Int) {
        val safeIndex = index.coerceIn(0, RotatingDhikrCatalog.TOTAL_COUNT - 1)
        context.sakinahDataStore.edit {
            it[Keys.LAST_COMPLETED_DHIKR_INDEX] = safeIndex
            it[Keys.TASBEEH_UNLOCK_COUNT] = 7
            it[Keys.TASBEEH_UNLOCK_COMPLETED] = true
        }
    }

    suspend fun setDhikrUnlockSoundEnabled(enabled: Boolean) {
        context.sakinahDataStore.edit {
            it[Keys.DHIKR_UNLOCK_SOUND_ENABLED] = enabled
        }
    }

    suspend fun setMushafLastPosition(page: Int, surah: Int, ayah: Int) {
        context.sakinahDataStore.edit {
            it[Keys.MUSHAF_LAST_PAGE] = page.coerceIn(1, 604)
            it[Keys.MUSHAF_LAST_SURAH] = surah.coerceIn(1, 114)
            it[Keys.MUSHAF_LAST_AYAH] = ayah.coerceAtLeast(1)
        }
    }

    suspend fun setMushafShowUrdu(show: Boolean) {
        context.sakinahDataStore.edit { it[Keys.MUSHAF_SHOW_URDU] = show }
    }

    suspend fun setMushafFontScale(scale: Float) {
        context.sakinahDataStore.edit { it[Keys.MUSHAF_FONT_SCALE] = scale.coerceIn(0.85f, 1.35f) }
    }

    suspend fun toggleNamazStepCompleted(stepNumber: Int) {
        context.sakinahDataStore.edit { prefs ->
            val current = prefs[Keys.NAMAZ_COMPLETED_STEPS]
                ?.split(",")
                ?.mapNotNull { it.toIntOrNull() }
                ?.toMutableSet()
                ?: mutableSetOf()
            if (!current.add(stepNumber)) {
                current.remove(stepNumber)
            }
            prefs[Keys.NAMAZ_COMPLETED_STEPS] = current.sorted().joinToString(",")
        }
    }

    suspend fun setAiPreferredLanguage(languageCode: String) {
        context.sakinahDataStore.edit {
            it[Keys.AI_PREFERRED_LANGUAGE] = languageCode.trim().ifBlank { "AUTO" }
        }
    }

    suspend fun setAiBeginnerMode(enabled: Boolean) {
        context.sakinahDataStore.edit {
            it[Keys.AI_BEGINNER_MODE] = enabled
        }
    }

    suspend fun setAiTtsSpeed(speed: Float) {
        context.sakinahDataStore.edit {
            it[Keys.AI_TTS_SPEED] = speed.coerceIn(0.6f, 1.75f)
        }
    }

    suspend fun setAiTtsVoiceGender(gender: String) {
        val safe = if (gender in setOf("AUTO", "MALE", "FEMALE")) gender else "AUTO"
        context.sakinahDataStore.edit {
            it[Keys.AI_TTS_VOICE_GENDER] = safe
        }
    }

    suspend fun setDailyKnowledgeReminderEnabled(enabled: Boolean) {
        context.sakinahDataStore.edit {
            it[Keys.DAILY_KNOWLEDGE_REMINDER] = enabled
        }
    }

    suspend fun recordDailyLearningCompletion(todayKey: String, yesterdayKey: String) {
        context.sakinahDataStore.edit { prefs ->
            val lastKey = prefs[Keys.DAILY_LEARNING_LAST_DATE].orEmpty()
            val currentStreak = (prefs[Keys.DAILY_LEARNING_STREAK] ?: 0).coerceAtLeast(0)
            if (lastKey == todayKey) return@edit
            val nextStreak = if (lastKey == yesterdayKey) currentStreak + 1 else 1
            prefs[Keys.DAILY_LEARNING_STREAK] = nextStreak
            prefs[Keys.DAILY_LEARNING_LAST_DATE] = todayKey
        }
    }
}
