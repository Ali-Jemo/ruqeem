package com.example.service

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.MainActivity
import com.example.R
import com.example.data.local.SettingsDataStore
import com.example.domain.PrayerName
import com.example.domain.PrayerTimeCalculator
import com.example.domain.PrayerTimings
import com.example.domain.UserSettings
import com.example.widget.RaqeemWidgetUpdater
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale

const val ADHAN_CHANNEL_ID = "raqeem_adhan_channel"
private const val EXTRA_PRAYER_TITLE = "extra_prayer_title"
private const val EXTRA_CITY_NAME = "extra_city_name"

data class AdhanHealthReport(
    val notificationsEnabled: Boolean,
    val exactAlarmReady: Boolean,
    val batteryOptimizationIgnored: Boolean,
    val deviceBrandLabel: String,
    val oemGuidanceAr: String
) {
    val readinessScore: Int
        get() {
            var score = 0
            if (notificationsEnabled) score += 1
            if (exactAlarmReady) score += 1
            if (batteryOptimizationIgnored) score += 1
            return score
        }
}

class AdhanReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prayerTitle = intent.getStringExtra(EXTRA_PRAYER_TITLE) ?: "الصلاة"
        val cityName = intent.getStringExtra(EXTRA_CITY_NAME) ?: ""

        AdhanScheduler.ensureChannel(context)
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPending = PendingIntent.getActivity(
            context,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, ADHAN_CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("حان الآن موعد أذان $prayerTitle")
            .setContentText(
                if (cityName.isNotBlank()) {
                    "حسب التوقيت المحلي لمدينة $cityName — حيّ على الصلاة"
                } else {
                    "حيّ على الصلاة — حيّ على الفلاح"
                }
            )
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentPending)
            .build()

        nm.notify(prayerTitle.hashCode(), notification)
    }
}

/**
 * Clean-room Boot & Timezone Receiver: restores scheduled Adhan alarms and refreshes home widgets
 * automatically after device restart, app update, manual clock change, or timezone shift.
 */
class AdhanBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        val supported = action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_MY_PACKAGE_REPLACED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED
        if (!supported) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val settings = SettingsDataStore(context.applicationContext).settingsFlow.first()
                val timings = PrayerTimeCalculator.calculateForDate(
                    calendar = Calendar.getInstance(),
                    latitude = settings.latitude,
                    longitude = settings.longitude,
                    timeZoneOffsetHours = settings.timeZoneOffsetHours,
                    method = settings.calculationMethod
                )
                AdhanScheduler.scheduleDailyPrayers(context.applicationContext, settings, timings)
                RaqeemWidgetUpdater.refreshAll(context.applicationContext)
            } catch (_: Exception) {
                // Keep receiver resilient on constrained boot states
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
                description = "إشعارات دخول وقت الصلاة في تطبيق رقيم"
                enableVibration(true)
            }
            nm.createNotificationChannel(channel)
        }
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

    fun inspectHealth(context: Context): AdhanHealthReport {
        val notifEnabled = NotificationManagerCompat.from(context).areNotificationsEnabled()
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
                "تكنو / إنفينيكس (HiOS / XOS)" to "في أجهزة تكنو وإنفينيكس، أوقف «التجميد الذكي» لتطبيق رقيم واسمح له بالتشغيل التلقائي بعد إعادة التشغيل."
            else ->
                manufacturer.replaceFirstChar { it.uppercaseChar() } to "احرص على استثناء تطبيق «رقيم» من تحسين البطارية وتفعيل إشعارات الأذان بأولوية عالية."
        }

        return AdhanHealthReport(
            notificationsEnabled = notifEnabled,
            exactAlarmReady = exactReady,
            batteryOptimizationIgnored = batteryIgnored,
            deviceBrandLabel = brandLabel,
            oemGuidanceAr = oemTip
        )
    }

    fun scheduleDailyPrayers(context: Context, settings: UserSettings, timings: PrayerTimings): Int {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return 0
        val enabledMap = mapOf(
            PrayerName.FAJR to settings.adhanFajr,
            PrayerName.DHUHR to settings.adhanDhuhr,
            PrayerName.ASR to settings.adhanAsr,
            PrayerName.MAGHRIB to settings.adhanMaghrib,
            PrayerName.ISHA to settings.adhanIsha
        )

        val now = Calendar.getInstance()
        val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
        var scheduledCount = 0

        enabledMap.forEach { (prayer, isEnabled) ->
            val requestCode = 700 + prayer.ordinal
            val intent = Intent(context, AdhanReceiver::class.java).apply {
                putExtra(EXTRA_PRAYER_TITLE, prayer.titleAr)
                putExtra(EXTRA_CITY_NAME, settings.cityNameAr)
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            if (!isEnabled) {
                alarmManager.cancel(pendingIntent)
                return@forEach
            }

            val mins = timings.minutesFor(prayer)
            val triggerCal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, mins / 60)
                set(Calendar.MINUTE, mins % 60)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                if (before(now)) {
                    add(Calendar.DAY_OF_MONTH, 1)
                }
            }

            val scheduled = runCatching {
                if (canExact) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerCal.timeInMillis,
                        pendingIntent
                    )
                } else {
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerCal.timeInMillis,
                        pendingIntent
                    )
                }
                true
            }.getOrDefault(false)

            if (scheduled) scheduledCount += 1
        }
        return scheduledCount
    }
}
