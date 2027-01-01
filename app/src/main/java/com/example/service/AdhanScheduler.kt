package com.example.service

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.runtime.Immutable
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.MainActivity
import com.example.R
import com.example.data.local.SettingsDataStore
import com.example.domain.HijriCalendarEngine
import com.example.domain.PrayerName
import com.example.domain.PrayerTimeCalculator
import com.example.domain.PrayerTimings
import com.example.domain.UserSettings
import com.example.widget.RaqeemWidgetUpdater
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale

private val adhanIoScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

const val ADHAN_CHANNEL_ID = "raqeem_adhan_channel"
private const val EXTRA_PRAYER_TITLE = AdhanPlaybackService.EXTRA_PRAYER_TITLE
private const val EXTRA_CITY_NAME = AdhanPlaybackService.EXTRA_CITY_NAME
private const val EXTRA_MUEZZIN_ID = AdhanPlaybackService.EXTRA_MUEZZIN_ID
private const val EXTRA_ALARM_TYPE = AdhanPlaybackService.EXTRA_ALARM_TYPE
private const val ALARM_TYPE_ADHAN = AdhanPlaybackService.ALARM_TYPE_ADHAN
private const val ALARM_TYPE_IMSAK = AdhanPlaybackService.ALARM_TYPE_IMSAK
private const val ALARM_TYPE_SELF_TEST = AdhanPlaybackService.ALARM_TYPE_SELF_TEST
private const val ALARM_TYPE_PRE_ADHAN = "pre_adhan"
private const val EXTRA_PRE_ADHAN_MINUTES = "extra_pre_adhan_minutes"

private const val ACTION_QUICKBOOT_POWERON = "android.intent.action.QUICKBOOT_POWERON"
private const val WINDOW_DAYS = 3
private const val MIN_LEAD_TIME_MS = 5_000L
private const val IMSAK_BEFORE_FAJR_MINUTES = 10
private const val IMSAK_BASE_CODE = 1900
private const val PRE_ADHAN_BASE_CODE = 2100
private const val SELF_TEST_REQUEST_CODE = 1990

@Immutable
data class AdhanHealthReport(
    val notificationsEnabled: Boolean,
    val channelEnabled: Boolean,
    val exactAlarmReady: Boolean,
    val batteryOptimizationIgnored: Boolean,
    val muezzinAudioCached: Boolean = false,
    val deviceBrandLabel: String,
    val oemGuidanceAr: String
) {
    val totalChecks: Int get() = 5

    val readinessScore: Int
        get() {
            var score = 0
            if (notificationsEnabled) score += 1
            if (channelEnabled) score += 1
            if (exactAlarmReady) score += 1
            if (batteryOptimizationIgnored) score += 1
            if (muezzinAudioCached) score += 1
            return score
        }
}

class AdhanReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prayerTitle = intent.getStringExtra(EXTRA_PRAYER_TITLE) ?: "الصلاة"
        val cityName = intent.getStringExtra(EXTRA_CITY_NAME) ?: ""
        val muezzinId = intent.getStringExtra(EXTRA_MUEZZIN_ID) ?: "alkafeel"
        val alarmType = intent.getStringExtra(EXTRA_ALARM_TYPE) ?: ALARM_TYPE_ADHAN
        val preMinutes = intent.getIntExtra(EXTRA_PRE_ADHAN_MINUTES, 10)

        // Auto-replenish the rolling 3-day prayer window on every real Adhan/Imsak alarm
        // so prayer notifications continue indefinitely even if the user hasn't opened the app for weeks.
        if (alarmType == ALARM_TYPE_ADHAN || alarmType == ALARM_TYPE_IMSAK) {
            val pendingResult = goAsync()
            val appCtx = context.applicationContext
            adhanIoScope.launch {
                try {
                    val settings = SettingsDataStore(appCtx).settingsFlow.first()
                    val timings = PrayerTimeCalculator.calculateForDate(
                        calendar = Calendar.getInstance(),
                        latitude = settings.latitude,
                        longitude = settings.longitude,
                        timeZoneOffsetHours = settings.timeZoneOffsetHours,
                        method = settings.calculationMethod
                    )
                    AdhanScheduler.scheduleDailyPrayers(appCtx, settings, timings)
                    RaqeemWidgetUpdater.refreshAll(appCtx, settings)
                } catch (_: Exception) {
                    // Never interfere with live Adhan playback if replenishment encounters a transient error
                } finally {
                    pendingResult.finish()
                }
            }
        }

        // Pre-Adhan preparation reminder posts a calm notification without launching full Adhan audio
        if (alarmType != ALARM_TYPE_PRE_ADHAN) {
            // Prefer launching the Foreground Adhan Playback Service (plays cached Muezzin MP3 or
            // bundled Hijaz sanctuary chime while strictly respecting Silent/Vibrate mosque safety).
            val serviceStarted = AdhanPlaybackService.start(
                context = context,
                prayerTitle = prayerTitle,
                cityName = cityName,
                muezzinId = muezzinId,
                alarmType = alarmType
            )
            if (serviceStarted) return
        }

        // Graceful fallback if an OEM blocks background FGS start or for calm Pre-Adhan reminders
        AdhanScheduler.ensureChannel(context)
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPending = PendingIntent.getActivity(
            context,
            alarmType.hashCode(),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val (title, body, notifId) = when (alarmType) {
            ALARM_TYPE_PRE_ADHAN -> Triple(
                "تبقّت ${com.example.domain.toArabicDigits(preMinutes)} دقيقة على أذان $prayerTitle",
                if (cityName.isNotBlank()) {
                    "استعدّ للوضوء والسكينة في $cityName — حيّ على الصلاة"
                } else {
                    "استعدّ للوضوء واستقبال وقت الصلاة بسكينة"
                },
                PRE_ADHAN_BASE_CODE + prayerTitle.hashCode()
            )
            ALARM_TYPE_SELF_TEST -> Triple(
                "نجح اختبار منبه الأذان — رقيم",
                "استيقظ النظام بدقة بعد ٥ ثوانٍ. منبهات الصلاة في $cityName تعمل بكفاءة تامة.",
                SELF_TEST_REQUEST_CODE
            )
            ALARM_TYPE_IMSAK -> Triple(
                "تنبيه الإمساك — شهر رمضان المبارك",
                "تبقّت ١٠ دقائق على أذان الفجر في $cityName — تقبّل الله صيامكم وطاعاتكم.",
                IMSAK_BASE_CODE
            )
            else -> Triple(
                "حان الآن موعد أذان $prayerTitle",
                if (cityName.isNotBlank()) {
                    "حسب التوقيت المحلي لمدينة $cityName — حيّ على الصلاة"
                } else {
                    "حيّ على الصلاة — حيّ على الفلاح"
                },
                prayerTitle.hashCode()
            )
        }

        val notification = NotificationCompat.Builder(context, ADHAN_CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentPending)
            .build()

        nm.notify(notifId, notification)
    }
}

/**
 * Clean-room Boot, Timezone, Locale & Exact-Alarm Receiver: restores the 3-day rolling Adhan
 * window and refreshes home widgets after reboot, quickboot, app update, clock change, locale
 * change, or when the user grants Android 12+ SCHEDULE_EXACT_ALARM permission.
 */
class AdhanBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val exactPermAction = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED
        } else {
            ""
        }
        val supported = action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_LOCKED_BOOT_COMPLETED ||
            action == ACTION_QUICKBOOT_POWERON ||
            action == Intent.ACTION_MY_PACKAGE_REPLACED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED ||
            action == Intent.ACTION_LOCALE_CHANGED ||
            (exactPermAction.isNotEmpty() && action == exactPermAction)
        if (!supported) return

        val pendingResult = goAsync()
        adhanIoScope.launch {
            try {
                val appCtx = context.applicationContext
                val settings = SettingsDataStore(appCtx).settingsFlow.first()
                val timings = PrayerTimeCalculator.calculateForDate(
                    calendar = Calendar.getInstance(),
                    latitude = settings.latitude,
                    longitude = settings.longitude,
                    timeZoneOffsetHours = settings.timeZoneOffsetHours,
                    method = settings.calculationMethod
                )
                AdhanScheduler.scheduleDailyPrayers(appCtx, settings, timings)
                RaqeemWidgetUpdater.refreshAll(appCtx, settings)
            } catch (_: Exception) {
                // Keep receiver resilient on direct-boot or constrained device states
            } finally {
                pendingResult.finish()
            }
        }
    }
}

