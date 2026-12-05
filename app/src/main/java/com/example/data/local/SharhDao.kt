package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SharhDao {
    @Query("SELECT COUNT(*) FROM sharh_entries")
    suspend fun getSharhCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSharhEntries(entries: List<SharhEntryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSharhWords(words: List<SharhWordEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuranRefs(refs: List<QuranRefEntity>)

    @Query("DELETE FROM sharh_entries")
    suspend fun clearSharhEntries()

    @Query("DELETE FROM sharh_words")
    suspend fun clearSharhWords()

    @Query("SELECT * FROM sharh_entries WHERE poemId = :poemId ORDER BY coupletIndex ASC")
    suspend fun getSharhForPoem(poemId: String): List<SharhEntryEntity>

    @Query("SELECT * FROM sharh_entries WHERE poemId = :poemId ORDER BY coupletIndex ASC")
    fun observeSharhForPoem(poemId: String): Flow<List<SharhEntryEntity>>

    @Query("SELECT DISTINCT poemId FROM sharh_entries")
    fun observePoemIdsWithSharh(): Flow<List<String>>

    @Query("SELECT * FROM sharh_entries")
    fun observeAllSharhEntries(): Flow<List<SharhEntryEntity>>

    @Query("SELECT * FROM sharh_words WHERE sharhId = :sharhId")
    suspend fun getWordsForSharh(sharhId: String): List<SharhWordEntity>

    @Query("SELECT * FROM quran_refs WHERE id IN (:ids)")
    suspend fun getQuranRefsByIds(ids: List<String>): List<QuranRefEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCorrectionDraft(draft: CorrectionDraftEntity): Long

    @Query("SELECT * FROM correction_drafts ORDER BY createdAt DESC")
    fun observeCorrectionDrafts(): Flow<List<CorrectionDraftEntity>>
}
