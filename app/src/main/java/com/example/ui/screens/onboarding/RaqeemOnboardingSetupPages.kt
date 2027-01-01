package com.example.ui.screens.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.seed.RaqeemStaticData
import com.example.domain.CalculationMethod
import com.example.domain.CityLocation
import com.example.domain.FontSizePreset
import com.example.domain.HijriCalendarEngine
import com.example.domain.MuezzinItem
import com.example.domain.PrayerTimeCalculator
import com.example.domain.QuranReciter
import com.example.domain.UiSurfaceStyle
import com.example.domain.UserSettings
import com.example.domain.formatMinutes12hAr
import com.example.service.AudioPlaybackState
import com.example.ui.components.RaqeemGlassIconButton
import com.example.ui.components.RaqeemGlassSurface
import com.example.ui.components.resolveCornerRadius
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.PaletteStyle
import com.example.ui.theme.ThemeMode
import java.util.Calendar

// =========================================================================
// PAGE 4: LIVE CITY, GPS AUTO-LOCATE, 5-PRAYER PREVIEW, MUEZZIN & RECITER
// =========================================================================

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun OnboardingPrayerAndVoicePage(
    settings: UserSettings,
    audioState: AudioPlaybackState,
    isLocatingGps: Boolean,
    isDark: Boolean,
    goldAccent: Color,
    onRequestGps: () -> Unit,
    onSelectCity: (CityLocation) -> Unit,
    onOpenFullCitySearch: () -> Unit,
    onSelectCalculationMethod: (CalculationMethod) -> Unit,
    onSelectMuezzin: (String) -> Unit,
    onPreviewMuezzin: (MuezzinItem) -> Unit,
    onSelectReciter: (QuranReciter) -> Unit,
    onTogglePrimaryAdhans: (Boolean) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val scrollState = rememberScrollState()

    val quickCities = remember {
        val ids = listOf("karbala", "najaf", "baghdad", "basra", "makkah", "madinah", "kuwait", "beirut", "london")
        ids.mapNotNull { id -> RaqeemStaticData.cities.firstOrNull { it.id == id } }
    }

    val liveTimings = remember(
        settings.latitude,
        settings.longitude,
        settings.timeZoneOffsetHours,
        settings.calculationMethod
    ) {
        PrayerTimeCalculator.calculateForDate(
            calendar = Calendar.getInstance(),
            latitude = settings.latitude,
            longitude = settings.longitude,
            timeZoneOffsetHours = settings.timeZoneOffsetHours,
            method = settings.calculationMethod
        )
    }

    val hijriToday = remember(settings.hijriOffsetDays) {
        HijriCalendarEngine.fromGregorian(Calendar.getInstance(), settings.hijriOffsetDays).formattedAr()
    }

    val nextPrayerLabel = remember(liveTimings) {
        val nowMins = Calendar.getInstance().let {
            it.get(Calendar.HOUR_OF_DAY) * 60 + it.get(Calendar.MINUTE)
        }
        when {
            nowMins < liveTimings.fajrMinutes -> "الفجر • ${formatMinutes12hAr(liveTimings.fajrMinutes)}"
            nowMins < liveTimings.dhuhrMinutes -> "الظهر • ${formatMinutes12hAr(liveTimings.dhuhrMinutes)}"
            nowMins < liveTimings.asrMinutes -> "العصر • ${formatMinutes12hAr(liveTimings.asrMinutes)}"
            nowMins < liveTimings.maghribMinutes -> "المغرب • ${formatMinutes12hAr(liveTimings.maghribMinutes)}"
            nowMins < liveTimings.ishaMinutes -> "العشاء • ${formatMinutes12hAr(liveTimings.ishaMinutes)}"
            else -> "الفجر غداً • ${formatMinutes12hAr(liveTimings.fajrMinutes)}"
        }
    }

    val primaryAdhansEnabled = settings.adhanFajr || settings.adhanDhuhr || settings.adhanMaghrib

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = "المواقيت وصوت الأذان والتلاوة",
                fontFamily = AmiriFontFamily,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onBackground
            )
            Text(
                text = "اضبط مدينتك تلقائياً عبر GPS أو من ٧٬٢٠٠+ مدينة، واختر المؤذن والقارئ المفضّل لديك.",
                fontFamily = CairoFontFamily,
                fontSize = 12.8.sp,
                lineHeight = 19.sp,
                color = colorScheme.onSurfaceVariant
            )
        }

        // Live 5-Prayer Astronomical Card with GPS + Offline Search actions
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            settings.paletteStyle.heroDeep,
                            settings.paletteStyle.heroMid,
                            settings.paletteStyle.heroBright
                        )
                    )
                )
                .padding(horizontal = 16.dp, vertical = 15.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationCity,
                            contentDescription = null,
                            tint = ChampagneGold,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = settings.cityNameAr,
                                fontFamily = CairoFontFamily,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "$hijriToday • القادمة: $nextPrayerLabel",
                                fontFamily = CairoFontFamily,
                                fontSize = 11.sp,
                                color = ChampagneGold.copy(alpha = 0.94f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        RaqeemGlassSurface(
                            onClick = onRequestGps,
                            shape = CircleShape,
                            color = ChampagneGold.copy(alpha = 0.22f),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("onboarding_gps_btn")
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isLocatingGps) {
                                    CircularProgressIndicator(
                                        color = ChampagneGold,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(16.dp)
                                    )
                                } else {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.MyLocation,
                                            contentDescription = "تحديد موقعي عبر GPS",
                                            tint = ChampagneGold,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = "موقعي",
                                            fontFamily = CairoFontFamily,
                                            fontSize = 11.2.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = ChampagneGold
                                        )
                                    }
                                }
                            }
                        }

                        RaqeemGlassSurface(
                            onClick = onOpenFullCitySearch,
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.16f),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("onboarding_city_search_btn")
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = "البحث في ٧٢٠٠ مدينة بدون إنترنت",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                // Live 5-Prayer Mini Strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    PrayerPreviewMiniPill("الفجر", formatMinutes12hAr(liveTimings.fajrMinutes), Modifier.weight(1f))
                    PrayerPreviewMiniPill("الظهر", formatMinutes12hAr(liveTimings.dhuhrMinutes), Modifier.weight(1f))
                    PrayerPreviewMiniPill("العصر", formatMinutes12hAr(liveTimings.asrMinutes), Modifier.weight(1f))
                    PrayerPreviewMiniPill("المغرب", formatMinutes12hAr(liveTimings.maghribMinutes), Modifier.weight(1f))
                    PrayerPreviewMiniPill("العشاء", formatMinutes12hAr(liveTimings.ishaMinutes), Modifier.weight(1f))
                }
            }
        }

        // Quick-Select Popular Cities
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            quickCities.forEach { city ->
                val selected = settings.cityId == city.id
                RaqeemGlassSurface(
                    onClick = { onSelectCity(city) },
                    shape = RoundedCornerShape(15.dp),
                    color = if (selected) {
                        colorScheme.primary
                    } else {
                        colorScheme.surface.copy(alpha = if (isDark) 0.64f else 0.84f)
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("onboarding_city_${city.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        if (selected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = colorScheme.onPrimary,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        Text(
                            text = city.nameAr,
                            fontFamily = CairoFontFamily,
                            fontSize = 12.5.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) colorScheme.onPrimary else colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Calculation Method Selector
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "طريقة الحساب الفلكي",
                fontFamily = CairoFontFamily,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onSurface
            )
            val methods = remember {
                listOf(
                    Triple(CalculationMethod.JAFARI, "الجعفري (العتبة)", "١٨° فجر • ٤° مغرب"),
                    Triple(CalculationMethod.JAFARI_LEVA, "لواء قم", "١٦° فجر • ٤° مغرب"),
                    Triple(CalculationMethod.UMM_AL_QURA, "أم القرى", "مكة المكرمة"),
                    Triple(CalculationMethod.MWL, "رابطة العالم", "عالمي قياسي")
                )
            }
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(end = 4.dp)
            ) {
                items(methods, key = { it.first.id }) { (method, shortTitle, sub) ->
                    val selected = settings.calculationMethod == method
                    RaqeemGlassSurface(
                        onClick = { onSelectCalculationMethod(method) },
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) {
                            colorScheme.primary.copy(alpha = if (isDark) 0.28f else 0.16f)
                        } else {
                            colorScheme.surface.copy(alpha = if (isDark) 0.62f else 0.80f)
                        },
                        modifier = Modifier.testTag("onboarding_method_${method.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(1.dp)
                        ) {
                            Text(
                                text = shortTitle,
                                fontFamily = CairoFontFamily,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) colorScheme.primary else colorScheme.onSurface
                            )
                            Text(
                                text = sub,
                                fontFamily = CairoFontFamily,
                                fontSize = 10.5.sp,
                                color = colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Interactive Muezzin Selector with Live Audio Preview
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.GraphicEq,
                    contentDescription = null,
                    tint = goldAccent,
                    modifier = Modifier.size(17.dp)
                )
                Text(
                    text = "صوت المؤذن (اضغط للاستماع والمعاينة)",
                    fontFamily = CairoFontFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onSurface
                )
            }
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(end = 4.dp)
            ) {
                items(RaqeemStaticData.muezzins, key = { it.id }) { muezzin ->
                    val selected = settings.selectedMuezzinId == muezzin.id
                    val previewKey = "onboarding_muezzin_${muezzin.id}"
                    val isPlayingThis = audioState.activeKey == previewKey && audioState.isPlaying
                    RaqeemGlassSurface(
                        onClick = { onSelectMuezzin(muezzin.id) },
                        shape = RoundedCornerShape(18.dp),
                        color = if (selected) {
                            goldAccent.copy(alpha = if (isDark) 0.24f else 0.16f)
                        } else {
                            colorScheme.surface.copy(alpha = if (isDark) 0.64f else 0.82f)
                        },
                        modifier = Modifier
                            .width(214.dp)
                            .testTag("onboarding_muezzin_${muezzin.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = muezzin.nameAr,
                                    fontFamily = CairoFontFamily,
                                    fontSize = 12.2.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = muezzin.originAr,
                                    fontFamily = CairoFontFamily,
                                    fontSize = 10.5.sp,
                                    color = colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            RaqeemGlassIconButton(
                                onClick = {
                                    onSelectMuezzin(muezzin.id)
                                    onPreviewMuezzin(muezzin)
                                },
                                modifier = Modifier.testTag("onboarding_preview_muezzin_${muezzin.id}")
                            ) {
                                Icon(
                                    imageVector = if (isPlayingThis) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                    contentDescription = if (isPlayingThis) "إيقاف معاينة ${muezzin.nameAr}" else "معاينة صوت ${muezzin.nameAr}",
                                    tint = if (isPlayingThis) colorScheme.error else goldAccent,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Quran Reciter Quick Selector
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.RecordVoiceOver,
                    contentDescription = null,
                    tint = colorScheme.primary,
                    modifier = Modifier.size(17.dp)
                )
                Text(
                    text = "قارئ القرآن المفضّل",
                    fontFamily = CairoFontFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onSurface
                )
            }
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(end = 4.dp)
            ) {
                items(QuranReciter.entries, key = { it.id }) { reciter ->
                    val selected = settings.selectedReciter == reciter
                    RaqeemGlassSurface(
                        onClick = { onSelectReciter(reciter) },
                        shape = RoundedCornerShape(15.dp),
                        color = if (selected) {
                            colorScheme.primary
                        } else {
                            colorScheme.surface.copy(alpha = if (isDark) 0.64f else 0.82f)
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("onboarding_reciter_${reciter.id}")
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 11.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = reciter.nameAr,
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

        // Smart Adhan Toggle Card
        RaqeemGlassSurface(
            shape = RoundedCornerShape(20.dp),
            color = colorScheme.surface.copy(alpha = if (isDark) 0.68f else 0.86f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 15.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(goldAccent.copy(alpha = if (isDark) 0.22f else 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        tint = goldAccent,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "تنبيهات الأذان الذكية",
                        fontFamily = CairoFontFamily,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onSurface
                    )
                    Text(
                        text = "تفعيل أذان الفجر والظهر والمغرب تلقائياً",
                        fontFamily = CairoFontFamily,
                        fontSize = 11.3.sp,
                        color = colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = primaryAdhansEnabled,
                    onCheckedChange = onTogglePrimaryAdhans,
                    modifier = Modifier.testTag("onboarding_adhan_switch")
                )
            }
        }
    }
}

@Composable
private fun PrayerPreviewMiniPill(
    label: String,
    time: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.13f))
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            fontFamily = CairoFontFamily,
            fontSize = 10.5.sp,
            color = ChampagneGold,
            maxLines = 1
        )
        Text(
            text = time,
            fontFamily = CairoFontFamily,
            fontSize = 10.8.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// =========================================================================
// PAGE 5: LIVE MINI-HOME PREVIEW + THEME + ALL 12 PALETTES + SURFACE CRAFT
// =========================================================================

@Composable
internal fun OnboardingPersonalizePage(
    settings: UserSettings,
    isDark: Boolean,
    goldAccent: Color,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onSelectPaletteStyle: (PaletteStyle) -> Unit,
    onSelectSurfaceStyle: (UiSurfaceStyle) -> Unit,
    onSelectFontPreset: (FontSizePreset) -> Unit,
    onToggleSmartHomeOrdering: (Boolean) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val scrollState = rememberScrollState()
    val currentPreset = settings.currentFontPreset()
    val cornerPreview = settings.uiSurfaceStyle.resolveCornerRadius(24.dp)

    val curatedSurfaces = remember {
        listOf(
            UiSurfaceStyle.SOFT_NEUMORPH,
            UiSurfaceStyle.FROSTED_GLASS,
            UiSurfaceStyle.ROYAL_ORNATE,
            UiSurfaceStyle.NEON_AURA,
            UiSurfaceStyle.CRISP_FLAT
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = "صمّم طابعك الفاخر",
                fontFamily = AmiriFontFamily,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onBackground
            )
            Text(
                text = "كل لمسة تغيّر مظهر رقيم مباشرةً أمامك — اختر ما يريح عينيك ويلامس ذوقك.",
                fontFamily = CairoFontFamily,
                fontSize = 12.8.sp,
                lineHeight = 19.sp,
                color = colorScheme.onSurfaceVariant
            )
        }

        // LIVE MINIATURE HOME PREVIEW CARD (Morphs live with palette, surface style, font, & city!)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(cornerPreview))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            settings.paletteStyle.heroDeep,
                            settings.paletteStyle.heroMid,
                            settings.paletteStyle.heroBright
                        )
                    )
                )
                .padding(horizontal = 18.dp, vertical = 15.dp)
                .testTag("onboarding_live_home_preview")
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "معاينة فورية • ${settings.paletteStyle.labelAr}",
                        fontFamily = CairoFontFamily,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = ChampagneGold
                    )
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.16f))
                            .padding(horizontal = 9.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "${settings.cityNameAr} • ${settings.uiSurfaceStyle.labelAr}",
                            fontFamily = CairoFontFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            maxLines = 1
                        )
                    }
                }

                AnimatedContent(
                    targetState = settings.quranFontSizeSp.coerceIn(20f, 32f),
                    transitionSpec = { fadeIn(tween(150)) togetherWith fadeOut(tween(100)) },
                    label = "onboarding_live_ayah_preview"
                ) { previewSp ->
                    Text(
                        text = "﴿ إِنَّ مَعَ الْعُسْرِ يُسْرًا ﴾",
                        fontFamily = AmiriFontFamily,
                        fontSize = previewSp.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Theme Mode Selector (Live!)
        RaqeemGlassSurface(
            shape = RoundedCornerShape(20.dp),
            color = colorScheme.surface.copy(alpha = if (isDark) 0.66f else 0.84f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(13.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Palette,
                        contentDescription = null,
                        tint = colorScheme.primary,
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        text = "إضاءة الواجهة",
                        fontFamily = CairoFontFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onSurface
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    ThemeMode.entries.forEach { mode ->
                        val selected = settings.themeMode == mode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (selected) colorScheme.primary
                                    else colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.55f else 0.72f)
                                )
                                .clickable { onSelectThemeMode(mode) }
                                .testTag("onboarding_theme_${mode.name.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = mode.labelAr,
                                fontFamily = CairoFontFamily,
                                fontSize = 11.8.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) colorScheme.onPrimary else colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // All 12 Luxury Palettes Horizontal Medallion Rail
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "لوحات الألوان الفاخرة (١٢ لوحة)",
                fontFamily = CairoFontFamily,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onSurface
            )
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(9.dp),
                contentPadding = PaddingValues(end = 4.dp)
            ) {
                items(PaletteStyle.entries, key = { it.name }) { palette ->
                    val selected = settings.paletteStyle == palette
                    RaqeemGlassSurface(
                        onClick = { onSelectPaletteStyle(palette) },
                        shape = RoundedCornerShape(19.dp),
                        color = if (selected) {
                            palette.swatchPrimary.copy(alpha = if (isDark) 0.28f else 0.16f)
                        } else {
                            colorScheme.surface.copy(alpha = if (isDark) 0.64f else 0.82f)
                        },
                        modifier = Modifier
                            .width(114.dp)
                            .testTag("onboarding_palette_${palette.name.lowercase()}")
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(palette.heroDeep, palette.swatchPrimary, palette.swatchSecondary)
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "محدد",
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Text(
                                text = palette.labelAr,
                                fontFamily = CairoFontFamily,
                                fontSize = 11.5.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                                color = colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // UI Surface Craft Selector
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Layers,
                    contentDescription = null,
                    tint = goldAccent,
                    modifier = Modifier.size(17.dp)
                )
                Text(
                    text = "نمط الأسطح والتصميم",
                    fontFamily = CairoFontFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onSurface
                )
            }
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(end = 4.dp)
            ) {
                items(curatedSurfaces, key = { it.id }) { style ->
                    val selected = settings.uiSurfaceStyle == style
                    RaqeemGlassSurface(
                        onClick = { onSelectSurfaceStyle(style) },
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) {
                            colorScheme.primary
                        } else {
                            colorScheme.surface.copy(alpha = if (isDark) 0.64f else 0.82f)
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("onboarding_surface_${style.id}")
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 11.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = style.labelAr,
                                fontFamily = CairoFontFamily,
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) colorScheme.onPrimary else colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Reading Font Size Presets
        RaqeemGlassSurface(
            shape = RoundedCornerShape(20.dp),
            color = colorScheme.surface.copy(alpha = if (isDark) 0.66f else 0.85f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(13.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TextFields,
                        contentDescription = null,
                        tint = goldAccent,
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        text = "حجم الخط وراحة القراءة",
                        fontFamily = CairoFontFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onSurface
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val presets = listOf(
                        FontSizePreset.DEFAULT to "متوازن",
                        FontSizePreset.LARGE to "كبير ومريح",
                        FontSizePreset.EXTRA_LARGE to "لكبار السن"
                    )
                    presets.forEach { (preset, label) ->
                        val selected = currentPreset == preset
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (selected) colorScheme.primary
                                    else colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.55f else 0.72f)
                                )
                                .clickable { onSelectFontPreset(preset) }
                                .testTag("onboarding_font_${preset.name.lowercase()}"),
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

        // Smart Auto-Ordering Toggle
        RaqeemGlassSurface(
            shape = RoundedCornerShape(20.dp),
            color = colorScheme.surface.copy(alpha = if (isDark) 0.66f else 0.84f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 15.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(colorScheme.primary.copy(alpha = if (isDark) 0.22f else 0.13f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "الترتيب الذكي للرئيسية",
                        fontFamily = CairoFontFamily,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onSurface
                    )
                    Text(
                        text = "يُبرز أقسامك اليومية الأكثر استخداماً تلقائياً",
                        fontFamily = CairoFontFamily,
                        fontSize = 11.3.sp,
                        color = colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = settings.smartHomeOrderingEnabled,
                    onCheckedChange = onToggleSmartHomeOrdering,
                    modifier = Modifier.testTag("onboarding_smart_home_switch")
                )
            }
        }
    }
}
