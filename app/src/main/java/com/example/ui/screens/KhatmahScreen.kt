package com.example.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.GoldLight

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
    var showFatihaDialog by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var showShareGroupDialog by remember { mutableStateOf(false) }
    var groupDedication by remember { mutableStateOf("ختمة قرآنية مباركة مهداة لموتى المؤمنين") }

    val progressFraction = (completedJuz.size / 30f).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(targetValue = progressFraction, label = "khatmah_progress")
    val nextUnreadJuz = remember(completedJuz) {
        (1..30).firstOrNull { !completedJuz.contains(it) } ?: 1
    }

    Scaffold(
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
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 700.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Photographic Illuminated Quran & Collective Fatiha Dedication Card
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(26.dp))
                            .border(
                                width = 1.3.dp,
                                brush = Brush.linearGradient(
                                    listOf(GoldLight.copy(alpha = 0.8f), Color.White.copy(alpha = 0.25f))
                                ),
                                shape = RoundedCornerShape(26.dp)
                            )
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
                                            Color(0xB8042018),
                                            Color(0xE8041A14)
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
                                        .background(GoldLight.copy(alpha = 0.2f))
                                        .border(1.dp, GoldLight.copy(alpha = 0.5f), CircleShape),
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
                                        contentColor = EmeraldDeep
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
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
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
                                text = "اضغط على أي جزء أدناه لتحديد إتمامه، أو شارك جدول الأجزاء المتبقية لختمة عائلية وجماعية.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedButton(
                                onClick = { showShareGroupDialog = true },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("share_khatmah_card_btn")
                            ) {
                                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("مشاركة جدول الختمة الجماعية (واتساب / تيليجرام)")
                            }
                        }
                    }
                }

                // Interactive 30-Juz Grid (5 columns x 6 rows)
                item {
                    SoftNeumorphCard(
                        cornerRadius = 24.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            (1..30).chunked(5).forEach { rowItems ->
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
                                                .border(
                                                    width = 1.dp,
                                                    color = if (done) GoldLight else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
                                                    shape = RoundedCornerShape(16.dp)
                                                )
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
