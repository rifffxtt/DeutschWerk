package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ChapterContent
import com.example.data.model.ExamSkillArea
import com.example.data.model.MockExamModule
import com.example.data.repository.UserProgressSummary
import com.example.ui.components.A1ExamReadinessCard
import com.example.ui.components.DeutschTopBar
import com.example.ui.components.ReadinessRing
import com.example.ui.components.SectionHeaderRow
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentAmberDark
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.DeepNavyDark
import com.example.ui.theme.DeepNavyLight
import com.example.ui.theme.DeepNavyMid
import com.example.ui.theme.LocalArticleColors

private data class ExamCarouselItem(
    val area: ExamSkillArea,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val tintColor: Color,
    val bgColor: Color,
)

@Composable
fun HeuteScreen(
    chapters: List<ChapterContent>,
    mockExams: List<MockExamModule>,
    progress: UserProgressSummary,
    vocabCount: Int,
    onOpenChapter: (Int) -> Unit,
    onOpenExamsHub: () -> Unit,
    onOpenExam: (String) -> Unit,
    onOpenAppendix: () -> Unit,
    onOpenGrammarLesson: (String) -> Unit,
    onOpenMistakes: () -> Unit,
    onOpenArena: () -> Unit,
    onOpenWortschatz: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalArticleColors.current
    val nextChapter = chapters.firstOrNull { it.id !in progress.completedChapterIds } ?: chapters.first()
    val nextGrammarLesson = com.example.data.curriculum.CurriculumProvider.grammarLessons.firstOrNull {
        it.id !in progress.completedGrammarLessonIds
    } ?: com.example.data.curriculum.CurriculumProvider.grammarLessons.first()
    val mistakesCount = progress.wrongExerciseIds.size
    val dailyFraction = if (progress.dailyGoalXp > 0) {
        (progress.totalXp.toFloat() / progress.dailyGoalXp).coerceIn(0f, 1f)
    } else {
        0f
    }

    val examCarouselItems = listOf(
        ExamCarouselItem(
            area = ExamSkillArea.HOEREN,
            title = "Listening",
            subtitle = "Dialogues & announcements",
            icon = Icons.Rounded.Headphones,
            tintColor = colors.derText,
            bgColor = colors.derBg,
        ),
        ExamCarouselItem(
            area = ExamSkillArea.LESEN,
            title = "Reading",
            subtitle = "Emails, ads & signs",
            icon = Icons.Rounded.AutoStories,
            tintColor = colors.dasText,
            bgColor = colors.dasBg,
        ),
        ExamCarouselItem(
            area = ExamSkillArea.SCHREIBEN,
            title = "Writing",
            subtitle = "Forms & short emails",
            icon = Icons.Rounded.Spellcheck,
            tintColor = colors.warningText,
            bgColor = colors.warningBg,
        ),
        ExamCarouselItem(
            area = ExamSkillArea.SPRECHEN,
            title = "Speaking",
            subtitle = "Intro, cards & requests",
            icon = Icons.Rounded.RecordVoiceOver,
            tintColor = colors.dieText,
            bgColor = colors.dieBg,
        ),
    )

    Column(modifier = modifier.fillMaxSize()) {
        DeutschTopBar(
            title = "DeutschWerk",
            subtitle = "A1 Studio · Netzwerk neu",
            totalXp = progress.totalXp,
            currentStreak = progress.currentStreak,
        )

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            // Calm Navy Hero Card
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(DeepNavyDark, DeepNavy, DeepNavyMid, DeepNavyLight),
                                ),
                            )
                            .drawBehind {
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.04f),
                                    radius = size.maxDimension * 0.42f,
                                    center = Offset(size.width * 0.92f, size.height * 0.14f),
                                )
                                drawCircle(
                                    color = ChampagneGold.copy(alpha = 0.09f),
                                    radius = size.maxDimension * 0.28f,
                                    center = Offset(size.width * 0.92f, size.height * 0.14f),
                                    style = Stroke(width = 1.5.dp.toPx()),
                                )
                            }
                            .padding(20.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                ReadinessRing(
                                    percent = progress.readinessPercent,
                                    size = 88.dp,
                                    strokeWidth = 8.dp,
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "WELCOME",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            letterSpacing = 1.2.sp,
                                            fontSize = 10.sp,
                                        ),
                                        color = ChampagneGold,
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "Hi, ${progress.learnerName}",
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = if (progress.totalXp == 0) {
                                            "Starting fresh at 0 XP. Begin your first lesson!"
                                        } else {
                                            "${progress.completedExercisesCount} exercises & ${progress.masteredVocabCount} words mastered."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.82f),
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color.White.copy(alpha = 0.09f),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                ) {
                                    HeroMetric("${progress.totalXp} XP", "Points", Modifier.weight(1f))
                                    Box(
                                        modifier = Modifier
                                            .width(1.dp)
                                            .height(28.dp)
                                            .background(Color.White.copy(alpha = 0.16f)),
                                    )
                                    HeroMetric("${progress.currentStreak} d", "Streak", Modifier.weight(1f))
                                    Box(
                                        modifier = Modifier
                                            .width(1.dp)
                                            .height(28.dp)
                                            .background(Color.White.copy(alpha = 0.16f)),
                                    )
                                    HeroMetric("${progress.completedChapterIds.size}/12", "Chapters", Modifier.weight(1f))
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = "Daily Goal",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.78f),
                                    )
                                    Text(
                                        text = "${progress.totalXp} / ${progress.dailyGoalXp} XP",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ChampagneGold,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { dailyFraction },
                                    color = ChampagneGold,
                                    trackColor = Color.White.copy(alpha = 0.16f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                )
                            }

                            Button(
                                onClick = { onOpenChapter(nextChapter.id) },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AccentAmber,
                                    contentColor = Color(0xFF1A140B),
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 50.dp)
                                    .testTag("hero_start_chapter_button"),
                            ) {
                                Text(
                                    text = if (progress.totalXp == 0) {
                                        "Start Chapter ${nextChapter.id} · ${nextChapter.title}"
                                    } else {
                                        "Continue Chapter ${nextChapter.id} · ${nextChapter.title}"
                                    },
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Prominent Goethe A1 Exam Readiness Tracker
            item {
                A1ExamReadinessCard(
                    breakdown = progress.examBreakdown,
                    onOpenExams = onOpenExamsHub,
                )
            }

            // Start Deutsch 1 Exam Carousel
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        SectionHeaderRow(
                            eyebrow = "Mock Exams",
                            title = "Start Deutsch 1",
                            modifier = Modifier.weight(1f),
                        )
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clickable(onClick = onOpenExamsHub)
                                .testTag("open_all_mock_exams_button"),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            ) {
                                Text(
                                    text = "All ${mockExams.size}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        items(examCarouselItems, key = { it.area.name }) { card ->
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(0.8.dp, colors.hairline),
                                modifier = Modifier
                                    .width(156.dp)
                                    .clickable {
                                        val first = mockExams.firstOrNull { it.skillArea == card.area }
                                        if (first != null) onOpenExam(first.id) else onOpenExamsHub()
                                    }
                                    .testTag("heute_exam_chip_${card.title}"),
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = card.bgColor,
                                        modifier = Modifier.size(38.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = card.icon,
                                                contentDescription = null,
                                                tint = card.tintColor,
                                                modifier = Modifier.size(19.dp),
                                            )
                                        }
                                    }
                                    Column {
                                        Text(
                                            text = card.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = card.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Vocabulary, Grammar & 6-Mode Practice Arena
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeaderRow(
                        eyebrow = "Study Tools",
                        title = "Vocabulary & Grammar",
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        StudioBentoCard(
                            icon = Icons.AutoMirrored.Rounded.MenuBook,
                            eyebrow = "GLOSSARY A1",
                            title = "$vocabCount Words",
                            subtitle = "Browse, cards & quiz",
                            accentBg = colors.derBg,
                            accentFg = colors.derText,
                            onClick = onOpenWortschatz,
                            testTag = "open_vocab_shortcut_card",
                            modifier = Modifier.weight(1f),
                        )
                        StudioBentoCard(
                            icon = Icons.Rounded.School,
                            eyebrow = "LEARN & DRILL",
                            title = "Grammar Lab",
                            subtitle = if (progress.completedGrammarLessonIds.isEmpty()) {
                                "12 lessons & 48 drills"
                            } else {
                                "${progress.completedGrammarLessonIds.size}/12 lessons done"
                            },
                            accentBg = colors.dasBg,
                            accentFg = colors.dasText,
                            onClick = onOpenAppendix,
                            testTag = "open_grammar_appendix_card",
                            modifier = Modifier.weight(1f),
                        )
                    }

                    // Self-study smart row: Next Grammar Lesson + Mistake Review
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        StudioBentoCard(
                            icon = if (mistakesCount > 0) Icons.Rounded.ErrorOutline else Icons.Rounded.CheckCircle,
                            eyebrow = "WEAK SPOTS",
                            title = if (mistakesCount > 0) "$mistakesCount to Review" else "Mistake Review",
                            subtitle = if (mistakesCount > 0) "Fix missed exercises" else "All clear · 0 mistakes",
                            accentBg = if (mistakesCount > 0) MaterialTheme.colorScheme.errorContainer else colors.successBg,
                            accentFg = if (mistakesCount > 0) MaterialTheme.colorScheme.error else colors.successText,
                            onClick = onOpenMistakes,
                            testTag = "open_mistake_review_card",
                            modifier = Modifier.weight(1f),
                        )
                        StudioBentoCard(
                            icon = Icons.Rounded.RecordVoiceOver,
                            eyebrow = "NEXT LESSON",
                            title = "Lesson ${nextGrammarLesson.number}",
                            subtitle = nextGrammarLesson.title,
                            accentBg = colors.warningBg,
                            accentFg = colors.warningText,
                            onClick = { onOpenGrammarLesson(nextGrammarLesson.id) },
                            testTag = "open_next_grammar_lesson_card",
                            modifier = Modifier.weight(1f),
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(0.9.dp, AccentAmber.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenArena)
                            .testTag("open_arena_shortcut_card"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.padding(16.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = colors.warningBg,
                                modifier = Modifier.size(46.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.EmojiEvents,
                                        contentDescription = null,
                                        tint = AccentAmberDark,
                                        modifier = Modifier.size(23.dp),
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Practice Arena · 6 Modes",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "Articles, Listening Lab, Verbs, Meaning Sprint, Sentences & Boss Mix",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "Open Arena",
                                tint = AccentAmberDark,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroMetric(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier,
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = Color.White,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.72f),
        )
    }
}

@Composable
private fun StudioBentoCard(
    icon: ImageVector,
    eyebrow: String,
    title: String,
    subtitle: String,
    accentBg: Color,
    accentFg: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val colors = LocalArticleColors.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.8.dp, colors.hairline),
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag(testTag),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = accentBg,
                modifier = Modifier.size(38.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentFg,
                        modifier = Modifier.size(19.dp),
                    )
                }
            }
            Column {
                Text(
                    text = eyebrow,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
