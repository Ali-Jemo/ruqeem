package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.node.LayoutModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Zero-overhead pure `Modifier.Node` spring press scale (zero `Modifier.composed` sub-composition).
 *
 * When idle or scrolling (`scale == 1f`), places the child directly WITHOUT creating a GPU
 * `graphicsLayer` or running any sub-composition. Animates smoothly with spring physics ONLY
 * during an active touch press!
 */
fun Modifier.pressBounce(
    interactionSource: InteractionSource,
    pressedScale: Float = 0.97f
): Modifier = this then PressBounceElement(
    interactionSource = interactionSource,
    pressedScale = pressedScale
)

private data class PressBounceElement(
    val interactionSource: InteractionSource,
    val pressedScale: Float
) : ModifierNodeElement<PressBounceNode>() {
    override fun create(): PressBounceNode = PressBounceNode(interactionSource, pressedScale)

    override fun update(node: PressBounceNode) {
        val sourceChanged = node.interactionSource !== interactionSource
        node.interactionSource = interactionSource
        node.pressedScale = pressedScale
        if (sourceChanged && node.isAttached) {
            node.restartCollection()
        }
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "pressBounce"
        properties["pressedScale"] = pressedScale
    }
}

private class PressBounceNode(
    var interactionSource: InteractionSource,
    var pressedScale: Float
) : Modifier.Node(), LayoutModifierNode {

    private val scaleAnim = Animatable(1f)
    private var collectorJob: Job? = null
    private var animJob: Job? = null
    private val activePresses = mutableListOf<PressInteraction.Press>()

    override fun onAttach() {
        restartCollection()
    }

    override fun onDetach() {
        collectorJob?.cancel()
        collectorJob = null
        animJob?.cancel()
        animJob = null
        activePresses.clear()
    }

    fun restartCollection() {
        collectorJob?.cancel()
        animJob?.cancel()
        activePresses.clear()
        collectorJob = coroutineScope.launch {
            if (scaleAnim.value != 1f) {
                scaleAnim.snapTo(1f)
            }
            interactionSource.interactions.collect { interaction ->
                when (interaction) {
                    is PressInteraction.Press -> activePresses.add(interaction)
                    is PressInteraction.Release -> activePresses.remove(interaction.press)
                    is PressInteraction.Cancel -> activePresses.remove(interaction.press)
                }
                val target = if (activePresses.isNotEmpty()) pressedScale else 1f
                if (scaleAnim.targetValue != target) {
                    animJob?.cancel()
                    animJob = launch {
                        scaleAnim.animateTo(
                            targetValue = target,
                            animationSpec = spring(dampingRatio = 0.62f, stiffness = 480f)
                        )
                    }
                }
            }
        }
    }

    override fun MeasureScope.measure(
        measurable: Measurable,
        constraints: Constraints
    ): MeasureResult {
        val placeable = measurable.measure(constraints)
        return layout(placeable.width, placeable.height) {
            val s = scaleAnim.value
            if (s == 1f) {
                placeable.placeRelative(0, 0)
            } else {
                placeable.placeRelativeWithLayer(0, 0) {
                    scaleX = s
                    scaleY = s
                }
            }
        }
    }
}

/**
 * Zero-overhead wrapper kept for source compatibility; avoids delayed opacity pops
 * so the Home screen renders instantaneously on every Android device.
 */
@Composable
fun StaggeredReveal(
    @Suppress("UNUSED_PARAMETER") index: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(modifier = modifier) {
        content()
    }
}

/**
 * Crisp static luminous status indicator dot (zero 60fps infinite redraw overhead).
 */
@Composable
fun PulsingLiveDot(
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 8.dp
) {
    Box(
        modifier = modifier.size(size * 1.8f),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(size * 1.7f)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.25f))
        )
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(color)
        )
    }
}

/**
 * GPU-cached Islamic geometric Rub el Hizb vector overlay using [drawWithCache].
 * Renders crisp architectural geometry with ZERO per-frame allocations or 60fps idle drain.
 */
