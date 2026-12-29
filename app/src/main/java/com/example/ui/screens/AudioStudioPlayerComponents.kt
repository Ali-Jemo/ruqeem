package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.SpatialAudioOff
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.AudioEqPreset
import com.example.domain.AudioTrackItem
import com.example.domain.SyncedTextLine
import com.example.domain.toArabicDigits
import com.example.service.AudioFxState
import com.example.ui.components.RaqeemAsyncImage
import com.example.ui.components.SoftNeumorphCard
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAntique
import com.example.ui.theme.GoldLight
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Skin 1: Mochy-inspired Spinning Obsidian & Emerald Vinyl Disc with animated golden tonearm.
 * Uses GPU-only [graphicsLayer] rotation + [drawWithCache] static vinyl geometry so spinning at
 * 60/120Hz performs ZERO recompositions and ZERO per-frame allocations.
 */
@Composable
fun VinylDiscPlayerSkin(
    track: AudioTrackItem,
    isPlaying: Boolean,
    modifier: Modifier = Modifier
) {
    val discAngleState = if (isPlaying) {
        val transition = rememberInfiniteTransition(label = "vinyl_spin")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 12_000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "vinyl_angle"
        )
    } else {
        null
    }

    val tonearmAngleState = animateFloatAsState(
        targetValue = if (isPlaying) 24f else 4f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 220f),
        label = "tonearm_swing"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(292.dp),
        contentAlignment = Alignment.Center
    ) {
        // Soft ambient emerald halo behind the vinyl
        Box(
            modifier = Modifier
                .size(264.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(
                            EmeraldPrimary.copy(alpha = if (isPlaying) 0.34f else 0.14f),
                            Color.Transparent
                        )
                    )
                )
        )

        // Rotating Vinyl Record — GPU-only rotationZ + drawWithCache grooves
        Box(
            modifier = Modifier
                .size(244.dp)
                .graphicsLayer {
                    rotationZ = discAngleState?.value ?: 0f
                },
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawWithCache {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val maxR = size.minDimension / 2f
                        val discBrush = Brush.radialGradient(
                            colors = listOf(Color(0xFF0A241E), Color(0xFF091412), Color(0xFF050A09)),
                            center = Offset(cx, cy),
                            radius = maxR
                        )
                        val rimStroke = Stroke(width = 1.6.dp.toPx())
                        val grooveStroke = Stroke(width = 0.8.dp.toPx())
                        val arcStroke = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
                        val rimRadius = maxR - 2.dp.toPx()
                        val grooveRadii = FloatArray(11) { i ->
                            maxR * (0.48f + ((i + 1).toFloat() / 11f) * 0.46f)
                        }
                        val arcTopLeft = Offset(cx - maxR * 0.78f, cy - maxR * 0.78f)
                        val arcSize = Size(maxR * 1.56f, maxR * 1.56f)

                        onDrawBehind {
                            drawCircle(brush = discBrush, radius = maxR)
                            drawCircle(
                                color = GoldLight.copy(alpha = 0.55f),
                                radius = rimRadius,
                                style = rimStroke
                            )
                            for (idx in grooveRadii.indices) {
                                val grooveNum = idx + 1
                                drawCircle(
                                    color = if (grooveNum % 3 == 0) GoldLight.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.08f),
                                    radius = grooveRadii[idx],
                                    style = grooveStroke
                                )
                            }
                            drawArc(
                                color = Color.White.copy(alpha = 0.12f),
                                startAngle = -55f,
                                sweepAngle = 38f,
                                useCenter = false,
                                topLeft = arcTopLeft,
                                size = arcSize,
                                style = arcStroke
                            )
                        }
                    }
            )

            // Center artwork label medallion
            Box(
                modifier = Modifier
                    .size(104.dp)
                    .clip(CircleShape)
                    .border(2.2.dp, GoldLight, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                RaqeemAsyncImage(
                    resId = track.artworkRes,
                    contentDescription = track.titleAr,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF0A1614))
                        .border(2.dp, GoldLight, CircleShape)
                )
            }
        }

        // Animated Metallic Brass Tonearm (GPU-only rotationZ + cached geometry)
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 22.dp, top = 12.dp)
                .size(92.dp, 146.dp)
                .graphicsLayer {
                    rotationZ = tonearmAngleState.value
                }
                .drawWithCache {
                    val pivot = Offset(size.width * 0.76f, size.height * 0.12f)
                    val elbow = Offset(size.width * 0.56f, size.height * 0.68f)
                    val head = Offset(size.width * 0.30f, size.height * 0.86f)
                    val pivotBrush = Brush.radialGradient(
                        listOf(GoldLight, GoldAntique),
                        center = pivot,
                        radius = 14.dp.toPx()
                    )
                    val pivotRadius = 12.dp.toPx()
                    val armStroke1 = 4.dp.toPx()
                    val armStroke2 = 4.5.dp.toPx()
                    val headTopLeft = Offset(head.x - 7.dp.toPx(), head.y - 5.dp.toPx())
                    val headSize = Size(14.dp.toPx(), 10.dp.toPx())
                    val headRadius = CornerRadius(3.dp.toPx())

                    onDrawBehind {
                        drawCircle(brush = pivotBrush, radius = pivotRadius, center = pivot)
                        drawLine(color = GoldLight, start = pivot, end = elbow, strokeWidth = armStroke1, cap = StrokeCap.Round)
                        drawLine(color = GoldAntique, start = elbow, end = head, strokeWidth = armStroke2, cap = StrokeCap.Round)
                        drawRoundRect(color = EmeraldPrimary, topLeft = headTopLeft, size = headSize, cornerRadius = headRadius)
                    }
                }
        )
    }
}

