package com.example.data.local

import androidx.compose.runtime.Immutable
import androidx.room.withTransaction
import com.example.BuildConfig
import com.example.domain.AudioStudioPreferences
import com.example.domain.BlurQualityMode
import com.example.domain.CalculationMethod
import com.example.domain.DesktopWidgetTheme
import com.example.domain.HomeBackdropStyle
import com.example.domain.HomeUsageProfile
import com.example.domain.MochyPlaylist
import com.example.domain.QuranReciter
import com.example.domain.RaqeemBlockCatalog
import com.example.domain.UiSurfaceStyle
import com.example.domain.UserSettings
import com.example.service.RaqeemSecurityGuard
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
    val audioFavoritesCount: Int,
    val playlistsCount: Int = 0,
    val integrityVerified: Boolean = false
)

/**
 * 100% offline, zero-permission JSON Backup & Restore engine for Raqeem (Format v2).
 * Features:
 * - Deterministic canonical SHA-256 integrity verification (detects file corruption or tampering)
 * - Full backward compatibility with Format v1 backups
 * - Strict size, coordinate, font, and array-bound validation before touching local storage
 * - Atomic Room `withTransaction` restoration so partial failures never wipe user records
 * - Includes UserSettings, all Room tables, Audio Studio favorites, and custom Audio playlists
 */
object RaqeemBackupManager {

    private const val BACKUP_FORMAT_ID = "raqeem_local_backup"
    const val BACKUP_VERSION = 2
    private const val CHECKSUM_FIELD = "checksumSha256"

    private const val MAX_RESTORE_LIST_ITEMS = 2_000
    private const val MAX_RESTORE_PLAYLISTS = 40
    private const val MAX_SHORT_TEXT = 120
    private const val MAX_LONG_TEXT = 2_000
    private const val MAX_JSON_BLOB_CHARS = 128_000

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
                put("blurQualityMode", settings.blurQualityMode.id)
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
                put("preAdhanMinutes", settings.preAdhanMinutes)
                put("dailyQuranPageGoal", settings.dailyQuranPageGoal)
                put("dailyWirdStreakDays", settings.dailyWirdStreakDays)
                put("bestWirdStreakDays", settings.bestWirdStreakDays)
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
            put("audioPlaylists", encodePlaylistsJsonArray(audioPrefs.customPlaylists))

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

