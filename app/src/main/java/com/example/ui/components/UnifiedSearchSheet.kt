package com.example.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Filter9Plus
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.DuaCategory
import com.example.domain.QuickToolTarget
import com.example.domain.UnifiedOfflineSearchEngine
import com.example.domain.UnifiedSearchResult
import com.example.domain.UnifiedSearchScope
import com.example.domain.toArabicDigits
import com.example.ui.theme.AmiriFontFamily
import kotlinx.coroutines.delay
import com.example.ui.components.RaqeemGlassIconButton as IconButton
import com.example.ui.components.RaqeemGlassSurface as Surface
import com.example.ui.components.RaqeemGlassTextField as OutlinedTextField

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnifiedSearchSheet(
    onDismiss: () -> Unit,
    onOpenTool: (QuickToolTarget) -> Unit,
    onOpenMushafPage: (Int) -> Unit,
    onOpenSurah: (Int) -> Unit,
    onOpenDua: (String) -> Unit,
    onOpenAdhkarTab: (Int) -> Unit
) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var scope by remember { mutableStateOf(UnifiedSearchScope.ALL) }
    var results by remember { mutableStateOf<List<UnifiedSearchResult>>(UnifiedOfflineSearchEngine.quickEssentialShortcuts()) }

    LaunchedEffect(query, scope) {
        if (query.isNotBlank()) delay(90L)
        results = UnifiedOfflineSearchEngine.search(
            context = context,
            query = query,
            scope = scope
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        modifier = Modifier.testTag("unified_search_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "البحث الشامل بدون إنترنت",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "القرآن الكريم (٦٢٣٦ آية) • الأدعية والزيارات • الأذكار • الأدوات",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
                ) {
                    Text(
                        text = "محلي ١٠٠٪",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("ابحث عن سورة، آية، دعاء كميل، زيارة عاشوراء، القبلة...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "بحث") },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = "مسح البحث")
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("unified_search_input")
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                items(UnifiedSearchScope.entries, key = { it.id }) { itemScope ->
                    val selected = scope == itemScope
                    Surface(
                        onClick = { scope = itemScope },
                        shape = CircleShape,
                        color = if (selected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("unified_search_scope_${itemScope.id}")
                    ) {
                        Text(
                            text = itemScope.labelAr,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                        )
                    }
                }
            }

            if (query.isBlank() && scope == UnifiedSearchScope.ALL) {
                Text(
                    text = "وصول سريع بلمسة واحدة",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(390.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                if (results.isEmpty()) {
                    item(key = "empty") {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "لم يُعثر على نتائج مطابقة",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "جرّب كلمة أبسط بدون تشكيل مثل: يس، الكرسي، كميل، عاشوراء، القبلة",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(results, key = { it.stableKey }) { hit ->
                        when (hit) {
                            is UnifiedSearchResult.ToolHit -> {
                                UnifiedSearchResultRow(
                                    badge = "أداة",
                                    title = hit.titleAr,
                                    subtitle = hit.subtitleAr,
                                    icon = toolIconFor(hit.target),
                                    onClick = {
                                        onDismiss()
                                        onOpenTool(hit.target)
                                    }
                                )
                            }

                            is UnifiedSearchResult.SurahHit -> {
                                UnifiedSearchResultRow(
                                    badge = "سورة ${toArabicDigits(hit.surah.number)}",
                                    title = "سورة ${hit.surah.nameAr}",
                                    subtitle = "${if (hit.surah.isMeccan) "مكية" else "مدنية"} • ${toArabicDigits(hit.surah.ayahCount)} آية • ص ${toArabicDigits(hit.surah.startPage)}",
                                    icon = Icons.AutoMirrored.Filled.MenuBook,
                                    useAmiriTitle = true,
                                    onClick = {
                                        onDismiss()
                                        onOpenMushafPage(hit.surah.startPage)
                                    },
                                    secondaryActionLabel = "الآيات",
                                    onSecondaryAction = {
                                        onDismiss()
                                        onOpenSurah(hit.surah.number)
                                    }
                                )
                            }

                            is UnifiedSearchResult.AyahHit -> {
                                UnifiedSearchResultRow(
                                    badge = "سورة ${hit.hit.surahNameAr} • ${toArabicDigits(hit.hit.numberInSurah)}",
                                    title = hit.hit.textAr,
                                    subtitle = "المصحف صفحة ${toArabicDigits(hit.hit.page)} • الجزء ${toArabicDigits(hit.hit.juz)}",
                                    icon = Icons.Filled.AutoStories,
                                    useAmiriTitle = true,
                                    maxTitleLines = 2,
                                    onClick = {
                                        onDismiss()
                                        onOpenMushafPage(hit.hit.page)
                                    }
                                )
                            }

                            is UnifiedSearchResult.DuaHit -> {
                                val badge = when (hit.dua.category) {
                                    DuaCategory.ZIYARAT -> "زيارة"
                                    DuaCategory.TAQIBAT -> "تعقيب"
                                    else -> "دعاء"
                                }
                                UnifiedSearchResultRow(
                                    badge = badge,
                                    title = hit.dua.titleAr,
                                    subtitle = hit.matchedSnippet ?: hit.dua.subtitleAr,
                                    icon = Icons.Filled.AutoAwesome,
                                    onClick = {
                                        onDismiss()
                                        onOpenDua(hit.dua.id)
                                    }
                                )
                            }

                            is UnifiedSearchResult.DhikrHit -> {
                                UnifiedSearchResultRow(
                                    badge = hit.dhikr.category.titleAr,
                                    title = hit.dhikr.titleAr,
                                    subtitle = hit.dhikr.virtueAr,
                                    icon = Icons.Filled.TouchApp,
                                    onClick = {
                                        onDismiss()
                                        onOpenAdhkarTab(hit.dhikr.category.ordinal)
                                    }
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
private fun UnifiedSearchResultRow(
    badge: String,
    title: String,
    subtitle: String,
    icon: ImageVector,
    useAmiriTitle: Boolean = false,
    maxTitleLines: Int = 1,
    secondaryActionLabel: String? = null,
    onSecondaryAction: (() -> Unit)? = null,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                modifier = Modifier.size(40.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = title,
                    style = if (useAmiriTitle) {
                        MaterialTheme.typography.titleSmall.copy(fontFamily = AmiriFontFamily)
                    } else {
                        MaterialTheme.typography.titleSmall
                    },
                    fontWeight = FontWeight.Bold,
                    maxLines = maxTitleLines,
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

            if (secondaryActionLabel != null && onSecondaryAction != null) {
                Surface(
                    onClick = onSecondaryAction,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.85f),
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Text(
                        text = secondaryActionLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

private fun toolIconFor(target: QuickToolTarget): ImageVector = when (target) {
    QuickToolTarget.MUSHAF, QuickToolTarget.QURAN -> Icons.AutoMirrored.Filled.MenuBook
    QuickToolTarget.PRAYER_TIMES -> Icons.Filled.AccessTime
    QuickToolTarget.QIBLA -> Icons.Filled.Explore
    QuickToolTarget.TASBEEH -> Icons.Filled.TouchApp
    QuickToolTarget.RAKAAT -> Icons.Filled.Filter9Plus
    QuickToolTarget.FARAIDI -> Icons.Filled.CheckCircle
    QuickToolTarget.KHATMAH -> Icons.Filled.AutoStories
    QuickToolTarget.ADHKAR, QuickToolTarget.DUAS -> Icons.Filled.AutoAwesome
    QuickToolTarget.AUDIO_STUDIO -> Icons.Filled.GraphicEq
    QuickToolTarget.CALENDAR -> Icons.Filled.CalendarMonth
    QuickToolTarget.VISITOR_GUIDE -> Icons.Filled.LocationOn
}
