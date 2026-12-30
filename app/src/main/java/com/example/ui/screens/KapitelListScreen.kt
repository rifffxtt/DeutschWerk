package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ChapterContent
import com.example.data.model.PlattformContent
import com.example.data.model.PracticeExercise
import com.example.data.repository.UserProgressSummary
import com.example.ui.components.DeutschTopBar
import com.example.ui.components.PracticeExerciseCard
import com.example.ui.components.TtsSpeakerButton
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentAmberDark
import com.example.ui.theme.LocalArticleColors

@Composable
fun KapitelListScreen(
    chapters: List<ChapterContent>,
    plattformen: List<PlattformContent>,
    progress: UserProgressSummary,
    activeUtteranceKey: String?,
    onSpeakGerman: (String, String) -> Unit,
    onSubmitPractice: (PracticeExercise, Boolean) -> Unit,
    onOpenChapter: (Int) -> Unit,
    onOpenAppendix: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalArticleColors.current

    Column(modifier = modifier.fillMaxSize()) {
        DeutschTopBar(
            title = "Lernpfad A1",
            subtitle = "12 Kapitel · Kursbuch & Übungsbuch",
            totalXp = progress.totalXp,
            currentStreak = progress.currentStreak,
        )

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            item {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 2.dp,
                    border = BorderStroke(0.8.dp, colors.hairline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenAppendix)
                        .testTag("kapitel_open_appendix_button"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(14.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(42.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.School,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Grammatikübersicht & Verben",
                                style = MaterialTheme.typography.titleSmall,
                            )
                            Text(
                                text = "75+ unregelmäßige Verben, Satzbau & Kurssprache",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            chapters.forEach { chapter ->
                item(key = "ch_${chapter.id}") {
                    val learnDone = chapter.learnSections.count {
                        it.id in progress.completedLearnSectionKeys
                    }
                    val practiceDone = chapter.practiceExercises.count {
                        progress.exerciseProgressMap[it.id]?.isCorrect == true
                    }
                    val isComplete = chapter.id in progress.completedChapterIds

                    ChapterJourneyCard(
                        chapter = chapter,
                        learnDone = learnDone,
                        practiceDone = practiceDone,
                        isCompleted = isComplete,
                        onClick = { onOpenChapter(chapter.id) },
                    )
                }

                val plattformAfter = plattformen.firstOrNull { it.afterChapter == chapter.id }
                if (plattformAfter != null) {
                    item(key = "pl_${plattformAfter.id}") {
                        PlattformReviewCard(
                            plattform = plattformAfter,
                            progress = progress,
                            activeUtteranceKey = activeUtteranceKey,
                            onSpeakGerman = onSpeakGerman,
                            onSubmitPractice = onSubmitPractice,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChapterJourneyCard(
    chapter: ChapterContent,
    learnDone: Int,
    practiceDone: Int,
    isCompleted: Boolean,
    onClick: () -> Unit,
) {
    val colors = LocalArticleColors.current
    val learnFraction = if (chapter.learnSections.isNotEmpty()) {
        learnDone.toFloat() / chapter.learnSections.size
    } else 0f
    val practiceFraction = if (chapter.practiceExercises.isNotEmpty()) {
        practiceDone.toFloat() / chapter.practiceExercises.size
    } else 0f

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        border = BorderStroke(
            width = if (isCompleted) 1.2.dp else 0.8.dp,
            color = if (isCompleted) colors.successText.copy(alpha = 0.5f) else colors.hairline,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("chapter_card_${chapter.id}"),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isCompleted) colors.successBg else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f),
                    modifier = Modifier.size(50.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (isCompleted) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Abgeschlossen",
                                tint = colors.successText,
                                modifier = Modifier.size(24.dp),
                            )
                        } else {
                            Text(
                                text = chapter.id.toString().padStart(2, '0'),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${chapter.kbPages} · ${chapter.ubPages}".uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            letterSpacing = 0.7.sp,
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = chapter.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = chapter.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.size(34.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Kapitel öffnen",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }

            // Dual slim separated tracks: Kursbuch vs Übungsbuch
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Lernen (KB)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = "$learnDone/${chapter.learnSections.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { learnFraction },
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp)),
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Üben (ÜB)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = "$practiceDone/${chapter.practiceExercises.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = AccentAmberDark,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { practiceFraction },
                        color = AccentAmber,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp)),
                    )
                }
            }
        }
    }
}

@Composable
private fun PlattformReviewCard(
    plattform: PlattformContent,
    progress: UserProgressSummary,
    activeUtteranceKey: String?,
    onSpeakGerman: (String, String) -> Unit,
    onSubmitPractice: (PracticeExercise, Boolean) -> Unit,
) {
    val colors = LocalArticleColors.current
    var expanded by remember(plattform.id) { mutableStateOf(false) }

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = colors.warningBg.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, AccentAmber.copy(alpha = 0.4f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("plattform_card_${plattform.id}"),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable { expanded = !expanded },
            ) {
                Surface(
                    shape = CircleShape,
                    color = AccentAmber.copy(alpha = 0.2f),
                    modifier = Modifier.size(38.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Public,
                            contentDescription = null,
                            tint = AccentAmberDark,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = plattform.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "${plattform.subtitle} · ${plattform.kbPages}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "Einklappen" else "Ausklappen",
                    modifier = Modifier.size(22.dp),
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    plattform.culturalHighlights.forEachIndexed { idx, pair ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = pair.german,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Text(
                                        text = pair.english,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                TtsSpeakerButton(
                                    textToSpeak = pair.german,
                                    utteranceKey = "pl_${plattform.id}_$idx",
                                    activeUtteranceKey = activeUtteranceKey,
                                    onSpeak = onSpeakGerman,
                                )
                            }
                        }
                    }

                    plattform.reviewExercises.forEach { ex ->
                        PracticeExerciseCard(
                            exercise = ex,
                            savedProgress = progress.exerciseProgressMap[ex.id],
                            activeUtteranceKey = activeUtteranceKey,
                            onSpeakGerman = onSpeakGerman,
                            onSubmitted = { ok -> onSubmitPractice(ex, ok) },
                        )
                    }
                }
            }
        }
    }
}
