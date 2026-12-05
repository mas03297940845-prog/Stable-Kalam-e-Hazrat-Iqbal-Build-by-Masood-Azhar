package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BookmarkDao {
    @Query("SELECT * FROM favorite_verses ORDER BY savedAt DESC")
    fun observeFavoriteVerses(): Flow<List<FavoriteVerseEntity>>

    @Query("SELECT * FROM favorite_verses WHERE verseId = :verseId LIMIT 1")
    suspend fun getFavoriteVerse(verseId: String): FavoriteVerseEntity?

    @Query("SELECT * FROM favorite_poems ORDER BY savedAt DESC")
    fun observeFavoritePoems(): Flow<List<FavoritePoemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavoriteVerse(entity: FavoriteVerseEntity)

    @Query("DELETE FROM favorite_verses WHERE verseId = :verseId")
    suspend fun deleteFavoriteVerse(verseId: String)

    @Query("UPDATE favorite_verses SET personalNote = :note WHERE verseId = :verseId")
    suspend fun updateVerseNote(verseId: String, note: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavoritePoem(entity: FavoritePoemEntity)

    @Query("DELETE FROM favorite_poems WHERE poemId = :poemId")
    suspend fun deleteFavoritePoem(poemId: String)

    // ذاتی بیاض (Custom Collections)
    @Query("SELECT * FROM byaaz_collections ORDER BY createdAt DESC")
    fun observeByaazCollections(): Flow<List<ByaazCollectionEntity>>

    @Query("SELECT * FROM byaaz_items ORDER BY addedAt DESC")
    fun observeAllByaazItems(): Flow<List<ByaazItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertByaazCollection(entity: ByaazCollectionEntity): Long

    @Query("DELETE FROM byaaz_collections WHERE id = :collectionId")
    suspend fun deleteByaazCollection(collectionId: Long)

    @Query("DELETE FROM byaaz_items WHERE collectionId = :collectionId")
    suspend fun deleteByaazItemsForCollection(collectionId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertByaazItem(entity: ByaazItemEntity)

    @Query("DELETE FROM byaaz_items WHERE collectionId = :collectionId AND verseId = :verseId")
    suspend fun deleteByaazItem(collectionId: Long, verseId: String)

    // Kulliyat Reading Progress & Streak Tracking
    @Query("SELECT * FROM read_poems ORDER BY lastReadAt DESC")
    fun observeReadPoems(): Flow<List<ReadPoemEntity>>

    @Query("SELECT * FROM read_poems WHERE poemId = :poemId LIMIT 1")
    suspend fun getReadPoem(poemId: String): ReadPoemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReadPoem(entity: ReadPoemEntity)

    @Query("SELECT * FROM reading_streak_days ORDER BY epochDay DESC")
    fun observeStreakDays(): Flow<List<ReadingStreakDayEntity>>

    @Query("SELECT * FROM reading_streak_days WHERE epochDay = :epochDay LIMIT 1")
    suspend fun getStreakDay(epochDay: Long): ReadingStreakDayEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStreakDay(entity: ReadingStreakDayEntity)
}
