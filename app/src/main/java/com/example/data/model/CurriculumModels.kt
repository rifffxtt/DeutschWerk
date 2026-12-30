package com.example.data.model

enum class ArticleGender(val label: String) {
    DER("der"),
    DIE("die"),
    DAS("das"),
    PLURAL("die (Pl.)"),
    NONE(""),
}

data class VocabItem(
    val id: String,
    val chapterId: Int,
    val sectionRef: String,
    val german: String,
    val article: ArticleGender,
    val pluralForm: String = "",
    val verbForms: String = "",
    val english: String,
    val exampleGerman: String = "",
    val exampleEnglish: String = "",
    val themeCategory: String = "Allgemein",
) {
    val displayWithArticle: String
        get() = when (article) {
            ArticleGender.DER -> "der $german"
            ArticleGender.DIE -> "die $german"
            ArticleGender.DAS -> "das $german"
            ArticleGender.PLURAL -> "die $german"
            ArticleGender.NONE -> german
        }
}

enum class LearnSectionType(val badgeLabel: String) {
    DIALOGUE("Dialog & Hören"),
    READING("Lesetext"),
    GRAMMAR("Grammatik"),
    REDEMITTEL("Redemittel & Gut gesagt"),
    AUSSPRACHE("Aussprache"),
    LANDESKUNDE("Landeskunde D-A-CH"),
    NETZWERK_WG("Die Netzwerk-WG"),
}

data class DialogueLine(
    val speaker: String,
    val german: String,
    val english: String,
)

data class GrammarTable(
    val title: String,
    val headers: List<String>,
    val rows: List<List<String>>,
    val ruleNote: String = "",
)

data class PhrasePair(
    val german: String,
    val english: String,
    val context: String = "",
)

data class LearnSection(
    val id: String,
    val chapterId: Int,
    val sectionCode: String,
    val title: String,
    val type: LearnSectionType,
    val summary: String,
    val dialogues: List<DialogueLine> = emptyList(),
    val grammarTables: List<GrammarTable> = emptyList(),
    val phrases: List<PhrasePair> = emptyList(),
    val culturalNote: String? = null,
    val strategyTip: String? = null,
)

enum class ExerciseType(val displayLabel: String) {
    MULTIPLE_CHOICE("Auswahl"),
    TRUE_FALSE("Richtig / Falsch"),
    FILL_IN_BLANK("Lückentext"),
    MATCHING("Zuordnung"),
    WORD_SORT("Satzbau"),
}

data class MatchingPair(
    val left: String,
    val right: String,
)

/**
 * Strict No-Spoiler Audio Contract:
 * [audioPromptGerman] MUST ONLY contain the prompt/question without the hidden answer.
 * [audioAnswerGerman] is ONLY unlocked after the user submits their attempt.
 */
data class PracticeExercise(
    val id: String,
    val chapterId: Int,
    val ubRef: String,
    val type: ExerciseType,
    val instruction: String,
    val promptGerman: String,
    val promptEnglishHint: String = "",
    val audioPromptGerman: String? = null,
    val audioAnswerGerman: String? = null,
    val options: List<String> = emptyList(),
    val acceptedAnswers: List<String> = emptyList(),
    val wordTiles: List<String> = emptyList(),
    val matchingPairs: List<MatchingPair> = emptyList(),
    val explanation: String,
    val linkedBookPageAsset: String? = null,
)

data class CanDoItem(
    val id: String,
    val statementGerman: String,
    val statementEnglish: String,
    val exampleGerman: String,
)

data class BookPageRef(
    val assetPath: String,
    val pageLabel: String,
    val title: String,
    val description: String,
)

data class ChapterContent(
    val id: Int,
    val title: String,
    val subtitle: String,
    val kbPages: String,
    val ubPages: String,
    val lernziele: List<String>,
    val learnSections: List<LearnSection>,
    val practiceExercises: List<PracticeExercise>,
    val canDoChecklist: List<CanDoItem>,
    val embeddedPages: List<BookPageRef>,
)

data class PlattformContent(
    val id: Int,
    val title: String,
    val afterChapter: Int,
    val subtitle: String,
    val kbPages: String,
    val ubPages: String,
    val culturalHighlights: List<PhrasePair>,
    val reviewExercises: List<PracticeExercise>,
)

data class IrregularVerbRow(
    val infinitive: String,
    val presentThird: String,
    val perfekt: String,
    val english: String,
    val chapterIntroduced: Int,
)

enum class ExamSkillArea(val title: String, val subtitle: String) {
    HOEREN("Hören", "Listening comprehension (Teil 1–3)"),
    LESEN("Lesen", "Reading comprehension (Teil 1–3)"),
    SCHREIBEN("Schreiben", "Form & short message (Teil 1–2)"),
    SPRECHEN("Sprechen", "Intro, requests & questions (Teil 1–3)"),
}

data class ExamTaskQuestion(
    val id: String,
    val partLabel: String,
    val instruction: String,
    val stimulusText: String,
    val audioOnlyScript: String? = null,
    val options: List<String>,
    val correctOptionIndex: Int,
    val explanation: String,
)

data class ExamFormField(
    val key: String,
    val label: String,
    val hint: String,
    val acceptedValues: List<String>,
)

data class SpeakingPromptCard(
    val id: String,
    val partLabel: String,
    val topic: String,
    val promptDe: String,
    val promptEn: String,
    val modelQuestionsOrSpeech: List<String>,
    val modelResponses: List<String>,
)

data class MockExamModule(
    val id: String,
    val title: String,
    val subtitle: String,
    val sourceRef: String,
    val skillArea: ExamSkillArea,
    val linkedPageAsset: String? = null,
    val questions: List<ExamTaskQuestion> = emptyList(),
    val formScenarioTitle: String? = null,
    val formScenarioText: String? = null,
    val formFields: List<ExamFormField> = emptyList(),
    val writingPromptTitle: String? = null,
    val writingSituation: String? = null,
    val writingBulletPoints: List<String> = emptyList(),
    val writingSampleAnswer: String? = null,
    val speakingCards: List<SpeakingPromptCard> = emptyList(),
)
