package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AssignmentTurnedIn
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.repository.UserProgressSummary
import com.example.ui.components.A1ExamReadinessCard
import com.example.ui.components.DeutschTopBar
import com.example.ui.components.SectionHeaderRow
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.DeepNavyDark
import com.example.ui.theme.DeepNavyLight
import com.example.ui.theme.LocalArticleColors

private data class MilestoneBadge(
    val title: String,
    val requirement: String,
    val icon: ImageVector,
    val unlocked: Boolean,
)

@Composable
fun ProfilScreen(
    progress: UserProgressSummary,
    totalVocabCount: Int,
    onOpenSettings: () -> Unit,
    onOpenExamsHub: () -> Unit,
    onOpenAppendix: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalArticleColors.current

    val level = (progress.totalXp / 250) + 1
    val rankLabel = when {
        progress.readinessPercent >= 60 -> "Goethe A1 Ready"
        progress.totalXp >= 1000 -> "Exam Challenger"
        progress.totalXp >= 500 -> "Rising Speaker"
        progress.totalXp >= 150 -> "A1 Explorer"
        else -> "A1 Starter"
    }

    val milestones = listOf(
        MilestoneBadge(
            title = "First Step",
            requirement = "Earn your first XP",
            icon = Icons.Rounded.Bolt,
            unlocked = progress.totalXp > 0,
        ),
        MilestoneBadge(
            title = "Chapter Pioneer",
            requirement = "Complete 1 full chapter",
            icon = Icons.AutoMirrored.Rounded.MenuBook,
            unlocked = progress.completedChapterIds.isNotEmpty(),
        ),
        MilestoneBadge(
            title = "Vocab Collector",
            requirement = "Master 25 glossary words",
            icon = Icons.Rounded.Translate,
            unlocked = progress.masteredVocabCount >= 25,
        ),
        MilestoneBadge(
            title = "Combo Runner",
            requirement = "Reach a 6x Arena combo",
            icon = Icons.Rounded.LocalFireDepartment,
            unlocked = progress.bestArenaCombo >= 6,
        ),
        MilestoneBadge(
            title = "Exam Ready",
            requirement = "Hit 60% A1 readiness",
            icon = Icons.Rounded.WorkspacePremium,
            unlocked = progress.readinessPercent >= 60,
        ),
    )
    val unlockedCount = milestones.count { it.unlocked }

    Column(modifier = modifier.fillMaxSize()) {
        DeutschTopBar(
            title = "Profile",
            subtitle = "DeutschWerk · Passport",
            totalXp = progress.totalXp,
            currentStreak = progress.currentStreak,
            showStatsPill = false,
            trailingAction = {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.8.dp, colors.hairline),
                ) {
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("profile_settings_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Open Settings",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(21.dp),
                        )
                    }
                }
            },
        )

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            // Premium Learner Identity Card
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    shadowElevation = 3.dp,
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
                        Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    border = BorderStroke(1.2.dp, Color.White.copy(alpha = 0.22f)),
                                    shadowElevation = 2.dp,
                                    modifier = Modifier.size(64.dp),
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.app_monogram_logo_1798613306243),
                                        contentDescription = "DeutschWerk Logo",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = ChampagneGold.copy(alpha = 0.18f),
                                    ) {
                                        Text(
                                            text = "LEVEL $level · ${rankLabel.uppercase()}",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                letterSpacing = 0.8.sp,
                                                fontSize = 10.sp,
                                            ),
                                            color = ChampagneGold,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = progress.learnerName,
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Text(
                                        text = "Daily goal: ${progress.dailyGoalXp} XP",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.72f),
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(Color.White.copy(alpha = 0.12f)),
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                            ) {
                                HeroMetric(value = "${progress.totalXp}", label = "Total XP")
                                Box(
                                    modifier = Modifier
                                        .width(1.dp)
                                        .height(30.dp)
                                        .background(Color.White.copy(alpha = 0.14f)),
                                )
                                HeroMetric(value = "${progress.currentStreak}d", label = "Streak")
                                Box(
                                    modifier = Modifier
                                        .width(1.dp)
                                        .height(30.dp)
                                        .background(Color.White.copy(alpha = 0.14f)),
                                )
                                HeroMetric(value = "${progress.bestArenaCombo}x", label = "Best Combo")
                            }
                        }
                    }
                }
            }

            // A1 Exam Readiness Tracker
            item {
                A1ExamReadinessCard(
                    breakdown = progress.examBreakdown,
                    onOpenExams = onOpenExamsHub,
                )
            }

            // 2x2 Stats Grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeaderRow(
                        eyebrow = "Progress",
                        title = "Learning Stats",
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        PassportStatTile(
                            icon = Icons.AutoMirrored.Rounded.MenuBook,
                            iconBg = colors.derBg,
                            iconTint = colors.derText,
                            value = "${progress.completedChapterIds.size} / 12",
                            label = "Chapters done",
                            modifier = Modifier.weight(1f),
                        )
                        PassportStatTile(
                            icon = Icons.Rounded.AssignmentTurnedIn,
                            iconBg = colors.dasBg,
                            iconTint = colors.dasText,
                            value = "${progress.completedExercisesCount}",
                            label = "Exercises solved",
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        PassportStatTile(
                            icon = Icons.Rounded.Translate,
                            iconBg = colors.dieBg,
                            iconTint = colors.dieText,
                            value = "${progress.masteredVocabCount} / $totalVocabCount",
                            label = "Words mastered",
                            modifier = Modifier.weight(1f),
                        )
                        PassportStatTile(
                            icon = Icons.Rounded.School,
                            iconBg = colors.warningBg,
                            iconTint = colors.warningText,
                            value = "${progress.mockExamResults.size}",
                            label = "Mock tests taken",
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Milestones Section
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeaderRow(
                        eyebrow = "Achievements",
                        title = "A1 Milestones",
                        trailingText = "$unlockedCount / ${milestones.size}",
                    )
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(0.8.dp, colors.hairline),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            milestones.forEachIndexed { idx, badge ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (badge.unlocked) colors.warningBg else MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier.size(40.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = if (badge.unlocked) badge.icon else Icons.Rounded.Lock,
                                                contentDescription = null,
                                                tint = if (badge.unlocked) colors.warningText else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                                                modifier = Modifier.size(19.dp),
                                            )
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = badge.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (badge.unlocked) {
                                                MaterialTheme.colorScheme.onSurface
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                        )
                                        Text(
                                            text = badge.requirement,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    if (badge.unlocked) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = "Unlocked",
                                            tint = colors.successText,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                                if (idx < milestones.lastIndex) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp)
                                            .height(0.8.dp)
                                            .background(colors.hairline),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Recent Arena Runs
            if (progress.arenaScores.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeaderRow(
                            eyebrow = "Activity",
                            title = "Recent Arena Runs",
                        )
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(0.8.dp, colors.hairline),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                                val recent = progress.arenaScores.take(3)
                                recent.forEachIndexed { idx, run ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            modifier = Modifier.weight(1f),
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = colors.derBg,
                                                modifier = Modifier.size(36.dp),
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.EmojiEvents,
                                                        contentDescription = null,
                                                        tint = colors.derText,
                                                        modifier = Modifier.size(18.dp),
                                                    )
                                                }
                                            }
                                            Column {
                                                Text(
                                                    text = run.mode,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                )
                                                Text(
                                                    text = "${run.accuracyPercent}% accuracy · ${run.maxCombo}x combo",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                            }
                                        }
                                        Text(
                                            text = "+${run.xpEarned} XP",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                    if (idx < recent.lastIndex) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp)
                                                .height(0.8.dp)
                                                .background(colors.hairline),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Clean Shortcuts Card (Settings & Grammar Guide)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeaderRow(
                        eyebrow = "More",
                        title = "Tools & Preferences",
                    )
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(0.8.dp, colors.hairline),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column {
                            ProfileLinkRow(
                                icon = Icons.Rounded.Settings,
                                iconBg = MaterialTheme.colorScheme.surfaceVariant,
                                iconTint = MaterialTheme.colorScheme.primary,
                                title = "Settings & German Audio",
                                subtitle = "Name, daily goal, voice speed & reset",
                                onClick = onOpenSettings,
                                testTag = "profile_open_settings_row",
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                                    .height(0.8.dp)
                                    .background(colors.hairline),
                            )
                            ProfileLinkRow(
                                icon = Icons.AutoMirrored.Rounded.MenuBook,
                                iconBg = colors.dasBg,
                                iconTint = colors.dasText,
                                title = "Grammar & Verb Guide",
                                subtitle = "75+ irregular verbs, cases & prepositions",
                                onClick = onOpenAppendix,
                                testTag = "profile_open_appendix_row",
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
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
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
private fun PassportStatTile(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    val colors = LocalArticleColors.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.8.dp, colors.hairline),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = iconBg,
                modifier = Modifier.size(34.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ProfileLinkRow(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag(testTag),
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = iconBg,
            modifier = Modifier.size(40.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
