package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.location.Geocoder
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.EditLocationAlt
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.AlertDialog
import com.example.ui.components.RaqeemGlassButton as Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import com.example.ui.components.RaqeemGlassIconButton as IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import com.example.ui.components.RaqeemGlassSurface as Surface
import androidx.compose.material3.Text
import com.example.ui.components.RaqeemGlassTextButton as TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.seed.RaqeemStaticData
import com.example.domain.CalculationMethod
import com.example.domain.CityLocation
import com.example.domain.HijriCalendarEngine
import com.example.domain.PrayerName
import com.example.domain.PrayerTimeCalculator
import com.example.domain.UiSurfaceStyle
import com.example.domain.formatMinutes12hAr
import com.example.domain.toArabicDigits
import com.example.service.AdhanAudioCache
import com.example.service.AudioPlaybackState
import com.example.service.ExportUtils
import com.example.ui.AladhanCheckState
import com.example.ui.LivePrayerUiState
import com.example.ui.components.AppHealthCheckDialog
import com.example.ui.components.FluidWaveformBars
import com.example.ui.components.GroupedSettingsCard
import com.example.ui.components.IslamicSectionHeader
import com.example.ui.components.OfflineCityPickerDialog
import com.example.ui.components.RaqeemSubScreenTopBar
import com.example.ui.components.SettingsRowItem
import com.example.ui.components.SoftNeumorphCard
import com.example.ui.components.formatCountdownHmsAr
import com.example.ui.components.softNeumorphBevel
import com.example.ui.components.softNeumorphInset
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldLight
import com.example.ui.theme.LocalUiSurfaceStyle
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.Locale

