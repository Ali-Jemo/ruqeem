package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import com.example.ui.components.RaqeemGlassButton as Button
import com.example.ui.components.RaqeemGlassFilterChip as FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import com.example.ui.components.RaqeemGlassIconButton as IconButton
import androidx.compose.material3.MaterialTheme
import com.example.ui.components.RaqeemGlassTextField as OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import com.example.ui.components.RaqeemGlassSurface as Surface
import androidx.compose.material3.Text
import com.example.ui.components.RaqeemGlassTextButton as TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.OfflineQuranStore
import com.example.data.local.PersonalDhikrEntity
import com.example.data.seed.AdhkarAndSeasonsCatalog
import com.example.domain.DhikrCategory
import com.example.domain.UiSurfaceStyle
import com.example.domain.toArabicDigits
import com.example.ui.components.RaqeemSubScreenTopBar
import com.example.ui.components.SoftNeumorphCard
import com.example.ui.components.softNeumorphBevel
import com.example.ui.components.softNeumorphCircle
import com.example.ui.components.softNeumorphInset
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalUiSurfaceStyle

@Composable
fun AdhkarScreen(
    initialTab: Int = 0,
    favoriteDhikrIds: Set<String>,
    personalAdhkar: List<PersonalDhikrEntity>,
    onBack: () -> Unit,
    onToggleFavoriteDhikr: (String) -> Unit,
    onAddPersonalDhikr: (String, String, Int) -> Unit,
    onUpdatePersonalDhikrCount: (PersonalDhikrEntity, Int) -> Unit,
    onDeletePersonalDhikr: (Int) -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.3f
    val wellColor = MaterialTheme.colorScheme.surfaceVariant

    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 1)) }
    var selectedCategory by remember { mutableStateOf<DhikrCategory?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    val sessionCounts = remember { mutableStateMapOf<String, Int>() }
    var showAddDialog by remember { mutableStateOf(false) }

    val normalizedDhikrIndex = remember {
        AdhkarAndSeasonsCatalog.allAdhkar.associate { d ->
            d.id to OfflineQuranStore.normalizeArabicForSearch("${d.titleAr} ${d.textAr} ${d.virtueAr} ${d.category.titleAr}")
        }
    }

    val filteredAdhkar = remember(selectedCategory, searchQuery) {
        val normQuery = OfflineQuranStore.normalizeArabicForSearch(searchQuery)
        val tokens = if (normQuery.isEmpty()) emptyList() else normQuery.split(' ').filter { it.isNotEmpty() }
        AdhkarAndSeasonsCatalog.allAdhkar.filter { dhikr ->
            val matchCat = selectedCategory == null || dhikr.category == selectedCategory
            val matchQuery = tokens.isEmpty() ||
                (normalizedDhikrIndex[dhikr.id]?.let { hay -> tokens.all { hay.contains(it) } } == true)
            matchCat && matchQuery
        }
    }

    val adhkarMetrics = com.example.ui.components.LocalAdaptiveMetrics.current
    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            RaqeemSubScreenTopBar(
                title = if (selectedTab == 0) "الأذكار اليومية" else "أذكاري الخاصة",
                subtitle = "حصن المؤمن • ${toArabicDigits(AdhkarAndSeasonsCatalog.allAdhkar.size)} ذكراً مأثوراً",
                onBack = onBack
            )
        },
        floatingActionButton = {
            if (selectedTab == 1) {
                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag("add_personal_dhikr_fab")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "إضافة ذكر خاص")
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color.Transparent),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Recessed Segmented Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = adhkarMetrics.contentMaxWidth.coerceAtMost(820.dp))
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .softNeumorphInset(
                        cornerRadius = 18.dp,
                        wellColor = wellColor,
                        isDark = isDark,
                        style = LocalUiSurfaceStyle.current,
                                primaryAccent = MaterialTheme.colorScheme.primary,
                                secondaryAccent = MaterialTheme.colorScheme.secondary
                    )
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf(
                    Triple(0, "الأذكار المأثورة (${toArabicDigits(filteredAdhkar.size)})", "adhkar_tab_catalog"),
                    Triple(1, "أذكاري (${toArabicDigits(personalAdhkar.size)})", "adhkar_tab_personal")
                ).forEach { (idx, label, tag) ->
                    val selected = selectedTab == idx
                    Surface(
                        onClick = { selectedTab = idx },
                        shape = RoundedCornerShape(14.dp),
                        color = Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .then(
                                if (selected) {
                                    Modifier.softNeumorphBevel(
                                        cornerRadius = 14.dp,
                                        surfaceColor = MaterialTheme.colorScheme.surface,
                                        isDark = isDark,
                                        accentRim = MaterialTheme.colorScheme.primary,
                                        style = LocalUiSurfaceStyle.current,
                                primaryAccent = MaterialTheme.colorScheme.primary,
                                secondaryAccent = MaterialTheme.colorScheme.secondary
                                    )
                                } else {
                                    Modifier
                                }
                            )
                            .testTag(tag)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 10.dp)
                        )
                    }
                }
            }

            if (selectedTab == 0) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("ابحث في الأذكار (الصباح، السفر، الرزق، الشفاء...)") },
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
                        .widthIn(max = 700.dp)
                        .padding(horizontal = 16.dp, vertical = 2.dp)
                        .softNeumorphInset(
                            cornerRadius = 28.dp,
                            wellColor = wellColor,
                            isDark = isDark,
                            style = LocalUiSurfaceStyle.current,
                            primaryAccent = MaterialTheme.colorScheme.primary,
                            secondaryAccent = MaterialTheme.colorScheme.secondary
                        )
                        .testTag("adhkar_search_input")
                )

                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 700.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        AdhkarCategoryChip(
                            label = "الكل",
                            selected = selectedCategory == null,
                            onClick = { selectedCategory = null }
                        )
                    }
                    items(DhikrCategory.entries) { cat ->
                        AdhkarCategoryChip(
                            label = cat.titleAr,
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat }
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 700.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredAdhkar, key = { it.id }) { dhikr ->
                        val count = sessionCounts[dhikr.id] ?: 0
                        val completed = count >= dhikr.targetCount
                        val progress = (count.toFloat() / dhikr.targetCount.coerceAtLeast(1)).coerceIn(0f, 1f)
                        val isFav = favoriteDhikrIds.contains(dhikr.id)

                        SoftNeumorphCard(
                            onClick = {
                                if (!completed) {
                                    triggerHaptic(context, 18L)
                                    sessionCounts[dhikr.id] = count + 1
                                }
                            },
                            cornerRadius = 22.dp,
                            surfaceColor = if (completed) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                            } else {
                                MaterialTheme.colorScheme.surface
                            },
                            accentRim = if (completed) MaterialTheme.colorScheme.primary else null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("dhikr_card_${dhikr.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = dhikr.titleAr,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = dhikr.category.titleAr,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(onClick = { onToggleFavoriteDhikr(dhikr.id) }) {
                                            Icon(
                                                imageVector = if (isFav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                                contentDescription = if (isFav) "إزالة من المفضلة" else "إضافة للمفضلة",
                                                tint = if (isFav) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        if (count > 0) {
                                            IconButton(onClick = { sessionCounts[dhikr.id] = 0 }) {
                                                Icon(
                                                    imageVector = Icons.Filled.Refresh,
                                                    contentDescription = "إعادة العداد"
                                                )
                                            }
                                        }
                                    }
                                }

                                Text(
                                    text = dhikr.textAr,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 21.sp,
                                        lineHeight = 36.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                // Recessed progress bar
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(progress)
                                            .fillMaxHeight()
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary)
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = dhikr.virtueAr,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Surface(
                                        shape = CircleShape,
                                        color = if (completed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            if (completed) {
                                                Icon(
                                                    imageVector = Icons.Filled.Check,
                                                    contentDescription = "مكتمل",
                                                    tint = MaterialTheme.colorScheme.onPrimary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                            Text(
                                                text = "${toArabicDigits(count)} / ${toArabicDigits(dhikr.targetCount)}",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = if (completed) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                if (personalAdhkar.isEmpty()) {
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
                                    .size(76.dp)
                                    .softNeumorphCircle(
                                        fillColor = MaterialTheme.colorScheme.surface,
                                        isDark = isDark,
                                        accentRim = MaterialTheme.colorScheme.primary,
                                        style = LocalUiSurfaceStyle.current,
                                primaryAccent = MaterialTheme.colorScheme.primary,
                                secondaryAccent = MaterialTheme.colorScheme.secondary
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                            Text(
                                text = "أنشئ قائمة أذكارك الخاصة",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "أضف أورادك اليومية مع تحديد عدد التكرار المطلوب لمتابعتها بسهولة.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Button(onClick = { showAddDialog = true }) {
                                Text("إضافة أول ذكر")
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 700.dp),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(personalAdhkar, key = { it.id }) { item ->
                            val done = item.currentCount >= item.targetCount
                            val progress = (item.currentCount.toFloat() / item.targetCount.coerceAtLeast(1)).coerceIn(0f, 1f)
                            SoftNeumorphCard(
                                onClick = {
                                    triggerHaptic(context, 18L)
                                    onUpdatePersonalDhikrCount(item, item.currentCount + 1)
                                },
                                cornerRadius = 22.dp,
                                surfaceColor = if (done) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surface,
                                accentRim = if (done) MaterialTheme.colorScheme.primary else null,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = item.titleAr,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Row {
                                            IconButton(onClick = { onUpdatePersonalDhikrCount(item, 0) }) {
                                                Icon(Icons.Filled.Refresh, contentDescription = "تصفير")
                                            }
                                            IconButton(onClick = { onDeletePersonalDhikr(item.id) }) {
                                                Icon(
                                                    Icons.Filled.DeleteOutline,
                                                    contentDescription = "حذف",
                                                    tint = MaterialTheme.colorScheme.error
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = item.textAr,
                                        style = MaterialTheme.typography.bodyLarge.copy(fontFamily = AmiriFontFamily, fontSize = 20.sp)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(progress)
                                                .fillMaxHeight()
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.primary)
                                        )
                                    }
                                    Text(
                                        text = "اضغط على البطاقة للتسبيح • ${toArabicDigits(item.currentCount)} / ${toArabicDigits(item.targetCount)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.secondary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var text by remember { mutableStateOf("") }
        var target by remember { mutableStateOf("33") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("إضافة ذكر خاص") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("عنوان الذكر") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = text,
                        onValueChange = { text = it },
                        label = { Text("نص الذكر أو الورد") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = target,
                        onValueChange = { target = it.filter { ch -> ch.isDigit() } },
                        label = { Text("عدد التكرار المطلوب") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank() && text.isNotBlank()) {
                            onAddPersonalDhikr(title, text, target.toIntOrNull() ?: 33)
                            showAddDialog = false
                        }
                    }
                ) { Text("حفظ") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("إلغاء") }
            }
        )
    }
}

@Composable
private fun AdhkarCategoryChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        shape = CircleShape,
        label = { Text(label, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
        colors = FilterChipDefaults.filterChipColors(
            containerColor = MaterialTheme.colorScheme.surface,
            labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
        ),
    )
}
