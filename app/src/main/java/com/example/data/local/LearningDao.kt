package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LearningDao {

    // Memorization (Hifz-e-Sher)
    @Query("SELECT * FROM memory_progress ORDER BY dueEpochDay ASC, lastReviewedAt ASC")
    fun observeAllMemoryProgress(): Flow<List<MemoryProgressEntity>>

    @Query("SELECT * FROM memory_progress WHERE verseId = :verseId LIMIT 1")
    suspend fun getMemoryProgress(verseId: String): MemoryProgressEntity?

    @Query("SELECT COUNT(*) FROM memory_progress WHERE dueEpochDay <= :todayEpochDay")
    fun observeDueMemoryCount(todayEpochDay: Long): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMemoryProgress(entity: MemoryProgressEntity)

    @Query("DELETE FROM memory_progress WHERE verseId = :verseId")
    suspend fun deleteMemoryProgress(verseId: String)

    // Saved Lughat Flashcards
    @Query("SELECT * FROM saved_words ORDER BY dueEpochDay ASC, savedAt DESC")
    fun observeSavedWords(): Flow<List<SavedWordEntity>>

    @Query("SELECT * FROM saved_words WHERE normalizedKey = :normalizedKey LIMIT 1")
    suspend fun getSavedWord(normalizedKey: String): SavedWordEntity?

    @Query("SELECT COUNT(*) FROM saved_words WHERE dueEpochDay <= :todayEpochDay")
    fun observeDueWordsCount(todayEpochDay: Long): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSavedWord(entity: SavedWordEntity)

    @Query("DELETE FROM saved_words WHERE normalizedKey = :normalizedKey")
    suspend fun deleteSavedWord(normalizedKey: String)

    // Guided Courses Progress (Rah-e-Iqbal)
    @Query("SELECT * FROM course_progress ORDER BY completedAt DESC")
    fun observeCourseProgress(): Flow<List<CourseProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCourseProgress(entity: CourseProgressEntity)

    @Query("DELETE FROM course_progress WHERE courseId = :courseId AND lessonId = :lessonId")
    suspend fun deleteCourseProgress(courseId: String, lessonId: String)

    // Local Recitation Recordings (Tilawat-e-Kalam)
    @Query("SELECT * FROM recitation_recordings WHERE poemId = :poemId ORDER BY createdAt DESC")
    fun observeRecordingsForPoem(poemId: String): Flow<List<RecitationRecordingEntity>>

    @Query("SELECT * FROM recitation_recordings ORDER BY createdAt DESC")
    fun observeAllRecordings(): Flow<List<RecitationRecordingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecording(entity: RecitationRecordingEntity): Long

    @Query("DELETE FROM recitation_recordings WHERE id = :id")
    suspend fun deleteRecordingById(id: Long)
}
