package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import com.example.data.local.VocabMasteryEntity
import com.example.data.model.ArticleGender
import com.example.data.model.VocabItem
import com.example.data.repository.UserProgressSummary
import com.example.ui.components.ArticleTagChip
import com.example.ui.components.DeutschTopBar
import com.example.ui.components.TtsSpeakerButton
import com.example.ui.components.WordTypeChip
import com.example.ui.theme.LocalArticleColors
import com.example.viewmodel.VocabArticleFilter
import com.example.viewmodel.VocabStudyMode
import com.example.viewmodel.WortschatzUiState

@Composable
fun WortschatzScreen(
    allVocab: List<VocabItem>,
    filteredVocab: List<VocabItem>,
    filterState: WortschatzUiState,
    progress: UserProgressSummary,
    activeUtteranceKey: String?,
    onQueryChange: (String) -> Unit,
    onSelectChapter: (Int) -> Unit,
    onSelectArticle: (VocabArticleFilter) -> Unit,
    onToggleBookmarkedOnly: () -> Unit,
    onSelectStudyMode: (VocabStudyMode) -> Unit,
    onStartQuickQuiz: () -> Unit,
    onAnswerQuickQuiz: (Int) -> Unit,
    onNextQuickQuiz: () -> Unit,
    onFlipFlashcard: () -> Unit,
    onStepFlashcard: (Int, Int) -> Unit,
    onCycleMastery: (VocabItem) -> Unit,
    onSetMastery: (VocabItem, Int) -> Unit,
    onToggleBookmark: (VocabItem) -> Unit,
    onSpeakGerman: (String, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalArticleColors.current
    var flashcardFiltersExpanded by rememberSaveable { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxSize()) {
        DeutschTopBar(
            title = "Vocabulary",
            subtitle = "${progress.masteredVocabCount} / ${allVocab.size} mastered",
            totalXp = progress.totalXp,
            currentStreak = progress.currentStreak,
        )

        // Clean 3-way segmented mode bar: Browse | Flashcards | Quick Quiz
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
                    VocabStudyMode.entries.forEach { mode ->
                        val active = filterState.studyMode == mode
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant,
                            shadowElevation = if (active) 1.dp else 0.dp,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSelectStudyMode(mode) }
                                .testTag("vocab_mode_${mode.name.lowercase()}"),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                            ) {
                                Text(
                                    text = mode.label,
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

        if (filterState.studyMode == VocabStudyMode.FLASHCARDS) {
            val activeSummary = buildList {
                add(if (filterState.selectedChapter == 0) "All Ch. 1–12" else "Ch. ${filterState.selectedChapter}")
                if (filterState.articleFilter != VocabArticleFilter.ALL) add(filterState.articleFilter.label)
                if (filterState.bookmarkedOnly) add("Saved")
                if (filterState.query.isNotBlank()) add("\"${filterState.query.trim()}\"")
            }.joinToString(" · ")

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(0.8.dp, colors.hairline),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp)
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { flashcardFiltersExpanded = !flashcardFiltersExpanded }
                    .testTag("flashcard_filter_toggle"),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "$activeSummary (${filteredVocab.size})",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = if (flashcardFiltersExpanded) "Hide" else "Filter",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }

        val showFilters = filterState.studyMode == VocabStudyMode.BROWSE ||
            (filterState.studyMode == VocabStudyMode.FLASHCARDS && flashcardFiltersExpanded)

        AnimatedVisibility(visible = showFilters) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                OutlinedTextField(
                    value = filterState.query,
                    onValueChange = onQueryChange,
                    placeholder = { Text("Search German, English or chapter...") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                    },
                    trailingIcon = {
                        if (filterState.query.isNotEmpty()) {
                            IconButton(onClick = { onQueryChange("") }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Clear search",
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedBorderColor = colors.hairline,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("vocab_search_input"),
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilterChip(
                        selected = filterState.selectedChapter == 0,
                        onClick = { onSelectChapter(0) },
                        label = { Text("All Ch. 1–12") },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                    (1..12).forEach { chId ->
                        FilterChip(
                            selected = filterState.selectedChapter == chId,
                            onClick = { onSelectChapter(chId) },
                            label = { Text("Ch. $chId") },
                            modifier = Modifier.heightIn(min = 48.dp),
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    FilterChip(
                        selected = filterState.bookmarkedOnly,
                        onClick = onToggleBookmarkedOnly,
                        leadingIcon = {
                            Icon(
                                imageVector = if (filterState.bookmarkedOnly) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                        },
                        label = { Text("Saved") },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )

                    VocabArticleFilter.entries.forEach { artFilter ->
                        val customBg = when (artFilter) {
                            VocabArticleFilter.DER -> colors.derBg
                            VocabArticleFilter.DIE -> colors.dieBg
                            VocabArticleFilter.DAS -> colors.dasBg
                            else -> MaterialTheme.colorScheme.secondaryContainer
                        }
                        FilterChip(
                            selected = filterState.articleFilter == artFilter,
                            onClick = { onSelectArticle(artFilter) },
                            label = { Text(artFilter.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = customBg,
                            ),
                            modifier = Modifier.heightIn(min = 48.dp),
                        )
                    }
                }
            }
        }

        when (filterState.studyMode) {
            VocabStudyMode.QUICK_QUIZ -> {
                VocabQuickQuizPane(
                    filterState = filterState,
                    activeUtteranceKey = activeUtteranceKey,
                    onSpeakGerman = onSpeakGerman,
                    onAnswer = onAnswerQuickQuiz,
                    onNext = onNextQuickQuiz,
                    onRestart = onStartQuickQuiz,
                    onBackToBrowse = { onSelectStudyMode(VocabStudyMode.BROWSE) },
                )
            }

            VocabStudyMode.FLASHCARDS -> {
                if (filteredVocab.isEmpty()) {
                    VocabEmptyState()
                } else {
                    FlashcardStudyPane(
                        items = filteredVocab,
                        index = filterState.flashcardIndex.coerceIn(0, filteredVocab.lastIndex),
                        revealed = filterState.flashcardRevealed,
                        masteryMap = progress.vocabMasteryMap,
                        activeUtteranceKey = activeUtteranceKey,
                        onFlip = onFlipFlashcard,
                        onStep = { delta -> onStepFlashcard(delta, filteredVocab.size) },
                        onSetMastery = onSetMastery,
                        onSpeakGerman = onSpeakGerman,
                    )
                }
            }

            VocabStudyMode.BROWSE -> {
                if (filteredVocab.isEmpty()) {
                    VocabEmptyState()
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        item {
                            Text(
                                text = "${filteredVocab.size} glossary entries",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        items(filteredVocab, key = { it.id }) { item ->
                            VocabCard(
                                item = item,
                                mastery = progress.vocabMasteryMap[item.id],
                                activeUtteranceKey = activeUtteranceKey,
                                onCycleMastery = { onCycleMastery(item) },
                                onToggleBookmark = { onToggleBookmark(item) },
                                onSpeakGerman = onSpeakGerman,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VocabEmptyState() {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
    ) {
        Text(
            text = "No matching words found. Reset filters or try another search term.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun VocabQuickQuizPane(
    filterState: WortschatzUiState,
    activeUtteranceKey: String?,
    onSpeakGerman: (String, String) -> Unit,
    onAnswer: (Int) -> Unit,
    onNext: () -> Unit,
    onRestart: () -> Unit,
    onBackToBrowse: () -> Unit,
) {
    val colors = LocalArticleColors.current
    val questions = filterState.quizQuestions

    if (questions.isEmpty()) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Need at least 4 vocabulary words to run a Quick Quiz.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Button(onClick = onBackToBrowse, shape = RoundedCornerShape(14.dp)) {
                    Text("Back to Browse")
                }
            }
        }
        return
    }

    if (filterState.quizFinished) {
        val accuracy = (filterState.quizCorrectCount * 100) / questions.size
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
                color = colors.successBg,
                modifier = Modifier.size(76.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Quiz,
                        contentDescription = null,
                        tint = colors.successText,
                        modifier = Modifier.size(38.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Quick Quiz Complete!",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "${filterState.quizCorrectCount} of ${questions.size} correct ($accuracy%)\n+${filterState.quizCorrectCount * 10} XP earned",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = onRestart,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .testTag("vocab_quiz_retry_button"),
            ) {
                Text("Play Another Round", fontWeight = FontWeight.SemiBold)
            }
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = onBackToBrowse,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp),
            ) {
                Text("Back to Browse")
            }
        }
        return
    }

    val q = questions[filterState.quizIndex.coerceIn(0, questions.lastIndex)]
    val selected = filterState.quizSelectedOption
    val answered = selected != null
    val isCorrect = selected == q.correctIndex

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
                    text = "Question ${filterState.quizIndex + 1} of ${questions.size}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = "${filterState.quizCorrectCount} correct",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.successText,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { (filterState.quizIndex + 1).toFloat() / questions.size },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
            )
        }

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
                                utteranceKey = "vquiz_${q.id}",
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
                        color = MaterialTheme.colorScheme.onSurface,
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    q.options.forEachIndexed { idx, option ->
                        val bg = when {
                            answered && idx == q.correctIndex -> colors.successBg
                            answered && idx == selected -> MaterialTheme.colorScheme.errorContainer
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = bg,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .clickable(enabled = !answered) { onAnswer(idx) }
                                .testTag("vocab_quiz_opt_$idx"),
                        ) {
                            Box(
                                contentAlignment = Alignment.CenterStart,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            ) {
                                Text(
                                    text = option,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (answered && idx == q.correctIndex) FontWeight.SemiBold else FontWeight.Normal,
                                )
                            }
                        }
                    }
                }
            }
        }

        if (answered) {
            item {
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
                                text = if (isCorrect) "Correct! +10 XP" else "Not quite right",
                                style = MaterialTheme.typography.titleSmall,
                                color = if (isCorrect) colors.successText else MaterialTheme.colorScheme.onErrorContainer,
                            )
                        }
                        Text(
                            text = q.explanation,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isCorrect) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onErrorContainer,
                        )
                        Button(
                            onClick = onNext,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("vocab_quiz_next_button"),
                        ) {
                            Text(
                                text = if (filterState.quizIndex >= questions.lastIndex) "See Score" else "Next Word",
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FlashcardStudyPane(
    items: List<VocabItem>,
    index: Int,
    revealed: Boolean,
    masteryMap: Map<String, VocabMasteryEntity>,
    activeUtteranceKey: String?,
    onFlip: () -> Unit,
    onStep: (Int) -> Unit,
    onSetMastery: (VocabItem, Int) -> Unit,
    onSpeakGerman: (String, String) -> Unit,
) {
    val item = items[index]
    val colors = LocalArticleColors.current
    val level = masteryMap[item.id]?.masteryLevel ?: 0
    val cardScroll = rememberScrollState()

    LaunchedEffect(item.id) {
        cardScroll.scrollTo(0)
    }

    LaunchedEffect(revealed, item.id) {
        if (revealed) {
            delay(260)
            if (cardScroll.maxValue > 0) {
                cardScroll.animateScrollTo(cardScroll.maxValue)
            }
        }
    }

    val stripeColor = when (item.article) {
        ArticleGender.DER -> colors.derText
        ArticleGender.DIE, ArticleGender.PLURAL -> colors.dieText
        ArticleGender.DAS -> colors.dasText
        ArticleGender.NONE -> MaterialTheme.colorScheme.primary
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Card ${index + 1} / ${items.size}",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = "Ch. ${item.chapterId} · ${item.sectionRef}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(bottom = 8.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp)
                    .offset(y = 8.dp),
            ) {}

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, stripeColor.copy(alpha = 0.3f)),
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(onClick = onFlip)
                    .testTag("flashcard_surface"),
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .background(stripeColor),
                    )
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                    ) {
                        val minCardHeight = maxHeight
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(cardScroll)
                                .heightIn(min = minCardHeight)
                                .padding(horizontal = 20.dp, vertical = 18.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                ArticleTagChip(article = item.article)
                                WordTypeChip(wordType = item.wordType)
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = item.displayWithArticle,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                            )
                            if (item.readablePlural.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Plural: ${item.readablePlural}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                )
                            }
                            if (item.verbForms.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = item.verbForms,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    textAlign = TextAlign.Center,
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            TtsSpeakerButton(
                                textToSpeak = item.displayWithArticle,
                                utteranceKey = "fc_${item.id}",
                                activeUtteranceKey = activeUtteranceKey,
                                onSpeak = onSpeakGerman,
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            AnimatedContent(targetState = revealed, label = "card_flip") { isShown ->
                                if (isShown) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        HorizontalDivider(
                                            thickness = 0.8.dp,
                                            color = colors.hairline,
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                                            border = BorderStroke(0.8.dp, colors.hairline),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("flashcard_meaning_box"),
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                            ) {
                                                Text(
                                                    text = "MEANING",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                                Text(
                                                    text = item.english,
                                                    style = MaterialTheme.typography.titleLarge,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    textAlign = TextAlign.Center,
                                                )
                                                if (item.exampleGerman.isNotBlank()) {
                                                    Spacer(modifier = Modifier.height(2.dp))
                                                    HorizontalDivider(
                                                        thickness = 0.6.dp,
                                                        color = colors.hairline,
                                                    )
                                                    Spacer(modifier = Modifier.height(2.dp))
                                                    Text(
                                                        text = "\"${item.exampleGerman}\"",
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        fontWeight = FontWeight.Medium,
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                        textAlign = TextAlign.Center,
                                                    )
                                                    if (item.exampleEnglish.isNotBlank()) {
                                                        Text(
                                                            text = item.exampleEnglish,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                            textAlign = TextAlign.Center,
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                        Text(
                                            text = "Tap card to hide",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                } else {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.padding(vertical = 8.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Flip,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Text(
                                            text = "Tap to reveal meaning",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            OutlinedButton(
                onClick = { onSetMastery(item, 1) },
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp),
            ) {
                Text(
                    text = if (level == 1) "Learning ✓" else "Practice",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Button(
                onClick = {
                    onSetMastery(item, 2)
                    if (index < items.lastIndex) onStep(1)
                },
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (level >= 2) colors.successText else MaterialTheme.colorScheme.primary,
                ),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("flashcard_mastered_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Mastered",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            OutlinedButton(
                onClick = { onStep(-1) },
                enabled = index > 0,
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp),
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Previous", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            OutlinedButton(
                onClick = { onStep(1) },
                enabled = index < items.lastIndex,
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp),
            ) {
                Text("Next", maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(modifier = Modifier.width(6.dp))
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun VocabCard(
    item: VocabItem,
    mastery: VocabMasteryEntity?,
    activeUtteranceKey: String?,
    onCycleMastery: () -> Unit,
    onToggleBookmark: () -> Unit,
    onSpeakGerman: (String, String) -> Unit,
) {
    val colors = LocalArticleColors.current
    val level = mastery?.masteryLevel ?: 0
    val isBookmarked = mastery?.isBookmarked == true

    val accentColor = when (item.article) {
        ArticleGender.DER -> colors.derText
        ArticleGender.DIE, ArticleGender.PLURAL -> colors.dieText
        ArticleGender.DAS -> colors.dasText
        ArticleGender.NONE -> MaterialTheme.colorScheme.primary
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.8.dp, colors.hairline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("vocab_card_${item.id}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(accentColor),
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(14.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    ArticleTagChip(article = item.article)
                    WordTypeChip(wordType = item.wordType)
                    Text(
                        text = "Ch. ${item.chapterId}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.weight(1f))

                    IconButton(onClick = onToggleBookmark) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = "Save word",
                            tint = if (isBookmarked) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }

                    TtsSpeakerButton(
                        textToSpeak = item.displayWithArticle,
                        utteranceKey = "voc_${item.id}",
                        activeUtteranceKey = activeUtteranceKey,
                        onSpeak = onSpeakGerman,
                    )
                }

                Text(
                    text = item.displayWithArticle,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                if (item.readablePlural.isNotBlank()) {
                    Text(
                        text = "Plural: ${item.readablePlural}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (item.verbForms.isNotBlank()) {
                    Text(
                        text = item.verbForms,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = item.english,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                )

                if (item.exampleGerman.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(start = 10.dp, top = 6.dp, bottom = 6.dp, end = 4.dp),
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.exampleGerman,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium,
                                )
                                if (item.exampleEnglish.isNotBlank()) {
                                    Text(
                                        text = item.exampleEnglish,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            TtsSpeakerButton(
                                textToSpeak = item.exampleGerman,
                                utteranceKey = "vocex_${item.id}",
                                activeUtteranceKey = activeUtteranceKey,
                                onSpeak = onSpeakGerman,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = when (level) {
                        2 -> colors.successBg
                        1 -> colors.warningBg
                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clickable(onClick = onCycleMastery)
                        .testTag("vocab_mastery_btn_${item.id}"),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    ) {
                        Text(
                            text = when (level) {
                                2 -> "Mastered ✓"
                                1 -> "Learning · Tap for Mastered (+10 XP)"
                                else -> "New · Tap to mark as Learning"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = when (level) {
                                2 -> colors.successText
                                1 -> colors.warningText
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                    }
                }
            }
        }
    }
}
