package com.example

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppDatabase
import com.example.data.local.CorpusAndSharhSeeder
import com.example.data.local.CorrectionDraftEntity
import com.example.data.local.GameSessionEntity
import com.example.data.local.GameStatEntity
import com.example.data.local.RecentSearchEntity
import com.example.data.repository.KalamRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import kotlin.system.measureTimeMillis

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class RoomMigrationAndFtsTest {

    @Test
    fun migration_2_to_3_preserves_legacy_data_and_creates_fts_and_sharh_tables() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbFile = File(context.cacheDir, "test_mig_v2_v3_${System.nanoTime()}.db")
        if (dbFile.exists()) dbFile.delete()

        // Create authentic v2 SQLite DB directly and seed rows into all 6 v2 entities
        val legacyDb = SQLiteDatabase.openOrCreateDatabase(dbFile, null)
        legacyDb.execSQL(
            """
            CREATE TABLE `favorite_verses` (
                `verseId` TEXT NOT NULL PRIMARY KEY,
                `poemId` TEXT NOT NULL,
                `personalNote` TEXT NOT NULL,
                `savedAt` INTEGER NOT NULL
            )
            """.trimIndent()
        )
        legacyDb.execSQL(
            """
            CREATE TABLE `favorite_poems` (
                `poemId` TEXT NOT NULL PRIMARY KEY,
                `savedAt` INTEGER NOT NULL
            )
            """.trimIndent()
        )
        legacyDb.execSQL(
            """
            CREATE TABLE `byaaz_collections` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `nameUrdu` TEXT NOT NULL,
                `descriptionUrdu` TEXT NOT NULL,
                `createdAt` INTEGER NOT NULL
            )
            """.trimIndent()
        )
        legacyDb.execSQL(
            """
            CREATE TABLE `byaaz_items` (
                `collectionId` INTEGER NOT NULL,
                `verseId` TEXT NOT NULL,
                `poemId` TEXT NOT NULL,
                `addedAt` INTEGER NOT NULL,
                PRIMARY KEY(`collectionId`, `verseId`)
            )
            """.trimIndent()
        )
        legacyDb.execSQL(
            """
            CREATE TABLE `read_poems` (
                `poemId` TEXT NOT NULL PRIMARY KEY,
                `firstReadAt` INTEGER NOT NULL,
                `lastReadAt` INTEGER NOT NULL,
                `readCount` INTEGER NOT NULL
            )
            """.trimIndent()
        )
        legacyDb.execSQL(
            """
            CREATE TABLE `reading_streak_days` (
                `epochDay` INTEGER NOT NULL PRIMARY KEY,
                `poemsReadOnDay` INTEGER NOT NULL
            )
            """.trimIndent()
        )

        legacyDb.execSQL(
            "INSERT INTO favorite_verses VALUES ('bang_1_v1', 'bang_1', 'میرا پسندیدہ شعر', 1700000000)"
        )
        legacyDb.execSQL("INSERT INTO favorite_poems VALUES ('bang_1', 1700000000)")
        legacyDb.execSQL("INSERT INTO byaaz_collections VALUES (7, 'خودی کی بیاض', 'منتخب اشعار', 1700000000)")
        legacyDb.execSQL("INSERT INTO byaaz_items VALUES (7, 'bang_1_v1', 'bang_1', 1700000000)")
        legacyDb.execSQL("INSERT INTO read_poems VALUES ('bang_1', 1700000000, 1700000000, 3)")
        legacyDb.execSQL("INSERT INTO reading_streak_days VALUES (20000, 2)")
        legacyDb.version = 2
        legacyDb.close()

        val migrated = Room.databaseBuilder(context, AppDatabase::class.java, dbFile.absolutePath)
            .addMigrations(
                AppDatabase.MIGRATION_1_2,
                AppDatabase.MIGRATION_2_3,
                AppDatabase.MIGRATION_3_4,
                AppDatabase.MIGRATION_4_5
            )
            .allowMainThreadQueries()
            .build()

        try {
            val savedVerses = migrated.bookmarkDao().observeFavoriteVerses().first()
            assertEquals(1, savedVerses.size)
            assertEquals("میرا پسندیدہ شعر", savedVerses.first().personalNote)

            val savedPoems = migrated.bookmarkDao().observeFavoritePoems().first()
            assertEquals(1, savedPoems.size)

            val collections = migrated.bookmarkDao().observeByaazCollections().first()
            assertEquals("خودی کی بیاض", collections.first().nameUrdu)

            val byaazItems = migrated.bookmarkDao().observeAllByaazItems().first()
            assertEquals(1, byaazItems.size)

            val readPoem = migrated.bookmarkDao().getReadPoem("bang_1")
            assertEquals(3, readPoem?.readCount)

            val streak = migrated.bookmarkDao().getStreakDay(20000L)
            assertEquals(2, streak?.poemsReadOnDay)

            // Confirm new v3 tables are functional
            migrated.searchDao().upsertRecentSearch(RecentSearchEntity("شاہیں"))
            assertEquals(listOf("شاہیں"), migrated.searchDao().observeRecentSearches().first().map { it.queryText })

            val draftId = migrated.sharhDao().insertCorrectionDraft(
                CorrectionDraftEntity(
                    targetType = "COUPLET",
                    bookUrdu = "بالِ جبریل",
                    poemId = "bal_1",
                    poemTitleUrdu = "دعا",
                    coupletIndex = 1,
                    excerpt = "ستاروں سے آگے جہاں اور بھی ہیں",
                    userNote = "ٹیسٹ نوٹ"
                )
            )
            assertTrue(draftId > 0L)
            assertEquals(1, migrated.sharhDao().observeCorrectionDrafts().first().size)
            assertEquals(0, migrated.learningDao().observeAllMemoryProgress().first().size)

            migrated.gameDao().upsertGlobalStats(GameStatEntity(totalXp = 45, gamesPlayed = 1, bestStreak = 3))
            migrated.gameDao().insertSession(GameSessionEntity(gameModeId = "misra_completion", score = 3, totalQuestions = 5, xpEarned = 45, durationSeconds = 20))
            assertEquals(45, migrated.gameDao().observeGlobalStats().first()?.totalXp)
            assertEquals(1, migrated.gameDao().observeRecentSessions().first().size)
        } finally {
            migrated.close()
            dbFile.delete()
        }
    }

    @Test
    fun fts4_indexes_all_poems_and_searches_under_80ms() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        try {
            val repository = KalamRepository(
                bookmarkDao = db.bookmarkDao(),
                context = context,
                searchDao = db.searchDao(),
                sharhDao = db.sharhDao()
            )

            assertEquals(1568, repository.allPoems.size)
            CorpusAndSharhSeeder.ensureSeeded(db, repository.allPoems, context)
            assertEquals(1568, db.searchDao().getIndexedPoemCount())
            assertTrue(db.sharhDao().getSharhCount() > 0)

            // Warm FTS lazy caches once before strict sub-80ms query timing check
            val warm = repository.searchPoemsFast(query = "شاہیں")
            assertTrue(warm.isNotEmpty())

            lateinit var resultsMulti: List<com.example.model.PoemSearchResult>
            val elapsedMs = measureTimeMillis {
                resultsMulti = repository.searchPoemsFast(query = "خُودِی شاہين")
            }
            assertTrue("Expected multi-word normalized FTS query match", resultsMulti.isNotEmpty())
            assertTrue("Expected FTS4 search under 80 ms, got ${elapsedMs}ms", elapsedMs < 80L)
            assertTrue(
                "Expected snippet context on FTS search result",
                resultsMulti.any { it.snippetUrdu.isNotBlank() }
            )

            // Prefix match
            val prefixResults = repository.searchPoemsFast(query = "شاہی")
            assertTrue(prefixResults.isNotEmpty())

            // Roman-Urdu fallback match
            val romanResults = repository.searchPoemsFast(query = "shahin")
            assertTrue("Expected Roman-Urdu fallback match for 'shahin'", romanResults.isNotEmpty())

            // English match
            val englishResults = repository.searchPoemsFast(query = "falcon")
            assertTrue("Expected English fallback match for 'falcon'", englishResults.isNotEmpty())
        } finally {
            db.close()
        }
    }
}
