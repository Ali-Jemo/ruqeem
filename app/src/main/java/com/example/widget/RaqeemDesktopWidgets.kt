package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.os.Build
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.local.DailyFardLogEntity
import com.example.data.local.RaqeemDatabase
import com.example.data.local.SettingsDataStore
import com.example.domain.CalculationMethod
import com.example.domain.DesktopWidgetStyleConfig
import com.example.domain.DesktopWidgetTheme
import com.example.domain.HijriCalendarEngine
import com.example.domain.PrayerName
import com.example.domain.PrayerTimeCalculator
import com.example.domain.RaqeemBlockCatalog
import com.example.domain.UserSettings
import com.example.domain.formatMinutes12hAr
import com.example.domain.toArabicDigits
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

private val widgetScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

private val widgetVerses = listOf(
    "أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ" to "سورة الرعد • ٢٨",
    "فَإِنَّ مَعَ الْعُسْرِ يُسْراً ۝ إِنَّ مَعَ الْعُسْرِ يُسْراً" to "سورة الشرح • ٥-٦",
    "وَمَن يَتَوَكَّلْ عَلَى اللَّهِ فَهُوَ حَسْبُهُ" to "سورة الطلاق • ٣",
    "وَقُل رَّبِّ زِدْنِي عِلْماً" to "سورة طه • ١١٤",
    "إِنَّ اللَّهَ مَعَ الصَّابِرِينَ" to "سورة البقرة • ١٥٣",
    "فَاذْكُرُونِي أَذْكُرْكُمْ وَاشْكُرُوا لِي وَلَا تَكْفُرُونِ" to "سورة البقرة • ١٥٢"
)

private data class WidgetColorSpec(
    val bgStart: Int,
    val bgEnd: Int,
    val borderColor: Int,
    val primaryText: Int,
    val secondaryText: Int,
    val accentText: Int,
    val opacity: Float
)

private fun blendRgb(base: Int, target: Int, fraction: Float): Int {
    val inv = 1f - fraction
    val r = (Color.red(base) * inv + Color.red(target) * fraction).roundToInt().coerceIn(0, 255)
    val g = (Color.green(base) * inv + Color.green(target) * fraction).roundToInt().coerceIn(0, 255)
    val b = (Color.blue(base) * inv + Color.blue(target) * fraction).roundToInt().coerceIn(0, 255)
    return Color.rgb(r, g, b)
}

private fun colorSpecFor(
    theme: DesktopWidgetTheme,
    style: DesktopWidgetStyleConfig?
): WidgetColorSpec {
    val base = when (theme) {
        DesktopWidgetTheme.OBSIDIAN_GLASS -> WidgetColorSpec(
            bgStart = Color.parseColor("#0D1115"),
            bgEnd = Color.parseColor("#171D22"),
            borderColor = Color.parseColor("#44FFFFFF"),
            primaryText = Color.parseColor("#F1F4F6"),
            secondaryText = Color.parseColor("#9BA6B0"),
            accentText = Color.parseColor("#2DD49A"),
            opacity = 0.92f
        )
        DesktopWidgetTheme.EMERALD_AURA -> WidgetColorSpec(
            bgStart = Color.parseColor("#08241E"),
            bgEnd = Color.parseColor("#124337"),
            borderColor = Color.parseColor("#55E8C06A"),
            primaryText = Color.parseColor("#F3F7F5"),
            secondaryText = Color.parseColor("#A5C5BB"),
            accentText = Color.parseColor("#E8C06A"),
            opacity = 0.94f
        )
        DesktopWidgetTheme.LIGHT_MARBLE -> WidgetColorSpec(
            bgStart = Color.parseColor("#FFFFFF"),
            bgEnd = Color.parseColor("#F2F8F5"),
            borderColor = Color.parseColor("#380A7A59"),
            primaryText = Color.parseColor("#0F1B17"),
            secondaryText = Color.parseColor("#5A6D66"),
            accentText = Color.parseColor("#0A7A59"),
            opacity = 0.96f
        )
        DesktopWidgetTheme.TWILIGHT_AMBER -> WidgetColorSpec(
            bgStart = Color.parseColor("#121B29"),
            bgEnd = Color.parseColor("#3A262F"),
            borderColor = Color.parseColor("#55F3BA69"),
            primaryText = Color.parseColor("#F8F3EC"),
            secondaryText = Color.parseColor("#C2B5AD"),
            accentText = Color.parseColor("#F3BA69"),
            opacity = 0.94f
        )
    }

    if (style == null) return base
    val accentInt = style.accentHex?.toInt() ?: base.accentText
    val tintInt = style.bgTintHex?.toInt()
    val resolvedStart = if (tintInt != null) blendRgb(base.bgStart, tintInt, 0.72f) else base.bgStart
    val resolvedEnd = if (tintInt != null) blendRgb(base.bgEnd, tintInt, 0.50f) else base.bgEnd
    val resolvedBorder = if (style.accentHex != null) {
        Color.argb(125, Color.red(accentInt), Color.green(accentInt), Color.blue(accentInt))
    } else {
        base.borderColor
    }
    return base.copy(
        bgStart = resolvedStart,
        bgEnd = resolvedEnd,
        borderColor = resolvedBorder,
        accentText = accentInt,
        opacity = style.opacity.coerceIn(0.25f, 1.0f)
    )
}

