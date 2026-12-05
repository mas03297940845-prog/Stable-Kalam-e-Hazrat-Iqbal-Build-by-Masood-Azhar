package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorite_verses")
data class FavoriteVerseEntity(
    @PrimaryKey val verseId: String,
    val poemId: String,
    val personalNote: String = "",
    val savedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "favorite_poems")
data class FavoritePoemEntity(
    @PrimaryKey val poemId: String,
    val savedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "byaaz_collections")
data class ByaazCollectionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val nameUrdu: String,
    val descriptionUrdu: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "byaaz_items",
    primaryKeys = ["collectionId", "verseId"]
)
data class ByaazItemEntity(
    val collectionId: Long,
    val verseId: String,
    val poemId: String,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "read_poems")
data class ReadPoemEntity(
    @PrimaryKey val poemId: String,
    val firstReadAt: Long = System.currentTimeMillis(),
    val lastReadAt: Long = System.currentTimeMillis(),
    val readCount: Int = 1
)

@Entity(tableName = "reading_streak_days")
data class ReadingStreakDayEntity(
    @PrimaryKey val epochDay: Long,
    val poemsReadOnDay: Int = 1
)
