package com.example.data.repository

import android.content.Context
import com.example.data.curriculum.CurriculumProvider
import com.example.data.local.ArenaScoreEntity
import com.example.data.local.CompletedLearnSectionEntity
import com.example.data.local.ExerciseProgressEntity
import com.example.data.local.MockExamResultEntity
import com.example.data.local.ProgressDao
import com.example.data.local.UserPreferencesDataStore
import com.example.data.local.UserStatsPreferences
import com.example.data.local.VocabMasteryEntity
import com.example.data.model.ExamSkillArea
import com.example.data.model.VocabItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

data class UserProgressSummary(
    val totalXp: Int = 0,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val bestArenaCombo: Int = 0,
    val learnerName: String = "Lernender",
    val dailyGoalXp: Int = 100,
    val ttsSpeechRate: Float = 0.95f,
    val completedLearnSectionKeys: Set<String> = emptySet(),
    val exerciseProgressMap: Map<String, ExerciseProgressEntity> = emptyMap(),
    val vocabMasteryMap: Map<String, VocabMasteryEntity> = emptyMap(),
    val mockExamResults: List<MockExamResultEntity> = emptyList(),
    val arenaScores: List<ArenaScoreEntity> = emptyList(),
    val completedChapterIds: Set<Int> = emptySet(),
    val completedExercisesCount: Int = 0,
    val masteredVocabCount: Int = 0,
    val readinessPercent: Int = 0,
)