/**
 * Skin 2: Mochy-inspired Editorial Full-Bleed Sanctuary Poster Skin.
 */
@Composable
fun SanctuaryPosterSkin(
    track: AudioTrackItem,
    isPlaying: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1.06f)
            .clip(RoundedCornerShape(28.dp))
            .border(
                width = 1.4.dp,
                brush = Brush.linearGradient(listOf(GoldLight.copy(alpha = 0.75f), EmeraldPrimary.copy(alpha = 0.45f))),
                shape = RoundedCornerShape(28.dp)
            )
    ) {
        RaqeemAsyncImage(
            resId = track.artworkRes,
            contentDescription = track.titleAr,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0x44031B15),
                            Color(0x22031B15),
                            Color(0xD904211A),
                            Color(0xF5031712)
                        )
                    )
                )
        )

        // Top live / category glass badge
        Surface(
            shape = CircleShape,
            color = Color(0xAA04261E),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(14.dp)
                .border(0.8.dp, GoldLight.copy(alpha = 0.55f), CircleShape)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = if (track.isLiveStream) Icons.Filled.Radio else Icons.Filled.MusicNote,
                    contentDescription = null,
                    tint = GoldLight,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = if (track.isLiveStream) "بث مباشر ٢٤/٧" else track.category.labelAr,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Bottom Editorial Typography Overlay
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = track.titleAr,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = AmiriFontFamily,
                    fontSize = 25.sp
                ),
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${track.artistAr} • ${track.subtitleAr}",
                style = MaterialTheme.typography.bodySmall,
                color = GoldLight,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (isPlaying) {
                Spacer(Modifier.height(4.dp))
                StudioSpectrumCanvas(
                    isPlaying = true,
                    barCount = 24,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(22.dp)
                )
            }
        }
    }
}

/**
 * Skin 3: Studio Spectrum Waveform Visualizer Skin.
 */
