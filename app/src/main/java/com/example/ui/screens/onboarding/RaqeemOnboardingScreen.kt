package com.example.ui.screens.onboarding

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.location.Geocoder
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.domain.CalculationMethod
import com.example.domain.CityLocation
import com.example.domain.FontSizePreset
import com.example.domain.MuezzinItem
import com.example.domain.OnboardingFocusGoal
import com.example.domain.QuranReciter
import com.example.domain.UiSurfaceStyle
import com.example.domain.UserSettings
import com.example.domain.toArabicDigits
import com.example.service.AudioPlaybackState
import com.example.ui.components.AdaptiveMetrics
import com.example.ui.components.OfflineCityPickerDialog
import com.example.ui.components.RaqeemGlassSurface
import com.example.ui.components.RubElHizbEmblem
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.GoldAntique
import com.example.ui.theme.GoldLight
import com.example.ui.theme.PaletteStyle
import com.example.ui.theme.ThemeMode
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

const val ONBOARDING_TOTAL_STEPS = 5

private val stepNamesAr = listOf(
    "الترحيب",
    "خريطة التطبيق",
    "اهتماماتك اليومية",
    "المواقيت والأصوات",
    "طابعك الفاخر"
)

/**
 * Flagship 5-step first-run welcome & intelligent setup experience for Raqeem.
 * Features cinematic parallax, floating golden motes, live mini-previews, GPS detection,
 * live Muezzin audio preview, real-time theme/palette/surface morphing, and a celebratory
 * welcome bloom into Home. Shown once for new users and replayable from Settings.
 */
