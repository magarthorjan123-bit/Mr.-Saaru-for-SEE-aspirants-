package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.repository.BloomStat
import com.example.model.AppLanguage
import com.example.model.BloomLevel
import com.example.model.CurriculumCatalog
import com.example.ui.components.bloomColor
import com.example.ui.theme.BloomHots
import com.example.ui.theme.VibrantCyan
import com.example.util.Strings

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun PracticeHubScreen(
    language: AppLanguage,
    bloomStats: List<BloomStat>,
    onStartBloomQuiz: (BloomLevel, Int) -> Unit,
    onStartRandomQuiz: (Int, Int?) -> Unit,
    onStartMockTest: (Int, Int) -> Unit,
) {
    var randomQuestionCount by remember { mutableIntStateOf(20) }
    var randomChapterId by remember { mutableStateOf<Int?>(null) }
    var chapterDropdownExpanded by remember { mutableStateOf(false) }

    var mockQuestionCount by remember { mutableIntStateOf(50) }
    var mockDurationMinutes by remember { mutableIntStateOf(45) }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // Section 1: Full SEE Mock Test Mode
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.5.dp, BloomHots.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = BloomHots.copy(alpha = 0.14f),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Assignment,
                                    contentDescription = null,
                                    tint = BloomHots,
                                    modifier = Modifier
                                        .padding(10.dp)
                                        .size(24.dp),
                                )
                            }
                            Column {
                                Text(
                                    text = Strings.mockTestMode(language),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = if (language == AppLanguage.NE) {
                                        "सबै १९ अध्यायबाट सन्तुलित प्रश्न • परीक्षा समाप्त नभएसम्म उत्तर नदेखाइने"
                                    } else {
                                        "Draws across all 19 chapters • Answers hidden until submission • Auto-submit timer"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        Text(
                            text = if (language == AppLanguage.NE) "प्रश्न सङ्ख्या छान्नुहोस्:" else "Number of Questions:",
                            style = MaterialTheme.typography.labelLarge,
                        )
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(25, 50, 75).forEach { count ->
                                FilterChip(
                                    selected = mockQuestionCount == count,
                                    onClick = { mockQuestionCount = count },
                                    label = {
                                        Text(if (language == AppLanguage.NE) "$count प्रश्न" else "$count Qs")
                                    },
                                    modifier = Modifier.testTag("mock_count_$count"),
                                )
                            }
                        }

                        Text(
                            text = if (language == AppLanguage.NE) "परीक्षा अवधि (मिनेट):" else "Test Duration (minutes):",
                            style = MaterialTheme.typography.labelLarge,
                        )
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(15, 30, 45, 60).forEach { mins ->
                                FilterChip(
                                    selected = mockDurationMinutes == mins,
                                    onClick = { mockDurationMinutes = mins },
                                    leadingIcon = {
                                        Icon(Icons.Rounded.Timer, contentDescription = null, modifier = Modifier.size(16.dp))
                                    },
                                    label = {
                                        Text(if (language == AppLanguage.NE) "$mins मिनेट" else "$mins min")
                                    },
                                    modifier = Modifier.testTag("mock_duration_$mins"),
                                )
                            }
                        }

                        Button(
                            onClick = { onStartMockTest(mockQuestionCount, mockDurationMinutes) },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BloomHots),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("start_mock_test_button"),
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (language == AppLanguage.NE) {
                                    "SEE नमुना परीक्षा सुरु गर्नुहोस् ($mockQuestionCount प्रश्न • $mockDurationMinutes मि)"
                                } else {
                                    "Start SEE Mock Test ($mockQuestionCount Qs • $mockDurationMinutes min)"
                                },
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                }
            }

            // Section 2: Bloom's Taxonomy Mode
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = VibrantCyan.copy(alpha = 0.14f),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Psychology,
                                    contentDescription = null,
                                    tint = VibrantCyan,
                                    modifier = Modifier
                                        .padding(10.dp)
                                        .size(24.dp),
                                )
                            }
                            Column {
                                Text(
                                    text = Strings.bloomMode(language),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = if (language == AppLanguage.NE) {
                                        "संज्ञानात्मक तहअनुसार अभ्यास गर्नुहोस्"
                                    } else {
                                        "Practice separately by cognitive level (20 random questions per session)"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        BloomLevel.entries.forEach { level ->
                            val stat = bloomStats.firstOrNull { it.level == level }
                            val c = bloomColor(level)
                            Surface(
                                onClick = { onStartBloomQuiz(level, 20) },
                                shape = MaterialTheme.shapes.medium,
                                color = c.copy(alpha = 0.08f),
                                border = BorderStroke(1.dp, c.copy(alpha = 0.3f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("bloom_mode_${level.key}"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = level.label(language),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = c,
                                        )
                                        Text(
                                            text = level.description(language),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "${stat?.totalQuestions ?: 190} Qs",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                        )
                                        if ((stat?.totalAttempts ?: 0) > 0) {
                                            Text(
                                                text = "${stat?.accuracyPercent ?: 0}%",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = c,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Section 3: Random Quiz Mode
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Shuffle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .padding(10.dp)
                                        .size(24.dp),
                                )
                            }
                            Column {
                                Text(
                                    text = Strings.randomQuizMode(language),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = if (language == AppLanguage.NE) {
                                        "पुनरावृत्ति बिना छानिएका अनियमित प्रश्नहरू"
                                    } else {
                                        "Non-repeating random questions with instant explanations"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        ExposedDropdownMenuBox(
                            expanded = chapterDropdownExpanded,
                            onExpandedChange = { chapterDropdownExpanded = !chapterDropdownExpanded },
                        ) {
                            val selectedChapterText = randomChapterId?.let { id ->
                                val ch = CurriculumCatalog.getChapter(id)
                                if (language == AppLanguage.NE) "अध्याय $id: ${ch?.titleNe}" else "Ch $id: ${ch?.titleEn}"
                            } ?: if (language == AppLanguage.NE) "सबै १९ अध्याय (मिश्रित)" else "All 19 Chapters (Mixed)"

                            OutlinedTextField(
                                value = selectedChapterText,
                                onValueChange = {},
                                readOnly = true,
                                label = {
                                    Text(if (language == AppLanguage.NE) "अध्याय छनोट" else "Chapter Scope")
                                },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = chapterDropdownExpanded) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(),
                            )
                            ExposedDropdownMenu(
                                expanded = chapterDropdownExpanded,
                                onDismissRequest = { chapterDropdownExpanded = false },
                            ) {
                                DropdownMenuItem(
                                    text = {
                                        Text(if (language == AppLanguage.NE) "सबै १९ अध्याय (मिश्रित)" else "All 19 Chapters (Mixed)")
                                    },
                                    onClick = {
                                        randomChapterId = null
                                        chapterDropdownExpanded = false
                                    }
                                )
                                CurriculumCatalog.chapters.forEach { ch ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(if (language == AppLanguage.NE) "अध्याय ${ch.id}: ${ch.titleNe}" else "Ch ${ch.id}: ${ch.titleEn}")
                                        },
                                        onClick = {
                                            randomChapterId = ch.id
                                            chapterDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(10, 20, 30, 40).forEach { count ->
                                FilterChip(
                                    selected = randomQuestionCount == count,
                                    onClick = { randomQuestionCount = count },
                                    label = {
                                        Text(if (language == AppLanguage.NE) "$count प्रश्न" else "$count Qs")
                                    },
                                    modifier = Modifier.testTag("random_count_$count"),
                                )
                            }
                        }

                        Button(
                            onClick = { onStartRandomQuiz(randomQuestionCount, randomChapterId) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("start_random_quiz_button"),
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (language == AppLanguage.NE) {
                                    "अनियमित क्विज सुरु गर्नुहोस् ($randomQuestionCount प्रश्न)"
                                } else {
                                    "Start Random Quiz ($randomQuestionCount Qs)"
                                },
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                }
            }
        }
    }
}