        val checksum = computeIntegrityChecksum(root)
        root.put(CHECKSUM_FIELD, checksum)
        root.toString(2)
    }

    suspend fun inspectBackupJson(rawJson: String): Result<RaqeemBackupSummary> = withContext(Dispatchers.IO) {
        runCatching {
            if (rawJson.toByteArray(Charsets.UTF_8).size > RaqeemSecurityGuard.MAX_BACKUP_JSON_BYTES) {
                error("حجم ملف النسخة الاحتياطية يتجاوز الحد الآمن المسموح به")
            }
            val root = JSONObject(rawJson)
            if (root.optString("format") != BACKUP_FORMAT_ID) {
                error("الملف المختار ليس نسخة احتياطية صالحة لتطبيق رقيم")
            }
            val version = root.optInt("version", 0)
            if (version <= 0 || version > BACKUP_VERSION) {
                error("إصدار النسخة الاحتياطية غير مدعوم")
            }

            val suppliedChecksum = root.optString(CHECKSUM_FIELD, "").trim()
            val integrityVerified = if (version >= 2) {
                if (suppliedChecksum.length != 64) {
                    error("بصمة التحقق (SHA-256) مفقودة أو غير صالحة في ملف النسخة الاحتياطية")
                }
                val expectedChecksum = computeIntegrityChecksum(root)
                if (!RaqeemSecurityGuard.constantTimeEquals(expectedChecksum, suppliedChecksum.lowercase())) {
                    error("تعذر التحقق من سلامة ملف النسخة الاحتياطية — قد يكون الملف تالفاً أو تم تعديله")
                }
                true
            } else {
                if (suppliedChecksum.length == 64) {
                    RaqeemSecurityGuard.constantTimeEquals(
                        computeIntegrityChecksum(root),
                        suppliedChecksum.lowercase()
                    )
                } else {
                    false
                }
            }

            val settingsObj = root.optJSONObject("settings")
                ?: error("بيانات الإعدادات مفقودة داخل النسخة")
            val khatmahArr = root.optJSONArray("khatmahJuz")
            var completedJuz = 0
            if (khatmahArr != null) {
                val limit = minOf(khatmahArr.length(), 30)
                for (i in 0 until limit) {
                    if (khatmahArr.optJSONObject(i)?.optBoolean("isCompleted", true) == true) {
                        completedJuz++
                    }
                }
            }
            RaqeemBackupSummary(
                formatVersion = version,
                appVersion = settingsText(root.optString("appVersion", BuildConfig.VERSION_NAME), 32),
                exportedAtMillis = root.optLong("exportedAtMillis", System.currentTimeMillis()).coerceAtLeast(0L),
                cityNameAr = settingsText(settingsObj.optString("cityNameAr", "كربلاء المقدسة"), MAX_SHORT_TEXT)
                    .ifBlank { "كربلاء المقدسة" },
                bookmarksCount = minOf(root.optJSONArray("bookmarks")?.length() ?: 0, MAX_RESTORE_LIST_ITEMS),
                favoriteDuasCount = minOf(root.optJSONArray("favoriteDuas")?.length() ?: 0, MAX_RESTORE_LIST_ITEMS),
                favoriteAdhkarCount = minOf(root.optJSONArray("favoriteAdhkar")?.length() ?: 0, MAX_RESTORE_LIST_ITEMS),
                completedKhatmahJuz = completedJuz,
                personalAdhkarCount = minOf(root.optJSONArray("personalAdhkar")?.length() ?: 0, MAX_RESTORE_LIST_ITEMS),
                customTasbeehCount = minOf(root.optJSONArray("customTasbeeh")?.length() ?: 0, MAX_RESTORE_LIST_ITEMS),
                dailyFardDaysCount = minOf(root.optJSONArray("dailyFardLogs")?.length() ?: 0, MAX_RESTORE_LIST_ITEMS),
                audioFavoritesCount = minOf(root.optJSONArray("audioFavorites")?.length() ?: 0, MAX_RESTORE_LIST_ITEMS),
                playlistsCount = minOf(root.optJSONArray("audioPlaylists")?.length() ?: 0, MAX_RESTORE_PLAYLISTS),
                integrityVerified = integrityVerified
            )
        }
    }

    suspend fun restoreBackupJson(
        rawJson: String,
        settingsStore: SettingsDataStore,
        dao: RaqeemDao,
        audioStore: AudioStudioStore,
        database: RaqeemDatabase? = null
    ): Result<RaqeemBackupSummary> = withContext(Dispatchers.IO) {
        val summaryResult = inspectBackupJson(rawJson)
        if (summaryResult.isFailure) return@withContext summaryResult

        runCatching {
            val root = JSONObject(rawJson)
            val s = root.getJSONObject("settings")
            val restoredSettings = parseValidatedSettings(s)

            // Parse and validate every Room record in memory BEFORE mutating the database
            val bookmarks = buildList {
                root.optJSONArray("bookmarks")?.let { arr ->
                    val count = minOf(arr.length(), MAX_RESTORE_LIST_ITEMS)
                    for (i in 0 until count) {
                        val o = arr.optJSONObject(i) ?: continue
                        add(
                            QuranBookmarkEntity(
                                surahNumber = o.optInt("surahNumber", 1).coerceIn(1, 114),
                                surahNameAr = settingsText(o.optString("surahNameAr", ""), MAX_SHORT_TEXT),
                                ayahNumber = o.optInt("ayahNumber", 1).coerceIn(1, 286),
                                ayahPreview = settingsText(o.optString("ayahPreview", ""), 500),
                                createdAt = o.optLong("createdAt", System.currentTimeMillis()).coerceAtLeast(0L)
                            )
                        )
                    }
                }
            }

            val favoriteDuas = buildList {
                root.optJSONArray("favoriteDuas")?.let { arr ->
                    val count = minOf(arr.length(), MAX_RESTORE_LIST_ITEMS)
                    for (i in 0 until count) {
                        val id = settingsText(arr.optString(i), MAX_SHORT_TEXT)
                        if (id.isNotBlank()) add(FavoriteDuaEntity(duaId = id))
                    }
                }
            }

            val favoriteAdhkar = buildList {
                root.optJSONArray("favoriteAdhkar")?.let { arr ->
                    val count = minOf(arr.length(), MAX_RESTORE_LIST_ITEMS)
                    for (i in 0 until count) {
                        val id = settingsText(arr.optString(i), MAX_SHORT_TEXT)
                        if (id.isNotBlank()) add(FavoriteDhikrEntity(dhikrId = id))
                    }
                }
            }

            val customTasbeeh = buildList {
                root.optJSONArray("customTasbeeh")?.let { arr ->
                    val count = minOf(arr.length(), MAX_RESTORE_LIST_ITEMS)
                    for (i in 0 until count) {
                        val o = arr.optJSONObject(i) ?: continue
                        add(
                            CustomTasbeehEntity(
                                titleAr = settingsText(o.optString("titleAr", ""), MAX_SHORT_TEXT),
                                phraseAr = settingsText(o.optString("phraseAr", ""), MAX_LONG_TEXT),
                                targetCount = o.optInt("targetCount", 33).coerceIn(1, 100_000),
                                currentCount = o.optInt("currentCount", 0).coerceIn(0, 10_000_000)
                            )
                        )
                    }
                }
            }

            val khatmahEntries = buildList {
                root.optJSONArray("khatmahJuz")?.let { arr ->
                    val count = minOf(arr.length(), 60)
                    for (i in 0 until count) {
                        val o = arr.optJSONObject(i) ?: continue
                        val juz = o.optInt("juzNumber", 0)
                        if (juz in 1..30 && o.optBoolean("isCompleted", true)) {
                            add(
                                KhatmahJuzEntity(
                                    juzNumber = juz,
                                    isCompleted = true,
                                    updatedAt = o.optLong("updatedAt", System.currentTimeMillis()).coerceAtLeast(0L)
                                )
                            )
                        }
                    }
                }
            }

            val personalAdhkar = buildList {
                root.optJSONArray("personalAdhkar")?.let { arr ->
                    val count = minOf(arr.length(), MAX_RESTORE_LIST_ITEMS)
                    for (i in 0 until count) {
                        val o = arr.optJSONObject(i) ?: continue
                        add(
                            PersonalDhikrEntity(
                                titleAr = settingsText(o.optString("titleAr", ""), MAX_SHORT_TEXT),
                                textAr = settingsText(o.optString("textAr", ""), MAX_LONG_TEXT),
                                targetCount = o.optInt("targetCount", 33).coerceIn(1, 100_000),
                                currentCount = o.optInt("currentCount", 0).coerceIn(0, 10_000_000),
                                createdAt = o.optLong("createdAt", System.currentTimeMillis()).coerceAtLeast(0L)
                            )
                        )
                    }
                }
            }

            val dailyFardLogs = buildList {
                root.optJSONArray("dailyFardLogs")?.let { arr ->
                    val count = minOf(arr.length(), MAX_RESTORE_LIST_ITEMS)
                    for (i in 0 until count) {
                        val o = arr.optJSONObject(i) ?: continue
                        val dateKey = settingsText(o.optString("dateKey", ""), 32)
                        if (dateKey.isNotBlank()) {
                            add(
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
            }

            val qadaEntity = root.optJSONObject("qadaDebt")?.let { q ->
                QadaDebtEntity(
                    id = 1,
                    fajrMissed = q.optInt("fajrMissed", 0).coerceIn(0, 100_000),
                    dhuhrMissed = q.optInt("dhuhrMissed", 0).coerceIn(0, 100_000),
                    asrMissed = q.optInt("asrMissed", 0).coerceIn(0, 100_000),
                    maghribMissed = q.optInt("maghribMissed", 0).coerceIn(0, 100_000),
                    ishaMissed = q.optInt("ishaMissed", 0).coerceIn(0, 100_000),
                    fastingMissed = q.optInt("fastingMissed", 0).coerceIn(0, 100_000)
                )
            }

            // Apply all Room updates atomically inside a single SQLite transaction
            suspend fun applyRoomRestore() {
                dao.clearAllBookmarks()
                bookmarks.forEach { dao.insertBookmark(it) }

                dao.clearAllFavoriteDuas()
                favoriteDuas.forEach { dao.addFavoriteDua(it) }

                dao.clearAllFavoriteAdhkar()
                favoriteAdhkar.forEach { dao.addFavoriteDhikr(it) }

                dao.clearAllCustomTasbeeh()
                customTasbeeh.forEach { dao.upsertCustomTasbeeh(it) }

                dao.clearKhatmahProgress()
                khatmahEntries.forEach { dao.upsertKhatmahJuz(it) }

                dao.clearAllPersonalAdhkar()
                personalAdhkar.forEach { dao.upsertPersonalDhikr(it) }

                dao.clearAllDailyFard()
                dailyFardLogs.forEach { dao.upsertDailyFard(it) }

                if (qadaEntity != null) {
                    dao.upsertQadaDebt(qadaEntity)
                }
            }

            if (database != null) {
                database.withTransaction { applyRoomRestore() }
            } else {
                applyRoomRestore()
            }

            // Only after Room commits cleanly, apply DataStore & Audio Studio updates
            settingsStore.restoreFromSettings(restoredSettings)

            root.optJSONArray("audioFavorites")?.let { arr ->
                val count = minOf(arr.length(), MAX_RESTORE_LIST_ITEMS)
                val ids = buildSet {
                    for (i in 0 until count) {
                        val id = settingsText(arr.optString(i), MAX_SHORT_TEXT)
                        if (id.isNotBlank()) add(id)
                    }
                }
                audioStore.restoreFavoriteTrackIds(ids)
            }

            root.optJSONArray("audioPlaylists")?.let { arr ->
                audioStore.restoreCustomPlaylistsJson(arr.toString())
            }

            summaryResult.getOrThrow()
        }
    }

    internal fun parseValidatedSettings(s: JSONObject): UserSettings {
        val defaults = UserSettings()
        val lat = safeFiniteDouble(s, "latitude", defaults.latitude).coerceIn(-90.0, 90.0)
        val lon = safeFiniteDouble(s, "longitude", defaults.longitude).coerceIn(-180.0, 180.0)
        val tz = safeFiniteDouble(s, "timeZoneOffsetHours", defaults.timeZoneOffsetHours).coerceIn(-12.0, 14.0)
        val quranFont = safeFiniteDouble(s, "quranFontSizeSp", defaults.quranFontSizeSp.toDouble())
            .toFloat().coerceIn(18f, 38f)
        val duaFont = safeFiniteDouble(s, "duaFontSizeSp", defaults.duaFontSizeSp.toDouble())
            .toFloat().coerceIn(16f, 36f)

        return UserSettings(
            cityId = settingsText(s.optString("cityId", defaults.cityId), 64).ifBlank { defaults.cityId },
            cityNameAr = settingsText(s.optString("cityNameAr", defaults.cityNameAr), MAX_SHORT_TEXT)
                .ifBlank { defaults.cityNameAr },
            latitude = lat,
            longitude = lon,
            timeZoneOffsetHours = tz,
            calculationMethod = CalculationMethod.fromId(
                s.optString("calculationMethod", defaults.calculationMethod.id)
            ),
            hijriOffsetDays = s.optInt("hijriOffsetDays", defaults.hijriOffsetDays).coerceIn(-3, 3),
            adhanFajr = s.optBoolean("adhanFajr", defaults.adhanFajr),
            adhanDhuhr = s.optBoolean("adhanDhuhr", defaults.adhanDhuhr),
            adhanAsr = s.optBoolean("adhanAsr", defaults.adhanAsr),
            adhanMaghrib = s.optBoolean("adhanMaghrib", defaults.adhanMaghrib),
            adhanIsha = s.optBoolean("adhanIsha", defaults.adhanIsha),
            selectedMuezzinId = settingsText(s.optString("selectedMuezzinId", defaults.selectedMuezzinId), 64)
                .ifBlank { defaults.selectedMuezzinId },
            selectedReciter = QuranReciter.fromId(s.optString("selectedReciter", defaults.selectedReciter.id)),
            lastReadSurah = s.optInt("lastReadSurah", defaults.lastReadSurah).coerceIn(1, 114),
            lastReadAyah = s.optInt("lastReadAyah", defaults.lastReadAyah).coerceIn(1, 286),
            quranFontSizeSp = quranFont,
            duaFontSizeSp = duaFont,
            themeMode = runCatching {
                ThemeMode.valueOf(s.optString("themeMode", defaults.themeMode.name))
            }.getOrDefault(defaults.themeMode),
            paletteStyle = runCatching {
                PaletteStyle.valueOf(s.optString("paletteStyle", defaults.paletteStyle.name))
            }.getOrDefault(defaults.paletteStyle),
            uiSurfaceStyle = UiSurfaceStyle.fromId(s.optString("uiSurfaceStyle", defaults.uiSurfaceStyle.id)),
            blurQualityMode = BlurQualityMode.fromId(s.optString("blurQualityMode", defaults.blurQualityMode.id)),
            autoUpdateLocation = s.optBoolean("autoUpdateLocation", defaults.autoUpdateLocation),
            fatihaParticipations = s.optInt("fatihaParticipations", defaults.fatihaParticipations).coerceIn(0, 10_000_000),
            dailyTasbeehTotal = s.optInt("dailyTasbeehTotal", defaults.dailyTasbeehTotal).coerceIn(0, 10_000_000),
            savedWalkSteps = s.optInt("savedWalkSteps", defaults.savedWalkSteps).coerceIn(0, 10_000_000),
            backdropStyle = HomeBackdropStyle.fromId(s.optString("backdropStyle", defaults.backdropStyle.id)),
            homeBlocks = RaqeemBlockCatalog.decodeLayout(
                s.optString("homeBlocksJson").take(MAX_JSON_BLOB_CHARS).takeIf { it.isNotBlank() }
            ),
            customBlocks = RaqeemBlockCatalog.decodeCustomPlugins(
                s.optString("customBlocksJson").take(MAX_JSON_BLOB_CHARS).takeIf { it.isNotBlank() }
            ),
            salawatTotal = s.optInt("salawatTotal", defaults.salawatTotal).coerceIn(0, 10_000_000),
            desktopWidgetTheme = DesktopWidgetTheme.fromId(
                s.optString("desktopWidgetTheme", defaults.desktopWidgetTheme.id)
            ),
            desktopWidgetStyles = RaqeemBlockCatalog.decodeDesktopStyles(
                s.optString("desktopWidgetStylesJson").take(MAX_JSON_BLOB_CHARS).takeIf { it.isNotBlank() }
            ),
            keepScreenOnWhileReading = s.optBoolean("keepScreenOnWhileReading", defaults.keepScreenOnWhileReading),
            hapticsEnabled = s.optBoolean("hapticsEnabled", defaults.hapticsEnabled),
            showPrayerSeconds = s.optBoolean("showPrayerSeconds", defaults.showPrayerSeconds),
            mushafPaperThemeId = settingsText(s.optString("mushafPaperThemeId", defaults.mushafPaperThemeId), 64)
                .ifBlank { defaults.mushafPaperThemeId },
            duaPaperStyleId = settingsText(s.optString("duaPaperStyleId", defaults.duaPaperStyleId), 64)
                .ifBlank { defaults.duaPaperStyleId },
            activeTasbeehPresetId = settingsText(
                s.optString("activeTasbeehPresetId", defaults.activeTasbeehPresetId),
                64
            ).ifBlank { defaults.activeTasbeehPresetId },
            activeTasbeehCount = s.optInt("activeTasbeehCount", defaults.activeTasbeehCount).coerceIn(0, 10_000_000),
            activeZahraStage = s.optInt("activeZahraStage", defaults.activeZahraStage).coerceIn(0, 2),
            customRakaatPrayersJson = s.optString("customRakaatPrayersJson", defaults.customRakaatPrayersJson)
                .take(MAX_JSON_BLOB_CHARS),
            preAdhanMinutes = s.optInt("preAdhanMinutes", defaults.preAdhanMinutes).coerceIn(0, 30),
            dailyQuranPageGoal = s.optInt("dailyQuranPageGoal", defaults.dailyQuranPageGoal).coerceIn(1, 30),
            dailyWirdStreakDays = s.optInt("dailyWirdStreakDays", defaults.dailyWirdStreakDays).coerceIn(0, 100_000),
            bestWirdStreakDays = s.optInt("bestWirdStreakDays", defaults.bestWirdStreakDays).coerceIn(0, 100_000),
            smartHomeOrderingEnabled = s.optBoolean("smartHomeOrderingEnabled", defaults.smartHomeOrderingEnabled),
            homeUsageProfile = HomeUsageProfile.decodeJson(
                s.optString("homeUsageProfileJson").take(MAX_JSON_BLOB_CHARS).takeIf { it.isNotBlank() }
            )
        )
    }

    internal fun computeIntegrityChecksum(root: JSONObject): String {
        val canonical = canonicalJsonString(root, excludeTopLevelKey = CHECKSUM_FIELD)
        return RaqeemSecurityGuard.sha256Hex(canonical)
    }

    private fun canonicalJsonString(value: Any?, excludeTopLevelKey: String? = null): String {
        return when (value) {
            null, JSONObject.NULL -> "null"
            is JSONObject -> {
                val keys = ArrayList<String>()
                val iter = value.keys()
                while (iter.hasNext()) {
                    val k = iter.next()
                    if (excludeTopLevelKey == null || k != excludeTopLevelKey) {
                        keys.add(k)
                    }
                }
                keys.sort()
                buildString {
                    append('{')
                    keys.forEachIndexed { idx, key ->
                        if (idx > 0) append(',')
                        append(JSONObject.quote(key))
                        append(':')
                        append(canonicalJsonString(value.opt(key), excludeTopLevelKey = null))
                    }
                    append('}')
                }
            }
            is JSONArray -> {
                buildString {
                    append('[')
                    for (i in 0 until value.length()) {
                        if (i > 0) append(',')
                        append(canonicalJsonString(value.opt(i), excludeTopLevelKey = null))
                    }
                    append(']')
                }
            }
            is String -> JSONObject.quote(value)
            is Number, is Boolean -> value.toString()
            else -> JSONObject.quote(value.toString())
        }
    }

    private fun encodePlaylistsJsonArray(playlists: List<MochyPlaylist>): JSONArray {
        val arr = JSONArray()
        playlists.take(MAX_RESTORE_PLAYLISTS).forEach { pl ->
            arr.put(JSONObject().apply {
                put("id", pl.id)
                put("nameAr", pl.nameAr)
                put("descriptionAr", pl.descriptionAr)
                put("createdAtMs", pl.createdAtMs)
                put("trackIds", JSONArray().apply { pl.trackIds.forEach { put(it) } })
                put("tracks", JSONArray().apply {
                    pl.tracks.forEach { t ->
                        put(JSONObject().apply {
                            put("id", t.id)
                            put("titleAr", t.titleAr)
                            put("artistAr", t.artistAr)
                            put("subtitleAr", t.subtitleAr)
                            put("category", t.category.id)
                            put("streamUrl", t.streamUrl)
                            put("durationHintSec", t.durationHintSec)
                            put("isLiveStream", t.isLiveStream)
                            put("isLocal", t.isLocal)
                            if (t.artworkUrl != null) put("artworkUrl", t.artworkUrl)
                            if (t.videoId != null) put("videoId", t.videoId)
                            if (t.albumAr != null) put("albumAr", t.albumAr)
                            if (t.codecBadge != null) put("codecBadge", t.codecBadge)
                            if (t.bitrateKbps != null) put("bitrateKbps", t.bitrateKbps)
                            put("sourceTag", t.sourceTag)
                            if (t.surahNumber != null) put("surahNumber", t.surahNumber)
                            if (t.duaId != null) put("duaId", t.duaId)
                            if (t.fallbackStreamUrl != null) put("fallbackStreamUrl", t.fallbackStreamUrl)
                        })
                    }
                })
            })
        }
        return arr
    }

    private fun safeFiniteDouble(obj: JSONObject, key: String, fallback: Double): Double {
        val raw = obj.optDouble(key, fallback)
        return if (raw.isFinite()) raw else fallback
    }

    private fun settingsText(raw: String, maxLen: Int): String =
        raw.trim().take(maxLen)
}
