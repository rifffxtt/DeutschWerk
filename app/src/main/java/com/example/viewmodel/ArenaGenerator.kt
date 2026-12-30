package com.example.viewmodel

import com.example.data.curriculum.CurriculumProvider
import com.example.data.model.ArticleGender
import com.example.data.model.ExamSkillArea
import com.example.data.model.ExerciseType
import com.example.data.model.VocabItem
import com.example.data.model.WordType

enum class ArenaMode(
    val title: String,
    val subtitle: String,
    val badge: String,
) {
    ARTICLE_BLITZ(
        title = "Article Blitz",
        subtitle = "Speed round for der / die / das with combo multipliers",
        badge = "Gender & Plural",
    ),
    LISTENING_LAB(
        title = "Listening Lab",
        subtitle = "Audio-only German dialogues & numbers with zero spoilers",
        badge = "Listening A1",
    ),
    VERB_TRAINER(
        title = "Verb & Conjugation",
        subtitle = "Present er/sie forms & Perfekt from 75+ core A1 verbs",
        badge = "Verbs A1",
    ),
    TRANSLATION_SPRINT(
        title = "Meaning Sprint",
        subtitle = "Fast German ↔ English recall with word-type tags",
        badge = "Vocabulary A1",
    ),
    SENTENCE_BUILDER(
        title = "Sentence Builder",
        subtitle = "Arrange word tiles into correct German word order",
        badge = "Word Order A1",
    ),
    BOSS_QUIZ(
        title = "A1 Boss Challenge",
        subtitle = "Mixed exam-level questions from Chapters 1–12 & Mock Tests",
        badge = "Master Mix",
    ),
}

data class ArticleBlitzQuestion(
    val id: String,
    val noun: String,
    val english: String,
    val pluralForm: String,
    val correctArticle: ArticleGender,
    val chapterId: Int,
    val exampleGerman: String,
    val wordType: WordType = WordType.NOUN,
)

