package com.example.data.curriculum

import android.content.Context
import com.example.data.model.ChapterContent
import com.example.data.model.GrammarTable
import com.example.data.model.IrregularVerbRow
import com.example.data.model.MockExamModule
import com.example.data.model.PhrasePair
import com.example.data.model.PlattformContent
import com.example.data.model.PracticeExercise
import com.example.data.model.VocabItem

object CurriculumProvider {

    val chapters: List<ChapterContent> =
        Chapters01To02.all +
            Chapters03To04.all +
            Chapters05To06.all +
            Chapters07To08.all +
            Chapters09To10.all +
            Chapters11To12.all

    val plattformen: List<PlattformContent> = PlattformAndAppendixData.plattformen

    val grammarOverviewTables: List<GrammarTable> = PlattformAndAppendixData.grammarOverviewTables

    val irregularVerbs: List<IrregularVerbRow> = PlattformAndAppendixData.irregularVerbs

    val kurssprachePhrases: List<PhrasePair> = PlattformAndAppendixData.kurssprachePhrases

    val mockExams: List<MockExamModule> = MockExamsData.allModules

    val allPracticeExercises: List<PracticeExercise> =
        chapters.flatMap { it.practiceExercises } + plattformen.flatMap { it.reviewExercises }

    val grammarLessons: List<GrammarLesson> = GrammarLabData.lessons

    val allGrammarExercises: List<PracticeExercise> = GrammarLabData.allExercises

    val allReviewableExercises: List<PracticeExercise> =
        allPracticeExercises + allGrammarExercises

    val pronunciationRules: List<PronunciationRule> = GrammarLabData.pronunciationRules

    val genderClues: List<GenderClue> = GrammarLabData.genderClues

    val totalLearnSectionsCount: Int = chapters.sumOf { it.learnSections.size }

    val totalPracticeExercisesCount: Int = allPracticeExercises.size

    fun getChapter(chapterId: Int): ChapterContent =
        chapters.firstOrNull { it.id == chapterId } ?: chapters.first()

    fun getGrammarLesson(lessonId: String): GrammarLesson = GrammarLabData.getLesson(lessonId)

    fun loadVocabulary(context: Context): List<VocabItem> = GlossarLoader.loadAll(context)
}
