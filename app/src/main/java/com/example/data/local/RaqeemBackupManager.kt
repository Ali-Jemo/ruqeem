package com.example.data.local

import androidx.compose.runtime.Immutable
import com.example.BuildConfig
import com.example.domain.AudioStudioPreferences
import com.example.domain.CalculationMethod
import com.example.domain.DesktopWidgetTheme
import com.example.domain.HomeBackdropStyle
import com.example.domain.QuranReciter
import com.example.domain.RaqeemBlockCatalog
import com.example.domain.UiSurfaceStyle
import com.example.domain.UserSettings
import com.example.ui.theme.PaletteStyle
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

@Immutable
data class RaqeemBackupSummary(
    val formatVersion: Int,
    val appVersion: String,
    val exportedAtMillis: Long,
    val cityNameAr: String,
    val bookmarksCount: Int,
    val favoriteDuasCount: Int,
    val favoriteAdhkarCount: Int,
    val completedKhatmahJuz: Int,
    val personalAdhkarCount: Int,
    val customTasbeehCount: Int,
    val dailyFardDaysCount: Int,
    val audioFavoritesCount: Int
)

/**
 * 100% offline, zero-permission JSON Backup & Restore engine for Raqeem.
 * Uses Android's Storage Access Framework (CreateDocument / OpenDocument) from the UI
 * and serializes all UserSettings, Room user tables, and Audio Studio favorites.
 */
object RaqeemBackupManager {

    private const val BACKUP_FORMAT_ID = "raqeem_local_backup"
    private const val BACKUP_VERSION = 1

