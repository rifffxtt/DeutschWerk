package com.example.viewmodel

import com.example.data.curriculum.CurriculumProvider
import com.example.data.model.ArticleGender
import com.example.data.model.ExerciseType
import com.example.data.model.VocabItem

enum class ArenaMode(
    val title: String,
    val subtitle: String,
    val badge: String,
) {
    ARTICLE_BLITZ(
        title = "Article Blitz",
        subtitle = "der / die / das Schnellrunde mit Combo-Multiplikator",
        badge = "Genus & Plural",
    ),
    SENTENCE_BUILDER(
        title = "Sentence Builder",
        subtitle = "Wortkacheln zur richtigen deutschen Wortstellung ordnen",
        badge = "Satzbau A1",
    ),
    BOSS_QUIZ(
        title = "Boss Quiz",
        subtitle = "10 gemischte Fragen aus Kapitel 1–12 & Start Deutsch 1",
        badge = "Meister-Challenge",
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
                noun = item.german,
                english = item.english,
                pluralForm = item.pluralForm,
                correctArticle = item.article,
                chapterId = item.chapterId,
                exampleGerman = item.exampleGerman,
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
                    grammarFocus = "Kapitel ${ex.chapterId} · ${ex.ubRef}",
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
                grammarFocus = "Satzklammer mit Modalverb (müssen)",
                shuffledTokens = listOf("Ich", "heute", "muss", "in", "den", "Supermarkt", "gehen."),
                correctSentence = "Ich muss heute in den Supermarkt gehen.",
                explanation = "Modalverb ‚müssen‘ auf Position 2, Infinitiv ‚gehen‘ am Satzende.",
            ),
            SentenceBuilderQuestion(
                id = "sb_sup_2",
                chapterId = 6,
                englishHint = "The train departs at 10 o'clock.",
                grammarFocus = "Trennbares Verb (ab|fahren)",
                shuffledTokens = listOf("ab.", "Der", "Zug", "fährt", "um", "10", "Uhr"),
                correctSentence = "Der Zug fährt um 10 Uhr ab.",
                explanation = "Bei trennbaren Verben steht ‚fährt‘ auf Position 2 und ‚ab‘ ganz am Ende.",
            ),
            SentenceBuilderQuestion(
                id = "sb_sup_3",
                chapterId = 10,
                englishHint = "Yesterday we ate at the restaurant.",
                grammarFocus = "Perfekt (haben + Partizip II)",
                shuffledTokens = listOf("im", "Gestern", "wir", "haben", "Restaurant", "gegessen."),
                correctSentence = "Gestern haben wir im Restaurant gegessen.",
                explanation = "‚Gestern‘ auf Position 1, Hilfsverb ‚haben‘ auf Position 2, Subjekt ‚wir‘ dahinter, ‚gegessen‘ am Ende.",
            ),
            SentenceBuilderQuestion(
                id = "sb_sup_4",
                chapterId = 12,
                englishHint = "I like Basel because it is sunny there.",
                grammarFocus = "Konjunktion ‚denn‘ (Position 0)",
                shuffledTokens = listOf("Basel,", "Ich", "mag", "denn", "es", "sonnig.", "ist", "dort"),
                correctSentence = "Ich mag Basel, denn es ist dort sonnig.",
                explanation = "Nach ‚denn‘ folgt normaler Hauptsatz: Subjekt (es) + Verb auf Pos. 2 (ist).",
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
                    categoryLabel = "Kapitel ${ex.chapterId} · ${ex.ubRef}",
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
                categoryLabel = "Grammatik · Akkusativ",
                promptGerman = "Ich nehme _____ Apfelsaft und _____ Käsebrot.",
                audioPromptGerman = "Was passt in die Lücken?",
                options = listOf("einen / ein", "ein / einen", "eine / ein", "einen / eine"),
                correctIndex = 0,
                explanation = "der Apfelsaft -> Akkusativ maskulin: einen Apfelsaft; das Käsebrot -> ein Käsebrot.",
            ),
            BossQuizQuestion(
                id = "bq_extra_2",
                chapterId = 9,
                categoryLabel = "Wechselpräposition · Wo?",
                promptGerman = "Das Buch liegt _____ dem Tisch.",
                audioPromptGerman = "Wo liegt das Buch?",
                options = listOf("auf", "unter das", "in die", "an den"),
                correctIndex = 0,
                explanation = "‚liegen‘ beschreibt eine Position (Wo?) -> Dativ: auf dem Tisch.",
            ),
            BossQuizQuestion(
                id = "bq_extra_3",
                chapterId = 11,
                categoryLabel = "Dativ-Verb · gefallen",
                promptGerman = "Die blaue Jacke gefällt _____ sehr gut!",
                audioPromptGerman = "Die blaue Jacke gefällt ... sehr gut!",
                options = listOf("mir", "mich", "ich", "mein"),
                correctIndex = 0,
                explanation = "‚gefallen‘ steht immer mit Dativ (mir / dir / Ihnen).",
            ),
            BossQuizQuestion(
                id = "bq_extra_4",
                chapterId = 7,
                categoryLabel = "Präpositionen · Wohin vs. Wo",
                promptGerman = "Sara geht heute _____ Ärztin, weil sie Fieber hat.",
                audioPromptGerman = "Sara geht heute ... Ärztin.",
                options = listOf("zur", "zum", "in die", "bei der"),
                correctIndex = 0,
                explanation = "Zu Personen geht man mit ‚zu‘ + Dativ: zu der Ärztin -> zur Ärztin.",
            ),
        )

        return (mcFromCurriculum + readingAndGrammarExtras).shuffled().take(count)
    }
}