class LearningRepository(
    private val context: Context,
    private val dao: ProgressDao,
    private val userPrefs: UserPreferencesDataStore,
) {
    private val repoScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _vocabulary = MutableStateFlow<List<VocabItem>>(emptyList())
    val vocabulary: StateFlow<List<VocabItem>> = _vocabulary.asStateFlow()

    private val _vocabLoaded = MutableStateFlow(false)
    val vocabLoaded: StateFlow<Boolean> = _vocabLoaded.asStateFlow()

    init {
        repoScope.launch {
            val loaded = CurriculumProvider.loadVocabulary(context)
            _vocabulary.value = loaded
            _vocabLoaded.value = true
        }
    }

    private data class RoomProgressSnapshot(
        val learnSections: List<CompletedLearnSectionEntity>,
        val exercises: List<ExerciseProgressEntity>,
        val vocab: List<VocabMasteryEntity>,
        val exams: List<MockExamResultEntity>,
        val arena: List<ArenaScoreEntity>,
    )

    private val roomSnapshotFlow: Flow<RoomProgressSnapshot> = combine(
        dao.observeCompletedLearnSections(),
        dao.observeExerciseProgress(),
        dao.observeVocabMastery(),
        dao.observeMockExamResults(),
        dao.observeArenaScores(),
    ) { learn, ex, vocab, exams, arena ->
        RoomProgressSnapshot(learn, ex, vocab, exams, arena)
    }

    val progressSummary: StateFlow<UserProgressSummary> = combine(
        userPrefs.userStatsFlow,
        roomSnapshotFlow,
        _vocabulary,
    ) { prefs: UserStatsPreferences, room: RoomProgressSnapshot, vocabList: List<VocabItem> ->
        val learnKeys = room.learnSections.map { it.sectionKey }.toSet()
        val exerciseMap = room.exercises.associateBy { it.exerciseId }
        val vocabMap = room.vocab.associateBy { it.vocabId }

        val completedExCount = exerciseMap.values.count { it.isCompleted && it.isCorrect }
        val masteredVocabCount = vocabMap.values.count { it.masteryLevel >= 2 }
        val learningVocabCount = vocabMap.values.count { it.masteryLevel == 1 }

        val completedChapters = CurriculumProvider.chapters
            .filter { ch ->
                val allLearnDone = ch.learnSections.isNotEmpty() &&
                    ch.learnSections.all { it.id in learnKeys }
                val allPracticeDone = ch.practiceExercises.isNotEmpty() &&
                    ch.practiceExercises.all { exerciseMap[it.id]?.isCorrect == true }
                allLearnDone && allPracticeDone
            }
            .map { it.id }
            .toSet()

        val readiness = computeReadinessPercent(
            completedLearnCount = learnKeys.size,
            completedExercisesCount = completedExCount,
            masteredVocabCount = masteredVocabCount,
            learningVocabCount = learningVocabCount,
            totalVocabCount = vocabList.size.coerceAtLeast(1),
            examResults = room.exams,
        )

        UserProgressSummary(
            totalXp = prefs.totalXp,
            currentStreak = prefs.currentStreak,
            bestStreak = prefs.bestStreak,
            bestArenaCombo = prefs.bestArenaCombo,
            learnerName = prefs.learnerName,
            dailyGoalXp = prefs.dailyGoalXp,
            ttsSpeechRate = prefs.ttsSpeechRate,
            completedLearnSectionKeys = learnKeys,
            exerciseProgressMap = exerciseMap,
            vocabMasteryMap = vocabMap,
            mockExamResults = room.exams,
            arenaScores = room.arena,
            completedChapterIds = completedChapters,
            completedExercisesCount = completedExCount,
            masteredVocabCount = masteredVocabCount,
            readinessPercent = readiness,
        )
    }.stateIn(
        scope = repoScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UserProgressSummary(),
    )

    private fun computeReadinessPercent(
        completedLearnCount: Int,
        completedExercisesCount: Int,
        masteredVocabCount: Int,
        learningVocabCount: Int,
        totalVocabCount: Int,
        examResults: List<MockExamResultEntity>,
    ): Int {
        if (completedLearnCount == 0 &&
            completedExercisesCount == 0 &&
            masteredVocabCount == 0 &&
            learningVocabCount == 0 &&
            examResults.isEmpty()
        ) {
            return 0
        }

        val totalLearn = CurriculumProvider.totalLearnSectionsCount.coerceAtLeast(1)
        val totalPractice = CurriculumProvider.totalPracticeExercisesCount.coerceAtLeast(1)
        val totalExams = CurriculumProvider.mockExams.size.coerceAtLeast(1)

        val learnFraction = (completedLearnCount.toFloat() / totalLearn).coerceIn(0f, 1f)
        val practiceFraction = (completedExercisesCount.toFloat() / totalPractice).coerceIn(0f, 1f)
        val vocabScore = (masteredVocabCount + learningVocabCount * 0.4f) / totalVocabCount
        val vocabFraction = vocabScore.coerceIn(0f, 1f)

        val passedExamIds = examResults
            .filter { it.maxScore > 0 && (it.score.toFloat() / it.maxScore) >= 0.6f }
            .map { it.examId }
            .toSet()
        val examFraction = (passedExamIds.size.toFloat() / totalExams).coerceIn(0f, 1f)

        val weighted = (learnFraction * 30f) +
            (practiceFraction * 35f) +
            (vocabFraction * 20f) +
            (examFraction * 15f)
        return weighted.roundToInt().coerceIn(0, 100)
    }

    suspend fun markLearnSectionCompleted(chapterId: Int, sectionId: String): Int =
        withContext(Dispatchers.IO) {
            val alreadyCompleted = sectionId in progressSummary.value.completedLearnSectionKeys
            dao.upsertLearnSection(
                CompletedLearnSectionEntity(
                    sectionKey = sectionId,
                    chapterId = chapterId,
                    completedAtMillis = System.currentTimeMillis(),
                ),
            )
            if (!alreadyCompleted) {
                userPrefs.recordLearningActivity(xpDelta = 20)
                20
            } else {
                0
            }
        }

    suspend fun recordExerciseAttempt(
        chapterId: Int,
        exerciseId: String,
        isCorrect: Boolean,
    ): Int = withContext(Dispatchers.IO) {
        val prev = dao.getExerciseProgress(exerciseId)
        val wasAlreadyCorrect = prev?.isCorrect == true
        dao.upsertExerciseProgress(
            ExerciseProgressEntity(
                exerciseId = exerciseId,
                chapterId = chapterId,
                isCompleted = prev?.isCompleted == true || isCorrect,
                isCorrect = prev?.isCorrect == true || isCorrect,
                attempts = (prev?.attempts ?: 0) + 1,
                completedAtMillis = System.currentTimeMillis(),
            ),
        )
        if (isCorrect && !wasAlreadyCorrect) {
            userPrefs.recordLearningActivity(xpDelta = 15)
            15
        } else {
            0
        }
    }

    suspend fun setVocabMastery(
        vocabId: String,
        chapterId: Int,
        newLevel: Int,
    ): Int = withContext(Dispatchers.IO) {
        val prev = dao.getVocabMastery(vocabId)
        val clamped = newLevel.coerceIn(0, 2)
        val firstMastery = clamped == 2 && (prev?.masteryLevel ?: 0) < 2
        dao.upsertVocabMastery(
            VocabMasteryEntity(
                vocabId = vocabId,
                chapterId = chapterId,
                masteryLevel = clamped,
                timesReviewed = (prev?.timesReviewed ?: 0) + 1,
                isBookmarked = prev?.isBookmarked ?: false,
                updatedAtMillis = System.currentTimeMillis(),
            ),
        )
        if (firstMastery) {
            userPrefs.recordLearningActivity(xpDelta = 10)
            10
        } else {
            0
        }
    }

    suspend fun toggleVocabBookmark(vocabId: String, chapterId: Int) = withContext(Dispatchers.IO) {
        val prev = dao.getVocabMastery(vocabId)
        dao.upsertVocabMastery(
            VocabMasteryEntity(
                vocabId = vocabId,
                chapterId = chapterId,
                masteryLevel = prev?.masteryLevel ?: 0,
                timesReviewed = prev?.timesReviewed ?: 0,
                isBookmarked = !(prev?.isBookmarked ?: false),
                updatedAtMillis = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun recordMockExamResult(
        examId: String,
        skillArea: ExamSkillArea,
        score: Int,
        maxScore: Int,
    ): Int = withContext(Dispatchers.IO) {
        val xp = (score * 12).coerceAtLeast(if (score > 0) 15 else 0)
        dao.insertMockExamResult(
            MockExamResultEntity(
                examId = examId,
                skillArea = skillArea.name,
                score = score,
                maxScore = maxScore,
                xpEarned = xp,
                completedAtMillis = System.currentTimeMillis(),
            ),
        )
        if (xp > 0) {
            userPrefs.recordLearningActivity(xpDelta = xp)
        }
        xp
    }

    suspend fun recordArenaResult(
        mode: String,
        score: Int,
        maxCombo: Int,
        accuracyPercent: Int,
        xpEarned: Int,
    ) = withContext(Dispatchers.IO) {
        dao.insertArenaScore(
            ArenaScoreEntity(
                mode = mode,
                score = score,
                maxCombo = maxCombo,
                accuracyPercent = accuracyPercent,
                xpEarned = xpEarned,
                playedAtMillis = System.currentTimeMillis(),
            ),
        )
        if (xpEarned > 0 || maxCombo > 0) {
            userPrefs.recordLearningActivity(xpDelta = xpEarned, comboAchieved = maxCombo)
        }
    }

    suspend fun updateProfileSettings(
        learnerName: String,
        dailyGoalXp: Int,
        ttsSpeechRate: Float,
    ) = withContext(Dispatchers.IO) {
        userPrefs.updateProfileSettings(learnerName, dailyGoalXp, ttsSpeechRate)
    }

    suspend fun resetAllProgress() = withContext(Dispatchers.IO) {
        dao.clearAllProgress()
        userPrefs.resetAll()
    }
}
