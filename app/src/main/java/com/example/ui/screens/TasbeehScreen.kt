package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import android.view.SoundEffectConstants
import android.widget.Toast
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloseFullscreen
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.minimumInteractiveComponentSize
import com.example.ui.components.RaqeemGlassButton as Button
import com.example.ui.components.RaqeemGlassFilterChip as FilterChip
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.CustomTasbeehEntity
import com.example.data.seed.RaqeemStaticData
import com.example.domain.TasbeehPreset
import com.example.domain.toArabicDigits
import com.example.ui.components.FluidTapHalo
import com.example.ui.components.RaqeemSubScreenTopBar
import com.example.domain.UiSurfaceStyle
import com.example.ui.components.softNeumorphBevel
import com.example.ui.components.softNeumorphCircle
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalPaletteStyle
import com.example.ui.theme.LocalUiSurfaceStyle
import com.example.ui.theme.GoldAntique
import com.example.ui.theme.GoldLight
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private enum class TasbeehFeedbackMode(val labelAr: String) {
    HAPTIC_ONLY("اهتزاز فقط"),
    SOUND_AND_HAPTIC("صوت واهتزاز"),
    MUTE("صامت");

    fun next(): TasbeehFeedbackMode = when (this) {
        HAPTIC_ONLY -> SOUND_AND_HAPTIC
        SOUND_AND_HAPTIC -> MUTE
        MUTE -> HAPTIC_ONLY
    }
}

