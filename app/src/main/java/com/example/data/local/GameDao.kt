package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {

    @Query("SELECT * FROM game_stats WHERE id = 'global' LIMIT 1")
    fun observeGlobalStats(): Flow<GameStatEntity?>

    @Query("SELECT * FROM game_stats WHERE id = 'global' LIMIT 1")
    suspend fun getGlobalStats(): GameStatEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGlobalStats(entity: GameStatEntity)

    @Query("SELECT * FROM game_sessions ORDER BY playedAt DESC LIMIT 50")
    fun observeRecentSessions(): Flow<List<GameSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(entity: GameSessionEntity): Long

    @Query("SELECT * FROM game_badges ORDER BY unlockedAt DESC")
    fun observeBadges(): Flow<List<BadgeEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertBadge(entity: BadgeEntity)
}
