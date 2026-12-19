package com.example.utils

import com.example.data.model.PrayerEntry
import com.example.data.model.PrayerSchedule
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

object PrayerCalculator {
    private const val KAABA_LAT = 21.422487
    private const val KAABA_LON = 39.826206

    /**
     * Exact great-circle initial bearing from (latitude, longitude) to the Kaaba in Makkah.
     * Returns degrees clockwise from true North [0, 360).
     */
    fun calculateQiblaBearing(latitude: Double, longitude: Double): Double {
        val lat1 = Math.toRadians(latitude)
        val lat2 = Math.toRadians(KAABA_LAT)
        val dLon = Math.toRadians(KAABA_LON - longitude)
        val y = sin(dLon) * cos(lat2)
        val x = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(dLon)
        val bearing = Math.toDegrees(atan2(y, x))
        return (bearing + 360.0) % 360.0
    }

    /**
     * Great-circle distance in kilometers to Makkah.
     */
    fun distanceToKaabaKm(latitude: Double, longitude: Double): Int {
        val earthRadiusKm = 6371.0
        val dLat = Math.toRadians(KAABA_LAT - latitude)
        val dLon = Math.toRadians(KAABA_LON - longitude)
        val lat1 = Math.toRadians(latitude)
        val lat2 = Math.toRadians(KAABA_LAT)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(lat1) * cos(lat2) * sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(kotlin.math.sqrt(a), kotlin.math.sqrt(1 - a))
        return (earthRadiusKm * c).toInt()
    }

    fun resolveTimeZone(timeZoneId: String?): TimeZone {
        if (timeZoneId.isNullOrBlank()) return TimeZone.getDefault()
        val tz = TimeZone.getTimeZone(timeZoneId)
        return if (tz.id == "GMT" && timeZoneId != "GMT" && timeZoneId != "UTC") {
            TimeZone.getDefault()
        } else {
            tz
        }
    }

    fun formatLocalTime(tz: TimeZone, date: Date = Date()): String {
        return SimpleDateFormat("h:mm a", Locale.ENGLISH).apply {
            timeZone = tz
        }.format(date)
    }

    fun formatGregorianDate(tz: TimeZone, date: Date = Date()): String {
        return SimpleDateFormat("EEE, dd MMM yyyy", Locale.ENGLISH).apply {
            timeZone = tz
        }.format(date)
    }

    /**
     * Builds a complete PrayerSchedule from raw "HH:mm" strings (from AlAdhan API or local solver),
     * strictly evaluated in the selected location's timezone.
     */
    fun buildScheduleFromRawTimes(
        cityName: String,
        hijriDate: String,
        gregorianDate: String,
        fajr24: String,
        sunrise24: String,
        dhuhr24: String,
        asr24: String,
        maghrib24: String,
        isha24: String,
        source: String,
        timeZoneId: String = TimeZone.getDefault().id,
        nowCalendar: Calendar? = null
    ): PrayerSchedule {
        val tz = resolveTimeZone(timeZoneId)
        val localCal = nowCalendar ?: Calendar.getInstance(tz)
        val isFriday = localCal.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY
        val dhuhrTitle = if (isFriday) "Jumu'ah" else "Dhuhr"
        val dhuhrArabic = if (isFriday) "الجمعة" else "الظهر"

        val baseList = listOf(
            PrayerEntry("Fajr", "الفجر", cleanTime(fajr24), to12Hour(cleanTime(fajr24))),
            PrayerEntry("Sunrise", "الشروق", cleanTime(sunrise24), to12Hour(cleanTime(sunrise24))),
            PrayerEntry(dhuhrTitle, dhuhrArabic, cleanTime(dhuhr24), to12Hour(cleanTime(dhuhr24))),
            PrayerEntry("Asr", "العصر", cleanTime(asr24), to12Hour(cleanTime(asr24))),
            PrayerEntry("Maghrib", "المغرب", cleanTime(maghrib24), to12Hour(cleanTime(maghrib24))),
            PrayerEntry("Isha", "العشاء", cleanTime(isha24), to12Hour(cleanTime(isha24)))
        )

        val nowMinutes = localCal.get(Calendar.HOUR_OF_DAY) * 60 + localCal.get(Calendar.MINUTE)
        val mainFive = baseList.filter { it.name != "Sunrise" }

        var nextIdx = mainFive.indexOfFirst { toMinutes(it.time24) > nowMinutes }
        val isTomorrowFajr = nextIdx == -1
        if (nextIdx == -1) nextIdx = 0

        val nextEntry = mainFive[nextIdx]
        val prevIdx = if (nextIdx == 0) mainFive.lastIndex else nextIdx - 1
        val prevEntry = mainFive[prevIdx]

        val nextMins = toMinutes(nextEntry.time24) + if (isTomorrowFajr) 1440 else 0
        val prevMins = toMinutes(prevEntry.time24).let {
            if (isTomorrowFajr) it
            else if (nextIdx == 0) it - 1440
            else it
        }

        val minutesLeft = (nextMins - nowMinutes).coerceAtLeast(1)
        val totalSpan = (nextMins - prevMins).coerceAtLeast(1)
        val elapsed = (nowMinutes - prevMins).coerceIn(0, totalSpan)
        val progress = (elapsed.toFloat() / totalSpan.toFloat()).coerceIn(0.05f, 0.98f)

        val hoursLeft = minutesLeft / 60
        val remMins = minutesLeft % 60
        val countdown = if (hoursLeft > 0) "${hoursLeft}h ${remMins}m" else "${remMins}m"

        val currentLabel = "${prevEntry.name} ends at ${nextEntry.time12}"
        val resolvedGreg = gregorianDate.ifBlank { formatGregorianDate(tz, localCal.time) }
        val resolvedLocalTime = formatLocalTime(tz, localCal.time)

        val annotated = baseList.map { entry ->
            entry.copy(
                isNext = entry.name == nextEntry.name,
                isCurrent = entry.name == prevEntry.name
            )
        }

        return PrayerSchedule(
            cityName = cityName,
            hijriDate = hijriDate,
            gregorianDate = resolvedGreg,
            prayers = annotated,
            nextPrayer = nextEntry.copy(isNext = true),
            currentPrayerLabel = currentLabel,
            countdownText = countdown,
            progressFraction = progress,
            isFriday = isFriday,
            source = source,
            localTimeText = resolvedLocalTime,
            timeZoneId = tz.id
        )
    }

