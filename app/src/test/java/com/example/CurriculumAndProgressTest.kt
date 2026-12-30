package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.curriculum.CurriculumProvider
import com.example.data.model.ArticleGender
import com.example.data.model.ExerciseType
import com.example.data.repository.UserProgressSummary
import com.example.viewmodel.ArenaGenerator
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
    fun `initial progress starts strictly at zero`() {
        val summary = UserProgressSummary()
        assertEquals(0, summary.totalXp)
        assertEquals(0, summary.currentStreak)
        assertEquals(0, summary.readinessPercent)
        assertEquals(0, summary.completedChapterIds.size)
        assertEquals(0, summary.completedExercisesCount)
        assertEquals(0, summary.masteredVocabCount)
        assertTrue(summary.completedLearnSectionKeys.isEmpty())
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
    fun `glossar loads over 400 vocab items with valid article genders`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val vocab = CurriculumProvider.loadVocabulary(context)
        assertTrue("Expected > 400 vocab items, got ${vocab.size}", vocab.size > 400)
        assertTrue(vocab.any { it.article == ArticleGender.DER })
        assertTrue(vocab.any { it.article == ArticleGender.DIE })
        assertTrue(vocab.any { it.article == ArticleGender.DAS })

        val blitz = ArenaGenerator.generateArticleBlitz(vocab, 12)
        assertEquals(12, blitz.size)
        val sentences = ArenaGenerator.generateSentenceBuilder(8)
        assertEquals(8, sentences.size)
        val boss = ArenaGenerator.generateBossQuiz(10)
        assertEquals(10, boss.size)
    }

    @Test
    fun `practice exercises enforce no-spoiler audio prompt`() {
        CurriculumProvider.allPracticeExercises.forEach { ex ->
            val promptAudio = ex.audioPromptGerman
            if (promptAudio != null && ex.type != ExerciseType.MATCHING) {
                ex.acceptedAnswers.forEach { answer ->
                    assertFalse(
                        "Exercise ${ex.id} audioPromptGerman must not reveal answer '$answer'",
                        promptAudio.equals(answer, ignoreCase = true),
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
}
