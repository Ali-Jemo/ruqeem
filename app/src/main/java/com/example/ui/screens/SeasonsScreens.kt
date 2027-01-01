package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TouchApp
import com.example.ui.components.RaqeemGlassButton as Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import com.example.ui.components.RaqeemGlassIconButton as IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import com.example.ui.components.RaqeemGlassSurface as Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.seed.AdhkarAndSeasonsCatalog
import com.example.domain.HijriCalendarEngine
import com.example.domain.MonthlyPrayerRow
import com.example.domain.PrayerTimeCalculator
import com.example.domain.UiSurfaceStyle
import com.example.domain.UserSettings
import com.example.domain.formatMinutes12hAr
import com.example.domain.toArabicDigits
import com.example.service.ExportUtils
import com.example.ui.components.IslamicSectionHeader
import com.example.ui.components.RaqeemAsyncImage
import com.example.ui.components.RaqeemSubScreenTopBar
import com.example.ui.components.SoftNeumorphCard
import com.example.ui.components.softNeumorphInset
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.GoldLight
import com.example.ui.theme.LocalUiSurfaceStyle
import java.util.Calendar

@Composable
fun HajjPortalScreen(
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.3f
    val wellColor = MaterialTheme.colorScheme.surfaceVariant

    var isTawafMode by remember { mutableStateOf(true) }
    var roundCount by remember { mutableIntStateOf(0) }

    val hajjMetrics = com.example.ui.components.LocalAdaptiveMetrics.current
    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            RaqeemSubScreenTopBar(
                title = "بوابة الحج والعمرة",
                subtitle = "دليل المناسك وعداد الطواف والسعي",
                onBack = onBack
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color.Transparent),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = hajjMetrics.contentMaxWidth.coerceAtMost(840.dp)),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Photographic Kaaba Sanctuary Banner + 7-Round Tawaf / Sa'i Counter
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(26.dp))
                    ) {
                        RaqeemAsyncImage(
                            resId = R.drawable.img_wallpaper_kaaba_1798542810704,
                            contentDescription = "الكعبة المشرفة",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize()
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0x9C041A14), Color(0xEE03120E))
                                    )
                                )
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.14f))
                                        .padding(4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Surface(
                                        onClick = {
                                            isTawafMode = true
                                            roundCount = 0
                                        },
                                        shape = CircleShape,
                                        color = if (isTawafMode) GoldLight else Color.Transparent
                                    ) {
                                        Text(
                                            text = "عداد الطواف",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isTawafMode) EmeraldDeep else Color.White,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                                        )
                                    }
                                    Surface(
                                        onClick = {
                                            isTawafMode = false
                                            roundCount = 0
                                        },
                                        shape = CircleShape,
                                        color = if (!isTawafMode) GoldLight else Color.Transparent
                                    ) {
                                        Text(
                                            text = "عداد السعي",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = if (!isTawafMode) EmeraldDeep else Color.White,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { roundCount = 0 },
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.14f))
                                        .testTag("hajj_reset_rounds")
                                ) {
                                    Icon(Icons.Filled.Refresh, contentDescription = "إعادة العداد", tint = Color.White)
                                }
                            }

                            Text(
                                text = if (isTawafMode) "أشواط الطواف حول الكعبة المشرفة" else "أشواط السعي بين الصفا والمروة",
                                style = MaterialTheme.typography.titleMedium.copy(fontFamily = AmiriFontFamily),
                                color = GoldLight,
                                fontWeight = FontWeight.Bold
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                (1..7).forEach { idx ->
                                    val reached = idx <= roundCount
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (reached) GoldLight
                                                else Color.White.copy(alpha = 0.16f)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = toArabicDigits(idx),
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = if (reached) EmeraldDeep else Color.White
                                        )
                                    }
                                }
                            }

                            Button(
                                onClick = {
                                    triggerHaptic(context, 30L)
                                    if (roundCount < 7) {
                                        roundCount++
                                        if (roundCount == 7) {
                                            Toast.makeText(
                                                context,
                                                if (isTawafMode) "تقبل الله طوافك — أتممت الأشواط السبعة" else "سعي مشكور — أتممت الأشواط السبعة",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }
                                },
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GoldLight,
                                    contentColor = EmeraldDeep
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("hajj_increment_round")
                            ) {
                                Icon(Icons.Filled.TouchApp, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (roundCount >= 7) "اكتملت الأشواط السبعة بحمد الله"
                                    else "احتساب الشوط ${toArabicDigits(roundCount + 1)} من ٧",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                item {
                    IslamicSectionHeader(title = "مناسك الحج خطوة بخطوة")
                }

                items(AdhkarAndSeasonsCatalog.hajjSteps, key = { it.stepNumber }) { step ->
                    SoftNeumorphCard(
                        cornerRadius = 22.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = toArabicDigits(step.stepNumber),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Column {
                                    Text(
                                        text = step.titleAr,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = step.locationAr,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Text(
                                text = step.summaryAr,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .softNeumorphInset(
                                        cornerRadius = 14.dp,
                                        wellColor = wellColor,
                                        isDark = isDark,
                                        style = LocalUiSurfaceStyle.current,
                                primaryAccent = MaterialTheme.colorScheme.primary,
                                secondaryAccent = MaterialTheme.colorScheme.secondary
                                    )
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = step.duaAr,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 18.sp,
                                        lineHeight = 30.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(10.dp)) }
            }
        }
    }
}

@Composable
fun RamadanImsakiyahScreen(
    settings: UserSettings,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val todayHijri = remember(settings.hijriOffsetDays) {
        HijriCalendarEngine.fromGregorian(Calendar.getInstance(), settings.hijriOffsetDays)
    }
    val ramadanHijriYear = remember(todayHijri) {
        if (todayHijri.month <= 9) todayHijri.year else todayHijri.year + 1
    }
    val ramadanDaysCount = remember(ramadanHijriYear) {
        HijriCalendarEngine.hijriMonthLength(ramadanHijriYear, 9)
    }
    var selectedDay by remember(todayHijri) {
        mutableIntStateOf(
            if (todayHijri.month == 9) todayHijri.day.coerceIn(1, 30) else 1
        )
    }

    // Calculate true 30-day Imsakiyah schedule from the exact astronomical 1 Ramadan Gregorian date
    val ramadanStartCal = remember(ramadanHijriYear, settings.hijriOffsetDays) {
        val (gYear, gMonth, gDay) = HijriCalendarEngine.convertHijriToGregorian(
            hYear = ramadanHijriYear,
            hMonth = 9,
            hDay = 1,
            offsetDays = settings.hijriOffsetDays
        )
        Calendar.getInstance().apply {
            set(gYear, gMonth - 1, gDay, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }
    val schedule = remember(
        settings.latitude,
        settings.longitude,
        settings.timeZoneOffsetHours,
        settings.calculationMethod,
        ramadanStartCal,
        ramadanDaysCount
    ) {
        (1..ramadanDaysCount).map { day ->
            val cal = (ramadanStartCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, day - 1) }
            val timings = PrayerTimeCalculator.calculateForDate(
                calendar = cal,
                latitude = settings.latitude,
                longitude = settings.longitude,
                timeZoneOffsetHours = settings.timeZoneOffsetHours,
                method = settings.calculationMethod
            )
            MonthlyPrayerRow(
                dayOfMonth = day,
                hijriDayText = "${toArabicDigits(day)} رمضان",
                timings = timings
            )
        }
    }

    val selectedDayDua = remember(selectedDay) {
        AdhkarAndSeasonsCatalog.ramadanDailyDuas.firstOrNull { it.day == selectedDay }
            ?: AdhkarAndSeasonsCatalog.ramadanDailyDuas.first()
    }

    val ramadanMetrics = com.example.ui.components.LocalAdaptiveMetrics.current
    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            RaqeemSubScreenTopBar(
                title = "إمساكية رمضان ${toArabicDigits(ramadanHijriYear)} هـ",
                subtitle = "${settings.cityNameAr} • يبدأ ${HijriCalendarEngine.formatGregorianAr(ramadanStartCal)}",
                onBack = onBack,
                actions = {
                    IconButton(
                        onClick = {
                            ExportUtils.exportMonthlyPrayerPdf(
                                context = context,
                                cityNameAr = settings.cityNameAr,
                                monthLabelAr = "إمساكية شهر رمضان المبارك ${toArabicDigits(ramadanHijriYear)} هـ",
                                methodNameAr = settings.calculationMethod.nameAr,
                                rows = schedule
                            )
                        },
                        modifier = Modifier.testTag("export_ramadan_pdf")
                    ) {
                        Icon(Icons.Filled.PictureAsPdf, contentDescription = "تصدير الإمساكية PDF")
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color.Transparent),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = ramadanMetrics.contentMaxWidth.coerceAtMost(860.dp)),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Celestial Ramadan Night Sky Daily Dua Hero Card
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(26.dp))
                    ) {
                        RaqeemAsyncImage(
                            resId = R.drawable.img_block_night_sky_1798548561786,
                            contentDescription = "أدعية شهر رمضان المبارك",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize()
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0xA6041B15), Color(0xEC03120E))
                                    )
                                )
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "دعاء اليوم ${toArabicDigits(selectedDay)} من شهر رمضان",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = GoldLight
                            )
                            Text(
                                text = selectedDayDua.duaAr,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 20.sp,
                                    lineHeight = 34.sp
                                ),
                                color = Color.White,
                                textAlign = TextAlign.Start
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items((1..30).toList()) { day ->
                                    val active = selectedDay == day
                                    Surface(
                                        onClick = { selectedDay = day },
                                        shape = CircleShape,
                                        color = if (active) GoldLight else Color.White.copy(alpha = 0.14f)
                                    ) {
                                        Text(
                                            text = "يوم ${toArabicDigits(day)}",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (active) EmeraldDeep else Color.White,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Table Header
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("اليوم", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.weight(1.1f))
                            Text("الإمساك", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                            Text("الفجر", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                            Text("الظهر", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                            Text("الإفطار", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = GoldLight, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
                        }
                    }
                }

                items(schedule, key = { it.dayOfMonth }) { row ->
                    val isSelected = row.dayOfMonth == selectedDay
                    val imsakMinutes = (row.timings.fajrMinutes - 10).coerceAtLeast(0)
                    SoftNeumorphCard(
                        onClick = { selectedDay = row.dayOfMonth },
                        cornerRadius = 16.dp,
                        surfaceColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surface,
                        accentRim = if (isSelected) MaterialTheme.colorScheme.primary else null,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = row.hijriDayText,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1.1f)
                            )
                            Text(
                                text = formatMinutes12hAr(imsakMinutes),
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = formatMinutes12hAr(row.timings.fajrMinutes),
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = formatMinutes12hAr(row.timings.dhuhrMinutes),
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = formatMinutes12hAr(row.timings.maghribMinutes),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.End
                            )
                        }
                    }
                }
                item { Spacer(Modifier.height(10.dp)) }
            }
        }
    }
}