    suspend fun exportBackupJson(
        settings: UserSettings,
        dao: RaqeemDao,
        audioPrefs: AudioStudioPreferences
    ): String = withContext(Dispatchers.IO) {
        val bookmarks = dao.getBookmarksSnapshot()
        val favDuas = dao.getFavoriteDuaIdsSnapshot()
        val favAdhkar = dao.getFavoriteDhikrIdsSnapshot()
        val customTasbeeh = dao.getCustomTasbeehSnapshot()
        val khatmah = dao.getKhatmahJuzSnapshot()
        val personalAdhkar = dao.getPersonalAdhkarSnapshot()
        val dailyFards = dao.getAllDailyFardSnapshot()
        val qada = dao.getQadaDebtSnapshot()

        val root = JSONObject().apply {
            put("format", BACKUP_FORMAT_ID)
            put("version", BACKUP_VERSION)
            put("appVersion", BuildConfig.VERSION_NAME)
            put("exportedAtMillis", System.currentTimeMillis())

            put("settings", JSONObject().apply {
                put("cityId", settings.cityId)
                put("cityNameAr", settings.cityNameAr)
                put("latitude", settings.latitude)
                put("longitude", settings.longitude)
                put("timeZoneOffsetHours", settings.timeZoneOffsetHours)
                put("calculationMethod", settings.calculationMethod.id)
                put("hijriOffsetDays", settings.hijriOffsetDays)
                put("adhanFajr", settings.adhanFajr)
                put("adhanDhuhr", settings.adhanDhuhr)
                put("adhanAsr", settings.adhanAsr)
                put("adhanMaghrib", settings.adhanMaghrib)
                put("adhanIsha", settings.adhanIsha)
                put("selectedMuezzinId", settings.selectedMuezzinId)
                put("selectedReciter", settings.selectedReciter.id)
                put("lastReadSurah", settings.lastReadSurah)
                put("lastReadAyah", settings.lastReadAyah)
                put("quranFontSizeSp", settings.quranFontSizeSp.toDouble())
                put("duaFontSizeSp", settings.duaFontSizeSp.toDouble())
                put("themeMode", settings.themeMode.name)
                put("paletteStyle", settings.paletteStyle.name)
                put("uiSurfaceStyle", settings.uiSurfaceStyle.id)
                put("autoUpdateLocation", settings.autoUpdateLocation)
                put("fatihaParticipations", settings.fatihaParticipations)
                put("dailyTasbeehTotal", settings.dailyTasbeehTotal)
                put("savedWalkSteps", settings.savedWalkSteps)
                put("backdropStyle", settings.backdropStyle.id)
                put("homeBlocksJson", RaqeemBlockCatalog.encodeLayout(settings.homeBlocks))
                put("customBlocksJson", RaqeemBlockCatalog.encodeCustomPlugins(settings.customBlocks))
                put("salawatTotal", settings.salawatTotal)
                put("desktopWidgetTheme", settings.desktopWidgetTheme.id)
                put("desktopWidgetStylesJson", RaqeemBlockCatalog.encodeDesktopStyles(settings.desktopWidgetStyles))
                put("keepScreenOnWhileReading", settings.keepScreenOnWhileReading)
                put("hapticsEnabled", settings.hapticsEnabled)
                put("showPrayerSeconds", settings.showPrayerSeconds)
                put("mushafPaperThemeId", settings.mushafPaperThemeId)
                put("duaPaperStyleId", settings.duaPaperStyleId)
                put("activeTasbeehPresetId", settings.activeTasbeehPresetId)
                put("activeTasbeehCount", settings.activeTasbeehCount)
                put("activeZahraStage", settings.activeZahraStage)
                put("customRakaatPrayersJson", settings.customRakaatPrayersJson)
                put("smartHomeOrderingEnabled", settings.smartHomeOrderingEnabled)
                put("homeUsageProfileJson", settings.homeUsageProfile.encodeJson())
            })

            put("bookmarks", JSONArray().apply {
                bookmarks.forEach { b ->
                    put(JSONObject().apply {
                        put("surahNumber", b.surahNumber)
                        put("surahNameAr", b.surahNameAr)
                        put("ayahNumber", b.ayahNumber)
                        put("ayahPreview", b.ayahPreview)
                        put("createdAt", b.createdAt)
                    })
                }
            })

            put("favoriteDuas", JSONArray(favDuas))
            put("favoriteAdhkar", JSONArray(favAdhkar))
            put("audioFavorites", JSONArray(audioPrefs.favoriteTrackIds.toList()))

            put("customTasbeeh", JSONArray().apply {
                customTasbeeh.forEach { t ->
                    put(JSONObject().apply {
                        put("titleAr", t.titleAr)
                        put("phraseAr", t.phraseAr)
                        put("targetCount", t.targetCount)
                        put("currentCount", t.currentCount)
                    })
                }
            })

            put("khatmahJuz", JSONArray().apply {
                khatmah.filter { it.isCompleted }.forEach { k ->
                    put(JSONObject().apply {
                        put("juzNumber", k.juzNumber)
                        put("isCompleted", k.isCompleted)
                        put("updatedAt", k.updatedAt)
                    })
                }
            })

            put("personalAdhkar", JSONArray().apply {
                personalAdhkar.forEach { p ->
                    put(JSONObject().apply {
                        put("titleAr", p.titleAr)
                        put("textAr", p.textAr)
                        put("targetCount", p.targetCount)
                        put("currentCount", p.currentCount)
                        put("createdAt", p.createdAt)
                    })
                }
            })

            put("dailyFardLogs", JSONArray().apply {
                dailyFards.forEach { f ->
                    put(JSONObject().apply {
                        put("dateKey", f.dateKey)
                        put("fajrDone", f.fajrDone)
                        put("dhuhrDone", f.dhuhrDone)
                        put("asrDone", f.asrDone)
                        put("maghribDone", f.maghribDone)
                        put("ishaDone", f.ishaDone)
                    })
                }
            })

            if (qada != null) {
                put("qadaDebt", JSONObject().apply {
                    put("fajrMissed", qada.fajrMissed)
                    put("dhuhrMissed", qada.dhuhrMissed)
                    put("asrMissed", qada.asrMissed)
                    put("maghribMissed", qada.maghribMissed)
                    put("ishaMissed", qada.ishaMissed)
                    put("fastingMissed", qada.fastingMissed)
                })
            }
        }
        root.toString(2)
    }

