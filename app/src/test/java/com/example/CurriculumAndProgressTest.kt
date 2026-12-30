package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.audio.GermanTtsManager
import com.example.data.curriculum.CurriculumProvider
import com.example.data.model.ArticleGender
import com.example.data.model.ExerciseType
import com.example.data.model.VocabItem
import com.example.data.model.WordType
import com.example.data.repository.UserProgressSummary
import com.example.viewmodel.ArenaGenerator
import com.example.viewmodel.ArenaMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CurriculumAndProgressTest {

    @Test
    fun `initial progress and exam readiness breakdown start strictly at zero`() {
        val summary = UserProgressSummary()
        assertEquals(0, summary.totalXp)
        assertEquals(0, summary.currentStreak)
        assertEquals(0, summary.readinessPercent)
        assertEquals(0, summary.completedChapterIds.size)
        assertEquals(0, summary.completedExercisesCount)
        assertEquals(0, summary.masteredVocabCount)
        assertTrue(summary.completedLearnSectionKeys.isEmpty())
        assertTrue(summary.completedGrammarLessonIds.isEmpty())
        assertEquals(0, summary.grammarExercisesSolvedCount)
        assertTrue(summary.wrongExerciseIds.isEmpty())

        val b = summary.examBreakdown
        assertEquals(0, b.overallPercent)
        assertEquals(0, b.listeningPercent)
        assertEquals(0, b.readingPercent)
        assertEquals(0, b.writingPercent)
        assertEquals(0, b.speakingPercent)
        assertEquals(0, b.curriculumPercent)
        assertEquals(0, b.vocabPercent)
        assertEquals("Not Started", b.statusLabel)
    }

    @Test
    fun `tts sanitizer strips dictionary plural suffixes and grammar tags`() {
        assertEquals("die Flasche", GermanTtsManager.sanitizeForSpeech("die Flasche, -n"))
        assertEquals("der Tag", GermanTtsManager.sanitizeForSpeech("der Tag, -e"))
        assertEquals("das Handtuch", GermanTtsManager.sanitizeForSpeech("das Handtuch, \"-er"))
        assertEquals("die Milch", GermanTtsManager.sanitizeForSpeech("die Milch (Sg.)"))
        assertEquals("der Arzt", GermanTtsManager.sanitizeForSpeech("der Arzt / -in"))
        assertEquals("in", GermanTtsManager.sanitizeForSpeech("in (+ D.)"))
        assertEquals("ab, fahren", GermanTtsManager.sanitizeForSpeech("ab|fahren"))
    }

    @Test
    fun `vocab readable plural and word type metadata work cleanly`() {
        val flasche = VocabItem(
            id = "t1",
            chapterId = 1,
            sectionRef = "1a",
            german = "Flasche",
            article = ArticleGender.DIE,
            pluralForm = "-n",
            english = "bottle",
            wordType = WordType.NOUN,
        )
        assertEquals("die Flaschen", flasche.readablePlural)
        assertEquals("Noun", flasche.wordType.label)

        val handtuch = VocabItem(
            id = "t2",
            chapterId = 1,
            sectionRef = "1a",
            german = "Handtuch",
            article = ArticleGender.DAS,
            pluralForm = "\"-er",
            english = "towel",
            wordType = WordType.NOUN,
        )
        assertEquals("die Handtücher", handtuch.readablePlural)

        val milch = VocabItem(
            id = "t3",
            chapterId = 4,
            sectionRef = "1a",
            german = "Milch",
            article = ArticleGender.DIE,
            pluralForm = "Sg.",
            english = "milk",
            wordType = WordType.NOUN,
        )
        assertEquals("Singular only", milch.readablePlural)

        val fernsehen = VocabItem(
            id = "t4",
            chapterId = 11,
            sectionRef = "7",
            german = "fern|sehen",
            article = ArticleGender.NONE,
            english = "to watch TV",
            wordType = WordType.VERB,
        )
        assertEquals("fernsehen", fernsehen.cleanGerman)
        assertEquals("Verb", fernsehen.wordType.label)
    }

    @Test
    fun `all 12 chapters have separated learn and practice sections and valid book page assets`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val chapters = CurriculumProvider.chapters
        assertEquals(12, chapters.size)

        chapters.forEachIndexed { idx, chapter ->
            assertEquals(idx + 1, chapter.id)
            assertTrue("Chapter ${chapter.id} missing learnSections", chapter.learnSections.isNotEmpty())
            assertTrue("Chapter ${chapter.id} missing practiceExercises", chapter.practiceExercises.isNotEmpty())
            assertTrue("Chapter ${chapter.id} missing canDoChecklist", chapter.canDoChecklist.isNotEmpty())
            assertTrue("Chapter ${chapter.id} missing embeddedPages", chapter.embeddedPages.isNotEmpty())

            chapter.embeddedPages.forEach { page ->
                context.assets.open(page.assetPath).use { stream ->
                    assertTrue("Empty page asset: ${page.assetPath}", stream.available() > 0)
                }
            }
        }
    }

    @Test
    fun `glossar loads over 400 vocab items and all 6 arena modes generate valid questions`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val vocab = CurriculumProvider.loadVocabulary(context)
        assertTrue("Expected > 400 vocab items, got ${vocab.size}", vocab.size > 400)
        assertTrue(vocab.any { it.article == ArticleGender.DER })
        assertTrue(vocab.any { it.article == ArticleGender.DIE })
        assertTrue(vocab.any { it.article == ArticleGender.DAS })

        assertEquals(6, ArenaMode.entries.size)
        assertEquals(12, ArenaGenerator.generateArticleBlitz(vocab, 12).size)
        assertEquals(8, ArenaGenerator.generateListeningLab(8).size)
        assertEquals(10, ArenaGenerator.generateVerbTrainer(10).size)
        assertEquals(10, ArenaGenerator.generateTranslationSprint(vocab, 10).size)
        assertEquals(8, ArenaGenerator.generateSentenceBuilder(8).size)
        assertEquals(10, ArenaGenerator.generateBossQuiz(10).size)
    }

    @Test
    fun `practice exercises enforce no-spoiler audio prompt`() {
        CurriculumProvider.allPracticeExercises.forEach { ex ->
            val promptAudio = ex.audioPromptGerman
            if (promptAudio != null && ex.type != ExerciseType.MATCHING) {
                ex.acceptedAnswers.forEach { answer ->
                    assertFalse(
                        "Exercise ${ex.id} audioPromptGerman must not reveal answer '$answer'",
                        promptAudio.equals(answer, ignoreCase = true) ||
                            (ex.type == ExerciseType.WORD_SORT && promptAudio.contains(answer.removeSuffix("."), ignoreCase = true)),
                    )
                }
            }
            if (ex.type == ExerciseType.MATCHING) {
                val spoilerPattern = Regex("\\((der|die|das|separable|inseparable[^)]*)\\)", RegexOption.IGNORE_CASE)
                ex.matchingPairs.forEach { pair ->
                    assertFalse(
                        "Matching exercise ${ex.id} leaks hint in '${pair.right}'",
                        spoilerPattern.containsMatchIn(pair.right),
                    )
                    assertFalse(
                        "Matching exercise ${ex.id} leaks hint in '${pair.left}'",
                        spoilerPattern.containsMatchIn(pair.left),
                    )
                }
            }
        }
        CurriculumProvider.mockExams.forEach { exam ->
            assertNotNull(exam.id)
            exam.linkedPageAsset?.let { asset ->
                val context = ApplicationProvider.getApplicationContext<Context>()
                context.assets.open(asset).use { stream ->
                    assertTrue(stream.available() > 0)
                }
            }
        }
    }

    @Test
    fun `listening lab and boss quiz hide transcripts and answers before submit`() {
        val listening = ArenaGenerator.generateListeningLab(20)
        assertTrue(listening.isNotEmpty())
        listening.forEach { q ->
            assertFalse(
                "Listening Lab ${q.id} prompt must not equal audio script",
                q.questionPrompt.equals(q.audioScriptGerman, ignoreCase = true),
            )
            assertFalse(
                "Listening Lab ${q.id} prompt must not equal transcript",
                q.questionPrompt.equals(q.transcriptGerman, ignoreCase = true),
            )
        }

        val boss = ArenaGenerator.generateBossQuiz(50)
        val bq4 = boss.firstOrNull { it.id == "bq_extra_4" }
        assertNotNull(bq4)
        assertFalse(
            "bq_extra_4 audioPromptGerman must not speak 'zur'",
            bq4!!.audioPromptGerman?.contains("zur", ignoreCase = true) == true,
        )
    }

    @Test
    fun `grammar lab has 12 complete lessons, 48 valid zero-spoiler drills, sounds, and gender clues`() {
        val lessons = CurriculumProvider.grammarLessons
        assertEquals(12, lessons.size)
        assertEquals(48, CurriculumProvider.allGrammarExercises.size)
        assertTrue(CurriculumProvider.pronunciationRules.size >= 8)
        assertEquals(3, CurriculumProvider.genderClues.size)

        val seenIds = mutableSetOf<String>()
        lessons.forEachIndexed { idx, lesson ->
            assertEquals(idx + 1, lesson.number)
            assertTrue("Lesson ${lesson.id} missing formula", lesson.formula.isNotBlank())
            assertTrue("Lesson ${lesson.id} missing ruleSteps", lesson.ruleSteps.size >= 3)
            assertTrue("Lesson ${lesson.id} missing memoryTrick", lesson.memoryTrick.isNotBlank())
            assertTrue("Lesson ${lesson.id} missing examples", lesson.examples.size >= 3)
            assertTrue("Lesson ${lesson.id} missing commonMistakes", lesson.commonMistakes.size >= 2)
            assertEquals("Lesson ${lesson.id} should have 4 drills", 4, lesson.practiceExercises.size)

            lesson.practiceExercises.forEach { ex ->
                assertTrue("Duplicate exercise id: ${ex.id}", seenIds.add(ex.id))
                assertTrue("Missing acceptedAnswers in ${ex.id}", ex.acceptedAnswers.isNotEmpty())
                assertTrue("Missing explanation in ${ex.id}", ex.explanation.isNotBlank())

                when (ex.type) {
                    ExerciseType.MULTIPLE_CHOICE, ExerciseType.TRUE_FALSE -> {
                        assertTrue(
                            "Exercise ${ex.id} accepted answer must match an option",
                            ex.acceptedAnswers.all { ans -> ex.options.any { it.equals(ans, ignoreCase = true) } },
                        )
                    }
                    ExerciseType.WORD_SORT -> {
                        assertTrue("Word sort ${ex.id} audioPrompt must not spoil answer", ex.audioPromptGerman == null)
                        val joined = ex.wordTiles.joinToString(" ").replace(Regex("\\s+([.,?!])"), "$1")
                        assertTrue(
                            "Word sort ${ex.id} tiles '$joined' must match accepted answer ${ex.acceptedAnswers}",
                            ex.acceptedAnswers.any { it.equals(joined, ignoreCase = true) },
                        )
                    }
                    else -> Unit
                }
            }
        }
    }
}
