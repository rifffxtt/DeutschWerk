package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.CurriculumProvider
import com.example.data.model.PracticeExercise
import com.example.data.repository.UserProgressSummary
import com.example.ui.components.DeutschTopBar
import com.example.ui.components.PracticeExerciseCard
import com.example.ui.theme.LocalArticleColors

@Composable
fun MistakeReviewScreen(
    progress: UserProgressSummary,
    activeUtteranceKey: String?,
    onBack: () -> Unit,
    onSpeakGerman: (String, String) -> Unit,
    onSubmitPractice: (PracticeExercise, Boolean) -> Unit,
    onOpenGrammarLab: () -> Unit,
    onOpenArena: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    val colors = LocalArticleColors.current

    // Snapshot the wrong exercises on entry so a solved item stays visible while the learner reads the explanation.
    val sessionIds = remember {
        progress.wrongExerciseIds.toList()
    }
    val reviewExercises = remember(sessionIds) {
        val lookup = CurriculumProvider.allReviewableExercises.associateBy { it.id }
        sessionIds.mapNotNull { lookup[it] }
    }
    val clearedInSession = reviewExercises.count { progress.exerciseProgressMap[it.id]?.isCorrect == true }

    Column(modifier = modifier.fillMaxSize()) {
        DeutschTopBar(
            title = "Mistake Review",
            subtitle = "Turn weak spots into strengths",
            totalXp = progress.totalXp,
            currentStreak = progress.currentStreak,
            onBackClick = onBack,
        )

        if (reviewExercises.isEmpty()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.8.dp, colors.hairline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(28.dp),
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = colors.successBg,
                            modifier = Modifier.size(60.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = colors.successText,
                                    modifier = Modifier.size(32.dp),
                                )
                            }
                        }
                        Text(
                            text = "All Clear!",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "Any exercise you miss in Chapters or the Grammar Lab automatically lands here so you can review it later.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Button(
                            onClick = onOpenGrammarLab,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("mistakes_open_grammar_button"),
                        ) {
                            Icon(Icons.Rounded.School, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(8.dp))
                            Text("Practice Grammar Lab")
                        }
                        OutlinedButton(
                            onClick = onOpenArena,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp),
                        ) {
                            Text("Open Practice Arena")
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (clearedInSession == reviewExercises.size) colors.successBg else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(0.8.dp, colors.hairline),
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
                                    text = if (clearedInSession == reviewExercises.size) {
                                        "Every mistake cleared!"
                                    } else {
                                        "Your Review Queue"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (clearedInSession == reviewExercises.size) {
                                        colors.successText
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                )
                                Text(
                                    text = "$clearedInSession / ${reviewExercises.size} fixed",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                            LinearProgressIndicator(
                                progress = { clearedInSession.toFloat() / reviewExercises.size.coerceAtLeast(1) },
                                color = if (clearedInSession == reviewExercises.size) colors.successText else MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                            )
                            Text(
                                text = "Solve each item correctly to earn +15 XP and remove it from your mistake queue.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                items(reviewExercises, key = { it.id }) { exercise ->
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

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}
