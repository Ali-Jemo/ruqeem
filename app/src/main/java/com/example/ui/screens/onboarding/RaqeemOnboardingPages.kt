package com.example.ui.screens.onboarding

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.domain.HijriCalendarEngine
import com.example.domain.OnboardingFocusGoal
import com.example.domain.toArabicDigits
import com.example.ui.components.RaqeemGlassSurface
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CairoFontFamily
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.sin

internal val ChampagneGold = Color(0xFFF3D999)
internal val DeepSanctuaryScrim = Color(0xFF061B15)

// =========================================================================
// PAGE 1: WELCOME, TIME-AWARE GREETING & LUXURY BRAND MAJESTY
// =========================================================================

@Composable
internal fun OnboardingWelcomePage(
    isDark: Boolean,
    goldAccent: Color,
    hijriOffsetDays: Int,
    parallaxOffset: Float
) {
    val colorScheme = MaterialTheme.colorScheme
    val scrollState = rememberScrollState()
    val previewSanctuary = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_onboarding_sanctuary_1798812765338)
    } else {
        null
    }
    val previewIcon = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_raqeem_icon_clean)
    } else {
        null
    }

    val timeGreetingAr = remember {
        when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 4..11 -> "صباح النور والبركة"
            in 12..16 -> "طاب يومك بذكر الله"
            in 17..20 -> "مساء السكينة والطمأنينة"
            else -> "ليلة مباركة وهادئة"
        }
    }
    val hijriToday = remember(hijriOffsetDays) {
        HijriCalendarEngine.fromGregorian(Calendar.getInstance(), hijriOffsetDays).formattedAr()
    }

    val haloTransition = rememberInfiniteTransition(label = "welcome_crest_halo")
    val haloAngle by haloTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 36000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "welcome_star_angle"
    )
    val counterHaloAngle by haloTransition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 48000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "welcome_counter_star_angle"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Editorial Full-Bleed Luxury Sanctuary Arch Card with Parallax Depth
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(358.dp)
                .clip(RoundedCornerShape(32.dp))
        ) {
            AsyncImage(
                model = R.drawable.img_onboarding_sanctuary_1798812765338,
                contentDescription = "محراب رقيم الزمردي المذهّب",
                placeholder = previewSanctuary,
                error = previewSanctuary,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = 1.08f
                        scaleY = 1.08f
                        translationX = parallaxOffset * -42f
                    }
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to DeepSanctuaryScrim.copy(alpha = 0.45f),
                            0.38f to DeepSanctuaryScrim.copy(alpha = 0.30f),
                            0.70f to DeepSanctuaryScrim.copy(alpha = 0.84f),
                            1.0f to DeepSanctuaryScrim.copy(alpha = 0.97f)
                        )
                    )
            )

            // Top Floating Time-Aware Greeting + Hijri Date Pill
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 16.dp, start = 16.dp, end = 16.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF061B15).copy(alpha = 0.70f))
                    .padding(horizontal = 14.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.WbTwilight,
                    contentDescription = null,
                    tint = ChampagneGold,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = "$timeGreetingAr • $hijriToday",
                    fontFamily = CairoFontFamily,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ChampagneGold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Dual-Rotating Sacred Octagram Crest + Amiri Calligraphy Title
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier.size(104.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val c = Offset(size.width / 2f, size.height / 2f)
                        val r = size.minDimension * 0.47f
                        rotate(degrees = haloAngle, pivot = c) {
                            drawOctagramPath(center = c, radius = r, color = ChampagneGold.copy(alpha = 0.62f))
                        }
                        rotate(degrees = counterHaloAngle, pivot = c) {
                            drawOctagramPath(center = c, radius = r * 0.84f, color = ChampagneGold.copy(alpha = 0.30f))
                        }
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(ChampagneGold.copy(alpha = 0.34f), Color.Transparent),
                                center = c,
                                radius = r
                            ),
                            radius = r,
                            center = c
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(66.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF0A2A21).copy(alpha = 0.90f)),
                        contentAlignment = Alignment.Center
                    ) {
                        AsyncImage(
                            model = R.drawable.img_raqeem_icon_clean,
                            contentDescription = "شعار تطبيق رقيم",
                            placeholder = previewIcon,
                            error = previewIcon,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                        )
                    }
                }

                Text(
                    text = "أهلاً بك في رَقِيم",
                    fontFamily = AmiriFontFamily,
                    fontSize = 35.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "مساحتك الروحانية اليومية بتجربة فاخرة، هادئة، ومتكاملة — صُمّمت بعناية لترافق يومك دون تشتيت.",
                    fontFamily = CairoFontFamily,
                    fontSize = 13.5.sp,
                    lineHeight = 21.5.sp,
                    color = Color.White.copy(alpha = 0.88f),
                    textAlign = TextAlign.Center
                )
            }
        }

        // Three Luxury Promise Cards
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            OnboardingValueRow(
                icon = Icons.Rounded.CloudOff,
                iconTint = goldAccent,
                title = "يعمل ١٠٠٪ بدون إنترنت",
                subtitle = "مصحف المدينة ٦٠٤ صفحة مع التفسير، الأدعية والزيارات، المواقيت و٧٬٢٠٠+ مدينة على جهازك.",
                isDark = isDark
            )
            OnboardingValueRow(
                icon = Icons.Rounded.Shield,
                iconTint = colorScheme.primary,
                title = "وقار وخصوصية تامة بلا إعلانات",
                subtitle = "بلا نوافذ مزعجة ولا تتبّع — تجربة نقيّة مصمّمة للخشوع وراحة العين.",
                isDark = isDark
            )
            OnboardingValueRow(
                icon = Icons.Rounded.AutoAwesome,
                iconTint = colorScheme.tertiary,
                title = "ذكاء هادئ يتكيّف مع عاداتك",
                subtitle = "يرتّب شاشتك الرئيسية وأعمال اليوم والليلة تلقائياً حسب وقتك واهتماماتك.",
                isDark = isDark
            )
        }
    }
}