@Composable
fun WaveformStudioSkin(
    track: AudioTrackItem,
    isPlaying: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(280.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF063A2E), EmeraldDeep, Color(0xFF031E18))
                )
            )
            .border(
                width = 1.4.dp,
                color = GoldLight.copy(alpha = 0.55f),
                shape = RoundedCornerShape(28.dp)
            )
            .padding(20.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.GraphicEq, contentDescription = null, tint = GoldLight, modifier = Modifier.size(18.dp))
                    Text(
                        text = "موجات استوديو رقيم",
                        style = MaterialTheme.typography.labelLarge,
                        color = GoldLight,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = if (isPlaying) "يعمل الآن" else "جاهز",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.78f)
                )
            }

            Box(
                modifier = Modifier
                    .size(116.dp)
                    .clip(CircleShape)
                    .border(2.5.dp, GoldLight, CircleShape)
            ) {
                RaqeemAsyncImage(
                    resId = track.artworkRes,
                    contentDescription = track.titleAr,
                    modifier = Modifier.fillMaxSize()
                )
            }

            StudioSpectrumCanvas(
                isPlaying = isPlaying,
                barCount = 28,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
            )
        }
    }
}

@Composable
private fun StudioSpectrumCanvas(
    isPlaying: Boolean,
    barCount: Int,
    modifier: Modifier = Modifier
) {
    // Keep State reference and read strictly inside Canvas draw phase — ZERO recompositions at 60/120Hz!
    val phaseState = if (isPlaying) {
        val transition = rememberInfiniteTransition(label = "studio_wave")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(1400, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "wave_phase"
        )
    } else {
        null
    }

    Canvas(modifier = modifier) {
        val phase = phaseState?.value ?: 0f
        val gap = 4.dp.toPx()
        val totalGaps = gap * (barCount - 1)
        val barW = ((size.width - totalGaps) / barCount).coerceAtLeast(2.dp.toPx())
        val midY = size.height / 2f
        val corner = CornerRadius(barW / 2f, barW / 2f)

        for (i in 0 until barCount) {
            val centerFactor = 1f - abs((i - barCount / 2f) / (barCount / 2f)) * 0.45f
            val hFraction = if (isPlaying) {
                val wave = 0.5f + 0.5f * sin(phase + i * 0.58f)
                val harmonic = 0.5f + 0.5f * sin(phase * 1.7f - i * 0.35f)
                (0.20f + 0.78f * (wave * 0.65f + harmonic * 0.35f) * centerFactor).coerceIn(0.15f, 1f)
            } else {
                (0.16f + 0.14f * centerFactor)
            }
            val barH = size.height * hFraction
            val left = i * (barW + gap)
            val isGoldBar = i % 4 == 0
            drawRoundRect(
                color = if (isGoldBar) GoldLight else Color(0xFF7CF5CA),
                topLeft = Offset(left, midY - barH / 2f),
                size = Size(barW, barH),
                cornerRadius = corner
            )
        }
    }
}

/**
 * Synchronized Follow-Along Arabic Text / Lyrics View (inspired by Mochy Music).
 * Automatically highlights the current verse/phrase and lets users tap any line to seek!
 */