@Composable
fun TasbeehScreen(
    dailyTotal: Int,
    customTasbeehList: List<CustomTasbeehEntity>,
    onBack: () -> Unit,
    onIncrementDaily: () -> Unit,
    onResetDaily: () -> Unit,
    onAddCustomTasbeeh: (String, String, Int) -> Unit,
    onUpdateCustomCount: (CustomTasbeehEntity, Int) -> Unit,
    onDeleteCustomTasbeeh: (Int) -> Unit,
    initialPresetId: String = "zahra",
    initialCount: Int = 0,
    initialZahraStage: Int = 0,
    onSaveTasbeehState: (presetId: String, count: Int, zahraStage: Int) -> Unit = { _, _, _ -> }
) {
    var focusMode by remember { mutableStateOf(false) }
    BackHandler {
        if (focusMode) focusMode = false else onBack()
    }

    val context = LocalContext.current
    val view = LocalView.current
    val activePalette = LocalPaletteStyle.current
    var selectedPreset by remember {
        mutableStateOf(
            RaqeemStaticData.tasbeehPresets.firstOrNull { it.id == initialPresetId }
                ?: RaqeemStaticData.tasbeehPresets.first()
        )
    }
    var activeCustom by remember { mutableStateOf<CustomTasbeehEntity?>(null) }
    var count by remember {
        mutableIntStateOf(
            initialCount.coerceIn(0, selectedPreset.targetCount)
        )
    }
    var showAddDialog by remember { mutableStateOf(false) }
    var feedbackMode by remember { mutableStateOf(TasbeehFeedbackMode.HAPTIC_ONLY) }
    var tapPulse by remember { mutableStateOf(false) }
    var haloTrigger by remember { mutableIntStateOf(0) }
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.3f

    fun persistCurrentBuiltIn(preset: TasbeehPreset, newCount: Int) {
        val stage = if (preset.isZahraSequence) {
            when {
                newCount < 34 -> 0
                newCount < 67 -> 1
                newCount < 100 -> 2
                else -> 3
            }
        } else 0
        onSaveTasbeehState(preset.id, newCount, stage)
    }

    LaunchedEffect(tapPulse) {
        if (tapPulse) {
            delay(110L)
            tapPulse = false
        }
    }

    val buttonScaleState = animateFloatAsState(
        targetValue = if (tapPulse) 0.95f else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 520f),
        label = "tasbeeh_bounce"
    )

    val target = activeCustom?.targetCount ?: selectedPreset.targetCount
    val isZahra = activeCustom == null && selectedPreset.isZahraSequence

    val (activePhrase, phaseCount, phaseTarget) = remember(isZahra, count, selectedPreset, activeCustom) {
        if (isZahra) {
            when {
                count < 34 -> Triple("اللهُ أَكْبَرُ", count, 34)
                count < 67 -> Triple("الْحَمْدُ لِلَّهِ", count - 34, 33)
                count < 100 -> Triple("سُبْحَانَ اللَّهِ", count - 67, 33)
                else -> Triple("تقبّل اللهُ تسبيحك", 100, 100)
            }
        } else {
            val phrase = activeCustom?.phraseAr ?: selectedPreset.phraseAr
            Triple(phrase, count, target)
        }
    }

    val isDone = count >= target
    // Keep animation as State and read strictly inside Canvas draw phase — zero recompositions per tap!
    val progressState = animateFloatAsState(
        targetValue = (phaseCount.toFloat() / phaseTarget.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f),
        animationSpec = spring(),
        label = "tasbeeh_progress"
    )
    // Pre-compute 33-bead unit vectors once instead of running 66 trig calls on every animation frame
    val beadUnitVectors = remember {
        Pair(
            FloatArray(33) { i -> cos(((-90.0 + i * (360.0 / 33.0)) * PI / 180.0)).toFloat() },
            FloatArray(33) { i -> sin(((-90.0 + i * (360.0 / 33.0)) * PI / 180.0)).toFloat() }
        )
    }

    val tasbeehMetrics = com.example.ui.components.LocalAdaptiveMetrics.current
    val hapticsAllowed = com.example.ui.theme.LocalHapticsEnabled.current
    val orbSize = minOf(
        if (tasbeehMetrics.useWidePlayerLayout) tasbeehMetrics.maxWidth * 0.42f else tasbeehMetrics.maxWidth - 44.dp,
        tasbeehMetrics.maxHeight * (if (tasbeehMetrics.useWidePlayerLayout) 0.64f else 0.48f),
        308.dp
    ).coerceIn(190.dp, 308.dp)
    val innerDiscSize = orbSize * 0.734f

    fun performTasbeehTap() {
        tapPulse = true
        haloTrigger += 1
        if (!isDone) {
            val next = count + 1
            count = next
            onIncrementDaily()
            val custom = activeCustom
            if (custom != null) {
                onUpdateCustomCount(custom, next)
            } else {
                persistCurrentBuiltIn(selectedPreset, next)
            }
            val isMilestone = next == target || (isZahra && (next == 34 || next == 67 || next == 100))
            when (feedbackMode) {
                TasbeehFeedbackMode.SOUND_AND_HAPTIC -> {
                    view.playSoundEffect(SoundEffectConstants.CLICK)
                    com.example.ui.components.RaqeemHaptics.perform(
                        view,
                        hapticsAllowed,
                        if (isMilestone) com.example.ui.components.RaqeemHapticStyle.MILESTONE_COMPLETE
                        else com.example.ui.components.RaqeemHapticStyle.TASBEEH_BEAD
                    )
                    if (isMilestone && hapticsAllowed) triggerHaptic(context, 100L)
                }
                TasbeehFeedbackMode.HAPTIC_ONLY -> {
                    com.example.ui.components.RaqeemHaptics.perform(
                        view,
                        hapticsAllowed,
                        if (isMilestone) com.example.ui.components.RaqeemHapticStyle.MILESTONE_COMPLETE
                        else com.example.ui.components.RaqeemHapticStyle.TASBEEH_BEAD
                    )
                    if (isMilestone && hapticsAllowed) triggerHaptic(context, 100L)
                }
                TasbeehFeedbackMode.MUTE -> Unit
            }
        } else if (feedbackMode != TasbeehFeedbackMode.MUTE && hapticsAllowed) {
            com.example.ui.components.RaqeemHaptics.perform(
                view,
                true,
                com.example.ui.components.RaqeemHapticStyle.CONFIRM
            )
        }
    }

    if (focusMode) {
        // Serene Full-Screen Focus Tap Sanctuary
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(activePalette.heroDeep, activePalette.heroMid, activePalette.heroDeep)
                    )
                )
                .clickable { performTasbeehTap() }
                .testTag("tasbeeh_focus_tap_surface")
                .padding(horizontal = 24.dp, vertical = 48.dp)
        ) {
            Surface(
                onClick = { focusMode = false },
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.16f),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .minimumInteractiveComponentSize()
                    .testTag("tasbeeh_exit_focus_btn")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.CloseFullscreen,
                        contentDescription = "إنهاء وضع التركيز",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "خروج من وضع التركيز",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = activeCustom?.titleAr ?: selectedPreset.titleAr,
                    style = MaterialTheme.typography.labelLarge,
                    color = GoldLight
                )
                Text(
                    text = activePhrase,
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontFamily = AmiriFontFamily,
                        fontSize = 32.sp
                    ),
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Box(
                    modifier = Modifier.size(210.dp),
                    contentAlignment = Alignment.Center
                ) {
                    FluidTapHalo(
                        triggerKey = haloTrigger,
                        color = GoldLight,
                        modifier = Modifier.fillMaxSize()
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = toArabicDigits(phaseCount),
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontFamily = AmiriFontFamily,
                                fontSize = 84.sp
                            ),
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "من ${toArabicDigits(phaseTarget)}",
                            style = MaterialTheme.typography.titleMedium,
                            color = GoldLight
                        )
                    }
                }
                Text(
                    text = "اضغط في أي مكان على الشاشة للتسبيح بخشوع",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.72f),
                    textAlign = TextAlign.Center
                )
            }
        }
        return
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            RaqeemSubScreenTopBar(
                title = "المسبحة الإلكترونية",
                subtitle = "إجمالي اليوم: ${toArabicDigits(dailyTotal)} • ${feedbackMode.labelAr}",
                onBack = onBack,
                actions = {
                    IconButton(
                        onClick = { focusMode = true },
                        modifier = Modifier.testTag("tasbeeh_focus_mode_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CenterFocusStrong,
                            contentDescription = "وضع التركيز الكامل",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(
                        onClick = {
                            feedbackMode = feedbackMode.next()
                            Toast.makeText(context, "وضع التنبيه: ${feedbackMode.labelAr}", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.testTag("toggle_haptic_btn")
                    ) {
                        Icon(
                            imageVector = when (feedbackMode) {
                                TasbeehFeedbackMode.SOUND_AND_HAPTIC -> Icons.Filled.VolumeUp
                                TasbeehFeedbackMode.HAPTIC_ONLY -> Icons.Filled.Vibration
                                TasbeehFeedbackMode.MUTE -> Icons.Filled.VolumeOff
                            },
                            contentDescription = "نمط تنبيه التسبيح: ${feedbackMode.labelAr}",
                            tint = if (feedbackMode != TasbeehFeedbackMode.MUTE) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                            }
                        )
                    }
                    IconButton(
                        onClick = { showAddDialog = true },
                        modifier = Modifier.testTag("add_custom_tasbeeh_btn")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "إضافة ذكر مخصص")
                    }
                }
            )
        }
    ) { padding ->
        val presetsBar: @Composable () -> Unit = {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(RaqeemStaticData.tasbeehPresets) { preset ->
                    FilterChip(
                        selected = activeCustom == null && selectedPreset.id == preset.id,
                        onClick = {
                            activeCustom = null
                            selectedPreset = preset
                            count = 0
                            persistCurrentBuiltIn(preset, 0)
                        },
                        label = { Text(preset.titleAr, maxLines = 1) },
                        modifier = Modifier.testTag("tasbeeh_preset_${preset.id}")
                    )
                }
                items(customTasbeehList, key = { it.id }) { custom ->
                    FilterChip(
                        selected = activeCustom?.id == custom.id,
                        onClick = {
                            activeCustom = custom
                            count = custom.currentCount
                        },
                        label = { Text(custom.titleAr, maxLines = 1) },
                        trailingIcon = {
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(CircleShape)
                                    .clickable {
                                        if (activeCustom?.id == custom.id) {
                                            activeCustom = null
                                            count = 0
                                            persistCurrentBuiltIn(selectedPreset, 0)
                                        }
                                        onDeleteCustomTasbeeh(custom.id)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteOutline,
                                    contentDescription = "حذف ${custom.titleAr}",
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    )
                }
            }
        }

        val phraseBanner: @Composable () -> Unit = {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.Transparent,
                tonalElevation = 0.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .softNeumorphBevel(
                        cornerRadius = 24.dp,
                        surfaceColor = MaterialTheme.colorScheme.surface,
                        isDark = isDark,
                        style = LocalUiSurfaceStyle.current,
                        primaryAccent = MaterialTheme.colorScheme.primary,
                        secondaryAccent = MaterialTheme.colorScheme.secondary
                    )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = activeCustom?.titleAr ?: selectedPreset.titleAr,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = activePhrase,
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontFamily = AmiriFontFamily,
                            fontSize = if (tasbeehMetrics.isNarrowPhone) 24.sp else 28.sp
                        ),
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )
                    if (isZahra) {
                        // 3-Stage Visual Stepper for Tasbeeh Al-Zahra (٣٤ -> ٣٣ -> ٣٣)
                        val stages = listOf(
                            Triple("الله أكبر", "٣٤", count >= 34),
                            Triple("الحمد لله", "٣٣", count >= 67),
                            Triple("سبحان الله", "٣٣", count >= 100)
                        )
                        val activeIdx = when {
                            count < 34 -> 0
                            count < 67 -> 1
                            count < 100 -> 2
                            else -> 3
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            stages.forEachIndexed { idx, (label, goal, doneStage) ->
                                val isActiveStage = idx == activeIdx
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = when {
                                        doneStage -> MaterialTheme.colorScheme.primary
                                        isActiveStage -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
                                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (doneStage) {
                                            Icon(
                                                imageVector = Icons.Filled.Check,
                                                contentDescription = null,
                                                tint = GoldLight,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Spacer(Modifier.width(3.dp))
                                        }
                                        Text(
                                            text = "$label $goal",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (isActiveStage || doneStage) FontWeight.Bold else FontWeight.Medium,
                                            color = when {
                                                doneStage -> Color.White
                                                isActiveStage -> MaterialTheme.colorScheme.primary
                                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                        Text(
                            text = "الإجمالي: ${toArabicDigits(count)} / ١٠٠",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        val tasbeehOrb: @Composable () -> Unit = {
            Box(
                modifier = Modifier
                    .size(orbSize)
                    .graphicsLayer {
                        val s = buttonScaleState.value
                        scaleX = s
                        scaleY = s
                    }
                    .softNeumorphCircle(
                        fillColor = MaterialTheme.colorScheme.surface,
                        isDark = isDark,
                        accentRim = MaterialTheme.colorScheme.primary,
                        style = LocalUiSurfaceStyle.current,
                        primaryAccent = MaterialTheme.colorScheme.primary,
                        secondaryAccent = MaterialTheme.colorScheme.secondary
                    )
                    .clip(CircleShape)
                    .clickable { performTasbeehTap() }
                    .testTag("tasbeeh_tap_circle"),
                contentAlignment = Alignment.Center
            ) {
                FluidTapHalo(
                    triggerKey = haloTrigger,
                    color = if (isDone) GoldLight else activePalette.heroBright,
                    modifier = Modifier.fillMaxSize()
                )

                Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                    val totalBeads = 33
                    val litBeads = ((progressState.value * totalBeads).toInt()).coerceIn(0, totalBeads)
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val beadRingR = size.minDimension * 0.455f
                    val beadRadius = (size.minDimension * 0.018f).coerceIn(3.5.dp.toPx(), 5.5.dp.toPx())
                    val litR = beadRadius * 1.15f
                    val dimR = beadRadius * 0.85f
                    val glintR = beadRadius * 0.35f
                    val glintOffset = 1.5.dp.toPx()
                    val cosArr = beadUnitVectors.first
                    val sinArr = beadUnitVectors.second

                    for (i in 0 until totalBeads) {
                        val bx = cx + beadRingR * cosArr[i]
                        val by = cy + beadRingR * sinArr[i]
                        val isLit = i < litBeads
                        drawCircle(
                            color = if (isLit) GoldLight else GoldAntique.copy(alpha = 0.22f),
                            radius = if (isLit) litR else dimR,
                            center = Offset(bx, by)
                        )
                        if (isLit) {
                            drawCircle(
                                color = Color.White.copy(alpha = 0.65f),
                                radius = glintR,
                                center = Offset(bx - glintOffset, by - glintOffset)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .size(innerDiscSize)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = if (isDone) {
                                    listOf(GoldAntique, activePalette.heroMid)
                                } else {
                                    listOf(activePalette.heroBright, activePalette.heroDeep)
                                }
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
                        val strokeW = 6.dp.toPx()
                        val stroke = Stroke(width = strokeW, cap = StrokeCap.Round)
                        drawArc(
                            color = Color.White.copy(alpha = 0.16f),
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = stroke
                        )
                        drawArc(
                            color = GoldLight,
                            startAngle = -90f,
                            sweepAngle = 360f * progressState.value,
                            useCenter = false,
                            style = stroke
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (isDone) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "اكتمل",
                                tint = GoldLight,
                                modifier = Modifier.size(if (orbSize < 235.dp) 26.dp else 36.dp)
                            )
                            Spacer(Modifier.height(2.dp))
                        }
                        Text(
                            text = toArabicDigits(phaseCount),
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = if (orbSize < 235.dp) 46.sp else 62.sp,
                                fontFamily = AmiriFontFamily
                            ),
                            color = Color.White
                        )
                        Text(
                            text = "من ${toArabicDigits(phaseTarget)}",
                            style = MaterialTheme.typography.titleMedium,
                            color = GoldLight
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = if (isDone) "اضغط تصفير للبدء من جديد" else "اضغط للتسبيح",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.8f),
                            maxLines = 1
                        )
                    }
                }
            }
        }

        val controlsRow: @Composable () -> Unit = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        if (count > 0) {
                            val next = count - 1
                            count = next
                            val custom = activeCustom
                            if (custom != null) {
                                onUpdateCustomCount(custom, next)
                            } else {
                                persistCurrentBuiltIn(selectedPreset, next)
                            }
                        }
                    },
                    enabled = count > 0,
                    modifier = Modifier
                        .height(50.dp)
                        .testTag("tasbeeh_undo_btn")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "تراجع عن تسبيحة")
                }
                OutlinedButton(
                    onClick = {
                        count = 0
                        val custom = activeCustom
                        if (custom != null) {
                            onUpdateCustomCount(custom, 0)
                        } else {
                            persistCurrentBuiltIn(selectedPreset, 0)
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("tasbeeh_reset_current")
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("تصفير العداد", maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = onResetDaily,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("tasbeeh_reset_daily")
                ) {
                    Text("تصفير اليوم", maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                }
            }
        }

        if (tasbeehMetrics.useWidePlayerLayout) {
            // Two-Pane Landscape / Tablet Tasbeeh Sanctuary
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(Color.Transparent),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 1040.dp)
                        .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 84.dp),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        presetsBar()
                        phraseBanner()
                        controlsRow()
                    }
                    Box(
                        modifier = Modifier.weight(0.9f),
                        contentAlignment = Alignment.Center
                    ) {
                        tasbeehOrb()
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(Color.Transparent)
                    .verticalScroll(rememberScrollState())
                    .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(
                    modifier = Modifier.widthIn(max = 680.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    presetsBar()
                    phraseBanner()
                    tasbeehOrb()
                    controlsRow()
                }
            }
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var phrase by remember { mutableStateOf("") }
        var targetStr by remember { mutableStateOf("100") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("إضافة تسبيح مخصص") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("اسم الذكر") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = phrase,
                        onValueChange = { phrase = it },
                        label = { Text("نص الذكر") },
                        singleLine = false
                    )
                    OutlinedTextField(
                        value = targetStr,
                        onValueChange = { targetStr = it.filter(Char::isDigit).take(4) },
                        label = { Text("العدد المستهدف") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank() && phrase.isNotBlank()) {
                            onAddCustomTasbeeh(title, phrase, targetStr.toIntOrNull() ?: 100)
                            showAddDialog = false
                        }
                    }
                ) {
                    Text("حفظ")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("إلغاء") }
            }
        )
    }
}
