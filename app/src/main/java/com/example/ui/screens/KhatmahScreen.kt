package com.example.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.AlertDialog
import com.example.ui.components.RaqeemGlassButton as Button
import androidx.compose.material3.ButtonDefaults
import com.example.ui.components.RaqeemGlassFilterChip as FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import com.example.ui.components.RaqeemGlassIconButton as IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import com.example.ui.components.RaqeemGlassOutlinedButton as OutlinedButton
import com.example.ui.components.RaqeemGlassTextField as OutlinedTextField
import androidx.compose.material3.Scaffold
import com.example.ui.components.RaqeemGlassSurface as Surface
import androidx.compose.material3.Text
import com.example.ui.components.RaqeemGlassTextButton as TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.seed.QuranCatalog
import com.example.domain.toArabicDigits
import com.example.ui.components.IslamicSectionHeader
import com.example.ui.components.RaqeemAsyncImage
import com.example.ui.components.RaqeemSubScreenTopBar
import com.example.ui.components.SoftNeumorphCard
import com.example.ui.components.SumerianSteppedDivider
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.GoldLight
import com.example.ui.theme.LocalPaletteStyle
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.ceil

@Composable
fun KhatmahScreen(
    completedJuz: Set<Int>,
    fatihaParticipations: Int,
    onBack: () -> Unit,
    onToggleJuz: (Int) -> Unit,
    onResetKhatmah: () -> Unit,
    onParticipateFatiha: () -> Unit,
    onOpenSurah: (Int) -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val palette = LocalPaletteStyle.current
    var showFatihaDialog by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var showShareGroupDialog by remember { mutableStateOf(false) }
    var groupDedication by remember { mutableStateOf("ختمة قرآنية مباركة مهداة لموتى المؤمنين") }
    var targetPlanDays by remember { mutableIntStateOf(30) }

    val progressFraction = (completedJuz.size / 30f).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(targetValue = progressFraction, label = "khatmah_progress")
    val nextUnreadJuz = remember(completedJuz) {
        (1..30).firstOrNull { !completedJuz.contains(it) } ?: 1
    }
    val remainingJuzCount = (30 - completedJuz.size).coerceAtLeast(0)
    val estimatedCompletionText = remember(targetPlanDays, remainingJuzCount) {
        if (remainingJuzCount == 0) {
            "اكتملت الختمة بحمد الله"
        } else {
            val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, targetPlanDays) }
            val fmt = SimpleDateFormat("d MMMM yyyy", Locale("ar"))
            toArabicDigits(fmt.format(cal.time))
        }
    }
    val dailyPagesNeeded = remember(targetPlanDays, remainingJuzCount) {
        if (remainingJuzCount == 0) 0
        else ceil((remainingJuzCount * 20.0) / targetPlanDays.coerceAtLeast(1)).toInt().coerceAtLeast(1)
    }

    val khatmahMetrics = com.example.ui.components.LocalAdaptiveMetrics.current
    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            RaqeemSubScreenTopBar(
                title = "الختمات القرآنية",
                subtitle = "ختمتك الشخصية وإهداء سورة الفاتحة",
                onBack = onBack,
                actions = {
                    IconButton(
                        onClick = { showShareGroupDialog = true },
                        modifier = Modifier.testTag("share_group_khatmah_button")
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = "مشاركة الختمة الجماعية")
                    }
                    if (completedJuz.isNotEmpty()) {
                        IconButton(
                            onClick = { showResetConfirm = true },
                            modifier = Modifier.testTag("reset_khatmah_button")
                        ) {
                            Icon(Icons.Filled.RestartAlt, contentDescription = "بدء ختمة جديدة")
                        }
                    }
                }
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
                    .widthIn(max = khatmahMetrics.contentMaxWidth.coerceAtMost(920.dp)),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Photographic Illuminated Quran & Collective Fatiha Dedication Card
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(26.dp))
                    ) {
                        RaqeemAsyncImage(
                            resId = R.drawable.img_wallpaper_quran_1798542812053,
                            contentDescription = "ختمة قراءة سورة الفاتحة",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize()
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            palette.heroDeep.copy(alpha = 0.78f),
                                            palette.heroDeep.copy(alpha = 0.94f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(GoldLight.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.VolunteerActivism,
                                        contentDescription = null,
                                        tint = GoldLight
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "ختمة قراءة سورة الفاتحة",
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontFamily = AmiriFontFamily,
                                            fontSize = 22.sp
                                        ),
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "اقرأ سورة الفاتحة وأهدِ ثوابها لموتى المؤمنين والمؤمنات",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.85f)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = "مشاركاتك: ${toArabicDigits(fatihaParticipations)}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = GoldLight,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                                Button(
                                    onClick = { showFatihaDialog = true },
                                    shape = CircleShape,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = GoldLight,
                                        contentColor = palette.heroDeep
                                    ),
                                    modifier = Modifier.testTag("participate_fatiha_button")
                                ) {
                                    Text("اقرأ وأهدِ الثواب", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                item { SumerianSteppedDivider() }

                // Personal 30-Juz Khatmah Progress Header
                item {
                    IslamicSectionHeader(
                        title = "ختمتك القرآنية الشخصية",
                        actionLabel = "افتح الجزء ${toArabicDigits(nextUnreadJuz)}",
                        onActionClick = {
                            val surah = QuranCatalog.allSurahs.firstOrNull { it.startJuz >= nextUnreadJuz }
                                ?: QuranCatalog.allSurahs.first()
                            onOpenSurah(surah.number)
                        }
                    )
                }

                item {
                    SoftNeumorphCard(
                        cornerRadius = 22.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "الأجزاء المنجزة",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${toArabicDigits(completedJuz.size)} / ٣٠ جزءاً (${toArabicDigits((progressFraction * 100).toInt())}٪)",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            LinearProgressIndicator(
                                progress = { animatedProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                            Text(
                                text = "اضغط على أي جزء أدناه لتحديد إتمامه، أو أكمل الجزء التالي بلمسة واحدة.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (remainingJuzCount > 0) {
                                    Button(
                                        onClick = {
                                            triggerHaptic(context, 24L)
                                            onToggleJuz(nextUnreadJuz)
                                            Toast.makeText(
                                                context,
                                                "تم تسجيل إتمام الجزء ${toArabicDigits(nextUnreadJuz)} بحمد الله",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("complete_next_juz_button")
                                    ) {
                                        Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("إتمام الجزء ${toArabicDigits(nextUnreadJuz)}", maxLines = 1)
                                    }
                                }
                                OutlinedButton(
                                    onClick = { showShareGroupDialog = true },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("share_khatmah_card_btn")
                                ) {
                                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("مشاركة جماعية", maxLines = 1)
                                }
                            }
                        }
                    }
                }

                // Smart Khatmah Daily Pace Planner Card
                item {
                    SoftNeumorphCard(
                        cornerRadius = 22.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CalendarMonth,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "مخطط الختمة الذكي",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "اختر مدة الختم لحساب وردك اليومي وتاريخ الإتمام المتوقع",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(10, 15, 30, 60).forEach { days ->
                                    val selected = targetPlanDays == days
                                    FilterChip(
                                        selected = selected,
                                        onClick = { targetPlanDays = days },
                                        shape = CircleShape,
                                        label = {
                                            Text(
                                                text = "${toArabicDigits(days)} يوم",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("khatmah_plan_$days")
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = "الورد اليومي المقترح",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = if (remainingJuzCount == 0) "مكتملة بحمد الله"
                                            else "${toArabicDigits(dailyPagesNeeded)} صفحة يومياً (${toArabicDigits(remainingJuzCount)} جزء متبقٍ)",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = "الإتمام المتوقع",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = estimatedCompletionText,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Interactive 30-Juz Grid (responsive: 4 cols narrow, 5 cols phone, 6 cols tablet)
                item {
                    val juzCols = when {
                        khatmahMetrics.isNarrowPhone || khatmahMetrics.isLargeFont -> 4
                        khatmahMetrics.gridColumns >= 3 -> 6
                        else -> 5
                    }
                    SoftNeumorphCard(
                        cornerRadius = 24.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            (1..30).chunked(juzCols).forEach { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    rowItems.forEach { juz ->
                                        val done = completedJuz.contains(juz)
                                        Surface(
                                            onClick = {
                                                triggerHaptic(context, 18L)
                                                onToggleJuz(juz)
                                            },
                                            shape = RoundedCornerShape(16.dp),
                                            color = if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.background,
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(1f)
                                                .testTag("khatmah_juz_$juz")
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.spacedBy(1.dp)
                                                ) {
                                                    if (done) {
                                                        Icon(
                                                            imageVector = Icons.Filled.Check,
                                                            contentDescription = "منجز",
                                                            tint = GoldLight,
                                                            modifier = Modifier.size(15.dp)
                                                        )
                                                    }
                                                    Text(
                                                        text = toArabicDigits(juz),
                                                        style = MaterialTheme.typography.titleMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (done) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                                    )
                                                    Text(
                                                        text = "جزء",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = if (done) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    repeat((juzCols - rowItems.size).coerceAtLeast(0)) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(10.dp)) }
            }
        }
    }

    if (showFatihaDialog) {
        AlertDialog(
            onDismissRequest = { showFatihaDialog = false },
            icon = {
                Icon(Icons.Filled.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            },
            title = {
                Text(
                    text = "سورة الفاتحة المباركة",
                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = AmiriFontFamily)
                )
            },
            text = {
                Text(
                    text = "بِسْمِ اللَّهِ الرَّحْمٰنِ الرَّحِيمِ ﴿١﴾ الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ ﴿٢﴾ الرَّحْمٰنِ الرَّحِيمِ ﴿٣﴾ مَالِكِ يَوْمِ الدِّينِ ﴿٤﴾ إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ ﴿٥﴾ اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ ﴿٦﴾ صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ ﴿٧﴾",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = AmiriFontFamily,
                        fontSize = 21.sp,
                        lineHeight = 36.sp
                    ),
                    textAlign = TextAlign.Center
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onParticipateFatiha()
                        showFatihaDialog = false
                        Toast.makeText(context, "تقبّل الله أعمالكم وأجرى ثوابها لموتى المؤمنين", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.testTag("confirm_fatiha_dedication")
                ) {
                    Text("أتممت القراءة وإهداء الثواب")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showFatihaDialog = false }) { Text("إغلاق") }
            }
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("بدء ختمة جديدة؟") },
            text = { Text("سيتم تصفير تقدم الأجزاء الثلاثين لتبدأ ختمة قرآنية جديدة.") },
            confirmButton = {
                Button(
                    onClick = {
                        onResetKhatmah()
                        showResetConfirm = false
                    }
                ) { Text("تأكيد") }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("إلغاء") }
            }
        )
    }

    if (showShareGroupDialog) {
        val remaining = (1..30).filterNot { completedJuz.contains(it) }
        AlertDialog(
            onDismissRequest = { showShareGroupDialog = false },
            icon = { Icon(Icons.Filled.Share, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            title = { Text("مشاركة الختمة الجماعية") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = groupDedication,
                        onValueChange = { groupDedication = it },
                        label = { Text("عنوان أو إهداء الختمة") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "المنجز: ${toArabicDigits(completedJuz.size)} جزءاً • المتبقي: ${toArabicDigits(remaining.size)} جزءاً",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val remainingText = if (remaining.isEmpty()) {
                            "تمت الختمة بحمد الله!"
                        } else {
                            remaining.joinToString("، ") { toArabicDigits(it) }
                        }
                        val shareMessage = buildString {
                            appendLine("📖 ${groupDedication.trim().ifBlank { "ختمة قرآنية مباركة" }}")
                            appendLine("━━━━━━━━━━━━━━")
                            appendLine("✅ الأجزاء المنجزة: ${toArabicDigits(completedJuz.size)} / ٣٠")
                            appendLine("📌 الأجزاء المتبقية (${toArabicDigits(remaining.size)}): $remainingText")
                            appendLine()
                            append("تم التنظيم عبر تطبيق رقيم — رفيق المؤمن اليومي")
                        }
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareMessage)
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "مشاركة الختمة القرآنية"))
                        showShareGroupDialog = false
                    },
                    modifier = Modifier.testTag("confirm_share_khatmah_btn")
                ) {
                    Text("مشاركة الآن")
                }
            },
            dismissButton = {
                TextButton(onClick = { showShareGroupDialog = false }) { Text("إلغاء") }
            }
        )
    }
}
