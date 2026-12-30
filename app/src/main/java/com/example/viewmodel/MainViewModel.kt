package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.GermanTtsManager
import com.example.data.curriculum.CurriculumProvider
import com.example.data.curriculum.GrammarLesson
import com.example.data.model.ArticleGender
import com.example.data.model.ChapterContent
import com.example.data.model.ExamSkillArea
import com.example.data.model.MockExamModule
import com.example.data.model.PracticeExercise
import com.example.data.model.VocabItem
import com.example.data.repository.LearningRepository
import com.example.data.repository.UserProgressSummary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class VocabArticleFilter(val label: String) {
    ALL("All"),
    DER("der"),
    DIE("die"),
    DAS("das"),
    OTHER("Verbs & More"),
}

enum class VocabStudyMode(val label: String) {
    BROWSE("Browse"),
    FLASHCARDS("Flashcards"),
    QUICK_QUIZ("Quick Quiz"),
}

data class WortschatzUiState(
    val query: String = "",
    val selectedChapter: Int = 0, // 0 = All Chapters
    val articleFilter: VocabArticleFilter = VocabArticleFilter.ALL,
    val selectedTheme: String = "All",
    val bookmarkedOnly: Boolean = false,
    val studyMode: VocabStudyMode = VocabStudyMode.BROWSE,
    val flashcardIndex: Int = 0,
    val flashcardRevealed: Boolean = false,
    val quizQuestions: List<TranslationSprintQuestion> = emptyList(),
    val quizIndex: Int = 0,
    val quizSelectedOption: Int? = null,
    val quizCorrectCount: Int = 0,
    val quizFinished: Boolean = false,
)

data class ArenaSessionState(
    val activeMode: ArenaMode? = null,
    val articleQuestions: List<ArticleBlitzQuestion> = emptyList(),
    val listeningQuestions: List<ListeningLabQuestion> = emptyList(),
    val verbQuestions: List<VerbTrainerQuestion> = emptyList(),
    val translationQuestions: List<TranslationSprintQuestion> = emptyList(),
    val sentenceQuestions: List<SentenceBuilderQuestion> = emptyList(),
    val bossQuestions: List<BossQuizQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOptionIndex: Int? = null,
    val selectedTokens: List<Int> = emptyList(),
    val answerSubmitted: Boolean = false,
    val lastAnswerCorrect: Boolean? = null,
    val scoreCount: Int = 0,
    val currentCombo: Int = 0,
    val maxCombo: Int = 0,
    val sessionXpEarned: Int = 0,
    val isFinished: Boolean = false,
) {
    val totalQuestions: Int
        get() = when (activeMode) {
            ArenaMode.ARTICLE_BLITZ -> articleQuestions.size
            ArenaMode.LISTENING_LAB -> listeningQuestions.size
            ArenaMode.VERB_TRAINER -> verbQuestions.size
            ArenaMode.TRANSLATION_SPRINT -> translationQuestions.size
            ArenaMode.SENTENCE_BUILDER -> sentenceQuestions.size
            ArenaMode.BOSS_QUIZ -> bossQuestions.size
            null -> 0
        }
}

data class EmailEvaluation(
    val wordCount: Int,
    val hasGreeting: Boolean,
    val hasClosing: Boolean,
    val coversWhy: Boolean,
    val coversWhere: Boolean,
    val coversMeeting: Boolean,
    val estimatedPointsOutOf10: Int,
)

data class MockExamSessionState(
    val examId: String? = null,
    val selectedOptions: Map<String, Int> = emptyMap(),
    val submittedQuestionIds: Set<String> = emptySet(),
    val listenPlayCounts: Map<String, Int> = emptyMap(),
    val formInputs: Map<String, String> = emptyMap(),
    val formChecked: Boolean = false,
    val emailDraft: String = "",
    val emailEvaluation: EmailEvaluation? = null,
    val lastSavedXp: Int? = null,
)

data class MainUiState(
    val progress: UserProgressSummary = UserProgressSummary(),
    val vocabulary: List<VocabItem> = emptyList(),
    val vocabLoaded: Boolean = false,
    val ttsReady: Boolean = false,
    val activeUtteranceKey: String? = null,
    val ttsStatusMessage: String? = null,
)