private fun buildWidgetBgBitmap(spec: WidgetColorSpec): Bitmap {
    val w = 360
    val h = 190
    val radius = 34f
    val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val alphaInt = (spec.opacity.coerceIn(0.25f, 1.0f) * 255f).roundToInt().coerceIn(60, 255)
    val endAlpha = (alphaInt * 0.95f).roundToInt().coerceIn(55, 255)

    val startArgb = Color.argb(alphaInt, Color.red(spec.bgStart), Color.green(spec.bgStart), Color.blue(spec.bgStart))
    val endArgb = Color.argb(endAlpha, Color.red(spec.bgEnd), Color.green(spec.bgEnd), Color.blue(spec.bgEnd))

    val rect = RectF(1.5f, 1.5f, w - 1.5f, h - 1.5f)
    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = LinearGradient(0f, 0f, w.toFloat(), h.toFloat(), startArgb, endArgb, Shader.TileMode.CLAMP)
    }
    canvas.drawRoundRect(rect, radius, radius, fillPaint)

    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.2f
        color = spec.borderColor
    }
    canvas.drawRoundRect(rect, radius, radius, borderPaint)
    return bitmap
}

private fun todayDateKey(): String {
    val cal = Calendar.getInstance()
    return String.format(
        Locale.US,
        "%04d-%02d-%02d",
        cal.get(Calendar.YEAR),
        cal.get(Calendar.MONTH) + 1,
        cal.get(Calendar.DAY_OF_MONTH)
    )
}

private fun openAppPendingIntent(context: Context, requestCode: Int): PendingIntent {
    val intent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }
    return PendingIntent.getActivity(
        context,
        requestCode,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
}

