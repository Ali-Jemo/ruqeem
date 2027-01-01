package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Remove
import com.example.ui.components.RaqeemGlassButton as Button
import androidx.compose.material3.Icon
import com.example.ui.components.RaqeemGlassIconButton as IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import com.example.ui.components.RaqeemGlassOutlinedButton as OutlinedButton
import androidx.compose.material3.Scaffold
import com.example.ui.components.RaqeemGlassSurface as Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.local.DailyFardLogEntity
import com.example.data.local.QadaDebtEntity
import com.example.domain.PrayerName
import com.example.domain.PrayerTimings
import com.example.domain.formatMinutes12hAr
import com.example.domain.toArabicDigits
import com.example.ui.components.RaqeemSubScreenTopBar
import com.example.ui.components.SoftNeumorphCard
import com.example.ui.components.softNeumorphInset
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.GoldLight
import com.example.ui.theme.LocalPaletteStyle
import com.example.ui.theme.LocalUiSurfaceStyle
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private data class FardDayStat(
    val dateKey: String,
    val dayShortAr: String,
    val doneCount: Int,
    val isToday: Boolean
)

@Composable
fun FaraidiScreen(
    todayFardLog: DailyFardLogEntity,
    todayTimings: PrayerTimings,
    qadaDebt: QadaDebtEntity,
    onBack: () -> Unit,
    onToggleFard: (PrayerName) -> Unit,
    onAdjustQada: (fajr: Int, dhuhr: Int, asr: Int, maghrib: Int, isha: Int, fasting: Int) -> Unit,
    recentFardLogs: List<DailyFardLogEntity> = emptyList()
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val palette = LocalPaletteStyle.current
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.3f
    val wellColor = MaterialTheme.colorScheme.surfaceVariant

    var selectedTab by remember { mutableIntStateOf(0) }

    val fardItems = listOf(
        Triple(PrayerName.FAJR, todayFardLog.fajrDone, todayTimings.fajrMinutes),
        Triple(PrayerName.DHUHR, todayFardLog.dhuhrDone, todayTimings.dhuhrMinutes),
        Triple(PrayerName.ASR, todayFardLog.asrDone, todayTimings.asrMinutes),
        Triple(PrayerName.MAGHRIB, todayFardLog.maghribDone, todayTimings.maghribMinutes),
        Triple(PrayerName.ISHA, todayFardLog.ishaDone, todayTimings.ishaMinutes)
    )
    val doneCount = fardItems.count { it.second }
    val animatedProgress by animateFloatAsState(targetValue = doneCount / 5f, label = "faraidi_progress")
    val totalQadaPrayers = qadaDebt.fajrMissed + qadaDebt.dhuhrMissed +
        qadaDebt.asrMissed + qadaDebt.maghribMissed + qadaDebt.ishaMissed

    // Build 7-day consistency timeline & streak
    val weeklyStats = remember(recentFardLogs, todayFardLog) {
        val byKey = recentFardLogs.associateBy { it.dateKey }.toMutableMap()
        byKey[todayFardLog.dateKey] = todayFardLog
        val keyFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val dayLabels = mapOf(
            Calendar.SATURDAY to "س",
            Calendar.SUNDAY to "ح",
            Calendar.MONDAY to "ن",
            Calendar.TUESDAY to "ث",
            Calendar.WEDNESDAY to "ر",
            Calendar.THURSDAY to "خ",
            Calendar.FRIDAY to "ج"
        )
        (6 downTo 0).map { offset ->
            val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -offset) }
            val key = keyFormat.format(cal.time)
            val entry = byKey[key]
            val count = if (entry == null) 0 else listOf(
                entry.fajrDone, entry.dhuhrDone, entry.asrDone, entry.maghribDone, entry.ishaDone
            ).count { it }
            FardDayStat(
                dateKey = key,
                dayShortAr = dayLabels[cal.get(Calendar.DAY_OF_WEEK)] ?: "ي",
                doneCount = count,
                isToday = offset == 0
            )
        }
    }
    val weeklyCompletedTotal = remember(weeklyStats) { weeklyStats.sumOf { it.doneCount } }
    val currentStreak = remember(weeklyStats) {
        var streak = 0
        for (i in weeklyStats.lastIndex downTo 0) {
            val stat = weeklyStats[i]
            if (stat.doneCount == 5) {
                streak++
            } else if (i == weeklyStats.lastIndex && stat.doneCount > 0) {
                // Today still in progress: don't break streak from yesterday
                continue
            } else {
                break
            }
        }
        streak
    }

    val faraidiMetrics = com.example.ui.components.LocalAdaptiveMetrics.current
    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            RaqeemSubScreenTopBar(
                title = "فرائضي",
                subtitle = "متابعة الصلوات اليومية وقضاء الفوائت",
                onBack = onBack
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color.Transparent),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Recessed Segmented Tab Switcher
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = faraidiMetrics.contentMaxWidth.coerceAtMost(820.dp))
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .softNeumorphInset(
                        cornerRadius = 24.dp,
                        wellColor = wellColor,
                        isDark = isDark,
                        style = LocalUiSurfaceStyle.current,
                        primaryAccent = MaterialTheme.colorScheme.primary,
                        secondaryAccent = MaterialTheme.colorScheme.secondary
                    )
                    .padding(5.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    Triple(0, "فرائض اليوم (${toArabicDigits(doneCount)}/٥)", "faraidi_tab_today"),
                    Triple(1, "قضاء الفوائت (${toArabicDigits(totalQadaPrayers)})", "faraidi_tab_qada")
                ).forEach { (idx, label, tag) ->
                    val selected = selectedTab == idx
                    Surface(
                        onClick = { selectedTab = idx },
                        shape = CircleShape,
                        color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .testTag(tag)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                            modifier = Modifier.padding(vertical = 11.dp, horizontal = 4.dp)
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = faraidiMetrics.contentMaxWidth.coerceAtMost(820.dp)),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (selectedTab == 0) {
                    item {
                        SoftNeumorphCard(
                            cornerRadius = 22.dp,
                            accentRim = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "إنجاز صلوات اليوم",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
                                    ) {
                                        Text(
                                            text = "${toArabicDigits(doneCount)} من ٥",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                LinearProgressIndicator(
                                    progress = { animatedProgress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(8.dp)),
                                    color = MaterialTheme.colorScheme.primary,
                                    trackColor = wellColor
                                )
                            }
                        }
                    }

                    // 7-Day Consistency Streak Card
                    item {
                        SoftNeumorphCard(
                            cornerRadius = 22.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.LocalFireDepartment,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = "المواظبة خلال ٧ أيام",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(
                                        text = if (currentStreak > 0) {
                                            "سلسلة ${toArabicDigits(currentStreak)} أيام • ${toArabicDigits(weeklyCompletedTotal)}/٣٥"
                                        } else {
                                            "${toArabicDigits(weeklyCompletedTotal)} من ٣٥ صلاة"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    weeklyStats.forEach { stat ->
                                        val isComplete = stat.doneCount == 5
                                        val isPartial = stat.doneCount in 1..4
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        when {
                                                            isComplete -> MaterialTheme.colorScheme.primary
                                                            isPartial -> MaterialTheme.colorScheme.primaryContainer
                                                            else -> wellColor
                                                        }
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (isComplete) {
                                                    Icon(
                                                        imageVector = Icons.Filled.Check,
                                                        contentDescription = "مكتمل",
                                                        tint = MaterialTheme.colorScheme.onPrimary,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                } else {
                                                    Text(
                                                        text = toArabicDigits(stat.doneCount),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (isPartial) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                            Text(
                                                text = if (stat.isToday) "اليوم" else stat.dayShortAr,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = if (stat.isToday) FontWeight.Bold else FontWeight.Normal,
                                                color = if (stat.isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    fardItems.forEach { (prayer, isDone, minutes) ->
                        item(key = prayer.key) {
                            SoftNeumorphCard(
                                onClick = {
                                    triggerHaptic(context, 20L)
                                    onToggleFard(prayer)
                                },
                                cornerRadius = 20.dp,
                                surfaceColor = if (isDone) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surface,
                                accentRim = if (isDone) MaterialTheme.colorScheme.primary else null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("fard_toggle_${prayer.key}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (isDone) MaterialTheme.colorScheme.primary
                                                    else wellColor
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (isDone) {
                                                Icon(
                                                    imageVector = Icons.Filled.Check,
                                                    contentDescription = "أُديت",
                                                    tint = MaterialTheme.colorScheme.onPrimary,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                        Spacer(Modifier.width(14.dp))
                                        Column {
                                            Text(
                                                text = "صلاة ${prayer.titleAr}",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = if (isDone) "تم الأداء بحمد الله" else "بانتظار الأداء",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = if (isDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Surface(
                                        shape = CircleShape,
                                        color = wellColor
                                    ) {
                                        Text(
                                            text = formatMinutes12hAr(minutes),
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(24.dp))
                                .background(Brush.horizontalGradient(listOf(palette.heroDeep, palette.heroMid)))
                                .padding(18.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceAround
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "إجمالي صلوات القضاء",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White.copy(alpha = 0.85f)
                                    )
                                    Text(
                                        text = toArabicDigits(totalQadaPrayers),
                                        style = MaterialTheme.typography.headlineLarge.copy(fontFamily = AmiriFontFamily),
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "أيام قضاء الصيام",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White.copy(alpha = 0.85f)
                                    )
                                    Text(
                                        text = toArabicDigits(qadaDebt.fastingMissed),
                                        style = MaterialTheme.typography.headlineLarge.copy(fontFamily = AmiriFontFamily),
                                        fontWeight = FontWeight.Bold,
                                        color = GoldLight
                                    )
                                }
                            }
                        }
                    }

                    // Smart Qada Quick-Add & Payoff Estimator Card
                    item {
                        val estimatedDays = (totalQadaPrayers + 4) / 5
                        val payoffHint = when {
                            totalQadaPrayers == 0 -> "ذمتك صافية من صلوات القضاء المسجلة بحمد الله."
                            estimatedDays < 30 -> "بأداء يوم قضاء واحد يومياً تُتمها خلال ${toArabicDigits(estimatedDays)} يوماً."
                            else -> {
                                val months = estimatedDays / 30
                                val remDays = estimatedDays % 30
                                "بأداء يوم قضاء واحد يومياً تُتمها خلال ${toArabicDigits(months)} شهر" +
                                    if (remDays > 0) " و${toArabicDigits(remDays)} يوم." else "."
                            }
                        }
                        SoftNeumorphCard(
                            cornerRadius = 22.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "إدارة سريعة لقضاء الأيام",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = payoffHint,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (totalQadaPrayers > 0) {
                                    Button(
                                        onClick = {
                                            triggerHaptic(context, 24L)
                                            onAdjustQada(
                                                if (qadaDebt.fajrMissed > 0) -1 else 0,
                                                if (qadaDebt.dhuhrMissed > 0) -1 else 0,
                                                if (qadaDebt.asrMissed > 0) -1 else 0,
                                                if (qadaDebt.maghribMissed > 0) -1 else 0,
                                                if (qadaDebt.ishaMissed > 0) -1 else 0,
                                                0
                                            )
                                            Toast.makeText(context, "تقبل الله — تم إسقاط يوم قضاء كامل", Toast.LENGTH_SHORT).show()
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("qada_complete_day_btn")
                                    ) {
                                        Icon(Icons.Filled.DoneAll, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text("أتممت قضاء يوم كامل (-١ لكل صلاة)")
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf(
                                        Pair("+١ يوم", 1),
                                        Pair("+أسبوع", 7),
                                        Pair("+شهر", 30),
                                        Pair("+سنة", 365)
                                    ).forEach { (label, days) ->
                                        OutlinedButton(
                                            onClick = {
                                                triggerHaptic(context, 18L)
                                                onAdjustQada(days, days, days, days, days, 0)
                                                Toast.makeText(context, "تمت إضافة $label إلى جدول القضاء", Toast.LENGTH_SHORT).show()
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("qada_add_days_$days")
                                        ) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    val qadaRows = listOf(
                        Triple("صلاة الفجر", qadaDebt.fajrMissed) { d: Int -> onAdjustQada(d, 0, 0, 0, 0, 0) },
                        Triple("صلاة الظهر", qadaDebt.dhuhrMissed) { d: Int -> onAdjustQada(0, d, 0, 0, 0, 0) },
                        Triple("صلاة العصر", qadaDebt.asrMissed) { d: Int -> onAdjustQada(0, 0, d, 0, 0, 0) },
                        Triple("صلاة المغرب", qadaDebt.maghribMissed) { d: Int -> onAdjustQada(0, 0, 0, d, 0, 0) },
                        Triple("صلاة العشاء", qadaDebt.ishaMissed) { d: Int -> onAdjustQada(0, 0, 0, 0, d, 0) },
                        Triple("أيام الصيام الفائتة", qadaDebt.fastingMissed) { d: Int -> onAdjustQada(0, 0, 0, 0, 0, d) }
                    )

                    qadaRows.forEachIndexed { index, (label, count, adjust) ->
                        item(key = "qada_$index") {
                            SoftNeumorphCard(
                                cornerRadius = 20.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                                        modifier = Modifier
                                            .softNeumorphInset(
                                                cornerRadius = 22.dp,
                                                wellColor = wellColor,
                                                isDark = isDark,
                                                style = LocalUiSurfaceStyle.current,
                                primaryAccent = MaterialTheme.colorScheme.primary,
                                secondaryAccent = MaterialTheme.colorScheme.secondary
                                            )
                                            .padding(horizontal = 4.dp)
                                    ) {
                                        IconButton(
                                            onClick = {
                                                triggerHaptic(context, 15L)
                                                adjust(-1)
                                            },
                                            modifier = Modifier.testTag("qada_dec_$index")
                                        ) {
                                            Icon(Icons.Filled.Remove, contentDescription = "إنقاص قضاء $label", tint = MaterialTheme.colorScheme.primary)
                                        }
                                        Text(
                                            text = toArabicDigits(count),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 6.dp)
                                        )
                                        IconButton(
                                            onClick = {
                                                triggerHaptic(context, 15L)
                                                adjust(1)
                                            },
                                            modifier = Modifier.testTag("qada_inc_$index")
                                        ) {
                                            Icon(Icons.Filled.Add, contentDescription = "زيادة قضاء $label", tint = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(10.dp)) }
            }
        }
    }
}