    /**
     * Offline astronomical calculation strictly aligned with the location's IANA timezone
     * (handles DST and exact location-local date/time accurately).
     */
    fun calculateLocalSchedule(
        cityName: String,
        latitude: Double,
        longitude: Double,
        utcOffsetHours: Double,
        method: Int = 1,
        timeZoneId: String? = null,
        nowOverride: Calendar? = null
    ): PrayerSchedule {
        val tz = resolveTimeZone(timeZoneId)
        val now = nowOverride ?: Calendar.getInstance(tz)
        val effectiveOffset = if (!timeZoneId.isNullOrBlank()) {
            tz.getOffset(now.timeInMillis) / 3_600_000.0
        } else {
            utcOffsetHours
        }

        val julianDate = toJulianDate(
            now.get(Calendar.YEAR),
            now.get(Calendar.MONTH) + 1,
            now.get(Calendar.DAY_OF_MONTH)
        ) - longitude / (15.0 * 24.0)

        val (decl, eqTime) = sunPosition(julianDate)
        val (fajrAngle, ishaAngle) = when (method) {
            2 -> 15.0 to 15.0 // ISNA
            3 -> 18.0 to 17.0 // MWL
            4 -> 18.5 to 19.0 // Umm al-Qura approx
            else -> 18.0 to 18.0 // Karachi
        }

        val transit = 12.0 + effectiveOffset - longitude / 15.0 - eqTime
        val sunrise = transit - hourAngle(latitude, decl, 0.833) / 15.0
        val sunset = transit + hourAngle(latitude, decl, 0.833) / 15.0
        val fajr = transit - hourAngle(latitude, decl, fajrAngle) / 15.0
        val isha = if (method == 4) {
            sunset + 1.5 // Umm al-Qura uses 90 minutes after Maghrib
        } else {
            transit + hourAngle(latitude, decl, ishaAngle) / 15.0
        }

        val asrFactor = if (method == 1) 2.0 else 1.0 // Hanafi for Karachi
        val asrAlt = Math.toDegrees(atan(1.0 / (asrFactor + tan(Math.toRadians(abs(latitude - decl))))))
        val asr = transit + hourAngle(latitude, decl, -asrAlt) / 15.0

        val hijri = approximateHijriDate(now)
        val greg = formatGregorianDate(tz, now.time)

        return buildScheduleFromRawTimes(
            cityName = cityName,
            hijriDate = hijri,
            gregorianDate = greg,
            fajr24 = formatHourTo24(fajr),
            sunrise24 = formatHourTo24(sunrise),
            dhuhr24 = formatHourTo24(transit + 0.03),
            asr24 = formatHourTo24(asr),
            maghrib24 = formatHourTo24(sunset + 0.02),
            isha24 = formatHourTo24(isha),
            source = "Astronomical",
            timeZoneId = tz.id,
            nowCalendar = now
        )
    }

