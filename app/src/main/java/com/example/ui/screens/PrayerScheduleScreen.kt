package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.LocationManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.model.AppPreferences
import com.example.data.model.PrayerSchedule
import com.example.ui.theme.AmiriFont
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.GoldText
import com.example.ui.theme.LocalSakinahColors
import com.example.ui.theme.SapphireBottom
import com.example.ui.theme.SapphireTop
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

@Composable
fun PrayerScheduleScreen(
    schedule: PrayerSchedule,
    preferences: AppPreferences,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onSelectMethod: (Int) -> Unit,
    onOpenCityPicker: () -> Unit,
    onUpdateGpsLocation: (String, Double, Double) -> Unit,
    onTogglePrayerAlarm: (String) -> Unit,
    onSetAllPrayerAlarms: (Boolean) -> Unit,
    onTestAlarm: () -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val extras = LocalSakinahColors.current

    var locationStatus by remember { mutableStateOf<String?>(null) }
    var pendingAlarmAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    val methods = listOf(
        1 to "Karachi",
        2 to "ISNA",
        3 to "MWL",
        4 to "Umm al-Qura"
    )

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            pendingAlarmAction?.invoke()
        } else {
            Toast.makeText(
                context,
                "Allow notifications so prayer alarms can ring on time.",
                Toast.LENGTH_LONG
            ).show()
        }
        pendingAlarmAction = null
    }

    val runWithNotificationPermission: (() -> Unit) -> Unit = { action ->
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) {
                action()
            } else {
                pendingAlarmAction = action
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            action()
        }
    }

    val fetchDeviceGps: () -> Unit = {
        try {
            val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
            val loc = lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                ?: lm.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                ?: lm.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER)
            if (loc != null) {
                locationStatus = "Finding city name..."
                scope.launch {
                    val resolvedName = withContext(Dispatchers.IO) {
                        runCatching {
                            @Suppress("DEPRECATION")
                            val list = Geocoder(context, Locale.ENGLISH)
                                .getFromLocation(loc.latitude, loc.longitude, 1)
                            val addr = list?.firstOrNull()
                            addr?.locality ?: addr?.subAdminArea ?: addr?.adminArea
                        }.getOrNull()
                    } ?: "GPS Location"
                    onUpdateGpsLocation(resolvedName, loc.latitude, loc.longitude)
                    locationStatus = "Updated via GPS: $resolvedName"
                }
            } else {
                locationStatus = "GPS signal unavailable — pick city manually"
            }
        } catch (_: SecurityException) {
            locationStatus = "Location permission needed for GPS"
        }
    }

    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            fetchDeviceGps()
        } else {
            locationStatus = "Using selected city: ${schedule.cityName}"
        }
    }

    val enabledCount = preferences.enabledAlarmCount
    val allEnabled = enabledCount == 5

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = contentPadding.calculateTopPadding() + 8.dp,
            bottom = contentPadding.calculateBottomPadding() + 28.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Top Header Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("schedule_back")) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                Text(
                    text = "Prayer Schedule",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                IconButton(onClick = onRefresh, modifier = Modifier.testTag("schedule_refresh")) {
                    if (isRefreshing) {
                        CircularProgressIndicator(
                            color = extras.gold,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Refresh timings",
                            tint = extras.gold
                        )
                    }
                }
            }
        }

        // Location, Date & Live Time Hero Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = SapphireBottom,
                border = BorderStroke(1.dp, Color(0xFF2B3F72).copy(alpha = 0.7f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(SapphireTop, SapphireBottom)))
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                onClick = onOpenCityPicker,
                                shape = RoundedCornerShape(50),
                                color = Color.White.copy(alpha = 0.14f),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("schedule_city_chip")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Rounded.LocationOn, null, tint = GoldText, modifier = Modifier.size(16.dp))
                                    Text(
                                        text = schedule.cityName,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Surface(
                                onClick = {
                                    val hasPerm = ContextCompat.checkSelfPermission(
                                        context, Manifest.permission.ACCESS_FINE_LOCATION
                                    ) == PackageManager.PERMISSION_GRANTED ||
                                        ContextCompat.checkSelfPermission(
                                            context, Manifest.permission.ACCESS_COARSE_LOCATION
                                        ) == PackageManager.PERMISSION_GRANTED
                                    if (hasPerm) {
                                        fetchDeviceGps()
                                    } else {
                                        locationLauncher.launch(
                                            arrayOf(
                                                Manifest.permission.ACCESS_FINE_LOCATION,
                                                Manifest.permission.ACCESS_COARSE_LOCATION
                                            )
                                        )
                                    }
                                },
                                shape = RoundedCornerShape(50),
                                color = GoldText.copy(alpha = 0.18f),
                                border = BorderStroke(1.dp, GoldText.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("schedule_gps_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Rounded.MyLocation, "Use GPS", tint = GoldText, modifier = Modifier.size(14.dp))
                                    Text("GPS", style = MaterialTheme.typography.labelMedium, color = GoldText, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        Text(
                            text = schedule.source,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF9EE8C8)
                        )
                    }

                    if (locationStatus != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = locationStatus.orEmpty(),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF9EE8C8)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = schedule.hijriDate,
                        style = MaterialTheme.typography.headlineMedium,
                        color = GoldText
                    )
                    Text(
                        text = schedule.gregorianDate,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                    if (schedule.localTimeText.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.7f),
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Local time: ${schedule.localTimeText} (${schedule.timeZoneId.substringAfterLast('/')})",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.78f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Next: ${schedule.nextPrayer.name} at ${schedule.nextPrayer.time12} · in ${schedule.countdownText}",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // 5 Prayer Alarms Control Bar
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("prayer_alarms_summary_card"),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, if (enabledCount > 0) extras.gold.copy(alpha = 0.45f) else extras.cardBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(if (enabledCount > 0) extras.goldSoft else MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (enabledCount > 0) Icons.Rounded.NotificationsActive else Icons.Outlined.NotificationsOff,
                            contentDescription = "Prayer alarms",
                            tint = if (enabledCount > 0) extras.gold else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "5 Prayer Alarms",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "$enabledCount of 5 daily alarms active",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (enabledCount > 0) extras.emerald else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        onClick = {
                            runWithNotificationPermission {
                                onTestAlarm()
                                Toast.makeText(context, "Test alarm notification sent", Toast.LENGTH_SHORT).show()
                            }
                        },
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("test_alarm_button")
                    ) {
                        Text(
                            text = "Test",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        onClick = {
                            val nextState = !allEnabled
                            if (nextState) {
                                runWithNotificationPermission {
                                    onSetAllPrayerAlarms(true)
                                    Toast.makeText(context, "All 5 prayer alarms enabled", Toast.LENGTH_SHORT).show()
                                }
                            } else {
                                onSetAllPrayerAlarms(false)
                                Toast.makeText(context, "All prayer alarms turned off", Toast.LENGTH_SHORT).show()
                            }
                        },
                        shape = RoundedCornerShape(50),
                        color = if (allEnabled) extras.gold else extras.goldSoft,
                        border = BorderStroke(1.dp, extras.gold.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("toggle_all_alarms_button")
                    ) {
                        Text(
                            text = if (allEnabled) "All On" else "Enable All",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (allEnabled) MaterialTheme.colorScheme.onPrimary else extras.gold,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }

        // Calculation Method Selector
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Calculation Method",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(methods, key = { it.first }) { (id, label) ->
                        val active = preferences.calculationMethod == id
                        Surface(
                            onClick = { onSelectMethod(id) },
                            shape = RoundedCornerShape(50),
                            color = if (active) extras.goldSoft else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, if (active) extras.gold else extras.cardBorder),
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) extras.gold else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                            )
                        }
                    }
                }
            }
        }

        // Prayer Rows with per-prayer Alarm Toggle for the 5 obligatory prayers
        items(schedule.prayers, key = { it.name }) { prayer ->
            val icon = when (prayer.name) {
                "Fajr", "Sunrise", "Maghrib" -> Icons.Rounded.WbTwilight
                "Dhuhr", "Jumu'ah", "Asr" -> Icons.Rounded.WbSunny
                else -> Icons.Rounded.Bedtime
            }
            val supportsAlarm = prayer.name != "Sunrise"
            val alarmOn = supportsAlarm && preferences.isPrayerAlarmEnabled(prayer.name)

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = if (prayer.isNext) extras.goldSoft.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, if (prayer.isNext) extras.gold else extras.cardBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(if (prayer.isNext) extras.gold else MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = prayer.name,
                            tint = if (prayer.isNext) MaterialTheme.colorScheme.onPrimary else extras.gold,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = prayer.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = if (prayer.isNext) FontWeight.Bold else FontWeight.SemiBold
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = prayer.arabicName,
                                fontFamily = AmiriFont,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (alarmOn) {
                                Text(
                                    text = "● Alarm ON",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldBright,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    Text(
                        text = prayer.time12,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (prayer.isNext) extras.gold else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(end = if (supportsAlarm) 4.dp else 12.dp)
                    )
                    if (supportsAlarm) {
                        IconButton(
                            onClick = {
                                if (!alarmOn) {
                                    runWithNotificationPermission {
                                        onTogglePrayerAlarm(prayer.name)
                                        Toast.makeText(
                                            context,
                                            "${prayer.name} alarm set for ${prayer.time12}",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                } else {
                                    onTogglePrayerAlarm(prayer.name)
                                    Toast.makeText(
                                        context,
                                        "${prayer.name} alarm turned off",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            },
                            modifier = Modifier.testTag("alarm_toggle_${prayer.name.lowercase().replace("'", "")}")
                        ) {
                            Icon(
                                imageVector = if (alarmOn) Icons.Rounded.NotificationsActive else Icons.Outlined.NotificationsOff,
                                contentDescription = if (alarmOn) "Disable ${prayer.name} alarm" else "Enable ${prayer.name} alarm",
                                tint = if (alarmOn) extras.gold else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
