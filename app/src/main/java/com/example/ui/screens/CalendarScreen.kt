package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Today
import com.example.ui.components.RaqeemGlassButton as Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import com.example.ui.components.RaqeemGlassIconButton as IconButton
import androidx.compose.material3.MaterialTheme
import com.example.ui.components.RaqeemGlassTextField as OutlinedTextField
import androidx.compose.material3.Scaffold
import com.example.ui.components.RaqeemGlassSurface as Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.HijriCalendarEngine
import com.example.domain.IslamicOccasion
import com.example.domain.PrayerTimeCalculator
import com.example.domain.UiSurfaceStyle
import com.example.domain.formatMinutes12hAr
import com.example.domain.toArabicDigits
import com.example.ui.LivePrayerUiState
import com.example.ui.components.IslamicSectionHeader
import com.example.ui.components.RaqeemSubScreenTopBar
import com.example.ui.components.SoftNeumorphCard
import com.example.ui.components.islamicLatticeBackground
import com.example.ui.components.softNeumorphBevel
import com.example.ui.components.softNeumorphInset
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.GoldAntique
import com.example.ui.theme.GoldLight
import com.example.ui.theme.LocalPaletteStyle
import com.example.ui.theme.LocalUiSurfaceStyle
import java.util.Calendar
import kotlin.math.abs

private enum class AlmanacPrimaryCalendar(val labelAr: String) {
    HIJRI("هجري أساسي"),
    GREGORIAN("ميلادي أساسي")
}

@Immutable
private data class DualCalendarCell(
    val julianDay: Int,
    val hijriYear: Int,
    val hijriMonth: Int,
    val hijriDay: Int,
    val gregYear: Int,
    val gregMonth: Int,
    val gregDay: Int,
    val isToday: Boolean,
    val isFriday: Boolean,
    val isWhiteDay: Boolean, // الأيام البيض 13-14-15
    val occasion: IslamicOccasion?
)

/**
 * Dual Hijri + Gregorian Sanctuary Almanac:
 * - Signature Emerald Lunar Hero with real drawn Moon Phase + Today's paired Hijri/Gregorian dates
 *   + live countdown to the next Islamic occasion
 * - Dual-Primary Calendar Grid (1-tap switch between Hijri-primary and Gregorian-primary) showing
 *   both dates harmoniously on every cell, overlapping counterpart month span, White Days (الأيام البيض),
 *   Friday accents, and joyous/solemn occasion indicators
 * - Interactive Day Inspector: tap ANY day to inspect full Hijri & Gregorian dates, relative days from
 *   today, lunar phase, Islamic occasions, AND exact prayer times for that specific date
 * - Upgraded instant Hijri <-> Gregorian Date Converter with presets & day-of-week + prayer times preview
 */