    private fun toJulianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sin(Math.toRadians(g)) + 0.020 * sin(Math.toRadians(2 * g)))
        val e = 23.439 - 0.00000036 * d
        val ra = Math.toDegrees(
            atan2(
                cos(Math.toRadians(e)) * sin(Math.toRadians(l)),
                cos(Math.toRadians(l))
            )
        ) / 15.0
        val eqTime = q / 15.0 - fixHour(ra)
        val decl = Math.toDegrees(asin(sin(Math.toRadians(e)) * sin(Math.toRadians(l))))
        return decl to eqTime
    }

    private fun hourAngle(lat: Double, decl: Double, angle: Double): Double {
        val term = (sin(Math.toRadians(-angle)) - sin(Math.toRadians(lat)) * sin(Math.toRadians(decl))) /
            (cos(Math.toRadians(lat)) * cos(Math.toRadians(decl)))
        val clamped = term.coerceIn(-0.999, 0.999)
        return Math.toDegrees(acos(clamped))
    }

    private fun fixAngle(a: Double): Double = (a % 360.0 + 360.0) % 360.0
    private fun fixHour(h: Double): Double = (h % 24.0 + 24.0) % 24.0

    private fun formatHourTo24(hours: Double): String {
        val normalized = fixHour(hours)
        val totalMinutes = ((normalized * 60.0) + 0.5).toInt()
        val hh = (totalMinutes / 60) % 24
        val mm = totalMinutes % 60
        return String.format(Locale.US, "%02d:%02d", hh, mm)
    }

    fun cleanTime(raw: String): String = raw.substringBefore(" ").trim().take(5)

    fun toMinutes(time24: String): Int {
        val parts = cleanTime(time24).split(":")
        val h = parts.getOrNull(0)?.toIntOrNull() ?: 0
        val m = parts.getOrNull(1)?.toIntOrNull() ?: 0
        return h * 60 + m
    }

    fun to12Hour(time24: String): String {
        val parts = cleanTime(time24).split(":")
        val h = parts.getOrNull(0)?.toIntOrNull() ?: 0
        val m = parts.getOrNull(1)?.toIntOrNull() ?: 0
        val amPm = if (h >= 12) "PM" else "AM"
        val h12 = when {
            h == 0 -> 12
            h > 12 -> h - 12
            else -> h
        }
        return String.format(Locale.US, "%d:%02d %s", h12, m, amPm)
    }

    fun approximateHijriDate(cal: Calendar): String {
        val months = listOf(
            "Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani",
            "Jumada al-Ula", "Jumada al-Akhirah", "Rajab", "Sha'ban",
            "Ramadan", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hijjah"
        )
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val month = cal.get(Calendar.MONTH) + 1
        val year = cal.get(Calendar.YEAR)
        val jd = toJulianDate(year, month, day) + 0.5
        val l = floor(jd - 1948439.5 + 10632)
        val n = floor((l - 1) / 10631)
        val l2 = l - 10631 * n + 354
        val j = floor((10985 - l2) / 5316) * floor((50 * l2) / 17719) +
            floor(l2 / 5670) * floor((43 * l2) / 15238)
        val l3 = l2 - floor((30 - j) / 15) * floor((17719 * j) / 50) -
            floor(j / 16) * floor((15238 * j) / 43) + 29
        val hMonth = floor((24 * l3) / 709).toInt().coerceIn(1, 12)
        val hDay = (l3 - floor((709.0 * hMonth) / 24.0)).toInt().coerceIn(1, 30)
        val hYear = (30 * n + j - 30).toInt()
        return "$hDay ${months[hMonth - 1]} $hYear"
    }

    fun todayDateKey(cal: Calendar = Calendar.getInstance()): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

    fun apiDateString(timeZoneId: String? = null): String {
        val tz = resolveTimeZone(timeZoneId)
        val cal = Calendar.getInstance(tz)
        return SimpleDateFormat("dd-MM-yyyy", Locale.US).apply {
            timeZone = tz
        }.format(cal.time)
    }

    fun formatDuration(ms: Long): String {
        val totalSeconds = (ms / 1000L).coerceAtLeast(0L)
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60
        return if (hours > 0) {
            String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format(Locale.US, "%d:%02d", minutes, seconds)
        }
    }

    fun getTimezoneOffsetHours(): Double {
        return TimeZone.getDefault().getOffset(Date().time) / 3_600_000.0
    }

    fun canonicalPrayerKey(name: String): String = when (name) {
        "Jumu'ah" -> "Dhuhr"
        else -> name
    }
}
