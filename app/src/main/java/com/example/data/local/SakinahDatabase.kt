package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "surah_bookmarks")
data class SurahBookmarkEntity(
    @PrimaryKey val surahNumber: Int,
    val ayahNumber: Int = 1,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "favorite_reciters")
data class FavoriteReciterEntity(
    @PrimaryKey val reciterId: String,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "listening_logs")
data class ListeningLogEntity(
    @PrimaryKey val dateKey: String, // yyyy-MM-dd
    val listeningMinutes: Int = 0,
    val readingMinutes: Int = 0
)

@Entity(tableName = "hifz_progress")
data class HifzProgressEntity(
    @PrimaryKey val surahNumber: Int,
    val memorizedAyahs: Int,
    val isCompleted: Boolean,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "hadith_bookmarks")
data class HadithBookmarkEntity(
    @PrimaryKey val bookmarkId: String, // "${bookId}_${number}"
    val bookId: String,
    val number: String,
    val title: String,
    val englishPreview: String,
    val arabicText: String,
    val narrator: String,
    val savedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "mushaf_page_bookmarks")
data class MushafPageBookmarkEntity(
    @PrimaryKey val pageNumber: Int,
    val surahName: String,
    val juzNumber: Int,
    val savedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "mushaf_ayah_bookmarks")
data class MushafAyahBookmarkEntity(
    @PrimaryKey val ayahKey: String, // "${surah}_${ayah}"
    val surahNumber: Int,
    val ayahNumber: Int,
    val pageNumber: Int,
    val surahName: String,
    val arabicSnippet: String,
    val urduSnippet: String,
    val savedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "mushaf_reading_history")
data class MushafReadingHistoryEntity(
    @PrimaryKey val pageNumber: Int,
    val surahName: String,
    val juzNumber: Int,
    val visitedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "islamic_ai_sessions")
data class IslamicAiSessionEntity(
    @PrimaryKey val sessionId: String,
    val title: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "islamic_ai_messages")
data class IslamicAiMessageEntity(
    @PrimaryKey(autoGenerate = true) val messageId: Long = 0L,
    val sessionId: String,
    val isUser: Boolean,
    val text: String,
    val referencesJoined: String = "",
    val languageCode: String = "ENGLISH",
    val isPlaceholder: Boolean = false,
    val followUpsJoined: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val isFavorite: Boolean = false,
    val feedback: String = "", // "", "HELPFUL", "NOT_HELPFUL", "REPORTED"
    val reportNote: String = "",
    val hasImage: Boolean = false
)

@Dao
interface SakinahDao {
    @Query("SELECT * FROM surah_bookmarks ORDER BY updatedAt DESC")
    fun observeSurahBookmarks(): Flow<List<SurahBookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSurahBookmark(bookmark: SurahBookmarkEntity)

    @Query("DELETE FROM surah_bookmarks WHERE surahNumber = :surahNumber")
    suspend fun removeSurahBookmark(surahNumber: Int)

    @Query("SELECT * FROM favorite_reciters ORDER BY addedAt DESC")
    fun observeFavoriteReciters(): Flow<List<FavoriteReciterEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavoriteReciter(entity: FavoriteReciterEntity)

    @Query("DELETE FROM favorite_reciters WHERE reciterId = :reciterId")
    suspend fun removeFavoriteReciter(reciterId: String)

    @Query("SELECT * FROM listening_logs ORDER BY dateKey DESC LIMIT 30")
    fun observeRecentLogs(): Flow<List<ListeningLogEntity>>

    @Query("SELECT * FROM listening_logs WHERE dateKey = :dateKey LIMIT 1")
    suspend fun getLogByDate(dateKey: String): ListeningLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertListeningLog(log: ListeningLogEntity)

    @Query("SELECT * FROM hifz_progress ORDER BY surahNumber ASC")
    fun observeHifzProgress(): Flow<List<HifzProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHifzProgress(entity: HifzProgressEntity)

    @Query("DELETE FROM hifz_progress WHERE surahNumber = :surahNumber")
    suspend fun deleteHifzProgress(surahNumber: Int)

    @Query("SELECT * FROM hadith_bookmarks ORDER BY savedAt DESC")
    fun observeHadithBookmarks(): Flow<List<HadithBookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHadithBookmark(entity: HadithBookmarkEntity)

    @Query("DELETE FROM hadith_bookmarks WHERE bookmarkId = :bookmarkId")
    suspend fun removeHadithBookmark(bookmarkId: String)

    // Complete Quran Pak (Mushaf) Bookmarks & Reading History
    @Query("SELECT * FROM mushaf_page_bookmarks ORDER BY savedAt DESC")
    fun observeMushafPageBookmarks(): Flow<List<MushafPageBookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMushafPageBookmark(entity: MushafPageBookmarkEntity)

    @Query("DELETE FROM mushaf_page_bookmarks WHERE pageNumber = :pageNumber")
    suspend fun removeMushafPageBookmark(pageNumber: Int)