@Composable
fun CalendarScreen(
    prayerState: LivePrayerUiState,
    onBack: () -> Unit,
    onHijriOffsetChange: (Int) -> Unit,
    onOpenPrayerTimes: () -> Unit = {}
) {
    BackHandler(onBack = onBack)

    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.3f
    val wellColor = MaterialTheme.colorScheme.surfaceVariant

    val todayCal = remember(prayerState.gregorianDateAr) { Calendar.getInstance() }
    val todayGYear = todayCal.get(Calendar.YEAR)
    val todayGMonth = todayCal.get(Calendar.MONTH) + 1
    val todayGDay = todayCal.get(Calendar.DAY_OF_MONTH)
    val todayJd = remember(todayGYear, todayGMonth, todayGDay) {
        HijriCalendarEngine.gregorianToJd(todayGYear, todayGMonth, todayGDay)
    }

    val hijriOffset = prayerState.settings.hijriOffsetDays

    var selectedTab by remember { mutableIntStateOf(0) }
    var primaryMode by remember { mutableStateOf(AlmanacPrimaryCalendar.HIJRI) }
    var monthNavDirection by remember { mutableIntStateOf(1) }
    var showMonthJumpDialog by remember { mutableStateOf(false) }
    var occasionFilter by remember { mutableStateOf("all") } // all | joyous | solemn | white

    // Browsed month state for Hijri-primary and Gregorian-primary modes
    var displayHYear by remember(prayerState.hijriDate.year) { mutableIntStateOf(prayerState.hijriDate.year) }
    var displayHMonth by remember(prayerState.hijriDate.month) { mutableIntStateOf(prayerState.hijriDate.month) }
    var displayGYear by remember(todayGYear) { mutableIntStateOf(todayGYear) }
    var displayGMonth by remember(todayGMonth) { mutableIntStateOf(todayGMonth) }

    // Interactive selected day tracked by Julian Day number (works seamlessly across both calendar modes!)
    var selectedJd by remember(todayJd) { mutableIntStateOf(todayJd) }

    val nextOccasionPair = remember(prayerState.hijriDate) {
        HijriCalendarEngine.nextUpcomingOccasion(prayerState.hijriDate)
    }

    // Build all cells for the currently displayed month once per month/mode/offset change
    val gridData = remember(
        primaryMode,
        displayHYear,
        displayHMonth,
        displayGYear,
        displayGMonth,
        hijriOffset,
        todayJd
    ) {
        buildMonthGrid(
            primaryMode = primaryMode,
            hYear = displayHYear,
            hMonth = displayHMonth,
            gYear = displayGYear,
            gMonth = displayGMonth,
            hijriOffset = hijriOffset,
            todayJd = todayJd
        )
    }

    val isViewingCurrentMonth = when (primaryMode) {
        AlmanacPrimaryCalendar.HIJRI ->
            displayHYear == prayerState.hijriDate.year && displayHMonth == prayerState.hijriDate.month
        AlmanacPrimaryCalendar.GREGORIAN ->
            displayGYear == todayGYear && displayGMonth == todayGMonth
    }

    // Resolve full details for the currently selected cell (defaults to today)
    val selectedCell = remember(selectedJd, gridData, hijriOffset, todayJd) {
        gridData.cells.firstOrNull { it.julianDay == selectedJd } ?: run {
            val (gy, gm, gd) = HijriCalendarEngine.jdToGregorian(selectedJd)
            val (hy, hm, hd) = HijriCalendarEngine.jdToHijri(selectedJd + hijriOffset)
            DualCalendarCell(
                julianDay = selectedJd,
                hijriYear = hy,
                hijriMonth = hm,
                hijriDay = hd,
                gregYear = gy,
                gregMonth = gm,
                gregDay = gd,
                isToday = selectedJd == todayJd,
                isFriday = ((selectedJd + 1) % 7) == 5,
                isWhiteDay = hd in 13..15,
                occasion = HijriCalendarEngine.occasionsForDay(hm, hd).firstOrNull()
            )
        }
    }

    // Compute exact prayer times for whichever day the user tapped on the calendar!
    val selectedDayTimings = remember(
        selectedCell.gregYear,
        selectedCell.gregMonth,
        selectedCell.gregDay,
        prayerState.settings.latitude,
        prayerState.settings.longitude,
        prayerState.settings.timeZoneOffsetHours,
        prayerState.settings.calculationMethod
    ) {
        val cal = Calendar.getInstance().apply {
            set(selectedCell.gregYear, selectedCell.gregMonth - 1, selectedCell.gregDay, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        PrayerTimeCalculator.calculateForDate(
            calendar = cal,
            latitude = prayerState.settings.latitude,
            longitude = prayerState.settings.longitude,
            timeZoneOffsetHours = prayerState.settings.timeZoneOffsetHours,
            method = prayerState.settings.calculationMethod
        )
    }

    // Gather all occasions visible inside the currently displayed month (works in both Hijri & Gregorian mode!)
    val displayedOccasions = remember(gridData, occasionFilter) {
        val raw = gridData.cells.mapNotNull { cell ->
            val occs = HijriCalendarEngine.occasionsForDay(cell.hijriMonth, cell.hijriDay)
            occs.map { occ -> cell to occ }
        }.flatten()
        when (occasionFilter) {
            "joyous" -> raw.filter { it.second.isJoyous }
            "solemn" -> raw.filter { !it.second.isJoyous }
            "white" -> gridData.cells.filter { it.isWhiteDay }.map { cell ->
                cell to IslamicOccasion(
                    hijriMonth = cell.hijriMonth,
                    hijriDay = cell.hijriDay,
                    titleAr = "الأيام البيض (${toArabicDigits(cell.hijriDay)})",
                    descriptionAr = "يُستحب صيام الأيام البيض ١٣ و١٤ و١٥ من كل شهر هجري.",
                    isJoyous = true
                )
            }
            else -> raw
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            RaqeemSubScreenTopBar(
                title = "التقويم الهجري والميلادي",
                subtitle = "${prayerState.hijriDate.shortAr()} هـ  •  ${prayerState.gregorianDateAr}",
                onBack = onBack,
                actions = {
                    if (!isViewingCurrentMonth && selectedTab == 0) {
                        Surface(
                            onClick = {
                                displayHYear = prayerState.hijriDate.year
                                displayHMonth = prayerState.hijriDate.month
                                displayGYear = todayGYear
                                displayGMonth = todayGMonth
                                selectedJd = todayJd
                            },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .testTag("calendar_jump_today")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Today,
                                    contentDescription = "اليوم",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "اليوم",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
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
            // Clean 2-Tab Switcher (Almanac vs Converter)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .softNeumorphInset(
                        cornerRadius = 22.dp,
                        wellColor = wellColor,
                        isDark = isDark,
                        style = LocalUiSurfaceStyle.current,
                                primaryAccent = MaterialTheme.colorScheme.primary,
                                secondaryAccent = MaterialTheme.colorScheme.secondary
                    )
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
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
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 10.dp)
                        )
                    }
                }
            }

            if (selectedTab == 0) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 680.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // 1. SIGNATURE CENTERPIECE: Sanctuary Lunar Almanac Hero
                    item(key = "almanac_lunar_hero", contentType = "hero") {
                        LunarAlmanacHeroCard(
                            hijriDate = prayerState.hijriDate,
                            gregorianDateAr = prayerState.gregorianDateAr,
                            nextOccasion = nextOccasionPair.first,
                            daysUntilNextOccasion = nextOccasionPair.second
                        )
                    }

                    // 2. DUAL HIJRI + GREGORIAN INTERACTIVE CALENDAR CARD
                    item(key = "dual_calendar_card", contentType = "calendar_grid") {
                        SoftNeumorphCard(
                            cornerRadius = 24.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(15.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // Dual-primary calendar mode toggle + quick return to Today
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .softNeumorphInset(
                                                cornerRadius = 14.dp,
                                                wellColor = wellColor,
                                                isDark = isDark,
                                                style = LocalUiSurfaceStyle.current,
                                primaryAccent = MaterialTheme.colorScheme.primary,
                                secondaryAccent = MaterialTheme.colorScheme.secondary
                                            )
                                            .padding(3.dp),
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        AlmanacPrimaryCalendar.entries.forEach { mode ->
                                            val chosen = primaryMode == mode
                                            Surface(
                                                onClick = {
                                                    if (primaryMode != mode) {
                                                        // Keep the user anchored on the currently selected day's month!
                                                        displayHYear = selectedCell.hijriYear
                                                        displayHMonth = selectedCell.hijriMonth
                                                        displayGYear = selectedCell.gregYear
                                                        displayGMonth = selectedCell.gregMonth
                                                        primaryMode = mode
                                                    }
                                                },
                                                shape = RoundedCornerShape(11.dp),
                                                color = Color.Transparent,
                                                modifier = Modifier
                                                    .then(
                                                        if (chosen) {
                                                            Modifier.softNeumorphBevel(
                                                                cornerRadius = 11.dp,
                                                                surfaceColor = MaterialTheme.colorScheme.surface,
                                                                isDark = isDark,
                                                                accentRim = MaterialTheme.colorScheme.primary,
                                                                style = LocalUiSurfaceStyle.current,
                                primaryAccent = MaterialTheme.colorScheme.primary,
                                secondaryAccent = MaterialTheme.colorScheme.secondary
                                                            )
                                                        } else {
                                                            Modifier
                                                        }
                                                    )
                                                    .testTag("calendar_mode_${mode.name.lowercase()}")
                                            ) {
                                                Text(
                                                    text = mode.labelAr,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = if (chosen) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (chosen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                                                )
                                            }
                                        }
                                    }

                                    Surface(
                                        shape = CircleShape,
                                        color = GoldAntique.copy(alpha = 0.14f)
                                    ) {
                                        Text(
                                            text = "${toArabicDigits(gridData.cells.size)} يوماً",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (isDark) GoldLight else Color(0xFF7B5618),
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }

                                // Month Navigation Row with Dual Primary + Counterpart Month Span (48dp touch targets + quick jump)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(
                                        onClick = {
                                            monthNavDirection = -1
                                            if (primaryMode == AlmanacPrimaryCalendar.HIJRI) {
                                                if (displayHMonth == 1) {
                                                    displayHMonth = 12
                                                    displayHYear -= 1
                                                } else {
                                                    displayHMonth -= 1
                                                }
                                            } else {
                                                if (displayGMonth == 1) {
                                                    displayGMonth = 12
                                                    displayGYear -= 1
                                                } else {
                                                    displayGMonth -= 1
                                                }
                                            }
                                        },
                                        modifier = Modifier.testTag("prev_hijri_month")
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .background(wellColor),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                Icons.Filled.ChevronRight,
                                                contentDescription = "الشهر السابق",
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }

                                    AnimatedContent(
                                        targetState = gridData.primaryTitleAr to gridData.secondarySpanAr,
                                        transitionSpec = {
                                            val dir = monthNavDirection
                                            (fadeIn(tween(180)) + slideInHorizontally(tween(180)) { w -> if (dir > 0) -w / 5 else w / 5 }) togetherWith
                                                (fadeOut(tween(130)) + slideOutHorizontally(tween(130)) { w -> if (dir > 0) w / 5 else -w / 5 })
                                        },
                                        label = "month_header_anim",
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { showMonthJumpDialog = true }
                                            .padding(vertical = 4.dp)
                                            .testTag("calendar_month_jump_trigger")
                                    ) { (primaryTitle, secondarySpan) ->
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                text = "$primaryTitle ▾",
                                                style = MaterialTheme.typography.headlineSmall.copy(
                                                    fontFamily = AmiriFontFamily,
                                                    fontSize = 24.sp
                                                ),
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.Bold,
                                                textAlign = TextAlign.Center,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = secondarySpan,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                textAlign = TextAlign.Center,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    IconButton(
                                        onClick = {
                                            monthNavDirection = 1
                                            if (primaryMode == AlmanacPrimaryCalendar.HIJRI) {
                                                if (displayHMonth == 12) {
                                                    displayHMonth = 1
                                                    displayHYear += 1
                                                } else {
                                                    displayHMonth += 1
                                                }
                                            } else {
                                                if (displayGMonth == 12) {
                                                    displayGMonth = 1
                                                    displayGYear += 1
                                                } else {
                                                    displayGMonth += 1
                                                }
                                            }
                                        },
                                        modifier = Modifier.testTag("next_hijri_month")
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .background(wellColor),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                Icons.Filled.ChevronLeft,
                                                contentDescription = "الشهر التالي",
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }

                                HorizontalDivider(
                                    thickness = 0.6.dp,
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )

                                // Weekday Headers (Sat -> Fri, Friday emphasized in Primary)
                                val headers = listOf("سبت", "أحد", "إثنين", "ثلاثاء", "أربعاء", "خميس", "جمعة")
                                Row(modifier = Modifier.fillMaxWidth()) {
                                    headers.forEachIndexed { i, day ->
                                        Text(
                                            text = day,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (i == 6) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontWeight = if (i == 6) FontWeight.ExtraBold else FontWeight.SemiBold,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }

                                // Dual-Date Calendar Grid Cells with Directional Slide Transition
                                AnimatedContent(
                                    targetState = gridData,
                                    transitionSpec = {
                                        val dir = monthNavDirection
                                        (fadeIn(tween(180)) + slideInHorizontally(tween(180)) { w -> if (dir > 0) -w / 6 else w / 6 }) togetherWith
                                            (fadeOut(tween(120)) + slideOutHorizontally(tween(120)) { w -> if (dir > 0) w / 6 else -w / 6 })
                                    },
                                    label = "calendar_grid_slide"
                                ) { currentGrid ->
                                    val totalCells = currentGrid.startCol + currentGrid.cells.size
                                    val numRows = (totalCells + 6) / 7
                                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                        for (row in 0 until numRows) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                for (col in 0 until 7) {
                                                    val idx = row * 7 + col - currentGrid.startCol
                                                    val cell = currentGrid.cells.getOrNull(idx)
                                                    if (cell != null) {
                                                        DualDateCellView(
                                                            cell = cell,
                                                            primaryMode = primaryMode,
                                                            isSelected = cell.julianDay == selectedJd,
                                                            wellColor = wellColor,
                                                            isDark = isDark,
                                                            onClick = { selectedJd = cell.julianDay },
                                                            modifier = Modifier.weight(1f)
                                                        )
                                                    } else {
                                                        Spacer(modifier = Modifier.weight(1f))
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                // Subtle Color Legend Strip (encodes meaning without clutter)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 2.dp),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CalendarLegendDot(color = MaterialTheme.colorScheme.primary, label = "اليوم / ولادة")
                                    CalendarLegendDot(color = GoldAntique, label = "الأيام البيض")
                                    CalendarLegendDot(color = Color(0xFFD97706), label = "مناسبة")
                                }

                                // Crescent Sighting Adjustment Stepper
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .softNeumorphInset(
                                            cornerRadius = 15.dp,
                                            wellColor = wellColor,
                                            isDark = isDark,
                                            style = LocalUiSurfaceStyle.current,
                                primaryAccent = MaterialTheme.colorScheme.primary,
                                secondaryAccent = MaterialTheme.colorScheme.secondary
                                        )
                                        .padding(horizontal = 12.dp, vertical = 3.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.NightsStay,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "تعديل رؤية الهلال:",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = { onHijriOffsetChange((hijriOffset - 1).coerceAtLeast(-2)) },
                                            modifier = Modifier.testTag("hijri_offset_minus")
                                        ) {
                                            Icon(Icons.Filled.Remove, contentDescription = "إنقاص يوم", tint = MaterialTheme.colorScheme.primary)
                                        }
                                        val offsetStr = when {
                                            hijriOffset > 0 -> "+${toArabicDigits(hijriOffset)}"
                                            else -> toArabicDigits(hijriOffset)
                                        }
                                        Text(
                                            text = offsetStr,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        IconButton(
                                            onClick = { onHijriOffsetChange((hijriOffset + 1).coerceAtMost(2)) },
                                            modifier = Modifier.testTag("hijri_offset_plus")
                                        ) {
                                            Icon(Icons.Filled.Add, contentDescription = "زيادة يوم", tint = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 3. INTERACTIVE SELECTED-DAY INSPECTOR (Full Dual Date + Lunar Phase + Day's Prayer Times!)
                    item(key = "selected_day_inspector", contentType = "day_inspector") {
                        SelectedDayAlmanacCard(
                            cell = selectedCell,
                            daysFromToday = selectedCell.julianDay - todayJd,
                            cityNameAr = prayerState.settings.cityNameAr,
                            fajrMin = selectedDayTimings.fajrMinutes,
                            dhuhrMin = selectedDayTimings.dhuhrMinutes,
                            asrMin = selectedDayTimings.asrMinutes,
                            maghribMin = selectedDayTimings.maghribMinutes,
                            ishaMin = selectedDayTimings.ishaMinutes,
                            isDark = isDark,
                            onOpenPrayerTimes = onOpenPrayerTimes
                        )
                    }

                    // 4. MONTHLY ISLAMIC OCCASIONS WITH FILTER CHIPS
                    item(key = "occasions_header", contentType = "section_header") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            IslamicSectionHeader(title = "مناسبات ${gridData.primaryTitleAr}")
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                val filters = listOf(
                                    "all" to "الكل",
                                    "joyous" to "أفراح ومواليد",
                                    "solemn" to "أحزان وشهادات",
                                    "white" to "الأيام البيض"
                                )
                                items(filters, key = { it.first }) { (key, label) ->
                                    val selected = occasionFilter == key
                                    Surface(
                                        onClick = { occasionFilter = key },
                                        shape = CircleShape,
                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                        modifier = Modifier.testTag("calendar_occ_filter_$key")
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (displayedOccasions.isEmpty()) {
                        item(key = "no_occasions", contentType = "empty") {
                            SoftNeumorphCard(
                                cornerRadius = 18.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "لا توجد مناسبات مطابقة للتصفية الحالية خلال هذا الشهر — يمكنك تغيير الفلتر أو تصفّح الأشهر الأخرى.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    } else {
                        items(
                            items = displayedOccasions,
                            key = { (cell, occ) -> "${cell.julianDay}_${occ.titleAr}" },
                            contentType = { "occasion_row" }
                        ) { (cell, occ) ->
                            val isSelectedOcc = cell.julianDay == selectedJd
                            val gMonthName = HijriCalendarEngine.gregorianMonthsAr.getOrElse(cell.gregMonth - 1) { "" }
                            val hMonthName = HijriCalendarEngine.hijriMonthsAr.getOrElse(cell.hijriMonth - 1) { "" }
                            val accent = if (occ.isJoyous) MaterialTheme.colorScheme.primary else Color(0xFFD97706)

                            SoftNeumorphCard(
                                onClick = { selectedJd = cell.julianDay },
                                cornerRadius = 20.dp,
                                accentRim = if (isSelectedOcc) GoldAntique else accent.copy(alpha = 0.35f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    // Dual-date badge column
                                    Column(
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(accent.copy(alpha = 0.14f)),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = toArabicDigits(cell.hijriDay),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = accent
                                        )
                                        Text(
                                            text = "${toArabicDigits(cell.gregDay)} ${gMonthName.take(5)}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                    }

                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = occ.titleAr,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.weight(1f)
                                            )
                                            val diff = cell.julianDay - todayJd
                                            val relText = formatRelativeDaysAr(diff)
                                            Surface(
                                                shape = CircleShape,
                                                color = accent.copy(alpha = 0.12f)
                                            ) {
                                                Text(
                                                    text = relText,
                                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                    fontWeight = FontWeight.Bold,
                                                    color = accent,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = "${toArabicDigits(cell.hijriDay)} $hMonthName • ${toArabicDigits(cell.gregDay)} $gMonthName ${toArabicDigits(cell.gregYear)} م",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = accent,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            text = occ.descriptionAr,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item { Spacer(Modifier.height(14.dp)) }
                }
            } else {
                DateConverterContent(
                    hijriOffset = hijriOffset,
                    todayJd = todayJd,
                    prayerState = prayerState
                )
            }
        }
    }

    if (showMonthJumpDialog) {
        val isHijriMode = primaryMode == AlmanacPrimaryCalendar.HIJRI
        var pickerYear by remember(showMonthJumpDialog, primaryMode) {
            mutableIntStateOf(if (isHijriMode) displayHYear else displayGYear)
        }
        val monthNames = if (isHijriMode) HijriCalendarEngine.hijriMonthsAr else HijriCalendarEngine.gregorianMonthsAr
        val currentMonth = if (isHijriMode) displayHMonth else displayGMonth
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showMonthJumpDialog = false },
            title = {
                Text(
                    text = if (isHijriMode) "الانتقال السريع (هجري)" else "الانتقال السريع (ميلادي)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { pickerYear -= 1 }) {
                            Icon(Icons.Filled.Remove, contentDescription = "السنة السابقة")
                        }
                        Text(
                            text = "${toArabicDigits(pickerYear)} ${if (isHijriMode) "هـ" else "م"}",
                            style = MaterialTheme.typography.titleLarge.copy(fontFamily = AmiriFontFamily),
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(onClick = { pickerYear += 1 }) {
                            Icon(Icons.Filled.Add, contentDescription = "السنة التالية")
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (row in 0 until 4) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                for (col in 0 until 3) {
                                    val mIdx = row * 3 + col + 1
                                    val isChosen = mIdx == currentMonth &&
                                        pickerYear == (if (isHijriMode) displayHYear else displayGYear)
                                    Surface(
                                        onClick = {
                                            if (isHijriMode) {
                                                displayHYear = pickerYear
                                                displayHMonth = mIdx
                                            } else {
                                                displayGYear = pickerYear
                                                displayGMonth = mIdx
                                            }
                                            showMonthJumpDialog = false
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isChosen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = monthNames.getOrElse(mIdx - 1) { "" },
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (isChosen) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isChosen) Color.White else MaterialTheme.colorScheme.onSurface,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 10.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                com.example.ui.components.RaqeemGlassTextButton(onClick = { showMonthJumpDialog = false }) {
                    Text("إغلاق")
                }
            }
        )
    }
}

@Immutable
private data class MonthGridData(
    val primaryTitleAr: String,
    val secondarySpanAr: String,
    val startCol: Int,
    val cells: List<DualCalendarCell>
)

private fun buildMonthGrid(
    primaryMode: AlmanacPrimaryCalendar,
    hYear: Int,
    hMonth: Int,
    gYear: Int,
    gMonth: Int,
    hijriOffset: Int,
    todayJd: Int
): MonthGridData {
    val cells = ArrayList<DualCalendarCell>(31)
    if (primaryMode == AlmanacPrimaryCalendar.HIJRI) {
        val len = HijriCalendarEngine.hijriMonthLength(hYear, hMonth)
        val firstDow = HijriCalendarEngine.firstDayOfWeekForHijriMonth(hYear, hMonth, hijriOffset)
        val startCol = dayOfWeekToSaturdayCol(firstDow)
        val firstJd = HijriCalendarEngine.hijriToJd(hYear, hMonth, 1) - hijriOffset

        for (d in 1..len) {
            val jd = firstJd + (d - 1)
            val (gy, gm, gd) = HijriCalendarEngine.jdToGregorian(jd)
            val isFri = ((startCol + (d - 1)) % 7) == 6
            cells.add(
                DualCalendarCell(
                    julianDay = jd,
                    hijriYear = hYear,
                    hijriMonth = hMonth,
                    hijriDay = d,
                    gregYear = gy,
                    gregMonth = gm,
                    gregDay = gd,
                    isToday = jd == todayJd,
                    isFriday = isFri,
                    isWhiteDay = d in 13..15,
                    occasion = HijriCalendarEngine.occasionsForDay(hMonth, d).firstOrNull()
                )
            )
        }
        val firstCell = cells.first()
        val lastCell = cells.last()
        val gSpan = if (firstCell.gregMonth == lastCell.gregMonth && firstCell.gregYear == lastCell.gregYear) {
            "${HijriCalendarEngine.gregorianMonthsAr[firstCell.gregMonth - 1]} ${toArabicDigits(firstCell.gregYear)} م"
        } else if (firstCell.gregYear == lastCell.gregYear) {
            "${HijriCalendarEngine.gregorianMonthsAr[firstCell.gregMonth - 1]} — ${HijriCalendarEngine.gregorianMonthsAr[lastCell.gregMonth - 1]} ${toArabicDigits(firstCell.gregYear)} م"
        } else {
            "${HijriCalendarEngine.gregorianMonthsAr[firstCell.gregMonth - 1]} ${toArabicDigits(firstCell.gregYear)} — ${HijriCalendarEngine.gregorianMonthsAr[lastCell.gregMonth - 1]} ${toArabicDigits(lastCell.gregYear)} م"
        }
        val primaryTitle = "${HijriCalendarEngine.hijriMonthsAr[hMonth - 1]} ${toArabicDigits(hYear)} هـ"
        return MonthGridData(primaryTitle, gSpan, startCol, cells)
    } else {
        val len = HijriCalendarEngine.gregorianMonthLength(gYear, gMonth)
        val firstDow = HijriCalendarEngine.firstDayOfWeekForGregorianMonth(gYear, gMonth)
        val startCol = dayOfWeekToSaturdayCol(firstDow)
        val firstJd = HijriCalendarEngine.gregorianToJd(gYear, gMonth, 1)

        for (d in 1..len) {
            val jd = firstJd + (d - 1)
            val (hy, hm, hd) = HijriCalendarEngine.jdToHijri(jd + hijriOffset)
            val isFri = ((startCol + (d - 1)) % 7) == 6
            cells.add(
                DualCalendarCell(
                    julianDay = jd,
                    hijriYear = hy,
                    hijriMonth = hm,
                    hijriDay = hd,
                    gregYear = gYear,
                    gregMonth = gMonth,
                    gregDay = d,
                    isToday = jd == todayJd,
                    isFriday = isFri,
                    isWhiteDay = hd in 13..15,
                    occasion = HijriCalendarEngine.occasionsForDay(hm, hd).firstOrNull()
                )
            )
        }
        val firstCell = cells.first()
        val lastCell = cells.last()
        val hSpan = if (firstCell.hijriMonth == lastCell.hijriMonth && firstCell.hijriYear == lastCell.hijriYear) {
            "${HijriCalendarEngine.hijriMonthsAr[firstCell.hijriMonth - 1]} ${toArabicDigits(firstCell.hijriYear)} هـ"
        } else if (firstCell.hijriYear == lastCell.hijriYear) {
            "${HijriCalendarEngine.hijriMonthsAr[firstCell.hijriMonth - 1]} — ${HijriCalendarEngine.hijriMonthsAr[lastCell.hijriMonth - 1]} ${toArabicDigits(firstCell.hijriYear)} هـ"
        } else {
            "${HijriCalendarEngine.hijriMonthsAr[firstCell.hijriMonth - 1]} ${toArabicDigits(firstCell.hijriYear)} — ${HijriCalendarEngine.hijriMonthsAr[lastCell.hijriMonth - 1]} ${toArabicDigits(lastCell.hijriYear)} هـ"
        }
        val primaryTitle = "${HijriCalendarEngine.gregorianMonthsAr[gMonth - 1]} ${toArabicDigits(gYear)} م"
        return MonthGridData(primaryTitle, hSpan, startCol, cells)
    }
}

private fun dayOfWeekToSaturdayCol(dayOfWeek: Int): Int = when (dayOfWeek) {
    Calendar.SATURDAY -> 0
    Calendar.SUNDAY -> 1
    Calendar.MONDAY -> 2
    Calendar.TUESDAY -> 3
    Calendar.WEDNESDAY -> 4
    Calendar.THURSDAY -> 5
    else -> 6
}

/**
 * Signature visual centerpiece: Deep Emerald Sanctuary Lunar Almanac Banner with a real drawn
 * golden lunar phase corresponding to today's Hijri day + paired Gregorian date + next occasion countdown.
 */
@Composable
private fun LunarAlmanacHeroCard(
    hijriDate: com.example.domain.HijriDate,
    gregorianDateAr: String,
    nextOccasion: IslamicOccasion,
    daysUntilNextOccasion: Int
) {
    val lunarPhaseLabel = remember(hijriDate.day) { HijriCalendarEngine.lunarPhaseNameAr(hijriDate.day) }
    val activePalette = LocalPaletteStyle.current

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(activePalette.heroDeep, activePalette.heroMid, activePalette.heroBright)
                )
            )
            .islamicLatticeBackground(
                patternColor = Color.White.copy(alpha = 0.055f),
                cellSizeDp = 42.dp
            )
            .padding(18.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = hijriDate.dayOfWeekAr,
                        style = MaterialTheme.typography.labelLarge,
                        color = GoldLight,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${toArabicDigits(hijriDate.day)} ${hijriDate.monthNameAr} ${toArabicDigits(hijriDate.year)} هـ",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = AmiriFontFamily,
                            fontSize = 25.sp
                        ),
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = gregorianDateAr,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                // Real Lunar Phase Medallion for today's Hijri day
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    LunarPhaseCanvas(
                        hijriDay = hijriDate.day,
                        modifier = Modifier.size(58.dp)
                    )
                    Text(
                        text = lunarPhaseLabel.substringBefore(" •"),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = GoldLight.copy(alpha = 0.92f),
                        maxLines = 1
                    )
                }
            }

            // Next Islamic Occasion Countdown Bar
            Surface(
                shape = RoundedCornerShape(15.dp),
                color = Color.Black.copy(alpha = 0.22f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = GoldLight,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = nextOccasion.titleAr,
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = GoldLight.copy(alpha = 0.22f)
                    ) {
                        Text(
                            text = if (daysUntilNextOccasion == 0) {
                                "اليوم"
                            } else if (daysUntilNextOccasion == 1) {
                                "غداً"
                            } else {
                                "بعد ${toArabicDigits(daysUntilNextOccasion)} يوم"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldLight,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Draws the realistic golden lunar disc phase for Hijri day 1..30 with zero allocations.
 */
@Composable
private fun LunarPhaseCanvas(
    hijriDay: Int,
    modifier: Modifier = Modifier
) {
    val phaseFraction = remember(hijriDay) { ((hijriDay.coerceIn(1, 30) - 1) / 29.5f).coerceIn(0f, 1f) }
    Canvas(modifier = modifier) {
        val r = size.minDimension * 0.42f
        val c = center
        // Soft lunar aura
        drawCircle(
            color = GoldLight.copy(alpha = 0.14f),
            radius = r * 1.18f,
            center = c
        )
        // Dark lunar shadow base
        drawCircle(
            color = Color(0xFF0A241E),
            radius = r,
            center = c
        )
        // Illuminated hemisphere & waxing/waning terminator
        val waxing = phaseFraction <= 0.5f
        val illum = HijriCalendarEngine.lunarIlluminationFraction(hijriDay)
        if (illum > 0.92f) {
            drawCircle(color = GoldLight, radius = r, center = c)
        } else {
            val startAngle = if (waxing) -90f else 90f
            drawArc(
                color = GoldLight,
                startAngle = startAngle,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(c.x - r, c.y - r),
                size = Size(r * 2f, r * 2f)
            )
            // Sculpt crescent/gibbous oval terminator
            val ovalHalfW = abs(1f - 2f * illum) * r
            val ovalColor = if (illum < 0.5f) Color(0xFF0A241E) else GoldLight
            drawOval(
                color = ovalColor,
                topLeft = Offset(c.x - ovalHalfW, c.y - r),
                size = Size(ovalHalfW * 2f, r * 2f)
            )
        }
        drawCircle(
            color = GoldLight.copy(alpha = 0.55f),
            radius = r,
            center = c,
            style = Stroke(width = 1.4.dp.toPx())
        )
    }
}

@Composable
private fun DualDateCellView(
    cell: DualCalendarCell,
    primaryMode: AlmanacPrimaryCalendar,
    isSelected: Boolean,
    wellColor: Color,
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val primaryNum = if (primaryMode == AlmanacPrimaryCalendar.HIJRI) cell.hijriDay else cell.gregDay
    val secondaryNum = if (primaryMode == AlmanacPrimaryCalendar.HIJRI) cell.gregDay else cell.hijriDay
    val secondaryStartsMonth = secondaryNum == 1

    val cellBg = when {
        cell.isToday -> MaterialTheme.colorScheme.primary
        isSelected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
        cell.occasion != null -> {
            if (cell.occasion.isJoyous) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
            else Color(0xFFD97706).copy(alpha = 0.14f)
        }
        cell.isFriday -> MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.12f else 0.07f)
        else -> wellColor.copy(alpha = 0.52f)
    }

    val primaryColor = when {
        cell.isToday -> MaterialTheme.colorScheme.onPrimary
        isSelected -> MaterialTheme.colorScheme.primary
        cell.isFriday -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.onSurface
    }
    val secondaryColor = when {
        cell.isToday -> MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.84f)
        secondaryStartsMonth -> if (isDark) GoldLight else Color(0xFF9A6B1A)
        else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.82f)
    }

    Box(
        modifier = modifier
            .aspectRatio(0.86f)
            .clip(RoundedCornerShape(12.dp))
            .background(cellBg)
            .clickable(onClick = onClick)
            .padding(vertical = 3.dp, horizontal = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxSize()
        ) {
            // Top micro-indicator row (White Days / Occasion dot)
            Row(
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.height(6.dp)
            ) {
                if (cell.occasion != null) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    cell.isToday -> GoldLight
                                    cell.occasion.isJoyous -> MaterialTheme.colorScheme.primary
                                    else -> Color(0xFFD97706)
                                }
                            )
                    )
                }
                if (cell.isWhiteDay) {
                    Box(
                        modifier = Modifier
                            .size(4.5.dp)
                            .clip(CircleShape)
                            .background(if (cell.isToday) Color.White.copy(alpha = 0.85f) else GoldAntique)
                    )
                }
            }

            // Primary calendar day numeral (bold & legible)
            Text(
                text = toArabicDigits(primaryNum),
                style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp),
                fontWeight = FontWeight.ExtraBold,
                color = primaryColor,
                maxLines = 1
            )

            // Paired secondary calendar day numeral (marks 1st of counterpart month distinctly)
            Text(
                text = if (secondaryStartsMonth) {
                    val mName = if (primaryMode == AlmanacPrimaryCalendar.HIJRI) {
                        HijriCalendarEngine.gregorianMonthsAr.getOrElse(cell.gregMonth - 1) { "" }.take(3)
                    } else {
                        HijriCalendarEngine.hijriMonthsAr.getOrElse(cell.hijriMonth - 1) { "" }.take(3)
                    }
                    "١ $mName"
                } else {
                    toArabicDigits(secondaryNum)
                },
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = if (secondaryStartsMonth) 8.5.sp else 10.sp
                ),
                fontWeight = if (secondaryStartsMonth) FontWeight.Bold else FontWeight.Medium,
                color = secondaryColor,
                maxLines = 1,
                overflow = TextOverflow.Clip
            )
        }
    }
}

@Composable
private fun CalendarLegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * Interactive Day Inspector card displayed below the calendar grid whenever any day is tapped:
 * Shows paired Hijri & Gregorian dates, weekday, lunar phase, occasion, AND that exact date's prayer times!
 */
@Composable
private fun SelectedDayAlmanacCard(
    cell: DualCalendarCell,
    daysFromToday: Int,
    cityNameAr: String,
    fajrMin: Int,
    dhuhrMin: Int,
    asrMin: Int,
    maghribMin: Int,
    ishaMin: Int,
    isDark: Boolean,
    onOpenPrayerTimes: () -> Unit = {}
) {
    val cal = remember(cell.gregYear, cell.gregMonth, cell.gregDay) {
        Calendar.getInstance().apply {
            set(cell.gregYear, cell.gregMonth - 1, cell.gregDay, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }
    val dowAr = HijriCalendarEngine.weekDaysAr[cal.get(Calendar.DAY_OF_WEEK)] ?: ""
    val hMonthName = HijriCalendarEngine.hijriMonthsAr.getOrElse(cell.hijriMonth - 1) { "" }
    val gMonthName = HijriCalendarEngine.gregorianMonthsAr.getOrElse(cell.gregMonth - 1) { "" }
    val lunarLabel = HijriCalendarEngine.lunarPhaseNameAr(cell.hijriDay)
    val relLabel = formatRelativeDaysAr(daysFromToday)

    SoftNeumorphCard(
        cornerRadius = 22.dp,
        accentRim = GoldAntique.copy(alpha = 0.45f),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("selected_day_inspector_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = "$dowAr، ${toArabicDigits(cell.hijriDay)} $hMonthName ${toArabicDigits(cell.hijriYear)} هـ",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = AmiriFontFamily,
                            fontSize = 20.sp
                        ),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "${toArabicDigits(cell.gregDay)} $gMonthName ${toArabicDigits(cell.gregYear)} م  •  $lunarLabel",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = relLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            if (cell.occasion != null) {
                val accent = if (cell.occasion.isJoyous) MaterialTheme.colorScheme.primary else Color(0xFFD97706)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = accent.copy(alpha = 0.12f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = cell.occasion.titleAr,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = accent
                        )
                        Text(
                            text = cell.occasion.descriptionAr,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            HorizontalDivider(
                thickness = 0.6.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )

            // Exact Prayer Times strip for this tapped day + direct jump to Prayer Times screen
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "مواقيت الصلاة لهذا اليوم في $cityNameAr",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        onClick = onOpenPrayerTimes,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                        modifier = Modifier.testTag("calendar_open_prayer_times_btn")
                    ) {
                        Text(
                            text = "المواقيت الكاملة",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    val prayers = listOf(
                        "الفجر" to fajrMin,
                        "الظهر" to dhuhrMin,
                        "العصر" to asrMin,
                        "المغرب" to maghribMin,
                        "العشاء" to ishaMin
                    )
                    prayers.forEach { (name, mins) ->
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.55f else 0.72f)
                                )
                                .padding(vertical = 8.dp, horizontal = 3.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = name,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = formatMinutes12hAr(mins).replace(" ص", "").replace(" م", ""),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatRelativeDaysAr(diffDays: Int): String = when {
    diffDays == 0 -> "اليوم"
    diffDays == 1 -> "غداً"
    diffDays == -1 -> "أمس"
    diffDays > 1 -> "بعد ${toArabicDigits(diffDays)} يوم"
    else -> "قبل ${toArabicDigits(-diffDays)} يوم"
}

@Immutable
private data class ConvertedDateSummary(
    val formattedAr: String,
    val lunarLabel: String,
    val diffDays: Int,
    val gregYear: Int,
    val gregMonth: Int,
    val gregDay: Int
)

@Composable
private fun DateConverterContent(
    hijriOffset: Int,
    todayJd: Int,
    prayerState: LivePrayerUiState
) {
    val todayCal = remember { Calendar.getInstance() }
    val todayHijri = remember(hijriOffset) { HijriCalendarEngine.fromGregorian(todayCal, hijriOffset) }

    var isGregToHijri by remember { mutableStateOf(true) }
    var yearText by remember { mutableStateOf(todayCal.get(Calendar.YEAR).toString()) }
    var monthText by remember { mutableStateOf((todayCal.get(Calendar.MONTH) + 1).toString()) }
    var dayText by remember { mutableStateOf(todayCal.get(Calendar.DAY_OF_MONTH).toString()) }

    val converted = remember(isGregToHijri, yearText, monthText, dayText, hijriOffset) {
        val d = dayText.toIntOrNull()?.coerceIn(1, 31) ?: 1
        val m = monthText.toIntOrNull()?.coerceIn(1, 12) ?: 1
        val y = yearText.toIntOrNull()?.coerceIn(1, 9999) ?: if (isGregToHijri) todayCal.get(Calendar.YEAR) else todayHijri.year
        if (isGregToHijri) {
            val h = HijriCalendarEngine.convertGregorianToHijri(y, m, d, hijriOffset)
            val jd = HijriCalendarEngine.gregorianToJd(y, m, d)
            ConvertedDateSummary(
                formattedAr = h.formattedAr(),
                lunarLabel = HijriCalendarEngine.lunarPhaseNameAr(h.day),
                diffDays = jd - todayJd,
                gregYear = y,
                gregMonth = m,
                gregDay = d
            )
        } else {
            val (gy, gm, gd) = HijriCalendarEngine.convertHijriToGregorian(y, m, d, hijriOffset)
            val cal = Calendar.getInstance().apply {
                set(gy, gm - 1, gd, 12, 0, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val dow = HijriCalendarEngine.weekDaysAr[cal.get(Calendar.DAY_OF_WEEK)] ?: ""
            val mName = HijriCalendarEngine.gregorianMonthsAr.getOrElse(gm - 1) { "" }
            val jd = HijriCalendarEngine.gregorianToJd(gy, gm, gd)
            ConvertedDateSummary(
                formattedAr = "$dow، ${toArabicDigits(gd)} $mName ${toArabicDigits(gy)} م",
                lunarLabel = HijriCalendarEngine.lunarPhaseNameAr(d.coerceIn(1, 30)),
                diffDays = jd - todayJd,
                gregYear = gy,
                gregMonth = gm,
                gregDay = gd
            )
        }
    }

    val convertedTimings = remember(
        converted.gregYear,
        converted.gregMonth,
        converted.gregDay,
        prayerState.settings.latitude,
        prayerState.settings.longitude,
        prayerState.settings.timeZoneOffsetHours,
        prayerState.settings.calculationMethod
    ) {
        val cal = Calendar.getInstance().apply {
            set(converted.gregYear, converted.gregMonth - 1, converted.gregDay, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        PrayerTimeCalculator.calculateForDate(
            calendar = cal,
            latitude = prayerState.settings.latitude,
            longitude = prayerState.settings.longitude,
            timeZoneOffsetHours = prayerState.settings.timeZoneOffsetHours,
            method = prayerState.settings.calculationMethod
        )
    }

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
                        Column {
                            Text(
                                text = if (isGregToHijri) "من ميلادي إلى هجري" else "من هجري إلى ميلادي",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "تحويل فوري دقيق مع اسم اليوم ومنزلة القمر",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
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
                            Spacer(Modifier.width(5.dp))
                            Text("تبديل")
                        }
                    }

                    // Quick Preset Chips for Popular Islamic Dates
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val presets = listOf(
                            Triple("اليوم", true, Triple(todayCal.get(Calendar.YEAR), todayCal.get(Calendar.MONTH) + 1, todayCal.get(Calendar.DAY_OF_MONTH))),
                            Triple("غرة رمضان", false, Triple(todayHijri.year + if (todayHijri.month > 9) 1 else 0, 9, 1)),
                            Triple("عيد الفطر", false, Triple(todayHijri.year + if (todayHijri.month > 10) 1 else 0, 10, 1)),
                            Triple("يوم عاشوراء", false, Triple(todayHijri.year + if (todayHijri.month > 1 || (todayHijri.month == 1 && todayHijri.day > 10)) 1 else 0, 1, 10)),
                            Triple("عيد الغدير", false, Triple(todayHijri.year + if (todayHijri.month == 12 && todayHijri.day > 18) 1 else 0, 12, 18))
                        )
                        items(presets) { (label, gregMode, ymd) ->
                            Surface(
                                onClick = {
                                    isGregToHijri = gregMode
                                    yearText = ymd.first.toString()
                                    monthText = ymd.second.toString()
                                    dayText = ymd.third.toString()
                                },
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                                )
                            }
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
                        onClick = { /* Live instant conversion already keeps result synced */ },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("convert_date_button")
                    ) {
                        Icon(Icons.Filled.Event, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("التحويل الفوري نشط", fontWeight = FontWeight.Bold)
                    }

                    // Rich Result Card
                    val converterPalette = LocalPaletteStyle.current
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                Brush.linearGradient(listOf(converterPalette.heroDeep, converterPalette.heroMid))
                            )
                            .padding(18.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "التاريخ المقابل (${formatRelativeDaysAr(converted.diffDays)})",
                                style = MaterialTheme.typography.labelMedium,
                                color = GoldLight,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = converted.formattedAr,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 23.sp
                                ),
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "منزلة القمر: ${converted.lunarLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                            Spacer(Modifier.height(4.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color.Black.copy(alpha = 0.22f))
                                    .padding(vertical = 8.dp, horizontal = 6.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                listOf(
                                    "الفجر" to convertedTimings.fajrMinutes,
                                    "الظهر" to convertedTimings.dhuhrMinutes,
                                    "المغرب" to convertedTimings.maghribMinutes
                                ).forEach { (label, mins) ->
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                            color = GoldLight.copy(alpha = 0.85f)
                                        )
                                        Text(
                                            text = formatMinutes12hAr(mins),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