// 1. PRAYER TIMES & 5-PRAYER STRIP WIDGET
class RaqeemPrayerWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val pendingResult = goAsync()
        widgetScope.launch {
            try {
                updateWidgets(context, appWidgetManager, appWidgetIds)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        suspend fun updateWidgets(
            context: Context,
            manager: AppWidgetManager,
            ids: IntArray,
            preloadedSettings: UserSettings? = null
        ) {
            if (ids.isEmpty()) return
            val settings = preloadedSettings
                ?: runCatching { SettingsDataStore(context).settingsFlow.first() }.getOrNull()
            val theme = settings?.desktopWidgetTheme ?: DesktopWidgetTheme.LIGHT_MARBLE
            val style = settings?.desktopWidgetStyles?.get(DesktopWidgetType.PRAYER.id)
            val spec = colorSpecFor(theme, style)
            val bgBitmap = buildWidgetBgBitmap(spec)
            val now = Calendar.getInstance()
            val lat = settings?.latitude ?: 32.6160
            val lon = settings?.longitude ?: 44.0249
            val tz = settings?.timeZoneOffsetHours ?: 3.0
            val method = settings?.calculationMethod ?: CalculationMethod.JAFARI
            val hijriOffset = settings?.hijriOffsetDays ?: 0
            val cityName = settings?.cityNameAr ?: "كربلاء المقدسة"

            val timings = PrayerTimeCalculator.calculateForDate(now, lat, lon, tz, method)
            val (nextPrayer, _, _) = PrayerTimeCalculator.nextPrayerInfo(now, timings)
            val nextTimeText = formatMinutes12hAr(timings.minutesFor(nextPrayer))
            val hijri = HijriCalendarEngine.fromGregorian(now, hijriOffset)
            val openPi = openAppPendingIntent(context, 401)

            val cols = listOf(
                Triple(PrayerName.FAJR, R.id.widget_p_fajr_lbl, R.id.widget_p_fajr_val),
                Triple(PrayerName.DHUHR, R.id.widget_p_dhuhr_lbl, R.id.widget_p_dhuhr_val),
                Triple(PrayerName.ASR, R.id.widget_p_asr_lbl, R.id.widget_p_asr_val),
                Triple(PrayerName.MAGHRIB, R.id.widget_p_maghrib_lbl, R.id.widget_p_maghrib_val),
                Triple(PrayerName.ISHA, R.id.widget_p_isha_lbl, R.id.widget_p_isha_val)
            )

            ids.forEach { widgetId ->
                val views = RemoteViews(context.packageName, R.layout.widget_raqeem_prayer).apply {
                    setImageViewBitmap(R.id.widget_bg_image, bgBitmap)
                    setTextViewText(R.id.widget_prayer_city, cityName)
                    setTextColor(R.id.widget_prayer_city, spec.accentText)
                    setTextViewText(R.id.widget_prayer_hijri, hijri.shortAr())
                    setTextColor(R.id.widget_prayer_hijri, spec.secondaryText)
                    setTextViewText(R.id.widget_prayer_next_label, "صلاة ${nextPrayer.titleAr} القادمة")
                    setTextColor(R.id.widget_prayer_next_label, spec.primaryText)
                    setTextViewText(R.id.widget_prayer_next_time, nextTimeText)
                    setTextColor(R.id.widget_prayer_next_time, spec.accentText)

                    cols.forEach { (prayer, lblId, valId) ->
                        val isNext = prayer == nextPrayer
                        setTextViewText(valId, formatMinutes12hAr(timings.minutesFor(prayer)).substringBefore(" "))
                        setTextColor(lblId, if (isNext) spec.accentText else spec.secondaryText)
                        setTextColor(valId, if (isNext) spec.accentText else spec.primaryText)
                    }

                    setOnClickPendingIntent(R.id.widget_prayer_root, openPi)
                }
                manager.updateAppWidget(widgetId, views)
            }
        }
    }
}