data class ListeningLabQuestion(
    val id: String,
    val categoryLabel: String,
    val questionPrompt: String,
    val audioScriptGerman: String,
    val transcriptGerman: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

data class VerbTrainerQuestion(
    val id: String,
    val infinitive: String,
    val english: String,
    val chapterId: Int,
    val promptText: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

data class TranslationSprintQuestion(
    val id: String,
    val chapterId: Int,
    val promptText: String,
    val promptSubLabel: String,
    val wordType: WordType,
    val isGermanToEnglish: Boolean,
    val audioText: String?,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

data class SentenceBuilderQuestion(
    val id: String,
    val chapterId: Int,
    val englishHint: String,
    val grammarFocus: String,
    val shuffledTokens: List<String>,
    val correctSentence: String,
    val explanation: String,
)

data class BossQuizQuestion(
    val id: String,
    val chapterId: Int,
    val categoryLabel: String,
    val promptGerman: String,
    val audioPromptGerman: String?,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

object ArenaGenerator {

    fun generateArticleBlitz(
        vocab: List<VocabItem>,
        count: Int = 12,
    ): List<ArticleBlitzQuestion> {
        val candidates = vocab.filter {
            it.article == ArticleGender.DER ||
                it.article == ArticleGender.DIE ||
                it.article == ArticleGender.DAS
        }
        val selected = if (candidates.isNotEmpty()) {
            candidates.shuffled().take(count)
        } else {
            emptyList()
        }
        return selected.map { item ->
            ArticleBlitzQuestion(
                id = "ab_${item.id}",
                noun = item.cleanGerman,
                english = item.english,
                pluralForm = item.readablePlural,
                correctArticle = item.article,
                chapterId = item.chapterId,
                exampleGerman = item.exampleGerman,
                wordType = item.wordType,
            )
        }
    }

    fun generateListeningLab(count: Int = 8): List<ListeningLabQuestion> {
        val fromExams = CurriculumProvider.mockExams
            .filter { it.skillArea == ExamSkillArea.HOEREN }
            .flatMap { mod ->
                mod.questions.mapNotNull { q ->
                    val script = q.audioOnlyScript?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                    ListeningLabQuestion(
                        id = "ll_ex_${q.id}",
                        categoryLabel = "Start Deutsch 1 · ${q.partLabel}",
                        questionPrompt = q.instruction,
                        audioScriptGerman = script,
                        transcriptGerman = script,
                        options = q.options,
                        correctIndex = q.correctOptionIndex,
                        explanation = q.explanation,
                    )
                }
            }

        val supplemental = listOf(
            ListeningLabQuestion(
                id = "ll_sup_1",
                categoryLabel = "Time & Schedule",
                questionPrompt = "When does the train to Munich leave?",
                audioScriptGerman = "Achtung am Gleis vier: Der ICE nach München fährt heute erst um vierzehn Uhr dreißig ab.",
                transcriptGerman = "Achtung am Gleis 4: Der ICE nach München fährt heute erst um 14:30 Uhr ab.",
                options = listOf("At 14:00", "At 14:15", "At 14:30", "At 15:30"),
                correctIndex = 2,
                explanation = "'vierzehn Uhr dreißig' is 14:30 (2:30 PM).",
            ),
            ListeningLabQuestion(
                id = "ll_sup_2",
                categoryLabel = "Prices & Numbers",
                questionPrompt = "How much does the jacket cost?",
                audioScriptGerman = "Entschuldigung, was kostet diese blaue Jacke? Die kostet neunundvierzig Euro fünfzig.",
                transcriptGerman = "Entschuldigung, was kostet diese blaue Jacke? Die kostet 49,50 Euro.",
                options = listOf("€49.50", "€59.40", "€45.90", "€94.50"),
                correctIndex = 0,
                explanation = "In German, 'neunundvierzig' literally means 'nine and forty' = 49.",
            ),
            ListeningLabQuestion(
                id = "ll_sup_3",
                categoryLabel = "Everyday Announcement",
                questionPrompt = "Where should passengers change trains?",
                audioScriptGerman = "Sehr geehrte Fahrgäste, für die Fahrt nach Bonn steigen Sie bitte in Köln Hauptbahnhof um.",
                transcriptGerman = "Sehr geehrte Fahrgäste, für die Fahrt nach Bonn steigen Sie bitte in Köln Hauptbahnhof um.",
                options = listOf("In Bonn", "In Köln Hauptbahnhof", "In Hamburg", "No transfer needed"),
                correctIndex = 1,
                explanation = "'umsteigen' means to transfer/change trains: 'in Köln Hauptbahnhof'.",
            ),
            ListeningLabQuestion(
                id = "ll_sup_4",
                categoryLabel = "Phone Appointment",
                questionPrompt = "Which day is the doctor's appointment available?",
                audioScriptGerman = "Praxis Dr. Weber, guten Tag. Am Montag haben wir leider keinen Termin frei, aber am Mittwoch um neun Uhr.",
                transcriptGerman = "Praxis Dr. Weber, guten Tag. Am Montag haben wir leider keinen Termin frei, aber am Mittwoch um 9 Uhr.",
                options = listOf("Monday at 9:00", "Tuesday at 9:00", "Wednesday at 9:00", "Wednesday at 11:00"),
                correctIndex = 2,
                explanation = "Monday is full ('keinen Termin frei'), Wednesday at 9:00 AM is available.",
            ),
        )

        return (fromExams + supplemental).shuffled().take(count)
    }

    fun generateVerbTrainer(count: Int = 10): List<VerbTrainerQuestion> {
        val verbs = CurriculumProvider.irregularVerbs
        if (verbs.size < 4) return emptyList()

        return verbs.shuffled().take(count).mapIndexed { index, row ->
            val cleanInfinitive = row.infinitive.replace("|", "").trim()
            val askPerfekt = index % 2 == 1 && row.perfekt.isNotBlank()
            val correct = if (askPerfekt) row.perfekt else row.presentThird
            val pool = verbs
                .filter { it.infinitive != row.infinitive }
                .map { if (askPerfekt) it.perfekt else it.presentThird }
                .filter { it.isNotBlank() && !it.equals(correct, ignoreCase = true) }
                .distinct()
                .shuffled()
                .take(3)

            val options = (pool + correct).shuffled()
            val correctIdx = options.indexOf(correct).coerceAtLeast(0)
            val prompt = if (askPerfekt) {
                "Choose the Perfekt form (past) of \"$cleanInfinitive\""
            } else {
                "Choose the er/sie/es present form of \"$cleanInfinitive\""
            }
            val explanation = if (askPerfekt) {
                "$cleanInfinitive → Perfekt: ${row.perfekt} (Present: ${row.presentThird})."
            } else {
                "$cleanInfinitive → er/sie/es: ${row.presentThird} (Perfekt: ${row.perfekt})."
            }

            VerbTrainerQuestion(
                id = "vt_${index}_$cleanInfinitive",
                infinitive = cleanInfinitive,
                english = row.english,
                chapterId = row.chapterIntroduced,
                promptText = prompt,
                options = options,
                correctIndex = correctIdx,
                explanation = explanation,
            )
        }
    }

    fun generateTranslationSprint(
        vocab: List<VocabItem>,
        count: Int = 10,
    ): List<TranslationSprintQuestion> {
        val valid = vocab.filter { it.cleanGerman.isNotBlank() && it.english.isNotBlank() }
        if (valid.size < 4) return emptyList()

        return valid.shuffled().take(count).mapIndexed { index, item ->
            val germanToEnglish = index % 2 == 0
            val correctAnswer = if (germanToEnglish) item.english else item.displayWithArticle
            val distractors = valid
                .filter { it.id != item.id }
                .sortedByDescending { if (it.wordType == item.wordType) 1 else 0 }
                .take(40)
                .shuffled()
                .map { if (germanToEnglish) it.english else it.displayWithArticle }
                .filter { !it.equals(correctAnswer, ignoreCase = true) }
                .distinct()
                .take(3)

            val options = (distractors + correctAnswer).shuffled()
            val correctIdx = options.indexOf(correctAnswer).coerceAtLeast(0)
            val pluralHint = if (item.readablePlural.isNotBlank()) " · Plural: ${item.readablePlural}" else ""

            TranslationSprintQuestion(
                id = "ts_${index}_${item.id}",
                chapterId = item.chapterId,
                promptText = if (germanToEnglish) item.displayWithArticle else item.english,
                promptSubLabel = if (germanToEnglish) "Choose the English meaning" else "Choose the German word",
                wordType = item.wordType,
                isGermanToEnglish = germanToEnglish,
                audioText = if (germanToEnglish) item.displayWithArticle else null,
                options = options,
                correctIndex = correctIdx,
                explanation = "${item.displayWithArticle} (${item.wordType.label}) = ${item.english}$pluralHint",
            )
        }
    }

    fun generateSentenceBuilder(count: Int = 8): List<SentenceBuilderQuestion> {
        val fromCurriculum = CurriculumProvider.allPracticeExercises
            .filter { it.type == ExerciseType.WORD_SORT && it.wordTiles.isNotEmpty() && it.acceptedAnswers.isNotEmpty() }
            .map { ex ->
                val target = ex.acceptedAnswers.first()
                SentenceBuilderQuestion(
                    id = "sb_${ex.id}",
                    chapterId = ex.chapterId,
                    englishHint = ex.promptEnglishHint.ifBlank { ex.instruction },
                    grammarFocus = "Chapter ${ex.chapterId} · ${ex.ubRef}",
                    shuffledTokens = ex.wordTiles.shuffled(),
                    correctSentence = target,
                    explanation = ex.explanation,
                )
            }

        val supplemental = listOf(
            SentenceBuilderQuestion(
                id = "sb_sup_1",
                chapterId = 5,
                englishHint = "I have to go to the supermarket today.",
                grammarFocus = "Sentence bracket with modal verb (müssen)",
                shuffledTokens = listOf("Ich", "heute", "muss", "in", "den", "Supermarkt", "gehen."),
                correctSentence = "Ich muss heute in den Supermarkt gehen.",
                explanation = "The modal verb 'müssen' stands in position 2, and the infinitive 'gehen' goes to the end.",
            ),
            SentenceBuilderQuestion(
                id = "sb_sup_2",
                chapterId = 6,
                englishHint = "The train departs at 10 o'clock.",
                grammarFocus = "Separable verb (abfahren)",
                shuffledTokens = listOf("ab.", "Der", "Zug", "fährt", "um", "10", "Uhr"),
                correctSentence = "Der Zug fährt um 10 Uhr ab.",
                explanation = "With separable verbs, the conjugated stem 'fährt' sits in position 2 and the prefix 'ab' moves to the end.",
            ),
            SentenceBuilderQuestion(
                id = "sb_sup_3",
                chapterId = 10,
                englishHint = "Yesterday we ate at the restaurant.",
                grammarFocus = "Perfekt (haben + past participle)",
                shuffledTokens = listOf("im", "Gestern", "wir", "haben", "Restaurant", "gegessen."),
                correctSentence = "Gestern haben wir im Restaurant gegessen.",
                explanation = "'Gestern' takes position 1, 'haben' stays in position 2, followed by 'wir', with 'gegessen' at the end.",
            ),
            SentenceBuilderQuestion(
                id = "sb_sup_4",
                chapterId = 12,
                englishHint = "I like Basel because it is sunny there.",
                grammarFocus = "Conjunction 'denn' (position 0)",
                shuffledTokens = listOf("Basel,", "Ich", "mag", "denn", "es", "sonnig.", "ist", "dort"),
                correctSentence = "Ich mag Basel, denn es ist dort sonnig.",
                explanation = "After 'denn', use normal main-clause word order: subject ('es') + verb in position 2 ('ist').",
            ),
        )

        return (fromCurriculum + supplemental).shuffled().take(count)
    }

    fun generateBossQuiz(count: Int = 10): List<BossQuizQuestion> {
        val mcFromCurriculum = CurriculumProvider.allPracticeExercises
            .filter { it.type == ExerciseType.MULTIPLE_CHOICE && it.options.size >= 2 && it.acceptedAnswers.isNotEmpty() }
            .mapNotNull { ex ->
                val ans = ex.acceptedAnswers.first()
                val idx = ex.options.indexOfFirst { it.equals(ans, ignoreCase = true) }
                if (idx < 0) null else BossQuizQuestion(
                    id = "bq_${ex.id}",
                    chapterId = ex.chapterId,
                    categoryLabel = "Chapter ${ex.chapterId} · ${ex.ubRef}",
                    promptGerman = ex.promptGerman,
                    audioPromptGerman = ex.audioPromptGerman,
                    options = ex.options,
                    correctIndex = idx,
                    explanation = ex.explanation,
                )
            }

        val readingAndGrammarExtras = listOf(
            BossQuizQuestion(
                id = "bq_extra_1",
                chapterId = 4,
                categoryLabel = "Grammar · Accusative",
                promptGerman = "Ich nehme _____ Apfelsaft und _____ Käsebrot.",
                audioPromptGerman = "Was passt in die Lücken?",
                options = listOf("einen / ein", "ein / einen", "eine / ein", "einen / eine"),
                correctIndex = 0,
                explanation = "'der Apfelsaft' is masculine accusative ('einen'); 'das Käsebrot' is neuter ('ein').",
            ),
            BossQuizQuestion(
                id = "bq_extra_2",
                chapterId = 9,
                categoryLabel = "Two-Way Preposition · Wo?",
                promptGerman = "Das Buch liegt _____ dem Tisch.",
                audioPromptGerman = "Wo liegt das Buch?",
                options = listOf("auf", "unter das", "in die", "an den"),
                correctIndex = 0,
                explanation = "'liegen' describes a static position (Wo?) → dative: 'auf dem Tisch'.",
            ),
            BossQuizQuestion(
                id = "bq_extra_3",
                chapterId = 11,
                categoryLabel = "Dative Verb · gefallen",
                promptGerman = "Die blaue Jacke gefällt _____ sehr gut!",
                audioPromptGerman = "Die blaue Jacke gefällt sehr gut!",
                options = listOf("mir", "mich", "ich", "mein"),
                correctIndex = 0,
                explanation = "'gefallen' always takes the dative pronoun (mir / dir / Ihnen).",
            ),
            BossQuizQuestion(
                id = "bq_extra_4",
                chapterId = 7,
                categoryLabel = "Prepositions · Wohin vs. Wo",
                promptGerman = "Sara geht heute _____ Ärztin, weil sie Fieber hat.",
                audioPromptGerman = "Wohin geht Sara heute?",
                options = listOf("zur", "zum", "in die", "bei der"),
                correctIndex = 0,
                explanation = "When going to a person, use 'zu' + dative: 'zu der Ärztin' → 'zur Ärztin'.",
            ),
        )

        return (mcFromCurriculum + readingAndGrammarExtras).shuffled().take(count)
    }
}
