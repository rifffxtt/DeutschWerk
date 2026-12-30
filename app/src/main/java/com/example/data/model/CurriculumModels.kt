package com.example.data.model

enum class ArticleGender(val label: String) {
    DER("der"),
    DIE("die"),
    DAS("das"),
    PLURAL("die (Pl.)"),
    NONE(""),
}

enum class WordType(val label: String) {
    NOUN("Noun"),
    VERB("Verb"),
    ADJECTIVE("Adjective"),
    ADVERB("Adverb"),
    PREPOSITION("Preposition"),
    PRONOUN("Pronoun"),
    CONJUNCTION("Conjunction"),
    NUMBER("Number"),
    QUESTION("Question"),
    PHRASE("Phrase"),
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
    val themeCategory: String = "General",
    val wordType: WordType = WordType.PHRASE,
) {
    /** Clean German headword without dictionary pipe or suffix artifacts for display & speech. */
    val cleanGerman: String
        get() = german
            .replace("|", "")
            .replace(Regex("\\s*/\\s*-(?:in|nen)\\b"), "")
            .replace(Regex("\\s+"), " ")
            .trim()

    val displayWithArticle: String
        get() = when (article) {
            ArticleGender.DER -> "der $cleanGerman"
            ArticleGender.DIE -> "die $cleanGerman"
            ArticleGender.DAS -> "das $cleanGerman"
            ArticleGender.PLURAL -> "die $cleanGerman"
            ArticleGender.NONE -> cleanGerman
        }

    /** Full readable plural form (e.g. "die Bahnhöfe", "Singular only") instead of cryptic "-e" or "-n". */
    val readablePlural: String
        get() {
            val raw = pluralForm.trim()
            if (raw.isBlank()) return ""
            if (raw.contains("Sg.")) return "Singular only"
            if (raw.contains("Pl.")) return "Plural only"
            if (raw.contains("/")) return ""

            val base = cleanGerman.split(" ").lastOrNull()?.trim().orEmpty()
            if (base.isBlank()) return ""

            return when (raw) {
                "-" -> "die $base"
                "\"-" -> "die ${applyLastUmlaut(base)}"
                "-e", "-n", "-en", "-er", "-s", "-se", "-nen" -> "die $base${raw.removePrefix("-")}"
                "\"-e", "\"-er" -> "die ${applyLastUmlaut(base)}${raw.removePrefix("\"-")}"
                else -> if (raw.firstOrNull()?.isUpperCase() == true) "die $raw" else ""
            }
        }

    private fun applyLastUmlaut(word: String): String {
        val chars = word.toCharArray()
        for (i in chars.indices.reversed()) {
            val replacement = when (chars[i]) {
                'a' -> 'ä'
                'o' -> 'ö'
                'u' -> 'ü'
                'A' -> 'Ä'
                'O' -> 'Ö'
                'U' -> 'Ü'
                else -> null
            }
            if (replacement != null) {
                if (i > 0 && (chars[i - 1] == 'a' || chars[i - 1] == 'A') && chars[i] == 'u') {
                    chars[i - 1] = if (chars[i - 1] == 'A') 'Ä' else 'ä'
                } else {
                    chars[i] = replacement
                }
                return String(chars)
            }
        }
        return word
    }
}

enum class LearnSectionType(val badgeLabel: String) {
    DIALOGUE("Dialogue & Listening"),
    READING("Reading"),
    GRAMMAR("Grammar"),
    REDEMITTEL("Useful Phrases"),
    AUSSPRACHE("Pronunciation"),
    LANDESKUNDE("Culture (D-A-CH)"),
    NETZWERK_WG("The Netzwerk Flatshare"),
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
    MULTIPLE_CHOICE("Multiple Choice"),
    TRUE_FALSE("True / False"),
    FILL_IN_BLANK("Fill in the Blank"),
    MATCHING("Matching"),
    WORD_SORT("Sentence Order"),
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
    HOEREN("Listening", "Audio comprehension (Parts 1–3)"),
    LESEN("Reading", "Texts, ads & signs (Parts 1–3)"),
    SCHREIBEN("Writing", "Form & short message (Parts 1–2)"),
    SPRECHEN("Speaking", "Intro, cards & requests (Parts 1–3)"),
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
