package com.example.service

import android.app.WallpaperManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.annotation.DrawableRes
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.domain.MonthlyPrayerRow
import com.example.domain.formatMinutes12hAr
import com.example.domain.toArabicDigits
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object ExportUtils {

    private val ioExportScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private const val EXPORTS_DIR_NAME = "exports"
    private const val STALE_EXPORT_MAX_AGE_MS = 24L * 60L * 60L * 1000L

    private fun exportsDir(context: Context): File =
        File(context.applicationContext.cacheDir, EXPORTS_DIR_NAME).apply {
            if (!exists()) mkdirs()
        }

    /**
     * Deletes temporary shared PNG/JPG/PDF files older than 24 hours so app cache never bloats.
     */
    fun pruneStaleExports(context: Context, maxAgeMs: Long = STALE_EXPORT_MAX_AGE_MS) {
        runCatching {
            val dir = File(context.applicationContext.cacheDir, EXPORTS_DIR_NAME)
            if (!dir.isDirectory) return
            val cutoff = System.currentTimeMillis() - maxAgeMs
            dir.listFiles()?.forEach { f ->
                if (f.isFile && f.lastModified() < cutoff) {
                    f.delete()
                }
            }
        }
    }

    private fun startChooserSafe(context: Context, shareIntent: Intent, chooserTitle: String) {
        val chooser = Intent.createChooser(shareIntent, chooserTitle).apply {
            if (context !is android.app.Activity) {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
        runCatching { context.startActivity(chooser) }
    }

    fun sharePlainText(context: Context, title: String, text: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        startChooserSafe(context, intent, title)
    }

    /**
     * Renders an illuminated Islamic Ayah Card PNG on [Dispatchers.IO] and opens the Android share sheet
     * on the Main thread — preventing UI frame drops during 1080x1080 PNG encoding.
     */
    fun shareAyahAsImageCard(
        context: Context,
        surahNameAr: String,
        ayahNumber: Int,
        ayahText: String
    ) {
        val appContext = context.applicationContext
        ioExportScope.launch {
            val uri = runCatching {
                val width = 1080
                val height = 1080
                val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                try {
                    val canvas = Canvas(bitmap)

                    // Deep Emerald sanctuary gradient
                    val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        shader = LinearGradient(
                            0f, 0f, width.toFloat(), height.toFloat(),
                            intArrayOf(Color.parseColor("#063A32"), Color.parseColor("#0F5C4D"), Color.parseColor("#082924")),
                            null,
                            Shader.TileMode.CLAMP
                        )
                    }
                    canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

                    // Ornate Gold double border
                    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.parseColor("#D9AE54")
                        style = Paint.Style.STROKE
                        strokeWidth = 6f
                    }
                    canvas.drawRoundRect(RectF(44f, 44f, width - 44f, height - 44f), 36f, 36f, borderPaint)
                    borderPaint.strokeWidth = 2f
                    canvas.drawRoundRect(RectF(62f, 62f, width - 62f, height - 62f), 28f, 28f, borderPaint)

                    val amiri = ResourcesCompat.getFont(appContext, R.font.amiri) ?: Typeface.SERIF
                    val cairo = ResourcesCompat.getFont(appContext, R.font.cairo) ?: Typeface.SANS_SERIF

                    // Header badge
                    val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.parseColor("#E5BA5D")
                        textSize = 44f
                        textAlign = Paint.Align.CENTER
                        typeface = amiri
                    }
                    canvas.drawText("﴿ سورة $surahNameAr • الآية ${toArabicDigits(ayahNumber)} ﴾", width / 2f, 150f, headerPaint)

                    // Ayah body centered via StaticLayout
                    val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.parseColor("#FFFDF7")
                        textSize = if (ayahText.length > 180) 46f else 58f
                        typeface = amiri
                    }
                    val textWidth = width - 190
                    val layout = StaticLayout.Builder.obtain(ayahText, 0, ayahText.length, bodyPaint, textWidth)
                        .setAlignment(Layout.Alignment.ALIGN_CENTER)
                        .setLineSpacing(18f, 1.2f)
                        .build()

                    canvas.save()
                    val startY = ((height - layout.height) / 2f).coerceAtLeast(210f)
                    canvas.translate(95f, startY)
                    layout.draw(canvas)
                    canvas.restore()

                    // Footer branding
                    val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.parseColor("#B5DDD4")
                        textSize = 32f
                        textAlign = Paint.Align.CENTER
                        typeface = cairo
                    }
                    canvas.drawText("تطبيق رقيم — رفيق المؤمن اليومي", width / 2f, height - 96f, footerPaint)

                    pruneStaleExports(appContext)
                    val safeSurah = RaqeemSecurityGuard.sanitizeFileNamePart(surahNameAr, fallback = "surah")
                    val file = File(exportsDir(appContext), "raqeem_ayah_${safeSurah}_$ayahNumber.png")
                    FileOutputStream(file).use { out ->
                        bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
                    }
                    FileProvider.getUriForFile(appContext, "${appContext.packageName}.fileprovider", file)
                } finally {
                    if (!bitmap.isRecycled) bitmap.recycle()
                }
            }.getOrNull() ?: return@launch

            withContext(Dispatchers.Main) {
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "image/png"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                startChooserSafe(context, shareIntent, "مشاركة بطاقة الآية الكريمة")
            }
        }
    }

    /**
     * Renders an illuminated Islamic Dua/Ziyarat Card PNG on [Dispatchers.IO] and opens the share sheet.
     */
    fun shareDuaAsImageCard(
        context: Context,
        titleAr: String,
        subtitleAr: String,
        excerptAr: String
    ) {
        val appContext = context.applicationContext
        val cleanBody = excerptAr.trim().let { raw ->
            if (raw.length > 340) raw.take(336).substringBeforeLast(' ') + "..." else raw
        }
        ioExportScope.launch {
            val uri = runCatching {
                val width = 1080
                val height = 1080
                val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                try {
                    val canvas = Canvas(bitmap)
                    val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        shader = LinearGradient(
                            0f, 0f, width.toFloat(), height.toFloat(),
                            intArrayOf(Color.parseColor("#0A2E28"), Color.parseColor("#124A40"), Color.parseColor("#071D1A")),
                            null,
                            Shader.TileMode.CLAMP
                        )
                    }
                    canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

                    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.parseColor("#E0B85A")
                        style = Paint.Style.STROKE
                        strokeWidth = 6f
                    }
                    canvas.drawRoundRect(RectF(44f, 44f, width - 44f, height - 44f), 36f, 36f, borderPaint)
                    borderPaint.strokeWidth = 2f
                    canvas.drawRoundRect(RectF(62f, 62f, width - 62f, height - 62f), 28f, 28f, borderPaint)

                    val amiri = ResourcesCompat.getFont(appContext, R.font.amiri) ?: Typeface.SERIF
                    val cairo = ResourcesCompat.getFont(appContext, R.font.cairo) ?: Typeface.SANS_SERIF

                    val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.parseColor("#F0C869")
                        textSize = 48f
                        textAlign = Paint.Align.CENTER
                        typeface = amiri
                    }
                    canvas.drawText("❖ $titleAr ❖", width / 2f, 152f, headerPaint)

                    val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.parseColor("#C5DFD8")
                        textSize = 28f
                        textAlign = Paint.Align.CENTER
                        typeface = cairo
                    }
                    canvas.drawText(subtitleAr.take(64), width / 2f, 206f, subPaint)

                    val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.parseColor("#FFFDF7")
                        textSize = if (cleanBody.length > 220) 40f else 48f
                        typeface = amiri
                    }
                    val textWidth = width - 190
                    val layout = StaticLayout.Builder.obtain(cleanBody, 0, cleanBody.length, bodyPaint, textWidth)
                        .setAlignment(Layout.Alignment.ALIGN_CENTER)
                        .setLineSpacing(16f, 1.18f)
                        .build()

                    canvas.save()
                    val startY = ((height - layout.height) / 2f + 24f).coerceAtLeast(245f)
                    canvas.translate(95f, startY)
                    layout.draw(canvas)
                    canvas.restore()

                    val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.parseColor("#B5DDD4")
                        textSize = 30f
                        textAlign = Paint.Align.CENTER
                        typeface = cairo
                    }
                    canvas.drawText("تطبيق رقيم — مكتبة الأدعية والزيارات", width / 2f, height - 92f, footerPaint)

                    pruneStaleExports(appContext)
                    val file = File(exportsDir(appContext), "raqeem_dua_card_${System.currentTimeMillis()}.png")
                    FileOutputStream(file).use { out ->
                        bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
                    }
                    FileProvider.getUriForFile(appContext, "${appContext.packageName}.fileprovider", file)
                } finally {
                    if (!bitmap.isRecycled) bitmap.recycle()
                }
            }.getOrNull() ?: return@launch

            withContext(Dispatchers.Main) {
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "image/png"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                startChooserSafe(context, shareIntent, "مشاركة بطاقة الدعاء")
            }
        }
    }

    /**
     * Generates a Monthly Prayer Timetable PDF document on [Dispatchers.IO] and opens Share Sheet.
     */
    fun exportMonthlyPrayerPdf(
        context: Context,
        cityNameAr: String,
        monthLabelAr: String,
        methodNameAr: String,
        rows: List<MonthlyPrayerRow>
    ) {
        val appContext = context.applicationContext
        val rowsSnapshot = rows.toList()
        ioExportScope.launch {
            val uri = runCatching {
                val pdf = PdfDocument()
                try {
                    val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
                    val page = pdf.startPage(pageInfo)
                    val canvas = page.canvas

                    val cairo = ResourcesCompat.getFont(appContext, R.font.cairo) ?: Typeface.SANS_SERIF
                    val headerBg = Paint().apply { color = Color.parseColor("#09594C") }
                    canvas.drawRect(0f, 0f, 595f, 88f, headerBg)

                    val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.WHITE
                        textSize = 18f
                        textAlign = Paint.Align.CENTER
                        typeface = Typeface.create(cairo, Typeface.BOLD)
                    }
                    canvas.drawText("إمساكية وجدول أوقات الصلاة — $cityNameAr", 297f, 38f, titlePaint)

                    val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.parseColor("#E5BA5D")
                        textSize = 11f
                        textAlign = Paint.Align.CENTER
                        typeface = cairo
                    }
                    canvas.drawText("$monthLabelAr  •  $methodNameAr  •  تطبيق رقيم", 297f, 64f, subPaint)

                    // Column headers (RTL order from right to left)
                    val colPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.parseColor("#09594C")
                        textSize = 10f
                        textAlign = Paint.Align.CENTER
                        typeface = Typeface.create(cairo, Typeface.BOLD)
                    }
                    val rowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.parseColor("#172421")
                        textSize = 9.5f
                        textAlign = Paint.Align.CENTER
                        typeface = cairo
                    }
                    val altBg = Paint().apply { color = Color.parseColor("#F4EFE2") }

                    val xs = floatArrayOf(545f, 470f, 392f, 322f, 252f, 182f, 112f, 45f)
                    val headers = listOf("اليوم", "الهجري", "الفجر", "الشروق", "الظهر", "العصر", "المغرب", "العشاء")

                    var y = 112f
                    headers.forEachIndexed { idx, label ->
                        canvas.drawText(label, xs[idx], y, colPaint)
                    }
                    y += 10f
                    val linePaint = Paint().apply {
                        color = Color.parseColor("#C6932E")
                        strokeWidth = 1f
                    }
                    canvas.drawLine(16f, y, 579f, y, linePaint)

                    rowsSnapshot.take(31).forEachIndexed { index, row ->
                        y += 21f
                        if (index % 2 == 0) {
                            canvas.drawRect(16f, y - 14f, 579f, y + 6f, altBg)
                        }
                        val vals = listOf(
                            toArabicDigits(row.dayOfMonth),
                            row.hijriDayText.take(12),
                            formatMinutes12hAr(row.timings.fajrMinutes),
                            formatMinutes12hAr(row.timings.sunriseMinutes),
                            formatMinutes12hAr(row.timings.dhuhrMinutes),
                            formatMinutes12hAr(row.timings.asrMinutes),
                            formatMinutes12hAr(row.timings.maghribMinutes),
                            formatMinutes12hAr(row.timings.ishaMinutes)
                        )
                        vals.forEachIndexed { i, text ->
                            canvas.drawText(text, xs[i], y, rowPaint)
                        }
                    }

                    pdf.finishPage(page)

                    pruneStaleExports(appContext)
                    val file = File(exportsDir(appContext), "raqeem_prayer_schedule.pdf")
                    FileOutputStream(file).use { pdf.writeTo(it) }
                    FileProvider.getUriForFile(appContext, "${appContext.packageName}.fileprovider", file)
                } finally {
                    pdf.close()
                }
            }.getOrNull() ?: return@launch

            withContext(Dispatchers.Main) {
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/pdf"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                startChooserSafe(context, intent, "تصدير ومشاركة الجدول الشهري PDF")
            }
        }
    }

    private fun decodeBoundedDrawable(context: Context, @DrawableRes drawableRes: Int, maxDimPx: Int = 1440): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeResource(context.resources, drawableRes, bounds)
        var sample = 1
        val maxSide = maxOf(bounds.outWidth, bounds.outHeight)
        while (maxSide / (sample * 2) >= maxDimPx) {
            sample *= 2
        }
        val opts = BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.RGB_565
        }
        return BitmapFactory.decodeResource(context.resources, drawableRes, opts)
    }

    fun applyDrawableAsWallpaper(context: Context, @DrawableRes drawableRes: Int): Result<Unit> {
        return runCatching {
            val appContext = context.applicationContext
            val bitmap = decodeBoundedDrawable(appContext, drawableRes, maxDimPx = 1920)
                ?: error("تعذر قراءة الصورة")
            try {
                WallpaperManager.getInstance(appContext).setBitmap(bitmap)
            } finally {
                if (!bitmap.isRecycled) bitmap.recycle()
            }
        }
    }

    suspend fun applyDrawableAsWallpaperAsync(
        context: Context,
        @DrawableRes drawableRes: Int
    ): Result<Unit> = withContext(Dispatchers.IO) {
        applyDrawableAsWallpaper(context, drawableRes)
    }

    fun shareDrawableImage(context: Context, @DrawableRes drawableRes: Int, titleAr: String) {
        val appContext = context.applicationContext
        ioExportScope.launch {
            val uri = runCatching {
                val bitmap = decodeBoundedDrawable(appContext, drawableRes, maxDimPx = 1440) ?: return@runCatching null
                pruneStaleExports(appContext)
                val file = File(exportsDir(appContext), "raqeem_wallpaper_$drawableRes.jpg")
                try {
                    FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.JPEG, 88, it) }
                } finally {
                    if (!bitmap.isRecycled) bitmap.recycle()
                }
                FileProvider.getUriForFile(appContext, "${appContext.packageName}.fileprovider", file)
            }.getOrNull() ?: return@launch

            withContext(Dispatchers.Main) {
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "image/jpeg"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                startChooserSafe(context, intent, "مشاركة $titleAr")
            }
        }
    }
}
