package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "memory_progress",
    indices = [Index(value = ["dueEpochDay"]), Index(value = ["poemId"])]
)
data class MemoryProgressEntity(
    @PrimaryKey val verseId: String,
    val poemId: String,
    val repetitions: Int,
    val intervalDays: Int,
    val easeFactor: Float,
    val dueEpochDay: Long,
    val lastStage: Int,
    val totalReviews: Int,
    val lastReviewedAt: Long
)

@Entity(
    tableName = "saved_words",
    indices = [Index(value = ["dueEpochDay"])]
)
data class SavedWordEntity(
    @PrimaryKey val normalizedKey: String,
    val headword: String,
    val meaningsJson: String,
    val origin: String,
    val dictLabel: String,
    val repetitions: Int,
    val intervalDays: Int,
    val easeFactor: Float,
    val dueEpochDay: Long,
    val savedAt: Long
)

@Entity(
    tableName = "course_progress",
    primaryKeys = ["courseId", "lessonId"]
)
data class CourseProgressEntity(
    val courseId: String,
    val lessonId: String,
    val completedAt: Long
)

@Entity(
    tableName = "recitation_recordings",
    indices = [Index(value = ["poemId"])]
)
data class RecitationRecordingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val poemId: String,
    val titleUrdu: String,
    val filePath: String,
    val durationMs: Long,
    val createdAt: Long
)