    suspend fun inspectBackupJson(rawJson: String): Result<RaqeemBackupSummary> = withContext(Dispatchers.IO) {
        runCatching {
            val root = JSONObject(rawJson)
            if (root.optString("format") != BACKUP_FORMAT_ID) {
                error("الملف المختار ليس نسخة احتياطية صالحة لتطبيق رقيم")
            }
            val version = root.optInt("version", 0)
            if (version <= 0 || version > BACKUP_VERSION) {
                error("إصدار النسخة الاحتياطية غير مدعوم")
            }
            val settingsObj = root.optJSONObject("settings") ?: error("بيانات الإعدادات مفقودة داخل النسخة")
            val khatmahArr = root.optJSONArray("khatmahJuz")
            var completedJuz = 0
            if (khatmahArr != null) {
                for (i in 0 until khatmahArr.length()) {
                    if (khatmahArr.optJSONObject(i)?.optBoolean("isCompleted", true) == true) {
                        completedJuz++
                    }
                }
            }
            RaqeemBackupSummary(
                formatVersion = version,
                appVersion = root.optString("appVersion", BuildConfig.VERSION_NAME),
                exportedAtMillis = root.optLong("exportedAtMillis", System.currentTimeMillis()),
                cityNameAr = settingsObj.optString("cityNameAr", "كربلاء المقدسة"),
                bookmarksCount = root.optJSONArray("bookmarks")?.length() ?: 0,
                favoriteDuasCount = root.optJSONArray("favoriteDuas")?.length() ?: 0,
                favoriteAdhkarCount = root.optJSONArray("favoriteAdhkar")?.length() ?: 0,
                completedKhatmahJuz = completedJuz,
                personalAdhkarCount = root.optJSONArray("personalAdhkar")?.length() ?: 0,
                customTasbeehCount = root.optJSONArray("customTasbeeh")?.length() ?: 0,
                dailyFardDaysCount = root.optJSONArray("dailyFardLogs")?.length() ?: 0,
                audioFavoritesCount = root.optJSONArray("audioFavorites")?.length() ?: 0
            )
        }
    }

