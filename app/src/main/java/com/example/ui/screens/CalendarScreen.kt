package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.HijriCalendarEngine
import com.example.domain.UiSurfaceStyle
import com.example.domain.toArabicDigits
import com.example.ui.LivePrayerUiState
import com.example.ui.components.IslamicSectionHeader
import com.example.ui.components.RaqeemSubScreenTopBar
import com.example.ui.components.SoftNeumorphCard
import com.example.ui.components.softNeumorphInset
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalUiSurfaceStyle
import java.util.Calendar

@Composable
fun CalendarScreen(
    prayerState: LivePrayerUiState,
    onBack: () -> Unit,
    onHijriOffsetChange: (Int) -> Unit
) {
    BackHandler(onBack = onBack)

    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.3f
    val isFlat = LocalUiSurfaceStyle.current == UiSurfaceStyle.CRISP_FLAT
    val wellColor = if (isDark) Color(0xFF0E1B18) else Color(0xFFEAF0ED)

    var selectedTab by remember { mutableIntStateOf(0) }
    var displayYear by remember(prayerState.hijriDate.year) { mutableIntStateOf(prayerState.hijriDate.year) }
    var displayMonth by remember(prayerState.hijriDate.month) { mutableIntStateOf(prayerState.hijriDate.month) }

    val monthLength = remember(displayYear, displayMonth) {
        HijriCalendarEngine.hijriMonthLength(displayYear, displayMonth)
    }
    val firstDayOfWeek = remember(displayYear, displayMonth, prayerState.settings.hijriOffsetDays) {
        HijriCalendarEngine.firstDayOfWeekForHijriMonth(displayYear, displayMonth, prayerState.settings.hijriOffsetDays)
    }
    val monthOccasions = remember(displayMonth) {
        HijriCalendarEngine.occasionsForMonth(displayMonth)
    }
    val occasionDays = remember(monthOccasions) { monthOccasions.map { it.hijriDay }.toSet() }
    // Pre-compute all Gregorian day numbers for the displayed Hijri month once instead of per recomposition
    val monthGregorianDays = remember(displayYear, displayMonth, monthLength, prayerState.settings.hijriOffsetDays) {
        IntArray(monthLength + 1) { d ->
            if (d == 0) 0
            else HijriCalendarEngine.convertHijriToGregorian(
                displayYear,
                displayMonth,
                d,
                prayerState.settings.hijriOffsetDays
            ).third
        }
    }

    Scaffold(
        topBar = {
            RaqeemSubScreenTopBar(
                title = "التقويم الهجري والمناسبات",
                subtitle = prayerState.hijriDate.formattedAr(),
                onBack = onBack
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Recessed Segmented Tab Switcher
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .softNeumorphInset(
                        cornerRadius = 24.dp,
                        wellColor = wellColor,
                        isDark = isDark,
                        flat = isFlat
                    )
                    .padding(5.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    Triple(0, "التقويم والمناسبات", "tab_hijri_calendar"),
                    Triple(1, "محوّل التاريخ", "tab_date_converter")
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
                            modifier = Modifier.padding(vertical = 11.dp)
                        )
                    }
                }
            }

            if (selectedTab == 0) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 680.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Month navigation + Grid inside SoftNeumorphCard
                    item {
                        SoftNeumorphCard(
                            cornerRadius = 24.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(
                                        onClick = {
                                            if (displayMonth == 1) {
                                                displayMonth = 12
                                                displayYear -= 1
                                            } else {
                                                displayMonth -= 1
                                            }
                                        },
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(wellColor)
                                            .testTag("prev_hijri_month")
                                    ) {
                                        Icon(Icons.Filled.ChevronRight, contentDescription = "الشهر السابق", tint = MaterialTheme.colorScheme.primary)
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = HijriCalendarEngine.hijriMonthsAr[displayMonth - 1],
                                            style = MaterialTheme.typography.headlineSmall.copy(
                                                fontFamily = AmiriFontFamily,
                                                fontSize = 25.sp
                                            ),
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${toArabicDigits(displayYear)} هـ",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            if (displayMonth == 12) {
                                                displayMonth = 1
                                                displayYear += 1
                                            } else {
                                                displayMonth += 1
                                            }
                                        },
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(wellColor)
                                            .testTag("next_hijri_month")
                                    ) {
                                        Icon(Icons.Filled.ChevronLeft, contentDescription = "الشهر التالي", tint = MaterialTheme.colorScheme.primary)
                                    }
                                }

                                // Week day headers (Sat -> Fri)
                                val headers = listOf("سبت", "أحد", "إثنين", "ثلاثاء", "أربعاء", "خميس", "جمعة")
                                Row(modifier = Modifier.fillMaxWidth()) {
                                    headers.forEachIndexed { i, day ->
                                        Text(
                                            text = day,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (i == 6) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }

                                // Calendar cells (Saturday = col 0)
                                val startCol = when (firstDayOfWeek) {
                                    Calendar.SATURDAY -> 0
                                    Calendar.SUNDAY -> 1
                                    Calendar.MONDAY -> 2
                                    Calendar.TUESDAY -> 3
                                    Calendar.WEDNESDAY -> 4
                                    Calendar.THURSDAY -> 5
                                    else -> 6
                                }
                                val totalCells = startCol + monthLength
                                val numRows = (totalCells + 6) / 7

                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    for (row in 0 until numRows) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            for (col in 0 until 7) {
                                                val dayNum = row * 7 + col - startCol + 1
                                                if (dayNum in 1..monthLength) {
                                                    val isToday = displayYear == prayerState.hijriDate.year &&
                                                        displayMonth == prayerState.hijriDate.month &&
                                                        dayNum == prayerState.hijriDate.day
                                                    val hasEvent = occasionDays.contains(dayNum)
                                                    val gDay = monthGregorianDays[dayNum]
                                                    Box(
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .aspectRatio(0.95f)
                                                            .clip(RoundedCornerShape(12.dp))
                                                            .background(
                                                                when {
                                                                    isToday -> MaterialTheme.colorScheme.primary
                                                                    hasEvent -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.85f)
                                                                    else -> wellColor.copy(alpha = 0.65f)
                                                                }
                                                            )
                                                            .border(
                                                                width = if (hasEvent && !isToday) 1.dp else 0.dp,
                                                                color = MaterialTheme.colorScheme.secondary,
                                                                shape = RoundedCornerShape(12.dp)
                                                            ),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                            Text(
                                                                text = toArabicDigits(dayNum),
                                                                style = MaterialTheme.typography.titleSmall,
                                                                fontWeight = FontWeight.Bold,
                                                                color = if (isToday) {
                                                                    MaterialTheme.colorScheme.onPrimary
                                                                } else {
                                                                    MaterialTheme.colorScheme.onSurface
                                                                }
                                                            )
                                                            Text(
                                                                text = toArabicDigits(gDay),
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = if (isToday) {
                                                                    MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.82f)
                                                                } else {
                                                                    MaterialTheme.colorScheme.onSurfaceVariant
                                                                }
                                                            )
                                                        }
                                                    }
                                                } else {
                                                    Spacer(modifier = Modifier.weight(1f))
                                                }
                                            }
                                        }
                                    }
                                }

                                // Hijri day adjustment stepper inside recessed well
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .softNeumorphInset(
                                            cornerRadius = 16.dp,
                                            wellColor = wellColor,
                                            isDark = isDark,
                                            flat = isFlat
                                        )
                                        .padding(horizontal = 12.dp, vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "تعديل رؤية الهلال (أيام):",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = { onHijriOffsetChange(prayerState.settings.hijriOffsetDays - 1) },
                                            modifier = Modifier.testTag("hijri_offset_minus")
                                        ) {
                                            Icon(Icons.Filled.Remove, contentDescription = "إنقاص يوم", tint = MaterialTheme.colorScheme.primary)
                                        }
                                        Text(
                                            text = toArabicDigits(prayerState.settings.hijriOffsetDays),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        IconButton(
                                            onClick = { onHijriOffsetChange(prayerState.settings.hijriOffsetDays + 1) },
                                            modifier = Modifier.testTag("hijri_offset_plus")
                                        ) {
                                            Icon(Icons.Filled.Add, contentDescription = "زيادة يوم", tint = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        IslamicSectionHeader(title = "مناسبات شهر ${HijriCalendarEngine.hijriMonthsAr[displayMonth - 1]}")
                    }

                    if (monthOccasions.isEmpty()) {
                        item {
                            SoftNeumorphCard(
                                cornerRadius = 18.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "لا توجد مناسبات مسجلة في هذا الشهر.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    } else {
                        items(monthOccasions) { occ ->
                            SoftNeumorphCard(
                                cornerRadius = 20.dp,
                                accentRim = if (occ.isJoyous) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f) else MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (occ.isJoyous) {
                                                    MaterialTheme.colorScheme.primaryContainer
                                                } else {
                                                    MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                                                }
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = toArabicDigits(occ.hijriDay),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = occ.titleAr,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = occ.descriptionAr,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item { Spacer(Modifier.height(12.dp)) }
                }
            } else {
                DateConverterContent(hijriOffset = prayerState.settings.hijriOffsetDays)
            }
        }
    }
}

@Composable
private fun DateConverterContent(hijriOffset: Int) {
    val todayCal = remember { Calendar.getInstance() }
    val todayHijri = remember { HijriCalendarEngine.fromGregorian(todayCal, hijriOffset) }

    var isGregToHijri by remember { mutableStateOf(true) }
    var yearText by remember { mutableStateOf(todayCal.get(Calendar.YEAR).toString()) }
    var monthText by remember { mutableStateOf((todayCal.get(Calendar.MONTH) + 1).toString()) }
    var dayText by remember { mutableStateOf(todayCal.get(Calendar.DAY_OF_MONTH).toString()) }
    var resultText by remember { mutableStateOf(todayHijri.formattedAr()) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 680.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SoftNeumorphCard(
                cornerRadius = 24.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isGregToHijri) "من ميلادي إلى هجري" else "من هجري إلى ميلادي",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Button(
                            onClick = {
                                isGregToHijri = !isGregToHijri
                                if (isGregToHijri) {
                                    yearText = todayCal.get(Calendar.YEAR).toString()
                                    monthText = (todayCal.get(Calendar.MONTH) + 1).toString()
                                    dayText = todayCal.get(Calendar.DAY_OF_MONTH).toString()
                                } else {
                                    yearText = todayHijri.year.toString()
                                    monthText = todayHijri.month.toString()
                                    dayText = todayHijri.day.toString()
                                }
                            },
                            shape = CircleShape,
                            modifier = Modifier.testTag("swap_converter_mode")
                        ) {
                            Icon(Icons.Filled.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("تبديل")
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = dayText,
                            onValueChange = { dayText = it.filter(Char::isDigit).take(2) },
                            label = { Text("اليوم") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("converter_day_input")
                        )
                        OutlinedTextField(
                            value = monthText,
                            onValueChange = { monthText = it.filter(Char::isDigit).take(2) },
                            label = { Text("الشهر") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("converter_month_input")
                        )
                        OutlinedTextField(
                            value = yearText,
                            onValueChange = { yearText = it.filter(Char::isDigit).take(4) },
                            label = { Text("السنة") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1.3f)
                                .testTag("converter_year_input")
                        )
                    }

                    Button(
                        onClick = {
                            val d = dayText.toIntOrNull()?.coerceIn(1, 31) ?: 1
                            val m = monthText.toIntOrNull()?.coerceIn(1, 12) ?: 1
                            val y = yearText.toIntOrNull() ?: if (isGregToHijri) 2026 else 1448
                            resultText = if (isGregToHijri) {
                                HijriCalendarEngine.convertGregorianToHijri(y, m, d, hijriOffset).formattedAr()
                            } else {
                                val (gy, gm, gd) = HijriCalendarEngine.convertHijriToGregorian(y, m, d, hijriOffset)
                                val mName = HijriCalendarEngine.gregorianMonthsAr.getOrElse(gm - 1) { "" }
                                "${toArabicDigits(gd)} $mName ${toArabicDigits(gy)} م"
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("convert_date_button")
                    ) {
                        Icon(Icons.Filled.Event, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("تحويل التاريخ", fontWeight = FontWeight.Bold)
                    }

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "التاريخ المقابل",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = resultText,
                                style = MaterialTheme.typography.titleLarge.copy(fontFamily = AmiriFontFamily),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}
