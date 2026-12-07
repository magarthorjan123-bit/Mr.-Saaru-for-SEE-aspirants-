package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.preferences.UserSettings
import com.example.data.repository.ContentPackStatus
import com.example.data.repository.OverallAnalytics
import com.example.model.AppLanguage
import com.example.model.CurriculumCatalog
import com.example.ui.components.AnimatedLinearProgress
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.BloomHots
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MidnightBlue
import com.example.ui.theme.VibrantCyan
import com.example.util.Strings

@Composable
fun HomeScreen(
    settings: UserSettings,
    analytics: OverallAnalytics,
    packStatus: ContentPackStatus,
    isSeeding: Boolean,
    onContinueLearning: (Int) -> Unit,
    onNavigateChapters: () -> Unit,
    onNavigatePractice: () -> Unit,
    onNavigateAnalytics: () -> Unit,
    onNavigateRevision: () -> Unit,
    onAdjustDailyGoal: (Int) -> Unit,
    onRefreshOfflinePack: () -> Unit,
) {
    val lang = settings.language
    val lastChapter = CurriculumCatalog.getChapter(settings.lastChapterId) ?: CurriculumCatalog.chapters.first()

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // 1. Hero Welcome Banner
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = DeepNavy),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_science),
                            contentDescription = "SEE Science Master illustration",
                            contentScale = ContentScale.Crop,
                            alpha = 0.34f,
                            modifier = Modifier
                                .matchParentSize()
                                .clip(MaterialTheme.shapes.large),
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            DeepNavy.copy(alpha = 0.72f),
                                            MidnightBlue.copy(alpha = 0.92f),
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = VibrantCyan.copy(alpha = 0.2f),
                                    border = BorderStroke(1.dp, VibrantCyan.copy(alpha = 0.55f)),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Science,
                                        contentDescription = null,
                                        tint = VibrantCyan,
                                        modifier = Modifier
                                            .padding(8.dp)
                                            .size(22.dp),
                                    )
                                }
                                Column {
                                    Text(
                                        text = Strings.appTitle(lang),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = Strings.subtitleCdc(lang),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color(0xFFB3E5FC),
                                    )
                                }
                            }

                            Text(
                                text = Strings.welcomeMessage(lang),
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                            )

                            Spacer(modifier = Modifier.height(2.dp))

                            Button(
                                onClick = { onContinueLearning(lastChapter.id) },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = VibrantCyan,
                                    contentColor = DeepNavy,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("continue_learning_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "${Strings.continueLearning(lang)} • Ch ${lastChapter.id}: ${lastChapter.title(lang)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }

            // 2. Daily Learning Progress Card
            item {
                val dailyRatio = if (settings.dailyGoal > 0) {
                    (analytics.todayAttempted.toFloat() / settings.dailyGoal).coerceIn(0f, 1f)
                } else 0f

                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = Strings.dailyProgressLabel(lang),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = if (lang == AppLanguage.NE) {
                                        "आज: ${analytics.todayAttempted} / ${settings.dailyGoal} प्रश्न (${analytics.todayCorrect} सही)"
                                    } else {
                                        "Today: ${analytics.todayAttempted} / ${settings.dailyGoal} MCQs (${analytics.todayCorrect} correct)"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { onAdjustDailyGoal(settings.dailyGoal - 5) },
                                    modifier = Modifier.testTag("decrease_daily_goal"),
                                ) {
                                    Icon(Icons.Rounded.Remove, contentDescription = "Decrease daily goal")
                                }
                                Text(
                                    text = "${settings.dailyGoal}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                )
                                IconButton(
                                    onClick = { onAdjustDailyGoal(settings.dailyGoal + 5) },
                                    modifier = Modifier.testTag("increase_daily_goal"),
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = "Increase daily goal")
                                }
                            }
                        }
                        AnimatedLinearProgress(
                            progress = dailyRatio,
                            color = EmeraldSuccess,
                        )
                    }
                }
            }

            // 3. Key Statistics Grid (6 metrics)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        StatTile(
                            label = Strings.chaptersCountLabel(lang),
                            value = "${analytics.totalChapters}",
                            icon = Icons.Rounded.MenuBook,
                            accent = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f),
                        )
                        StatTile(
                            label = Strings.totalQuestionsLabel(lang),
                            value = "${analytics.totalQuestions}",
                            icon = Icons.Rounded.Quiz,
                            accent = VibrantCyan,
                            modifier = Modifier.weight(1f),
                        )
                        StatTile(
                            label = Strings.overallProgressLabel(lang),
                            value = "${analytics.overallProgressPercent}%",
                            icon = Icons.Rounded.TrendingUp,
                            accent = BloomHots,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        StatTile(
                            label = Strings.attemptedLabel(lang),
                            value = "${analytics.totalAttempts}",
                            icon = Icons.Rounded.AutoAwesome,
                            accent = AmberWarning,
                            modifier = Modifier.weight(1f),
                        )
                        StatTile(
                            label = Strings.correctLabel(lang),
                            value = "${analytics.correctAttempts}",
                            icon = Icons.Rounded.CheckCircle,
                            accent = EmeraldSuccess,
                            modifier = Modifier.weight(1f),
                        )
                        StatTile(
                            label = Strings.averageScoreLabel(lang),
                            value = "${analytics.averageScorePercent}%",
                            icon = Icons.Rounded.Analytics,
                            accent = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // 4. Quick Learning Sections
            item {
                Text(
                    text = if (lang == AppLanguage.NE) "सिकाइ र अभ्यास मोडहरू" else "Learning & Practice Modes",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ModeActionCard(
                        title = Strings.chapterSelection(lang),
                        subtitle = if (lang == AppLanguage.NE) {
                            "सबै १९ आधिकारिक CDC अध्याय • ४०+ प्रश्न प्रति अध्याय"
                        } else {
                            "All 19 official CDC chapters • 40+ MCQs per chapter"
                        },
                        icon = Icons.Rounded.MenuBook,
                        accent = MaterialTheme.colorScheme.primary,
                        testTag = "home_chapters_card",
                        onClick = onNavigateChapters,
                    )

                    ModeActionCard(
                        title = Strings.mockTestMode(lang),
                        subtitle = if (lang == AppLanguage.NE) {
                            "समयबद्ध SEE परीक्षा अभ्यास • सबै १९ अध्यायबाट प्रश्न"
                        } else {
                            "Timed SEE exam simulator across all 19 chapters"
                        },
                        icon = Icons.Rounded.Assignment,
                        accent = BloomHots,
                        testTag = "home_mock_test_card",
                        onClick = onNavigatePractice,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        CompactModeCard(
                            title = Strings.bloomMode(lang),
                            subtitle = if (lang == AppLanguage.NE) "४ संज्ञानात्मक तह" else "4 Cognitive Levels",
                            icon = Icons.Rounded.Psychology,
                            accent = VibrantCyan,
                            testTag = "home_bloom_card",
                            onClick = onNavigatePractice,
                            modifier = Modifier.weight(1f),
                        )
                        CompactModeCard(
                            title = Strings.randomQuizMode(lang),
                            subtitle = if (lang == AppLanguage.NE) "मिश्रित अभ्यास" else "Mixed Practice",
                            icon = Icons.Rounded.Shuffle,
                            accent = AmberWarning,
                            testTag = "home_random_card",
                            onClick = onNavigatePractice,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        CompactModeCard(
                            title = Strings.performanceAnalysis(lang),
                            subtitle = if (lang == AppLanguage.NE) {
                                "औसत ${analytics.averageScorePercent}%"
                            } else {
                                "Avg ${analytics.averageScorePercent}%"
                            },
                            icon = Icons.Rounded.Analytics,
                            accent = EmeraldSuccess,
                            testTag = "home_analytics_card",
                            onClick = onNavigateAnalytics,
                            modifier = Modifier.weight(1f),
                        )
                        CompactModeCard(
                            title = Strings.bookmarkedQuestions(lang),
                            subtitle = if (lang == AppLanguage.NE) {
                                "${analytics.bookmarkedCount} सुरक्षित • ${analytics.incorrectCount} गलत"
                            } else {
                                "${analytics.bookmarkedCount} Saved • ${analytics.incorrectCount} Wrong"
                            },
                            icon = Icons.Rounded.Bookmark,
                            accent = MaterialTheme.colorScheme.primary,
                            testTag = "home_bookmarks_card",
                            onClick = onNavigateRevision,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // 5. Offline Content Pack Status & Update Mechanism
            item {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.OfflinePin,
                                contentDescription = null,
                                tint = EmeraldSuccess,
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = Strings.offlinePackTitle(lang),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = if (lang == AppLanguage.NE) {
                                        "${packStatus.chaptersLoaded}/१९ अध्याय र ${packStatus.totalQuestions} प्रश्नहरू अफलाइन उपलब्ध छन् (संस्करण v${packStatus.contentVersion})"
                                    } else {
                                        "${packStatus.chaptersLoaded}/19 chapters & ${packStatus.totalQuestions} MCQs stored locally for 100% offline study (Pack v${packStatus.contentVersion})"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = onRefreshOfflinePack,
                            enabled = !isSeeding,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("verify_offline_pack_button"),
                        ) {
                            if (isSeeding) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                            Text(
                                text = if (lang == AppLanguage.NE) "अफलाइन प्याक जाँच / अद्यावधिक" else "Verify / Reload Offline Pack",
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatTile(
    label: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ModeActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    testTag: String,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = accent.copy(alpha = 0.14f),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier
                        .padding(12.dp)
                        .size(24.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun CompactModeCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.testTag(testTag),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = accent.copy(alpha = 0.14f),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier
                        .padding(8.dp)
                        .size(20.dp),
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