@Composable
fun PrayerTimesScreen(
    prayerState: LivePrayerUiState,
    remainingSecondsFlow: StateFlow<Int>,
    audioState: AudioPlaybackState,
    aladhanCheckState: AladhanCheckState,
    onBack: () -> Unit,
    onSelectCity: (CityLocation) -> Unit,
    onUpdateGps: (Double, Double, String?) -> Unit,
    onSelectMethod: (CalculationMethod) -> Unit,
    onToggleAdhan: (PrayerName, Boolean) -> Unit,
    onSelectMuezzin: (String) -> Unit,
    onPreviewMuezzin: (String, String, String) -> Unit,
    onVerifyAladhan: () -> Unit,
    onClearAladhanCheck: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.3f
    val wellColor = MaterialTheme.colorScheme.surfaceVariant

    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedDayOffset by remember { mutableIntStateOf(0) }
    var showCityDialog by remember { mutableStateOf(false) }
    var showMethodDialog by remember { mutableStateOf(false) }
    var showHealthCheckDialog by remember { mutableStateOf(false) }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) {
            Toast.makeText(context, "يرجى السماح بالإشعارات لتفعيل تنبيهات الأذان", Toast.LENGTH_SHORT).show()
        }
    }

    @SuppressLint("MissingPermission")
    fun fetchGpsLocation() {
        val fused = LocationServices.getFusedLocationProviderClient(context)
        fused.lastLocation.addOnSuccessListener { loc ->
            if (loc != null) {
                // Reverse geocoding performs network/binder IPC — run strictly on Dispatchers.IO
                coroutineScope.launch {
                    val cityName = withContext(Dispatchers.IO) {
                        runCatching {
                            @Suppress("DEPRECATION")
                            val list = Geocoder(context.applicationContext, Locale("ar"))
                                .getFromLocation(loc.latitude, loc.longitude, 1)
                            list?.firstOrNull()?.locality ?: list?.firstOrNull()?.adminArea
                        }.getOrNull()
                    }
                    onUpdateGps(loc.latitude, loc.longitude, cityName)
                    Toast.makeText(context, "تم تحديث الموقع الجغرافي بنجاح", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(context, "تعذر قراءة إشارة GPS، يمكنك اختيار مدينتك من القائمة", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        if (perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        ) {
            fetchGpsLocation()
        } else {
            Toast.makeText(context, "تم رفض إذن الموقع — يمكنك اختيار المدينة يدوياً", Toast.LENGTH_SHORT).show()
        }
    }

    val displayedCal = remember(selectedDayOffset) {
        Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, selectedDayOffset) }
    }
    val displayedHijri = remember(selectedDayOffset, prayerState.settings.hijriOffsetDays) {
        HijriCalendarEngine.fromGregorian(displayedCal, prayerState.settings.hijriOffsetDays)
    }
    val displayedGregorianTitle = remember(selectedDayOffset) {
        val day = toArabicDigits(displayedCal.get(Calendar.DAY_OF_MONTH))
        val month = HijriCalendarEngine.gregorianMonthsAr[displayedCal.get(Calendar.MONTH)]
        val prefix = when (selectedDayOffset) {
            0 -> "اليوم، "
            1 -> "غداً، "
            -1 -> "أمس، "
            else -> "${HijriCalendarEngine.weekDaysAr[displayedCal.get(Calendar.DAY_OF_WEEK)] ?: ""}، "
        }
        "$prefix$day $month"
    }
    val displayedTimings = remember(
        selectedDayOffset,
        prayerState.settings.latitude,
        prayerState.settings.longitude,
        prayerState.settings.timeZoneOffsetHours,
        prayerState.settings.calculationMethod
    ) {
        if (selectedDayOffset == 0) {
            prayerState.todayTimings
        } else {
            PrayerTimeCalculator.calculateForDate(
                calendar = displayedCal,
                latitude = prayerState.settings.latitude,
                longitude = prayerState.settings.longitude,
                timeZoneOffsetHours = prayerState.settings.timeZoneOffsetHours,
                method = prayerState.settings.calculationMethod
            )
        }
    }

    val todayCal = remember { Calendar.getInstance() }
    val currentMonthName = remember(todayCal) {
        "${HijriCalendarEngine.gregorianMonthsAr[todayCal.get(Calendar.MONTH)]} ${toArabicDigits(todayCal.get(Calendar.YEAR))}"
    }

    val metrics = com.example.ui.components.LocalAdaptiveMetrics.current
    val palette = com.example.ui.theme.LocalPaletteStyle.current

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            RaqeemSubScreenTopBar(
                title = "مواقيت الصلاة",
                subtitle = prayerState.settings.cityNameAr,
                onBack = onBack,
                actions = {
                    IconButton(
                        onClick = { showMethodDialog = true },
                        modifier = Modifier.testTag("prayer_method_button")
                    ) {
                        Icon(Icons.Filled.Tune, contentDescription = "ضبط طريقة الحساب")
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
            // Recessed Pill Segmented Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = metrics.contentMaxWidth.coerceAtMost(780.dp))
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .softNeumorphInset(
                        cornerRadius = 18.dp,
                        wellColor = wellColor,
                        isDark = isDark,
                        style = LocalUiSurfaceStyle.current,
                                primaryAccent = MaterialTheme.colorScheme.primary,
                                secondaryAccent = MaterialTheme.colorScheme.secondary
                    )
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val tabs = listOf(
                    Triple(0, "المواقيت", "tab_daily_prayers"),
                    Triple(1, "الجدول الشهري", "tab_monthly_prayers"),
                    Triple(2, "المؤذنون", "tab_muezzins")
                )
                tabs.forEach { (idx, label, tag) ->
                    val selected = selectedTab == idx
                    Surface(
                        onClick = { selectedTab = idx },
                        shape = RoundedCornerShape(14.dp),
                        color = Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .then(
                                if (selected) {
                                    Modifier.softNeumorphBevel(
                                        cornerRadius = 14.dp,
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
                            .testTag(tag)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp)
                        )
                    }
                }
            }

            when (selectedTab) {
                0 -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = metrics.contentMaxWidth.coerceAtMost(780.dp)),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // 1. Clean City Card with Edit + GPS trigger (inspired by crisp Haqibat layout)
                        item {
                            SoftNeumorphCard(
                                onClick = { showCityDialog = true },
                                cornerRadius = 20.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("choose_city_button")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                Icons.Filled.LocationOn,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Column {
                                            Text(
                                                text = prayerState.settings.cityNameAr,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = prayerState.settings.calculationMethod.nameAr.substringBefore(" ("),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = {
                                                val fineGranted = ContextCompat.checkSelfPermission(
                                                    context,
                                                    Manifest.permission.ACCESS_FINE_LOCATION
                                                ) == PackageManager.PERMISSION_GRANTED
                                                if (fineGranted) {
                                                    fetchGpsLocation()
                                                } else {
                                                    locationPermissionLauncher.launch(
                                                        arrayOf(
                                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                                        )
                                                    )
                                                }
                                            },
                                            modifier = Modifier.testTag("gps_location_button")
                                        ) {
                                            Icon(
                                                Icons.Filled.MyLocation,
                                                contentDescription = "تحديد الموقع بـ GPS",
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        IconButton(onClick = { showCityDialog = true }) {
                                            Icon(
                                                Icons.Filled.EditLocationAlt,
                                                contentDescription = "تغيير المدينة",
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // 2. Interactive Date Navigation Bar (< اليوم، ٢٩ ديسمبر / ١٩ رجب ١٤٤٨ هـ >)
                        item {
                            SoftNeumorphCard(
                                cornerRadius = 20.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    IconButton(
                                        onClick = { selectedDayOffset -= 1 },
                                        modifier = Modifier.testTag("prayer_prev_day_btn")
                                    ) {
                                        Icon(
                                            Icons.Filled.ChevronRight,
                                            contentDescription = "اليوم السابق",
                                            tint = MaterialTheme.colorScheme.onSurface
                                        )
                                    }

                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(2.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable { selectedDayOffset = 0 }
                                    ) {
                                        Text(
                                            text = displayedGregorianTitle,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = "${displayedHijri.shortAr()} هـ",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1
                                            )
                                            if (selectedDayOffset != 0) {
                                                Surface(
                                                    onClick = { selectedDayOffset = 0 },
                                                    shape = CircleShape,
                                                    color = MaterialTheme.colorScheme.primaryContainer
                                                ) {
                                                    Text(
                                                        text = "العودة لليوم",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.primary,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    IconButton(
                                        onClick = { selectedDayOffset += 1 },
                                        modifier = Modifier.testTag("prayer_next_day_btn")
                                    ) {
                                        Icon(
                                            Icons.Filled.ChevronLeft,
                                            contentDescription = "اليوم التالي",
                                            tint = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }

                        // 3. Astronomical Solar / Lunar Arc Sanctuary Card (only when viewing Today)
                        if (selectedDayOffset == 0) {
                            item {
                                val intervalTotal = prayerState.intervalTotalSeconds.coerceAtLeast(1)
                                val elapsedFraction = (1f - (prayerState.remainingSeconds.toFloat() / intervalTotal.toFloat()))
                                    .coerceIn(0.04f, 0.96f)
                                val isDaylight = prayerState.nextPrayer == PrayerName.DHUHR ||
                                    prayerState.nextPrayer == PrayerName.ASR ||
                                    prayerState.nextPrayer == PrayerName.MAGHRIB ||
                                    prayerState.nextPrayer == PrayerName.SUNRISE

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(24.dp))
                                        .background(
                                            Brush.linearGradient(
                                                listOf(palette.heroDeep, palette.heroMid, palette.heroBright)
                                            )
                                        )
                                        .padding(horizontal = 18.dp, vertical = 16.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(
                                                verticalArrangement = Arrangement.spacedBy(2.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text(
                                                    text = if (isDaylight) "المسار الشمسي • الصلاة القادمة" else "المسار الليلي • الصلاة القادمة",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = GoldLight,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1,
                                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "صلاة ${prayerState.nextPrayer.titleAr}",
                                                    style = MaterialTheme.typography.titleLarge,
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                                )
                                            }
                                            IsolatedPrayerCountdownPill(remainingSecondsFlow = remainingSecondsFlow)
                                        }

                                        // GPU Astronomical Solar / Lunar Arc Canvas
                                        androidx.compose.foundation.Canvas(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(64.dp)
                                        ) {
                                            val w = size.width
                                            val h = size.height
                                            val padX = 18.dp.toPx()
                                            val arcWidth = (w - padX * 2f).coerceAtLeast(40f)
                                            val arcHeight = (h * 1.45f).coerceAtLeast(40f)
                                            val topLeft = androidx.compose.ui.geometry.Offset(padX, 10.dp.toPx())
                                            val arcSize = androidx.compose.ui.geometry.Size(arcWidth, arcHeight)

                                            // Horizon line
                                            drawLine(
                                                color = Color.White.copy(alpha = 0.22f),
                                                start = androidx.compose.ui.geometry.Offset(padX - 6.dp.toPx(), h - 6.dp.toPx()),
                                                end = androidx.compose.ui.geometry.Offset(w - padX + 6.dp.toPx(), h - 6.dp.toPx()),
                                                strokeWidth = 1.dp.toPx()
                                            )
                                            // Full subtle celestial arc
                                            drawArc(
                                                color = Color.White.copy(alpha = 0.24f),
                                                startAngle = 180f,
                                                sweepAngle = 180f,
                                                useCenter = false,
                                                topLeft = topLeft,
                                                size = arcSize,
                                                style = androidx.compose.ui.graphics.drawscope.Stroke(
                                                    width = 2.5.dp.toPx(),
                                                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                                                )
                                            )
                                            // Elapsed illuminated golden progress arc
                                            drawArc(
                                                color = GoldLight,
                                                startAngle = 180f,
                                                sweepAngle = 180f * elapsedFraction,
                                                useCenter = false,
                                                topLeft = topLeft,
                                                size = arcSize,
                                                style = androidx.compose.ui.graphics.drawscope.Stroke(
                                                    width = 3.2.dp.toPx(),
                                                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                                                )
                                            )
                                            // Celestial orb (Sun/Moon glow) positioned accurately on the elliptical arc
                                            val angleRad = Math.toRadians(180.0 + 180.0 * elapsedFraction)
                                            val cx = topLeft.x + arcWidth * 0.5f + (arcWidth * 0.5f) * kotlin.math.cos(angleRad).toFloat()
                                            val cy = topLeft.y + arcHeight * 0.5f + (arcHeight * 0.5f) * kotlin.math.sin(angleRad).toFloat()
                                            drawCircle(
                                                brush = Brush.radialGradient(
                                                    colors = listOf(GoldLight.copy(alpha = 0.55f), Color.Transparent),
                                                    center = androidx.compose.ui.geometry.Offset(cx, cy),
                                                    radius = 16.dp.toPx()
                                                ),
                                                radius = 16.dp.toPx(),
                                                center = androidx.compose.ui.geometry.Offset(cx, cy)
                                            )
                                            drawCircle(
                                                color = if (isDaylight) Color(0xFFFFF3C4) else Color(0xFFE0F2FE),
                                                radius = 5.5.dp.toPx(),
                                                center = androidx.compose.ui.geometry.Offset(cx, cy)
                                            )
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "الفجر ${formatMinutes12hAr(displayedTimings.fajrMinutes)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White.copy(alpha = 0.82f)
                                            )
                                            Text(
                                                text = "الظهر ${formatMinutes12hAr(displayedTimings.dhuhrMinutes)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = GoldLight.copy(alpha = 0.92f),
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = "المغرب ${formatMinutes12hAr(displayedTimings.maghribMinutes)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White.copy(alpha = 0.82f)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // 4. Unified Grouped Prayer Timings Card
                        item {
                            val rows = displayedTimings.orderedDisplayList()
                            SoftNeumorphCard(
                                cornerRadius = 24.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    rows.forEachIndexed { index, (prayer, mins) ->
                                        val isNext = selectedDayOffset == 0 && prayer == prayerState.nextPrayer
                                        val isEnabled = when (prayer) {
                                            PrayerName.FAJR -> prayerState.settings.adhanFajr
                                            PrayerName.DHUHR -> prayerState.settings.adhanDhuhr
                                            PrayerName.ASR -> prayerState.settings.adhanAsr
                                            PrayerName.MAGHRIB -> prayerState.settings.adhanMaghrib
                                            PrayerName.ISHA -> prayerState.settings.adhanIsha
                                            else -> false
                                        }

                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(
                                                    if (isNext) {
                                                        MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.20f else 0.12f)
                                                    } else {
                                                        Color.Transparent
                                                    }
                                                )
                                                .padding(horizontal = 16.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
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
                                                            if (isNext) MaterialTheme.colorScheme.primary
                                                            else MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
                                                        ),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = prayerIconFor(prayer),
                                                        contentDescription = null,
                                                        tint = if (isNext) Color.White else MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                                Column {
                                                    Text(
                                                        text = if (prayer.isFard) "صلاة ${prayer.titleAr}" else prayer.titleAr,
                                                        style = MaterialTheme.typography.titleMedium,
                                                        fontWeight = if (isNext) FontWeight.Bold else FontWeight.SemiBold,
                                                        color = if (isNext) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                                    )
                                                    if (isNext) {
                                                        Text(
                                                            text = "الصلاة القادمة",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.primary
                                                        )
                                                    }
                                                }
                                            }

                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(
                                                    text = formatMinutes12hAr(mins),
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isNext) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                                )
                                                if (prayer.isFard) {
                                                    IconButton(
                                                        onClick = {
                                                            val nextState = !isEnabled
                                                            if (nextState && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                                                val hasNotif = ContextCompat.checkSelfPermission(
                                                                    context,
                                                                    Manifest.permission.POST_NOTIFICATIONS
                                                                ) == PackageManager.PERMISSION_GRANTED
                                                                if (!hasNotif) {
                                                                    notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                                                }
                                                            }
                                                            onToggleAdhan(prayer, nextState)
                                                        },
                                                        modifier = Modifier.testTag("adhan_switch_${prayer.key}")
                                                    ) {
                                                        Icon(
                                                            imageVector = if (isEnabled) Icons.Filled.NotificationsActive else Icons.Filled.NotificationsOff,
                                                            contentDescription = if (isEnabled) "إيقاف أذان ${prayer.titleAr}" else "تفعيل أذان ${prayer.titleAr}",
                                                            tint = if (isEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                                                            modifier = Modifier.size(22.dp)
                                                        )
                                                    }
                                                } else {
                                                    Spacer(Modifier.width(48.dp))
                                                }
                                            }
                                        }

                                        if (index < rows.lastIndex) {
                                            HorizontalDivider(
                                                modifier = Modifier.padding(horizontal = 16.dp),
                                                thickness = 0.6.dp,
                                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // 5. "المزيد" Grouped Actions Card
                        item {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                            ) {
                                Text(
                                    text = "المزيد",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp)
                                )
                                GroupedSettingsCard {
                                    SettingsRowItem(
                                        title = "المواقيت الشهرية وملف PDF",
                                        subtitle = "جدول أوقات الصلاة لشهر $currentMonthName",
                                        icon = Icons.Filled.CalendarMonth,
                                        onClick = { selectedTab = 1 }
                                    )
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                        thickness = 0.6.dp,
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                                    )
                                    SettingsRowItem(
                                        title = "ضبط المواقيت وطريقة الحساب",
                                        subtitle = prayerState.settings.calculationMethod.nameAr,
                                        icon = Icons.Filled.Tune,
                                        onClick = { showMethodDialog = true }
                                    )
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                        thickness = 0.6.dp,
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                                    )
                                    SettingsRowItem(
                                        title = "ضبط الأذان واختيار المؤذن",
                                        subtitle = RaqeemStaticData.muezzins.firstOrNull {
                                            it.id == prayerState.settings.selectedMuezzinId
                                        }?.nameAr ?: "اختيار صوت المؤذن",
                                        icon = Icons.Filled.Headphones,
                                        onClick = { selectedTab = 2 }
                                    )
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                        thickness = 0.6.dp,
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                                    )
                                    SettingsRowItem(
                                        title = "فحص موثوقية الأذان والبطارية",
                                        subtitle = "اختبار الإشعار، دقة المنبهات، وإرشادات الجهاز",
                                        icon = Icons.Filled.VerifiedUser,
                                        testTagName = "prayer_health_check_row",
                                        onClick = { showHealthCheckDialog = true }
                                    )
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                        thickness = 0.6.dp,
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                                    )
                                    SettingsRowItem(
                                        title = "التحقق الحي عبر Aladhan API",
                                        subtitle = "مقارنة سريعة للمواقيت والتاريخ الهجري عبر الإنترنت",
                                        icon = Icons.Filled.CloudSync,
                                        testTagName = "prayer_aladhan_verify_row",
                                        onClick = onVerifyAladhan
                                    )
                                }
                            }
                        }
                    }
                }

                1 -> {
                    // Deferred: compute 30-day astronomical schedule only when the Monthly tab is opened
                    val monthlyRows = remember(
                        prayerState.settings.latitude,
                        prayerState.settings.longitude,
                        prayerState.settings.timeZoneOffsetHours,
                        prayerState.settings.calculationMethod,
                        prayerState.settings.hijriOffsetDays
                    ) {
                        PrayerTimeCalculator.calculateMonthlySchedule(
                            year = todayCal.get(Calendar.YEAR),
                            monthZeroBased = todayCal.get(Calendar.MONTH),
                            latitude = prayerState.settings.latitude,
                            longitude = prayerState.settings.longitude,
                            timeZoneOffsetHours = prayerState.settings.timeZoneOffsetHours,
                            method = prayerState.settings.calculationMethod,
                            hijriOffsetDays = prayerState.settings.hijriOffsetDays
                        )
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 680.dp)
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SoftNeumorphCard(
                            cornerRadius = 20.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "جدول شهر $currentMonthName",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = prayerState.settings.cityNameAr,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Button(
                                    onClick = {
                                        ExportUtils.exportMonthlyPrayerPdf(
                                            context = context,
                                            cityNameAr = prayerState.settings.cityNameAr,
                                            monthLabelAr = currentMonthName,
                                            methodNameAr = prayerState.settings.calculationMethod.nameAr,
                                            rows = monthlyRows
                                        )
                                    },
                                    modifier = Modifier.testTag("export_pdf_button")
                                ) {
                                    Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("تصدير PDF")
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                            color = MaterialTheme.colorScheme.primary
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 10.dp, horizontal = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                listOf("اليوم", "الفجر", "الظهر", "العصر", "المغرب", "العشاء").forEach { col ->
                                    Text(
                                        text = col,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }

                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            items(monthlyRows, key = { it.dayOfMonth }, contentType = { "monthly_row" }) { row ->
                                val isToday = row.dayOfMonth == todayCal.get(Calendar.DAY_OF_MONTH)
                                Surface(
                                    color = if (isToday) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else if (row.dayOfMonth % 2 == 0) {
                                        MaterialTheme.colorScheme.surface
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                    }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 10.dp, horizontal = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = toArabicDigits(row.dayOfMonth),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f),
                                            textAlign = TextAlign.Center
                                        )
                                        listOf(
                                            row.timings.fajrMinutes,
                                            row.timings.dhuhrMinutes,
                                            row.timings.asrMinutes,
                                            row.timings.maghribMinutes,
                                            row.timings.ishaMinutes
                                        ).forEach { m ->
                                            Text(
                                                text = formatMinutes12hAr(m).replace(" ص", "").replace(" م", ""),
                                                style = MaterialTheme.typography.bodySmall,
                                                modifier = Modifier.weight(1f),
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    val cachedMuezzins by AdhanAudioCache.cachedIds.collectAsStateWithLifecycle()
                    val downloadingMuezzins by AdhanAudioCache.downloadingIds.collectAsStateWithLifecycle()
                    LaunchedEffect(Unit) {
                        withContext(Dispatchers.IO) { AdhanAudioCache.refreshCachedState(context) }
                    }
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 680.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            IslamicSectionHeader(title = "اختيار صوت المؤذن والتنبيه (يدعم التشغيل بدون إنترنت)")
                        }
                        items(RaqeemStaticData.muezzins, key = { it.id }, contentType = { "muezzin_row" }) { muezzin ->
                            val isSelected = prayerState.settings.selectedMuezzinId == muezzin.id
                            val isCached = muezzin.id in cachedMuezzins
                            val isDownloading = muezzin.id in downloadingMuezzins
                            val isPlayingThis = audioState.activeKey == "muezzin_${muezzin.id}" &&
                                (audioState.isPlaying || audioState.isBuffering)
                            SoftNeumorphCard(
                                onClick = { onSelectMuezzin(muezzin.id) },
                                cornerRadius = 20.dp,
                                surfaceColor = if (isSelected) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.58f)
                                } else {
                                    MaterialTheme.colorScheme.surface
                                },
                                accentRim = if (isSelected) MaterialTheme.colorScheme.primary else null,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        RadioButton(
                                            selected = isSelected,
                                            onClick = { onSelectMuezzin(muezzin.id) }
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                text = muezzin.nameAr,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = if (isCached) {
                                                    "${muezzin.originAr} • محفوظ بدون إنترنت ✓"
                                                } else {
                                                    muezzin.originAr
                                                },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = if (isCached) {
                                                    EmeraldPrimary
                                                } else {
                                                    MaterialTheme.colorScheme.onSurfaceVariant
                                                }
                                            )
                                        }
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        if (isPlayingThis) {
                                            FluidWaveformBars(isPlaying = audioState.isPlaying, barColor = MaterialTheme.colorScheme.primary)
                                        }
                                        if (isDownloading) {
                                            CircularProgressIndicator(
                                                modifier = Modifier
                                                    .padding(horizontal = 8.dp)
                                                    .size(18.dp),
                                                strokeWidth = 2.dp
                                            )
                                        } else {
                                            IconButton(
                                                onClick = {
                                                    if (!isCached) {
                                                        coroutineScope.launch {
                                                            val ok = AdhanAudioCache.ensureCached(context, muezzin.id)
                                                            Toast.makeText(
                                                                context,
                                                                if (ok) "تم حفظ صوت الأذان للتشغيل بدون إنترنت" else "تعذر تحميل صوت الأذان حالياً",
                                                                Toast.LENGTH_SHORT
                                                            ).show()
                                                        }
                                                    }
                                                }
                                            ) {
                                                Icon(
                                                    imageVector = if (isCached) Icons.Filled.CloudDone else Icons.Filled.CloudDownload,
                                                    contentDescription = if (isCached) "محفوظ محلياً" else "تحميل للتشغيل بدون إنترنت",
                                                    tint = if (isCached) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        IconButton(
                                            onClick = {
                                                val sourceUrl = AdhanAudioCache.resolvePlaybackUrl(context, muezzin)
                                                onPreviewMuezzin(
                                                    "muezzin_${muezzin.id}",
                                                    sourceUrl,
                                                    muezzin.nameAr
                                                )
                                            },
                                            modifier = Modifier.testTag("preview_muezzin_${muezzin.id}")
                                        ) {
                                            Icon(
                                                imageVector = if (isPlayingThis) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                                contentDescription = "معاينة الصوت",
                                                tint = MaterialTheme.colorScheme.primary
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

    if (showCityDialog) {
        OfflineCityPickerDialog(
            selectedCityId = prayerState.settings.cityId,
            onSelectCity = onSelectCity,
            onDismiss = { showCityDialog = false }
        )
    }

    if (showMethodDialog) {
        AlertDialog(
            onDismissRequest = { showMethodDialog = false },
            title = { Text("طريقة حساب مواقيت الصلاة") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    CalculationMethod.entries.forEach { method ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelectMethod(method)
                                    showMethodDialog = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = method == prayerState.settings.calculationMethod,
                                onClick = {
                                    onSelectMethod(method)
                                    showMethodDialog = false
                                }
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(method.nameAr, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showMethodDialog = false }) { Text("تم") }
            }
        )
    }

    if (showHealthCheckDialog) {
        AppHealthCheckDialog(
            settings = prayerState.settings,
            onDismiss = { showHealthCheckDialog = false }
        )
    }

    if (aladhanCheckState !is AladhanCheckState.Idle) {
        AlertDialog(
            onDismissRequest = onClearAladhanCheck,
            icon = {
                Icon(Icons.Filled.CloudSync, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            },
            title = { Text("التحقق الحي عبر Aladhan") },
            text = {
                when (aladhanCheckState) {
                    AladhanCheckState.Loading -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(vertical = 8.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.5.dp)
                            Text("جارٍ جلب مواقيت اليوم من Aladhan.com...")
                        }
                    }

                    is AladhanCheckState.Error -> {
                        Text(aladhanCheckState.message, style = MaterialTheme.typography.bodyMedium)
                    }

                    is AladhanCheckState.Success -> {
                        val r = aladhanCheckState.result
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "${prayerState.settings.cityNameAr} • ${r.hijriLabelAr}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            val pairs = listOf(
                                "الفجر" to r.fajr,
                                "الشروق" to r.sunrise,
                                "الظهر" to r.dhuhr,
                                "العصر" to r.asr,
                                "المغرب" to r.maghrib,
                                "العشاء" to r.isha
                            )
                            pairs.forEach { (label, time) ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(label, fontWeight = FontWeight.SemiBold)
                                    Text(toArabicDigits(time), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    AladhanCheckState.Idle -> Unit
                }
            },
            confirmButton = {
                TextButton(onClick = onClearAladhanCheck) { Text("إغلاق") }
            }
        )
    }
}

@Composable
private fun IsolatedPrayerCountdownPill(remainingSecondsFlow: StateFlow<Int>) {
    val remSec by remainingSecondsFlow.collectAsStateWithLifecycle()
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = 0.18f)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "المتبقي",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.85f)
            )
            Text(
                text = formatCountdownHmsAr(remSec),
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

private fun prayerIconFor(prayer: PrayerName): ImageVector = when (prayer) {
    PrayerName.FAJR -> Icons.Filled.WbTwilight
    PrayerName.SUNRISE -> Icons.Filled.WbSunny
    PrayerName.DHUHR -> Icons.Filled.LightMode
    PrayerName.ASR -> Icons.Filled.WbSunny
    PrayerName.MAGHRIB -> Icons.Filled.NightsStay
    PrayerName.ISHA -> Icons.Filled.DarkMode
    PrayerName.MIDNIGHT -> Icons.Filled.NightsStay
}
