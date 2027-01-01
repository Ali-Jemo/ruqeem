package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Paint as AndroidPaint
import android.graphics.Typeface
import android.hardware.GeomagneticField
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.Display
import android.view.Surface as AndroidSurface
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CompassCalibration
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.WarningAmber
import com.example.ui.components.RaqeemGlassFilterChip as FilterChip
import androidx.compose.material3.Icon
import com.example.ui.components.RaqeemGlassIconButton as IconButton
import androidx.compose.material3.MaterialTheme
import com.example.ui.components.RaqeemGlassSurface as Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.seed.RaqeemStaticData
import com.example.domain.PrayerTimeCalculator
import com.example.domain.UiSurfaceStyle
import com.example.domain.UserSettings
import com.example.domain.toArabicDigits
import com.example.ui.components.AdaptiveMetrics
import com.example.ui.components.SoftNeumorphCard
import com.example.ui.components.softNeumorphCircle
import com.example.ui.components.softNeumorphInset
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAntique
import com.example.ui.theme.GoldLight
import com.example.ui.theme.LocalUiSurfaceStyle
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

@Composable
fun QiblaScreen(
    settings: UserSettings,
    metrics: AdaptiveMetrics,
    initialDestinationId: String? = null,
    onBack: (() -> Unit)? = null
) {
    if (onBack != null) {
        BackHandler(onBack = onBack)
    }
    val context = LocalContext.current
    val activePalette = com.example.ui.theme.LocalPaletteStyle.current
    var selectedDest by remember(initialDestinationId) {
        mutableStateOf(
            RaqeemStaticData.holyDestinations.firstOrNull { it.id == initialDestinationId }
                ?: RaqeemStaticData.holyDestinations.first()
        )
    }
    var arModeEnabled by remember { mutableStateOf(false) }
    var showCalibrationDialog by remember { mutableStateOf(false) }
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        if (granted) {
            arModeEnabled = true
        } else {
            Toast.makeText(context, "يلزم إذن الكاميرا لتفعيل وضع الواقع المعزز AR", Toast.LENGTH_SHORT).show()
        }
    }

    // Location-aware GeomagneticField for True-North declination + expected µT baseline
    val geomagneticInfo = remember(settings.latitude, settings.longitude) {
        val field = GeomagneticField(
            settings.latitude.toFloat(),
            settings.longitude.toFloat(),
            0f,
            System.currentTimeMillis()
        )
        val expectedUt = (field.fieldStrength / 1000f).coerceIn(25f, 65f)
        field.declination to expectedUt
    }
    val declinationDeg = geomagneticInfo.first
    val expectedFieldUt = geomagneticInfo.second
    val latestArMode by rememberUpdatedState(arModeEnabled)
    val latestDeclination by rememberUpdatedState(declinationDeg)

    // Continuous unwrapped True-North azimuth, live µT field telemetry, spirit-level pitch/roll & accuracy tracking
    var azimuthDeg by remember { mutableFloatStateOf(0f) }
    var unwrappedAzimuth by remember { mutableFloatStateOf(0f) }
    var sensorAccuracy by remember { mutableIntStateOf(SensorManager.SENSOR_STATUS_ACCURACY_HIGH) }
    var sensorAvailable by remember { mutableStateOf(true) }
    var magneticFieldUt by remember { mutableFloatStateOf(expectedFieldUt) }
    var hasMagTelemetry by remember { mutableStateOf(false) }
    var isTiltWarning by remember { mutableStateOf(false) }
    var signedPitchDeg by remember { mutableFloatStateOf(0f) }
    var signedRollDeg by remember { mutableFloatStateOf(0f) }

    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val displayManager = context.getSystemService(DisplayManager::class.java)
        val rotSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val accelSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magSensor = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        if (rotSensor == null && (accelSensor == null || magSensor == null)) {
            sensorAvailable = false
            onDispose { }
        } else {
            val rotationMatrix = FloatArray(9)
            val arBaseMatrix = FloatArray(9)
            val remappedMatrix = FloatArray(9)
            val orientationAngles = FloatArray(3)
            val gravity = FloatArray(3)
            val geomagnetic = FloatArray(3)
            var hasGravity = false
            var hasMag = false
            var currentContinuous = 0f
            var emaFieldUt = expectedFieldUt
            var rotAccuracy = SensorManager.SENSOR_STATUS_ACCURACY_HIGH
            var magAccuracy = SensorManager.SENSOR_STATUS_ACCURACY_HIGH
            var lastUiEmitMs = 0L

            fun updateFromMatrix() {
                val rotation = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation
                    ?: AndroidSurface.ROTATION_0

                // In AR camera mode, project onto the rear-camera optical axis (AXIS_X, AXIS_Z)
                val sourceMatrix = if (latestArMode) {
                    SensorManager.remapCoordinateSystem(
                        rotationMatrix,
                        SensorManager.AXIS_X,
                        SensorManager.AXIS_Z,
                        arBaseMatrix
                    )
                    arBaseMatrix
                } else {
                    rotationMatrix
                }

                val (axisX, axisY) = when (rotation) {
                    AndroidSurface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
                    AndroidSurface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
                    AndroidSurface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
                    else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
                }
                SensorManager.remapCoordinateSystem(sourceMatrix, axisX, axisY, remappedMatrix)
                SensorManager.getOrientation(remappedMatrix, orientationAngles)

                val magneticDeg = ((Math.toDegrees(orientationAngles[0].toDouble()) + 360.0) % 360.0).toFloat()
                // Apply WMM geomagnetic declination for True North
                val trueNorthDeg = ((magneticDeg + latestDeclination) % 360f + 360f) % 360f

                val modPrev = ((currentContinuous % 360f) + 360f) % 360f
                var delta = trueNorthDeg - modPrev
                if (delta > 180f) delta -= 360f
                if (delta < -180f) delta += 360f
                currentContinuous += 0.22f * delta

                val nowMs = System.currentTimeMillis()
                if (nowMs - lastUiEmitMs >= 33L) {
                    lastUiEmitMs = nowMs
                    val rawPitch = Math.toDegrees(orientationAngles[1].toDouble()).toFloat()
                    val rawRoll = Math.toDegrees(orientationAngles[2].toDouble()).toFloat()
                    val pitchDeg = abs(rawPitch)
                    val rollDeg = abs(rawRoll)
                    signedPitchDeg = rawPitch.coerceIn(-45f, 45f)
                    signedRollDeg = rawRoll.coerceIn(-45f, 45f)
                    isTiltWarning = if (latestArMode) {
                        rollDeg > 25f
                    } else {
                        pitchDeg > 10f || rollDeg > 10f
                    }
                    unwrappedAzimuth = currentContinuous
                    azimuthDeg = ((currentContinuous % 360f) + 360f) % 360f
                    if (hasMag) {
                        magneticFieldUt = emaFieldUt
                        hasMagTelemetry = true
                    }
                }
            }

            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    when (event.sensor.type) {
                        Sensor.TYPE_ROTATION_VECTOR -> {
                            SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                            updateFromMatrix()
                        }
                        Sensor.TYPE_ACCELEROMETER -> {
                            System.arraycopy(event.values, 0, gravity, 0, 3)
                            hasGravity = true
                            if (rotSensor == null && hasMag &&
                                SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)
                            ) {
                                updateFromMatrix()
                            }
                        }
                        Sensor.TYPE_MAGNETIC_FIELD -> {
                            System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                            val rawUt = sqrt(
                                event.values[0] * event.values[0] +
                                    event.values[1] * event.values[1] +
                                    event.values[2] * event.values[2]
                            )
                            emaFieldUt = if (!hasMag) rawUt else emaFieldUt + 0.25f * (rawUt - emaFieldUt)
                            hasMag = true
                            if (rotSensor == null && hasGravity &&
                                SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)
                            ) {
                                updateFromMatrix()
                            }
                        }
                    }
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                    when (sensor?.type) {
                        Sensor.TYPE_ROTATION_VECTOR -> rotAccuracy = accuracy
                        Sensor.TYPE_MAGNETIC_FIELD -> magAccuracy = accuracy
                    }
                    sensorAccuracy = minOf(rotAccuracy, magAccuracy)
                }
            }

            if (rotSensor != null) {
                sensorManager.registerListener(listener, rotSensor, SensorManager.SENSOR_DELAY_UI)
                // Always monitor magnetometer alongside rotation vector for live µT interference detection
                if (magSensor != null) {
                    sensorManager.registerListener(listener, magSensor, SensorManager.SENSOR_DELAY_UI)
                }
            } else {
                sensorManager.registerListener(listener, accelSensor, SensorManager.SENSOR_DELAY_UI)
                sensorManager.registerListener(listener, magSensor, SensorManager.SENSOR_DELAY_UI)
            }

            onDispose { sensorManager.unregisterListener(listener) }
        }
    }

    val targetBearing = remember(settings.latitude, settings.longitude, selectedDest) {
        PrayerTimeCalculator.calculateBearing(
            settings.latitude,
            settings.longitude,
            selectedDest.latitude,
            selectedDest.longitude
        ).toFloat()
    }
    val distanceKm = remember(settings.latitude, settings.longitude, selectedDest) {
        PrayerTimeCalculator.calculateDistanceKm(
            settings.latitude,
            settings.longitude,
            selectedDest.latitude,
            selectedDest.longitude
        ).roundToInt()
    }

    val relativeAngle = remember(azimuthDeg, targetBearing) {
        var diff = targetBearing - azimuthDeg
        while (diff > 180f) diff -= 360f
        while (diff < -180f) diff += 360f
        diff
    }

    // Alignment hysteresis: enter ±5° (2D) / ±6° (AR), exit ±8° (2D) / ±10° (AR)
    var isAligned by remember { mutableStateOf(false) }
    val absRel = abs(relativeAngle)
    val enterDeg = if (arModeEnabled) 6f else 5f
    val exitDeg = if (arModeEnabled) 10f else 8f
    LaunchedEffect(absRel, arModeEnabled) {
        if (!isAligned && absRel <= enterDeg) {
            isAligned = true
        } else if (isAligned && absRel > exitDeg) {
            isAligned = false
        }
    }

    // 400ms alignment dwell + 2000ms cooldown before triggering decisive 200ms haptic confirmation
    var lastHapticAtMs by remember { mutableLongStateOf(0L) }
    LaunchedEffect(isAligned) {
        if (isAligned) {
            delay(400L)
            val now = System.currentTimeMillis()
            if (isAligned && (now - lastHapticAtMs) >= 2_000L) {
                lastHapticAtMs = now
                triggerHaptic(context, 200L)
            }
        }
    }

    val isMagneticInterference = hasMagTelemetry && (
        magneticFieldUt < expectedFieldUt * 0.55f ||
            magneticFieldUt > expectedFieldUt * 1.80f ||
            magneticFieldUt < 20f ||
            magneticFieldUt > 100f ||
            sensorAccuracy <= SensorManager.SENSOR_STATUS_ACCURACY_LOW
        )

    val calibrationLabel = when {
        !sensorAvailable -> "وضع الحساب الجغرافي (الشمال الحقيقي)"
        isMagneticInterference -> "تشويش مغناطيسي (${toArabicDigits(magneticFieldUt.roundToInt())} µT) — حرّك الهاتف بشكل رقم ٨"
        sensorAccuracy >= SensorManager.SENSOR_STATUS_ACCURACY_HIGH ->
            "شمال حقيقي • دقة عالية (${toArabicDigits(magneticFieldUt.roundToInt())} µT)"
        sensorAccuracy == SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM ->
            "شمال حقيقي • دقة متوسطة (${toArabicDigits(magneticFieldUt.roundToInt())} µT)"
        else -> "حرّك الهاتف بشكل رقم ٨ للمعايرة"
    }

    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.3f
    val isFlat = LocalUiSurfaceStyle.current == UiSurfaceStyle.CRISP_FLAT
    val wellColor = MaterialTheme.colorScheme.surfaceVariant

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header + Recessed Mode Switcher + Destinations Switcher
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp,
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 980.dp)
                    .padding(horizontal = metrics.horizontalPadding, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        if (onBack != null) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier.testTag("qibla_back_button")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                            }
                        }
                        Column {
                            Text(
                                text = "اتجاه القبلة والمراقد",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 25.sp
                                ),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "من ${settings.cityNameAr} إلى ${selectedDest.cityAr}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .softNeumorphInset(
                                cornerRadius = 22.dp,
                                wellColor = wellColor,
                                isDark = isDark,
                                style = LocalUiSurfaceStyle.current,
                                primaryAccent = MaterialTheme.colorScheme.primary,
                                secondaryAccent = MaterialTheme.colorScheme.secondary
                            )
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            onClick = { arModeEnabled = false },
                            shape = CircleShape,
                            color = if (!arModeEnabled) MaterialTheme.colorScheme.primary else Color.Transparent,
                            modifier = Modifier.testTag("qibla_mode_compass")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Filled.Explore,
                                    contentDescription = null,
                                    tint = if (!arModeEnabled) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "البوصلة",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (!arModeEnabled) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Surface(
                            onClick = {
                                if (hasCameraPermission) {
                                    arModeEnabled = true
                                } else {
                                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                }
                            },
                            shape = CircleShape,
                            color = if (arModeEnabled) MaterialTheme.colorScheme.primary else Color.Transparent,
                            modifier = Modifier.testTag("qibla_mode_ar")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Filled.CameraAlt,
                                    contentDescription = null,
                                    tint = if (arModeEnabled) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "AR",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (arModeEnabled) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(RaqeemStaticData.holyDestinations, key = { it.id }) { dest ->
                        val selected = dest.id == selectedDest.id
                        Surface(
                            onClick = { selectedDest = dest },
                            shape = CircleShape,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.background,
                            modifier = Modifier
                                .testTag("dest_chip_${dest.id}")
                        ) {
                            Text(
                                text = dest.nameAr,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                            )
                        }
                    }
                }
            }
        }

        val dialSection: @Composable () -> Unit = {
            if (arModeEnabled && hasCameraPermission) {
                ArQiblaCameraViewport(
                    destinationName = selectedDest.nameAr,
                    relativeAngle = relativeAngle,
                    isAligned = isAligned,
                    distanceKm = distanceKm
                )
            } else {
                AstrolabeQiblaDial(
                    targetAzimuth = unwrappedAzimuth,
                    targetBearing = targetBearing,
                    isAligned = isAligned,
                    destinationLabel = selectedDest.nameAr,
                    pitchDeg = signedPitchDeg,
                    rollDeg = signedRollDeg
                )
            }
        }

        val telemetrySection: @Composable () -> Unit = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SoftNeumorphCard(
                    cornerRadius = 22.dp,
                    surfaceColor = if (isAligned) activePalette.heroMid else MaterialTheme.colorScheme.surface,
                    accentRim = if (isAligned) GoldLight else MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isAligned) Color.White.copy(alpha = 0.16f)
                                    else MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isAligned) Icons.Filled.CheckCircle else Icons.Filled.Navigation,
                                contentDescription = null,
                                tint = if (isAligned) GoldLight else MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = when {
                                    isAligned -> "أنت متجه بدقة نحو ${selectedDest.nameAr}"
                                    relativeAngle > 0 -> "أدر الهاتف لليمين بمقدار ${toArabicDigits(abs(relativeAngle).roundToInt())}°"
                                    else -> "أدر الهاتف لليسار بمقدار ${toArabicDigits(abs(relativeAngle).roundToInt())}°"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isAligned) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = calibrationLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isAligned) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MetricBox(
                        label = "زاوية الاتجاه",
                        value = "${toArabicDigits(targetBearing.roundToInt())}°",
                        modifier = Modifier.weight(1f)
                    )
                    MetricBox(
                        label = "المسافة الجغرافية",
                        value = "${toArabicDigits(distanceKm)} كم",
                        modifier = Modifier.weight(1f)
                    )
                }

                if (isMagneticInterference || isTiltWarning) {
                    val alertColor = if (isMagneticInterference) Color(0xFFD97706) else MaterialTheme.colorScheme.primary
                    Surface(
                        onClick = { showCalibrationDialog = true },
                        shape = RoundedCornerShape(18.dp),
                        color = alertColor.copy(alpha = 0.13f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("qibla_calibration_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = if (isMagneticInterference) Icons.Filled.WarningAmber else Icons.Filled.ScreenRotation,
                                contentDescription = null,
                                tint = alertColor,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = if (isMagneticInterference) {
                                    "تنبيه تشويش مغناطيسي (${toArabicDigits(magneticFieldUt.roundToInt())} µT). اضغط هنا لدليل معايرة رقم ٨."
                                } else if (arModeEnabled) {
                                    "أمسك الهاتف بشكل عمودي مستقيم نحو الأفق لدقة أعلى في وضع الواقع المعزز."
                                } else {
                                    "ضع الهاتف بشكل أفقي حتى تستقر فقاعة الاستواء في مركز البوصلة."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                } else {
                    SoftNeumorphCard(
                        onClick = { showCalibrationDialog = true },
                        cornerRadius = 18.dp,
                        surfaceColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("qibla_calibration_info_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.11f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CompassCalibration,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "مُعاير على الشمال الحقيقي (${toArabicDigits(declinationDeg.roundToInt())}°). اضغط لمعايرة البوصلة بحركة رقم ٨.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        if (metrics.useTwoPane || metrics.useWidePlayerLayout) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 1040.dp)
                    .padding(start = metrics.horizontalPadding, end = metrics.horizontalPadding, top = 12.dp, bottom = 84.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    dialSection()
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                ) {
                    telemetrySection()
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                dialSection()
                telemetrySection()
            }
        }
    }

    if (showCalibrationDialog) {
        FigureEightCalibrationDialog(
            magneticFieldUt = magneticFieldUt.roundToInt(),
            expectedFieldUt = expectedFieldUt.roundToInt(),
            onDismiss = { showCalibrationDialog = false }
        )
    }
}

@Composable
private fun AstrolabeQiblaDial(
    targetAzimuth: Float,
    targetBearing: Float,
    isAligned: Boolean,
    destinationLabel: String,
    pitchDeg: Float = 0f,
    rollDeg: Float = 0f
) {
    // Keep animation State inside the dial and read strictly inside draw phase — zero parent recompositions!
    val animatedAzimuthState = animateFloatAsState(
        targetValue = targetAzimuth,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 240f),
        label = "smooth_compass"
    )
    val animatedRollState = animateFloatAsState(
        targetValue = (rollDeg / 28f).coerceIn(-1f, 1f),
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 220f),
        label = "level_roll"
    )
    val animatedPitchState = animateFloatAsState(
        targetValue = (pitchDeg / 28f).coerceIn(-1f, 1f),
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 220f),
        label = "level_pitch"
    )
    val isLevel = abs(pitchDeg) <= 4.5f && abs(rollDeg) <= 4.5f
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.3f
    val surfaceStyle = LocalUiSurfaceStyle.current
    val activePalette = com.example.ui.theme.LocalPaletteStyle.current
    val ringColor = if (isAligned) GoldLight else MaterialTheme.colorScheme.outline
    val needleColor = if (isAligned) GoldAntique else MaterialTheme.colorScheme.primary
    val labelTextColor = MaterialTheme.colorScheme.onSurface.toArgb()

    val dialMetrics = com.example.ui.components.LocalAdaptiveMetrics.current
    val maxDialSize = minOf(
        360.dp,
        (dialMetrics.maxHeight * if (dialMetrics.isShortHeight) 0.56f else 0.62f).coerceAtLeast(180.dp)
    )

    Box(
        modifier = Modifier
            .fillMaxWidth(0.88f)
            .widthIn(max = maxDialSize)
            .aspectRatio(1f)
            .softNeumorphCircle(
                fillColor = MaterialTheme.colorScheme.surface,
                isDark = isDark,
                accentRim = if (isAligned) GoldLight else MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                style = surfaceStyle,
                primaryAccent = MaterialTheme.colorScheme.primary,
                secondaryAccent = MaterialTheme.colorScheme.secondary
            )
            .padding(10.dp),
        contentAlignment = Alignment.Center
    ) {
        // Pre-cache brushes, Paint, 72 tick coordinates, and arrow Paths ONCE per size/theme via drawWithCache!
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val center = Offset(cx, cy)
                    val radius = size.minDimension * 0.45f

                    val auraBrush = Brush.radialGradient(
                        colors = listOf(GoldLight.copy(alpha = 0.28f), activePalette.heroBright.copy(alpha = 0.12f), Color.Transparent),
                        center = center,
                        radius = radius * 1.15f
                    )
                    val discBrush = Brush.radialGradient(
                        colors = listOf(activePalette.heroDeep.copy(alpha = 0.16f), activePalette.heroDeep.copy(alpha = 0.03f)),
                        center = center,
                        radius = radius
                    )
                    val outerRingStroke = Stroke(width = 6.dp.toPx())
                    val midRingStroke = Stroke(width = 1.5.dp.toPx())
                    val innerRingStroke = Stroke(width = 1.dp.toPx())

                    val tickCount = 72
                    val tickStartX = FloatArray(tickCount)
                    val tickStartY = FloatArray(tickCount)
                    val tickEndX = FloatArray(tickCount)
                    val tickEndY = FloatArray(tickCount)
                    val tickWidths = FloatArray(tickCount)
                    val tickColors = Array(tickCount) { ringColor }
                    val outerR = radius * 0.94f
                    val cardinalW = 3.dp.toPx()
                    val majorW = 2.dp.toPx()
                    val minorW = 1.dp.toPx()
                    val northRed = Color(0xFFD93829)
                    val northRedArgb = northRed.toArgb()

                    for (idx in 0 until tickCount) {
                        val deg = idx * 5
                        val rad = (deg * PI / 180.0).toFloat()
                        val sinR = sin(rad)
                        val cosR = cos(rad)
                        val isCardinal = deg % 90 == 0
                        val isMajor = deg % 30 == 0
                        val inner = when {
                            isCardinal -> radius * 0.77f
                            isMajor -> radius * 0.82f
                            else -> radius * 0.86f
                        }
                        tickStartX[idx] = cx + inner * sinR
                        tickStartY[idx] = cy - inner * cosR
                        tickEndX[idx] = cx + outerR * sinR
                        tickEndY[idx] = cy - outerR * cosR
                        tickWidths[idx] = when {
                            isCardinal -> cardinalW
                            isMajor -> majorW
                            else -> minorW
                        }
                        tickColors[idx] = when {
                            deg == 0 -> northRed
                            isCardinal -> GoldAntique
                            else -> ringColor.copy(alpha = 0.55f)
                        }
                    }

                    val cardinalPaint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
                        color = labelTextColor
                        textSize = 14.sp.toPx()
                        textAlign = AndroidPaint.Align.CENTER
                        typeface = Typeface.DEFAULT_BOLD
                    }
                    val textR = radius * 0.67f
                    val textOffsetY = 5.dp.toPx()
                    val cardinalChars = arrayOf("ش", "ق", "ج", "غ")
                    val cardinalX = floatArrayOf(cx, cx + textR, cx, cx - textR)
                    val cardinalY = floatArrayOf(cy - textR + textOffsetY, cy + textOffsetY, cy + textR + textOffsetY, cy + textOffsetY)

                    val arrowPath = Path().apply {
                        moveTo(cx, cy - radius * 0.78f)
                        lineTo(cx - 17.dp.toPx(), cy - radius * 0.16f)
                        lineTo(cx, cy - radius * 0.28f)
                        lineTo(cx + 17.dp.toPx(), cy - radius * 0.16f)
                        close()
                    }
                    val tailPath = Path().apply {
                        moveTo(cx, cy + radius * 0.34f)
                        lineTo(cx - 8.dp.toPx(), cy)
                        lineTo(cx + 8.dp.toPx(), cy)
                        close()
                    }
                    val beaconCenter = Offset(cx, cy - radius * 0.89f)
                    val beaconRadius = 10.dp.toPx()
                    val jewelOuter = 11.dp.toPx()
                    val jewelInner = 4.5.dp.toPx()

                    onDrawBehind {
                        if (isAligned) {
                            drawCircle(brush = auraBrush, radius = radius * 1.15f, center = center)
                        }
                        drawCircle(brush = discBrush, radius = radius, center = center)
                        drawCircle(color = ringColor, radius = radius, center = center, style = outerRingStroke)
                        drawCircle(color = GoldAntique.copy(alpha = 0.55f), radius = radius * 0.87f, center = center, style = midRingStroke)
                        drawCircle(color = GoldAntique.copy(alpha = 0.25f), radius = radius * 0.58f, center = center, style = innerRingStroke)

                        // Rotate cached compass rose strictly in Draw phase
                        rotate(degrees = -animatedAzimuthState.value, pivot = center) {
                            for (idx in 0 until tickCount) {
                                drawLine(
                                    color = tickColors[idx],
                                    start = Offset(tickStartX[idx], tickStartY[idx]),
                                    end = Offset(tickEndX[idx], tickEndY[idx]),
                                    strokeWidth = tickWidths[idx]
                                )
                            }

                            val nativeCanvas = drawContext.canvas.nativeCanvas
                            for (i in 0..3) {
                                cardinalPaint.color = if (i == 0) northRedArgb else labelTextColor
                                nativeCanvas.drawText(cardinalChars[i], cardinalX[i], cardinalY[i], cardinalPaint)
                            }

                            rotate(degrees = targetBearing, pivot = center) {
                                drawPath(arrowPath, color = needleColor)
                                drawPath(tailPath, color = GoldAntique.copy(alpha = 0.55f))
                                drawCircle(
                                    color = if (isAligned) GoldLight else GoldAntique,
                                    radius = beaconRadius,
                                    center = beaconCenter
                                )
                            }
                        }

                        // Live Spirit-Level Bubble Ring in Center
                        val levelRingR = 20.dp.toPx()
                        val bubbleMaxOffset = levelRingR * 0.62f
                        val bx = cx + animatedRollState.value * bubbleMaxOffset
                        val by = cy - animatedPitchState.value * bubbleMaxOffset
                        drawCircle(
                            color = if (isLevel) GoldLight.copy(alpha = 0.55f) else ringColor.copy(alpha = 0.35f),
                            radius = levelRingR,
                            center = center,
                            style = innerRingStroke
                        )
                        drawCircle(
                            color = if (isLevel) GoldLight else activePalette.heroBright.copy(alpha = 0.85f),
                            radius = 6.dp.toPx(),
                            center = Offset(bx, by)
                        )
                        drawCircle(color = GoldAntique, radius = jewelOuter * 0.62f, center = center, style = midRingStroke)
                        drawCircle(color = Color.White.copy(alpha = 0.85f), radius = jewelInner * 0.7f, center = center)
                    }
                }
        )

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
            tonalElevation = 2.dp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 14.dp)
        ) {
            Text(
                text = destinationLabel,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun ArQiblaCameraViewport(
    destinationName: String,
    relativeAngle: Float,
    isAligned: Boolean,
    distanceKm: Int
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val clampedOffsetFraction = (relativeAngle / 45f).coerceIn(-1f, 1f)

    // Ensure CameraX releases camera hardware immediately when exiting AR mode or Qibla screen
    DisposableEffect(context) {
        onDispose {
            runCatching {
                val future = ProcessCameraProvider.getInstance(context)
                if (future.isDone) {
                    future.get().unbindAll()
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(340.dp)
            .clip(RoundedCornerShape(24.dp))
            .testTag("ar_qibla_viewport")
    ) {
        AndroidView(
            factory = { ctx ->
                val previewView = PreviewView(ctx)
                val future = ProcessCameraProvider.getInstance(ctx)
                future.addListener({
                    runCatching {
                        val provider = future.get()
                        val preview = Preview.Builder().build().also {
                            it.surfaceProvider = previewView.surfaceProvider
                        }
                        provider.unbindAll()
                        provider.bindToLifecycle(
                            lifecycleOwner,
                            CameraSelector.DEFAULT_BACK_CAMERA,
                            preview
                        )
                    }
                }, ContextCompat.getMainExecutor(ctx))
                previewView
            },
            modifier = Modifier.fillMaxSize()
        )

        val activePalette = com.example.ui.theme.LocalPaletteStyle.current
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.25f))
                .padding(16.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = activePalette.heroDeep.copy(alpha = 0.84f),
                modifier = Modifier.align(Alignment.TopCenter)
            ) {
                Text(
                    text = "وضع الواقع المعزز AR • وجّه الكاميرا نحو الأفق",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }

            // GPU-only horizontal translation — eliminates layout passes on every 30Hz sensor tick!
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = if (isAligned) activePalette.heroMid.copy(alpha = 0.90f) else Color(0xCC172421),
                modifier = Modifier
                    .align(Alignment.Center)
                    .graphicsLayer {
                        translationX = clampedOffsetFraction * 90.dp.toPx()
                    }
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(if (isAligned) GoldLight else GoldAntique.copy(alpha = 0.4f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isAligned) Icons.Filled.CheckCircle else Icons.Filled.Explore,
                            contentDescription = null,
                            tint = activePalette.heroDeep,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Text(
                        text = destinationName,
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "${toArabicDigits(distanceKm)} كم",
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldLight
                    )
                }
            }
        }
    }
}

@Composable
private fun FigureEightCalibrationDialog(
    magneticFieldUt: Int,
    expectedFieldUt: Int,
    onDismiss: () -> Unit
) {
    val infiniteTransition = androidx.compose.animation.core.rememberInfiniteTransition(label = "fig8_calib")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = androidx.compose.animation.core.infiniteRepeatable(
            animation = androidx.compose.animation.core.tween(2600, easing = androidx.compose.animation.core.LinearEasing)
        ),
        label = "fig8_phase"
    )
    val primary = MaterialTheme.colorScheme.primary
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "معايرة البوصلة المغناطيسية",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                ) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val a = size.width * 0.34f
                    val b = size.height * 0.34f
                    val path = Path()
                    val steps = 80
                    for (i in 0..steps) {
                        val t = (i.toFloat() / steps) * (2f * PI.toFloat())
                        val x = cx + a * sin(t)
                        val y = cy + b * sin(t) * cos(t) * 2f
                        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }
                    path.close()
                    drawPath(
                        path = path,
                        color = primary.copy(alpha = 0.28f),
                        style = Stroke(width = 4.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
                    )
                    val px = cx + a * sin(phase)
                    val py = cy + b * sin(phase) * cos(phase) * 2f
                    drawCircle(
                        color = GoldLight.copy(alpha = 0.45f),
                        radius = 14.dp.toPx(),
                        center = Offset(px, py)
                    )
                    drawCircle(
                        color = primary,
                        radius = 7.dp.toPx(),
                        center = Offset(px, py)
                    )
                }
                Text(
                    text = "حرّك هاتفك في الهواء على شكل رقم (∞) ببطء ٣ مرات بعيداً عن الأغطية المغناطيسية والمعادن.",
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                ) {
                    Text(
                        text = "المجال الحالي: ${toArabicDigits(magneticFieldUt)} µT • الطبيعي: ${toArabicDigits(expectedFieldUt)} µT",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        },
        confirmButton = {
            com.example.ui.components.RaqeemGlassTextButton(onClick = onDismiss) {
                Text("تم")
            }
        }
    )
}

@Composable
private fun MetricBox(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    SoftNeumorphCard(
        cornerRadius = 20.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontFamily = AmiriFontFamily),
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

internal fun triggerHaptic(context: Context, durationMs: Long = 30L) {
    runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator?.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(durationMs)
            }
        }
    }
}
