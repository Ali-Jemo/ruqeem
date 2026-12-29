package com.example.domain

import java.util.Calendar
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

/**
 * Astronomical Prayer Times, Qibla Bearing, and Great-Circle Distance Calculator.
 */
object PrayerTimeCalculator {

    private fun degToRad(deg: Double): Double = deg * PI / 180.0
    private fun radToDeg(rad: Double): Double = rad * 180.0 / PI

    private fun fixAngle(a: Double): Double {
        var r = a - 360.0 * floor(a / 360.0)
        if (r < 0) r += 360.0
        return r
    }

    private fun fixHour(h: Double): Double {
        var r = h - 24.0 * floor(h / 24.0)
        if (r < 0) r += 24.0
        return r
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2.0 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private data class SunPosition(val declination: Double, val equationOfTime: Double)

    private fun sunPosition(jd: Double): SunPosition {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sin(degToRad(g)) + 0.020 * sin(degToRad(2 * g)))
        val e = 23.439 - 0.00000036 * d
        val ra = radToDeg(atan2(cos(degToRad(e)) * sin(degToRad(l)), cos(degToRad(l)))) / 15.0
        val decl = radToDeg(asin(sin(degToRad(e)) * sin(degToRad(l))))
        val eqt = q / 15.0 - fixHour(ra)
        return SunPosition(decl, eqt)
    }

    private fun sunAngleTime(
        angle: Double,
        jd: Double,
        latitude: Double,
        midDay: Double,
        isMorning: Boolean
    ): Double {
        val decl = sunPosition(jd).declination
        val cosVal = (-sin(degToRad(angle)) - sin(degToRad(decl)) * sin(degToRad(latitude))) /
            (cos(degToRad(decl)) * cos(degToRad(latitude)))
        val clamped = cosVal.coerceIn(-0.9999, 0.9999)
        val t = radToDeg(acos(clamped)) / 15.0
        return midDay + if (isMorning) -t else t
    }

    private fun asrTime(jd: Double, latitude: Double, midDay: Double, shadowFactor: Double = 1.0): Double {
        val decl = sunPosition(jd).declination
        val angle = -radToDeg(atan(1.0 / (shadowFactor + tan(abs(degToRad(latitude - decl))))))
        val cosVal = (-sin(degToRad(angle)) - sin(degToRad(decl)) * sin(degToRad(latitude))) /
            (cos(degToRad(decl)) * cos(degToRad(latitude)))
        val clamped = cosVal.coerceIn(-0.9999, 0.9999)
        val t = radToDeg(acos(clamped)) / 15.0
        return midDay + t
    }

    fun calculateForDate(
        calendar: Calendar,
        latitude: Double,
        longitude: Double,
        timeZoneOffsetHours: Double,
        method: CalculationMethod
    ): PrayerTimings {
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        val jd = julianDate(year, month, day) - longitude / (15.0 * 24.0)

        val eqtNoon = sunPosition(jd + 0.5).equationOfTime
        val dhuhr = fixHour(12.0 - eqtNoon) + timeZoneOffsetHours - longitude / 15.0

        val fajr = sunAngleTime(method.fajrAngle, jd + 0.2, latitude, dhuhr, isMorning = true)
        val sunrise = sunAngleTime(0.833, jd + 0.25, latitude, dhuhr, isMorning = true)
        val asr = asrTime(jd + 0.65, latitude, dhuhr, shadowFactor = 1.0)
        val sunset = sunAngleTime(0.833, jd + 0.75, latitude, dhuhr, isMorning = false)

        val maghrib = if (method.usesMaghribAngle) {
            sunAngleTime(method.maghribAngle, jd + 0.77, latitude, dhuhr, isMorning = false)
        } else {
            sunset
        }

        val isha = if (method.ishaFixedMinutes != null) {
            maghrib + method.ishaFixedMinutes / 60.0
        } else {
            sunAngleTime(method.ishaAngle, jd + 0.82, latitude, dhuhr, isMorning = false)
        }

        // Islamic Midnight: midpoint between sunset and Fajr (Jafari/Tehran) or sunset and sunrise
        val nextFajr = fajr + 24.0
        val nightDuration = if (method.usesMaghribAngle) {
            nextFajr - sunset
        } else {
            (sunrise + 24.0) - sunset
        }
        val midnight = fixHour(sunset + nightDuration / 2.0)

        fun toMin(hours: Double): Int = ((fixHour(hours) * 60.0).roundToInt()) % 1440

        return PrayerTimings(
            fajrMinutes = toMin(fajr),
            sunriseMinutes = toMin(sunrise),
            dhuhrMinutes = toMin(dhuhr),
            asrMinutes = toMin(asr),
            maghribMinutes = toMin(maghrib),
            ishaMinutes = toMin(isha),
            midnightMinutes = toMin(midnight)
        )
    }