    suspend fun restoreBackupJson(
        rawJson: String,
        settingsStore: SettingsDataStore,
        dao: RaqeemDao,
        audioStore: AudioStudioStore
    ): Result<RaqeemBackupSummary> = withContext(Dispatchers.IO) {
        val summaryResult = inspectBackupJson(rawJson)
        if (summaryResult.isFailure) return@withContext summaryResult

        runCatching {
            val root = JSONObject(rawJson)
            val s = root.getJSONObject("settings")
            val defaults = UserSettings()
            val restoredSettings = UserSettings(
                cityId = s.optString("cityId", defaults.cityId),
                cityNameAr = s.optString("cityNameAr", defaults.cityNameAr),
                latitude = s.optDouble("latitude", defaults.latitude),
                longitude = s.optDouble("longitude", defaults.longitude),
                timeZoneOffsetHours = s.optDouble("timeZoneOffsetHours", defaults.timeZoneOffsetHours),
                calculationMethod = CalculationMethod.fromId(s.optString("calculationMethod", defaults.calculationMethod.id)),
                hijriOffsetDays = s.optInt("hijriOffsetDays", defaults.hijriOffsetDays),
                adhanFajr = s.optBoolean("adhanFajr", defaults.adhanFajr),
                adhanDhuhr = s.optBoolean("adhanDhuhr", defaults.adhanDhuhr),
                adhanAsr = s.optBoolean("adhanAsr", defaults.adhanAsr),
                adhanMaghrib = s.optBoolean("adhanMaghrib", defaults.adhanMaghrib),
                adhanIsha = s.optBoolean("adhanIsha", defaults.adhanIsha),
                selectedMuezzinId = s.optString("selectedMuezzinId", defaults.selectedMuezzinId),
                selectedReciter = QuranReciter.fromId(s.optString("selectedReciter", defaults.selectedReciter.id)),
                lastReadSurah = s.optInt("lastReadSurah", defaults.lastReadSurah),
                lastReadAyah = s.optInt("lastReadAyah", defaults.lastReadAyah),
                quranFontSizeSp = s.optDouble("quranFontSizeSp", defaults.quranFontSizeSp.toDouble()).toFloat(),
                duaFontSizeSp = s.optDouble("duaFontSizeSp", defaults.duaFontSizeSp.toDouble()).toFloat(),
                themeMode = runCatching { ThemeMode.valueOf(s.optString("themeMode", defaults.themeMode.name)) }.getOrDefault(defaults.themeMode),
                paletteStyle = runCatching { PaletteStyle.valueOf(s.optString("paletteStyle", defaults.paletteStyle.name)) }.getOrDefault(defaults.paletteStyle),
                uiSurfaceStyle = UiSurfaceStyle.fromId(s.optString("uiSurfaceStyle", defaults.uiSurfaceStyle.id)),
                autoUpdateLocation = s.optBoolean("autoUpdateLocation", defaults.autoUpdateLocation),
                fatihaParticipations = s.optInt("fatihaParticipations", defaults.fatihaParticipations),
                dailyTasbeehTotal = s.optInt("dailyTasbeehTotal", defaults.dailyTasbeehTotal),
                savedWalkSteps = s.optInt("savedWalkSteps", defaults.savedWalkSteps),
                backdropStyle = HomeBackdropStyle.fromId(s.optString("backdropStyle", defaults.backdropStyle.id)),
                homeBlocks = RaqeemBlockCatalog.decodeLayout(s.optString("homeBlocksJson").takeIf { it.isNotBlank() }),
                customBlocks = RaqeemBlockCatalog.decodeCustomPlugins(s.optString("customBlocksJson").takeIf { it.isNotBlank() }),
                salawatTotal = s.optInt("salawatTotal", defaults.salawatTotal),
                desktopWidgetTheme = DesktopWidgetTheme.fromId(s.optString("desktopWidgetTheme", defaults.desktopWidgetTheme.id)),
                desktopWidgetStyles = RaqeemBlockCatalog.decodeDesktopStyles(s.optString("desktopWidgetStylesJson").takeIf { it.isNotBlank() }),
                keepScreenOnWhileReading = s.optBoolean("keepScreenOnWhileReading", defaults.keepScreenOnWhileReading),
                hapticsEnabled = s.optBoolean("hapticsEnabled", defaults.hapticsEnabled),
                showPrayerSeconds = s.optBoolean("showPrayerSeconds", defaults.showPrayerSeconds),
                mushafPaperThemeId = s.optString("mushafPaperThemeId", defaults.mushafPaperThemeId),
                duaPaperStyleId = s.optString("duaPaperStyleId", defaults.duaPaperStyleId),
                activeTasbeehPresetId = s.optString("activeTasbeehPresetId", defaults.activeTasbeehPresetId),
                activeTasbeehCount = s.optInt("activeTasbeehCount", defaults.activeTasbeehCount),
                activeZahraStage = s.optInt("activeZahraStage", defaults.activeZahraStage),
                customRakaatPrayersJson = s.optString("customRakaatPrayersJson", defaults.customRakaatPrayersJson),
                smartHomeOrderingEnabled = s.optBoolean("smartHomeOrderingEnabled", defaults.smartHomeOrderingEnabled),
                homeUsageProfile = com.example.domain.HomeUsageProfile.decodeJson(
                    s.optString("homeUsageProfileJson").takeIf { it.isNotBlank() }
                )
            )
            settingsStore.restoreFromSettings(restoredSettings)

            // Restore Room tables cleanly
            dao.clearAllBookmarks()
            root.optJSONArray("bookmarks")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    dao.insertBookmark(
                        QuranBookmarkEntity(
                            surahNumber = o.optInt("surahNumber", 1).coerceIn(1, 114),
                            surahNameAr = o.optString("surahNameAr", ""),
                            ayahNumber = o.optInt("ayahNumber", 1).coerceAtLeast(1),
                            ayahPreview = o.optString("ayahPreview", ""),
                            createdAt = o.optLong("createdAt", System.currentTimeMillis())
                        )
                    )
                }
            }

