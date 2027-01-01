package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AlarmOn
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SettingsApplications
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import com.example.ui.components.RaqeemGlassSurface as Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.domain.PrayerTimeCalculator
import com.example.domain.UserSettings
import com.example.domain.toArabicDigits
import com.example.service.ADHAN_CHANNEL_ID
import com.example.service.AdhanAudioCache
import com.example.service.AdhanScheduler
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldPrimary
import kotlinx.coroutines.launch
import java.util.Calendar

@Composable
fun AppHealthCheckDialog(
    settings: UserSettings,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    var report by remember(settings.selectedMuezzinId) {
        mutableStateOf(AdhanScheduler.inspectHealth(context, settings.selectedMuezzinId))
    }
    var isDownloadingMuezzin by remember { mutableStateOf(false) }

    // Re-check automatically when returning from Android System Settings
    DisposableEffect(lifecycleOwner, settings.selectedMuezzinId) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                report = AdhanScheduler.inspectHealth(context, settings.selectedMuezzinId)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Filled.VerifiedUser,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Text(
                text = "فحص موثوقية الأذان",
                style = MaterialTheme.typography.titleLarge.copy(fontFamily = AmiriFontFamily),
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Overall readiness summary badge
                val allGood = report.readinessScore == report.totalChecks
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (allGood) {
                        EmeraldPrimary.copy(alpha = 0.13f)
                    } else {
                        Color(0xFFD97706).copy(alpha = 0.13f)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (allGood) Icons.Filled.CheckCircle else Icons.Filled.WarningAmber,
                            contentDescription = null,
                            tint = if (allGood) EmeraldPrimary else Color(0xFFD97706)
                        )
                        Column {
                            Text(
                                text = "الجاهزية: ${toArabicDigits(report.readinessScore)} / ${toArabicDigits(report.totalChecks)} معايير",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (allGood) EmeraldPrimary else Color(0xFFB45309)
                            )
                            Text(
                                text = if (allGood) {
                                    "تطبيق رقيم مهيّأ بجدولة ذكية لـ ٣ أيام متواصلة حتى بعد إعادة التشغيل."
                                } else {
                                    "تحقق من العناصر باللون الكهرماني لضمان وصول الأذان في وقته."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // 1. Notifications check
                HealthCheckItemCard(
                    title = "إشعارات التطبيق",
                    statusText = if (report.notificationsEnabled) "مفعّلة وجاهزة" else "موقوفة — اضغط للتفعيل",
                    isHealthy = report.notificationsEnabled,
                    icon = Icons.Filled.NotificationsActive,
                    actionLabel = if (report.notificationsEnabled) null else "فتح",
                    onAction = { openNotificationSettings(context) }
                )

                // 2. Adhan Notification Channel mute check (API 26+)
                HealthCheckItemCard(
                    title = "قناة صوت الأذان",
                    statusText = if (report.channelEnabled) "نشطة وغير مكتومة" else "مكتومة — افتح القناة لتفعيل الصوت",
                    isHealthy = report.channelEnabled,
                    icon = Icons.Filled.VolumeUp,
                    actionLabel = if (report.channelEnabled) null else "القناة",
                    onAction = { openAdhanChannelSettings(context) }
                )

                // 3. Alarm precision check
                HealthCheckItemCard(
                    title = "دقة جدولة المنبهات",
                    statusText = if (report.exactAlarmReady) {
                        "جدولة دقيقة تخترق وضع السكون العميق"
                    } else {
                        "موقوفة — اضغط لتفعيل المنبهات الدقيقة للأذان"
                    },
                    isHealthy = report.exactAlarmReady,
                    icon = Icons.Filled.Schedule,
                    actionLabel = if (report.exactAlarmReady) null else "تفعيل",
                    onAction = { openExactAlarmSettings(context) }
                )

                // 4. Battery optimization check (Play-Policy compliant settings list intent)
                HealthCheckItemCard(
                    title = "تحسين البطارية في الخلفية",
                    statusText = if (report.batteryOptimizationIgnored) {
                        "مستثنى من التقييد"
                    } else {
                        "مقيّد — افتح قائمة البطارية واختر رقيم"
                    },
                    isHealthy = report.batteryOptimizationIgnored,
                    icon = Icons.Filled.BatteryChargingFull,
                    actionLabel = if (report.batteryOptimizationIgnored) null else "البطارية",
                    onAction = { openBatterySettingsList(context) }
                )

                // 5. Offline Muezzin Audio Cache check (guarantees Adhan audio plays without internet)
                HealthCheckItemCard(
                    title = "صوت المؤذن محفوظ بدون إنترنت",
                    statusText = when {
                        report.muezzinAudioCached -> "جاهز محلياً للعمل بدون إنترنت"
                        isDownloadingMuezzin -> "جارٍ حفظ صوت المؤذن المختار..."
                        else -> "غير محفوظ — اضغط لحفظه محلياً للأذان"
                    },
                    isHealthy = report.muezzinAudioCached,
                    icon = if (report.muezzinAudioCached) Icons.Filled.DownloadDone else Icons.Filled.CloudDownload,
                    actionLabel = when {
                        report.muezzinAudioCached -> null
                        isDownloadingMuezzin -> "..."
                        else -> "حفظ"
                    },
                    onAction = {
                        if (!isDownloadingMuezzin) {
                            isDownloadingMuezzin = true
                            scope.launch {
                                val ok = AdhanAudioCache.ensureCached(context, settings.selectedMuezzinId)
                                isDownloadingMuezzin = false
                                report = AdhanScheduler.inspectHealth(context, settings.selectedMuezzinId)
                                Toast.makeText(
                                    context,
                                    if (ok) "تم حفظ صوت المؤذن بنجاح للعمل بدون إنترنت"
                                    else "تعذر التحميل حالياً — تأكد من الاتصال بالإنترنت وتوفر مساحة",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    }
                )

                // 6. Device OEM Auto-Start guidance & deep-link card (includes Transsion Tecno/Infinix/Realme/Xiaomi/Samsung)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PhoneAndroid,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "إرشاد جهازك (${report.deviceBrandLabel})",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Text(
                            text = report.oemGuidanceAr,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        RaqeemBlurButton(
                            onClick = { AdhanScheduler.openOemAutoStartSettings(context) },
                            accent = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("health_oem_autostart_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SettingsApplications,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Text("فتح إعداد التشغيل التلقائي للجهاز", maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                        }
                    }
                }

                Spacer(Modifier.height(2.dp))

                // Real 5-Second AlarmManager Self-Test button
                RaqeemBlurButton(
                    onClick = {
                        val armed = AdhanScheduler.scheduleFiveSecondTestAlarm(
                            context = context,
                            cityNameAr = settings.cityNameAr,
                            muezzinId = settings.selectedMuezzinId
                        )
                        Toast.makeText(
                            context,
                            if (armed) "تم ضبط منبه حقيقي سيظهر خلال ٥ ثوانٍ — يمكنك قفل الشاشة للتجربة"
                            else "تعذر ضبط المنبه التجريبي، تحقق من الإعدادات",
                            Toast.LENGTH_LONG
                        ).show()
                    },
                    emphasized = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("health_5s_alarm_test_btn")
                ) {
                    Icon(Icons.Filled.AlarmOn, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text("اختبار منبه حقيقي بعد ٥ ثوانٍ", maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                }

                // Secondary quick actions: instant notification + 3-day rolling reschedule
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RaqeemBlurButton(
                        onClick = {
                            val sent = AdhanScheduler.sendTestNotification(context, settings.cityNameAr)
                            Toast.makeText(
                                context,
                                if (sent) "تم إرسال إشعار تجريبي الآن" else "يرجى تفعيل الإشعارات أولاً",
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("health_test_adhan_btn")
                    ) {
                        Text("إشعار فوري", maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                    }
                    RaqeemBlurButton(
                        onClick = {
                            val timings = PrayerTimeCalculator.calculateForDate(
                                Calendar.getInstance(),
                                settings.latitude,
                                settings.longitude,
                                settings.timeZoneOffsetHours,
                                settings.calculationMethod
                            )
                            val count = AdhanScheduler.scheduleDailyPrayers(context, settings, timings)
                            report = AdhanScheduler.inspectHealth(context, settings.selectedMuezzinId)
                            Toast.makeText(
                                context,
                                "تمت جدولة ${toArabicDigits(count)} منبهات للـ ٣ أيام القادمة",
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        accent = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("health_reschedule_btn")
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Text("جدولة ٣ أيام", maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                    }
                }
            }
        },
        confirmButton = {
            RaqeemBlurButton(onClick = onDismiss) {
                Text("إغلاق")
            }
        }
    )
}

@Composable
private fun HealthCheckItemCard(
    title: String,
    statusText: String,
    isHealthy: Boolean,
    icon: ImageVector,
    actionLabel: String?,
    onAction: () -> Unit
) {
    val accent = if (isHealthy) EmeraldPrimary else Color(0xFFD97706)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .raqeemBackdropBlur(
                shape = RoundedCornerShape(14.dp),
                tintColor = MaterialTheme.colorScheme.surface,
                tintAlpha = 0.60f
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(18.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = statusText,
                style = MaterialTheme.typography.labelSmall,
                color = accent
            )
        }
        if (actionLabel != null) {
            RaqeemBlurButton(
                onClick = onAction,
                accent = accent,
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(actionLabel, fontWeight = FontWeight.Bold)
            }
        } else {
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = "سليم",
                tint = EmeraldPrimary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

private fun openNotificationSettings(context: Context) {
    runCatching {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            }
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
            }
        }
        context.startActivity(intent)
    }.onFailure { openAppDetailsSettings(context) }
}

private fun openAdhanChannelSettings(context: Context) {
    runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            AdhanScheduler.ensureChannel(context)
            val intent = Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                putExtra(Settings.EXTRA_CHANNEL_ID, ADHAN_CHANNEL_ID)
            }
            context.startActivity(intent)
        } else {
            openNotificationSettings(context)
        }
    }.onFailure { openNotificationSettings(context) }
}

private fun openBatterySettingsList(context: Context) {
    // Google Play Policy compliant: opens the system battery optimization settings list
    // without requesting the restricted REQUEST_IGNORE_BATTERY_OPTIMIZATIONS permission.
    runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
        } else {
            openAppDetailsSettings(context)
        }
    }.onFailure { openAppDetailsSettings(context) }
}

private fun openExactAlarmSettings(context: Context) {
    runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                data = Uri.parse("package:${context.packageName}")
            }
            context.startActivity(intent)
        } else {
            openAppDetailsSettings(context)
        }
    }.onFailure { openAppDetailsSettings(context) }
}

private fun openAppDetailsSettings(context: Context) {
    runCatching {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
        }
        context.startActivity(intent)
    }
}
