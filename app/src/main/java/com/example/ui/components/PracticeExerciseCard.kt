package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.ExerciseProgressEntity
import com.example.data.model.BookPageRef
import com.example.data.model.ExerciseType
import com.example.data.model.PracticeExercise
import com.example.ui.theme.LocalArticleColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PracticeExerciseCard(
    exercise: PracticeExercise,
    savedProgress: ExerciseProgressEntity?,
    activeUtteranceKey: String?,
    onSpeakGerman: (String, String) -> Unit,
    onSubmitted: (Boolean) -> Unit,
    onOpenBookPage: ((BookPageRef) -> Unit)? = null,
    availableChapterPages: List<BookPageRef> = emptyList(),
    modifier: Modifier = Modifier,
) {
    val colors = LocalArticleColors.current
    var submitted by rememberSaveable(exercise.id) { mutableStateOf(savedProgress?.isCorrect == true) }
    var isCorrectResult by rememberSaveable(exercise.id) { mutableStateOf(savedProgress?.isCorrect == true) }

    var selectedOption by rememberSaveable(exercise.id) { mutableStateOf<String?>(null) }
    var blankInput by rememberSaveable(exercise.id) { mutableStateOf("") }

    val shuffledWordTiles = remember(exercise.id) { exercise.wordTiles.shuffled() }
    var chosenWordIndices by remember(exercise.id) { mutableStateOf(listOf<Int>()) }

    val rightOptions = remember(exercise.id) { exercise.matchingPairs.map { it.right }.distinct().shuffled() }
    val isReusableRight = rightOptions.size < exercise.matchingPairs.size
    var activeLeftIndex by remember(exercise.id) { mutableStateOf<Int?>(0) }
    var matchedAssignments by remember(exercise.id) { mutableStateOf(mapOf<Int, String>()) }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 0.9.dp,
            color = when {
                submitted && isCorrectResult -> colors.successText.copy(alpha = 0.35f)
                submitted && !isCorrectResult -> MaterialTheme.colorScheme.error.copy(alpha = 0.35f)
                else -> colors.hairline
            },
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("exercise_card_${exercise.id}"),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Surface(
                    shape = RoundedCornerShape(7.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                ) {
                    Text(
                        text = "${exercise.ubRef} · ${exercise.type.displayLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    )
                }
                if (savedProgress?.isCorrect == true) {
                    Surface(
                        shape = RoundedCornerShape(7.dp),
                        color = colors.successBg,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = colors.successText,
                                modifier = Modifier.size(12.dp),
                            )
                            Text(
                                text = "Solved",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.successText,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
                if (!exercise.audioPromptGerman.isNullOrBlank()) {
                    TtsSpeakerButton(
                        textToSpeak = exercise.audioPromptGerman,
                        utteranceKey = "prompt_${exercise.id}",
                        activeUtteranceKey = activeUtteranceKey,
                        onSpeak = onSpeakGerman,
                        contentDescription = "Read prompt (no answer)",
                        testTag = "exercise_prompt_audio_${exercise.id}",
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = exercise.instruction,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = exercise.promptGerman,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (exercise.promptEnglishHint.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = exercise.promptEnglishHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            when (exercise.type) {
                ExerciseType.MULTIPLE_CHOICE, ExerciseType.TRUE_FALSE -> {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        exercise.options.forEachIndexed { idx, opt ->
                            val isChosen = selectedOption == opt
                            val isAccepted = exercise.acceptedAnswers.any { it.equals(opt, ignoreCase = true) }
                            val bg = when {
                                submitted && isAccepted -> colors.successBg
                                submitted && isChosen && !isAccepted -> MaterialTheme.colorScheme.errorContainer
                                isChosen -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = bg,
                                border = if (isChosen && !submitted) {
                                    BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary)
                                } else {
                                    null
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clickable(enabled = !submitted) { selectedOption = opt }
                                    .testTag("ex_${exercise.id}_opt_$idx"),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when {
                                                    submitted && isAccepted -> colors.successText
                                                    isChosen -> MaterialTheme.colorScheme.primary
                                                    else -> MaterialTheme.colorScheme.surface
                                                },
                                            ),
                                    ) {
                                        if (isChosen || (submitted && isAccepted)) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onPrimary,
                                                modifier = Modifier.size(13.dp),
                                            )
                                        }
                                    }
                                    Text(
                                        text = opt,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = if (isChosen) FontWeight.SemiBold else FontWeight.Normal,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    ExerciseActionRow(
                        submitted = submitted,
                        canSubmit = selectedOption != null,
                        onSubmit = {
                            val chosen = selectedOption ?: return@ExerciseActionRow
                            val ok = exercise.acceptedAnswers.any { it.equals(chosen.trim(), ignoreCase = true) }
                            submitted = true
                            isCorrectResult = ok
                            onSubmitted(ok)
                        },
                        onReset = {
                            submitted = false
                            selectedOption = null
                        },
                        exerciseId = exercise.id,
                    )
                }

                ExerciseType.FILL_IN_BLANK -> {
                    OutlinedTextField(
                        value = blankInput,
                        onValueChange = { if (!submitted) blankInput = it },
                        label = { Text("Enter your answer") },
                        singleLine = true,
                        enabled = !submitted,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ex_${exercise.id}_input"),
                    )
                    if (!submitted) {
                        Spacer(modifier = Modifier.height(10.dp))
                        UmlautHelperRow(onCharInsert = { ch -> blankInput += ch })
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    ExerciseActionRow(
                        submitted = submitted,
                        canSubmit = blankInput.isNotBlank(),
                        onSubmit = {
                            val cleaned = blankInput.trim()
                            val ok = exercise.acceptedAnswers.any {
                                it.trim().equals(cleaned, ignoreCase = true)
                            }
                            submitted = true
                            isCorrectResult = ok
                            onSubmitted(ok)
                        },
                        onReset = {
                            submitted = false
                            blankInput = ""
                        },
                        exerciseId = exercise.id,
                    )
                }

                ExerciseType.WORD_SORT -> {
                    val builtSentence = chosenWordIndices
                        .mapNotNull { shuffledWordTiles.getOrNull(it) }
                        .joinToString(" ")
                        .replace(Regex("\\s+([.,?!])"), "$1")

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 58.dp),
                    ) {
                        Box(
                            contentAlignment = Alignment.CenterStart,
                            modifier = Modifier.padding(14.dp),
                        ) {
                            Text(
                                text = builtSentence.ifBlank { "Tap word tiles in the correct order..." },
                                style = MaterialTheme.typography.bodyLarge,
                                color = if (builtSentence.isBlank()) {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                fontWeight = if (builtSentence.isNotBlank()) FontWeight.SemiBold else FontWeight.Normal,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        shuffledWordTiles.forEachIndexed { idx, word ->
                            val isUsed = idx in chosenWordIndices
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isUsed) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                } else {
                                    MaterialTheme.colorScheme.surface
                                },
                                border = BorderStroke(
                                    0.9.dp,
                                    if (isUsed) MaterialTheme.colorScheme.primary else colors.hairline,
                                ),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable(enabled = !submitted) {
                                        chosenWordIndices = if (isUsed) {
                                            chosenWordIndices - idx
                                        } else {
                                            chosenWordIndices + idx
                                        }
                                    }
                                    .testTag("ex_${exercise.id}_tile_$idx"),
                            ) {
                                Text(
                                    text = word,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = if (isUsed) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    ExerciseActionRow(
                        submitted = submitted,
                        canSubmit = chosenWordIndices.size == shuffledWordTiles.size,
                        onSubmit = {
                            val ok = exercise.acceptedAnswers.any {
                                it.trim().equals(builtSentence.trim(), ignoreCase = true)
                            }
                            submitted = true
                            isCorrectResult = ok
                            onSubmitted(ok)
                        },
                        onReset = {
                            submitted = false
                            chosenWordIndices = emptyList()
                        },
                        exerciseId = exercise.id,
                    )
                }

                ExerciseType.MATCHING -> {
                    Text(
                        text = "Select a left item, then tap its match below:",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        exercise.matchingPairs.forEachIndexed { idx, pair ->
                            val isSelectedLeft = activeLeftIndex == idx
                            val assignedRight = matchedAssignments[idx]
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = when {
                                    submitted && assignedRight == pair.right -> colors.successBg
                                    submitted && assignedRight != null -> MaterialTheme.colorScheme.errorContainer
                                    isSelectedLeft -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                },
                                border = if (isSelectedLeft) {
                                    BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary)
                                } else {
                                    null
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clickable(enabled = !submitted) { activeLeftIndex = idx },
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = pair.left,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = assignedRight ?: "Tap...",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                        }
                    }

                    if (!submitted) {
                        Spacer(modifier = Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            rightOptions.forEach { rightText ->
                                val alreadyUsed = !isReusableRight && rightText in matchedAssignments.values
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (alreadyUsed) {
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                    } else {
                                        MaterialTheme.colorScheme.secondaryContainer
                                    },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clickable(enabled = activeLeftIndex != null) {
                                            val targetIdx = activeLeftIndex ?: return@clickable
                                            val nextAssignments = matchedAssignments + (targetIdx to rightText)
                                            matchedAssignments = nextAssignments
                                            activeLeftIndex = (0 until exercise.matchingPairs.size)
                                                .firstOrNull { it !in nextAssignments.keys }
                                        },
                                ) {
                                    Text(
                                        text = rightText,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    ExerciseActionRow(
                        submitted = submitted,
                        canSubmit = matchedAssignments.size == exercise.matchingPairs.size,
                        onSubmit = {
                            val ok = exercise.matchingPairs.indices.all { idx ->
                                matchedAssignments[idx] == exercise.matchingPairs[idx].right
                            }
                            submitted = true
                            isCorrectResult = ok
                            onSubmitted(ok)
                        },
                        onReset = {
                            submitted = false
                            matchedAssignments = emptyMap()
                            activeLeftIndex = 0
                        },
                        exerciseId = exercise.id,
                    )
                }
            }

            AnimatedVisibility(visible = submitted) {
                Column(modifier = Modifier.padding(top = 14.dp)) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isCorrectResult) colors.successBg else MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = if (isCorrectResult) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                                    contentDescription = null,
                                    tint = if (isCorrectResult) colors.successText else MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(20.dp),
                                )
                                Text(
                                    text = if (isCorrectResult) "Excellent! +15 XP" else "Not quite right",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (isCorrectResult) colors.successText else MaterialTheme.colorScheme.onErrorContainer,
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            if (!isCorrectResult && exercise.type == ExerciseType.MATCHING && exercise.matchingPairs.isNotEmpty()) {
                                Text(
                                    text = "Correct matches:",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                exercise.matchingPairs.forEach { pair ->
                                    Text(
                                        text = "${pair.left} → ${pair.right}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                            } else if (!isCorrectResult && exercise.acceptedAnswers.isNotEmpty()) {
                                Text(
                                    text = "Answer: ${exercise.acceptedAnswers.first()}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                            }
                            Text(
                                text = exercise.explanation,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isCorrectResult) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onErrorContainer,
                            )

                            if (!exercise.audioAnswerGerman.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                OutlinedButton(
                                    onClick = {
                                        onSpeakGerman(exercise.audioAnswerGerman, "answer_${exercise.id}")
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("ex_${exercise.id}_listen_answer"),
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Listen to answer")
                                }
                            }
                        }
                    }

                    val matchingPage = exercise.linkedBookPageAsset?.let { asset ->
                        availableChapterPages.firstOrNull { it.assetPath == asset }
                    }
                    if (matchingPage != null && onOpenBookPage != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = { onOpenBookPage(matchingPage) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Open textbook page (${matchingPage.pageLabel})")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExerciseActionRow(
    submitted: Boolean,
    canSubmit: Boolean,
    onSubmit: () -> Unit,
    onReset: () -> Unit,
    exerciseId: String,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
    ) {
        if (!submitted) {
            Button(
                onClick = onSubmit,
                enabled = canSubmit,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                ),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("ex_${exerciseId}_submit"),
            ) {
                Text("Check Answer", fontWeight = FontWeight.SemiBold)
            }
        } else {
            OutlinedButton(
                onClick = onReset,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("ex_${exerciseId}_retry"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Try Again")
            }
        }
    }
}