    @Query("SELECT * FROM mushaf_ayah_bookmarks ORDER BY savedAt DESC")
    fun observeMushafAyahBookmarks(): Flow<List<MushafAyahBookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMushafAyahBookmark(entity: MushafAyahBookmarkEntity)

    @Query("DELETE FROM mushaf_ayah_bookmarks WHERE ayahKey = :ayahKey")
    suspend fun removeMushafAyahBookmark(ayahKey: String)

    @Query("SELECT * FROM mushaf_reading_history ORDER BY visitedAt DESC LIMIT 30")
    fun observeMushafReadingHistory(): Flow<List<MushafReadingHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMushafReadingHistory(entity: MushafReadingHistoryEntity)

    // Islamic AI Assistant Chat History
    @Query("SELECT * FROM islamic_ai_sessions ORDER BY updatedAt DESC LIMIT 40")
    fun observeIslamicAiSessions(): Flow<List<IslamicAiSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertIslamicAiSession(entity: IslamicAiSessionEntity)

    @Query("DELETE FROM islamic_ai_sessions WHERE sessionId = :sessionId")
    suspend fun deleteIslamicAiSession(sessionId: String)

    @Query("SELECT * FROM islamic_ai_messages WHERE sessionId = :sessionId ORDER BY createdAt ASC, messageId ASC")
    fun observeIslamicAiMessages(sessionId: String): Flow<List<IslamicAiMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIslamicAiMessage(entity: IslamicAiMessageEntity)

    @Query("DELETE FROM islamic_ai_messages WHERE sessionId = :sessionId")
    suspend fun deleteIslamicAiMessages(sessionId: String)

    @Query("DELETE FROM islamic_ai_messages")
    suspend fun clearAllIslamicAiMessages()

    @Query("DELETE FROM islamic_ai_sessions")
    suspend fun clearAllIslamicAiSessions()

    @Query("UPDATE islamic_ai_sessions SET title = :title, updatedAt = :updatedAt WHERE sessionId = :sessionId")
    suspend fun renameIslamicAiSession(sessionId: String, title: String, updatedAt: Long)

    @Query("UPDATE islamic_ai_messages SET isFavorite = :isFavorite WHERE messageId = :messageId")
    suspend fun setIslamicAiMessageFavorite(messageId: Long, isFavorite: Boolean)

    @Query("SELECT * FROM islamic_ai_messages WHERE isFavorite = 1 ORDER BY createdAt DESC LIMIT 100")
    fun observeFavoriteIslamicAiMessages(): Flow<List<IslamicAiMessageEntity>>

    @Query("UPDATE islamic_ai_messages SET feedback = :feedback, reportNote = :reportNote WHERE messageId = :messageId")
    suspend fun setIslamicAiMessageFeedback(messageId: Long, feedback: String, reportNote: String)
}

@Database(
    entities = [
        SurahBookmarkEntity::class,
        FavoriteReciterEntity::class,
        ListeningLogEntity::class,
        HifzProgressEntity::class,
        HadithBookmarkEntity::class,
        MushafPageBookmarkEntity::class,
        MushafAyahBookmarkEntity::class,
        MushafReadingHistoryEntity::class,
        IslamicAiSessionEntity::class,
        IslamicAiMessageEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class SakinahDatabase : RoomDatabase() {
    abstract fun sakinahDao(): SakinahDao

    companion object {
        @Volatile
        private var INSTANCE: SakinahDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS mushaf_page_bookmarks (
                        pageNumber INTEGER NOT NULL PRIMARY KEY,
                        surahName TEXT NOT NULL,
                        juzNumber INTEGER NOT NULL,
                        savedAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS mushaf_ayah_bookmarks (
                        ayahKey TEXT NOT NULL PRIMARY KEY,
                        surahNumber INTEGER NOT NULL,
                        ayahNumber INTEGER NOT NULL,
                        pageNumber INTEGER NOT NULL,
                        surahName TEXT NOT NULL,
                        arabicSnippet TEXT NOT NULL,
                        urduSnippet TEXT NOT NULL,
                        savedAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS mushaf_reading_history (
                        pageNumber INTEGER NOT NULL PRIMARY KEY,
                        surahName TEXT NOT NULL,
                        juzNumber INTEGER NOT NULL,
                        visitedAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS islamic_ai_sessions (
                        sessionId TEXT NOT NULL PRIMARY KEY,
                        title TEXT NOT NULL,
                        createdAt INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS islamic_ai_messages (
                        messageId INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        sessionId TEXT NOT NULL,
                        isUser INTEGER NOT NULL,
                        text TEXT NOT NULL,
                        referencesJoined TEXT NOT NULL,
                        languageCode TEXT NOT NULL,
                        isPlaceholder INTEGER NOT NULL,
                        followUpsJoined TEXT NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE islamic_ai_messages ADD COLUMN isFavorite INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE islamic_ai_messages ADD COLUMN feedback TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE islamic_ai_messages ADD COLUMN reportNote TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE islamic_ai_messages ADD COLUMN hasImage INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun getInstance(context: Context): SakinahDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SakinahDatabase::class.java,
                    "sakinah_db"
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
