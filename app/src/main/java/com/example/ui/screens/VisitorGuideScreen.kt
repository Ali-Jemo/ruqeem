package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import com.example.ui.components.RaqeemGlassButton as Button
import androidx.compose.material3.ButtonDefaults
import com.example.ui.components.RaqeemGlassTonalButton as FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import com.example.ui.components.RaqeemGlassOutlinedButton as OutlinedButton
import androidx.compose.material3.Scaffold
import com.example.ui.components.RaqeemGlassSurface as Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.seed.RaqeemStaticData
import com.example.domain.PilgrimSite
import com.example.domain.PrayerTimeCalculator
import com.example.domain.UserSettings
import com.example.domain.toArabicDigits
import com.example.ui.components.IslamicSectionHeader
import com.example.ui.components.RaqeemAsyncImage
import com.example.ui.components.RaqeemSubScreenTopBar
import com.example.ui.components.SoftNeumorphCard
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.GoldLight
import kotlin.math.roundToInt
import kotlin.math.sqrt

@DrawableRes
private fun shrinePhotoForSite(site: PilgrimSite): Int {
    val label = "${site.id} ${site.nameAr} ${site.cityAr}"
    return when {
        label.contains("العباس") || label.contains("abbas", ignoreCase = true) -> R.drawable.img_ziyarat_abbas_1798554791690
        label.contains("الحسين") || label.contains("hussein", ignoreCase = true) -> R.drawable.img_hero_sanctuary_1798542810713
        label.contains("علي") || label.contains("النجف") || label.contains("الكوفة") || label.contains("السهلة") || label.contains("najaf", ignoreCase = true) -> R.drawable.img_ziyarat_najaf_1798554791110
        label.contains("العسكري") || label.contains("سامراء") || label.contains("samarra", ignoreCase = true) -> R.drawable.img_ziyarat_samarra_1798554793819
        label.contains("الكعبة") || label.contains("مكة") || label.contains("الأقصى") -> R.drawable.img_wallpaper_kaaba_1798542810704
        else -> R.drawable.img_wallpaper_shrine_1798542814551
    }
}

private fun ziyaratIdForSite(siteId: String): String = when (siteId) {
    "imam_hussein" -> "ziyarat_warith"
    "abbas_shrine" -> "ziyarat_abbas"
    "imam_ali" -> "ziyarat_amin_allah"
    "kufa_mosque" -> "dua_kumayl"
    "muslim_ibn_aqil" -> "ziyarat_muslim"
    "masjid_sahlah" -> "ziyarat_al_yasin"
    "kadhimiya" -> "ziyarat_kadhimayn"
    "samarra" -> "ziyarat_askariyayn"
    "lady_zainab" -> "ziyarat_zainab"
    "imam_ridha" -> "ziyarat_ridha"
    "lady_masumah" -> "ziyarat_zahra"
    "masjid_haram" -> "dua_arafah"
    "masjid_nabawi" -> "ziyarat_prophet"
    "masjid_aqsa" -> "dua_faraj"
    else -> "ziyarat_ashura"
}

private fun qiblaDestIdForSite(siteId: String): String = when (siteId) {
    "imam_hussein", "abbas_shrine" -> "karbala"
    "imam_ali" -> "najaf"
    "kufa_mosque", "muslim_ibn_aqil" -> "kufa"
    "masjid_sahlah" -> "sahlah"
    "kadhimiya" -> "kadhimiya"
    "samarra" -> "samarra"
    "lady_zainab" -> "zainab"
    "imam_ridha" -> "mashhad"
    "lady_masumah" -> "qom"
    "masjid_haram" -> "kaaba"
    "masjid_nabawi" -> "madinah"
    "masjid_aqsa" -> "aqsa"
    else -> "kaaba"
}

