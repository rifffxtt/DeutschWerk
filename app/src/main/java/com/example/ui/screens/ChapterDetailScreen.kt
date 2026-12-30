package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.BookPageRef
import com.example.data.model.ChapterContent
import com.example.data.model.GrammarTable
import com.example.data.model.LearnSection
import com.example.data.model.PracticeExercise
import com.example.data.repository.UserProgressSummary
import com.example.ui.components.BookPageLightboxDialog
import com.example.ui.components.DeutschTopBar
import com.example.ui.components.EmbeddedBookPageCard
import com.example.ui.components.PracticeExerciseCard
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.TtsSpeakerButton
import com.example.ui.theme.LocalArticleColors

private enum class PracticeFilter(val label: String) {
    ALL("All"),
    TODO("To Do"),
    SOLVED("Solved"),
}

@Composable
fun ChapterDetailScreen(
    chapter: ChapterContent,
    progress: UserProgressSummary,
    activeUtteranceKey: String?,
    onBack: () -> Unit,
    onSpeakGerman: (String, String) -> Unit,
    onMarkLearnCompleted: (Int, String) -> Unit,
    onSubmitPractice: (PracticeExercise, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val colors = LocalArticleColors.current
    var selectedTab by rememberSaveable(chapter.id) { mutableIntStateOf(0) }
    var zoomedPage by remember { mutableStateOf<BookPageRef?>(null) }

    zoomedPage?.let { page ->
        BookPageLightboxDialog(
            pageRef = page,
            onDismiss = { zoomedPage = null },
        )
    }

    Column(modifier = modifier.fillMaxSize()) {
        DeutschTopBar(
            title = "${chapter.id}. ${chapter.title}",
            subtitle = "${chapter.kbPages} · ${chapter.ubPages}",
            totalXp = progress.totalXp,
            currentStreak = progress.currentStreak,
            onBackClick = onBack,
        )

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
                    listOf(
                        Triple(0, "Learn (KB)", "chapter_tab_learn"),
                        Triple(1, "Practice (ÜB)", "chapter_tab_practice"),
                        Triple(2, "Can-Do & Book", "chapter_tab_pages"),
                    ).forEach { (idx, label, tag) ->
                        val active = selectedTab == idx
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant,
                            shadowElevation = if (active) 1.dp else 0.dp,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { selectedTab = idx }
                                .testTag(tag),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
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

        AnimatedContent(
            targetState = selectedTab,
            label = "chapter_mode_switch",
            modifier = Modifier.weight(1f),
        ) { tabIndex ->
            when (tabIndex) {
                0 -> LearnTabContent(
                    chapter = chapter,
                    progress = progress,
                    activeUtteranceKey = activeUtteranceKey,
                    onSpeakGerman = onSpeakGerman,
                    onMarkLearnCompleted = onMarkLearnCompleted,
                    onJumpToPractice = { selectedTab = 1 },
                )
                1 -> PracticeTabContent(
                    chapter = chapter,
                    progress = progress,
                    activeUtteranceKey = activeUtteranceKey,
                    onSpeakGerman = onSpeakGerman,
                    onSubmitPractice = onSubmitPractice,
                    onOpenBookPage = { zoomedPage = it },
                )
                else -> CheckAndPagesTabContent(
                    chapter = chapter,
                    activeUtteranceKey = activeUtteranceKey,
                    onSpeakGerman = onSpeakGerman,
                    onOpenBookPage = { zoomedPage = it },
                )
            }
        }
    }
}

@Composable
private fun LearnTabContent(
    chapter: ChapterContent,
    progress: UserProgressSummary,
    activeUtteranceKey: String?,
    onSpeakGerman: (String, String) -> Unit,
    onMarkLearnCompleted: (Int, String) -> Unit,
    onJumpToPractice: () -> Unit,
) {
    val learnDone = chapter.learnSections.count { it.id in progress.completedLearnSectionKeys }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SectionHeaderRow(
                        eyebrow = "Textbook · ${chapter.kbPages}",
                        title = "Learning Goals",
                        trailingText = "$learnDone/${chapter.learnSections.size} done",
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    chapter.lernziele.forEach { goal ->
                        Text(
                            text = "• $goal",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(vertical = 2.dp),
                        )
                    }
                }
            }
        }

        items(chapter.learnSections, key = { it.id }) { section ->
            LearnSectionCard(
                section = section,
                isCompleted = section.id in progress.completedLearnSectionKeys,
                activeUtteranceKey = activeUtteranceKey,
                onSpeakGerman = onSpeakGerman,
                onMarkCompleted = { onMarkLearnCompleted(chapter.id, section.id) },
            )
        }

        item {
            Button(
                onClick = onJumpToPractice,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .testTag("go_to_ub_practice_button"),
            ) {
                Text(
                    text = "Continue to Practice (Workbook ${chapter.ubPages})",
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
private fun LearnSectionCard(
    section: LearnSection,
    isCompleted: Boolean,
    activeUtteranceKey: String?,
    onSpeakGerman: (String, String) -> Unit,
    onMarkCompleted: () -> Unit,
) {
    val colors = LocalArticleColors.current
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            0.9.dp,
            if (isCompleted) colors.successText.copy(alpha = 0.35f) else colors.hairline,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("learn_section_${section.id}"),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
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
                        text = "${section.sectionCode} · ${section.type.badgeLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                if (isCompleted) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Learned",
                        tint = colors.successText,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Text(
                text = section.title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Text(
                text = section.summary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (section.dialogues.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    section.dialogues.forEachIndexed { idx, line ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.padding(start = 10.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.size(34.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = line.speaker.take(2).uppercase(),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = line.speaker,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    Text(
                                        text = line.german,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = line.english,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                TtsSpeakerButton(
                                    textToSpeak = line.german,
                                    utteranceKey = "dlg_${section.id}_$idx",
                                    activeUtteranceKey = activeUtteranceKey,
                                    onSpeak = onSpeakGerman,
                                    contentDescription = "Listen to dialogue line",
                                )
                            }
                        }
                    }
                }
            }

            section.grammarTables.forEach { table ->
                GrammarTableBlock(table = table)
            }

            if (section.phrases.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    section.phrases.forEachIndexed { idx, phrase ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    if (phrase.context.isNotBlank()) {
                                        Text(
                                            text = phrase.context,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                    Text(
                                        text = phrase.german,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Text(
                                        text = phrase.english,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                TtsSpeakerButton(
                                    textToSpeak = phrase.german,
                                    utteranceKey = "phr_${section.id}_$idx",
                                    activeUtteranceKey = activeUtteranceKey,
                                    onSpeak = onSpeakGerman,
                                )
                            }
                        }
                    }
                }
            }

            if (!section.culturalNote.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.warningBg.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Public,
                            contentDescription = null,
                            tint = colors.warningText,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = section.culturalNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            if (!section.strategyTip.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lightbulb,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = section.strategyTip,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            Button(
                onClick = onMarkCompleted,
                enabled = !isCompleted,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isCompleted) colors.successBg else MaterialTheme.colorScheme.primary,
                    disabledContainerColor = colors.successBg,
                    disabledContentColor = colors.successText,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("complete_learn_${section.id}"),
            ) {
                Text(
                    text = if (isCompleted) "Learned ✓ (+20 XP earned)" else "Mark as Learned (+20 XP)",
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
fun GrammarTableBlock(
    table: GrammarTable,
    modifier: Modifier = Modifier,
) {
    val colors = LocalArticleColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(0.8.dp, colors.hairline),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = table.title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(8.dp))

            val needsHScroll = table.headers.size >= 4
            val rowMod = if (needsHScroll) {
                Modifier.horizontalScroll(rememberScrollState())
            } else {
                Modifier.fillMaxWidth()
            }

            Column(modifier = rowMod) {
                Row(
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                ) {
                    table.headers.forEach { header ->
                        Text(
                            text = header,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = if (needsHScroll) Modifier.width(116.dp) else Modifier.weight(1f),
                        )
                    }
                }
                table.rows.forEachIndexed { rIdx, row ->
                    if (rIdx > 0) {
                        HorizontalDivider(color = colors.hairline)
                    }
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    ) {
                        row.forEach { cell ->
                            Text(
                                text = cell,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = if (needsHScroll) Modifier.width(116.dp) else Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            if (table.ruleNote.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = table.ruleNote,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun PracticeTabContent(
    chapter: ChapterContent,
    progress: UserProgressSummary,
    activeUtteranceKey: String?,
    onSpeakGerman: (String, String) -> Unit,
    onSubmitPractice: (PracticeExercise, Boolean) -> Unit,
    onOpenBookPage: (BookPageRef) -> Unit,
) {
    var filter by rememberSaveable(chapter.id) { mutableStateOf(PracticeFilter.ALL) }

    val solvedCount = chapter.practiceExercises.count {
        progress.exerciseProgressMap[it.id]?.isCorrect == true
    }

    val filteredExercises = chapter.practiceExercises.filter { ex ->
        val solved = progress.exerciseProgressMap[ex.id]?.isCorrect == true
        when (filter) {
            PracticeFilter.ALL -> true
            PracticeFilter.TODO -> !solved
            PracticeFilter.SOLVED -> solved
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item {
            SectionHeaderRow(
                eyebrow = "Workbook · ${chapter.ubPages}",
                title = "Interactive Exercises",
                trailingText = "$solvedCount / ${chapter.practiceExercises.size} solved",
            )
        }

        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
            ) {
                PracticeFilter.entries.forEach { option ->
                    val count = when (option) {
                        PracticeFilter.ALL -> chapter.practiceExercises.size
                        PracticeFilter.TODO -> chapter.practiceExercises.size - solvedCount
                        PracticeFilter.SOLVED -> solvedCount
                    }
                    FilterChip(
                        selected = filter == option,
                        onClick = { filter = option },
                        label = { Text("${option.label} ($count)") },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("practice_filter_${option.name.lowercase()}"),
                    )
                }
            }
        }

        if (filteredExercises.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = if (filter == PracticeFilter.TODO) {
                            "All exercises in this chapter are solved! Great job."
                        } else {
                            "No exercises match this filter yet."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(18.dp),
                    )
                }
            }
        }

        items(filteredExercises, key = { it.id }) { exercise ->
            PracticeExerciseCard(
                exercise = exercise,
                savedProgress = progress.exerciseProgressMap[exercise.id],
                activeUtteranceKey = activeUtteranceKey,
                onSpeakGerman = onSpeakGerman,
                onSubmitted = { ok -> onSubmitPractice(exercise, ok) },
                onOpenBookPage = onOpenBookPage,
                availableChapterPages = chapter.embeddedPages,
            )
        }

        if (chapter.embeddedPages.isNotEmpty()) {
            item {
                SectionHeaderRow(
                    eyebrow = "Original Workbook",
                    title = "Embedded Textbook Pages",
                    trailingText = "Tap to zoom",
                )
            }
            items(chapter.embeddedPages, key = { it.assetPath }) { page ->
                EmbeddedBookPageCard(
                    pageRef = page,
                    onOpenFullScreen = onOpenBookPage,
                )
            }
        }
    }
}

@Composable
private fun CheckAndPagesTabContent(
    chapter: ChapterContent,
    activeUtteranceKey: String?,
    onSpeakGerman: (String, String) -> Unit,
    onOpenBookPage: (BookPageRef) -> Unit,
) {
    val colors = LocalArticleColors.current
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item {
            SectionHeaderRow(
                eyebrow = "Self-Check",
                title = "I can do this after Chapter ${chapter.id}",
            )
        }

        items(chapter.canDoChecklist, key = { it.id }) { item ->
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(0.8.dp, colors.hairline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 6.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.statementEnglish,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = item.statementGerman,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "\"${item.exampleGerman}\"",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    TtsSpeakerButton(
                        textToSpeak = item.exampleGerman,
                        utteranceKey = "cando_${item.id}",
                        activeUtteranceKey = activeUtteranceKey,
                        onSpeak = onSpeakGerman,
                    )
                }
            }
        }

        item {
            SectionHeaderRow(
                eyebrow = "Original Workbook",
                title = "Book Pages (${chapter.ubPages})",
                trailingText = "${chapter.embeddedPages.size} pages",
            )
        }

        items(chapter.embeddedPages, key = { it.assetPath }) { page ->
            EmbeddedBookPageCard(
                pageRef = page,
                onOpenFullScreen = onOpenBookPage,
            )
        }
    }
}
