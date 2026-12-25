package com.example.alarm

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import java.util.Calendar

private const val DAILY_KNOWLEDGE_CHANNEL_ID = "daily_islamic_knowledge_channel"
private const val DAILY_KNOWLEDGE_NOTIFICATION_ID = 9401
private const val DAILY_KNOWLEDGE_REQUEST_CODE = 9402

class DailyKnowledgeReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        ensureChannel(context)
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            DAILY_KNOWLEDGE_NOTIFICATION_ID,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, DAILY_KNOWLEDGE_CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Daily Islamic Knowledge")
            .setContentText("Read today's Quran Ayah, Authentic Hadith, Dua & Azkar.")
            .setContentIntent(contentIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        val nm = context.getSystemService(NotificationManager::class.java)
        nm?.notify(DAILY_KNOWLEDGE_NOTIFICATION_ID, notification)
    }

    companion object {
        private fun ensureChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val manager = context.getSystemService(NotificationManager::class.java) ?: return
                val channel = NotificationChannel(
                    DAILY_KNOWLEDGE_CHANNEL_ID,
                    "Daily Islamic Knowledge",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Gentle daily reminder for Quran Ayah, Hadith, Dua & Azkar"
                }
                manager.createNotificationChannel(channel)
            }
        }

        fun setDailyReminder(context: Context, enabled: Boolean) {
            val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
            val intent = Intent(context, DailyKnowledgeReminderReceiver::class.java)
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                DAILY_KNOWLEDGE_REQUEST_CODE,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            if (!enabled) {
                alarmManager.cancel(pendingIntent)
                return
            }
            ensureChannel(context)
            val triggerCal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 8)
                set(Calendar.MINUTE, 30)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                if (timeInMillis <= System.currentTimeMillis()) {
                    add(Calendar.DAY_OF_YEAR, 1)
                }
            }
            alarmManager.setInexactRepeating(
                AlarmManager.RTC_WAKEUP,
                triggerCal.timeInMillis,
                AlarmManager.INTERVAL_DAY,
                pendingIntent
            )
        }
    }
}
