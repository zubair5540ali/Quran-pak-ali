package com.example.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.local.IslamicLibraryCatalog
import com.example.data.local.PreferencesStore
import com.example.utils.PrayerCalculator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class PrayerBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED &&
            action != Intent.ACTION_TIME_CHANGED &&
            action != Intent.ACTION_TIMEZONE_CHANGED
        ) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = PreferencesStore(context.applicationContext).preferences.first()
                if (prefs.dailyKnowledgeReminderEnabled) {
                    DailyKnowledgeReminderReceiver.setDailyReminder(context.applicationContext, true)
                }
                if (prefs.enabledAlarmCount == 0) return@launch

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
                PrayerAlarmScheduler.syncAllAlarms(
                    context = context.applicationContext,
                    schedule = schedule,
                    preferences = prefs
                )
            } finally {
                pendingResult.finish()
            }
        }
    }
}
