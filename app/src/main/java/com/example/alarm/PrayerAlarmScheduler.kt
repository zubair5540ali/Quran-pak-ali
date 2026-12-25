package com.example.alarm

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.model.AppPreferences
import com.example.data.model.PrayerEntry
import com.example.data.model.PrayerSchedule
import com.example.utils.PrayerCalculator
import java.util.Calendar

object PrayerAlarmScheduler {

    const val CHANNEL_ID = "noor_prayer_alarms"
    const val CHANNEL_NAME = "Prayer Alarms"

    const val EXTRA_PRAYER_NAME = "extra_prayer_name"
    const val EXTRA_PRAYER_ARABIC = "extra_prayer_arabic"
    const val EXTRA_PRAYER_TIME_12 = "extra_prayer_time_12"
    const val EXTRA_CITY_NAME = "extra_city_name"
    const val EXTRA_TIME_ZONE_ID = "extra_time_zone_id"
    const val EXTRA_IS_TEST = "extra_is_test"

    private val PRAYER_KEYS = listOf("Fajr", "Dhuhr", "Asr", "Maghrib", "Isha")

    private fun requestCodeFor(prayerName: String): Int {
        return when (PrayerCalculator.canonicalPrayerKey(prayerName)) {
            "Fajr" -> 1101
            "Dhuhr" -> 1102
            "Asr" -> 1103
            "Maghrib" -> 1104
            "Isha" -> 1105
            else -> 1199
        }
    }

    fun ensureNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            if (manager.getNotificationChannel(CHANNEL_ID) != null) return

            val alarmSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Daily prayer alarms for Fajr, Dhuhr, Asr, Maghrib, and Isha"
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 500, 250, 500, 250, 500)
                setSound(alarmSound, audioAttributes)
                lockscreenVisibility = NotificationCompat.VISIBILITY_PUBLIC
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun scheduleAlarmForPrayer(
        context: Context,
        entry: PrayerEntry,
        cityName: String,
        timeZoneId: String,
        forceNextDay: Boolean = false
    ) {
        ensureNotificationChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val canonical = PrayerCalculator.canonicalPrayerKey(entry.name)
        val tz = PrayerCalculator.resolveTimeZone(timeZoneId)

        val parts = PrayerCalculator.cleanTime(entry.time24).split(":")
        val hour = parts.getOrNull(0)?.toIntOrNull() ?: return
        val minute = parts.getOrNull(1)?.toIntOrNull() ?: return

        val now = Calendar.getInstance(tz)
        val target = Calendar.getInstance(tz).apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (forceNextDay || target.timeInMillis <= now.timeInMillis + 5_000L) {
            target.add(Calendar.DAY_OF_YEAR, 1)
        }

        val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            putExtra(EXTRA_PRAYER_NAME, entry.name)
            putExtra(EXTRA_PRAYER_ARABIC, entry.arabicName)
            putExtra(EXTRA_PRAYER_TIME_12, entry.time12)
            putExtra(EXTRA_CITY_NAME, cityName)
            putExtra(EXTRA_TIME_ZONE_ID, tz.id)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCodeFor(canonical),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        target.timeInMillis,
                        pendingIntent
                    )
                } else {
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        target.timeInMillis,
                        pendingIntent
                    )
                }
            } else {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    target.timeInMillis,
                    pendingIntent
                )
            }
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                target.timeInMillis,
                pendingIntent
            )
        }
    }

    fun cancelAlarmForPrayer(context: Context, prayerName: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val canonical = PrayerCalculator.canonicalPrayerKey(prayerName)
        val intent = Intent(context, PrayerAlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCodeFor(canonical),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }

    fun syncAllAlarms(
        context: Context,
        schedule: PrayerSchedule,
        preferences: AppPreferences
    ) {
        PRAYER_KEYS.forEach { key ->
            val entry = schedule.prayers.firstOrNull {
                PrayerCalculator.canonicalPrayerKey(it.name) == key
            }
            if (preferences.isPrayerAlarmEnabled(key) && entry != null) {
                scheduleAlarmForPrayer(context, entry, schedule.cityName, schedule.timeZoneId)
            } else {
                cancelAlarmForPrayer(context, key)
            }
        }
    }

    fun sendNotificationNow(
        context: Context,
        prayerName: String,
        prayerArabic: String,
        prayerTime12: String,
        cityName: String,
        isTest: Boolean = false
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        ensureNotificationChannel(context)
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            requestCodeFor(prayerName),
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val alarmSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        val title = if (isTest) {
            "Prayer Alarm Active · $prayerName ($prayerArabic)"
        } else {
            "$prayerName Prayer Time ($prayerArabic)"
        }
        val message = if (isTest) {
            "Alarms are ready for $cityName. Next $prayerName is at $prayerTime12."
        } else {
            "It is now $prayerTime12 in $cityName. Hayya 'alas-Salah!"
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setSound(alarmSound)
            .setVibrate(longArrayOf(0, 500, 250, 500))
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .build()

        val notifId = if (isTest) 2299 else 2200 + requestCodeFor(prayerName)
        manager.notify(notifId, notification)
    }
}
