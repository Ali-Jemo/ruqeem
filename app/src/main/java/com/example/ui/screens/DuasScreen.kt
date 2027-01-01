package com.example.ui.screens

import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.automirrored.filled.PlaylistPlay
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import com.example.ui.components.RaqeemGlassButton as Button
import com.example.ui.components.RaqeemGlassFilterChip as FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import com.example.ui.components.RaqeemGlassIconButton as IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import com.example.ui.components.RaqeemGlassTextField as OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import com.example.ui.components.RaqeemGlassSurface as Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.seed.DuasCatalog
import com.example.data.seed.RaqeemAudioCatalog
import com.example.domain.AudioTrackItem
import com.example.domain.DailyAmalEngine
import com.example.domain.DailyAmalPlan
import com.example.domain.DuaCategory
import com.example.domain.DuaItem
import com.example.domain.MochyPlaylist
import com.example.domain.UiSurfaceStyle
import com.example.domain.toArabicDigits
import com.example.service.AudioPlaybackState
import com.example.ui.components.AdaptiveMetrics
import com.example.ui.components.IslamicSectionHeader
import com.example.ui.components.RaqeemAsyncImage
import com.example.ui.components.SoftNeumorphCard
import com.example.ui.components.pressBounce
import com.example.ui.components.softNeumorphInset
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.GoldLight
import com.example.ui.theme.LocalUiSurfaceStyle

