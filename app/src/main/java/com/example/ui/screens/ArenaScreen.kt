package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ArticleGender
import com.example.data.repository.UserProgressSummary
import com.example.ui.components.DeutschTopBar
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.TtsSpeakerButton
import com.example.ui.components.WordTypeChip
import com.example.ui.theme.AccentAmberDark
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.DeepNavyDark
import com.example.ui.theme.DeepNavyLight
import com.example.ui.theme.LocalArticleColors
import com.example.viewmodel.ArenaMode
import com.example.viewmodel.ArenaSessionState

@Composable
fun ArenaScreen(
    arenaState: ArenaSessionState,
    progress: UserProgressSummary,
    activeUtteranceKey: String?,
    onStartMode: (ArenaMode) -> Unit,
    onExitMode: () -> Unit,
    onSubmitArticle: (ArticleGender) -> Unit,
    onToggleSentenceToken: (Int) -> Unit,
    onClearSentenceTokens: () -> Unit,
    onSubmitSentence: () -> Unit,
    onSubmitOption: (Int) -> Unit,
    onAdvanceQuestion: () -> Unit,
    onSpeakGerman: (String, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeMode = arenaState.activeMode
    if (activeMode == null) {
        ArenaLobbyContent(
            progress = progress,
            onStartMode = onStartMode,
            modifier = modifier,
        )
    } else {
        BackHandler(onBack = onExitMode)
        ArenaActiveSessionContent(
            mode = activeMode,
            arenaState = arenaState,
            progress = progress,
            activeUtteranceKey = activeUtteranceKey,
            onExitMode = onExitMode,
            onRestartMode = { onStartMode(activeMode) },
            onSubmitArticle = onSubmitArticle,
            onToggleSentenceToken = onToggleSentenceToken,
            onClearSentenceTokens = onClearSentenceTokens,
            onSubmitSentence = onSubmitSentence,
            onSubmitOption = onSubmitOption,
            onAdvanceQuestion = onAdvanceQuestion,
            onSpeakGerman = onSpeakGerman,
            modifier = modifier,
        )
    }
}

@Composable
private fun ArenaLobbyContent(
    progress: UserProgressSummary,
    onStartMode: (ArenaMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalArticleColors.current

    Column(modifier = modifier.fillMaxSize()) {
        DeutschTopBar(
            title = "Practice Arena",
            subtitle = "6 Interactive Modes · Combos & XP",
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
                    shape = RoundedCornerShape(22.dp),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(DeepNavyDark, DeepNavy, DeepNavyLight),
                                ),
                            )
                            .padding(20.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(15.dp),
                                color = Color.White.copy(alpha = 0.14f),
                                modifier = Modifier.size(52.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.EmojiEvents,
                                        contentDescription = null,
                                        tint = ChampagneGold,
                                        modifier = Modifier.size(28.dp),
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "BEST COMBO · ${progress.bestArenaCombo}x",
                                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                                    color = ChampagneGold,
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Earn up to 3x XP",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                )
                                Text(
                                    text = "3 in a row = 2x · 6 in a row = 3x XP",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.8f),
                                )
                            }
                        }
                    }
                }
            }

            item {
                SectionHeaderRow(
                    eyebrow = "Challenges",
                    title = "Choose a Practice Mode",
                )
            }

            items(ArenaMode.entries) { mode ->
                val (icon, bg, fg) = when (mode) {
                    ArenaMode.ARTICLE_BLITZ -> Triple(Icons.Rounded.Bolt, colors.derBg, colors.derText)
                    ArenaMode.LISTENING_LAB -> Triple(Icons.Rounded.Headphones, colors.dieBg, colors.dieText)
                    ArenaMode.VERB_TRAINER -> Triple(Icons.AutoMirrored.Rounded.MenuBook, colors.dasBg, colors.dasText)
                    ArenaMode.TRANSLATION_SPRINT -> Triple(Icons.Rounded.Translate, colors.otherBg, colors.otherText)
                    ArenaMode.SENTENCE_BUILDER -> Triple(Icons.Rounded.Extension, colors.dasBg, colors.dasText)
                    ArenaMode.BOSS_QUIZ -> Triple(Icons.Rounded.Quiz, colors.warningBg, colors.warningText)
                }
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.8.dp, colors.hairline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onStartMode(mode) }
                        .testTag("arena_mode_${mode.name}"),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(13.dp),
                            color = bg,
                            modifier = Modifier.size(48.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = fg,
                                    modifier = Modifier.size(23.dp),
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = mode.badge.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = fg,
                            )
                            Text(
                                text = mode.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = mode.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Start",
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }

            if (progress.arenaScores.isNotEmpty()) {
                item {
                    SectionHeaderRow(
                        eyebrow = "History",
                        title = "Recent Runs",
                    )
                }
                items(progress.arenaScores.take(5), key = { it.id }) { run ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(0.8.dp, colors.hairline),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    text = run.mode,
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                Text(
                                    text = "${run.accuracyPercent}% accuracy · Max Combo ${run.maxCombo}x",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Text(
                                text = "+${run.xpEarned} XP",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ArenaActiveSessionContent(
    mode: ArenaMode,
    arenaState: ArenaSessionState,
    progress: UserProgressSummary,
    activeUtteranceKey: String?,
    onExitMode: () -> Unit,
    onRestartMode: () -> Unit,
    onSubmitArticle: (ArticleGender) -> Unit,
    onToggleSentenceToken: (Int) -> Unit,
    onClearSentenceTokens: () -> Unit,
    onSubmitSentence: () -> Unit,
    onSubmitOption: (Int) -> Unit,
    onAdvanceQuestion: () -> Unit,
    onSpeakGerman: (String, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalArticleColors.current

    Column(modifier = modifier.fillMaxSize()) {
        DeutschTopBar(
            title = mode.title,
            subtitle = "+${arenaState.sessionXpEarned} XP this round",
            totalXp = progress.totalXp,
            currentStreak = progress.currentStreak,
            onBackClick = onExitMode,
        )

        if (arenaState.isFinished) {
            val accuracy = if (arenaState.totalQuestions > 0) {
                (arenaState.scoreCount * 100) / arenaState.totalQuestions
            } else 0
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = colors.warningBg,
                    modifier = Modifier.size(80.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = AccentAmberDark,
                            modifier = Modifier.size(42.dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Round Complete!",
                    style = MaterialTheme.typography.headlineMedium,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "${arenaState.scoreCount} of ${arenaState.totalQuestions} correct ($accuracy%)\nMax Combo: ${arenaState.maxCombo}x · +${arenaState.sessionXpEarned} XP",
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(28.dp))
                Button(
                    onClick = onRestartMode,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("arena_replay_button"),
                ) {
                    Text("Play Again", fontWeight = FontWeight.SemiBold)
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onExitMode,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("arena_exit_button"),
                ) {
                    Text("Back to Arena")
                }
            }
            return
        }

        val total = arenaState.totalQuestions.coerceAtLeast(1)
        val fraction = (arenaState.currentIndex + 1).toFloat() / total

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Question ${arenaState.currentIndex + 1} of $total",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = null,
                                tint = AccentAmberDark,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "Combo ${arenaState.currentCombo}x",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { fraction },
                    gapSize = 0.dp,
                    drawStopIndicator = {},
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                )
            }

            when (mode) {
                ArenaMode.ARTICLE_BLITZ -> {
                    val q = arenaState.articleQuestions.getOrNull(arenaState.currentIndex)
                    if (q != null) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(0.8.dp, colors.hairline),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        WordTypeChip(wordType = q.wordType)
                                        Text(
                                            text = "CHAPTER ${q.chapterId}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Text(
                                            text = if (arenaState.answerSubmitted) {
                                                "${q.correctArticle.label} ${q.noun}"
                                            } else {
                                                "___ ${q.noun}"
                                            },
                                            style = MaterialTheme.typography.displaySmall,
                                            textAlign = TextAlign.Center,
                                        )
                                        // Strict No-Spoiler Audio: never speak the article before submit
                                        TtsSpeakerButton(
                                            textToSpeak = if (arenaState.answerSubmitted) {
                                                "${q.correctArticle.label} ${q.noun}"
                                            } else {
                                                q.noun
                                            },
                                            utteranceKey = "ab_${q.id}",
                                            activeUtteranceKey = activeUtteranceKey,
                                            onSpeak = onSpeakGerman,
                                            testTag = "arena_article_audio",
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = q.english,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    if (arenaState.answerSubmitted && q.pluralForm.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Plural: ${q.pluralForm}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                listOf(
                                    Triple(ArticleGender.DER, colors.derBg, colors.derText),
                                    Triple(ArticleGender.DIE, colors.dieBg, colors.dieText),
                                    Triple(ArticleGender.DAS, colors.dasBg, colors.dasText),
                                ).forEach { (art, bg, fg) ->
                                    Button(
                                        onClick = { onSubmitArticle(art) },
                                        enabled = !arenaState.answerSubmitted,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = bg,
                                            contentColor = fg,
                                            disabledContainerColor = bg.copy(alpha = 0.6f),
                                            disabledContentColor = fg,
                                        ),
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 56.dp)
                                            .testTag("arena_btn_${art.label}"),
                                    ) {
                                        Text(
                                            text = art.label,
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                }
                            }
                        }

                        if (arenaState.answerSubmitted) {
                            item {
                                ArenaFeedbackCard(
                                    isCorrect = arenaState.lastAnswerCorrect == true,
                                    explanation = "Correct: ${q.correctArticle.label} ${q.noun}" +
                                        (if (q.pluralForm.isNotBlank()) " · Plural: ${q.pluralForm}" else "") +
                                        if (q.exampleGerman.isNotBlank()) "\nExample: ${q.exampleGerman}" else "",
                                    onNext = onAdvanceQuestion,
                                    isLast = arenaState.currentIndex >= total - 1,
                                )
                            }
                        }
                    }
                }

                ArenaMode.LISTENING_LAB -> {
                    val q = arenaState.listeningQuestions.getOrNull(arenaState.currentIndex)
                    if (q != null) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(0.8.dp, colors.hairline),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Text(
                                        text = q.categoryLabel.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    Text(
                                        text = q.questionPrompt,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                        border = BorderStroke(0.8.dp, colors.hairline),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = colors.dieBg,
                                                modifier = Modifier.size(44.dp),
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Headphones,
                                                        contentDescription = null,
                                                        tint = colors.dieText,
                                                        modifier = Modifier.size(22.dp),
                                                    )
                                                }
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = if (activeUtteranceKey == "ll_${q.id}") "Playing German audio..." else "Audio-only listening clip",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                )
                                                Text(
                                                    text = "Transcript stays hidden until you answer.",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                            }
                                        }
                                    }
                                    Button(
                                        onClick = { onSpeakGerman(q.audioScriptGerman, "ll_${q.id}") },
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 52.dp)
                                            .testTag("arena_listening_play_button"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                            contentDescription = null,
                                            modifier = Modifier.size(20.dp),
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (activeUtteranceKey == "ll_${q.id}") "Playing audio..." else "Listen to German Audio",
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }
                                    ArenaOptionList(
                                        options = q.options,
                                        correctIndex = q.correctIndex,
                                        selectedIndex = arenaState.selectedOptionIndex,
                                        submitted = arenaState.answerSubmitted,
                                        onSelect = onSubmitOption,
                                    )
                                }
                            }
                        }

                        if (arenaState.answerSubmitted) {
                            item {
                                ArenaFeedbackCard(
                                    isCorrect = arenaState.lastAnswerCorrect == true,
                                    explanation = "${q.explanation}\n\nTranscript: ${q.transcriptGerman}",
                                    onNext = onAdvanceQuestion,
                                    isLast = arenaState.currentIndex >= total - 1,
                                )
                            }
                        }
                    }
                }

                ArenaMode.VERB_TRAINER -> {
                    val q = arenaState.verbQuestions.getOrNull(arenaState.currentIndex)
                    if (q != null) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(0.8.dp, colors.hairline),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(7.dp),
                                            color = colors.dasBg,
                                        ) {
                                            Text(
                                                text = "Verb · Chapter ${q.chapterId}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.dasText,
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                            )
                                        }
                                        TtsSpeakerButton(
                                            textToSpeak = q.infinitive,
                                            utteranceKey = "vt_${q.id}",
                                            activeUtteranceKey = activeUtteranceKey,
                                            onSpeak = onSpeakGerman,
                                        )
                                    }
                                    Text(
                                        text = q.promptText,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = "Meaning: ${q.english}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    ArenaOptionList(
                                        options = q.options,
                                        correctIndex = q.correctIndex,
                                        selectedIndex = arenaState.selectedOptionIndex,
                                        submitted = arenaState.answerSubmitted,
                                        onSelect = onSubmitOption,
                                    )
                                }
                            }
                        }

                        if (arenaState.answerSubmitted) {
                            item {
                                ArenaFeedbackCard(
                                    isCorrect = arenaState.lastAnswerCorrect == true,
                                    explanation = q.explanation,
                                    onNext = onAdvanceQuestion,
                                    isLast = arenaState.currentIndex >= total - 1,
                                )
                            }
                        }
                    }
                }

                ArenaMode.TRANSLATION_SPRINT -> {
                    val q = arenaState.translationQuestions.getOrNull(arenaState.currentIndex)
                    if (q != null) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(0.8.dp, colors.hairline),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        WordTypeChip(wordType = q.wordType)
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                                        ) {
                                            Text(
                                                text = if (q.isGermanToEnglish) "DE → EN" else "EN → DE",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                            )
                                        }
                                        Spacer(modifier = Modifier.weight(1f))
                                        if (!q.audioText.isNullOrBlank()) {
                                            TtsSpeakerButton(
                                                textToSpeak = q.audioText,
                                                utteranceKey = "ts_${q.id}",
                                                activeUtteranceKey = activeUtteranceKey,
                                                onSpeak = onSpeakGerman,
                                            )
                                        }
                                    }
                                    Text(
                                        text = q.promptSubLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = q.promptText,
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    ArenaOptionList(
                                        options = q.options,
                                        correctIndex = q.correctIndex,
                                        selectedIndex = arenaState.selectedOptionIndex,
                                        submitted = arenaState.answerSubmitted,
                                        onSelect = onSubmitOption,
                                    )
                                }
                            }
                        }

                        if (arenaState.answerSubmitted) {
                            item {
                                ArenaFeedbackCard(
                                    isCorrect = arenaState.lastAnswerCorrect == true,
                                    explanation = q.explanation,
                                    onNext = onAdvanceQuestion,
                                    isLast = arenaState.currentIndex >= total - 1,
                                )
                            }
                        }
                    }
                }

                ArenaMode.SENTENCE_BUILDER -> {
                    val q = arenaState.sentenceQuestions.getOrNull(arenaState.currentIndex)
                    if (q != null) {
                        val built = arenaState.selectedTokens
                            .mapNotNull { q.shuffledTokens.getOrNull(it) }
                            .joinToString(" ")
                            .replace(Regex("\\s+([.,?!])"), "$1")

                        item {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(0.8.dp, colors.hairline),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Text(
                                        text = q.grammarFocus,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    Text(
                                        text = q.englishHint,
                                        style = MaterialTheme.typography.titleMedium,
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 58.dp),
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.CenterStart,
                                            modifier = Modifier.padding(14.dp),
                                        ) {
                                            Text(
                                                text = built.ifBlank { "Tap the word tiles below..." },
                                                style = MaterialTheme.typography.bodyLarge,
                                                fontWeight = if (built.isNotBlank()) FontWeight.SemiBold else FontWeight.Normal,
                                            )
                                        }
                                    }
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        q.shuffledTokens.forEachIndexed { idx, token ->
                                            val used = idx in arenaState.selectedTokens
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = if (used) {
                                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                                } else {
                                                    MaterialTheme.colorScheme.surface
                                                },
                                                border = BorderStroke(0.9.dp, if (used) MaterialTheme.colorScheme.primary else colors.hairline),
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .clickable(enabled = !arenaState.answerSubmitted) {
                                                        onToggleSentenceToken(idx)
                                                    },
                                            ) {
                                                Text(
                                                    text = token,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.Medium,
                                                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
                                                )
                                            }
                                        }
                                    }

                                    if (!arenaState.answerSubmitted) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            OutlinedButton(
                                                onClick = onClearSentenceTokens,
                                                enabled = arenaState.selectedTokens.isNotEmpty(),
                                                shape = RoundedCornerShape(14.dp),
                                                modifier = Modifier.heightIn(min = 48.dp),
                                            ) {
                                                Text("Clear")
                                            }
                                            Button(
                                                onClick = onSubmitSentence,
                                                enabled = arenaState.selectedTokens.size == q.shuffledTokens.size,
                                                shape = RoundedCornerShape(14.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 48.dp),
                                            ) {
                                                Text("Check", fontWeight = FontWeight.SemiBold)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (arenaState.answerSubmitted) {
                            item {
                                ArenaFeedbackCard(
                                    isCorrect = arenaState.lastAnswerCorrect == true,
                                    explanation = "Solution: ${q.correctSentence}\n${q.explanation}",
                                    audioToUnlock = q.correctSentence,
                                    onSpeak = { onSpeakGerman(q.correctSentence, "sb_ans_${q.id}") },
                                    onNext = onAdvanceQuestion,
                                    isLast = arenaState.currentIndex >= total - 1,
                                )
                            }
                        }
                    }
                }

                ArenaMode.BOSS_QUIZ -> {
                    val q = arenaState.bossQuestions.getOrNull(arenaState.currentIndex)
                    if (q != null) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(0.8.dp, colors.hairline),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Text(
                                            text = q.categoryLabel,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.weight(1f),
                                        )
                                        if (!q.audioPromptGerman.isNullOrBlank()) {
                                            TtsSpeakerButton(
                                                textToSpeak = q.audioPromptGerman,
                                                utteranceKey = "bq_${q.id}",
                                                activeUtteranceKey = activeUtteranceKey,
                                                onSpeak = onSpeakGerman,
                                            )
                                        }
                                    }
                                    Text(
                                        text = q.promptGerman,
                                        style = MaterialTheme.typography.titleMedium,
                                    )
                                    ArenaOptionList(
                                        options = q.options,
                                        correctIndex = q.correctIndex,
                                        selectedIndex = arenaState.selectedOptionIndex,
                                        submitted = arenaState.answerSubmitted,
                                        onSelect = onSubmitOption,
                                    )
                                }
                            }
                        }

                        if (arenaState.answerSubmitted) {
                            item {
                                ArenaFeedbackCard(
                                    isCorrect = arenaState.lastAnswerCorrect == true,
                                    explanation = q.explanation,
                                    onNext = onAdvanceQuestion,
                                    isLast = arenaState.currentIndex >= total - 1,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ArenaOptionList(
    options: List<String>,
    correctIndex: Int,
    selectedIndex: Int?,
    submitted: Boolean,
    onSelect: (Int) -> Unit,
) {
    val colors = LocalArticleColors.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEachIndexed { idx, opt ->
            val bg = when {
                submitted && idx == correctIndex -> colors.successBg
                submitted && idx == selectedIndex -> MaterialTheme.colorScheme.errorContainer
                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
            }
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = bg,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .clickable(enabled = !submitted) { onSelect(idx) },
            ) {
                Box(
                    contentAlignment = Alignment.CenterStart,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                ) {
                    Text(
                        text = opt,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (submitted && idx == correctIndex) FontWeight.SemiBold else FontWeight.Normal,
                    )
                }
            }
        }
    }
}

@Composable
private fun ArenaFeedbackCard(
    isCorrect: Boolean,
    explanation: String,
    audioToUnlock: String? = null,
    onSpeak: (() -> Unit)? = null,
    onNext: () -> Unit,
    isLast: Boolean,
) {
    val colors = LocalArticleColors.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (isCorrect) colors.successBg else MaterialTheme.colorScheme.errorContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = if (isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                    contentDescription = null,
                    tint = if (isCorrect) colors.successText else MaterialTheme.colorScheme.error,
                )
                Text(
                    text = if (isCorrect) "Correct! Well done" else "Not quite right",
                    style = MaterialTheme.typography.titleSmall,
                    color = if (isCorrect) colors.successText else MaterialTheme.colorScheme.onErrorContainer,
                )
            }
            Text(
                text = explanation,
                style = MaterialTheme.typography.bodySmall,
                color = if (isCorrect) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onErrorContainer,
            )
            if (audioToUnlock != null && onSpeak != null) {
                OutlinedButton(
                    onClick = onSpeak,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Listen to sentence")
                }
            }
            Button(
                onClick = onNext,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("arena_next_button"),
            ) {
                Text(if (isLast) "View Results" else "Next Question", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
