package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.AlertDialog
import com.example.ui.components.RaqeemGlassButton as Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import com.example.ui.components.RaqeemGlassIconButton as IconButton
import androidx.compose.material3.MaterialTheme
import com.example.ui.components.RaqeemGlassOutlinedButton as OutlinedButton
import com.example.ui.components.RaqeemGlassTextField as OutlinedTextField
import androidx.compose.material3.Scaffold
import com.example.ui.components.RaqeemGlassSurface as Surface
import androidx.compose.material3.Text
import com.example.ui.components.RaqeemGlassTextButton as TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.UiSurfaceStyle
import com.example.domain.toArabicDigits
import com.example.ui.components.FluidTapHalo
import com.example.ui.components.RaqeemSubScreenTopBar
import com.example.ui.components.SoftNeumorphCard
import com.example.ui.components.islamicLatticeBackground
import com.example.ui.components.pressBounce
import com.example.ui.components.softNeumorphInset
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.GoldAntique
import com.example.ui.theme.GoldLight
import com.example.ui.theme.LocalPaletteStyle
import com.example.ui.theme.LocalUiSurfaceStyle
import org.json.JSONArray
import org.json.JSONObject

private data class PrayerRakaatPreset(val id: String, val titleAr: String, val totalRakaat: Int)

private val prayerPresets = listOf(
    PrayerRakaatPreset("fajr", "الفجر", 2),
    PrayerRakaatPreset("dhuhr", "الظهر", 4),
    PrayerRakaatPreset("asr", "العصر", 4),
    PrayerRakaatPreset("maghrib", "المغرب", 3),
    PrayerRakaatPreset("isha", "العشاء", 4),
    PrayerRakaatPreset("nafila", "نافلة / زيارة", 2)
)

private const val PLACEMENT_GRACE_SECONDS = 10
private const val MIN_NEAR_DWELL_MS = 400L
private const val FAR_SETTLE_MS = 700L
private const val FAST_PRAYER_THRESHOLD_MS = 3_000L

/**
 * Adaptive Schmitt-trigger proximity classifier that handles both binary (0/5cm) and
 * analog continuous proximity sensors across Android OEMs without chattering.
 */
private class ProximityDistanceClassifier(private val maxRange: Float) {
    private var minSeen = Float.POSITIVE_INFINITY
    private var maxSeen = Float.NEGATIVE_INFINITY
    private var currentlyNear = false

    fun classify(distanceCm: Float): Boolean {
        if (!distanceCm.isFinite()) return currentlyNear
        if (distanceCm < minSeen) minSeen = distanceCm
        if (distanceCm > maxSeen) maxSeen = distanceCm
        val span = maxSeen - minSeen
        currentlyNear = if (span < 0.99f) {
            distanceCm < minOf(maxRange * 0.5f, 3.0f)
        } else {
            val enterThreshold = minSeen + 0.30f * span
            val exitThreshold = minSeen + 0.70f * span
            when {
                distanceCm <= enterThreshold -> true
                distanceCm >= exitThreshold -> false
                else -> currentlyNear // Deadband hysteresis
            }
        }
        return currentlyNear
    }

    fun reset() {
        minSeen = Float.POSITIVE_INFINITY
        maxSeen = Float.NEGATIVE_INFINITY
        currentlyNear = false
    }
}

