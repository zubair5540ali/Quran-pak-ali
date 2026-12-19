package com.example.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.local.IslamicLibraryCatalog
import com.example.data.local.PreferencesStore
import com.example.security.AppSecurityGuard
import com.example.security.SecurityEventType
import com.example.utils.PrayerCalculator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class PrayerAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val rawPrayerName = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_PRAYER_NAME) ?: return
        val prayerName = AppSecurityGuard.sanitizeUserInput(rawPrayerName, 20)
        if (!AppSecurityGuard.isValidPrayerName(prayerName)) {
            AppSecurityGuard.recordSecurityEvent(SecurityEventType.INVALID_INTENT_IGNORED)
            return
        }
        val prayerArabic = AppSecurityGuard.sanitizeUserInput(
            intent.getStringExtra(PrayerAlarmScheduler.EXTRA_PRAYER_ARABIC).orEmpty(),
            24
        )
        val prayerTime12 = AppSecurityGuard.sanitizeUserInput(
            intent.getStringExtra(PrayerAlarmScheduler.EXTRA_PRAYER_TIME_12).orEmpty(),
            16
        )
        val cityName = AppSecurityGuard.sanitizeUserInput(
            intent.getStringExtra(PrayerAlarmScheduler.EXTRA_CITY_NAME).orEmpty(),
            64
        )
        val isTest = intent.getBooleanExtra(PrayerAlarmScheduler.EXTRA_IS_TEST, false)

        PrayerAlarmScheduler.sendNotificationNow(
            context = context,
            prayerName = prayerName,
            prayerArabic = prayerArabic,
            prayerTime12 = prayerTime12,
            cityName = cityName,
            isTest = isTest
        )

        if (isTest) return

        // Reschedule the next day's alarm for this prayer automatically
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = PreferencesStore(context.applicationContext).preferences.first()
                if (prefs.isPrayerAlarmEnabled(prayerName)) {
                    val city = IslamicLibraryCatalog.cityById(prefs.selectedCityId)
                    val lat = prefs.customLat ?: city.latitude
                    val lon = prefs.customLon ?: city.longitude
                    val tzId = prefs.customTimeZoneId ?: city.timeZoneId
                    val name = prefs.customCityName ?: city.name
                    val schedule = PrayerCalculator.calculateLocalSchedule(
                        cityName = name,
                        latitude = lat,
                        longitude = lon,
                        utcOffsetHours = city.utcOffsetHours,
                        method = prefs.calculationMethod,
                        timeZoneId = tzId
                    )
                    val nextEntry = schedule.prayers.firstOrNull {
                        PrayerCalculator.canonicalPrayerKey(it.name) ==
                            PrayerCalculator.canonicalPrayerKey(prayerName)
                    }
                    if (nextEntry != null) {
                        PrayerAlarmScheduler.scheduleAlarmForPrayer(
                            context = context.applicationContext,
                            entry = nextEntry,
                            cityName = name,
                            timeZoneId = schedule.timeZoneId,
                            forceNextDay = true
                        )
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