            dao.clearAllFavoriteDuas()
            root.optJSONArray("favoriteDuas")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val id = arr.optString(i)
                    if (id.isNotBlank()) dao.addFavoriteDua(FavoriteDuaEntity(duaId = id))
                }
            }

            dao.clearAllFavoriteAdhkar()
            root.optJSONArray("favoriteAdhkar")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val id = arr.optString(i)
                    if (id.isNotBlank()) dao.addFavoriteDhikr(FavoriteDhikrEntity(dhikrId = id))
                }
            }

            dao.clearAllCustomTasbeeh()
            root.optJSONArray("customTasbeeh")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    dao.upsertCustomTasbeeh(
                        CustomTasbeehEntity(
                            titleAr = o.optString("titleAr", ""),
                            phraseAr = o.optString("phraseAr", ""),
                            targetCount = o.optInt("targetCount", 33).coerceAtLeast(1),
                            currentCount = o.optInt("currentCount", 0).coerceAtLeast(0)
                        )
                    )
                }
            }

            dao.clearKhatmahProgress()
            root.optJSONArray("khatmahJuz")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val juz = o.optInt("juzNumber", 0)
                    if (juz in 1..30 && o.optBoolean("isCompleted", true)) {
                        dao.upsertKhatmahJuz(
                            KhatmahJuzEntity(
                                juzNumber = juz,
                                isCompleted = true,
                                updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
                            )
                        )
                    }
                }
            }

            dao.clearAllPersonalAdhkar()
            root.optJSONArray("personalAdhkar")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    dao.upsertPersonalDhikr(
                        PersonalDhikrEntity(
                            titleAr = o.optString("titleAr", ""),
                            textAr = o.optString("textAr", ""),
                            targetCount = o.optInt("targetCount", 33).coerceAtLeast(1),
                            currentCount = o.optInt("currentCount", 0).coerceAtLeast(0),
                            createdAt = o.optLong("createdAt", System.currentTimeMillis())
                        )
                    )
                }
            }

            dao.clearAllDailyFard()
            root.optJSONArray("dailyFardLogs")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val dateKey = o.optString("dateKey", "")
                    if (dateKey.isNotBlank()) {
                        dao.upsertDailyFard(
                            DailyFardLogEntity(
                                dateKey = dateKey,
                                fajrDone = o.optBoolean("fajrDone", false),
                                dhuhrDone = o.optBoolean("dhuhrDone", false),
                                asrDone = o.optBoolean("asrDone", false),
                                maghribDone = o.optBoolean("maghribDone", false),
                                ishaDone = o.optBoolean("ishaDone", false)
                            )
                        )
                    }
                }
            }

            root.optJSONObject("qadaDebt")?.let { q ->
                dao.upsertQadaDebt(
                    QadaDebtEntity(
                        id = 1,
                        fajrMissed = q.optInt("fajrMissed", 0).coerceAtLeast(0),
                        dhuhrMissed = q.optInt("dhuhrMissed", 0).coerceAtLeast(0),
                        asrMissed = q.optInt("asrMissed", 0).coerceAtLeast(0),
                        maghribMissed = q.optInt("maghribMissed", 0).coerceAtLeast(0),
                        ishaMissed = q.optInt("ishaMissed", 0).coerceAtLeast(0),
                        fastingMissed = q.optInt("fastingMissed", 0).coerceAtLeast(0)
                    )
                )
            }

            root.optJSONArray("audioFavorites")?.let { arr ->
                val ids = buildSet {
                    for (i in 0 until arr.length()) {
                        val id = arr.optString(i)
                        if (id.isNotBlank()) add(id)
                    }
                }
                audioStore.restoreFavoriteTrackIds(ids)
            }

            summaryResult.getOrThrow()
        }
    }
}
