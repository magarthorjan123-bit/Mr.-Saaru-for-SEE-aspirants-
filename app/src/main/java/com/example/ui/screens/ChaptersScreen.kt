package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.repository.ChapterStat
import com.example.model.AppLanguage
import com.example.model.BloomLevel
import com.example.model.ScienceDomain
import com.example.ui.components.AnimatedLinearProgress
import com.example.ui.components.bloomColor

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChaptersScreen(
    language: AppLanguage,
    chapterStats: List<ChapterStat>,
    onStartChapter: (Int, BloomLevel?) -> Unit,
) {
    var selectedDomain by remember { mutableStateOf<ScienceDomain?>(null) }

    val filtered = remember(chapterStats, selectedDomain) {
        if (selectedDomain == null) chapterStats
        else chapterStats.filter { it.chapter.domain == selectedDomain }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
        ) {
            // Domain filter chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = selectedDomain == null,
                    onClick = { selectedDomain = null },
                    label = {
                        Text(if (language == AppLanguage.NE) "सबै १९ अध्याय" else "All 19 Chapters")
                    },
                    modifier = Modifier.testTag("filter_domain_all"),
                )
                ScienceDomain.entries.forEach { domain ->
                    FilterChip(
                        selected = selectedDomain == domain,
                        onClick = { selectedDomain = domain },
                        label = { Text(domain.label(language)) },
                        modifier = Modifier.testTag("filter_domain_${domain.name.lowercase()}"),
                    )
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(filtered, key = { it.chapter.id }) { stat ->
                    ChapterCard(
                        stat = stat,
                        language = language,
                        onPracticeAll = { onStartChapter(stat.chapter.id, null) },
                        onPracticeBloom = { level -> onStartChapter(stat.chapter.id, level) },
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChapterCard(
    stat: ChapterStat,
    language: AppLanguage,
    onPracticeAll: () -> Unit,
    onPracticeBloom: (BloomLevel) -> Unit,
) {
    val ch = stat.chapter
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("chapter_card_${ch.id}"),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Text(
                        text = "%02d".format(ch.id),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = ch.title(language),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = if (language == AppLanguage.NE) {
                            "${ch.domain.labelNe} • ${stat.totalQuestions} प्रश्न • मास्टरी ${stat.progressPercent}%"
                        } else {
                            "${ch.domain.labelEn} • ${stat.totalQuestions} MCQs • Mastery ${stat.progressPercent}%"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (stat.totalAttempts > 0) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                    ) {
                        Text(
                            text = "${stat.accuracyPercent}%",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            AnimatedLinearProgress(
                progress = if (stat.totalQuestions > 0) stat.masteredCount.toFloat() / stat.totalQuestions else 0f,
            )

            // Bloom level quick-launch chips
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                BloomLevel.entries.forEach { level ->
                    val c = bloomColor(level)
                    Surface(
                        onClick = { onPracticeBloom(level) },
                        shape = RoundedCornerShape(50),
                        color = c.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, c.copy(alpha = 0.35f)),
                        modifier = Modifier.testTag("ch_${ch.id}_bloom_${level.key}"),
                    ) {
                        Text(
                            text = "${level.shortLabel(language)} (10)",
                            style = MaterialTheme.typography.labelSmall,
                            color = c,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        )
                    }
                }
            }

            Button(
                onClick = onPracticeAll,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("start_chapter_${ch.id}_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (language == AppLanguage.NE) {
                        "अध्याय ${ch.id} अभ्यास गर्नुहोस् (${stat.totalQuestions} प्रश्न)"
                    } else {
                        "Practice Chapter ${ch.id} (${stat.totalQuestions} MCQs)"
                    },
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}