    /**
     * Validates that computed prayer timings are astronomically sane before arming OS alarms:
     * Fajr must occur before solar noon (12:00) and all 6 daily markers must be strictly monotonic.
     */
    fun isSane(timings: PrayerTimings): Boolean {
        if (timings.fajrMinutes !in 0 until 720) return false
        return timings.fajrMinutes < timings.sunriseMinutes &&
            timings.sunriseMinutes < timings.dhuhrMinutes &&
            timings.dhuhrMinutes < timings.asrMinutes &&
            timings.asrMinutes < timings.maghribMinutes &&
            timings.maghribMinutes < timings.ishaMinutes
    }

    fun calculateMonthlySchedule(
        year: Int,
        monthZeroBased: Int,
        latitude: Double,
        longitude: Double,
        timeZoneOffsetHours: Double,
        method: CalculationMethod,
        hijriOffsetDays: Int
    ): List<MonthlyPrayerRow> {
        // Pin time to 12:00 local noon so DST spring-forward/fall-back days never drift a date.
        val cal = Calendar.getInstance().apply {
            set(year, monthZeroBased, 1, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val maxDays = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val rows = mutableListOf<MonthlyPrayerRow>()
        for (d in 1..maxDays) {
            cal.set(year, monthZeroBased, d, 12, 0, 0)
            val timings = calculateForDate(cal, latitude, longitude, timeZoneOffsetHours, method)
            val hijri = HijriCalendarEngine.fromGregorian(cal, hijriOffsetDays)
            rows.add(
                MonthlyPrayerRow(
                    dayOfMonth = d,
                    hijriDayText = "${toArabicDigits(hijri.day)} ${hijri.monthNameAr}",
                    timings = timings
                )
            )
        }
        return rows
    }

    /**
     * Returns next prayer and remaining seconds until it occurs.
     */
    fun nextPrayerInfo(now: Calendar, timings: PrayerTimings): Triple<PrayerName, Int, Int> {
        val currentSec = now.get(Calendar.HOUR_OF_DAY) * 3600 +
            now.get(Calendar.MINUTE) * 60 +
            now.get(Calendar.SECOND)

        val fardList = listOf(
            PrayerName.FAJR to timings.fajrMinutes * 60,
            PrayerName.SUNRISE to timings.sunriseMinutes * 60,
            PrayerName.DHUHR to timings.dhuhrMinutes * 60,
            PrayerName.ASR to timings.asrMinutes * 60,
            PrayerName.MAGHRIB to timings.maghribMinutes * 60,
            PrayerName.ISHA to timings.ishaMinutes * 60
        )

        for (i in fardList.indices) {
            val (prayer, sec) = fardList[i]
            if (sec > currentSec) {
                val prevSec = if (i == 0) 0 else fardList[i - 1].second
                val totalInterval = (sec - prevSec).coerceAtLeast(1)
                val remaining = sec - currentSec
                return Triple(prayer, remaining, totalInterval)
            }
        }
        // After Isha -> next is tomorrow's Fajr
        val tomorrowFajr = timings.fajrMinutes * 60 + 86400
        val remaining = tomorrowFajr - currentSec
        val totalInterval = (tomorrowFajr - timings.ishaMinutes * 60).coerceAtLeast(1)
        return Triple(PrayerName.FAJR, remaining, totalInterval)
    }

    /**
     * Great-circle initial bearing in degrees [0, 360) from (fromLat, fromLon) to (toLat, toLon).
     */
    fun calculateBearing(fromLat: Double, fromLon: Double, toLat: Double, toLon: Double): Double {
        val lat1 = degToRad(fromLat)
        val lat2 = degToRad(toLat)
        val dLon = degToRad(toLon - fromLon)
        val y = sin(dLon) * cos(lat2)
        val x = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(dLon)
        return (radToDeg(atan2(y, x)) + 360.0) % 360.0
    }

    /**
     * Haversine distance in kilometers.
     */
    fun calculateDistanceKm(fromLat: Double, fromLon: Double, toLat: Double, toLon: Double): Double {
        val r = 6371.0
        val dLat = degToRad(toLat - fromLat)
        val dLon = degToRad(toLon - fromLon)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(degToRad(fromLat)) * cos(degToRad(toLat)) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }
}
