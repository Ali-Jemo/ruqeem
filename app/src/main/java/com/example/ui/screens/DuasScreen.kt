package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Search
import com.example.ui.components.RaqeemGlassFilterChip as FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import com.example.ui.components.RaqeemGlassIconButton as IconButton
import androidx.compose.material3.MaterialTheme
import com.example.ui.components.RaqeemGlassTextField as OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import com.example.ui.components.RaqeemGlassSurface as Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.seed.DuasCatalog
import com.example.domain.DuaCategory
import com.example.domain.DuaItem
import com.example.domain.UiSurfaceStyle
import com.example.domain.toArabicDigits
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
    onFontSizeChange: (Float) -> Unit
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
                    onToggleFavorite = onToggleFavorite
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
                    onFontSizeChange = onFontSizeChange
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
            onToggleFavorite = onToggleFavorite
        )
    }
}

@Composable
private fun DuasIndexPane(
    favoriteIds: Set<String>,
    activeDuaId: String?,
    initialCategoryFilter: String,
    onBack: (() -> Unit)?,
    onSelectDua: (String) -> Unit,
    onToggleFavorite: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember(initialCategoryFilter) { mutableStateOf(initialCategoryFilter) }

    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.3f
    val wellColor = MaterialTheme.colorScheme.surfaceVariant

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
            // Featured Shrine Carousel when viewing All Duas with no search filter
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
