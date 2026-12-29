package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.example.service.AdhanScheduler
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldPrimary
import java.util.Calendar

@Composable
fun AppHealthCheckDialog(
    settings: UserSettings,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var report by remember { mutableStateOf(AdhanScheduler.inspectHealth(context)) }

    // Re-check automatically when returning from Android System Settings
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                report = AdhanScheduler.inspectHealth(context)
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
                val allGood = report.readinessScore == 3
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
                                text = "الجاهزية: ${toArabicDigits(report.readinessScore)} / ٣ معايير",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (allGood) EmeraldPrimary else Color(0xFFB45309)
                            )
                            Text(
                                text = if (allGood) {
                                    "تطبيق رقيم مهيّأ بالكامل لإطلاق الأذان بدقة عالية حتى بعد إعادة التشغيل."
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
                    title = "إشعارات الأذان",
                    statusText = if (report.notificationsEnabled) "مفعّلة وجاهزة" else "موقوفة — اضغط للتفعيل",
                    isHealthy = report.notificationsEnabled,
                    icon = Icons.Filled.NotificationsActive,
                    actionLabel = if (report.notificationsEnabled) null else "فتح",
                    onAction = { openNotificationSettings(context) }
                )

                // 2. Alarm precision check
                HealthCheckItemCard(
                    title = "دقة جدولة المنبهات",
                    statusText = if (report.exactAlarmReady) {
                        "جدولة دقيقة مع إعادة تشغيل تلقائي"
                    } else {
                        "جدولة موفّرة للطاقة (يمكن تحسينها)"
                    },
                    isHealthy = report.exactAlarmReady,
                    icon = Icons.Filled.Schedule,
                    actionLabel = if (report.exactAlarmReady) null else "ضبط",
                    onAction = { openAppDetailsSettings(context) }
                )

                // 3. Battery optimization check (Play-Policy compliant settings list intent)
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

                // 4. Device OEM guidance card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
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
                    }
                }

                Spacer(Modifier.height(2.dp))

                // Quick diagnostic action buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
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
                        Text("اختبار إشعار", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = {
                            val timings = PrayerTimeCalculator.calculateForDate(
                                Calendar.getInstance(),
                                settings.latitude,
                                settings.longitude,
                                settings.timeZoneOffsetHours,
                                settings.calculationMethod
                            )
                            val count = AdhanScheduler.scheduleDailyPrayers(context, settings, timings)
                            report = AdhanScheduler.inspectHealth(context)
                            Toast.makeText(
                                context,
                                "تمت إعادة جدولة ${toArabicDigits(count)} منبهات أذان لليوم",
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("health_reschedule_btn")
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("جدولة اليوم", maxLines = 1)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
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
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(
                width = 0.8.dp,
                color = accent.copy(alpha = 0.35f),
                shape = RoundedCornerShape(14.dp)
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
            TextButton(onClick = onAction) {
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

private fun openAppDetailsSettings(context: Context) {
    runCatching {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
        }
        context.startActivity(intent)
    }
}
