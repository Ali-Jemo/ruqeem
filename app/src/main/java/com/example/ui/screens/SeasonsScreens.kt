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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.WbTwilight
import com.example.ui.components.RaqeemGlassButton as Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import com.example.ui.components.RaqeemGlassIconButton as IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import com.example.ui.components.RaqeemGlassSurface as Surface
import androidx.compose.material3.Text
import com.example.ui.components.RaqeemGlassTextButton as TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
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
import com.example.ui.theme.GoldLight
import com.example.ui.theme.LocalPaletteStyle
import com.example.ui.theme.LocalUiSurfaceStyle
import kotlinx.coroutines.delay
import java.util.Calendar

@Composable
fun HajjPortalScreen(
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val palette = LocalPaletteStyle.current
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.3f
    val wellColor = MaterialTheme.colorScheme.surfaceVariant

    var isTawafMode by remember { mutableStateOf(true) }
    var roundCount by remember { mutableIntStateOf(0) }
    var completedSteps by remember { mutableStateOf(setOf<Int>()) }
    val totalSteps = AdhkarAndSeasonsCatalog.hajjSteps.size
    val stepsProgress by animateFloatAsState(
        targetValue = if (totalSteps > 0) completedSteps.size / totalSteps.toFloat() else 0f,
        label = "hajj_steps_progress"
    )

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
                                        listOf(
                                            palette.heroDeep.copy(alpha = 0.68f),
                                            palette.heroDeep.copy(alpha = 0.94f)
                                        )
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
                                            color = if (isTawafMode) palette.heroDeep else Color.White,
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
                                            color = if (!isTawafMode) palette.heroDeep else Color.White,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                                        )
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    IconButton(
                                        onClick = {
                                            if (roundCount > 0) {
                                                triggerHaptic(context, 15L)
                                                roundCount--
                                            }
                                        },
                                        enabled = roundCount > 0,
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.14f))
                                            .testTag("hajj_undo_round")
                                    ) {
                                        Icon(
                                            Icons.Filled.Remove,
                                            contentDescription = "تراجع شوط واحد",
                                            tint = if (roundCount > 0) Color.White else Color.White.copy(alpha = 0.4f)
                                        )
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
                                            color = if (reached) palette.heroDeep else Color.White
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
                                    contentColor = palette.heroDeep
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

                // Interactive Ritual Progress Tracker Card
                item {
                    SoftNeumorphCard(
                        cornerRadius = 20.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "تقدّم المناسك: ${toArabicDigits(completedSteps.size)} من ${toArabicDigits(totalSteps)}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                if (completedSteps.isNotEmpty()) {
                                    TextButton(onClick = { completedSteps = emptySet() }) {
                                        Text("تصفير")
                                    }
                                }
                            }
                            LinearProgressIndicator(
                                progress = { stepsProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = wellColor
                            )
                            Text(
                                text = "اضغط على أي منسك أدناه لتحديده كمنجز أثناء أداء المناسك.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                items(AdhkarAndSeasonsCatalog.hajjSteps, key = { it.stepNumber }) { step ->
                    val isDone = completedSteps.contains(step.stepNumber)
                    SoftNeumorphCard(
                        onClick = {
                            triggerHaptic(context, 18L)
                            completedSteps = if (isDone) completedSteps - step.stepNumber else completedSteps + step.stepNumber
                        },
                        cornerRadius = 22.dp,
                        surfaceColor = if (isDone) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surface,
                        accentRim = if (isDone) MaterialTheme.colorScheme.primary else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("hajj_step_${step.stepNumber}")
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
                                        .background(
                                            if (isDone) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.primaryContainer
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isDone) {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = "منسك منجز",
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    } else {
                                        Text(
                                            text = toArabicDigits(step.stepNumber),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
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
                                if (isDone) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                    ) {
                                        Text(
                                            text = "منجز",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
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
    val palette = LocalPaletteStyle.current
    val todayHijri = remember(settings.hijriOffsetDays) {
        HijriCalendarEngine.fromGregorian(Calendar.getInstance(), settings.hijriOffsetDays)
    }
    val initialRamadanDay = remember(todayHijri) {
        if (todayHijri.month == 9) todayHijri.day.coerceIn(1, 30) else 1
    }
    var selectedDay by remember { mutableIntStateOf(initialRamadanDay) }

    // Live ticker for Suhoor (Imsak) & Iftar (Maghrib) countdown
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1_000L)
            nowMillis = System.currentTimeMillis()
        }
    }
    val todayTimings = remember(settings.latitude, settings.longitude, settings.calculationMethod) {
        PrayerTimeCalculator.calculateForDate(
            calendar = Calendar.getInstance(),
            latitude = settings.latitude,
            longitude = settings.longitude,
            timeZoneOffsetHours = settings.timeZoneOffsetHours,
            method = settings.calculationMethod
        )
    }
    val todayImsakMinutes = (todayTimings.fajrMinutes - 10).coerceAtLeast(0)
    val todayMaghribMinutes = todayTimings.maghribMinutes

    val liveCal = Calendar.getInstance().apply { timeInMillis = nowMillis }
    val nowSecondsOfDay = liveCal.get(Calendar.HOUR_OF_DAY) * 3600 +
        liveCal.get(Calendar.MINUTE) * 60 + liveCal.get(Calendar.SECOND)
    val imsakSeconds = todayImsakMinutes * 60
    val maghribSeconds = todayMaghribMinutes * 60
    val isAwaitingIftar = nowSecondsOfDay in imsakSeconds until maghribSeconds
    val countdownSeconds = when {
        nowSecondsOfDay < imsakSeconds -> imsakSeconds - nowSecondsOfDay
        nowSecondsOfDay < maghribSeconds -> maghribSeconds - nowSecondsOfDay
        else -> (24 * 3600 - nowSecondsOfDay) + imsakSeconds
    }.coerceAtLeast(0)
    val cdHours = countdownSeconds / 3600
    val cdMinutes = (countdownSeconds % 3600) / 60
    val cdSeconds = countdownSeconds % 60
    val countdownFormatted = toArabicDigits(String.format("%02d:%02d:%02d", cdHours, cdMinutes, cdSeconds))

    // Calculate a 30-day Imsakiyah schedule starting from the next/current Ramadan reference date
    val schedule = remember(settings.latitude, settings.longitude, settings.calculationMethod) {
        val baseCal = Calendar.getInstance().apply {
            set(Calendar.MONTH, Calendar.MARCH)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        (1..30).map { day ->
            val cal = (baseCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, day - 1) }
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
                title = "إمساكية شهر رمضان",
                subtitle = "${settings.cityNameAr} • ${settings.calculationMethod.nameAr}",
                onBack = onBack,
                actions = {
                    IconButton(
                        onClick = {
                            ExportUtils.exportMonthlyPrayerPdf(
                                context = context,
                                cityNameAr = settings.cityNameAr,
                                monthLabelAr = "إمساكية شهر رمضان المبارك",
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
                // Live Imsak & Iftar Countdown Banner
                item {
                    SoftNeumorphCard(
                        cornerRadius = 22.dp,
                        accentRim = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ramadan_live_countdown_card")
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
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (isAwaitingIftar) Icons.Filled.WbTwilight else Icons.Filled.NightsStay,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = if (isAwaitingIftar) "المتبقي على الإفطار (المغرب)" else "المتبقي على الإمساك (السحور)",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = if (todayHijri.month == 9) "اليوم ${toArabicDigits(todayHijri.day)} رمضان المبارك" else "حساب مباشر حسب توقيت اليوم",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Text(
                                    text = countdownFormatted,
                                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = AmiriFontFamily),
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("الإمساك", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(formatMinutes12hAr(todayImsakMinutes), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("الإفطار", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(formatMinutes12hAr(todayMaghribMinutes), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                                    }
                                }
                            }
                        }
                    }
                }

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
                                        listOf(
                                            palette.heroDeep.copy(alpha = 0.72f),
                                            palette.heroDeep.copy(alpha = 0.94f)
                                        )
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
                                            color = if (active) palette.heroDeep else Color.White,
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