// 2. DAILY AYAH WIDGET
class RaqeemAyahWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val pendingResult = goAsync()
        widgetScope.launch {
            try {
                updateWidgets(context, appWidgetManager, appWidgetIds)
            } finally {
                pendingResult.finish()
            }
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_NEXT_AYAH) {
            val pendingResult = goAsync()
            widgetScope.launch {
                try {
                    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    val nextIdx = (prefs.getInt(KEY_AYAH_INDEX, 0) + 1) % widgetVerses.size
                    prefs.edit().putInt(KEY_AYAH_INDEX, nextIdx).apply()
                    val manager = AppWidgetManager.getInstance(context)
                    val ids = manager.getAppWidgetIds(ComponentName(context, RaqeemAyahWidgetProvider::class.java))
                    updateWidgets(context, manager, ids)
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }

    companion object {
        private const val ACTION_NEXT_AYAH = "com.example.widget.ACTION_NEXT_AYAH"
        private const val PREFS_NAME = "raqeem_widget_prefs"
        private const val KEY_AYAH_INDEX = "ayah_index"

        suspend fun updateWidgets(
            context: Context,
            manager: AppWidgetManager,
            ids: IntArray,
            preloadedSettings: UserSettings? = null
        ) {
            if (ids.isEmpty()) return
            val settings = preloadedSettings
                ?: runCatching { SettingsDataStore(context).settingsFlow.first() }.getOrNull()
            val theme = settings?.desktopWidgetTheme ?: DesktopWidgetTheme.LIGHT_MARBLE
            val style = settings?.desktopWidgetStyles?.get(DesktopWidgetType.AYAH.id)
            val spec = colorSpecFor(theme, style)
            val bgBitmap = buildWidgetBgBitmap(spec)

            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val defaultIdx = Calendar.getInstance().get(Calendar.DAY_OF_YEAR) % widgetVerses.size
            val idx = prefs.getInt(KEY_AYAH_INDEX, defaultIdx) % widgetVerses.size
            val verse = widgetVerses[idx]

            val nextIntent = Intent(context, RaqeemAyahWidgetProvider::class.java).apply { action = ACTION_NEXT_AYAH }
            val nextPi = PendingIntent.getBroadcast(context, 402, nextIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            val openPi = openAppPendingIntent(context, 403)

            ids.forEach { widgetId ->
                val views = RemoteViews(context.packageName, R.layout.widget_raqeem_ayah).apply {
                    setImageViewBitmap(R.id.widget_bg_image, bgBitmap)
                    setTextColor(R.id.widget_ayah_title, spec.accentText)
                    setTextColor(R.id.widget_ayah_next_btn, spec.accentText)
                    setTextViewText(R.id.widget_ayah_text, "﴿ ${verse.first} ﴾")
                    setTextColor(R.id.widget_ayah_text, spec.primaryText)
                    setTextViewText(R.id.widget_ayah_ref, verse.second)
                    setTextColor(R.id.widget_ayah_ref, spec.secondaryText)
                    setOnClickPendingIntent(R.id.widget_ayah_next_btn, nextPi)
                    setOnClickPendingIntent(R.id.widget_ayah_root, openPi)
                }
                manager.updateAppWidget(widgetId, views)
            }
        }
    }
}

// 3. INTERACTIVE DESKTOP TASBEEH WIDGET
class RaqeemTasbeehWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val pendingResult = goAsync()
        widgetScope.launch {
            try {
                updateWidgets(context, appWidgetManager, appWidgetIds)
            } finally {
                pendingResult.finish()
            }
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val action = intent.action ?: return
        if (action == ACTION_INCREMENT_TASBEEH || action == ACTION_RESET_TASBEEH) {
            val pendingResult = goAsync()
            widgetScope.launch {
                try {
                    val store = SettingsDataStore(context)
                    if (action == ACTION_INCREMENT_TASBEEH) store.incrementDailyTasbeeh(1) else store.resetDailyTasbeeh()
                    val manager = AppWidgetManager.getInstance(context)
                    val ids = manager.getAppWidgetIds(ComponentName(context, RaqeemTasbeehWidgetProvider::class.java))
                    updateWidgets(context, manager, ids)
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }

    companion object {
        private const val ACTION_INCREMENT_TASBEEH = "com.example.widget.ACTION_INCREMENT_TASBEEH"
        private const val ACTION_RESET_TASBEEH = "com.example.widget.ACTION_RESET_TASBEEH"

        suspend fun updateWidgets(
            context: Context,
            manager: AppWidgetManager,
            ids: IntArray,
            preloadedSettings: UserSettings? = null
        ) {
            if (ids.isEmpty()) return
            val settings = preloadedSettings
                ?: runCatching { SettingsDataStore(context).settingsFlow.first() }.getOrNull()
            val count = settings?.dailyTasbeehTotal ?: 0
            val style = settings?.desktopWidgetStyles?.get(DesktopWidgetType.TASBEEH.id)
            val spec = colorSpecFor(settings?.desktopWidgetTheme ?: DesktopWidgetTheme.LIGHT_MARBLE, style)
            val bgBitmap = buildWidgetBgBitmap(spec)
            val cyclePos = count % 33
            val phrase = when ((count / 33) % 3) {
                0 -> "سبحان الله"
                1 -> "الحمد لله"
                else -> "الله أكبر"
            }

            val tapPi = PendingIntent.getBroadcast(
                context, 404,
                Intent(context, RaqeemTasbeehWidgetProvider::class.java).apply { action = ACTION_INCREMENT_TASBEEH },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val resetPi = PendingIntent.getBroadcast(
                context, 405,
                Intent(context, RaqeemTasbeehWidgetProvider::class.java).apply { action = ACTION_RESET_TASBEEH },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val openPi = openAppPendingIntent(context, 406)

            ids.forEach { widgetId ->
                val views = RemoteViews(context.packageName, R.layout.widget_raqeem_tasbeeh).apply {
                    setImageViewBitmap(R.id.widget_bg_image, bgBitmap)
                    setTextViewText(R.id.widget_tasbeeh_phrase, phrase)
                    setTextColor(R.id.widget_tasbeeh_phrase, spec.accentText)
                    setTextColor(R.id.widget_tasbeeh_reset_btn, spec.secondaryText)
                    setTextViewText(R.id.widget_tasbeeh_count, toArabicDigits(count))
                    setTextColor(R.id.widget_tasbeeh_count, spec.primaryText)
                    setTextViewText(R.id.widget_tasbeeh_cycle, "الدورة الحالية ${toArabicDigits(cyclePos)} / ٣٣")
                    setTextColor(R.id.widget_tasbeeh_cycle, spec.secondaryText)
                    setTextColor(R.id.widget_tasbeeh_tap_btn, spec.accentText)
                    setOnClickPendingIntent(R.id.widget_tasbeeh_tap_btn, tapPi)
                    setOnClickPendingIntent(R.id.widget_tasbeeh_reset_btn, resetPi)
                    setOnClickPendingIntent(R.id.widget_tasbeeh_root, openPi)
                }
                manager.updateAppWidget(widgetId, views)
            }
        }
    }
}

// 4. INTERACTIVE FARAIDI 5-PRAYER DESKTOP CHECKLIST WIDGET
class RaqeemFaraidiWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val pendingResult = goAsync()
        widgetScope.launch {
            try {
                updateWidgets(context, appWidgetManager, appWidgetIds)
            } finally {
                pendingResult.finish()
            }
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_TOGGLE_FARD) {
            val prayerKey = intent.getStringExtra(EXTRA_PRAYER_KEY) ?: return
            val pendingResult = goAsync()
            widgetScope.launch {
                try {
                    val dao = RaqeemDatabase.getInstance(context).raqeemDao()
                    val key = todayDateKey()
                    val current = dao.observeDailyFard(key).first() ?: DailyFardLogEntity(dateKey = key)
                    val updated = when (prayerKey) {
                        PrayerName.FAJR.key -> current.copy(fajrDone = !current.fajrDone)
                        PrayerName.DHUHR.key -> current.copy(dhuhrDone = !current.dhuhrDone)
                        PrayerName.ASR.key -> current.copy(asrDone = !current.asrDone)
                        PrayerName.MAGHRIB.key -> current.copy(maghribDone = !current.maghribDone)
                        PrayerName.ISHA.key -> current.copy(ishaDone = !current.ishaDone)
                        else -> current
                    }
                    dao.upsertDailyFard(updated)
                    val manager = AppWidgetManager.getInstance(context)
                    val ids = manager.getAppWidgetIds(ComponentName(context, RaqeemFaraidiWidgetProvider::class.java))
                    updateWidgets(context, manager, ids)
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }

    companion object {
        private const val ACTION_TOGGLE_FARD = "com.example.widget.ACTION_TOGGLE_FARD"
        private const val EXTRA_PRAYER_KEY = "extra_prayer_key"

        suspend fun updateWidgets(
            context: Context,
            manager: AppWidgetManager,
            ids: IntArray,
            preloadedSettings: UserSettings? = null
        ) {
            if (ids.isEmpty()) return
            val settings = preloadedSettings
                ?: runCatching { SettingsDataStore(context).settingsFlow.first() }.getOrNull()
            val theme = settings?.desktopWidgetTheme ?: DesktopWidgetTheme.LIGHT_MARBLE
            val style = settings?.desktopWidgetStyles?.get(DesktopWidgetType.FARAIDI.id)
            val spec = colorSpecFor(theme, style)
            val bgBitmap = buildWidgetBgBitmap(spec)
            val dao = RaqeemDatabase.getInstance(context).raqeemDao()
            val key = todayDateKey()
            val log = runCatching { dao.observeDailyFard(key).first() }.getOrNull() ?: DailyFardLogEntity(dateKey = key)

            val entries = listOf(
                Triple(PrayerName.FAJR, log.fajrDone, Triple(R.id.widget_fard_fajr_box, R.id.widget_fard_fajr_circle, R.id.widget_fard_fajr_lbl)),
                Triple(PrayerName.DHUHR, log.dhuhrDone, Triple(R.id.widget_fard_dhuhr_box, R.id.widget_fard_dhuhr_circle, R.id.widget_fard_dhuhr_lbl)),
                Triple(PrayerName.ASR, log.asrDone, Triple(R.id.widget_fard_asr_box, R.id.widget_fard_asr_circle, R.id.widget_fard_asr_lbl)),
                Triple(PrayerName.MAGHRIB, log.maghribDone, Triple(R.id.widget_fard_maghrib_box, R.id.widget_fard_maghrib_circle, R.id.widget_fard_maghrib_lbl)),
                Triple(PrayerName.ISHA, log.ishaDone, Triple(R.id.widget_fard_isha_box, R.id.widget_fard_isha_circle, R.id.widget_fard_isha_lbl))
            )
            val doneCount = entries.count { it.second }
            val openPi = openAppPendingIntent(context, 410)

            ids.forEach { widgetId ->
                val views = RemoteViews(context.packageName, R.layout.widget_raqeem_faraidi).apply {
                    setImageViewBitmap(R.id.widget_bg_image, bgBitmap)
                    setTextColor(R.id.widget_faraidi_title, spec.primaryText)
                    setTextViewText(R.id.widget_faraidi_summary, "${toArabicDigits(doneCount)} / ٥")
                    setTextColor(R.id.widget_faraidi_summary, spec.accentText)
                    setOnClickPendingIntent(R.id.widget_faraidi_root, openPi)

                    entries.forEachIndexed { idx, (prayer, isDone, viewIds) ->
                        val (boxId, circleId, lblId) = viewIds
                        setInt(
                            circleId,
                            "setBackgroundResource",
                            if (isDone) R.drawable.bg_widget_circle_active else R.drawable.bg_widget_circle_idle
                        )
                        setTextViewText(circleId, if (isDone) "✓" else "○")
                        setTextColor(circleId, if (isDone) spec.accentText else spec.secondaryText)
                        setTextColor(lblId, if (isDone) spec.primaryText else spec.secondaryText)

                        val toggleIntent = Intent(context, RaqeemFaraidiWidgetProvider::class.java).apply {
                            action = ACTION_TOGGLE_FARD
                            putExtra(EXTRA_PRAYER_KEY, prayer.key)
                        }
                        val pi = PendingIntent.getBroadcast(
                            context,
                            420 + idx,
                            toggleIntent,
                            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                        )
                        setOnClickPendingIntent(boxId, pi)
                    }
                }
                manager.updateAppWidget(widgetId, views)
            }
        }
    }
}

// 5. HIJRI CALENDAR & NAHJ AL-BALAGHA WISDOM WIDGET
class RaqeemHijriWisdomWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val pendingResult = goAsync()
        widgetScope.launch {
            try {
                updateWidgets(context, appWidgetManager, appWidgetIds)
            } finally {
                pendingResult.finish()
            }
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_NEXT_WISDOM) {
            val pendingResult = goAsync()
            widgetScope.launch {
                try {
                    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    val list = RaqeemBlockCatalog.imamAliWisdoms
                    val nextIdx = (prefs.getInt(KEY_WISDOM_INDEX, 0) + 1) % list.size
                    prefs.edit().putInt(KEY_WISDOM_INDEX, nextIdx).apply()
                    val manager = AppWidgetManager.getInstance(context)
                    val ids = manager.getAppWidgetIds(ComponentName(context, RaqeemHijriWisdomWidgetProvider::class.java))
                    updateWidgets(context, manager, ids)
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }

    companion object {
        private const val ACTION_NEXT_WISDOM = "com.example.widget.ACTION_NEXT_WISDOM"
        private const val PREFS_NAME = "raqeem_widget_prefs"
        private const val KEY_WISDOM_INDEX = "wisdom_index"

        suspend fun updateWidgets(
            context: Context,
            manager: AppWidgetManager,
            ids: IntArray,
            preloadedSettings: UserSettings? = null
        ) {
            if (ids.isEmpty()) return
            val settings = preloadedSettings
                ?: runCatching { SettingsDataStore(context).settingsFlow.first() }.getOrNull()
            val style = settings?.desktopWidgetStyles?.get(DesktopWidgetType.HIJRI_WISDOM.id)
            val spec = colorSpecFor(settings?.desktopWidgetTheme ?: DesktopWidgetTheme.LIGHT_MARBLE, style)
            val bgBitmap = buildWidgetBgBitmap(spec)
            val hijri = HijriCalendarEngine.fromGregorian(Calendar.getInstance(), settings?.hijriOffsetDays ?: 0)
            val wisdoms = RaqeemBlockCatalog.imamAliWisdoms
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val defaultIdx = Calendar.getInstance().get(Calendar.DAY_OF_YEAR) % wisdoms.size
            val idx = prefs.getInt(KEY_WISDOM_INDEX, defaultIdx) % wisdoms.size
            val wisdom = wisdoms[idx]

            val nextPi = PendingIntent.getBroadcast(
                context, 430,
                Intent(context, RaqeemHijriWisdomWidgetProvider::class.java).apply { action = ACTION_NEXT_WISDOM },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val openPi = openAppPendingIntent(context, 431)

            ids.forEach { widgetId ->
                val views = RemoteViews(context.packageName, R.layout.widget_raqeem_hijri_wisdom).apply {
                    setImageViewBitmap(R.id.widget_bg_image, bgBitmap)
                    setTextViewText(R.id.widget_hijri_day_num, toArabicDigits(hijri.day))
                    setTextColor(R.id.widget_hijri_day_num, spec.accentText)
                    setTextViewText(R.id.widget_hijri_month, hijri.monthNameAr)
                    setTextColor(R.id.widget_hijri_month, spec.primaryText)
                    setTextViewText(R.id.widget_hijri_year, "${toArabicDigits(hijri.year)} هـ")
                    setTextColor(R.id.widget_hijri_year, spec.secondaryText)
                    setTextColor(R.id.widget_wisdom_badge, spec.accentText)
                    setTextColor(R.id.widget_wisdom_next_btn, spec.accentText)
                    setTextViewText(R.id.widget_wisdom_text, "«${wisdom.first}»")
                    setTextColor(R.id.widget_wisdom_text, spec.primaryText)
                    setTextViewText(R.id.widget_wisdom_ref, wisdom.second)
                    setTextColor(R.id.widget_wisdom_ref, spec.secondaryText)
                    setOnClickPendingIntent(R.id.widget_wisdom_next_btn, nextPi)
                    setOnClickPendingIntent(R.id.widget_hijri_root, openPi)
                }
                manager.updateAppWidget(widgetId, views)
            }
        }
    }
}

enum class DesktopWidgetType(
    val id: String,
    val titleAr: String,
    val subtitleAr: String,
    val sizeBadge: String,
    val isInteractive: Boolean,
    val providerClass: Class<out AppWidgetProvider>
) {
    PRAYER(
        id = "desktop_prayer",
        titleAr = "أوقات الصلاة الخمسة",
        subtitleAr = "الصلاة القادمة وجدول الصلوات الخمس والتاريخ الهجري على شاشة هاتفك.",
        sizeBadge = "٤ × ٢",
        isInteractive = false,
        providerClass = RaqeemPrayerWidgetProvider::class.java
    ),
    TASBEEH(
        id = "desktop_tasbeeh",
        titleAr = "المسبحة التفاعلية",
        subtitleAr = "سبّح مباشرة من شاشة الهاتف الرئيسية بلمسة واحدة مع مزامنة فورية.",
        sizeBadge = "٣ × ٢",
        isInteractive = true,
        providerClass = RaqeemTasbeehWidgetProvider::class.java
    ),
    FARAIDI(
        id = "desktop_faraidi",
        titleAr = "فرائضي اليوم التفاعلي",
        subtitleAr = "أشّر على صلواتك الخمس مباشرة من سطح المكتب دون فتح التطبيق.",
        sizeBadge = "٤ × ٢",
        isInteractive = true,
        providerClass = RaqeemFaraidiWidgetProvider::class.java
    ),
    AYAH(
        id = "desktop_ayah",
        titleAr = "آية اليوم القرآنية",
        subtitleAr = "آية قرآنية هادئة على سطح مكتبك مع زر فوري لتبديل الآية.",
        sizeBadge = "٤ × ٢",
        isInteractive = true,
        providerClass = RaqeemAyahWidgetProvider::class.java
    ),
    HIJRI_WISDOM(
        id = "desktop_hijri_wisdom",
        titleAr = "الهجري وحكمة نهج البلاغة",
        subtitleAr = "بطاقة اليوم الهجري مع حكمة متجددة يومياً من نهج البلاغة.",
        sizeBadge = "٤ × ٢",
        isInteractive = true,
        providerClass = RaqeemHijriWisdomWidgetProvider::class.java
    )
}

object RaqeemWidgetUpdater {

    fun refreshAll(context: Context, preloadedSettings: UserSettings? = null) {
        val appContext = context.applicationContext
        widgetScope.launch {
            val manager = AppWidgetManager.getInstance(appContext)

            val prayerIds = manager.getAppWidgetIds(ComponentName(appContext, RaqeemPrayerWidgetProvider::class.java))
            val ayahIds = manager.getAppWidgetIds(ComponentName(appContext, RaqeemAyahWidgetProvider::class.java))
            val tasbeehIds = manager.getAppWidgetIds(ComponentName(appContext, RaqeemTasbeehWidgetProvider::class.java))
            val faraidiIds = manager.getAppWidgetIds(ComponentName(appContext, RaqeemFaraidiWidgetProvider::class.java))
            val hijriIds = manager.getAppWidgetIds(ComponentName(appContext, RaqeemHijriWisdomWidgetProvider::class.java))

            // Zero I/O fast-path when no desktop widgets are pinned on the launcher
            if (prayerIds.isEmpty() && ayahIds.isEmpty() && tasbeehIds.isEmpty() && faraidiIds.isEmpty() && hijriIds.isEmpty()) {
                return@launch
            }

            val resolvedSettings = preloadedSettings
                ?: runCatching { SettingsDataStore(appContext).settingsFlow.first() }.getOrNull()

            if (prayerIds.isNotEmpty()) RaqeemPrayerWidgetProvider.updateWidgets(appContext, manager, prayerIds, resolvedSettings)
            if (ayahIds.isNotEmpty()) RaqeemAyahWidgetProvider.updateWidgets(appContext, manager, ayahIds, resolvedSettings)
            if (tasbeehIds.isNotEmpty()) RaqeemTasbeehWidgetProvider.updateWidgets(appContext, manager, tasbeehIds, resolvedSettings)
            if (faraidiIds.isNotEmpty()) RaqeemFaraidiWidgetProvider.updateWidgets(appContext, manager, faraidiIds, resolvedSettings)
            if (hijriIds.isNotEmpty()) RaqeemHijriWisdomWidgetProvider.updateWidgets(appContext, manager, hijriIds, resolvedSettings)
        }
    }

    fun requestPinToHomeScreen(context: Context, widgetType: DesktopWidgetType): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
        val appWidgetManager = AppWidgetManager.getInstance(context)
        if (!appWidgetManager.isRequestPinAppWidgetSupported) return false
        val provider = ComponentName(context, widgetType.providerClass)
        return runCatching {
            appWidgetManager.requestPinAppWidget(provider, null, null)
        }.getOrDefault(false)
    }
}