@Composable
fun RaqeemOnboardingScreen(
    settings: UserSettings,
    audioState: AudioPlaybackState,
    metrics: AdaptiveMetrics,
    onSelectCity: (CityLocation) -> Unit,
    onUpdateGpsLocation: (Double, Double, String?) -> Unit,
    onSelectCalculationMethod: (CalculationMethod) -> Unit,
    onTogglePrimaryAdhans: (Boolean) -> Unit,
    onSelectMuezzin: (String) -> Unit,
    onPreviewMuezzin: (MuezzinItem) -> Unit,
    onStopAudioPreview: () -> Unit,
    onSelectReciter: (QuranReciter) -> Unit,
    onSelectDailyQuranGoal: (Int) -> Unit,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onSelectPaletteStyle: (PaletteStyle) -> Unit,
    onSelectSurfaceStyle: (UiSurfaceStyle) -> Unit,
    onSelectFontPreset: (FontSizePreset) -> Unit,
    onToggleSmartHomeOrdering: (Boolean) -> Unit,
    onComplete: (Set<OnboardingFocusGoal>) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { ONBOARDING_TOTAL_STEPS })
    val coroutineScope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.35f

    var showCityPicker by remember { mutableStateOf(false) }
    var isLocatingGps by remember { mutableStateOf(false) }
    var selectedGoals by remember {
        mutableStateOf(setOf(OnboardingFocusGoal.QURAN_DAILY, OnboardingFocusGoal.DUAS_ZIYARAT))
    }
    var isLaunchingSanctuary by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onDispose { onStopAudioPreview() }
    }

    BackHandler(enabled = pagerState.currentPage > 0 && !isLaunchingSanctuary) {
        coroutineScope.launch {
            pagerState.animateScrollToPage(pagerState.currentPage - 1)
        }
    }

    @SuppressLint("MissingPermission")
    fun fetchGpsLocation() {
        isLocatingGps = true
        val fused = LocationServices.getFusedLocationProviderClient(context)
        fused.lastLocation
            .addOnSuccessListener { loc ->
                if (loc != null) {
                    coroutineScope.launch {
                        val cityName = withContext(Dispatchers.IO) {
                            runCatching {
                                @Suppress("DEPRECATION")
                                val list = Geocoder(context.applicationContext, Locale("ar"))
                                    .getFromLocation(loc.latitude, loc.longitude, 1)
                                list?.firstOrNull()?.locality ?: list?.firstOrNull()?.adminArea
                            }.getOrNull()
                        }
                        onUpdateGpsLocation(loc.latitude, loc.longitude, cityName)
                        isLocatingGps = false
                        Toast.makeText(
                            context,
                            "تم ضبط موقعك (${cityName ?: "GPS"}) بدقة ✓",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } else {
                    isLocatingGps = false
                    Toast.makeText(
                        context,
                        "تعذر قراءة إشارة GPS — يمكنك اختيار مدينتك من ٧٬٢٠٠+ مدينة",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .addOnFailureListener {
                isLocatingGps = false
                Toast.makeText(context, "يمكنك اختيار مدينتك مباشرة من القائمة", Toast.LENGTH_SHORT).show()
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
            isLocatingGps = false
            Toast.makeText(context, "يمكنك اختيار مدينتك يدوياً بدون إنترنت", Toast.LENGTH_SHORT).show()
        }
    }

    fun requestGpsAutoLocate() {
        val hasFine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (hasFine || hasCoarse) {
            fetchGpsLocation()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    fun launchIntoApp(goalsToApply: Set<OnboardingFocusGoal>, withCelebration: Boolean) {
        if (isLaunchingSanctuary) return
        onStopAudioPreview()
        if (!withCelebration) {
            onComplete(goalsToApply)
            return
        }
        isLaunchingSanctuary = true
        coroutineScope.launch {
            delay(680L)
            onComplete(goalsToApply)
        }
    }

    val goldAccent = if (isDark) GoldLight else GoldAntique
    val ambientGlow by animateColorAsState(
        targetValue = when (pagerState.currentPage) {
            0 -> colorScheme.primary
            1 -> goldAccent
            2 -> Color(0xFF10B981)
            3 -> colorScheme.tertiary
            else -> colorScheme.primary
        },
        animationSpec = tween(420),
        label = "onboarding_ambient_glow"
    )

    val continuousProgress by animateFloatAsState(
        targetValue = ((pagerState.currentPage + 1f + pagerState.currentPageOffsetFraction) / ONBOARDING_TOTAL_STEPS)
            .coerceIn(0.08f, 1f),
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 360f),
        label = "onboarding_top_progress"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "onboarding_celestial_atmosphere")
    val slowAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 58000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "onboarding_orbit_angle"
    )
    val motePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "onboarding_golden_motes"
    )
    val shimmerPhase by infiniteTransition.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "onboarding_cta_shimmer"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("raqeem_onboarding_root")
    ) {
        // Atmospheric Sacred-Geometry Glow + Serene Floating Golden Motes
        Canvas(modifier = Modifier.fillMaxSize()) {
            val topCenter = Offset(size.width * 0.5f, size.height * 0.14f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        ambientGlow.copy(alpha = if (isDark) 0.24f else 0.15f),
                        Color.Transparent
                    ),
                    center = topCenter,
                    radius = size.maxDimension * 0.56f
                ),
                radius = size.maxDimension * 0.56f,
                center = topCenter
            )
            // Dual celestial star-dot constellation rings
            val outerRing = size.minDimension * 0.45f
            rotate(degrees = slowAngle, pivot = topCenter) {
                for (i in 0 until 12) {
                    val rad = (i * 30.0) * (PI / 180.0)
                    val dotCenter = Offset(
                        x = topCenter.x + (outerRing * cos(rad)).toFloat(),
                        y = topCenter.y + (outerRing * sin(rad)).toFloat()
                    )
                    drawCircle(
                        color = goldAccent.copy(alpha = if (isDark) 0.20f else 0.14f),
                        radius = if (i % 3 == 0) 4.4f else 2.4f,
                        center = dotCenter
                    )
                }
            }
            // Serene floating golden light motes drifting softly upward
            val moteSeeds = floatArrayOf(0.12f, 0.24f, 0.37f, 0.52f, 0.68f, 0.81f, 0.90f, 0.44f, 0.74f)
            moteSeeds.forEachIndexed { idx, xFraction ->
                val yNorm = ((1f - motePhase + idx * 0.13f) % 1f + 1f) % 1f
                val swayX = sin((yNorm * 2f * PI + idx).toDouble()).toFloat() * 14f
                val alphaFade = (sin(yNorm * PI).toFloat().coerceIn(0f, 1f)) * (if (isDark) 0.26f else 0.17f)
                drawCircle(
                    color = goldAccent.copy(alpha = alphaFade),
                    radius = if (idx % 2 == 0) 3.6f else 2.2f,
                    center = Offset(size.width * xFraction + swayX, size.height * yNorm)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .widthIn(max = metrics.contentMaxWidth.coerceAtMost(620.dp))
                .align(Alignment.Center)
                .padding(horizontal = metrics.horizontalPadding, vertical = 8.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Luxury Header + Continuous Glowing Progress Ribbon
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RaqeemGlassSurface(
                        shape = CircleShape,
                        color = colorScheme.surface.copy(alpha = if (isDark) 0.64f else 0.82f),
                        shadowElevation = 2.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            RubElHizbEmblem(
                                color = goldAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "${toArabicDigits(pagerState.currentPage + 1)} / ${toArabicDigits(ONBOARDING_TOTAL_STEPS)} • ${stepNamesAr[pagerState.currentPage]}",
                                fontFamily = CairoFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.onSurface
                            )
                        }
                    }

                    AnimatedVisibility(
                        visible = pagerState.currentPage < ONBOARDING_TOTAL_STEPS - 1,
                        enter = fadeIn(tween(200)),
                        exit = fadeOut(tween(160))
                    ) {
                        RaqeemGlassSurface(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                launchIntoApp(emptySet(), withCelebration = false)
                            },
                            shape = CircleShape,
                            color = colorScheme.surface.copy(alpha = if (isDark) 0.56f else 0.76f),
                            modifier = Modifier.testTag("onboarding_skip_btn")
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "تخطي",
                                    fontFamily = CairoFontFamily,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Glowing Continuous Progress Track
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(colorScheme.onSurface.copy(alpha = if (isDark) 0.14f else 0.10f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(continuousProgress)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(colorScheme.primary, goldAccent)
                                )
                            )
                    )
                }
            }

            // Main 5-Chapter Horizontal Pager with Silky 3D Parallax Motion
            HorizontalPager(
                state = pagerState,
                beyondViewportPageCount = 1,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) { page ->
                val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction)
                val absOffset = abs(pageOffset).coerceIn(0f, 1f)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val scale = 1f - (absOffset * 0.045f)
                            scaleX = scale
                            scaleY = scale
                            alpha = 1f - (absOffset * 0.28f)
                        }
                ) {
                    when (page) {
                        0 -> OnboardingWelcomePage(
                            isDark = isDark,
                            goldAccent = goldAccent,
                            hijriOffsetDays = settings.hijriOffsetDays,
                            parallaxOffset = pageOffset
                        )
                        1 -> OnboardingTourMapPage(
                            isDark = isDark,
                            goldAccent = goldAccent,
                            parallaxOffset = pageOffset
                        )
                        2 -> OnboardingRoutinePage(
                            selectedGoals = selectedGoals,
                            dailyQuranPageGoal = settings.dailyQuranPageGoal,
                            isDark = isDark,
                            goldAccent = goldAccent,
                            onToggleGoal = { goal ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                selectedGoals = if (goal in selectedGoals) {
                                    selectedGoals - goal
                                } else {
                                    selectedGoals + goal
                                }
                                if (goal == OnboardingFocusGoal.SENIOR_COMFORT && goal in selectedGoals) {
                                    onSelectFontPreset(FontSizePreset.EXTRA_LARGE)
                                }
                            },
                            onSelectDailyQuranGoal = { pages ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectDailyQuranGoal(pages)
                            }
                        )
                        3 -> OnboardingPrayerAndVoicePage(
                            settings = settings,
                            audioState = audioState,
                            isLocatingGps = isLocatingGps,
                            isDark = isDark,
                            goldAccent = goldAccent,
                            onRequestGps = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                requestGpsAutoLocate()
                            },
                            onSelectCity = { city ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectCity(city)
                            },
                            onOpenFullCitySearch = { showCityPicker = true },
                            onSelectCalculationMethod = { method ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectCalculationMethod(method)
                            },
                            onSelectMuezzin = { muezzinId ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectMuezzin(muezzinId)
                            },
                            onPreviewMuezzin = { muezzin ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onPreviewMuezzin(muezzin)
                            },
                            onSelectReciter = { reciter ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectReciter(reciter)
                            },
                            onTogglePrimaryAdhans = { enabled ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onTogglePrimaryAdhans(enabled)
                            }
                        )
                        else -> OnboardingPersonalizePage(
                            settings = settings,
                            isDark = isDark,
                            goldAccent = goldAccent,
                            onSelectThemeMode = { mode ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectThemeMode(mode)
                            },
                            onSelectPaletteStyle = { palette ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectPaletteStyle(palette)
                            },
                            onSelectSurfaceStyle = { style ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectSurfaceStyle(style)
                            },
                            onSelectFontPreset = { preset ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectFontPreset(preset)
                            },
                            onToggleSmartHomeOrdering = { enabled ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onToggleSmartHomeOrdering(enabled)
                            }
                        )
                    }
                }
            }

            // Bottom Luxury Chrome: Accessible Morphing Pills + Back + Shimmering CTA
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(0.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(ONBOARDING_TOTAL_STEPS) { idx ->
                        val isCurrent = pagerState.currentPage == idx
                        val isPassed = idx < pagerState.currentPage
                        val pillWidth by animateDpAsState(
                            targetValue = if (isCurrent) 30.dp else 9.dp,
                            animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
                            label = "onboarding_pill_width_$idx"
                        )
                        val pillColor by animateColorAsState(
                            targetValue = when {
                                isCurrent -> colorScheme.primary
                                isPassed -> goldAccent.copy(alpha = 0.85f)
                                else -> colorScheme.onSurface.copy(alpha = if (isDark) 0.24f else 0.18f)
                            },
                            animationSpec = tween(220),
                            label = "onboarding_pill_color_$idx"
                        )
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .clickable(
                                    role = Role.Tab,
                                    onClickLabel = "الانتقال إلى ${stepNamesAr[idx]}"
                                ) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    coroutineScope.launch { pagerState.animateScrollToPage(idx) }
                                }
                                .semantics {
                                    contentDescription = "الخطوة ${toArabicDigits(idx + 1)} من ${toArabicDigits(ONBOARDING_TOTAL_STEPS)}: ${stepNamesAr[idx]}"
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(pillWidth)
                                    .height(8.dp)
                                    .clip(CircleShape)
                                    .background(pillColor)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AnimatedVisibility(
                        visible = pagerState.currentPage > 0,
                        enter = fadeIn(tween(180)) + expandHorizontally(tween(220)),
                        exit = fadeOut(tween(150)) + shrinkHorizontally(tween(180))
                    ) {
                        RaqeemGlassSurface(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage((pagerState.currentPage - 1).coerceAtLeast(0))
                                }
                            },
                            shape = RoundedCornerShape(20.dp),
                            color = colorScheme.surface.copy(alpha = if (isDark) 0.68f else 0.86f),
                            modifier = Modifier
                                .height(56.dp)
                                .testTag("onboarding_back_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 18.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "الخطوة السابقة",
                                    tint = colorScheme.onSurface,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "السابق",
                                    fontFamily = CairoFontFamily,
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colorScheme.onSurface
                                )
                            }
                        }
                    }

                    val isLastPage = pagerState.currentPage == ONBOARDING_TOTAL_STEPS - 1
                    val ctaBrush = remember(colorScheme.primary, goldAccent, isLastPage, isDark) {
                        if (isLastPage) {
                            Brush.horizontalGradient(
                                colors = listOf(
                                    colorScheme.primary,
                                    if (isDark) Color(0xFF1F7A5D) else Color(0xFF0E6850),
                                    goldAccent
                                )
                            )
                        } else {
                            Brush.horizontalGradient(
                                colors = listOf(
                                    colorScheme.primary,
                                    colorScheme.primary.copy(alpha = 0.86f)
                                )
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(ctaBrush)
                            .clickable(role = Role.Button, enabled = !isLaunchingSanctuary) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                if (isLastPage) {
                                    launchIntoApp(selectedGoals, withCelebration = true)
                                } else {
                                    coroutineScope.launch {
                                        pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                    }
                                }
                            }
                            .testTag(if (isLastPage) "onboarding_finish_btn" else "onboarding_next_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        // Subtle living gold shimmer sweep on the final launch CTA
                        if (isLastPage) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val sweepX = size.width * shimmerPhase
                                drawRect(
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            Color.White.copy(alpha = 0.24f),
                                            Color.Transparent
                                        ),
                                        start = Offset(sweepX - 110f, 0f),
                                        end = Offset(sweepX + 110f, size.height)
                                    )
                                )
                            }
                        }

                        AnimatedContent(
                            targetState = isLastPage,
                            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
                            label = "onboarding_cta_label"
                        ) { finalStep ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (finalStep) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "ابدأ رحلتك مع رقيم",
                                        fontFamily = CairoFontFamily,
                                        fontSize = 15.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                } else {
                                    Text(
                                        text = "متابعة",
                                        fontFamily = CairoFontFamily,
                                        fontSize = 15.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colorScheme.onPrimary
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = null,
                                        tint = colorScheme.onPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Celebratory Welcome Bloom Transition Overlay when entering Raqeem
        AnimatedVisibility(
            visible = isLaunchingSanctuary,
            enter = fadeIn(tween(240)) + scaleIn(initialScale = 0.92f, animationSpec = tween(280)),
            exit = fadeOut(tween(200)),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                settings.paletteStyle.heroMid.copy(alpha = 0.96f),
                                settings.paletteStyle.heroDeep.copy(alpha = 0.98f)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.padding(32.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFF3D999).copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "تم تجهيز التطبيق",
                            tint = Color(0xFFF3D999),
                            modifier = Modifier.size(46.dp)
                        )
                    }
                    Text(
                        text = "مرحباً بك في رَقِيم",
                        fontFamily = AmiriFontFamily,
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "تم تهيئة ${settings.cityNameAr} وطابعك الخاص بنجاح…",
                        fontFamily = CairoFontFamily,
                        fontSize = 14.sp,
                        color = Color(0xFFF3D999),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }

    if (showCityPicker) {
        OfflineCityPickerDialog(
            selectedCityId = settings.cityId,
            onSelectCity = { city ->
                onSelectCity(city)
                showCityPicker = false
            },
            onDismiss = { showCityPicker = false }
        )
    }
}
