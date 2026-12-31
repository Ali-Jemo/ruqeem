package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Sort
import com.example.ui.components.RaqeemGlassFilterChip as FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import com.example.ui.components.RaqeemGlassIconButton as IconButton
import androidx.compose.material3.MaterialTheme
import com.example.ui.components.RaqeemGlassSurface as Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.QuranBookmarkEntity
import com.example.data.seed.AdhkarAndSeasonsCatalog
import com.example.data.seed.DuasCatalog
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.example.domain.AudioTrackItem
import com.example.domain.DuaCategory
import com.example.domain.toArabicDigits
import com.example.ui.components.SoftNeumorphCard
import com.example.ui.components.softNeumorphCircle
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalUiSurfaceStyle

private enum class FavoriteFilter(val labelAr: String) {
    ALL("الكل"),
    AUDIO("الصوتيات"),
    QURAN("القرآن الكريم"),
    DUAS("الأدعية"),
    ZIYARAT("الزيارات"),
    ADHKAR("الأذكار")
}

private sealed interface UnifiedFavoriteRow {
    val key: String
    val sortTitle: String

    data class AudioRow(val track: AudioTrackItem) : UnifiedFavoriteRow {
        override val key = "a_${track.id}"
        override val sortTitle = track.titleAr
    }

    data class QuranRow(val bookmark: QuranBookmarkEntity) : UnifiedFavoriteRow {
        override val key = "q_${bookmark.id}"
        override val sortTitle = bookmark.surahNameAr
    }

    data class DuaRow(val duaId: String, val titleAr: String, val subtitleAr: String, val isZiyarah: Boolean) : UnifiedFavoriteRow {
        override val key = "d_$duaId"
        override val sortTitle = titleAr
    }

    data class DhikrRow(val dhikrId: String, val titleAr: String, val textPreview: String) : UnifiedFavoriteRow {
        override val key = "z_$dhikrId"
        override val sortTitle = titleAr
    }
}

