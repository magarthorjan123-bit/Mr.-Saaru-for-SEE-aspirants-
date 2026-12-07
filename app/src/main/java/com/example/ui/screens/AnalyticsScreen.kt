package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.QuizSessionEntity
import com.example.data.repository.OverallAnalytics
import com.example.model.AppLanguage
import com.example.model.BloomLevel
import com.example.ui.components.AnimatedLinearProgress
import com.example.ui.components.bloomColor
import com.example.ui.components.shareText
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CoralError
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.VibrantCyan
import com.example.util.Strings
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AnalyticsScreen(
    language: AppLanguage,
    analytics: OverallAnalytics,
    onPracticeChapterBloom: (Int, BloomLevel?) -> Unit,
    onBuildShareSummary: () -> String,
    onResetProgress: () -> Unit,
) {
    val context = LocalContext.current
    var showResetConfirm by remember { mutableStateOf(false) }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text(Strings.resetProgress(language)) },
            text = {
                Text(
                    if (language == AppLanguage.NE) {
                        "यसले तपाईंको सबै अभ्यास अङ्क, बुकमार्क, र परीक्षा इतिहास मेटाउनेछ। के निश्चित हुनुहुन्छ?"
                    } else {
                        "This will permanently clear all your scores, bookmarks, daily progress, and quiz history. Are you sure?"
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetConfirm = false
                        onResetProgress()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralError),
                    modifier = Modifier.testTag("confirm_reset_progress"),
                ) {
                    Text(if (language == AppLanguage.NE) "रिसेट गर्नुहोस्" else "Reset All")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text(if (language == AppLanguage.NE) "रद्द गर्नुहोस्" else "Cancel")
                }
            },
        )
    }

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
            // 1. Accuracy & Attempt Donut Summary
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                    ) {
                        AccuracyDonutGauge(
                            correct = analytics.correctAttempts,
                            incorrect = analytics.incorrectAttempts,
                            accuracyPercent = analytics.averageScorePercent,
                            modifier = Modifier.size(110.dp),
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = Strings.performanceAnalysis(language),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "${Strings.attemptedLabel(language)}: ${analytics.totalAttempts} (${analytics.attemptedUnique}/${analytics.totalQuestions} unique)",
                                style = MaterialTheme.typography.bodySmall,
                            )
                            Text(
                                text = "${Strings.correctLabel(language)}: ${analytics.correctAttempts} • ${Strings.incorrectLabel(language)}: ${analytics.incorrectAttempts}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = "${Strings.overallProgressLabel(language)}: ${analytics.overallProgressPercent}%",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }

            // 2. Personalized Study Recommendations
            if (analytics.recommendations.isNotEmpty()) {
                item {
                    Text(
                        text = if (language == AppLanguage.NE) "व्यक्तिगत सिकाइ सुझावहरू" else "Personalized Study Suggestions",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                items(analytics.recommendations) { rec ->
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(
                            containerColor = AmberWarning.copy(alpha = 0.09f)
                        ),
                        border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = AmberWarning,
                            )
                            Text(
                                text = if (language == AppLanguage.NE) rec.messageNe else rec.messageEn,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f),
                            )
                            FilledTonalButton(
                                onClick = { onPracticeChapterBloom(rec.chapterId, rec.bloomLevel) },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (language == AppLanguage.NE) "अभ्यास" else "Practice",
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            }
                        }
                    }
                }
            }

            // 3. Bloom's Taxonomy Performance Bars
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = if (language == AppLanguage.NE) "ब्लूमको तहअनुसार प्रदर्शन" else "Bloom's Taxonomy Performance",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        analytics.bloomStats.forEach { stat ->
                            val c = bloomColor(stat.level)
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = stat.level.label(language),
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Text(
                                        text = if (stat.totalAttempts > 0) {
                                            "${stat.accuracyPercent}% (${stat.correctAttempts}/${stat.totalAttempts})"
                                        } else {
                                            "0/${stat.totalQuestions}"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = c,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                AnimatedLinearProgress(
                                    progress = if (stat.totalAttempts > 0) stat.accuracyPercent / 100f else 0f,
                                    color = c,
                                )
                            }
                        }
                    }
                }
            }

            // 4. Score Improvement Trend Sparkline (when >= 2 sessions exist)
            if (analytics.quizHistory.size >= 2) {
                item {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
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
                                Icon(Icons.Rounded.TrendingUp, contentDescription = null, tint = VibrantCyan)
                                Text(
                                    text = if (language == AppLanguage.NE) "समयसँगै सुधार" else "Score Trend Over Time",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            ScoreTrendChart(
                                scores = analytics.quizHistory.take(12).reversed().map { it.scorePercent },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(110.dp),
                            )
                        }
                    }
                }
            }

            // 5. Strong & Weak Chapters
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = EmeraldSuccess.copy(alpha = 0.08f)),
                        border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.3f)),
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = if (language == AppLanguage.NE) "बलियो अध्याय" else "Strong Chapters",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldSuccess,
                            )
                            if (analytics.strongChapters.isEmpty()) {
                                Text(
                                    text = if (language == AppLanguage.NE) "अझै डाटा छैन (७५%+)" else "Need >=75% with 3+ attempts",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            } else {
                                analytics.strongChapters.take(4).forEach { ch ->
                                    Text(
                                        text = "Ch ${ch.chapter.id}: ${ch.accuracyPercent}%",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                        }
                    }

                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = CoralError.copy(alpha = 0.08f)),
                        border = BorderStroke(1.dp, CoralError.copy(alpha = 0.3f)),
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Warning,
                                    contentDescription = null,
                                    tint = CoralError,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (language == AppLanguage.NE) "कमजोर अध्याय" else "Weak Chapters",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = CoralError,
                                )
                            }
                            if (analytics.weakChapters.isEmpty()) {
                                Text(
                                    text = if (language == AppLanguage.NE) "कमजोर अध्याय भेटिएन" else "No weak chapters (<60%)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            } else {
                                analytics.weakChapters.take(4).forEach { ch ->
                                    Text(
                                        text = "Ch ${ch.chapter.id}: ${ch.accuracyPercent}%",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 6. Chapter-wise Mastery List
            item {
                Text(
                    text = if (language == AppLanguage.NE) "अध्यायगत प्रदर्शन (१९ अध्याय)" else "Chapter-wise Performance (All 19)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
            items(analytics.chapterStats, key = { it.chapter.id }) { chStat ->
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "Ch ${chStat.chapter.id}: ${chStat.chapter.title(language)}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = "${chStat.masteredCount}/${chStat.totalQuestions} • ${chStat.accuracyPercent}%",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        AnimatedLinearProgress(
                            progress = if (chStat.totalQuestions > 0) chStat.masteredCount.toFloat() / chStat.totalQuestions else 0f
                        )
                    }
                }
            }

            // 7. Quiz History
            if (analytics.quizHistory.isNotEmpty()) {
                item {
                    Text(
                        text = if (language == AppLanguage.NE) "क्विज र नमुना परीक्षा इतिहास" else "Quiz & Mock Test History",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                items(analytics.quizHistory.take(15), key = { it.id }) { session ->
                    HistoryItemCard(session = session, language = language)
                }
            }

            // 8. Share & Reset Actions
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    FilledTonalButton(
                        onClick = {
                            shareText(context, Strings.appTitle(language), onBuildShareSummary())
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("share_analytics_button"),
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(Strings.shareResults(language))
                    }
                    OutlinedButton(
                        onClick = { showResetConfirm = true },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CoralError),
                        border = BorderStroke(1.dp, CoralError.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("reset_progress_button"),
                    ) {
                        Icon(Icons.Rounded.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(Strings.resetProgress(language))
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun AccuracyDonutGauge(
    correct: Int,
    incorrect: Int,
    accuracyPercent: Int,
    modifier: Modifier = Modifier,
) {
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    Box(contentAlignment = Alignment.Center, modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 12.dp.toPx()
            val diameter = size.minDimension - strokeWidth
            val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
            val arcSize = Size(diameter, diameter)

            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            )

            val total = correct + incorrect
            if (total > 0) {
                val correctSweep = (correct.toFloat() / total) * 360f
                val incorrectSweep = 360f - correctSweep
                drawArc(
                    color = CoralError.copy(alpha = 0.7f),
                    startAngle = -90f + correctSweep,
                    sweepAngle = incorrectSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
                )
                drawArc(
                    color = EmeraldSuccess,
                    startAngle = -90f,
                    sweepAngle = correctSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                )
            }
        }
        Text(
            text = "$accuracyPercent%",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun ScoreTrendChart(
    scores: List<Int>,
    modifier: Modifier = Modifier,
) {
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val pad = 12.dp.toPx()
        val usableW = (w - pad * 2).coerceAtLeast(1f)
        val usableH = (h - pad * 2).coerceAtLeast(1f)

        // Horizontal reference lines (0%, 50%, 100%)
        listOf(0f, 0.5f, 1f).forEach { frac ->
            val y = pad + usableH * (1f - frac)
            drawLine(
                color = gridColor,
                start = Offset(pad, y),
                end = Offset(w - pad, y),
                strokeWidth = 1.dp.toPx(),
            )
        }

        if (scores.size >= 2) {
            val stepX = usableW / (scores.size - 1)
            val path = Path()
            val points = scores.mapIndexed { idx, score ->
                val x = pad + idx * stepX
                val y = pad + usableH * (1f - (score.coerceIn(0, 100) / 100f))
                Offset(x, y)
            }
            points.forEachIndexed { idx, pt ->
                if (idx == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
            }
            drawPath(
                path = path,
                color = VibrantCyan,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
            )
            points.forEach { pt ->
                drawCircle(color = EmeraldSuccess, radius = 5.dp.toPx(), center = pt)
                drawCircle(color = Color.White, radius = 2.dp.toPx(), center = pt)
            }
        }
    }
}

@Composable
private fun HistoryItemCard(
    session: QuizSessionEntity,
    language: AppLanguage,
) {
    val sdf = remember { SimpleDateFormat("MMM dd, HH:mm", Locale.US) }
    val dateStr = remember(session.timestamp) { sdf.format(Date(session.timestamp)) }
    val accent = if (session.scorePercent >= 70) EmeraldSuccess else if (session.scorePercent >= 50) AmberWarning else CoralError

    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = accent.copy(alpha = 0.14f),
            ) {
                Text(
                    text = "${session.scorePercent}%",
                    style = MaterialTheme.typography.titleSmall,
                    color = accent,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = session.mode.replace('_', ' '),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = if (language == AppLanguage.NE) {
                        "${session.correctCount}/${session.totalQuestions} सही • $dateStr"
                    } else {
                        "${session.correctCount}/${session.totalQuestions} correct • $dateStr"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
