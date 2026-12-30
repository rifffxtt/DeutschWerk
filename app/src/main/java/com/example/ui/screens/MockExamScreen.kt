package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.BookPageRef
import com.example.data.model.ExamSkillArea
import com.example.data.model.MockExamModule
import com.example.data.repository.UserProgressSummary
import com.example.ui.components.BookPageLightboxDialog
import com.example.ui.components.DeutschTopBar
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.TtsSpeakerButton
import com.example.ui.components.UmlautHelperRow
import com.example.ui.theme.LocalArticleColors
import com.example.viewmodel.MockExamSessionState

@Composable
fun MockExamHubScreen(
    exams: List<MockExamModule>,
    progress: UserProgressSummary,
    onBack: () -> Unit,
    onOpenExam: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    val colors = LocalArticleColors.current

    Column(modifier = modifier.fillMaxSize()) {
        DeutschTopBar(
            title = "Start Deutsch 1",
            subtitle = "Prüfungstraining 1–4 · Goethe A1",
            totalXp = progress.totalXp,
            currentStreak = progress.currentStreak,
            onBackClick = onBack,
        )

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            ExamSkillArea.entries.forEach { area ->
                val areaExams = exams.filter { it.skillArea == area }
                item(key = "hdr_${area.name}") {
                    SectionHeaderRow(
                        eyebrow = area.subtitle,
                        title = area.title,
                    )
                }
                items(areaExams, key = { it.id }) { exam ->
                    val best = progress.mockExamResults
                        .filter { it.examId == exam.id }
                        .maxByOrNull { it.score }
                    val (icon, bg, fg) = when (area) {
                        ExamSkillArea.HOEREN -> Triple(Icons.Rounded.Headphones, colors.derBg, colors.derText)
                        ExamSkillArea.LESEN -> Triple(Icons.Rounded.AutoStories, colors.dasBg, colors.dasText)
                        ExamSkillArea.SCHREIBEN -> Triple(Icons.Rounded.Spellcheck, colors.warningBg, colors.warningText)
                        ExamSkillArea.SPRECHEN -> Triple(Icons.Rounded.RecordVoiceOver, colors.dieBg, colors.dieText)
                    }

                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 2.dp,
                        border = BorderStroke(0.8.dp, colors.hairline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenExam(exam.id) }
                            .testTag("exam_hub_card_${exam.id}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = bg,
                                modifier = Modifier.size(46.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = fg,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = exam.title,
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                Text(
                                    text = exam.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (best != null) {
                                        "Bestes Ergebnis: ${best.score}/${best.maxScore} · ${exam.sourceRef}"
                                    } else {
                                        exam.sourceRef
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = fg,
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "Starten",
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MockExamRunnerScreen(
    exam: MockExamModule,
    sessionState: MockExamSessionState,
    progress: UserProgressSummary,
    activeUtteranceKey: String?,
    onBack: () -> Unit,
    onPlayExamAudio: (String, String) -> Unit,
    onSelectAndSubmitQuestion: (MockExamModule, String, Int) -> Unit,
    onFinishQuestionExam: (MockExamModule) -> Unit,
    onUpdateFormField: (String, String) -> Unit,
    onCheckFormExam: (MockExamModule) -> Unit,
    onUpdateEmailDraft: (String) -> Unit,
    onEvaluateEmail: (MockExamModule) -> Unit,
    onMarkSpeakingPracticed: (MockExamModule, Int) -> Unit,
    onSpeakGerman: (String, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)
    val colors = LocalArticleColors.current
    var zoomedPage by remember { mutableStateOf<BookPageRef?>(null) }

    zoomedPage?.let { page ->
        BookPageLightboxDialog(
            pageRef = page,
            onDismiss = { zoomedPage = null },
        )
    }

    Column(modifier = modifier.fillMaxSize()) {
        DeutschTopBar(
            title = exam.title,
            subtitle = exam.sourceRef,
            totalXp = progress.totalXp,
            currentStreak = progress.currentStreak,
            onBackClick = onBack,
        )

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            exam.linkedPageAsset?.let { asset ->
                item {
                    OutlinedButton(
                        onClick = {
                            zoomedPage = BookPageRef(
                                assetPath = asset,
                                pageLabel = exam.sourceRef,
                                title = exam.title,
                                description = exam.subtitle,
                            )
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Original-Prüfungsseite anzeigen")
                    }
                }
            }

            when (exam.skillArea) {
                ExamSkillArea.HOEREN, ExamSkillArea.LESEN -> {
                    items(exam.questions, key = { it.id }) { q ->
                        val chosenIdx = sessionState.selectedOptions[q.id]
                        val isSubmitted = q.id in sessionState.submittedQuestionIds
                        val isCorrect = chosenIdx == q.correctOptionIndex
                        val playCount = sessionState.listenPlayCounts[q.id] ?: 0

                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surface,
                            shadowElevation = 2.dp,
                            border = BorderStroke(0.8.dp, colors.hairline),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    text = q.partLabel.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Text(
                                    text = q.instruction,
                                    style = MaterialTheme.typography.titleMedium,
                                )

                                if (exam.skillArea == ExamSkillArea.HOEREN && !q.audioOnlyScript.isNullOrBlank()) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    ) {
                                        Button(
                                            onClick = { onPlayExamAudio(q.id, q.audioOnlyScript) },
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("exam_play_audio_${q.id}"),
                                        ) {
                                            Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                if (activeUtteranceKey == "exam_audio_${q.id}") "Wird abgespielt …"
                                                else "Audio anhören",
                                            )
                                        }
                                        Text(
                                            text = "Gehört: ${playCount}x",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                } else {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Text(
                                            text = q.stimulusText,
                                            style = MaterialTheme.typography.bodyMedium,
                                            modifier = Modifier.padding(14.dp),
                                        )
                                    }
                                }

                                q.options.forEachIndexed { idx, opt ->
                                    val bg = when {
                                        isSubmitted && idx == q.correctOptionIndex -> colors.successBg
                                        isSubmitted && idx == chosenIdx -> MaterialTheme.colorScheme.errorContainer
                                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = bg,
                                        border = BorderStroke(0.8.dp, colors.hairline),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 50.dp)
                                            .clickable(enabled = !isSubmitted) {
                                                onSelectAndSubmitQuestion(exam, q.id, idx)
                                            },
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.CenterStart,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                        ) {
                                            Text(text = opt, style = MaterialTheme.typography.bodyMedium)
                                        }
                                    }
                                }

                                AnimatedVisibility(visible = isSubmitted) {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (isCorrect) colors.successBg else MaterialTheme.colorScheme.errorContainer,
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(14.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            ) {
                                                Icon(
                                                    imageVector = if (isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                                                    contentDescription = null,
                                                    tint = if (isCorrect) colors.successText else MaterialTheme.colorScheme.error,
                                                    modifier = Modifier.size(18.dp),
                                                )
                                                Text(
                                                    text = if (isCorrect) "Richtig!" else "Nicht richtig",
                                                    style = MaterialTheme.typography.labelLarge,
                                                )
                                            }
                                            Text(text = q.explanation, style = MaterialTheme.typography.bodySmall)
                                            if (exam.skillArea == ExamSkillArea.HOEREN) {
                                                Text(
                                                    text = "Transkript: ${q.stimulusText}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        val allAnswered = sessionState.submittedQuestionIds.size == exam.questions.size
                        Button(
                            onClick = { onFinishQuestionExam(exam) },
                            enabled = allAnswered && sessionState.lastSavedXp == null,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .testTag("exam_finish_button"),
                        ) {
                            Text(
                                text = if (sessionState.lastSavedXp != null) {
                                    "Ergebnis gespeichert (+${sessionState.lastSavedXp} XP)"
                                } else {
                                    "Prüfung auswerten & XP speichern"
                                },
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }

                ExamSkillArea.SCHREIBEN -> {
                    if (exam.formFields.isNotEmpty()) {
                        item {
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.surface,
                                shadowElevation = 2.dp,
                                border = BorderStroke(0.8.dp, colors.hairline),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Text(
                                        text = exam.formScenarioTitle ?: "Formular",
                                        style = MaterialTheme.typography.titleLarge,
                                    )
                                    Text(
                                        text = exam.formScenarioText.orEmpty(),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    exam.formFields.forEach { field ->
                                        val value = sessionState.formInputs[field.key].orEmpty()
                                        val matches = field.acceptedValues.any {
                                            it.trim().equals(value.trim(), ignoreCase = true)
                                        }
                                        OutlinedTextField(
                                            value = value,
                                            onValueChange = { onUpdateFormField(field.key, it) },
                                            label = { Text(field.label) },
                                            placeholder = { Text(field.hint) },
                                            isError = sessionState.formChecked && !matches,
                                            shape = RoundedCornerShape(14.dp),
                                            supportingText = if (sessionState.formChecked) {
                                                {
                                                    Text(
                                                        if (matches) "Richtig ✓" else "Mögliche Lösung: ${field.acceptedValues.first()}",
                                                    )
                                                }
                                            } else null,
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                    }
                                    Button(
                                        onClick = { onCheckFormExam(exam) },
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 50.dp),
                                    ) {
                                        Text("Formular prüfen & speichern", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    } else {
                        item {
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.surface,
                                shadowElevation = 2.dp,
                                border = BorderStroke(0.8.dp, colors.hairline),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Text(
                                        text = exam.writingPromptTitle ?: "E-Mail schreiben",
                                        style = MaterialTheme.typography.titleLarge,
                                    )
                                    Text(
                                        text = exam.writingSituation.orEmpty(),
                                        style = MaterialTheme.typography.bodyMedium,
                                    )
                                    exam.writingBulletPoints.forEach { pt ->
                                        Text(
                                            text = "• $pt",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                    OutlinedTextField(
                                        value = sessionState.emailDraft,
                                        onValueChange = onUpdateEmailDraft,
                                        label = { Text("Ihre Nachricht auf Deutsch") },
                                        minLines = 5,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                    UmlautHelperRow(onCharInsert = { ch ->
                                        onUpdateEmailDraft(sessionState.emailDraft + ch)
                                    })
                                    Button(
                                        onClick = { onEvaluateEmail(exam) },
                                        enabled = sessionState.emailDraft.isNotBlank(),
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 50.dp),
                                    ) {
                                        Text("E-Mail prüfen & speichern", fontWeight = FontWeight.Bold)
                                    }

                                    sessionState.emailEvaluation?.let { eval ->
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = colors.successBg,
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(14.dp),
                                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                            ) {
                                                Text(
                                                    text = "Bewertung: ${eval.estimatedPointsOutOf10} / 10 Punkte (${eval.wordCount} Wörter)",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = colors.successText,
                                                )
                                                Text(
                                                    text = "Anrede: ${if (eval.hasGreeting) "✓" else "fehlt"} · Grund: ${if (eval.coversWhy) "✓" else "fehlt"} · Wohin: ${if (eval.coversWhere) "✓" else "fehlt"} · Treffen: ${if (eval.coversMeeting) "✓" else "fehlt"} · Gruß: ${if (eval.hasClosing) "✓" else "fehlt"}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                )
                                            }
                                        }
                                        if (!exam.writingSampleAnswer.isNullOrBlank()) {
                                            Surface(
                                                shape = RoundedCornerShape(14.dp),
                                                color = MaterialTheme.colorScheme.surfaceVariant,
                                                modifier = Modifier.fillMaxWidth(),
                                            ) {
                                                Column(modifier = Modifier.padding(14.dp)) {
                                                    Text(
                                                        text = "Musterlösung:",
                                                        style = MaterialTheme.typography.labelLarge,
                                                        color = MaterialTheme.colorScheme.primary,
                                                    )
                                                    Spacer(modifier = Modifier.height(4.dp))
                                                    Text(
                                                        text = exam.writingSampleAnswer,
                                                        style = MaterialTheme.typography.bodySmall,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                ExamSkillArea.SPRECHEN -> {
                    items(exam.speakingCards, key = { it.id }) { card ->
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surface,
                            shadowElevation = 2.dp,
                            border = BorderStroke(0.8.dp, colors.hairline),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    text = "${card.partLabel} · ${card.topic}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Text(text = card.promptDe, style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    text = card.promptEn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = "Beispiele & Fragen anhören",
                                    style = MaterialTheme.typography.labelMedium,
                                )
                                card.modelQuestionsOrSpeech.forEachIndexed { idx, line ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(start = 12.dp, top = 6.dp, bottom = 6.dp, end = 4.dp),
                                        ) {
                                            Text(
                                                text = line,
                                                style = MaterialTheme.typography.bodySmall,
                                                modifier = Modifier.weight(1f),
                                            )
                                            TtsSpeakerButton(
                                                textToSpeak = line,
                                                utteranceKey = "sp_q_${card.id}_$idx",
                                                activeUtteranceKey = activeUtteranceKey,
                                                onSpeak = onSpeakGerman,
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = "Mögliche Reaktionen",
                                    style = MaterialTheme.typography.labelMedium,
                                )
                                card.modelResponses.forEachIndexed { idx, line ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(start = 12.dp, top = 6.dp, bottom = 6.dp, end = 4.dp),
                                        ) {
                                            Text(
                                                text = line,
                                                style = MaterialTheme.typography.bodySmall,
                                                modifier = Modifier.weight(1f),
                                            )
                                            TtsSpeakerButton(
                                                textToSpeak = line,
                                                utteranceKey = "sp_r_${card.id}_$idx",
                                                activeUtteranceKey = activeUtteranceKey,
                                                onSpeak = onSpeakGerman,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Button(
                            onClick = { onMarkSpeakingPracticed(exam, exam.speakingCards.size) },
                            enabled = sessionState.lastSavedXp == null,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp),
                        ) {
                            Text(
                                text = if (sessionState.lastSavedXp != null) {
                                    "Sprechen abgeschlossen (+${sessionState.lastSavedXp} XP)"
                                } else {
                                    "Sprechtraining abschließen & XP sichern"
                                },
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }
    }
}