class MainViewModel(
    private val repository: LearningRepository,
    private val ttsManager: GermanTtsManager,
) : ViewModel() {

    val chapters: List<ChapterContent> = CurriculumProvider.chapters
    val plattformen = CurriculumProvider.plattformen
    val mockExams: List<MockExamModule> = CurriculumProvider.mockExams
    val grammarLessons: List<GrammarLesson> = CurriculumProvider.grammarLessons

    private val _wortschatzState = MutableStateFlow(WortschatzUiState())
    val wortschatzState: StateFlow<WortschatzUiState> = _wortschatzState.asStateFlow()

    private val _arenaState = MutableStateFlow(ArenaSessionState())
    val arenaState: StateFlow<ArenaSessionState> = _arenaState.asStateFlow()

    private val _examSessionState = MutableStateFlow(MockExamSessionState())
    val examSessionState: StateFlow<MockExamSessionState> = _examSessionState.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    val uiState: StateFlow<MainUiState> = combine(
        repository.progressSummary,
        repository.vocabulary,
        repository.vocabLoaded,
        ttsManager.isReady,
        ttsManager.activeUtteranceKey,
    ) { progress, vocab, loaded, ttsReady, activeKey ->
        MainUiState(
            progress = progress,
            vocabulary = vocab,
            vocabLoaded = loaded,
            ttsReady = ttsReady,
            activeUtteranceKey = activeKey,
            ttsStatusMessage = ttsManager.statusMessage.value,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MainUiState(),
    )

    fun speakGerman(text: String, utteranceKey: String) {
        val rate = uiState.value.progress.ttsSpeechRate
        ttsManager.speak(text = text, utteranceKey = utteranceKey, speechRate = rate)
    }

    fun stopSpeech() {
        ttsManager.stop()
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    // --- Chapter Learn & Practice actions ---

    fun markLearnSectionCompleted(chapterId: Int, sectionId: String) {
        viewModelScope.launch {
            val xp = repository.markLearnSectionCompleted(chapterId, sectionId)
            if (xp > 0) {
                _snackbarMessage.value = "+$xp XP · Lesson marked as learned"
            }
        }
    }

    fun submitPracticeExercise(exercise: PracticeExercise, isCorrect: Boolean) {
        viewModelScope.launch {
            val xp = repository.recordExerciseAttempt(
                chapterId = exercise.chapterId,
                exerciseId = exercise.id,
                isCorrect = isCorrect,
            )
            if (xp > 0) {
                _snackbarMessage.value = "+$xp XP · Exercise solved"
            }
        }
    }

    fun markGrammarLessonLearned(lesson: GrammarLesson) {
        viewModelScope.launch {
            val xp = repository.markLearnSectionCompleted(
                chapterId = lesson.primaryChapterId,
                sectionId = lesson.learnSectionKey,
            )
            if (xp > 0) {
                _snackbarMessage.value = "+$xp XP · Grammar lesson learned"
            }
        }
    }

    // --- Vocabulary filters, study modes & mastery ---

    fun updateVocabQuery(query: String) {
        _wortschatzState.update { it.copy(query = query, flashcardIndex = 0, flashcardRevealed = false) }
    }

    fun selectVocabChapter(chapterId: Int) {
        _wortschatzState.update { it.copy(selectedChapter = chapterId, flashcardIndex = 0, flashcardRevealed = false) }
    }

    fun selectArticleFilter(filter: VocabArticleFilter) {
        _wortschatzState.update { it.copy(articleFilter = filter, flashcardIndex = 0, flashcardRevealed = false) }
    }

    fun selectThemeFilter(theme: String) {
        _wortschatzState.update { it.copy(selectedTheme = theme, flashcardIndex = 0, flashcardRevealed = false) }
    }

    fun toggleBookmarkedOnly() {
        _wortschatzState.update { it.copy(bookmarkedOnly = !it.bookmarkedOnly, flashcardIndex = 0, flashcardRevealed = false) }
    }

    fun selectVocabStudyMode(mode: VocabStudyMode) {
        stopSpeech()
        if (mode == VocabStudyMode.QUICK_QUIZ) {
            startVocabQuickQuiz()
        } else {
            _wortschatzState.update { it.copy(studyMode = mode, flashcardIndex = 0, flashcardRevealed = false) }
        }
    }

    fun startVocabQuickQuiz() {
        stopSpeech()
        val source = filteredVocabulary().ifEmpty { uiState.value.vocabulary }
        val generated = ArenaGenerator.generateTranslationSprint(source, count = 8)
        _wortschatzState.update {
            it.copy(
                studyMode = VocabStudyMode.QUICK_QUIZ,
                quizQuestions = generated,
                quizIndex = 0,
                quizSelectedOption = null,
                quizCorrectCount = 0,
                quizFinished = false,
            )
        }
    }

    fun answerVocabQuickQuiz(optionIndex: Int) {
        val state = _wortschatzState.value
        if (state.quizSelectedOption != null || state.quizFinished) return
        val current = state.quizQuestions.getOrNull(state.quizIndex) ?: return
        val isCorrect = optionIndex == current.correctIndex
        _wortschatzState.update {
            it.copy(
                quizSelectedOption = optionIndex,
                quizCorrectCount = it.quizCorrectCount + if (isCorrect) 1 else 0,
            )
        }
    }

    fun nextVocabQuickQuiz() {
        stopSpeech()
        val state = _wortschatzState.value
        val next = state.quizIndex + 1
        if (next >= state.quizQuestions.size) {
            val accuracy = if (state.quizQuestions.isNotEmpty()) {
                (state.quizCorrectCount * 100) / state.quizQuestions.size
            } else {
                0
            }
            val earnedXp = state.quizCorrectCount * 10
            _wortschatzState.update { it.copy(quizFinished = true) }
            viewModelScope.launch {
                repository.recordArenaResult(
                    mode = "Vocab Quick Quiz",
                    score = state.quizCorrectCount,
                    maxCombo = state.quizCorrectCount,
                    accuracyPercent = accuracy,
                    xpEarned = earnedXp,
                )
            }
            if (earnedXp > 0) {
                _snackbarMessage.value = "+$earnedXp XP · Quick Quiz finished ($accuracy%)"
            }
        } else {
            _wortschatzState.update {
                it.copy(quizIndex = next, quizSelectedOption = null)
            }
        }
    }

    fun flipFlashcard() {
        _wortschatzState.update { it.copy(flashcardRevealed = !it.flashcardRevealed) }
    }

    fun stepFlashcard(delta: Int, totalCount: Int) {
        if (totalCount <= 0) return
        _wortschatzState.update { state ->
            val next = (state.flashcardIndex + delta).coerceIn(0, totalCount - 1)
            state.copy(flashcardIndex = next, flashcardRevealed = false)
        }
    }

    fun cycleVocabMastery(item: VocabItem) {
        val current = uiState.value.progress.vocabMasteryMap[item.id]?.masteryLevel ?: 0
        val next = (current + 1) % 3
        setVocabMastery(item, next)
    }

    fun setVocabMastery(item: VocabItem, level: Int) {
        viewModelScope.launch {
            val xp = repository.setVocabMastery(item.id, item.chapterId, level)
            if (xp > 0) {
                _snackbarMessage.value = "+$xp XP · Mastered: ${item.displayWithArticle}"
            }
        }
    }

    fun toggleVocabBookmark(item: VocabItem) {
        viewModelScope.launch {
            repository.toggleVocabBookmark(item.id, item.chapterId)
        }
    }

    fun filteredVocabulary(): List<VocabItem> {
        val filter = _wortschatzState.value
        val masteryMap = uiState.value.progress.vocabMasteryMap
        val q = filter.query.trim().lowercase()
        return uiState.value.vocabulary.filter { item ->
            val matchChapter = filter.selectedChapter == 0 || item.chapterId == filter.selectedChapter
            val matchArticle = when (filter.articleFilter) {
                VocabArticleFilter.ALL -> true
                VocabArticleFilter.DER -> item.article == ArticleGender.DER
                VocabArticleFilter.DIE -> item.article == ArticleGender.DIE || item.article == ArticleGender.PLURAL
                VocabArticleFilter.DAS -> item.article == ArticleGender.DAS
                VocabArticleFilter.OTHER -> item.article == ArticleGender.NONE
            }
            val matchTheme = filter.selectedTheme == "All" || item.themeCategory == filter.selectedTheme
            val matchBookmark = !filter.bookmarkedOnly || (masteryMap[item.id]?.isBookmarked == true)
            val matchQuery = q.isEmpty() ||
                item.cleanGerman.lowercase().contains(q) ||
                item.german.lowercase().contains(q) ||
                item.english.lowercase().contains(q) ||
                item.exampleGerman.lowercase().contains(q) ||
                item.sectionRef.lowercase().contains(q)
            matchChapter && matchArticle && matchTheme && matchBookmark && matchQuery
        }
    }

    // --- Gamified Arena (6 modes) ---

    fun startArenaMode(mode: ArenaMode) {
        stopSpeech()
        val vocab = uiState.value.vocabulary
        _arenaState.value = when (mode) {
            ArenaMode.ARTICLE_BLITZ -> ArenaSessionState(
                activeMode = mode,
                articleQuestions = ArenaGenerator.generateArticleBlitz(vocab),
            )
            ArenaMode.LISTENING_LAB -> ArenaSessionState(
                activeMode = mode,
                listeningQuestions = ArenaGenerator.generateListeningLab(),
            )
            ArenaMode.VERB_TRAINER -> ArenaSessionState(
                activeMode = mode,
                verbQuestions = ArenaGenerator.generateVerbTrainer(),
            )
            ArenaMode.TRANSLATION_SPRINT -> ArenaSessionState(
                activeMode = mode,
                translationQuestions = ArenaGenerator.generateTranslationSprint(vocab),
            )
            ArenaMode.SENTENCE_BUILDER -> ArenaSessionState(
                activeMode = mode,
                sentenceQuestions = ArenaGenerator.generateSentenceBuilder(),
            )
            ArenaMode.BOSS_QUIZ -> ArenaSessionState(
                activeMode = mode,
                bossQuestions = ArenaGenerator.generateBossQuiz(),
            )
        }
    }

    fun exitArenaMode() {
        stopSpeech()
        _arenaState.value = ArenaSessionState()
    }

    fun submitArticleBlitzAnswer(chosen: ArticleGender) {
        val state = _arenaState.value
        if (state.answerSubmitted || state.isFinished) return
        val q = state.articleQuestions.getOrNull(state.currentIndex) ?: return
        applyArenaResult(isCorrect = (chosen == q.correctArticle), baseXp = 10, selectedOption = null)
    }

    fun submitArenaOption(optionIndex: Int) {
        val state = _arenaState.value
        if (state.answerSubmitted || state.isFinished) return
        val (correctIdx, baseXp) = when (state.activeMode) {
            ArenaMode.LISTENING_LAB ->
                (state.listeningQuestions.getOrNull(state.currentIndex)?.correctIndex ?: return) to 15
            ArenaMode.VERB_TRAINER ->
                (state.verbQuestions.getOrNull(state.currentIndex)?.correctIndex ?: return) to 15
            ArenaMode.TRANSLATION_SPRINT ->
                (state.translationQuestions.getOrNull(state.currentIndex)?.correctIndex ?: return) to 12
            ArenaMode.BOSS_QUIZ ->
                (state.bossQuestions.getOrNull(state.currentIndex)?.correctIndex ?: return) to 15
            else -> return
        }
        applyArenaResult(
            isCorrect = optionIndex == correctIdx,
            baseXp = baseXp,
            selectedOption = optionIndex,
        )
    }

    fun toggleSentenceToken(tokenIndex: Int) {
        val state = _arenaState.value
        if (state.answerSubmitted || state.isFinished) return
        val current = state.selectedTokens.toMutableList()
        if (tokenIndex in current) {
            current.remove(tokenIndex)
        } else {
            current.add(tokenIndex)
        }
        _arenaState.update { it.copy(selectedTokens = current) }
    }

    fun clearSentenceTokens() {
        if (_arenaState.value.answerSubmitted) return
        _arenaState.update { it.copy(selectedTokens = emptyList()) }
    }

    fun submitSentenceBuilder() {
        val state = _arenaState.value
        if (state.answerSubmitted || state.isFinished) return
        val q = state.sentenceQuestions.getOrNull(state.currentIndex) ?: return
        val built = state.selectedTokens.mapNotNull { q.shuffledTokens.getOrNull(it) }.joinToString(" ")
        val normalizedBuilt = built.replace(Regex("\\s+([.,?!])"), "$1").trim()
        val normalizedTarget = q.correctSentence.trim()
        applyArenaResult(
            isCorrect = normalizedBuilt.equals(normalizedTarget, ignoreCase = true),
            baseXp = 15,
            selectedOption = null,
        )
    }

    private fun applyArenaResult(isCorrect: Boolean, baseXp: Int, selectedOption: Int?) {
        _arenaState.update { state ->
            val nextCombo = if (isCorrect) state.currentCombo + 1 else 0
            val nextMaxCombo = maxOf(state.maxCombo, nextCombo)
            val multiplier = when {
                nextCombo >= 6 -> 3
                nextCombo >= 3 -> 2
                else -> 1
            }
            val earned = if (isCorrect) baseXp * multiplier else 0
            state.copy(
                selectedOptionIndex = selectedOption,
                answerSubmitted = true,
                lastAnswerCorrect = isCorrect,
                scoreCount = state.scoreCount + if (isCorrect) 1 else 0,
                currentCombo = nextCombo,
                maxCombo = nextMaxCombo,
                sessionXpEarned = state.sessionXpEarned + earned,
            )
        }
    }

    fun advanceArenaQuestion() {
        stopSpeech()
        val current = _arenaState.value
        val nextIdx = current.currentIndex + 1
        if (nextIdx >= current.totalQuestions) {
            val accuracy = if (current.totalQuestions > 0) {
                (current.scoreCount * 100) / current.totalQuestions
            } else {
                0
            }
            _arenaState.update { it.copy(isFinished = true) }
            val modeName = current.activeMode?.title ?: "Arena"
            viewModelScope.launch {
                repository.recordArenaResult(
                    mode = modeName,
                    score = current.scoreCount,
                    maxCombo = current.maxCombo,
                    accuracyPercent = accuracy,
                    xpEarned = current.sessionXpEarned,
                )
            }
        } else {
            _arenaState.update {
                it.copy(
                    currentIndex = nextIdx,
                    selectedOptionIndex = null,
                    selectedTokens = emptyList(),
                    answerSubmitted = false,
                    lastAnswerCorrect = null,
                )
            }
        }
    }

    // --- Start Deutsch 1 Mock Exams ---

    fun startExamSession(examId: String) {
        stopSpeech()
        _examSessionState.value = MockExamSessionState(examId = examId)
    }

    fun playExamAudioPrompt(questionId: String, audioOnlyScript: String) {
        _examSessionState.update { state ->
            val prevCount = state.listenPlayCounts[questionId] ?: 0
            state.copy(listenPlayCounts = state.listenPlayCounts + (questionId to prevCount + 1))
        }
        speakGerman(audioOnlyScript, "exam_audio_$questionId")
    }

    fun selectAndSubmitExamQuestion(
        exam: MockExamModule,
        questionId: String,
        optionIndex: Int,
    ) {
        _examSessionState.update { state ->
            val updatedSelected = state.selectedOptions + (questionId to optionIndex)
            val updatedSubmitted = state.submittedQuestionIds + questionId
            state.copy(
                selectedOptions = updatedSelected,
                submittedQuestionIds = updatedSubmitted,
            )
        }
    }

    fun finishQuestionBasedExam(exam: MockExamModule) {
        val state = _examSessionState.value
        val score = exam.questions.count { q ->
            state.selectedOptions[q.id] == q.correctOptionIndex
        }
        val maxScore = exam.questions.size
        viewModelScope.launch {
            val xp = repository.recordMockExamResult(
                examId = exam.id,
                skillArea = exam.skillArea,
                score = score,
                maxScore = maxScore,
            )
            _examSessionState.update { it.copy(lastSavedXp = xp) }
            if (xp > 0) {
                _snackbarMessage.value = "+$xp XP · ${exam.title} saved ($score/$maxScore)"
            }
        }
    }

    fun updateExamFormField(key: String, value: String) {
        _examSessionState.update { state ->
            state.copy(formInputs = state.formInputs + (key to value), formChecked = false)
        }
    }

    fun checkFormExam(exam: MockExamModule) {
        val inputs = _examSessionState.value.formInputs
        val correctCount = exam.formFields.count { field ->
            val entered = (inputs[field.key] ?: "").trim().lowercase()
            field.acceptedValues.any { it.trim().lowercase() == entered }
        }
        _examSessionState.update { it.copy(formChecked = true) }
        viewModelScope.launch {
            val xp = repository.recordMockExamResult(
                examId = exam.id,
                skillArea = ExamSkillArea.SCHREIBEN,
                score = correctCount,
                maxScore = exam.formFields.size,
            )
            _examSessionState.update { it.copy(lastSavedXp = xp) }
            _snackbarMessage.value = "Form checked: $correctCount/${exam.formFields.size} · +$xp XP"
        }
    }

    fun updateEmailDraft(text: String) {
        _examSessionState.update { it.copy(emailDraft = text) }
    }

    fun evaluateAndSaveEmail(exam: MockExamModule) {
        val draft = _examSessionState.value.emailDraft.trim()
        val lower = draft.lowercase()
        val words = draft.split(Regex("\\s+")).filter { it.isNotBlank() }.size
        val hasGreeting = lower.contains("hallo") || lower.contains("liebe") || lower.contains("hi britta")
        val hasClosing = lower.contains("grüße") || lower.contains("gruesse") || lower.contains("gruß") || lower.contains("bis ")
        val coversWhy = lower.contains("ausflug") || lower.contains("einladen") || lower.contains("sonntag") || lower.contains("kommst du")
        val coversWhere = lower.contains("bodensee") || lower.contains("park") || lower.contains("berg") || lower.contains("see") || lower.contains("stadt") || lower.contains("nach ") || lower.contains("an den") || lower.contains("in den")
        val coversMeeting = lower.contains("uhr") || lower.contains("treffen") || lower.contains("bahnhof") || lower.contains("wann") || lower.contains("um ")

        var pts = 0
        if (hasGreeting) pts += 1
        if (hasClosing) pts += 1
        if (coversWhy) pts += 2
        if (coversWhere) pts += 2
        if (coversMeeting) pts += 2
        if (words >= 20) pts += 2 else if (words >= 10) pts += 1

        val eval = EmailEvaluation(
            wordCount = words,
            hasGreeting = hasGreeting,
            hasClosing = hasClosing,
            coversWhy = coversWhy,
            coversWhere = coversWhere,
            coversMeeting = coversMeeting,
            estimatedPointsOutOf10 = pts.coerceIn(0, 10),
        )
        _examSessionState.update { it.copy(emailEvaluation = eval) }
        viewModelScope.launch {
            val xp = repository.recordMockExamResult(
                examId = exam.id,
                skillArea = ExamSkillArea.SCHREIBEN,
                score = eval.estimatedPointsOutOf10,
                maxScore = 10,
            )
            _examSessionState.update { it.copy(lastSavedXp = xp) }
            _snackbarMessage.value = "Email scored (${eval.estimatedPointsOutOf10}/10) · +$xp XP"
        }
    }

    fun markSpeakingPracticed(exam: MockExamModule, practicedCardsCount: Int) {
        viewModelScope.launch {
            val xp = repository.recordMockExamResult(
                examId = exam.id,
                skillArea = ExamSkillArea.SPRECHEN,
                score = practicedCardsCount,
                maxScore = exam.speakingCards.size.coerceAtLeast(1),
            )
            _examSessionState.update { it.copy(lastSavedXp = xp) }
            _snackbarMessage.value = "Speaking practice saved · +$xp XP"
        }
    }

    // --- Profile Settings & Reset ---

    fun updateProfileSettings(learnerName: String, dailyGoalXp: Int, speechRate: Float) {
        viewModelScope.launch {
            repository.updateProfileSettings(learnerName, dailyGoalXp, speechRate)
            _snackbarMessage.value = "Settings saved"
        }
    }

    fun resetAllProgress() {
        stopSpeech()
        viewModelScope.launch {
            repository.resetAllProgress()
            _arenaState.value = ArenaSessionState()
            _examSessionState.value = MockExamSessionState()
            _wortschatzState.value = WortschatzUiState()
            _snackbarMessage.value = "All progress reset to 0"
        }
    }

    class Factory(
        private val repository: LearningRepository,
        private val ttsManager: GermanTtsManager,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(repository, ttsManager) as T
        }
    }
}