@Composable
fun DuasScreen(
    metrics: AdaptiveMetrics,
    favoriteIds: Set<String>,
    duaFontSizeSp: Float,
    initialCategoryFilter: String = "all",
    onBack: (() -> Unit)? = null,
    onOpenDua: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onFontSizeChange: (Float) -> Unit,
    audioState: AudioPlaybackState? = null,
    customPlaylists: List<MochyPlaylist> = emptyList(),
    onPlayAudioQueue: ((AudioTrackItem, List<AudioTrackItem>) -> Unit)? = null,
    onTogglePauseAudio: (() -> Unit)? = null,
    onOpenAudioStudio: ((Int) -> Unit)? = null,
    onAddTrackToPlaylist: ((String, AudioTrackItem) -> Unit)? = null,
    onCreatePlaylistWithTracks: ((String, String, List<AudioTrackItem>) -> Unit)? = null
) {
    if (onBack != null) {
        BackHandler(onBack = onBack)
    }

    val initialList = remember(initialCategoryFilter) {
        DuasCatalog.allDuas.filter { initialCategoryFilter == "all" || it.category.id == initialCategoryFilter }
    }
    var selectedTabletDuaId by remember(initialCategoryFilter) {
        mutableStateOf(initialList.firstOrNull()?.id ?: DuasCatalog.allDuas.first().id)
    }

    if (metrics.useTwoPane) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Transparent)
        ) {
            Box(
                modifier = Modifier
                    .width(metrics.twoPaneMasterWidth)
                    .fillMaxHeight()
            ) {
                DuasIndexPane(
                    favoriteIds = favoriteIds,
                    activeDuaId = selectedTabletDuaId,
                    initialCategoryFilter = initialCategoryFilter,
                    onBack = onBack,
                    onSelectDua = { selectedTabletDuaId = it },
                    onToggleFavorite = onToggleFavorite,
                    customPlaylists = customPlaylists,
                    onPlayAudioQueue = onPlayAudioQueue,
                    onOpenAudioStudio = onOpenAudioStudio,
                    onCreatePlaylistWithTracks = onCreatePlaylistWithTracks
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                DuaReaderPane(
                    duaId = selectedTabletDuaId,
                    fontSizeSp = duaFontSizeSp,
                    isFavorite = favoriteIds.contains(selectedTabletDuaId),
                    showBackButton = false,
                    onBack = {},
                    onToggleFavorite = { onToggleFavorite(selectedTabletDuaId) },
                    onFontSizeChange = onFontSizeChange,
                    audioState = audioState,
                    onPlayDuaAudio = onPlayAudioQueue?.let { play ->
                        { track -> play(track, RaqeemAudioCatalog.duaZiyaratTracks) }
                    },
                    onTogglePauseDuaAudio = onTogglePauseAudio,
                    onOpenAudioStudio = onOpenAudioStudio?.let { open -> { open(0) } },
                    customPlaylists = customPlaylists,
                    onAddTrackToPlaylist = onAddTrackToPlaylist,
                    onCreatePlaylistWithTracks = onCreatePlaylistWithTracks
                )
            }
        }
    } else {
        DuasIndexPane(
            favoriteIds = favoriteIds,
            activeDuaId = null,
            initialCategoryFilter = initialCategoryFilter,
            onBack = onBack,
            onSelectDua = onOpenDua,
            onToggleFavorite = onToggleFavorite,
            customPlaylists = customPlaylists,
            onPlayAudioQueue = onPlayAudioQueue,
            onOpenAudioStudio = onOpenAudioStudio,
            onCreatePlaylistWithTracks = onCreatePlaylistWithTracks
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DuasIndexPane(
    favoriteIds: Set<String>,
    activeDuaId: String?,
    initialCategoryFilter: String,
    onBack: (() -> Unit)?,
    onSelectDua: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    customPlaylists: List<MochyPlaylist> = emptyList(),
    onPlayAudioQueue: ((AudioTrackItem, List<AudioTrackItem>) -> Unit)? = null,
    onOpenAudioStudio: ((Int) -> Unit)? = null,
    onCreatePlaylistWithTracks: ((String, String, List<AudioTrackItem>) -> Unit)? = null
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember(initialCategoryFilter) { mutableStateOf(initialCategoryFilter) }
    var showCreatePlaylistSheet by remember { mutableStateOf(false) }

    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.3f
    val wellColor = MaterialTheme.colorScheme.surfaceVariant

    val dailyAmalPlan = remember { DailyAmalEngine.buildPlan() }
    val todayDateKey = remember { DailyAmalEngine.dateKey() }
    val amalPrefs = remember(context) {
        context.getSharedPreferences("raqeem_daily_amal_done", Context.MODE_PRIVATE)
    }
    var completedAmalIds by remember(todayDateKey) {
        mutableStateOf(
            amalPrefs.getStringSet("done_$todayDateKey", emptySet())?.toSet() ?: emptySet()
        )
    }

    val ziyaratShowcase = remember {
        DuasCatalog.allDuas.filter { it.category == DuaCategory.ZIYARAT && it.backgroundRes != null }
    }

    val filteredDuas = remember(searchQuery, selectedFilter, favoriteIds) {
        val catId = if (selectedFilter == "favorites") "all" else selectedFilter
        DuasCatalog.searchDuas(
            query = searchQuery,
            categoryId = catId,
            onlyFavorites = selectedFilter == "favorites",
            favoriteIds = favoriteIds
        )
    }

    val headerTitle = remember(selectedFilter) {
        when (selectedFilter) {
            "ziyarat" -> "الزيارات الشريفة"
            "munajat" -> "المناجيات الخاشعة"
            "sahifa" -> "الصحيفة السجادية الكاملة"
            "taqibat" -> "تعقيبات الصلوات"
            "months" -> "أعمال الشهور والليالي"
            "prayers" -> "الصلوات المستحبة"
            "needs" -> "الحوائج والأحراز"
            "daily" -> "أدعية الأيام السبعة"
            "famous" -> "الأدعية المشهورة"
            "favorites" -> "الأدعية المفضلة"
            else -> "موسوعة الأدعية والزيارات"
        }
    }

    val headerSubtitle = remember(selectedFilter) {
        when (selectedFilter) {
            "ziyarat" -> "العتبات المقدسة وزيارات أهل البيت عليهم السلام"
            "munajat" -> "المناجاة الشعبانية والخمس عشرة مناجاة وغيرها"
            "sahifa" -> "أدعية الإمام زين العابدين (ع) الكاملة — ٥٤ دعاءً"
            "prayers" -> "صلاة الليل وجعفر الطيار والغفيلة والحاجة"
            "needs" -> "الأحراز المأثورة وأدعية الرزق والشفاء والفرج"
            "months" -> "أعمال الشهور الهجرية وليالي القدر والجمعة"
            else -> null
        }
    }

    val countUnit = when (selectedFilter) {
        "ziyarat" -> "زيارة"
        "munajat" -> "مناجاة"
        "prayers" -> "صلاة"
        "months" -> "عمل"
        else -> "دعاء"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 720.dp)
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (onBack != null) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("duas_back_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                        }
                    }
                    Column {
                        Text(
                            text = headerTitle,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontFamily = AmiriFontFamily,
                                fontSize = 26.sp
                            ),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (headerSubtitle != null) {
                            Text(
                                text = headerSubtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                Spacer(Modifier.width(8.dp))
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
                ) {
                    Text(
                        text = "${toArabicDigits(filteredDuas.size)} $countUnit",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("ابحث بدون تشكيل: كميل، الجوشن، عاشوراء، مكارم...") },
                leadingIcon = {
                    Icon(Icons.Filled.Search, contentDescription = "بحث", tint = MaterialTheme.colorScheme.primary)
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = "مسح")
                        }
                    }
                },
                singleLine = true,
                shape = CircleShape,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                    unfocusedBorderColor = Color.Transparent
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .softNeumorphInset(
                        cornerRadius = 28.dp,
                        wellColor = wellColor,
                        isDark = isDark,
                        style = LocalUiSurfaceStyle.current,
                                primaryAccent = MaterialTheme.colorScheme.primary,
                                secondaryAccent = MaterialTheme.colorScheme.secondary
                    )
                    .testTag("duas_search_input")
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    DuaFilterPill(
                        label = "الكل",
                        selected = selectedFilter == "all",
                        onClick = { selectedFilter = "all" }
                    )
                }
                item {
                    DuaFilterPill(
                        label = "المفضلة",
                        selected = selectedFilter == "favorites",
                        leadingIcon = Icons.Filled.Favorite,
                        onClick = { selectedFilter = "favorites" }
                    )
                }
                items(DuaCategory.entries) { cat ->
                    DuaFilterPill(
                        label = cat.titleAr,
                        selected = selectedFilter == cat.id,
                        leadingIcon = if (cat == DuaCategory.ZIYARAT) Icons.Filled.Mosque else null,
                        onClick = { selectedFilter = cat.id }
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .testTag("duas_list"),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 4.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Smart Daily & Nightly A'mal companion card + Custom Spiritual Playlists Strip
            if (selectedFilter == "all" && searchQuery.isBlank()) {
                if (dailyAmalPlan.items.isNotEmpty()) {
                    item(key = "daily_amal_companion_card") {
                        DailyAmalCompanionCard(
                            plan = dailyAmalPlan,
                            completedIds = completedAmalIds,
                            onOpenDua = onSelectDua,
                            onToggleCompleted = { itemId ->
                                val updated = if (itemId in completedAmalIds) {
                                    completedAmalIds - itemId
                                } else {
                                    completedAmalIds + itemId
                                }
                                completedAmalIds = updated
                                amalPrefs.edit().putStringSet("done_$todayDateKey", updated).apply()
                            },
                            onPlayDailyPlanAudio = onPlayAudioQueue?.let { play ->
                                {
                                    val queue = RaqeemAudioCatalog.resolveAudioQueueForDailyPlan(dailyAmalPlan)
                                    if (queue.isNotEmpty()) {
                                        play(queue.first(), queue)
                                    }
                                }
                            },
                            onSaveDailyPlanAsPlaylist = onCreatePlaylistWithTracks?.let { create ->
                                {
                                    val queue = RaqeemAudioCatalog.resolveAudioQueueForDailyPlan(dailyAmalPlan)
                                    if (queue.isNotEmpty()) {
                                        create(
                                            dailyAmalPlan.periodTitleAr,
                                            dailyAmalPlan.dayTitleAr,
                                            queue
                                        )
                                        Toast.makeText(
                                            context,
                                            "تم حفظ «${dailyAmalPlan.periodTitleAr}» في قوائمك الصوتية ✓",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            }
                        )
                    }
                }

                if (onPlayAudioQueue != null) {
                    item(key = "duas_custom_audio_playlists_strip") {
                        DuasAudioPlaylistsStrip(
                            customPlaylists = customPlaylists,
                            onPlayQueue = onPlayAudioQueue,
                            onOpenStudioLibrary = { onOpenAudioStudio?.invoke(2) },
                            onSaveTemplateAsPlaylist = onCreatePlaylistWithTracks?.let { create ->
                                { tpl ->
                                    create(tpl.titleAr, tpl.subtitleAr, tpl.tracks)
                                    Toast.makeText(
                                        context,
                                        "أُضيفت «${tpl.titleAr}» إلى قوائمك المخصصة ✓",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            },
                            onOpenCreatePlaylistBuilder = if (onCreatePlaylistWithTracks != null) {
                                { showCreatePlaylistSheet = true }
                            } else null
                        )
                    }
                }
            }

            if (selectedFilter == "all" && searchQuery.isBlank() && ziyaratShowcase.isNotEmpty()) {
                item(key = "ziyarat_spotlight_carousel") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        IslamicSectionHeader(
                            title = "الزيارات الشريفة",
                            actionLabel = "عرض الكل",
                            onActionClick = { selectedFilter = "ziyarat" }
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(ziyaratShowcase, key = { "carousel_${it.id}" }) { ziyarah ->
                                ZiyaratShrinePhotoCard(
                                    dua = ziyarah,
                                    isFavorite = favoriteIds.contains(ziyarah.id),
                                    isSelected = activeDuaId == ziyarah.id,
                                    cardHeight = 166.dp,
                                    onSelect = { onSelectDua(ziyarah.id) },
                                    onToggleFavorite = { onToggleFavorite(ziyarah.id) },
                                    modifier = Modifier.width(284.dp)
                                )
                            }
                        }
                    }
                }
                item(key = "all_duas_header") {
                    IslamicSectionHeader(title = "موسوعة الأدعية والتعقيبات")
                }
            }

            items(
                items = filteredDuas,
                key = { it.id },
                contentType = { if (it.backgroundRes != null) "ziyarat_photo_card" else "dua_card" }
            ) { dua ->
                val isFav = favoriteIds.contains(dua.id)
                val isSelected = activeDuaId == dua.id
                if (dua.backgroundRes != null) {
                    ZiyaratShrinePhotoCard(
                        dua = dua,
                        isFavorite = isFav,
                        isSelected = isSelected,
                        cardHeight = if (selectedFilter == "ziyarat") 198.dp else 170.dp,
                        onSelect = { onSelectDua(dua.id) },
                        onToggleFavorite = { onToggleFavorite(dua.id) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dua_card_${dua.id}")
                    )
                } else {
                    SoftNeumorphCard(
                        onClick = { onSelectDua(dua.id) },
                        cornerRadius = 20.dp,
                        surfaceColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f) else MaterialTheme.colorScheme.surface,
                        accentRim = if (isSelected) MaterialTheme.colorScheme.primary else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dua_card_${dua.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.11f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AutoStories,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = dua.titleAr,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = AmiriFontFamily,
                                            fontSize = 19.sp
                                        ),
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = dua.subtitleAr,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${dua.category.titleAr} • ${dua.sourceAr}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                val curatedAudio = remember(dua.id) { RaqeemAudioCatalog.duaTrackForDuaId(dua.id) }
                                if (curatedAudio != null && onPlayAudioQueue != null) {
                                    IconButton(
                                        onClick = {
                                            onPlayAudioQueue(curatedAudio, RaqeemAudioCatalog.duaZiyaratTracks)
                                        },
                                        modifier = Modifier.testTag("play_dua_${dua.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Headphones,
                                            contentDescription = "الاستماع لـ ${dua.titleAr} في الاستوديو الصوتي",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { onToggleFavorite(dua.id) },
                                    modifier = Modifier.testTag("fav_dua_${dua.id}")
                                ) {
                                    Icon(
                                        imageVector = if (isFav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                        contentDescription = if (isFav) "إزالة من المفضلة" else "إضافة للمفضلة",
                                        tint = if (isFav) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreatePlaylistSheet && onCreatePlaylistWithTracks != null) {
        var playlistTitle by remember { mutableStateOf("") }
        var selectedDuaIds by remember { mutableStateOf(setOf("dua_kumayl", "ziyarat_ashura", "dua_sabah")) }
        val selectableDuas = remember {
            val curatedIds = RaqeemAudioCatalog.duaZiyaratTracks.mapNotNull { it.duaId }.toSet()
            val curatedFirst = DuasCatalog.allDuas.filter { it.id in curatedIds }
            val others = DuasCatalog.allDuas.filter { it.id !in curatedIds }
            curatedFirst + others
        }

        ModalBottomSheet(
            onDismissRequest = { showCreatePlaylistSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
                    .testTag("duas_create_playlist_sheet"),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "إنشاء قائمة أدعية وزيارات مخصصة",
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = AmiriFontFamily),
                    fontWeight = FontWeight.Bold
                )
                OutlinedTextField(
                    value = playlistTitle,
                    onValueChange = { playlistTitle = it },
                    placeholder = { Text("مثال: برنامجي اليومي، زياراتي، ليلة الجمعة...") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("duas_builder_name_input")
                )
                Text(
                    text = "اختر الأدعية والزيارات (${toArabicDigits(selectedDuaIds.size)} محدد):",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 280.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(selectableDuas, key = { "pick_${it.id}" }) { dua ->
                        val picked = dua.id in selectedDuaIds
                        Surface(
                            onClick = {
                                selectedDuaIds = if (picked) selectedDuaIds - dua.id else selectedDuaIds + dua.id
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = if (picked) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = if (picked) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                                    contentDescription = null,
                                    tint = if (picked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = dua.titleAr,
                                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = AmiriFontFamily),
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = dua.category.titleAr,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
                Button(
                    onClick = {
                        val tracks = selectedDuaIds.mapNotNull { id ->
                            DuasCatalog.duaById(id)?.let(RaqeemAudioCatalog::resolveAudioTrackForDua)
                        }
                        if (tracks.isNotEmpty()) {
                            val name = playlistTitle.trim().ifBlank { "قائمتي الروحانية" }
                            onCreatePlaylistWithTracks(name, "قائمة أدعية وزيارات مخصصة", tracks)
                            Toast.makeText(
                                context,
                                "تم إنشاء قائمة «$name» (${toArabicDigits(tracks.size)} مقطع) ✓",
                                Toast.LENGTH_SHORT
                            ).show()
                            showCreatePlaylistSheet = false
                        }
                    },
                    enabled = selectedDuaIds.isNotEmpty(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("duas_builder_save_btn")
                ) {
                    Text("حفظ القائمة في الاستوديو الصوتي")
                }
                Spacer(Modifier.height(6.dp))
            }
        }
    }
}

/**
 * Full-bleed photographic shrine card for Ziyarat with emerald-obsidian atmospheric scrim,
 * golden rim accent, location pill, and glassmorphic favorite action.
 */
@Composable
private fun ZiyaratShrinePhotoCard(
    dua: DuaItem,
    isFavorite: Boolean,
    isSelected: Boolean,
    cardHeight: Dp,
    onSelect: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgRes = dua.backgroundRes ?: return
    val interactionSource = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(24.dp)

    Surface(
        onClick = onSelect,
        interactionSource = interactionSource,
        shape = shape,
        color = Color(0xFF071B16),
        shadowElevation = if (isSelected) 8.dp else 4.dp,
        modifier = modifier
            .height(cardHeight)
            .pressBounce(interactionSource, pressedScale = 0.978f)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            RaqeemAsyncImage(
                resId = bgRes,
                contentDescription = dua.titleAr,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Multi-stop emerald-obsidian atmospheric scrim for crisp contrast
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to Color(0x66041712),
                                0.42f to Color(0x45041712),
                                0.72f to Color(0xBF041914),
                                1.0f to Color(0xF203120E)
                            )
                        )
                    )
            )

            // Top row: Shrine location badge + Favorite button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0xB806241C))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Place,
                            contentDescription = null,
                            tint = Color(0xFFE6CC87),
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = dua.shrineLocationAr ?: dua.category.titleAr,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0x99041A14))
                        .testTag("fav_dua_${dua.id}")
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = if (isFavorite) "إزالة من المفضلة" else "إضافة للمفضلة",
                        tint = if (isFavorite) Color(0xFFE6CC87) else Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Bottom typography & "قراءة الزيارة" CTA pill
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = dua.titleAr,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = AmiriFontFamily,
                        fontSize = 23.sp
                    ),
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = dua.subtitleAr,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.88f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = dua.sourceAr,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFE6CC87).copy(alpha = 0.94f),
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0xFFE6CC87).copy(alpha = 0.22f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "قراءة الزيارة",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = null,
                                tint = Color(0xFFE6CC87),
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyAmalCompanionCard(
    plan: DailyAmalPlan,
    completedIds: Set<String>,
    onOpenDua: (String) -> Unit,
    onToggleCompleted: (String) -> Unit,
    onPlayDailyPlanAudio: (() -> Unit)? = null,
    onSaveDailyPlanAsPlaylist: (() -> Unit)? = null
) {
    val doneCount = plan.items.count { it.id in completedIds }
    SoftNeumorphCard(
        cornerRadius = 24.dp,
        surfaceColor = MaterialTheme.colorScheme.surface,
        accentRim = MaterialTheme.colorScheme.primary,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("daily_amal_companion_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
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
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = plan.periodTitleAr,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = AmiriFontFamily,
                                fontSize = 19.sp
                            ),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = plan.dayTitleAr,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = if (doneCount == plan.items.size && plan.items.isNotEmpty()) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.78f)
                    }
                ) {
                    Text(
                        text = "${toArabicDigits(doneCount)} / ${toArabicDigits(plan.items.size)}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (doneCount == plan.items.size && plan.items.isNotEmpty()) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        },
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            plan.items.forEach { item ->
                val isDone = item.id in completedIds
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isDone) {
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { onToggleCompleted(item.id) },
                            modifier = Modifier.testTag("daily_amal_check_${item.duaId}")
                        ) {
                            Icon(
                                imageVector = if (isDone) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                                contentDescription = if (isDone) "تم إتمام العمل" else "تحديد العمل كمكتمل",
                                tint = if (isDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onOpenDua(item.duaId) }
                                .padding(horizontal = 6.dp, vertical = 6.dp)
                                .testTag("daily_amal_open_${item.duaId}"),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = item.badgeAr,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                                Text(
                                    text = item.titleAr,
                                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = AmiriFontFamily),
                                    fontWeight = FontWeight.Bold,
                                    textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None,
                                    color = if (isDone) {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = item.subtitleAr,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .size(20.dp)
                        )
                    }
                }
            }

            if (onPlayDailyPlanAudio != null || onSaveDailyPlanAsPlaylist != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (onPlayDailyPlanAudio != null) {
                        Surface(
                            onClick = onPlayDailyPlanAudio,
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("daily_amal_play_audio_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Headphones,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "استماع لأعمال اليوم",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    if (onSaveDailyPlanAsPlaylist != null) {
                        Surface(
                            onClick = onSaveDailyPlanAsPlaylist,
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.78f),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("daily_amal_save_playlist_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.PlaylistAdd,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "حفظ كقائمة",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DuasAudioPlaylistsStrip(
    customPlaylists: List<MochyPlaylist>,
    onPlayQueue: (AudioTrackItem, List<AudioTrackItem>) -> Unit,
    onOpenStudioLibrary: () -> Unit,
    onSaveTemplateAsPlaylist: ((com.example.data.seed.CuratedMixCollection) -> Unit)? = null,
    onOpenCreatePlaylistBuilder: (() -> Unit)? = null
) {
    val templates = remember { RaqeemAudioCatalog.starterPlaylistTemplates }
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.testTag("duas_playlists_strip")
    ) {
        IslamicSectionHeader(
            title = "قوائم التشغيل الصوتية المخصصة",
            actionLabel = "الاستوديو",
            onActionClick = onOpenStudioLibrary
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            if (onOpenCreatePlaylistBuilder != null) {
                item(key = "create_custom_dua_playlist") {
                    Surface(
                        onClick = onOpenCreatePlaylistBuilder,
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                        modifier = Modifier
                            .width(152.dp)
                            .height(118.dp)
                            .testTag("duas_create_custom_playlist_card")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = "إنشاء قائمة تشغيل مخصصة",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "قائمة مخصصة +",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                maxLines = 1
                            )
                            Text(
                                text = "اختر أدعيتك وزياراتك",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            items(customPlaylists, key = { "custom_pl_${it.id}" }) { pl ->
                val resolved = remember(pl) {
                    if (pl.tracks.isNotEmpty()) pl.tracks
                    else pl.trackIds.mapNotNull(RaqeemAudioCatalog::resolveTrackById)
                }
                Surface(
                    onClick = {
                        if (resolved.isNotEmpty()) {
                            onPlayQueue(resolved.first(), resolved)
                        } else {
                            onOpenStudioLibrary()
                        }
                    },
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .width(214.dp)
                        .height(118.dp)
                        .testTag("duas_custom_playlist_${pl.id}")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = "قائمتك • ${toArabicDigits(resolved.size)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.PlaylistPlay,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = pl.nameAr,
                                style = MaterialTheme.typography.titleSmall.copy(fontFamily = AmiriFontFamily),
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = pl.descriptionAr.ifBlank { "اضغط للتشغيل في الاستوديو الصوتي" },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            items(templates, key = { "tpl_${it.id}" }) { tpl ->
                Surface(
                    onClick = {
                        if (tpl.tracks.isNotEmpty()) {
                            onPlayQueue(tpl.tracks.first(), tpl.tracks)
                        }
                    },
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.52f),
                    modifier = Modifier
                        .width(226.dp)
                        .height(118.dp)
                        .testTag("duas_template_playlist_${tpl.id}")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 12.dp, end = 6.dp, top = 8.dp, bottom = 10.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = "باقة جاهزة • ${toArabicDigits(tpl.tracks.size)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            if (onSaveTemplateAsPlaylist != null) {
                                IconButton(
                                    onClick = { onSaveTemplateAsPlaylist(tpl) },
                                    modifier = Modifier.testTag("save_template_${tpl.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.PlaylistAdd,
                                        contentDescription = "حفظ ${tpl.titleAr} في قوائمك المخصصة",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(end = 6.dp).size(20.dp)
                                )
                            }
                        }
                        Column(
                            modifier = Modifier.padding(end = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = tpl.titleAr,
                                style = MaterialTheme.typography.titleSmall.copy(fontFamily = AmiriFontFamily),
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = tpl.subtitleAr,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DuaFilterPill(
    label: String,
    selected: Boolean,
    leadingIcon: ImageVector? = null,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        shape = CircleShape,
        label = {
            Text(
                text = label,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
        },
        leadingIcon = if (leadingIcon != null) {
            { Icon(leadingIcon, contentDescription = null, modifier = Modifier.size(16.dp)) }
        } else null,
        colors = FilterChipDefaults.filterChipColors(
            containerColor = MaterialTheme.colorScheme.surface,
            labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
            selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
        ),
    )
}
