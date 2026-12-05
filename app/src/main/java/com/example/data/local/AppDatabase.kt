package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        FavoriteVerseEntity::class,
        FavoritePoemEntity::class,
        ByaazCollectionEntity::class,
        ByaazItemEntity::class,
        ReadPoemEntity::class,
        ReadingStreakDayEntity::class,
        PoemFtsEntity::class,
        RecentSearchEntity::class,
        SharhEntryEntity::class,
        SharhWordEntity::class,
        QuranRefEntity::class,
        CorrectionDraftEntity::class,
        MemoryProgressEntity::class,
        SavedWordEntity::class,
        CourseProgressEntity::class,
        RecitationRecordingEntity::class,
        GameSessionEntity::class,
        GameStatEntity::class,
        BadgeEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun bookmarkDao(): BookmarkDao
    abstract fun searchDao(): SearchDao
    abstract fun sharhDao(): SharhDao
    abstract fun learningDao(): LearningDao
    abstract fun gameDao(): GameDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `byaaz_collections` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `nameUrdu` TEXT NOT NULL,
                        `descriptionUrdu` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `byaaz_items` (
                        `collectionId` INTEGER NOT NULL,
                        `verseId` TEXT NOT NULL,
                        `poemId` TEXT NOT NULL,
                        `addedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`collectionId`, `verseId`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `read_poems` (
                        `poemId` TEXT NOT NULL,
                        `firstReadAt` INTEGER NOT NULL,
                        `lastReadAt` INTEGER NOT NULL,
                        `readCount` INTEGER NOT NULL,
                        PRIMARY KEY(`poemId`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `reading_streak_days` (
                        `epochDay` INTEGER NOT NULL,
                        `poemsReadOnDay` INTEGER NOT NULL,
                        PRIMARY KEY(`epochDay`)
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE VIRTUAL TABLE IF NOT EXISTS `poem_search_fts` USING FTS4(
                        `poemId` TEXT NOT NULL,
                        `language` TEXT NOT NULL,
                        `bookUrdu` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `titleDisplay` TEXT NOT NULL,
                        `normalizedUrdu` TEXT NOT NULL,
                        `englishText` TEXT NOT NULL,
                        `romanText` TEXT NOT NULL,
                        tokenize=unicode61
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `recent_searches` (
                        `queryText` TEXT NOT NULL,
                        `lastSearchedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`queryText`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `sharh_entries` (
                        `id` TEXT NOT NULL,
                        `poemId` TEXT NOT NULL,
                        `coupletIndex` INTEGER NOT NULL,
                        `lughatNotesJson` TEXT NOT NULL,
                        `mafhoom` TEXT NOT NULL,
                        `tashreeh` TEXT NOT NULL,
                        `background` TEXT NOT NULL,
                        `quranicRefsJson` TEXT NOT NULL,
                        `historicalRefsJson` TEXT NOT NULL,
                        `conceptIdsJson` TEXT NOT NULL,
                        `sourceId` TEXT NOT NULL,
                        `authorLabel` TEXT NOT NULL,
                        `reviewStatus` TEXT NOT NULL,
                        `language` TEXT NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_sharh_entries_poemId` ON `sharh_entries` (`poemId`)")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `sharh_words` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `sharhId` TEXT NOT NULL,
                        `word` TEXT NOT NULL,
                        `meaning` TEXT NOT NULL,
                        `origin` TEXT NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_sharh_words_sharhId` ON `sharh_words` (`sharhId`)")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `quran_refs` (
                        `id` TEXT NOT NULL,
                        `surah` TEXT NOT NULL,
                        `ayah` TEXT NOT NULL,
                        `arabicText` TEXT NOT NULL,
                        `urduMeaning` TEXT NOT NULL,
                        `sourceId` TEXT NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `correction_drafts` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `targetType` TEXT NOT NULL,
                        `bookUrdu` TEXT NOT NULL,
                        `poemId` TEXT NOT NULL,
                        `poemTitleUrdu` TEXT NOT NULL,
                        `coupletIndex` INTEGER NOT NULL,
                        `excerpt` TEXT NOT NULL,
                        `userNote` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `memory_progress` (
                        `verseId` TEXT NOT NULL,
                        `poemId` TEXT NOT NULL,
                        `repetitions` INTEGER NOT NULL,
                        `intervalDays` INTEGER NOT NULL,
                        `easeFactor` REAL NOT NULL,
                        `dueEpochDay` INTEGER NOT NULL,
                        `lastStage` INTEGER NOT NULL,
                        `totalReviews` INTEGER NOT NULL,
                        `lastReviewedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`verseId`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_memory_progress_dueEpochDay` ON `memory_progress` (`dueEpochDay`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_memory_progress_poemId` ON `memory_progress` (`poemId`)")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `saved_words` (
                        `normalizedKey` TEXT NOT NULL,
                        `headword` TEXT NOT NULL,
                        `meaningsJson` TEXT NOT NULL,
                        `origin` TEXT NOT NULL,
                        `dictLabel` TEXT NOT NULL,
                        `repetitions` INTEGER NOT NULL,
                        `intervalDays` INTEGER NOT NULL,
                        `easeFactor` REAL NOT NULL,
                        `dueEpochDay` INTEGER NOT NULL,
                        `savedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`normalizedKey`)
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_saved_words_dueEpochDay` ON `saved_words` (`dueEpochDay`)")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `course_progress` (
                        `courseId` TEXT NOT NULL,
                        `lessonId` TEXT NOT NULL,
                        `completedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`courseId`, `lessonId`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `recitation_recordings` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `poemId` TEXT NOT NULL,
                        `titleUrdu` TEXT NOT NULL,
                        `filePath` TEXT NOT NULL,
                        `durationMs` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_recitation_recordings_poemId` ON `recitation_recordings` (`poemId`)")
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `game_sessions` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `gameModeId` TEXT NOT NULL,
                        `score` INTEGER NOT NULL,
                        `totalQuestions` INTEGER NOT NULL,
                        `xpEarned` INTEGER NOT NULL,
                        `durationSeconds` INTEGER NOT NULL,
                        `isDailyChallenge` INTEGER NOT NULL,
                        `playedAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_game_sessions_gameModeId` ON `game_sessions` (`gameModeId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_game_sessions_playedAt` ON `game_sessions` (`playedAt`)")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `game_stats` (
                        `id` TEXT NOT NULL,
                        `totalXp` INTEGER NOT NULL,
                        `gamesPlayed` INTEGER NOT NULL,
                        `bestStreak` INTEGER NOT NULL,
                        `dailyCompletedDay` INTEGER NOT NULL,
                        `lastPlayedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `game_badges` (
                        `badgeId` TEXT NOT NULL,
                        `titleUrdu` TEXT NOT NULL,
                        `subtitleUrdu` TEXT NOT NULL,
                        `unlockedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`badgeId`)
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "kalam_qalandar_offline.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