@Composable
fun SyncedTextLyricsCard(
    lines: List<SyncedTextLine>,
    progressFraction: Float,
    canSeek: Boolean,
    onSeekToFraction: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeIdx = lines.indexOfLast { progressFraction >= it.fraction - 0.02f }.coerceAtLeast(0)

    SoftNeumorphCard(
        cornerRadius = 22.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "النص المتزامن مع التلاوة",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                if (canSeek) {
                    Text(
                        text = "اضغط أي سطر للانتقال إليه",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (lines.isEmpty()) {
                Text(
                    text = "استمتع بالاستماع — يدعم هذا المقطع الصوت النقي ومختبر المعادل الصوتي.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                )
            } else {
                lines.forEachIndexed { idx, line ->
                    val isCurrent = idx == activeIdx
                    val bg by animateColorAsState(
                        if (isCurrent) MaterialTheme.colorScheme.primary.copy(alpha = 0.13f) else Color.Transparent,
                        label = "lyric_bg_$idx"
                    )
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = bg,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(enabled = canSeek) { onSeekToFraction(line.fraction) }
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = line.textAr,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = AmiriFontFamily,
                                    fontSize = if (isCurrent) 21.sp else 18.sp,
                                    lineHeight = 32.sp
                                ),
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                                color = if (isCurrent) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.62f)
                                }
                            )
                            if (!line.noteAr.isNullOrBlank()) {
                                Text(
                                    text = line.noteAr,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isCurrent) GoldAntique else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Hardware Audio Lab & Equalizer Panel (5-band EQ, 6 Islamic acoustic presets, Bass Boost,
 * Sanctuary Reverb, and real Listening Statistics).
 */
@Composable
fun AudioLabEqualizerPanel(
    fxState: AudioFxState,
    totalListeningSeconds: Long,
    localTrackCount: Int,
    favoritesCount: Int,
    onSelectPreset: (AudioEqPreset) -> Unit,
    onBandGainChange: (Int, Float) -> Unit,
    onBassChange: (Int) -> Unit,
    onReverbToggle: (Boolean) -> Unit
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.3f

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Acoustic Presets Row
        SoftNeumorphCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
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
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.Tune, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Column {
                            Text(
                                text = "الأوضاع الصوتية الذكية",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = fxState.preset.subtitleAr,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = if (fxState.hardwareAttached) EmeraldPrimary.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = if (fxState.hardwareAttached) "DSP نشط" else "جاهز عند التشغيل",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (fxState.hardwareAttached) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(AudioEqPreset.entries, key = { it.id }) { preset ->
                        val selected = fxState.preset == preset
                        Surface(
                            onClick = { onSelectPreset(preset) },
                            shape = CircleShape,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                            modifier = Modifier.testTag("eq_preset_${preset.id}")
                        ) {
                            Text(
                                text = preset.labelAr,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                            )
                        }
                    }
                }
            }
        }

        // 5-Band Interactive Equalizer
        SoftNeumorphCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "معادل الترددات الخماسي (5-Band EQ)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                fxState.bandGainsDb.forEachIndexed { idx, gainDb ->
                    val label = fxState.bandLabels.getOrElse(idx) { "${idx + 1}" }
                    val gainSign = if (gainDb > 0.05f) "+" else ""
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.width(56.dp)
                        )
                        Slider(
                            value = gainDb,
                            onValueChange = { onBandGainChange(idx, it) },
                            valueRange = -12f..12f,
                            colors = SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.primary,
                                activeTrackColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "$gainSign${toArabicDigits(gainDb.roundToInt())} dB",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.width(48.dp),
                            textAlign = TextAlign.End
                        )
                    }
                }
            }
        }

        // Bass Boost + Sanctuary Hall Reverb
        SoftNeumorphCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "تعزيز الجهير (Bass Boost)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${toArabicDigits((fxState.bassStrength / 10f).roundToInt())}٪",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Slider(
                    value = fxState.bassStrength.toFloat(),
                    onValueChange = { onBassChange(it.roundToInt()) },
                    valueRange = 0f..1000f,
                    modifier = Modifier.testTag("eq_bass_slider")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.13f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SpatialAudioOff,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "صدى الحرم والصحن الشريف",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "يضيف امتداداً روحانياً دافئاً للتلاوة والأذان",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = fxState.reverbEnabled,
                        onCheckedChange = onReverbToggle,
                        modifier = Modifier.testTag("eq_reverb_switch")
                    )
                }
            }
        }

        // Listening Stats Summary Card
        SoftNeumorphCard(
            cornerRadius = 22.dp,
            surfaceColor = if (isDark) Color(0xFF0E2620) else Color(0xFFEEF7F3),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val mins = (totalListeningSeconds / 60L).toInt()
                AudioStatPill(
                    icon = Icons.Filled.Headphones,
                    value = "${toArabicDigits(mins)} د",
                    label = "وقت الاستماع"
                )
                AudioStatPill(
                    icon = Icons.Filled.MusicNote,
                    value = toArabicDigits(localTrackCount),
                    label = "ملفاتي المحلية"
                )
                AudioStatPill(
                    icon = Icons.Filled.GraphicEq,
                    value = toArabicDigits(favoritesCount),
                    label = "المفضلة الصوتية"
                )
            }
        }
    }
}

@Composable
private fun AudioStatPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    label: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontFamily = AmiriFontFamily),
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