@Composable
fun VisitorGuideScreen(
    settings: UserSettings,
    onBack: () -> Unit,
    onSaveWalkSteps: (Int) -> Unit,
    onOpenDua: (String) -> Unit = {},
    onOpenQiblaDestination: (String) -> Unit = {}
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    var isWalking by remember { mutableStateOf(false) }
    var steps by remember(settings.savedWalkSteps) { mutableIntStateOf(settings.savedWalkSteps) }
    var walkStartedAtMs by remember { mutableStateOf(0L) }
    var sessionSteps by remember { mutableIntStateOf(0) }

    val activityPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            isWalking = true
        } else {
            Toast.makeText(context, "يلزم إذن النشاط البدني لتتبع خطوات المشي تلقائياً", Toast.LENGTH_SHORT).show()
        }
    }

    // Real Step Counter Sensor with Accelerometer Step Detector fallback.
    // Batches DataStore disk persistence every 10 steps (and flushes on stop/dispose)
    // to eliminate per-step flash writes and reduce battery drain during long walks.
    DisposableEffect(isWalking) {
        if (!isWalking) {
            onDispose { }
        } else {
            if (walkStartedAtMs == 0L) {
                walkStartedAtMs = System.currentTimeMillis()
                sessionSteps = 0
            }
            val sm = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
            val stepDetector = sm.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR)
            val accel = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
            var lastPeakTime = 0L
            var unsavedSteps = 0

            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    if (event.sensor.type == Sensor.TYPE_STEP_DETECTOR) {
                        steps += 1
                        sessionSteps += 1
                        unsavedSteps += 1
                        if (unsavedSteps >= 10) {
                            unsavedSteps = 0
                            onSaveWalkSteps(steps)
                        }
                    } else if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
                        val mag = sqrt(
                            event.values[0] * event.values[0] +
                                event.values[1] * event.values[1] +
                                event.values[2] * event.values[2]
                        )
                        val now = System.currentTimeMillis()
                        if (mag > 12.2f && now - lastPeakTime > 380L) {
                            lastPeakTime = now
                            steps += 1
                            sessionSteps += 1
                            unsavedSteps += 1
                            if (unsavedSteps >= 10) {
                                unsavedSteps = 0
                                onSaveWalkSteps(steps)
                            }
                        }
                    }
                }
                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            }

            if (stepDetector != null) {
                sm.registerListener(listener, stepDetector, SensorManager.SENSOR_DELAY_UI)
            } else if (accel != null) {
                sm.registerListener(listener, accel, SensorManager.SENSOR_DELAY_UI)
            }
            onDispose {
                sm.unregisterListener(listener)
                if (unsavedSteps > 0) {
                    onSaveWalkSteps(steps)
                }
            }
        }
    }

    val distanceKm = steps * 0.00075 // ~0.75m per step
    val remainingKm = (80.0 - distanceKm).coerceAtLeast(0.0)
    // Najaf to Karbala walk is ~80 km with 1452 numbered poles (أعمدة طريق يا حسين)
    val estimatedPole = ((distanceKm / 80.0) * 1452.0).roundToInt().coerceIn(0, 1452)
    val walkProgress = (distanceKm / 80.0).toFloat().coerceIn(0f, 1f)
    val elapsedMinutes = if (walkStartedAtMs > 0L) {
        ((System.currentTimeMillis() - walkStartedAtMs) / 60_000.0).coerceAtLeast(0.5)
    } else 0.0
    val liveStepsPerMin = if (isWalking && sessionSteps > 0 && elapsedMinutes > 0.0) {
        (sessionSteps / elapsedMinutes).roundToInt().coerceIn(20, 160)
    } else 95 // standard comfortable pilgrim pace
    val speedKmH = (liveStepsPerMin * 0.00075 * 60.0).coerceAtLeast(2.5)
    val etaHours = (remainingKm / speedKmH).roundToInt().coerceAtLeast(0)

    val visitorMetrics = com.example.ui.components.LocalAdaptiveMetrics.current
    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            RaqeemSubScreenTopBar(
                title = "دليل الزائر وعداد الخطوات",
                subtitle = "المراقد المقدسة ومسيرة المشي",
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
                    .widthIn(max = visitorMetrics.contentMaxWidth.coerceAtMost(840.dp)),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Photographic Pilgrim Walk Step Counter Card (طريق يا حسين)
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(26.dp))
                    ) {
                        RaqeemAsyncImage(
                            resId = R.drawable.img_ziyarat_arbaeen_1798554792633,
                            contentDescription = "طريق الزائرين",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize()
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0x9E041A14), Color(0xEC03120E))
                                    )
                                )
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(GoldLight.copy(alpha = 0.2f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.DirectionsWalk,
                                            contentDescription = null,
                                            tint = GoldLight,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = "عداد خطوات طريق الزائرين",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "العمود التقديري: ${toArabicDigits(estimatedPole)} من ١٤٥٢",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = GoldLight
                                        )
                                    }
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = "${toArabicDigits(String.format("%.2f", distanceKm))} كم",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = GoldLight,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }

                            Text(
                                text = "${toArabicDigits(steps)} خطوة",
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 42.sp
                                ),
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )

                            LinearProgressIndicator(
                                progress = { walkProgress },
                                color = GoldLight,
                                trackColor = Color.White.copy(alpha = 0.22f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(CircleShape)
                            )

                            // Live Pace, Remaining Distance & Estimated Arrival Telemetry
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color.White.copy(alpha = 0.12f),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text("الوتيرة", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.72f))
                                        Text(
                                            text = "${toArabicDigits(liveStepsPerMin)} خ/د",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = GoldLight,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color.White.copy(alpha = 0.12f),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text("المتبقي", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.72f))
                                        Text(
                                            text = "${toArabicDigits(String.format("%.1f", remainingKm))} كم",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color.White.copy(alpha = 0.12f),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text("الوصول التقديري", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.72f))
                                        Text(
                                            text = if (remainingKm <= 0.1) "مبارك!" else "~${toArabicDigits(etaHours)} س",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = GoldLight,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            // Arbaeen Pole Milestone Badges (٢٨٥، ٧٠٠، ١٠٠٠، ١٤٥٢)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(285 to "عمود ٢٨٥", 700 to "عمود ٧٠٠", 1000 to "عمود ١٠٠٠", 1452 to "الحرم").forEach { (poleGoal, badgeText) ->
                                    val reached = estimatedPole >= poleGoal
                                    Surface(
                                        shape = CircleShape,
                                        color = if (reached) GoldLight else Color.White.copy(alpha = 0.10f),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            if (reached) {
                                                Icon(
                                                    imageVector = Icons.Filled.Check,
                                                    contentDescription = null,
                                                    tint = EmeraldDeep,
                                                    modifier = Modifier.size(11.dp)
                                                )
                                                Spacer(Modifier.width(2.dp))
                                            }
                                            Text(
                                                text = badgeText,
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                color = if (reached) EmeraldDeep else Color.White.copy(alpha = 0.76f),
                                                fontWeight = if (reached) FontWeight.Bold else FontWeight.Medium,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = {
                                        if (isWalking) {
                                            isWalking = false
                                        } else {
                                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                                val granted = ContextCompat.checkSelfPermission(
                                                    context,
                                                    Manifest.permission.ACTIVITY_RECOGNITION
                                                ) == PackageManager.PERMISSION_GRANTED
                                                if (granted) {
                                                    isWalking = true
                                                } else {
                                                    activityPermissionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
                                                }
                                            } else {
                                                isWalking = true
                                            }
                                        }
                                    },
                                    shape = CircleShape,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isWalking) MaterialTheme.colorScheme.error else GoldLight,
                                        contentColor = if (isWalking) Color.White else EmeraldDeep
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("toggle_step_counter_btn")
                                ) {
                                    Icon(
                                        imageVector = if (isWalking) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                        contentDescription = null
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (isWalking) "إيقاف التتبع" else "بدء عداد المشي", fontWeight = FontWeight.Bold)
                                }

                                OutlinedButton(
                                    onClick = {
                                        steps = 0
                                        onSaveWalkSteps(0)
                                    },
                                    shape = CircleShape,
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("reset_steps_btn")
                                ) {
                                    Icon(Icons.Filled.Refresh, contentDescription = "تصفير")
                                }
                            }
                        }
                    }
                }

                item {
                    IslamicSectionHeader(title = "دليل العتبات والمراقد المقدسة")
                }

                items(RaqeemStaticData.pilgrimSites, key = { it.id }) { site ->
                    val distKm = remember(settings.latitude, settings.longitude, site) {
                        PrayerTimeCalculator.calculateDistanceKm(
                            settings.latitude,
                            settings.longitude,
                            site.latitude,
                            site.longitude
                        ).roundToInt()
                    }
                    val photoRes = remember(site.id) { shrinePhotoForSite(site) }

                    SoftNeumorphCard(
                        cornerRadius = 24.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            // Photographic Shrine Header Strip
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(126.dp)
                            ) {
                                RaqeemAsyncImage(
                                    resId = photoRes,
                                    contentDescription = site.nameAr,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(Color(0x22041712), Color(0xDB041813))
                                            )
                                        )
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = Color(0x9906241C),
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Place,
                                            contentDescription = null,
                                            tint = GoldLight,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = "يبعد ${toArabicDigits(distKm)} كم",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = GoldLight,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(horizontal = 16.dp, vertical = 12.dp)
                                ) {
                                    Text(
                                        text = site.nameAr,
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontFamily = AmiriFontFamily,
                                            fontSize = 21.sp
                                        ),
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = site.cityAr,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.85f)
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = site.summaryAr,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "آداب الزيارة: ${site.etiquetteAr}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = { onOpenDua(ziyaratIdForSite(site.id)) },
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("site_read_ziyarat_${site.id}")
                                    ) {
                                        Icon(Icons.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(17.dp))
                                        Spacer(Modifier.width(5.dp))
                                        Text("قراءة الزيارة", fontWeight = FontWeight.Bold, maxLines = 1)
                                    }

                                    FilledTonalButton(
                                        onClick = { onOpenQiblaDestination(qiblaDestIdForSite(site.id)) },
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("site_qibla_${site.id}")
                                    ) {
                                        Icon(Icons.Filled.Explore, contentDescription = null, modifier = Modifier.size(17.dp))
                                        Spacer(Modifier.width(5.dp))
                                        Text("اتجاه المرقد", fontWeight = FontWeight.SemiBold, maxLines = 1)
                                    }
                                }

                                OutlinedButton(
                                    onClick = {
                                        val uri = Uri.parse("geo:${site.latitude},${site.longitude}?q=${site.latitude},${site.longitude}(${Uri.encode(site.nameAr)})")
                                        val mapIntent = Intent(Intent.ACTION_VIEW, uri)
                                        runCatching { context.startActivity(mapIntent) }
                                            .onFailure {
                                                Toast.makeText(context, "لا يوجد تطبيق خرائط متاح", Toast.LENGTH_SHORT).show()
                                            }
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                ) {
                                    Icon(Icons.Filled.Map, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("فتح الموقع على الخريطة", fontWeight = FontWeight.SemiBold)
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
