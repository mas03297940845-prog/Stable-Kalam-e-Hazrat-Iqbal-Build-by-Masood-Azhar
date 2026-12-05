package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SearchDao {
    @Query("SELECT COUNT(*) FROM poem_search_fts")
    suspend fun getIndexedPoemCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFtsPoems(entries: List<PoemFtsEntity>)

    @Query("DELETE FROM poem_search_fts")
    suspend fun clearFtsIndex()

    @Query("SELECT poemId FROM poem_search_fts WHERE poem_search_fts MATCH :matchQuery")
    suspend fun searchPoemIdsFts(matchQuery: String): List<String>

    @Query("SELECT * FROM recent_searches ORDER BY lastSearchedAt DESC LIMIT 12")
    fun observeRecentSearches(): Flow<List<RecentSearchEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRecentSearch(entity: RecentSearchEntity)

    @Query("DELETE FROM recent_searches WHERE queryText = :queryText")
    suspend fun deleteRecentSearch(queryText: String)

    @Query("DELETE FROM recent_searches")
    suspend fun clearRecentSearches()
}
