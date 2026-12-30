package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "completed_learn_sections")
data class CompletedLearnSectionEntity(
    @PrimaryKey val sectionKey: String,
    val chapterId: Int,
    val completedAtMillis: Long,
)

@Entity(tableName = "exercise_progress")
data class ExerciseProgressEntity(
    @PrimaryKey val exerciseId: String,
    val chapterId: Int,
    val isCompleted: Boolean,
    val isCorrect: Boolean,
    val attempts: Int,
    val completedAtMillis: Long,
)

@Entity(tableName = "vocab_mastery")
data class VocabMasteryEntity(
    @PrimaryKey val vocabId: String,
    val chapterId: Int,
    val masteryLevel: Int, // 0 = unseen, 1 = learning, 2 = mastered
    val timesReviewed: Int,
    val isBookmarked: Boolean,
    val updatedAtMillis: Long,
)

@Entity(tableName = "mock_exam_results")
data class MockExamResultEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val examId: String,
    val skillArea: String,
    val score: Int,
    val maxScore: Int,
    val xpEarned: Int,
    val completedAtMillis: Long,
)

@Entity(tableName = "arena_scores")
data class ArenaScoreEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val mode: String,
    val score: Int,
    val maxCombo: Int,
    val accuracyPercent: Int,
    val xpEarned: Int,
    val playedAtMillis: Long,
)
