package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface ProgressDao {

    @Query("SELECT * FROM completed_learn_sections")
    fun observeCompletedLearnSections(): Flow<List<CompletedLearnSectionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLearnSection(entity: CompletedLearnSectionEntity)

    @Query("SELECT * FROM exercise_progress")
    fun observeExerciseProgress(): Flow<List<ExerciseProgressEntity>>

    @Query("SELECT * FROM exercise_progress WHERE exerciseId = :exerciseId LIMIT 1")
    suspend fun getExerciseProgress(exerciseId: String): ExerciseProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertExerciseProgress(entity: ExerciseProgressEntity)

    @Query("SELECT * FROM vocab_mastery")
    fun observeVocabMastery(): Flow<List<VocabMasteryEntity>>

    @Query("SELECT * FROM vocab_mastery WHERE vocabId = :vocabId LIMIT 1")
    suspend fun getVocabMastery(vocabId: String): VocabMasteryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVocabMastery(entity: VocabMasteryEntity)

    @Query("SELECT * FROM mock_exam_results ORDER BY completedAtMillis DESC")
    fun observeMockExamResults(): Flow<List<MockExamResultEntity>>

    @Insert
    suspend fun insertMockExamResult(entity: MockExamResultEntity)

    @Query("SELECT * FROM arena_scores ORDER BY playedAtMillis DESC")
    fun observeArenaScores(): Flow<List<ArenaScoreEntity>>

    @Insert
    suspend fun insertArenaScore(entity: ArenaScoreEntity)

    @Query("DELETE FROM completed_learn_sections")
    suspend fun deleteAllLearnSections()

    @Query("DELETE FROM exercise_progress")
    suspend fun deleteAllExercises()

    @Query("DELETE FROM vocab_mastery")
    suspend fun deleteAllVocabMastery()

    @Query("DELETE FROM mock_exam_results")
    suspend fun deleteAllMockExamResults()

    @Query("DELETE FROM arena_scores")
    suspend fun deleteAllArenaScores()

    @Transaction
    suspend fun clearAllProgress() {
        deleteAllLearnSections()
        deleteAllExercises()
        deleteAllVocabMastery()
        deleteAllMockExamResults()
        deleteAllArenaScores()
    }
}
