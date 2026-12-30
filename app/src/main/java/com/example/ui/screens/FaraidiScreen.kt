package com.example.ui.screens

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
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import com.example.ui.components.RaqeemGlassIconButton as IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import com.example.domain.UiSurfaceStyle
import com.example.domain.formatMinutes12hAr
import com.example.domain.toArabicDigits
import com.example.ui.components.RaqeemSubScreenTopBar
import com.example.ui.components.SoftNeumorphCard
import com.example.ui.components.softNeumorphInset
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldLight
import com.example.ui.theme.LocalUiSurfaceStyle

@Composable
fun FaraidiScreen(
    todayFardLog: DailyFardLogEntity,
    todayTimings: PrayerTimings,
    qadaDebt: QadaDebtEntity,
    onBack: () -> Unit,
    onToggleFard: (PrayerName) -> Unit,
    onAdjustQada: (fajr: Int, dhuhr: Int, asr: Int, maghrib: Int, isha: Int, fasting: Int) -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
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
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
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
                                                    tint = Color.White,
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
                                .background(Brush.horizontalGradient(listOf(EmeraldDeep, EmeraldPrimary)))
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