@Composable
fun HeroSanctuaryArtOverlay(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .drawWithCache {
                val w = size.width
                val h = size.height
                val orbCenter = Offset(w * 0.14f, h * 0.18f)
                val primaryOrbBrush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.14f),
                        Color(0xFF4CE8B5).copy(alpha = 0.05f),
                        Color.Transparent
                    ),
                    center = orbCenter,
                    radius = w * 0.50f
                )
                val starCenter = Offset(w * 0.90f, h * 0.22f)
                val starRadius = (w * 0.20f).coerceIn(52.dp.toPx(), 96.dp.toPx())
                val stroke = Stroke(width = 1.dp.toPx())
                val lineColor = Color.White.copy(alpha = 0.08f)
                val ringColor = Color.White.copy(alpha = 0.05f)
                val archPath = Path().apply {
                    moveTo(-w * 0.05f, h * 0.90f)
                    quadraticTo(w * 0.24f, h * 0.08f, w * 0.54f, h * 0.95f)
                }

                onDrawBehind {
                    drawCircle(brush = primaryOrbBrush, radius = w * 0.50f, center = orbCenter)
                    drawRect(
                        color = lineColor,
                        topLeft = Offset(starCenter.x - starRadius * 0.62f, starCenter.y - starRadius * 0.62f),
                        size = Size(starRadius * 1.24f, starRadius * 1.24f),
                        style = stroke
                    )
                    rotate(degrees = 45f, pivot = starCenter) {
                        drawRect(
                            color = lineColor,
                            topLeft = Offset(starCenter.x - starRadius * 0.62f, starCenter.y - starRadius * 0.62f),
                            size = Size(starRadius * 1.24f, starRadius * 1.24f),
                            style = stroke
                        )
                    }
                    drawCircle(color = ringColor, radius = starRadius * 0.94f, center = starCenter, style = stroke)
                    drawPath(path = archPath, color = Color.White.copy(alpha = 0.045f), style = stroke)
                }
            }
    )
}

/**
 * Clean circular completion ring for Khatmah / Quran progress.
 */
@Composable
fun CircularProgressRing(
    progress: Float,
    trackColor: Color,
    progressColor: Color,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    strokeWidth: Dp = 4.dp,
    centerContent: @Composable () -> Unit
) {
    val animatedSweep by animateFloatAsState(
        targetValue = (progress.coerceIn(0f, 1f) * 360f).coerceAtLeast(18f),
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 240f),
        label = "ring_sweep"
    )
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            drawArc(
                color = progressColor,
                startAngle = -90f,
                sweepAngle = animatedSweep,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }
        centerContent()
    }
}

/**
 * Crisp vertical rolling animation for live counters & progress labels.
 */
@Composable
fun RollingValueText(
    text: String,
    style: TextStyle,
    color: Color,
    fontWeight: FontWeight = FontWeight.Bold,
    modifier: Modifier = Modifier
) {
    AnimatedContent(
        targetState = text,
        transitionSpec = {
            (slideInVertically(tween(180)) { it / 2 } + fadeIn(tween(160))) togetherWith
                (slideOutVertically(tween(140)) { -it / 2 } + fadeOut(tween(120)))
        },
        label = "rolling_value_text",
        modifier = modifier
    ) { value ->
        Text(
            text = value,
            style = style,
            color = color,
            fontWeight = fontWeight
        )
    }
}

/**
 * Smooth spring-animated horizontal progress bar with crisp pill corners.
 */
@Composable
fun AnimatedEmeraldProgressBar(
    progress: Float,
    trackColor: Color,
    fillColor: Color,
    modifier: Modifier = Modifier,
    height: Dp = 5.dp
) {
    val animatedFill by animateFloatAsState(
        targetValue = progress.coerceIn(0.03f, 1f),
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 260f),
        label = "animated_progress_bar"
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(CircleShape)
            .background(trackColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(animatedFill)
                .height(height)
                .clip(CircleShape)
                .background(fillColor)
        )
    }
}
