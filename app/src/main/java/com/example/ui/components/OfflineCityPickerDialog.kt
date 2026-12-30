package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import com.example.ui.components.RaqeemGlassIconButton as IconButton
import com.example.ui.components.RaqeemGlassTextField as OutlinedTextField
import com.example.ui.components.RaqeemGlassSurface as Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.OfflineCitiesStore
import com.example.data.local.OfflineCityEntry
import com.example.domain.CityLocation
import com.example.domain.toArabicDigits
import kotlinx.coroutines.delay
import java.util.Locale

/**
 * Reusable Offline Iraqi & Global City Picker Dialog:
 * - Instant diacritic-free Arabic & English search across 7,200+ cities (zero internet required)
 * - Automatic Daylight Saving Time (DST) aware UTC offset calculation via IANA TimeZones
 */
@Composable
fun OfflineCityPickerDialog(
    selectedCityId: String,
    onSelectCity: (CityLocation) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<OfflineCityEntry>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var totalCount by remember { mutableStateOf(0) }

    LaunchedEffect(query) {
        if (query.isNotEmpty()) delay(90L)
        loading = results.isEmpty()
        results = OfflineCitiesStore.searchCities(context, query, limit = 80)
        totalCount = OfflineCitiesStore.cityCount()
        loading = false
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("اختر المدينة (بدون إنترنت)", fontWeight = FontWeight.Bold)
                if (totalCount > 0) {
                    Text(
                        text = "${toArabicDigits(totalCount)} مدينة عراقية وعربية وعالمية",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        },
        text = {
            val metrics = LocalAdaptiveMetrics.current
            val listMaxHeight = (metrics.maxHeight * 0.44f).coerceIn(140.dp, 360.dp)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("ابحث بالعربية أو الإنجليزية (كربلاء، بغداد، لندن...)", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "بحث عن مدينة",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Filled.Close, contentDescription = "مسح")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = raqeemBorderlessTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("offline_city_search_input")
                )

                if (loading) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.4.dp)
                    }
                } else if (results.isEmpty()) {
                    Text(
                        text = "لم يتم العثور على مدينة مطابقة لـ «$query»",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 24.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = listMaxHeight)
                            .testTag("offline_city_results_list"),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(results, key = { it.id }, contentType = { "city_row" }) { entry ->
                            val selected = entry.id == selectedCityId
                            val cityLoc = remember(entry.id) { entry.toCityLocation() }
                            val tzBadge = remember(cityLoc.timeZoneOffsetHours) {
                                val off = cityLoc.timeZoneOffsetHours
                                val sign = if (off >= 0) "+" else ""
                                val formatted = if (off % 1.0 == 0.0) {
                                    "${sign}${off.toInt()}"
                                } else {
                                    String.format(Locale.US, "%s%.1f", sign, off)
                                }
                                "UTC$formatted"
                            }

                            Surface(
                                onClick = {
                                    onSelectCity(cityLoc)
                                    onDismiss()
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) {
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
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = entry.nameAr,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        val sub = if (entry.nameEn.equals(entry.nameAr, ignoreCase = true)) {
                                            entry.countryAr
                                        } else {
                                            "${entry.countryAr} • ${entry.nameEn}"
                                        }
                                        Text(
                                            text = sub,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.75f)
                                        ) {
                                            Text(
                                                text = tzBadge,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                            )
                                        }
                                        if (selected) {
                                            Icon(
                                                Icons.Filled.Check,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            RaqeemBlurButton(onClick = onDismiss) { Text("إغلاق") }
        }
    )
}
