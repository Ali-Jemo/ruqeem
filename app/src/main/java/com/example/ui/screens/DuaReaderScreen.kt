package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import com.example.ui.components.RaqeemGlassIconButton as IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import com.example.ui.components.RaqeemGlassSurface as Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.seed.DuasCatalog
import com.example.domain.toArabicDigits
import com.example.service.ExportUtils
import com.example.ui.components.RaqeemAsyncImage
import com.example.ui.components.RaqeemSubScreenTopBar
import com.example.ui.components.RubElHizbEmblem
import com.example.ui.components.SoftNeumorphCard
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.GoldLight

private enum class ReaderPaperStyle(val labelAr: String, val bgColor: Color, val cardColor: Color, val textColor: Color) {
    PAPER("أبيض زمردي", Color(0xFFF3F6F4), Color(0xFFFAFBFB), Color(0xFF15241E)),
    SEPIA("ورقي دافئ", Color(0xFFF2E6CE), Color(0xFFFAF1DC), Color(0xFF2B2012)),
    NIGHT("ليلي هادئ", Color(0xFF0A1412), Color(0xFF12211E), Color(0xFFEDE8DB))
}

@Composable
fun DuaReaderScreen(
    duaId: String,
    fontSizeSp: Float,
    isFavorite: Boolean,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onFontSizeChange: (Float) -> Unit
) {
    BackHandler(onBack = onBack)
    DuaReaderPane(
        duaId = duaId,
        fontSizeSp = fontSizeSp,
        isFavorite = isFavorite,
        showBackButton = true,
        onBack = onBack,
        onToggleFavorite = onToggleFavorite,
        onFontSizeChange = onFontSizeChange
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DuaReaderPane(
    duaId: String,
    fontSizeSp: Float,
    isFavorite: Boolean,
    showBackButton: Boolean,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onFontSizeChange: (Float) -> Unit
) {
    val context = LocalContext.current
    val isDarkTheme = MaterialTheme.colorScheme.background.luminance() < 0.3f
    val dua = remember(duaId) { DuasCatalog.duaById(duaId) ?: DuasCatalog.allDuas.first() }
    val paragraphs = remember(dua.id) {
        dua.contentAr
            .split("\n\n")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .ifEmpty { listOf(dua.contentAr) }
    }
    val listState = rememberLazyListState()

    var autoScrolling by remember(duaId) { mutableStateOf(false) }
    var scrollSpeed by remember { mutableFloatStateOf(2f) }
    var showAppearanceSheet by remember { mutableStateOf(false) }
    var paperStyle by remember(isDarkTheme) {
        mutableStateOf(if (isDarkTheme) ReaderPaperStyle.NIGHT else ReaderPaperStyle.PAPER)
    }

    LaunchedEffect(duaId) {
        listState.scrollToItem(0)
    }

    // Smooth reading progress across virtualized paragraphs (handles 30,000-char Duas at 120Hz)
    val readingProgress by remember(paragraphs.size) {
        derivedStateOf {
            val total = paragraphs.size.coerceAtLeast(1)
            if (total <= 1) {
                if (listState.canScrollForward) 0f else 1f
            } else {
                val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
                // Index 0 is the hero/subtitle header, paragraphs occupy 1..paragraphs.size
                val paraIdx = (lastVisible - 1).coerceIn(0, total - 1)
                ((paraIdx + 1).toFloat() / total.toFloat()).coerceIn(0f, 1f)
            }
        }
    }

    // Vsync-synced 60/120Hz smooth auto-scroll on virtualized LazyColumn
    LaunchedEffect(autoScrolling, scrollSpeed) {
        if (!autoScrolling) return@LaunchedEffect
        var lastFrameMs = withFrameMillis { it }
        while (autoScrolling) {
            val nowMs = withFrameMillis { it }
            val dtSec = ((nowMs - lastFrameMs).coerceIn(0L, 100L)) / 1000f
            lastFrameMs = nowMs
            val deltaPx = scrollSpeed * 34f * dtSec
            if (deltaPx > 0f) {
                if (listState.canScrollForward) {
                    val consumed = listState.scrollBy(deltaPx)
                    if (consumed < 0.01f && !listState.canScrollForward) {
                        autoScrolling = false
                    }
                } else {
                    autoScrolling = false
                }
            }
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            RaqeemSubScreenTopBar(
                title = dua.titleAr,
                subtitle = dua.shrineLocationAr ?: dua.sourceAr,
                onBack = onBack,
                showBackButton = showBackButton,
                actions = {
                    IconButton(
                        onClick = { showAppearanceSheet = true },
                        modifier = Modifier.testTag("dua_reader_settings_btn")
                    ) {
                        Icon(Icons.Filled.FormatSize, contentDescription = "إعدادات القراءة")
                    }
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier.testTag("dua_reader_fav_btn")
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = "المفضلة",
                            tint = if (isFavorite) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(
                        onClick = {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            cm?.setPrimaryClip(ClipData.newPlainText(dua.titleAr, "${dua.titleAr}\n\n${dua.contentAr}"))
                            Toast.makeText(context, "تم نسخ النص الكامل", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.testTag("dua_reader_copy_btn")
                    ) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = "نسخ الدعاء")
                    }
                    IconButton(
                        onClick = {
                            ExportUtils.sharePlainText(
                                context,
                                dua.titleAr,
                                "${dua.titleAr}\n\n${dua.contentAr}\n\n— تطبيق رقيم"
                            )
                        },
                        modifier = Modifier.testTag("dua_reader_share_btn")
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = "مشاركة الدعاء")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { autoScrolling = !autoScrolling },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                modifier = Modifier.testTag("dua_autoscroll_fab")
            ) {
                Icon(
                    imageVector = if (autoScrolling) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (autoScrolling) "إيقاف التمرير التلقائي" else "تشغيل التمرير التلقائي"
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(paperStyle.bgColor),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (paragraphs.size > 2) {
                LinearProgressIndicator(
                    progress = { readingProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                )
            }

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp),
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(key = "dua_reader_hero") {
                    val heroBg = dua.backgroundRes
                    if (heroBg != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(216.dp)
                                .clip(RoundedCornerShape(26.dp))
                                .testTag("ziyarat_reader_shrine_banner")
                        ) {
                            RaqeemAsyncImage(
                                resId = heroBg,
                                contentDescription = dua.titleAr,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colorStops = arrayOf(
                                                0.0f to Color(0x52041813),
                                                0.45f to Color(0x66041813),
                                                0.82f to Color(0xD9031510),
                                                1.0f to Color(0xF503120E)
                                            )
                                        )
                                    )
                            )

                            if (!dua.shrineLocationAr.isNullOrBlank()) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopCenter)
                                        .padding(top = 14.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xB806241C))
                                        .padding(horizontal = 12.dp, vertical = 5.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Place,
                                            contentDescription = null,
                                            tint = GoldLight,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = dua.shrineLocationAr,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .align(Alignment.BottomCenter)
                                    .padding(horizontal = 18.dp, vertical = 16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    RubElHizbEmblem(color = GoldLight, size = 16.dp)
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        text = dua.titleAr,
                                        style = MaterialTheme.typography.headlineSmall.copy(
                                            fontFamily = AmiriFontFamily,
                                            fontSize = 26.sp
                                        ),
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    RubElHizbEmblem(color = GoldLight, size = 16.dp)
                                }
                                Text(
                                    text = dua.subtitleAr,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.88f),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else {
                        SoftNeumorphCard(
                            cornerRadius = 18.dp,
                            surfaceColor = paperStyle.cardColor,
                            accentRim = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = dua.subtitleAr,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = paperStyle.textColor.copy(alpha = 0.88f),
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "${dua.sourceAr} • ${toArabicDigits(paragraphs.size)} فقرة",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                itemsIndexed(
                    items = paragraphs,
                    key = { index, _ -> "${dua.id}_p_$index" },
                    contentType = { _, p -> if (p.startsWith("❖")) "section_heading" else "paragraph" }
                ) { index, paragraph ->
                    val isSectionHeading = paragraph.startsWith("❖")
                    if (isSectionHeading) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = if (index == 0) 0.dp else 6.dp)
                        ) {
                            Text(
                                text = paragraph,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = AmiriFontFamily,
                                    fontSize = (fontSizeSp * 0.95f).coerceIn(18f, 28f).sp
                                ),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 10.dp)
                            )
                        }
                    } else {
                        SoftNeumorphCard(
                            cornerRadius = 20.dp,
                            surfaceColor = paperStyle.cardColor,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = paragraph,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = AmiriFontFamily,
                                    fontSize = fontSizeSp.sp,
                                    lineHeight = (fontSizeSp * 1.95f).sp
                                ),
                                color = paperStyle.textColor,
                                textAlign = TextAlign.Justify,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 16.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAppearanceSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAppearanceSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "إعدادات القراءة",
                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = AmiriFontFamily),
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ReaderPaperStyle.entries.forEach { style ->
                        val selected = paperStyle == style
                        Surface(
                            onClick = { paperStyle = style },
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = style.labelAr,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp)
                            )
                        }
                    }
                }
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("حجم الخط", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Text(toArabicDigits(fontSizeSp.toInt()), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    }
                    Slider(
                        value = fontSizeSp,
                        onValueChange = onFontSizeChange,
                        valueRange = 16f..34f,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("سرعة التمرير التلقائي", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Text(toArabicDigits(scrollSpeed.toInt()), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    }
                    Slider(
                        value = scrollSpeed,
                        onValueChange = { scrollSpeed = it },
                        valueRange = 1f..6f,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}
