package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.local.VocabMasteryEntity
import com.example.data.model.ArticleGender
import com.example.data.model.VocabItem
import com.example.data.repository.UserProgressSummary
import com.example.ui.components.ArticleTagChip
import com.example.ui.components.DeutschTopBar
import com.example.ui.components.TtsSpeakerButton
import com.example.ui.theme.LocalArticleColors
import com.example.viewmodel.VocabArticleFilter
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
    onToggleFlashcards: (Boolean) -> Unit,
    onFlipFlashcard: () -> Unit,
    onStepFlashcard: (Int, Int) -> Unit,
    onCycleMastery: (VocabItem) -> Unit,
    onSetMastery: (VocabItem, Int) -> Unit,
    onToggleBookmark: (VocabItem) -> Unit,
    onSpeakGerman: (String, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalArticleColors.current

    Column(modifier = modifier.fillMaxSize()) {
        DeutschTopBar(
            title = "Wortschatz",
            subtitle = "${progress.masteredVocabCount} / ${allVocab.size} gemeistert",
            totalXp = progress.totalXp,
            currentStreak = progress.currentStreak,
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = filterState.query,
                onValueChange = onQueryChange,
                placeholder = { Text("Deutsch, Englisch oder Kapitel …") },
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
                                contentDescription = "Suche löschen",
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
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
                    label = { Text("Alle K1–12") },
                    modifier = Modifier.heightIn(min = 48.dp),
                )
                (1..12).forEach { chId ->
                    FilterChip(
                        selected = filterState.selectedChapter == chId,
                        onClick = { onSelectChapter(chId) },
                        label = { Text("K$chId") },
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
                    selected = filterState.flashcardMode,
                    onClick = { onToggleFlashcards(!filterState.flashcardMode) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Style,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                    label = { Text("Lernkarten") },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("vocab_flashcard_mode_chip"),
                )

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
                    label = { Text("Gemerkt") },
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

        if (filteredVocab.isEmpty()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
            ) {
                Text(
                    text = "Keine passenden Wörter gefunden. Filter zurücksetzen oder anderen Suchbegriff testen.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        } else if (filterState.flashcardMode) {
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
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                item {
                    Text(
                        text = "${filteredVocab.size} Glossar-Einträge",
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

    val stripeColor = when (item.article) {
        ArticleGender.DER -> colors.derText
        ArticleGender.DIE, ArticleGender.PLURAL -> colors.dieText
        ArticleGender.DAS -> colors.dasText
        ArticleGender.NONE -> MaterialTheme.colorScheme.primary
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Lernkarte ${index + 1} / ${items.size}",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = "Kapitel ${item.chapterId} · ${item.sectionRef}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        // Stacked deck card with depth layers behind active card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(bottom = 8.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp)
                    .offset(y = 10.dp),
            ) {}

            Surface(
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 5.dp,
                border = BorderStroke(1.dp, stripeColor.copy(alpha = 0.3f)),
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(onClick = onFlip)
                    .testTag("flashcard_surface"),
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Top color-coded article accent bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .background(stripeColor),
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        ArticleTagChip(article = item.article)
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = item.displayWithArticle,
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                        )
                        if (item.pluralForm.isNotBlank() && item.pluralForm != "-") {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Plural: ${item.pluralForm}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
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
                        Spacer(modifier = Modifier.height(14.dp))
                        TtsSpeakerButton(
                            textToSpeak = item.displayWithArticle,
                            utteranceKey = "fc_${item.id}",
                            activeUtteranceKey = activeUtteranceKey,
                            onSpeak = onSpeakGerman,
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        AnimatedContent(targetState = revealed, label = "card_flip") { isShown ->
                            if (isShown) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        Text(
                                            text = item.english,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = MaterialTheme.colorScheme.primary,
                                            textAlign = TextAlign.Center,
                                        )
                                        if (item.exampleGerman.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text(
                                                text = "„${item.exampleGerman}“",
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Medium,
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
                            } else {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Flip,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(
                                        text = "Antippen für Übersetzung",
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

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            OutlinedButton(
                onClick = { onSetMastery(item, 1) },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp),
            ) {
                Text(if (level == 1) "Am Lernen ✓" else "Noch üben")
            }
            Button(
                onClick = {
                    onSetMastery(item, 2)
                    if (index < items.lastIndex) onStep(1)
                },
                shape = RoundedCornerShape(14.dp),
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
                Text("Gemeistert")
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
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp),
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Zurück")
            }
            OutlinedButton(
                onClick = { onStep(1) },
                enabled = index < items.lastIndex,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp),
            ) {
                Text("Nächste")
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
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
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
            // Sleek left article-color rail
            Box(
                modifier = Modifier
                    .width(5.dp)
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    ArticleTagChip(article = item.article)
                    Text(
                        text = "K${item.chapterId} · ${item.sectionRef}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.weight(1f))

                    IconButton(onClick = onToggleBookmark) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = "Merken",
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

                if (item.pluralForm.isNotBlank() && item.pluralForm != "-") {
                    Text(
                        text = "Plural: ${item.pluralForm}",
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
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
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
                    shape = RoundedCornerShape(12.dp),
                    color = when (level) {
                        2 -> colors.successBg
                        1 -> colors.warningBg
                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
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
                                2 -> "Gemeistert ✓"
                                1 -> "Am Lernen · Tippen für Gemeistert (+10 XP)"
                                else -> "Neu · Als lernend markieren"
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