@Composable
fun FavoritesScreen(
    bookmarks: List<QuranBookmarkEntity>,
    favoriteDuaIds: Set<String>,
    favoriteDhikrIds: Set<String>,
    onOpenSurah: (Int) -> Unit,
    onDeleteBookmark: (Int) -> Unit,
    onOpenDua: (String) -> Unit,
    onRemoveFavoriteDua: (String) -> Unit,
    onOpenAdhkar: () -> Unit,
    onRemoveFavoriteDhikr: (String) -> Unit,
    favoriteAudioTracks: List<AudioTrackItem> = emptyList(),
    onPlayFavoriteAudio: (AudioTrackItem) -> Unit = {},
    onRemoveFavoriteAudio: (String) -> Unit = {}
) {
    var selectedFilter by remember { mutableStateOf(FavoriteFilter.ALL) }
    var sortAlphabetical by remember { mutableStateOf(false) }
    val favMetrics = com.example.ui.components.LocalAdaptiveMetrics.current

    val filterCounts = remember(bookmarks, favoriteDuaIds, favoriteDhikrIds, favoriteAudioTracks) {
        val matchedDuas = DuasCatalog.allDuas.filter { favoriteDuaIds.contains(it.id) }
        val ziyaratCount = matchedDuas.count { it.category == DuaCategory.ZIYARAT }
        val duaCount = matchedDuas.size - ziyaratCount
        val adhkarCount = AdhkarAndSeasonsCatalog.allAdhkar.count { favoriteDhikrIds.contains(it.id) }
        val audioCount = favoriteAudioTracks.size
        val quranCount = bookmarks.size
        val total = audioCount + quranCount + duaCount + ziyaratCount + adhkarCount
        mapOf(
            FavoriteFilter.ALL to total,
            FavoriteFilter.AUDIO to audioCount,
            FavoriteFilter.QURAN to quranCount,
            FavoriteFilter.DUAS to duaCount,
            FavoriteFilter.ZIYARAT to ziyaratCount,
            FavoriteFilter.ADHKAR to adhkarCount
        )
    }
    val totalSaved = filterCounts[FavoriteFilter.ALL] ?: 0

    val itemsList = remember(bookmarks, favoriteDuaIds, favoriteDhikrIds, favoriteAudioTracks, selectedFilter, sortAlphabetical) {
        val raw = mutableListOf<UnifiedFavoriteRow>()

        if (selectedFilter == FavoriteFilter.ALL || selectedFilter == FavoriteFilter.AUDIO) {
            favoriteAudioTracks.forEach { raw.add(UnifiedFavoriteRow.AudioRow(it)) }
        }
        if (selectedFilter == FavoriteFilter.ALL || selectedFilter == FavoriteFilter.QURAN) {
            bookmarks.forEach { raw.add(UnifiedFavoriteRow.QuranRow(it)) }
        }
        if (selectedFilter == FavoriteFilter.ALL || selectedFilter == FavoriteFilter.DUAS || selectedFilter == FavoriteFilter.ZIYARAT) {
            DuasCatalog.allDuas
                .filter { favoriteDuaIds.contains(it.id) }
                .filter {
                    when (selectedFilter) {
                        FavoriteFilter.ZIYARAT -> it.category == DuaCategory.ZIYARAT
                        FavoriteFilter.DUAS -> it.category != DuaCategory.ZIYARAT
                        else -> true
                    }
                }
                .forEach {
                    raw.add(
                        UnifiedFavoriteRow.DuaRow(
                            duaId = it.id,
                            titleAr = it.titleAr,
                            subtitleAr = it.subtitleAr,
                            isZiyarah = it.category == DuaCategory.ZIYARAT
                        )
                    )
                }
        }
        if (selectedFilter == FavoriteFilter.ALL || selectedFilter == FavoriteFilter.ADHKAR) {
            AdhkarAndSeasonsCatalog.allAdhkar
                .filter { favoriteDhikrIds.contains(it.id) }
                .forEach {
                    raw.add(
                        UnifiedFavoriteRow.DhikrRow(
                            dhikrId = it.id,
                            titleAr = it.titleAr,
                            textPreview = it.textAr
                        )
                    )
                }
        }

        if (sortAlphabetical) raw.sortedBy { it.sortTitle } else raw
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
                .widthIn(max = favMetrics.contentMaxWidth)
                .padding(horizontal = favMetrics.horizontalPadding, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "المفضلة",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = AmiriFontFamily,
                            fontSize = 30.sp
                        ),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "وصول سريع للآيات والأدعية والصوتيات المحفوظة",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.58f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Bookmark,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "${toArabicDigits(totalSaved)} محفوظ",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(FavoriteFilter.entries) { filter ->
                    val selected = selectedFilter == filter
                    val count = filterCounts[filter] ?: 0
                    val labelText = if (count > 0) "${filter.labelAr} (${toArabicDigits(count)})" else filter.labelAr
                    FilterChip(
                        selected = selected,
                        onClick = { selectedFilter = filter },
                        shape = CircleShape,
                        label = {
                            Text(
                                text = labelText,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.testTag("fav_filter_${filter.name}")
                    )
                }
            }
        }

        // Sort bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = favMetrics.contentMaxWidth)
                .padding(horizontal = favMetrics.horizontalPadding, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Sort,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "فرز حسب",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                onClick = { sortAlphabetical = !sortAlphabetical },
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.testTag("fav_sort_toggle")
            ) {
                Text(
                    text = if (sortAlphabetical) "الأبجدي ▾" else "الأحدث حفظاً ▾",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }

        if (itemsList.isEmpty()) {
            val isDark = MaterialTheme.colorScheme.background.luminance() < 0.3f
            val surfaceStyle = LocalUiSurfaceStyle.current
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.widthIn(max = 320.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .softNeumorphCircle(
                                fillColor = MaterialTheme.colorScheme.surface,
                                isDark = isDark,
                                accentRim = MaterialTheme.colorScheme.primary,
                                style = surfaceStyle,
                                primaryAccent = MaterialTheme.colorScheme.primary,
                                secondaryAccent = MaterialTheme.colorScheme.secondary
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Bookmark,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                    Text(
                        text = "ليس لديك عناصر مفضلة",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "يمكنك إضافة الأدعية والزيارات والأذكار والآيات القرآنية إلى المفضلة لاستعراضها بسهولة في أي وقت.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = favMetrics.contentMaxWidth),
                contentPadding = PaddingValues(
                    start = favMetrics.horizontalPadding,
                    end = favMetrics.horizontalPadding,
                    top = 10.dp,
                    bottom = if (favMetrics.useNavigationRail) 96.dp else 136.dp
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(itemsList, key = { it.key }) { row ->
                    when (row) {
                        is UnifiedFavoriteRow.AudioRow -> FavoriteItemCard(
                            icon = Icons.Filled.GraphicEq,
                            badge = "استوديو الصوت • ${row.track.category.labelAr}",
                            title = row.track.titleAr,
                            subtitle = "${row.track.artistAr} • ${row.track.subtitleAr}",
                            onClick = { onPlayFavoriteAudio(row.track) },
                            onRemove = { onRemoveFavoriteAudio(row.track.id) }
                        )

                        is UnifiedFavoriteRow.QuranRow -> FavoriteItemCard(
                            icon = Icons.Filled.MenuBook,
                            badge = "القرآن الكريم",
                            title = "سورة ${row.bookmark.surahNameAr} • الآية ${toArabicDigits(row.bookmark.ayahNumber)}",
                            subtitle = row.bookmark.ayahPreview,
                            onClick = { onOpenSurah(row.bookmark.surahNumber) },
                            onRemove = { onDeleteBookmark(row.bookmark.id) }
                        )

                        is UnifiedFavoriteRow.DuaRow -> FavoriteItemCard(
                            icon = if (row.isZiyarah) Icons.Filled.Mosque else Icons.Filled.AutoStories,
                            badge = if (row.isZiyarah) "الزيارات" else "الأدعية",
                            title = row.titleAr,
                            subtitle = row.subtitleAr,
                            onClick = { onOpenDua(row.duaId) },
                            onRemove = { onRemoveFavoriteDua(row.duaId) }
                        )

                        is UnifiedFavoriteRow.DhikrRow -> FavoriteItemCard(
                            icon = Icons.Filled.AutoAwesome,
                            badge = "الأذكار",
                            title = row.titleAr,
                            subtitle = row.textPreview,
                            onClick = onOpenAdhkar,
                            onRemove = { onRemoveFavoriteDhikr(row.dhikrId) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FavoriteItemCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    badge: String,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    onRemove: () -> Unit
) {
    SoftNeumorphCard(
        onClick = onClick,
        cornerRadius = 20.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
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
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(21.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            IconButton(onClick = onRemove) {
                Icon(
                    imageVector = Icons.Filled.DeleteOutline,
                    contentDescription = "إزالة من المفضلة",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