@Composable
private fun OnboardingValueRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    isDark: Boolean
) {
    val colorScheme = MaterialTheme.colorScheme
    RaqeemGlassSurface(
        shape = RoundedCornerShape(22.dp),
        color = colorScheme.surface.copy(alpha = if (isDark) 0.68f else 0.85f),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(iconTint.copy(alpha = if (isDark) 0.20f else 0.13f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    fontFamily = CairoFontFamily,
                    fontSize = 14.2.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    fontFamily = CairoFontFamily,
                    fontSize = 11.8.sp,
                    lineHeight = 17.5.sp,
                    color = colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// =========================================================================
// PAGE 2: INTERACTIVE APP MAP WITH LIVE MINI-FEATURE PREVIEWS
// =========================================================================

@Immutable
private data class OnboardingPillar(
    val id: String,
    val titleAr: String,
    val summaryAr: String,
    val liveBadgeAr: String,
    val livePreviewTextAr: String,
    val icon: ImageVector,
    val accentColor: Color,
    val tabIndex: Int
)

@Composable
internal fun OnboardingTourMapPage(
    isDark: Boolean,
    goldAccent: Color,
    parallaxOffset: Float
) {
    val colorScheme = MaterialTheme.colorScheme
    val scrollState = rememberScrollState()
    val previewMushaf = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_onboarding_mushaf_1798812767108)
    } else {
        null
    }

    val pillars = remember(colorScheme.primary, colorScheme.tertiary, goldAccent) {
        listOf(
            OnboardingPillar(
                id = "home",
                titleAr = "الرئيسية الذكية وأعمال اليوم",
                summaryAr = "بطاقة الصلاة الحية، الورد اليومي، وأعمال اليوم والليلة مرتّبة تلقائياً حسب وقتك.",
                liveBadgeAr = "ذكي وتلقائي",
                livePreviewTextAr = "تُبرز أقسامك الأكثر استخداماً كل صباح ومساء وتناسب كبار السن تلقائياً.",
                icon = Icons.Rounded.Home,
                accentColor = colorScheme.primary,
                tabIndex = 0
            ),
            OnboardingPillar(
                id = "quran_duas",
                titleAr = "المصحف والأدعية والزيارات",
                summaryAr = "مصحف المدينة ٦٠٤ صفحة بالتفسير والتلاوة آية بآية، ومكتبة شاملة للأدعية والمناجاة والصحيفة.",
                liveBadgeAr = "نص + صوت متزامن",
                livePreviewTextAr = "﴿ بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ ﴾ • تظليل فوري للآية وحفظ مواضع القراءة.",
                icon = Icons.AutoMirrored.Rounded.MenuBook,
                accentColor = goldAccent,
                tabIndex = 1
            ),
            OnboardingPillar(
                id = "audio",
                titleAr = "الاستوديو الصوتي وقوائمك",
                summaryAr = "تلاوات مرتلة، أدعية وزيارات مسموعة، قوائم ذكية تلقائية، ومعادل صوت احترافي.",
                liveBadgeAr = "قوائم مخصصة",
                livePreviewTextAr = "قائمة «أعمال اليوم» تتجدد صوتياً كل يوم مع حفظ للاستماع بدون إنترنت.",
                icon = Icons.Rounded.GraphicEq,
                accentColor = colorScheme.tertiary,
                tabIndex = 2
            ),
            OnboardingPillar(
                id = "sections",
                titleAr = "الأقسام والعبادات والأدوات",
                summaryAr = "بوصلة القبلة والمراقد، السبحة، عدّاد الركعات، الختمة، التقويم الهجري، والنسخ الاحتياطي.",
                liveBadgeAr = "٢٠+ أداة",
                livePreviewTextAr = "كل أدواتك مرتّبة في ٤ تبويبات واضحة بالأسفل مع مفضلة وبحث فوري.",
                icon = Icons.Rounded.GridView,
                accentColor = Color(0xFF10B981),
                tabIndex = 3
            )
        )
    }

    var selectedPillarIdx by rememberSaveable { mutableIntStateOf(0) }
    val activePillar = pillars[selectedPillarIdx.coerceIn(0, pillars.lastIndex)]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(11.dp)
    ) {
        // Panoramic Editorial Header Card with Parallax
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 7.8f)
                .clip(RoundedCornerShape(28.dp))
        ) {
            AsyncImage(
                model = R.drawable.img_onboarding_mushaf_1798812767108,
                contentDescription = "مصحف مخطوط ومدالية هندسية إسلامية مذهّبة",
                placeholder = previewMushaf,
                error = previewMushaf,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = 1.08f
                        scaleY = 1.08f
                        translationX = parallaxOffset * -36f
                    }
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to DeepSanctuaryScrim.copy(alpha = 0.22f),
                            0.55f to DeepSanctuaryScrim.copy(alpha = 0.68f),
                            1.0f to DeepSanctuaryScrim.copy(alpha = 0.95f)
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = "خريطة رقيم التفاعلية — اضغط على أي مساحة لمعاينتها",
                    fontFamily = CairoFontFamily,
                    fontSize = 11.2.sp,
                    fontWeight = FontWeight.Bold,
                    color = ChampagneGold
                )
                Text(
                    text = "كل ما تحتاجه… في ٤ مساحات مرتّبة",
                    fontFamily = AmiriFontFamily,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        // Interactive 4-Pillar Accordion Cards with Live Mini-Preview Pill
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            pillars.forEachIndexed { index, pillar ->
                val isSelected = index == selectedPillarIdx
                val cardBg by animateColorAsState(
                    targetValue = if (isSelected) {
                        pillar.accentColor.copy(alpha = if (isDark) 0.24f else 0.14f)
                    } else {
                        colorScheme.surface.copy(alpha = if (isDark) 0.62f else 0.82f)
                    },
                    animationSpec = tween(220),
                    label = "pillar_bg_${pillar.id}"
                )

                RaqeemGlassSurface(
                    onClick = { selectedPillarIdx = index },
                    shape = RoundedCornerShape(22.dp),
                    color = cardBg,
                    shadowElevation = if (isSelected) 4.dp else 1.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("onboarding_pillar_${pillar.id}")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 15.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (isSelected) pillar.accentColor
                                        else pillar.accentColor.copy(alpha = if (isDark) 0.22f else 0.13f)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = pillar.icon,
                                    contentDescription = null,
                                    tint = if (isSelected) Color.White else pillar.accentColor,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = pillar.titleAr,
                                        fontFamily = CairoFontFamily,
                                        fontSize = 14.2.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(pillar.accentColor.copy(alpha = if (isDark) 0.26f else 0.15f))
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = pillar.liveBadgeAr,
                                            fontFamily = CairoFontFamily,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = pillar.accentColor
                                        )
                                    }
                                }
                                Text(
                                    text = pillar.summaryAr,
                                    fontFamily = CairoFontFamily,
                                    fontSize = 11.8.sp,
                                    lineHeight = 17.5.sp,
                                    color = colorScheme.onSurfaceVariant,
                                    maxLines = if (isSelected) 3 else 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        AnimatedVisibility(
                            visible = isSelected,
                            enter = fadeIn(tween(180)) + expandVertically(tween(220)),
                            exit = fadeOut(tween(120)) + shrinkVertically(tween(180))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(colorScheme.surface.copy(alpha = if (isDark) 0.56f else 0.78f))
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = pillar.accentColor,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = pillar.livePreviewTextAr,
                                    fontFamily = if (pillar.id == "quran_duas") AmiriFontFamily else CairoFontFamily,
                                    fontSize = if (pillar.id == "quran_duas") 14.sp else 11.8.sp,
                                    lineHeight = 18.sp,
                                    color = colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        // Miniature Interactive Bottom-Navigation Orientation Preview
        RaqeemGlassSurface(
            shape = RoundedCornerShape(22.dp),
            color = colorScheme.surface.copy(alpha = if (isDark) 0.66f else 0.85f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "شريط التنقّل السريع في أسفل التطبيق",
                    fontFamily = CairoFontFamily,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val navItems = listOf(
                        Triple("الرئيسية", Icons.Rounded.Home, 0),
                        Triple("الأقسام", Icons.Rounded.GridView, 3),
                        Triple("المفضلة", Icons.Rounded.Star, 1),
                        Triple("الإعدادات", Icons.Rounded.Settings, 2)
                    )
                    navItems.forEach { (label, icon, mappedIdx) ->
                        val highlighted = activePillar.tabIndex == mappedIdx
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (highlighted) colorScheme.primary.copy(alpha = if (isDark) 0.24f else 0.14f)
                                    else Color.Transparent
                                )
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (highlighted) colorScheme.primary else colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(19.dp)
                            )
                            Text(
                                text = label,
                                fontFamily = CairoFontFamily,
                                fontSize = 11.sp,
                                fontWeight = if (highlighted) FontWeight.Bold else FontWeight.Medium,
                                color = if (highlighted) colorScheme.primary else colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================
// PAGE 3: PERSONAL SPIRITUAL FOCUS GOALS & DAILY QURAN WIRD GOAL
// =========================================================================

@Composable
internal fun OnboardingRoutinePage(
    selectedGoals: Set<OnboardingFocusGoal>,
    dailyQuranPageGoal: Int,
    isDark: Boolean,
    goldAccent: Color,
    onToggleGoal: (OnboardingFocusGoal) -> Unit,
    onSelectDailyQuranGoal: (Int) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val scrollState = rememberScrollState()

    val goalVisuals = remember(colorScheme.primary, colorScheme.tertiary, goldAccent) {
        mapOf(
            OnboardingFocusGoal.QURAN_DAILY to (Icons.Rounded.MenuBook to colorScheme.primary),
            OnboardingFocusGoal.DUAS_ZIYARAT to (Icons.Rounded.AutoAwesome to goldAccent),
            OnboardingFocusGoal.PRAYER_ADHAN to (Icons.Rounded.Explore to colorScheme.tertiary),
            OnboardingFocusGoal.SENIOR_COMFORT to (Icons.Rounded.AccessibilityNew to Color(0xFF10B981))
        )
    }

    val estimatedKhatmahDays = ceil(604.0 / dailyQuranPageGoal.coerceAtLeast(1)).toInt()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "ما الأهم في يومك الروحاني؟",
                fontFamily = AmiriFontFamily,
                fontSize = 29.sp,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onBackground
            )
            Text(
                text = "اختر اهتماماً أو أكثر — سيقوم رقيم تلقائياً بترتيب شاشتك الرئيسية وتجهيز قوائمك وحجم الخط لتناسبك من اللحظة الأولى.",
                fontFamily = CairoFontFamily,
                fontSize = 12.8.sp,
                lineHeight = 19.5.sp,
                color = colorScheme.onSurfaceVariant
            )
        }

        // 4 Interactive Focus Persona Cards
        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            OnboardingFocusGoal.entries.forEach { goal ->
                val isSelected = goal in selectedGoals
                val (icon, accent) = goalVisuals[goal] ?: (Icons.Rounded.AutoAwesome to colorScheme.primary)
                val bg by animateColorAsState(
                    targetValue = if (isSelected) {
                        accent.copy(alpha = if (isDark) 0.24f else 0.14f)
                    } else {
                        colorScheme.surface.copy(alpha = if (isDark) 0.64f else 0.82f)
                    },
                    animationSpec = tween(220),
                    label = "goal_bg_${goal.id}"
                )

                RaqeemGlassSurface(
                    onClick = { onToggleGoal(goal) },
                    shape = RoundedCornerShape(22.dp),
                    color = bg,
                    shadowElevation = if (isSelected) 3.dp else 1.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("onboarding_goal_${goal.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 15.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (isSelected) accent else accent.copy(alpha = if (isDark) 0.22f else 0.13f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (isSelected) Color.White else accent,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = goal.titleAr,
                                    fontFamily = CairoFontFamily,
                                    fontSize = 14.2.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colorScheme.onSurface
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(accent.copy(alpha = if (isDark) 0.26f else 0.15f))
                                        .padding(horizontal = 7.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = goal.badgeAr,
                                        fontFamily = CairoFontFamily,
                                        fontSize = 9.8.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = accent
                                    )
                                }
                            }
                            Text(
                                text = goal.subtitleAr,
                                fontFamily = CairoFontFamily,
                                fontSize = 11.8.sp,
                                lineHeight = 17.5.sp,
                                color = colorScheme.onSurfaceVariant
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) accent
                                    else colorScheme.onSurface.copy(alpha = if (isDark) 0.14f else 0.10f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "محدد",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Daily Quran Wird Goal Selector with Live Khatmah Projection
        RaqeemGlassSurface(
            shape = RoundedCornerShape(22.dp),
            color = colorScheme.surface.copy(alpha = if (isDark) 0.68f else 0.86f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(15.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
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
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = goldAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "هدفك اليومي من القرآن",
                            fontFamily = CairoFontFamily,
                            fontSize = 13.8.sp,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onSurface
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(colorScheme.primary.copy(alpha = if (isDark) 0.24f else 0.13f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "ختمة في ${toArabicDigits(estimatedKhatmahDays)} يوماً",
                            fontFamily = CairoFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.primary
                        )
                    }
                }

                val goalOptions = listOf(
                    2 to "صفحتان",
                    4 to "٤ صفحات",
                    8 to "٨ صفحات",
                    20 to "جزء كامل"
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    goalOptions.forEach { (pages, label) ->
                        val selected = dailyQuranPageGoal == pages
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (selected) colorScheme.primary
                                    else colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.56f else 0.74f)
                                )
                                .clickable { onSelectDailyQuranGoal(pages) }
                                .testTag("onboarding_quran_goal_$pages"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontFamily = CairoFontFamily,
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) colorScheme.onPrimary else colorScheme.onSurface,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

internal fun androidx.compose.ui.graphics.drawscope.DrawScope.drawOctagramPath(
    center: Offset,
    radius: Float,
    color: Color
) {
    fun drawRotatedSquare(offsetDeg: Double) {
        val path = Path()
        for (i in 0 until 4) {
            val angle = (offsetDeg + i * 90.0) * (PI / 180.0)
            val x = center.x + (radius * cos(angle)).toFloat()
            val y = center.y + (radius * sin(angle)).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        drawPath(path = path, color = color, style = Stroke(width = 1.6f))
    }
    drawRotatedSquare(0.0)
    drawRotatedSquare(45.0)
}
