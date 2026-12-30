package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.curriculum.GrammarLabData
import com.example.data.curriculum.GrammarLesson
import com.example.data.model.PracticeExercise
import com.example.data.repository.UserProgressSummary
import com.example.ui.components.DeutschTopBar
import com.example.ui.components.PracticeExerciseCard
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.TtsSpeakerButton
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentAmberDark
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.DeepNavyDark
import com.example.ui.theme.DeepNavyLight
import com.example.ui.theme.LocalArticleColors

@Composable
fun GrammarLessonScreen(
    lesson: GrammarLesson,
    progress: UserProgressSummary,
    activeUtteranceKey: String?,
    onBack: () -> Unit,
    onSpeakGerman: (String, String) -> Unit,
    onMarkLearned: (GrammarLesson) -> Unit,
    onSubmitPractice: (PracticeExercise, Boolean) -> Unit,
    onOpenNextLesson: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    val colors = LocalArticleColors.current

    var activeTab by rememberSaveable(lesson.id) { mutableIntStateOf(0) }
    val isLearned = lesson.id in progress.completedGrammarLessonIds
    val solvedCount = lesson.practiceExercises.count { progress.exerciseProgressMap[it.id]?.isCorrect == true }
    val totalCount = lesson.practiceExercises.size
    val allDrillsMastered = totalCount > 0 && solvedCount == totalCount
    val nextLesson = GrammarLabData.getNextLesson(lesson.id)

    Column(modifier = modifier.fillMaxSize()) {
        DeutschTopBar(
            title = lesson.title,
            subtitle = "Lesson ${lesson.number} · ${lesson.chapterRange}",
            totalXp = progress.totalXp,
            currentStreak = progress.currentStreak,
            onBackClick = onBack,
        )

        // Clean 2-tab switcher: Learn vs Practice
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(0.8.dp, colors.hairline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    val tabs = listOf(
                        if (isLearned) "Learn ✓" else "Learn",
                        "Practice ($solvedCount/$totalCount)",
                    )
                    tabs.forEachIndexed { idx, label ->
                        val active = activeTab == idx
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant,
                            shadowElevation = if (active) 1.dp else 0.dp,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { activeTab = idx }
                                .testTag("grammar_lesson_tab_$idx"),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                                    color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }

        if (activeTab == 0) {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                // Formula Hero Card
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(DeepNavyDark, DeepNavy, DeepNavyLight),
                                    ),
                                )
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = ChampagneGold.copy(alpha = 0.2f),
                                ) {
                                    Text(
                                        text = lesson.levelTag.uppercase(),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            letterSpacing = 1.sp,
                                            fontSize = 10.sp,
                                        ),
                                        color = ChampagneGold,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    )
                                }
                                Text(
                                    text = lesson.chapterRange,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.72f),
                                )
                            }
                            Text(
                                text = lesson.shortSummary,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.88f),
                            )
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color.White.copy(alpha = 0.12f),
                                border = BorderStroke(0.8.dp, ChampagneGold.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        text = "KEY FORMULA",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            letterSpacing = 1.sp,
                                            fontSize = 10.sp,
                                        ),
                                        color = ChampagneGold,
                                    )
                                    Text(
                                        text = lesson.formula,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                    )
                                }
                            }
                        }
                    }
                }

                // Step-by-step rules
                item {
                    SectionHeaderRow(
                        eyebrow = "Step by Step",
                        title = "How It Works",
                    )
                }

                itemsIndexed(lesson.ruleSteps) { index, rule ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(0.8.dp, colors.hairline),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(14.dp),
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(28.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "${index + 1}",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                            Text(
                                text = rule,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                // Memory Trick Callout
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = colors.warningBg,
                        border = BorderStroke(0.8.dp, AccentAmber.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(16.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lightbulb,
                                contentDescription = null,
                                tint = AccentAmberDark,
                                modifier = Modifier.size(22.dp),
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "Memory Trick",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.warningText,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = lesson.memoryTrick,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }

                // Spoken Examples
                item {
                    SectionHeaderRow(
                        eyebrow = "Listen & Repeat",
                        title = "Real Examples",
                    )
                }

                itemsIndexed(lesson.examples) { idx, ex ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(0.8.dp, colors.hairline),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 6.dp),
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Text(
                                    text = ex.german,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = ex.english,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                ) {
                                    Text(
                                        text = ex.highlightNote,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                    )
                                }
                            }
                            TtsSpeakerButton(
                                textToSpeak = ex.german,
                                utteranceKey = "gram_ex_${lesson.id}_$idx",
                                activeUtteranceKey = activeUtteranceKey,
                                onSpeak = onSpeakGerman,
                            )
                        }
                    }
                }

                // Common Mistakes (crucial for self-study without a teacher)
                item {
                    SectionHeaderRow(
                        eyebrow = "Avoid These",
                        title = "Common Mistakes",
                    )
                }

                items(lesson.commonMistakes) { mistake ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(0.8.dp, colors.hairline),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Incorrect",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = mistake.wrongGerman,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.error,
                                    textDecoration = TextDecoration.LineThrough,
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Correct",
                                    tint = colors.successText,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = mistake.rightGerman,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.successText,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                            Text(
                                text = mistake.whyEnglish,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                // CTA button -> Mark learned & jump straight to Practice
                item {
                    Button(
                        onClick = {
                            if (!isLearned) {
                                onMarkLearned(lesson)
                            }
                            activeTab = 1
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentAmber,
                            contentColor = Color(0xFF1A140B),
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("grammar_mark_learned_button"),
                    ) {
                        Text(
                            text = if (isLearned) {
                                "Practice This Rule ($solvedCount/$totalCount)"
                            } else {
                                "Mark Learned (+20 XP) & Practice"
                            },
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        } else {
            // Practice tab with immediate interactive drills
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (allDrillsMastered) colors.successBg else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            0.8.dp,
                            if (allDrillsMastered) colors.successText.copy(alpha = 0.4f) else colors.hairline,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = if (allDrillsMastered) "Lesson Mastered!" else "Practice Drills",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (allDrillsMastered) colors.successText else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = "$solvedCount / $totalCount solved",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (allDrillsMastered) colors.successText else MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                            LinearProgressIndicator(
                                progress = {
                                    if (totalCount > 0) solvedCount.toFloat() / totalCount else 0f
                                },
                                color = if (allDrillsMastered) colors.successText else MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                            )
                            Text(
                                text = "Need a refresher? Switch back to Learn anytime without losing your progress.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                items(lesson.practiceExercises, key = { it.id }) { exercise ->
                    PracticeExerciseCard(
                        exercise = exercise,
                        savedProgress = progress.exerciseProgressMap[exercise.id],
                        activeUtteranceKey = activeUtteranceKey,
                        onSpeakGerman = onSpeakGerman,
                        onSubmitted = { isCorrect ->
                            onSubmitPractice(exercise, isCorrect)
                        },
                    )
                }

                if (allDrillsMastered) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, colors.successText.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = colors.successBg,
                                    modifier = Modifier.size(52.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.WorkspacePremium,
                                            contentDescription = null,
                                            tint = colors.successText,
                                            modifier = Modifier.size(28.dp),
                                        )
                                    }
                                }
                                Text(
                                    text = "Great job finishing Lesson ${lesson.number}!",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = if (nextLesson != null) {
                                        "Up next: Lesson ${nextLesson.number} · ${nextLesson.title}"
                                    } else {
                                        "You have completed all 12 A1 Grammar Lab lessons!"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                if (nextLesson != null) {
                                    Button(
                                        onClick = { onOpenNextLesson(nextLesson.id) },
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .testTag("grammar_next_lesson_button"),
                                    ) {
                                        Text("Next Lesson: ${nextLesson.title}", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                                    }
                                } else {
                                    OutlinedButton(
                                        onClick = onBack,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp),
                                    ) {
                                        Text("Back to Grammar Lab")
                                    }
                                }
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}