@Composable
fun RakaatCounterScreen(
    onBack: () -> Unit,
    savedCustomPrayersJson: String = "",
    onSaveCustomPrayersJson: (String) -> Unit = {},
    onOpenTasbeeh: () -> Unit = {},
    onOpenTaqibat: () -> Unit = {}
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.3f
    val surfaceStyle = LocalUiSurfaceStyle.current
    val activePalette = LocalPaletteStyle.current
    val wellColor = MaterialTheme.colorScheme.surfaceVariant

    val allPresets = remember(savedCustomPrayersJson) {
        mutableStateListOf<PrayerRakaatPreset>().apply {
            addAll(prayerPresets)
            if (savedCustomPrayersJson.isNotBlank()) {
                runCatching {
                    val arr = JSONArray(savedCustomPrayersJson)
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        val id = obj.optString("id")
                        val title = obj.optString("title")
                        val count = obj.optInt("rakaat", 2).coerceIn(1, 10)
                        if (id.isNotBlank() && title.isNotBlank() && none { it.id == id }) {
                            add(PrayerRakaatPreset(id, title, count))
                        }
                    }
                }
            }
        }
    }
    var selectedPreset by remember { mutableStateOf(prayerPresets[1]) }
    var showCustomPrayerDialog by remember { mutableStateOf(false) }
    var debounceWindowMs by remember { mutableLongStateOf(2500L) }
    var isSessionActive by remember { mutableStateOf(false) }
    var currentRakaat by remember { mutableIntStateOf(1) }
    var sujoodInRakaat by remember { mutableIntStateOf(0) }
    var isPrayerComplete by remember { mutableStateOf(false) }
    var lastTriggerTimeMs by remember { mutableLongStateOf(0L) }
    var sensorAvailable by remember { mutableStateOf(true) }
    var sajdahPulseKey by remember { mutableIntStateOf(0) }
    var graceRemainingSec by remember { mutableIntStateOf(0) }
    var isFastPrayerWarning by remember { mutableStateOf(false) }
    var sensorCurrentlyNear by remember { mutableStateOf(false) }

    fun persistCustomPresets() {
        val builtInIds = prayerPresets.map { it.id }.toSet()
        val arr = JSONArray()
        allPresets.filter { it.id !in builtInIds }.forEach { preset ->
            arr.put(
                JSONObject().apply {
                    put("id", preset.id)
                    put("title", preset.titleAr)
                    put("rakaat", preset.totalRakaat)
                }
            )
        }
        onSaveCustomPrayersJson(arr.toString())
    }

    fun recordSajdah() {
        if (isPrayerComplete) return
        val now = System.currentTimeMillis()
        if (lastTriggerTimeMs > 0L && (now - lastTriggerTimeMs) < FAST_PRAYER_THRESHOLD_MS) {
            isFastPrayerWarning = true
        }
        lastTriggerTimeMs = now
        sajdahPulseKey += 1
        triggerHaptic(context, 65L)
        if (sujoodInRakaat == 0) {
            sujoodInRakaat = 1
        } else if (sujoodInRakaat == 1) {
            sujoodInRakaat = 2
            if (currentRakaat >= selectedPreset.totalRakaat) {
                isPrayerComplete = true
                isSessionActive = false
                graceRemainingSec = 0
                triggerHaptic(context, 180L)
            }
        } else {
            currentRakaat += 1
            sujoodInRakaat = 1
        }
    }

    fun undoLastSajdah() {
        if (isPrayerComplete) {
            isPrayerComplete = false
            sujoodInRakaat = 1
            triggerHaptic(context, 30L)
            return
        }
        when {
            sujoodInRakaat > 0 -> {
                sujoodInRakaat -= 1
                triggerHaptic(context, 30L)
            }
            currentRakaat > 1 -> {
                currentRakaat -= 1
                sujoodInRakaat = 1
                triggerHaptic(context, 30L)
            }
        }
    }

    val canUndo = isPrayerComplete || sujoodInRakaat > 0 || currentRakaat > 1

    fun resetSession() {
        currentRakaat = 1
        sujoodInRakaat = 0
        isPrayerComplete = false
        lastTriggerTimeMs = 0L
        graceRemainingSec = 0
        isFastPrayerWarning = false
        sensorCurrentlyNear = false
    }

    // Auto-clear fast-prayer tranquility reminder after 4.5s
    LaunchedEffect(isFastPrayerWarning, sajdahPulseKey) {
        if (isFastPrayerWarning) {
            delay(4500L)
            isFastPrayerWarning = false
        }
    }

    // Guard 1: 10-second first-sujood grace timer so placing the phone beside the Turbah never false-triggers
    LaunchedEffect(isSessionActive) {
        if (isSessionActive && sujoodInRakaat == 0 && currentRakaat == 1) {
            graceRemainingSec = PLACEMENT_GRACE_SECONDS
            while (graceRemainingSec > 0 && isSessionActive) {
                delay(1000L)
                if (graceRemainingSec > 0) graceRemainingSec -= 1
            }
        } else if (!isSessionActive) {
            graceRemainingSec = 0
        }
    }

    DisposableEffect(isSessionActive) {
        val window = (context as? Activity)?.window
        if (isSessionActive) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    DisposableEffect(isSessionActive, selectedPreset, debounceWindowMs) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val proxSensor = sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY)
        if (proxSensor == null) {
            sensorAvailable = false
            onDispose { }
        } else {
            sensorAvailable = true
            val classifier = ProximityDistanceClassifier(proxSensor.maximumRange.coerceAtLeast(1f))
            var nearEnteredAtMs = 0L
            var isNearState = false
            var settleJob: Job? = null

            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    if (!isSessionActive || isPrayerComplete) return
                    val now = System.currentTimeMillis()
                    val isNear = classifier.classify(event.values[0])
                    sensorCurrentlyNear = isNear

                    // Ignore transitions during placement grace window
                    if (graceRemainingSec > 0) {
                        isNearState = isNear
                        nearEnteredAtMs = if (isNear) now else 0L
                        settleJob?.cancel()
                        return
                    }

                    if (isNear && !isNearState) {
                        // Forehead approached: cancel any pending lift-settle and record dwell start
                        settleJob?.cancel()
                        isNearState = true
                        nearEnteredAtMs = now
                    } else if (!isNear && isNearState) {
                        // Forehead lifted: verify Guard 2 (min near dwell >= 400ms), then wait Guard 3 (700ms settle)
                        isNearState = false
                        val dwellDuration = now - nearEnteredAtMs
                        if (dwellDuration >= MIN_NEAR_DWELL_MS) {
                            settleJob?.cancel()
                            settleJob = coroutineScope.launch {
                                delay(FAR_SETTLE_MS)
                                val commitNow = System.currentTimeMillis()
                                if (isSessionActive && !isPrayerComplete && !isNearState &&
                                    (commitNow - lastTriggerTimeMs) >= debounceWindowMs
                                ) {
                                    recordSajdah()
                                }
                            }
                        }
                    }
                }
                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            }
            if (isSessionActive) {
                sensorManager.registerListener(listener, proxSensor, SensorManager.SENSOR_DELAY_UI)
            }
            onDispose {
                settleJob?.cancel()
                classifier.reset()
                sensorCurrentlyNear = false
                sensorManager.unregisterListener(listener)
            }
        }
    }

    val guidanceBanner = when {
        isPrayerComplete -> "أتممت الصلاة بحمد الله — التشهد الأخير والتسليم"
        isSessionActive && graceRemainingSec > 0 ->
            "ضع الهاتف بجانب التربة — يبدأ الرصد التلقائي خلال ${toArabicDigits(graceRemainingSec)} ثوانٍ"
        sujoodInRakaat == 2 && currentRakaat == 2 && selectedPreset.totalRakaat > 2 ->
            "السجدة الثانية من الركعة الثانية — حان وقت التشهد الوسطي"
        sujoodInRakaat == 2 -> "أكملت سجدتي الركعة ${toArabicDigits(currentRakaat)} — قُم للركعة ${toArabicDigits(currentRakaat + 1)}"
        sujoodInRakaat == 1 -> "السجدة الأولى مكتملة — اجلس بين السجدتين ثم اسجد الثانية"
        else -> "في الركعة ${toArabicDigits(currentRakaat)} — ضع الهاتف أمام موضع السجود أو اضغط الزر أدناه"
    }

    val milestoneBadge = when {
        isPrayerComplete -> "التشهد والتسليم"
        isSessionActive && graceRemainingSec > 0 -> "مهلة التهيئة (${toArabicDigits(graceRemainingSec)} ث)"
        sujoodInRakaat == 2 && currentRakaat == 2 && selectedPreset.totalRakaat > 2 -> "التشهد الوسطي"
        sujoodInRakaat == 2 -> "القيام للركعة التالية"
        sujoodInRakaat == 1 -> "الجلوس بين السجدتين"
        else -> "قراءة وركوع ثم سجود"
    }

    val rakaatMetrics = com.example.ui.components.LocalAdaptiveMetrics.current
    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            RaqeemSubScreenTopBar(
                title = "عداد الركع والسجدات",
                subtitle = "لعلاج الشك والسهو في الصلاة",
                onBack = onBack
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color.Transparent)
                .verticalScroll(rememberScrollState())
                .padding(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 96.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.widthIn(max = rakaatMetrics.contentMaxWidth.coerceAtMost(780.dp)),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Sculpted Prayer Selector Pills + Custom Prayer Builder
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(allPresets, key = { it.id }) { preset ->
                        val selected = selectedPreset.id == preset.id
                        val bg by animateColorAsState(
                            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                            label = "preset_bg"
                        )
                        Surface(
                            onClick = {
                                selectedPreset = preset
                                resetSession()
                            },
                            shape = CircleShape,
                            color = bg,
                            modifier = Modifier
                                .testTag("rakaat_preset_${preset.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = preset.titleAr,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                )
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (selected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.18f)
                                            else MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = toArabicDigits(preset.totalRakaat),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }

                    item(key = "add_custom_prayer") {
                        Surface(
                            onClick = { showCustomPrayerDialog = true },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                            modifier = Modifier
                                .testTag("add_custom_prayer_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = "إضافة صلاة مخصصة",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "صلاة مخصصة",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                // Recessed Rakaat Stepper Track (adapts smoothly to 1..10 Rakaat)
                if (selectedPreset.totalRakaat <= 4) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .softNeumorphInset(
                                cornerRadius = 18.dp,
                                wellColor = wellColor,
                                isDark = isDark,
                                style = surfaceStyle,
                                primaryAccent = MaterialTheme.colorScheme.primary,
                                secondaryAccent = MaterialTheme.colorScheme.secondary
                            )
                            .padding(6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        for (r in 1..selectedPreset.totalRakaat) {
                            RakaatStepperPill(
                                r = r,
                                isCompleted = r < currentRakaat || (r == currentRakaat && sujoodInRakaat == 2) || isPrayerComplete,
                                isCurrent = r == currentRakaat && !isPrayerComplete,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                } else {
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .softNeumorphInset(
                                cornerRadius = 18.dp,
                                wellColor = wellColor,
                                isDark = isDark,
                                style = surfaceStyle,
                                primaryAccent = MaterialTheme.colorScheme.primary,
                                secondaryAccent = MaterialTheme.colorScheme.secondary
                            )
                            .padding(6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items((1..selectedPreset.totalRakaat).toList()) { r ->
                            RakaatStepperPill(
                                r = r,
                                isCompleted = r < currentRakaat || (r == currentRakaat && sujoodInRakaat == 2) || isPrayerComplete,
                                isCurrent = r == currentRakaat && !isPrayerComplete,
                                modifier = Modifier.width(86.dp)
                            )
                        }
                    }
                }

                // Giant Sculpted Interactive Sajdah Sanctuary Card (Theme-Harmonized)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .background(
                            Brush.verticalGradient(
                                if (isPrayerComplete) {
                                    listOf(activePalette.heroBright, activePalette.heroMid, activePalette.heroDeep)
                                } else {
                                    listOf(activePalette.heroMid, activePalette.heroDeep)
                                }
                            )
                        )
                        .islamicLatticeBackground(patternColor = GoldLight.copy(alpha = 0.06f), cellSizeDp = 44.dp)
                        .padding(vertical = 22.dp, horizontal = 18.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Top Live Sensor Status + Milestone Badge
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.12f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier.size(22.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isSessionActive) {
                                            ActiveSensorPulseRing()
                                        }
                                        Icon(
                                            imageVector = Icons.Filled.Sensors,
                                            contentDescription = null,
                                            tint = if (isSessionActive) GoldLight else Color.White.copy(alpha = 0.55f),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Text(
                                        text = if (isSessionActive) "المستشعر نشط" else "صلاة ${selectedPreset.titleAr}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSessionActive) GoldLight else Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Surface(
                                shape = CircleShape,
                                color = GoldLight.copy(alpha = 0.18f),
                            ) {
                                Text(
                                    text = milestoneBadge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GoldLight,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        // Large High-Contrast Counters (Rakaat + Sujood)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "الركعة الحالية",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White.copy(alpha = 0.78f)
                                )
                                Text(
                                    text = "${toArabicDigits(currentRakaat)} / ${toArabicDigits(selectedPreset.totalRakaat)}",
                                    style = MaterialTheme.typography.displayLarge.copy(
                                        fontSize = 52.sp,
                                        fontFamily = AmiriFontFamily
                                    ),
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(68.dp)
                                    .background(GoldLight.copy(alpha = 0.35f))
                            )

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "السجدة",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White.copy(alpha = 0.78f)
                                )
                                Text(
                                    text = "${toArabicDigits(sujoodInRakaat)} / ٢",
                                    style = MaterialTheme.typography.displayLarge.copy(
                                        fontSize = 52.sp,
                                        fontFamily = AmiriFontFamily
                                    ),
                                    color = GoldLight,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Two Illuminated Sajdah Beads
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            for (i in 1..2) {
                                val lit = sujoodInRakaat >= i
                                Surface(
                                    shape = CircleShape,
                                    color = if (lit) GoldLight else Color.White.copy(alpha = 0.14f),
                                ) {
                                    Text(
                                        text = if (i == 1) "السجدة ١" else "السجدة ٢",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (lit) activePalette.heroDeep else Color.White.copy(alpha = 0.72f),
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        // Live Proximity Readiness Indicator Pill
                        if (isSessionActive && !isPrayerComplete) {
                            Surface(
                                shape = CircleShape,
                                color = if (sensorCurrentlyNear) GoldLight.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.10f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(if (sensorCurrentlyNear) GoldLight else Color.White.copy(alpha = 0.6f))
                                    )
                                    Text(
                                        text = if (sensorCurrentlyNear) "حالة القرب: قريب (جبهة مرصودة)" else "حالة القرب: بعيد (بانتظار السجود)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (sensorCurrentlyNear) GoldLight else Color.White.copy(alpha = 0.85f),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        // Tactile Interactive Sajdah Orb with FluidTapHalo (responsive across phones & tablets)
                        val orbInteraction = remember { MutableInteractionSource() }
                        val sajdahOrbSize = minOf(
                            rakaatMetrics.maxWidth * 0.44f,
                            rakaatMetrics.maxHeight * 0.25f,
                            184.dp
                        ).coerceIn(132.dp, 184.dp)
                        Box(
                            modifier = Modifier.size(sajdahOrbSize),
                            contentAlignment = Alignment.Center
                        ) {
                            FluidTapHalo(
                                triggerKey = sajdahPulseKey,
                                color = GoldLight,
                                modifier = Modifier.fillMaxSize()
                            )
                            Surface(
                                onClick = { recordSajdah() },
                                enabled = !isPrayerComplete,
                                interactionSource = orbInteraction,
                                shape = CircleShape,
                                color = Color.Transparent,
                                modifier = Modifier
                                    .size(126.dp)
                                    .pressBounce(orbInteraction, pressedScale = 0.92f)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.radialGradient(
                                            if (isPrayerComplete) {
                                                listOf(GoldLight, GoldAntique)
                                            } else {
                                                listOf(activePalette.heroBright, activePalette.heroMid)
                                            }
                                        )
                                    )
                                    .testTag("manual_sajdah_btn")
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = if (isPrayerComplete) Icons.Filled.CheckCircle else Icons.Filled.TouchApp,
                                        contentDescription = if (isPrayerComplete) "تمت الصلاة" else "تسجيل سجدة",
                                        tint = if (isPrayerComplete) activePalette.heroDeep else GoldLight,
                                        modifier = Modifier.size(34.dp)
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = if (isPrayerComplete) "تقبّل الله" else "سجدة",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = AmiriFontFamily,
                                            fontSize = 21.sp
                                        ),
                                        fontWeight = FontWeight.Bold,
                                        color = if (isPrayerComplete) activePalette.heroDeep else Color.White
                                    )
                                    if (!isPrayerComplete) {
                                        Text(
                                            text = "اضغط للتجربة",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.78f)
                                        )
                                    }
                                }
                            }
                        }

                        // Contextual Guidance Pill + Placement Grace Skip + Fast-Prayer Tranquility Guard
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color.White.copy(alpha = 0.12f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    if (isPrayerComplete) {
                                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = GoldLight)
                                        Spacer(Modifier.width(8.dp))
                                    } else if (isSessionActive && graceRemainingSec > 0) {
                                        Icon(Icons.Filled.Timer, contentDescription = null, tint = GoldLight)
                                        Spacer(Modifier.width(8.dp))
                                    }
                                    Text(
                                        text = guidanceBanner,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White,
                                        textAlign = TextAlign.Center,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                                if (isSessionActive && graceRemainingSec > 0) {
                                    TextButton(
                                        onClick = { graceRemainingSec = 0 },
                                        modifier = Modifier.testTag("skip_grace_btn")
                                    ) {
                                        Text(
                                            text = "تخطي المهلة والبدء فوراً",
                                            color = GoldLight,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                if (isPrayerComplete) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Surface(
                                            onClick = onOpenTasbeeh,
                                            shape = RoundedCornerShape(14.dp),
                                            color = GoldLight,
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("rakaat_complete_tasbeeh_btn")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                                horizontalArrangement = Arrangement.Center,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.AutoAwesome,
                                                    contentDescription = null,
                                                    tint = activePalette.heroDeep,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(Modifier.width(5.dp))
                                                Text(
                                                    text = "تسبيح الزهراء",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = activePalette.heroDeep,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                        Surface(
                                            onClick = onOpenTaqibat,
                                            shape = RoundedCornerShape(14.dp),
                                            color = Color.White.copy(alpha = 0.18f),
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("rakaat_complete_taqibat_btn")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                                horizontalArrangement = Arrangement.Center,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.MenuBook,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(Modifier.width(5.dp))
                                                Text(
                                                    text = "التعقيبات",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (isFastPrayerWarning) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFFF59E0B).copy(alpha = 0.22f),
                                modifier = Modifier
                                    .fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.SelfImprovement,
                                        contentDescription = null,
                                        tint = Color(0xFFFDE68A),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "الطمأنينة في السجود مطلوبة — خذ وقتك بخشوع وهدوء.",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color(0xFFFEF3C7),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }

                // Primary Sensor + Undo + Reset Control Dock
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            if (isPrayerComplete) resetSession()
                            isSessionActive = !isSessionActive
                        },
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isSessionActive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("toggle_rakaat_sensor_btn")
                    ) {
                        Icon(
                            imageVector = if (isSessionActive) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                            contentDescription = null
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isSessionActive) "إيقاف مستشعر القرب" else "تفعيل عداد السجود التلقائي",
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { undoLastSajdah() },
                            enabled = canUndo,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("undo_rakaat_btn")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "تراجع عن آخر سجدة")
                            Spacer(Modifier.width(6.dp))
                            Text("تراجع", fontWeight = FontWeight.SemiBold)
                        }

                        OutlinedButton(
                            onClick = {
                                isSessionActive = false
                                resetSession()
                            },
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("reset_rakaat_btn")
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = "إعادة ضبط")
                            Spacer(Modifier.width(6.dp))
                            Text("تصفير", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                // Sculpted Sensor Instructions Card
                SoftNeumorphCard(
                    cornerRadius = 22.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Sensors,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "كيف يعمل مستشعر السجود؟",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (sensorAvailable) "مستشعر القرب متوفر وجاهز على جهازك" else "لا يتوفر مستشعر قرب — استخدم الزر اللمسي أعلاه",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Text(
                            text = "١. اختر الصلاة المطلوبة أو أنشئ صلاة مخصصة من الشريط العلوي.\n٢. اضغط «تفعيل عداد السجود التلقائي» لتبقى الشاشة مضاءة.\n٣. ضع الهاتف أمام التربة أو موضع السجود؛ سيحتسب كل سجدة مع اهتزاز خفيف وينبّهك عند التشهد الوسطي والأخير.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 22.sp
                        )

                        // Smart Debounce Guard selector to prevent double-counting
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "حماية منع التكرار",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(1000L to "١.٠ ث", 2500L to "٢.٥ ث", 3500L to "٣.٥ ث").forEach { (ms, label) ->
                                    val selected = debounceWindowMs == ms
                                    Surface(
                                        onClick = { debounceWindowMs = ms },
                                        shape = CircleShape,
                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                        modifier = Modifier.testTag("debounce_$ms")
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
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

    if (showCustomPrayerDialog) {
        var customName by remember { mutableStateOf("") }
        var customRakaat by remember { mutableIntStateOf(2) }
        AlertDialog(
            onDismissRequest = { showCustomPrayerDialog = false },
            title = { Text("إنشاء صلاة مخصصة") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = customName,
                        onValueChange = { customName = it },
                        label = { Text("اسم الصلاة (مثلاً: صلاة الليل أو الآيات)") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("custom_prayer_name_input")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "عدد الركعات",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            IconButton(
                                onClick = { if (customRakaat > 1) customRakaat -= 1 },
                                enabled = customRakaat > 1
                            ) {
                                Icon(Icons.Filled.Remove, contentDescription = "تقليل الركعات")
                            }
                            Text(
                                text = toArabicDigits(customRakaat),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            IconButton(
                                onClick = { if (customRakaat < 10) customRakaat += 1 },
                                enabled = customRakaat < 10
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = "زيادة الركعات")
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val title = customName.trim().ifBlank { "صلاة مخصصة (${toArabicDigits(customRakaat)})" }
                        val newPreset = PrayerRakaatPreset(
                            id = "custom_${System.currentTimeMillis()}",
                            titleAr = title,
                            totalRakaat = customRakaat
                        )
                        allPresets.add(newPreset)
                        persistCustomPresets()
                        selectedPreset = newPreset
                        resetSession()
                        showCustomPrayerDialog = false
                    },
                    modifier = Modifier.testTag("confirm_custom_prayer_btn")
                ) {
                    Text("إضافة")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomPrayerDialog = false }) { Text("إلغاء") }
            }
        )
    }
}

@Composable
private fun RakaatStepperPill(
    r: Int,
    isCompleted: Boolean,
    isCurrent: Boolean,
    modifier: Modifier = Modifier
) {
    val pillBg by animateColorAsState(
        when {
            isCompleted -> MaterialTheme.colorScheme.primary
            isCurrent -> MaterialTheme.colorScheme.surface
            else -> Color.Transparent
        },
        label = "rakaat_step_$r"
    )
    Surface(
        shape = RoundedCornerShape(13.dp),
        color = pillBg,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(vertical = 9.dp, horizontal = 4.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isCompleted) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(Modifier.width(3.dp))
            }
            Text(
                text = "ركعة ${toArabicDigits(r)}",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = when {
                    isCompleted -> MaterialTheme.colorScheme.onPrimary
                    isCurrent -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }
    }
}

/**
 * Isolated GPU-only active sensor pulse ring. Allocated ONLY while [isSessionActive] is true
 * and updates strictly in [graphicsLayer] — zero recompositions and zero layout passes.
 */
@Composable
private fun ActiveSensorPulseRing() {
    val radarAnim = rememberInfiniteTransition(label = "active_sajdah_radar")
    val radarScale = radarAnim.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(animation = tween(1100), repeatMode = RepeatMode.Restart),
        label = "radar_scale"
    )
    val radarAlpha = radarAnim.animateFloat(
        initialValue = 0.65f,
        targetValue = 0.0f,
        animationSpec = infiniteRepeatable(animation = tween(1100), repeatMode = RepeatMode.Restart),
        label = "radar_alpha"
    )
    Box(
        modifier = Modifier
            .size(20.dp)
            .graphicsLayer {
                val s = radarScale.value
                scaleX = s
                scaleY = s
                alpha = radarAlpha.value
            }
            .clip(CircleShape)
            .background(GoldLight)
    )
}
