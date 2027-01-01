package com.example.data.local

import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Immutable
@Entity(tableName = "cached_ayahs", primaryKeys = ["surahNumber", "numberInSurah"])
data class CachedAyahEntity(
    val surahNumber: Int,
    val numberInSurah: Int,
    val textAr: String,
    val tafsirAr: String
)

@Immutable
@Entity(tableName = "quran_bookmarks")
data class QuranBookmarkEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val surahNumber: Int,
    val surahNameAr: String,
    val ayahNumber: Int,
    val ayahPreview: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Immutable
@Entity(tableName = "favorite_duas")
data class FavoriteDuaEntity(
    @PrimaryKey val duaId: String,
    val savedAt: Long = System.currentTimeMillis()
)

@Immutable
@Entity(tableName = "favorite_adhkar")
data class FavoriteDhikrEntity(
    @PrimaryKey val dhikrId: String,
    val savedAt: Long = System.currentTimeMillis()
)

@Immutable
@Entity(tableName = "custom_tasbeeh")
data class CustomTasbeehEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val titleAr: String,
    val phraseAr: String,
    val targetCount: Int,
    val currentCount: Int = 0
)

@Immutable
@Entity(tableName = "khatmah_juz")
data class KhatmahJuzEntity(
    @PrimaryKey val juzNumber: Int,
    val isCompleted: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Immutable
@Entity(tableName = "personal_adhkar")
data class PersonalDhikrEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val titleAr: String,
    val textAr: String,
    val targetCount: Int = 33,
    val currentCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Immutable
@Entity(tableName = "daily_fard_log")
data class DailyFardLogEntity(
    @PrimaryKey val dateKey: String, // e.g. "2026-12-29"
    val fajrDone: Boolean = false,
    val dhuhrDone: Boolean = false,
    val asrDone: Boolean = false,
    val maghribDone: Boolean = false,
    val ishaDone: Boolean = false
)

@Immutable
@Entity(tableName = "qada_debt")
data class QadaDebtEntity(
    @PrimaryKey val id: Int = 1,
    val fajrMissed: Int = 0,
    val dhuhrMissed: Int = 0,
    val asrMissed: Int = 0,
    val maghribMissed: Int = 0,
    val ishaMissed: Int = 0,
    val fastingMissed: Int = 0
)

@Dao
interface RaqeemDao {
    // Cached Quran Surahs
    @Query("SELECT * FROM cached_ayahs WHERE surahNumber = :surahNumber ORDER BY numberInSurah ASC")
    suspend fun getAyahsForSurah(surahNumber: Int): List<CachedAyahEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAyahs(ayahs: List<CachedAyahEntity>)

    @Query("SELECT COUNT(DISTINCT surahNumber) FROM cached_ayahs")
    fun observeCachedSurahCount(): Flow<Int>

    @Query("DELETE FROM cached_ayahs")
    suspend fun clearCachedAyahs()

    // Bookmarks
    @Query("SELECT * FROM quran_bookmarks ORDER BY createdAt DESC")
    fun observeBookmarks(): Flow<List<QuranBookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: QuranBookmarkEntity)

    @Query("DELETE FROM quran_bookmarks WHERE id = :id")
    suspend fun deleteBookmark(id: Int)

    // Favorite Duas
    @Query("SELECT duaId FROM favorite_duas")
    fun observeFavoriteDuaIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavoriteDua(entity: FavoriteDuaEntity)

    @Query("DELETE FROM favorite_duas WHERE duaId = :duaId")
    suspend fun removeFavoriteDua(duaId: String)

    // Favorite Adhkar
    @Query("SELECT dhikrId FROM favorite_adhkar")
    fun observeFavoriteDhikrIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavoriteDhikr(entity: FavoriteDhikrEntity)

    @Query("DELETE FROM favorite_adhkar WHERE dhikrId = :dhikrId")
    suspend fun removeFavoriteDhikr(dhikrId: String)

    // Custom Tasbeeh
    @Query("SELECT * FROM custom_tasbeeh ORDER BY id DESC")
    fun observeCustomTasbeeh(): Flow<List<CustomTasbeehEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCustomTasbeeh(entity: CustomTasbeehEntity)

    @Query("DELETE FROM custom_tasbeeh WHERE id = :id")
    suspend fun deleteCustomTasbeeh(id: Int)

    // Khatmah 30-Juz Tracker
    @Query("SELECT * FROM khatmah_juz ORDER BY juzNumber ASC")
    fun observeKhatmahJuz(): Flow<List<KhatmahJuzEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertKhatmahJuz(entity: KhatmahJuzEntity)

    @Query("DELETE FROM khatmah_juz")
    suspend fun clearKhatmahProgress()

    // Personal Adhkar (أذكاري)
    @Query("SELECT * FROM personal_adhkar ORDER BY createdAt DESC")
    fun observePersonalAdhkar(): Flow<List<PersonalDhikrEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPersonalDhikr(entity: PersonalDhikrEntity)

    @Query("DELETE FROM personal_adhkar WHERE id = :id")
    suspend fun deletePersonalDhikr(id: Int)

    // Daily Fard Checklist (فرائضي)
    @Query("SELECT * FROM daily_fard_log WHERE dateKey = :dateKey LIMIT 1")
    fun observeDailyFard(dateKey: String): Flow<DailyFardLogEntity?>

    @Query("SELECT * FROM daily_fard_log ORDER BY dateKey DESC LIMIT :limit")
    fun observeRecentDailyFard(limit: Int = 14): Flow<List<DailyFardLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyFard(entity: DailyFardLogEntity)

    // Qada Prayers & Fasting Debt
    @Query("SELECT * FROM qada_debt WHERE id = 1 LIMIT 1")
    fun observeQadaDebt(): Flow<QadaDebtEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertQadaDebt(entity: QadaDebtEntity)

    // One-shot snapshots & restore helpers for Local JSON Backup
    @Query("SELECT * FROM quran_bookmarks ORDER BY createdAt DESC")
    suspend fun getBookmarksSnapshot(): List<QuranBookmarkEntity>

    @Query("DELETE FROM quran_bookmarks")
    suspend fun clearAllBookmarks()

    @Query("SELECT duaId FROM favorite_duas")
    suspend fun getFavoriteDuaIdsSnapshot(): List<String>

    @Query("DELETE FROM favorite_duas")
    suspend fun clearAllFavoriteDuas()

    @Query("SELECT dhikrId FROM favorite_adhkar")
    suspend fun getFavoriteDhikrIdsSnapshot(): List<String>

    @Query("DELETE FROM favorite_adhkar")
    suspend fun clearAllFavoriteAdhkar()

    @Query("SELECT * FROM custom_tasbeeh ORDER BY id DESC")
    suspend fun getCustomTasbeehSnapshot(): List<CustomTasbeehEntity>

    @Query("DELETE FROM custom_tasbeeh")
    suspend fun clearAllCustomTasbeeh()

    @Query("SELECT * FROM khatmah_juz ORDER BY juzNumber ASC")
    suspend fun getKhatmahJuzSnapshot(): List<KhatmahJuzEntity>

    @Query("SELECT * FROM personal_adhkar ORDER BY createdAt DESC")
    suspend fun getPersonalAdhkarSnapshot(): List<PersonalDhikrEntity>

    @Query("DELETE FROM personal_adhkar")
    suspend fun clearAllPersonalAdhkar()

    @Query("SELECT * FROM daily_fard_log ORDER BY dateKey DESC")
    suspend fun getAllDailyFardSnapshot(): List<DailyFardLogEntity>

    @Query("DELETE FROM daily_fard_log")
    suspend fun clearAllDailyFard()

    @Query("SELECT * FROM qada_debt WHERE id = 1 LIMIT 1")
    suspend fun getQadaDebtSnapshot(): QadaDebtEntity?
}

@Database(
    entities = [
        CachedAyahEntity::class,
        QuranBookmarkEntity::class,
        FavoriteDuaEntity::class,
        FavoriteDhikrEntity::class,
        CustomTasbeehEntity::class,
        KhatmahJuzEntity::class,
        PersonalDhikrEntity::class,
        DailyFardLogEntity::class,
        QadaDebtEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class RaqeemDatabase : RoomDatabase() {
    abstract fun raqeemDao(): RaqeemDao

    companion object {
        @Volatile
        private var INSTANCE: RaqeemDatabase? = null

        fun getInstance(context: Context): RaqeemDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    RaqeemDatabase::class.java,
                    "raqeem_database"
                )
                    .setJournalMode(RoomDatabase.JournalMode.WRITE_AHEAD_LOGGING)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