object AdhanScheduler {

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                ADHAN_CHANNEL_ID,
                "تنبيهات الأذان ومواقيت الصلاة",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "إشعارات دخول وقت الصلاة والإمساك في تطبيق رقيم"
                enableVibration(true)
            }
            nm.createNotificationChannel(channel)
        }
    }

    fun isAdhanChannelEnabled(context: Context): Boolean {
        ensureChannel(context)
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            val channel = nm?.getNotificationChannel(ADHAN_CHANNEL_ID) ?: return true
            return channel.importance != NotificationManager.IMPORTANCE_NONE
        }
        return true
    }

    fun sendTestNotification(context: Context, cityNameAr: String): Boolean {
        ensureChannel(context)
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) {
            return false
        }
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPending = PendingIntent.getActivity(
            context,
            901,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, ADHAN_CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("اختبار تنبيه الأذان — تطبيق رقيم")
            .setContentText("تنبيهات الأذان لمدينة $cityNameAr تعمل بشكل ممتاز وجاهزة لوقت الصلاة.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentPending)
            .build()
        nm.notify(901, notification)
        return true
    }

    /**
     * Arms a real OS AlarmManager wake-up 5 seconds from now so users can verify end-to-end
     * alarm delivery even with the screen locked.
     */
    fun scheduleFiveSecondTestAlarm(
        context: Context,
        cityNameAr: String,
        muezzinId: String = "alkafeel"
    ): Boolean {
        ensureChannel(context)
        AdhanPlaybackService.ensureLiveChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return false
        val triggerAt = System.currentTimeMillis() + 5_000L
        val intent = Intent(context, AdhanReceiver::class.java).apply {
            putExtra(EXTRA_PRAYER_TITLE, "اختبار المنبه")
            putExtra(EXTRA_CITY_NAME, cityNameAr)
            putExtra(EXTRA_MUEZZIN_ID, muezzinId)
            putExtra(EXTRA_ALARM_TYPE, ALARM_TYPE_SELF_TEST)
        }
        val broadcastPending = PendingIntent.getBroadcast(
            context,
            SELF_TEST_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return armAlarmResilient(context, alarmManager, triggerAt, SELF_TEST_REQUEST_CODE, broadcastPending)
    }

    fun inspectHealth(context: Context, preferredMuezzinId: String = "alkafeel"): AdhanHealthReport {
        val notifEnabled = NotificationManagerCompat.from(context).areNotificationsEnabled()
        val channelEnabled = isAdhanChannelEnabled(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
        val exactReady = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager?.canScheduleExactAlarms() == true
        } else {
            true
        }
        val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val batteryIgnored = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            powerManager?.isIgnoringBatteryOptimizations(context.packageName) == true
        } else {
            true
        }
        val muezzinCached = AdhanAudioCache.isCached(context, preferredMuezzinId)

        val manufacturer = (Build.MANUFACTURER ?: "Android").trim()
        val lower = manufacturer.lowercase(Locale.US)
        val (brandLabel, oemTip) = when {
            lower.contains("xiaomi") || lower.contains("redmi") || lower.contains("poco") ->
                "شاومي / HyperOS" to "في أجهزة شاومي، فعّل «التشغيل التلقائي» (Autostart) واضبط البطارية على «بلا قيود» لضمان عمل الأذان عند قفل الشاشة."
            lower.contains("samsung") ->
                "سامسونج / One UI" to "في أجهزة سامسونج، أضف «رقيم» إلى قائمة التطبيقات غير الخاضعة للنوم العميق، واضبط البطارية على «غير مقيد»."
            lower.contains("huawei") || lower.contains("honor") ->
                "هواوي / هونر" to "افتح «تشغيل التطبيقات» (App Launch) وفعّل الإدارة اليدوية للتشغيل التلقائي والعمل في الخلفية."
            lower.contains("oppo") || lower.contains("realme") || lower.contains("oneplus") ->
                "أوبو / ريلمي / ون بلس" to "فعّل «السماح بالنشاط في الخلفية» و«التشغيل التلقائي» من إعدادات البطارية الخاصة بالتطبيق."
            lower.contains("tecno") || lower.contains("infinix") || lower.contains("itel") ->
                "تكنو / إنفينيكس (HiOS / XOS)" to "في أجهزة تكنو وإنفينيكس وآيتل، أوقف «التجميد الذكي» لتطبيق رقيم واسمح له بالتشغيل التلقائي بعد إعادة التشغيل."
            lower.contains("vivo") || lower.contains("iqoo") ->
                "فيفو / iQOO" to "في أجهزة فيفو، اسمح لتطبيق رقيم باستهلاك الطاقة العالي في الخلفية والتشغيل التلقائي."
            else ->
                manufacturer.replaceFirstChar { it.uppercaseChar() } to "احرص على استثناء تطبيق «رقيم» من تحسين البطارية وتفعيل قناة إشعارات الأذان بأولوية عالية."
        }

        return AdhanHealthReport(
            notificationsEnabled = notifEnabled,
            channelEnabled = channelEnabled,
            exactAlarmReady = exactReady,
            batteryOptimizationIgnored = batteryIgnored,
            muezzinAudioCached = muezzinCached,
            deviceBrandLabel = brandLabel,
            oemGuidanceAr = oemTip
        )
    }

    /**
     * Play-Policy compliant OEM Auto-Start deep-link helper: attempts known vendor auto-start
     * screens directly via ComponentName (without QUERY_ALL_PACKAGES) and falls back cleanly
     * to Android Battery Optimization list or App Details.
     */
    fun openOemAutoStartSettings(context: Context): Boolean {
        val lower = (Build.MANUFACTURER ?: "").lowercase(Locale.US)
        val candidates: List<Pair<String, String>> = when {
            lower.contains("xiaomi") || lower.contains("redmi") || lower.contains("poco") -> listOf(
                "com.miui.securitycenter" to "com.miui.permcenter.autostart.AutoStartManagementActivity"
            )
            lower.contains("tecno") || lower.contains("infinix") || lower.contains("itel") -> listOf(
                "com.transsion.phonemaster" to "com.cyin.himgr.autostart.AutoStartActivity",
                "com.transsion.phonemaster" to "com.transsion.phonemaster.MainActivity",
                "com.iqoo.secure" to "com.iqoo.secure.ui.phoneoptimize.BgStartUpManager"
            )
            lower.contains("huawei") || lower.contains("honor") -> listOf(
                "com.huawei.systemmanager" to "com.huawei.systemmanager.startupmgr.ui.StartupNormalAppListActivity",
                "com.huawei.systemmanager" to "com.huawei.systemmanager.optimize.process.ProtectActivity"
            )
            lower.contains("oppo") || lower.contains("realme") -> listOf(
                "com.coloros.safecenter" to "com.coloros.safecenter.permission.startup.StartupAppListActivity",
                "com.oppo.safe" to "com.oppo.safe.permission.startup.StartupAppListActivity",
                "com.coloros.safecenter" to "com.coloros.safecenter.startupapp.StartupAppListActivity"
            )
            lower.contains("oneplus") -> listOf(
                "com.oneplus.security" to "com.oneplus.security.chainlaunch.view.ChainLaunchAppListActivity"
            )
            lower.contains("vivo") || lower.contains("iqoo") -> listOf(
                "com.vivo.permissionmanager" to "com.vivo.permissionmanager.activity.BgStartUpManagerActivity",
                "com.iqoo.secure" to "com.iqoo.secure.ui.phoneoptimize.AddWhiteListActivity"
            )
            lower.contains("samsung") -> listOf(
                "com.samsung.android.lool" to "com.samsung.android.sm.battery.ui.BatteryActivity",
                "com.samsung.android.sm_cn" to "com.samsung.android.sm.ui.ram.AutoRunActivity"
            )
            lower.contains("asus") -> listOf(
                "com.asus.mobilemanager" to "com.asus.mobilemanager.autostart.AutoStartActivity"
            )
            lower.contains("nokia") || lower.contains("hmd") -> listOf(
                "com.evenwell.powersaving.g3" to "com.evenwell.powersaving.g3.exception.PowerSaverExceptionActivity"
            )
            else -> emptyList()
        }

        for ((pkg, cls) in candidates) {
            val launched = runCatching {
                val intent = Intent().apply {
                    component = ComponentName(pkg, cls)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
                true
            }.getOrDefault(false)
            if (launched) return true
        }

        // Graceful Play-Policy compliant fallback
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                context.startActivity(
                    Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                )
            } else {
                context.startActivity(
                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                        data = Uri.fromParts("package", context.packageName, null)
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                )
            }
            true
        }.getOrDefault(false)
    }

    /**
     * Schedules a 3-day rolling window of prayer alarms (plus Ramadan Imsak 10 minutes before Fajr)
     * with deterministic request codes, astronomical sanity checking, 5-second lead guard, and
     * Deep-Doze-punching setAlarmClock() when exact alarm permission is granted.
     */
    fun scheduleDailyPrayers(context: Context, settings: UserSettings, timings: PrayerTimings): Int {
        ensureChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return 0
        val enabledMap = mapOf(
            PrayerName.FAJR to settings.adhanFajr,
            PrayerName.DHUHR to settings.adhanDhuhr,
            PrayerName.ASR to settings.adhanAsr,
            PrayerName.MAGHRIB to settings.adhanMaghrib,
            PrayerName.ISHA to settings.adhanIsha
        )

        val nowMs = System.currentTimeMillis()
        var scheduledCount = 0

        for (dayOffset in 0 until WINDOW_DAYS) {
            val dayCal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 12)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                add(Calendar.DAY_OF_MONTH, dayOffset)
            }
            val dayTimings = if (dayOffset == 0) {
                timings
            } else {
                PrayerTimeCalculator.calculateForDate(
                    calendar = dayCal,
                    latitude = settings.latitude,
                    longitude = settings.longitude,
                    timeZoneOffsetHours = settings.timeZoneOffsetHours,
                    method = settings.calculationMethod
                )
            }

            if (!PrayerTimeCalculator.isSane(dayTimings)) {
                continue
            }

            enabledMap.forEach { (prayer, isEnabled) ->
                val requestCode = 1000 + (prayer.ordinal * 100) + dayOffset
                val intent = Intent(context, AdhanReceiver::class.java).apply {
                    putExtra(EXTRA_PRAYER_TITLE, prayer.titleAr)
                    putExtra(EXTRA_CITY_NAME, settings.cityNameAr)
                    putExtra(EXTRA_MUEZZIN_ID, settings.selectedMuezzinId)
                    putExtra(EXTRA_ALARM_TYPE, ALARM_TYPE_ADHAN)
                }
                val broadcastPending = PendingIntent.getBroadcast(
                    context,
                    requestCode,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                if (!isEnabled) {
                    alarmManager.cancel(broadcastPending)
                    return@forEach
                }

                val mins = dayTimings.minutesFor(prayer)
                val triggerAt = (dayCal.clone() as Calendar).apply {
                    set(Calendar.HOUR_OF_DAY, mins / 60)
                    set(Calendar.MINUTE, mins % 60)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis

                if (triggerAt - nowMs < MIN_LEAD_TIME_MS) {
                    alarmManager.cancel(broadcastPending)
                } else if (armAlarmResilient(context, alarmManager, triggerAt, requestCode, broadcastPending)) {
                    scheduledCount += 1
                }

                // Pre-Adhan preparation reminder (e.g., 5/10/15/20/30 minutes before prayer)
                val preCode = PRE_ADHAN_BASE_CODE + (prayer.ordinal * 100) + dayOffset
                val preMinutes = settings.preAdhanMinutes.coerceIn(0, 30)
                val preIntent = Intent(context, AdhanReceiver::class.java).apply {
                    putExtra(EXTRA_PRAYER_TITLE, prayer.titleAr)
                    putExtra(EXTRA_CITY_NAME, settings.cityNameAr)
                    putExtra(EXTRA_MUEZZIN_ID, settings.selectedMuezzinId)
                    putExtra(EXTRA_ALARM_TYPE, ALARM_TYPE_PRE_ADHAN)
                    putExtra(EXTRA_PRE_ADHAN_MINUTES, preMinutes)
                }
                val prePending = PendingIntent.getBroadcast(
                    context,
                    preCode,
                    preIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                val preTriggerAt = triggerAt - (preMinutes * 60_000L)
                if (!isEnabled || preMinutes <= 0 || preTriggerAt - nowMs < MIN_LEAD_TIME_MS) {
                    alarmManager.cancel(prePending)
                } else if (armAlarmResilient(context, alarmManager, preTriggerAt, preCode, prePending)) {
                    scheduledCount += 1
                }
            }

            // Ramadan Imsak alarm (10 minutes before Fajr on Hijri month 9, days 1..29)
            val imsakCode = IMSAK_BASE_CODE + dayOffset
            val imsakIntent = Intent(context, AdhanReceiver::class.java).apply {
                putExtra(EXTRA_PRAYER_TITLE, "الإمساك")
                putExtra(EXTRA_CITY_NAME, settings.cityNameAr)
                putExtra(EXTRA_MUEZZIN_ID, settings.selectedMuezzinId)
                putExtra(EXTRA_ALARM_TYPE, ALARM_TYPE_IMSAK)
            }
            val imsakPending = PendingIntent.getBroadcast(
                context,
                imsakCode,
                imsakIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val hijri = HijriCalendarEngine.fromGregorian(dayCal, settings.hijriOffsetDays)
            val imsakEnabled = settings.adhanFajr && hijri.month == 9 && hijri.day in 1..29
            if (!imsakEnabled) {
                alarmManager.cancel(imsakPending)
            } else {
                val imsakMins = (dayTimings.fajrMinutes - IMSAK_BEFORE_FAJR_MINUTES).coerceAtLeast(0)
                val imsakTriggerAt = (dayCal.clone() as Calendar).apply {
                    set(Calendar.HOUR_OF_DAY, imsakMins / 60)
                    set(Calendar.MINUTE, imsakMins % 60)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis
                if (imsakTriggerAt - nowMs >= MIN_LEAD_TIME_MS) {
                    if (armAlarmResilient(context, alarmManager, imsakTriggerAt, imsakCode, imsakPending)) {
                        scheduledCount += 1
                    }
                } else {
                    alarmManager.cancel(imsakPending)
                }
            }
        }

        return scheduledCount
    }

    private fun armAlarmResilient(
        context: Context,
        alarmManager: AlarmManager,
        triggerAtMillis: Long,
        requestCode: Int,
        broadcastPending: PendingIntent
    ): Boolean {
        val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }

        if (canExact) {
            val showIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val showPending = PendingIntent.getActivity(
                context,
                requestCode + 5000,
                showIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val exactOk = runCatching {
                alarmManager.setAlarmClock(
                    AlarmManager.AlarmClockInfo(triggerAtMillis, showPending),
                    broadcastPending
                )
                true
            }.getOrDefault(false)
            if (exactOk) return true
        }

        return runCatching {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                broadcastPending
            )
            true
        }.getOrDefault(false)
    }
}
