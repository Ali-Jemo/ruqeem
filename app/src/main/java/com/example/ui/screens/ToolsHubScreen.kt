package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.seed.RaqeemStaticData
import com.example.domain.WallpaperItem
import com.example.service.AdhanAudioCache
import com.example.service.AudioPlaybackState
import com.example.service.ExportUtils
import com.example.ui.components.FluidWaveformBars
import com.example.ui.components.IslamicSectionHeader
import com.example.ui.components.LocalAdaptiveMetrics
import com.example.ui.components.RaqeemAsyncImage
import com.example.ui.components.RaqeemGlassButton as Button
import com.example.ui.components.RaqeemGlassIconButton as IconButton
import com.example.ui.components.RaqeemGlassOutlinedButton as OutlinedButton
import com.example.ui.components.RaqeemGlassTextButton as TextButton
import com.example.ui.components.RaqeemSubScreenTopBar
import com.example.ui.components.SoftNeumorphCard
import kotlinx.coroutines.launch

@Composable
fun MediaGalleryScreen(
    audioState: AudioPlaybackState,
    onBack: () -> Unit,
    onPlayAudio: (String, String, String) -> Unit,
    onOpenAudioStudio: (() -> Unit)? = null
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var previewWallpaper by remember { mutableStateOf<WallpaperItem?>(null) }
    var isApplyingWallpaper by remember { mutableStateOf(false) }

    val galleryMetrics = LocalAdaptiveMetrics.current
    val wallpaperCols = galleryMetrics.gridColumns.coerceIn(2, 4)

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            RaqeemSubScreenTopBar(
                title = "خلفيات ونغمات إسلامية",
                subtitle = "تصاميم عالية الدقة وأصوات روحانية",
                onBack = onBack
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color.Transparent),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = galleryMetrics.contentMaxWidth),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (onOpenAudioStudio != null) {
                    item {
                        SoftNeumorphCard(
                            cornerRadius = 22.dp,
                            surfaceColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.52f),
                            onClick = onOpenAudioStudio,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("media_open_audio_studio_btn")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "استوديو صوتيات رقيم الاحترافي",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "مشغّل فينيل وبوستر، معادل EQ، صدى الحرم، وتشغيل ملفاتك المحلية.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Button(onClick = onOpenAudioStudio) {
                                    Text("فتح")
                                }
                            }
                        }
                    }
                }

                item {
                    IslamicSectionHeader(title = "خلفيات الجوال الإسلامية")
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        RaqeemStaticData.wallpapers.chunked(wallpaperCols).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                rowItems.forEach { wp ->
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(0.68f)
                                            .clip(RoundedCornerShape(20.dp))
                                            .clickable { previewWallpaper = wp }
                                            .testTag("wallpaper_card_${wp.id}")
                                    ) {
                                        RaqeemAsyncImage(
                                            resId = wp.drawableRes,
                                            contentDescription = wp.titleAr,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(
                                                    Brush.verticalGradient(
                                                        colors = listOf(Color.Transparent, Color(0xCC061E19))
                                                    )
                                                )
                                                .padding(12.dp),
                                            contentAlignment = Alignment.BottomStart
                                        ) {
                                            Column {
                                                Text(
                                                    text = wp.categoryAr,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color(0xFFE5BA5D)
                                                )
                                                Text(
                                                    text = wp.titleAr,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                                repeat((wallpaperCols - rowItems.size).coerceAtLeast(0)) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                item {
                    IslamicSectionHeader(title = "نغمات وأصوات الأذان والتلاوات")
                }

                items(RaqeemStaticData.muezzins, key = { it.id }) { tone ->
                    val isPlaying = audioState.activeKey == "tone_${tone.id}" &&
                        (audioState.isPlaying || audioState.isBuffering)
                    SoftNeumorphCard(
                        cornerRadius = 20.dp,
                        accentRim = if (isPlaying) MaterialTheme.colorScheme.primary else null,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(tone.nameAr, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(tone.originAr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (isPlaying) {
                                    FluidWaveformBars(isPlaying = audioState.isPlaying, barColor = MaterialTheme.colorScheme.primary)
                                }
                                IconButton(
                                    onClick = {
                                        val sourceUrl = AdhanAudioCache.resolvePlaybackUrl(context, tone)
                                        onPlayAudio("tone_${tone.id}", sourceUrl, tone.nameAr)
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (isPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                        contentDescription = "تشغيل النغمة",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    previewWallpaper?.let { wp ->
        AlertDialog(
            onDismissRequest = { previewWallpaper = null },
            title = { Text(wp.titleAr) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp)
                            .clip(RoundedCornerShape(18.dp))
                    ) {
                        RaqeemAsyncImage(
                            resId = wp.drawableRes,
                            contentDescription = wp.titleAr,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                if (!isApplyingWallpaper) {
                                    isApplyingWallpaper = true
                                    coroutineScope.launch {
                                        val res = ExportUtils.applyDrawableAsWallpaperAsync(context, wp.drawableRes)
                                        isApplyingWallpaper = false
                                        Toast.makeText(
                                            context,
                                            if (res.isSuccess) "تم تعيين الخلفية بنجاح" else "تعذر تعيين الخلفية تلقائياً",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                        previewWallpaper = null
                                    }
                                }
                            },
                            enabled = !isApplyingWallpaper,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(if (isApplyingWallpaper) "جاري التعيين..." else "تعيين كخلفية")
                        }
                        OutlinedButton(
                            onClick = {
                                ExportUtils.shareDrawableImage(context, wp.drawableRes, wp.titleAr)
                            }
                        ) {
                            Icon(Icons.Filled.Share, contentDescription = "مشاركة")
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { previewWallpaper = null }) { Text("إغلاق") }
            }
        )
    }
}
