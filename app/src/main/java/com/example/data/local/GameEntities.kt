package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "game_sessions",
    indices = [Index("gameModeId"), Index("playedAt")]
)
data class GameSessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val gameModeId: String,
    val score: Int,
    val totalQuestions: Int,
    val xpEarned: Int,
    val durationSeconds: Int,
    val isDailyChallenge: Boolean = false,
    val playedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "game_stats")
data class GameStatEntity(
    @PrimaryKey
    val id: String = "global",
    val totalXp: Int = 0,
    val gamesPlayed: Int = 0,
    val bestStreak: Int = 0,
    val dailyCompletedDay: Long = 0L,
    val lastPlayedAt: Long = 0L
)

@Entity(tableName = "game_badges")
data class BadgeEntity(
    @PrimaryKey
    val badgeId: String,
    val titleUrdu: String,
    val subtitleUrdu: String,
    val unlockedAt: Long = System.currentTimeMillis()
)
