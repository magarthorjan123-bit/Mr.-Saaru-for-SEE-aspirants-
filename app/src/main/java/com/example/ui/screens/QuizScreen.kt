package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.QuestionEntity
import com.example.data.local.QuestionProgressEntity
import com.example.model.AppLanguage
import com.example.model.CurriculumCatalog
import com.example.ui.QuizUiState
import com.example.ui.components.AnimatedLinearProgress
import com.example.ui.components.BloomBadge
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.shareText
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CoralError
import com.example.ui.theme.EmeraldSuccess
import com.example.util.Strings

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun QuizScreen(
    quizState: QuizUiState,
    language: AppLanguage,
    progressMap: Map<String, QuestionProgressEntity>,
    onToggleLanguage: () -> Unit,
    onSelectOption: (String) -> Unit,
    onSubmitAnswer: () -> Unit,
    onNextQuestion: () -> Unit,
    onPreviousQuestion: () -> Unit,
    onJumpToQuestion: (Int) -> Unit,
    onToggleBookmark: (QuestionEntity) -> Unit,
    onFinishQuiz: () -> Unit,
    onRetryIncorrect: () -> Unit,
    onExitQuiz: () -> Unit,
    onBuildShareText: () -> String,
) {
    var showExitDialog by remember { mutableStateOf(false) }
    var showNavigatorSheet by remember { mutableStateOf(false) }
    var showSubmitMockConfirm by remember { mutableStateOf(false) }

    BackHandler {
        if (quizState.isFinished) {
            onExitQuiz()
        } else {
            showExitDialog = true
        }
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = {
                Text(if (language == AppLanguage.NE) "अभ्यास बाहिर निस्कने?" else "Exit Quiz?")
            },
            text = {
                Text(
                    if (language == AppLanguage.NE) {
                        "के तपाईं साँच्चै हालको सत्रबाट बाहिर निस्कन चाहनुहुन्छ?"
                    } else {
                        "Are you sure you want to exit the current quiz session?"
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showExitDialog = false
                        onExitQuiz()
                    },
                    modifier = Modifier.testTag("confirm_exit_quiz"),
                ) {
                    Text(Strings.exitQuiz(language))
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) {
                    Text(if (language == AppLanguage.NE) "जारी राख्नुहोस्" else "Stay")
                }
            },
        )
    }

    if (showSubmitMockConfirm) {
        val unansweredCount = quizState.totalCount - quizState.answeredCount
        AlertDialog(
            onDismissRequest = { showSubmitMockConfirm = false },
            title = {
                Text(if (language == AppLanguage.NE) "परीक्षा बुझाउने?" else "Submit Mock Test?")
            },
            text = {
                Text(
                    if (language == AppLanguage.NE) {
                        if (unansweredCount > 0) {
                            "तपाईंसँग $unansweredCount वटा उत्तर नदिइएका प्रश्नहरू छन्। के परीक्षा बुझाउन चाहनुहुन्छ?"
                        } else {
                            "सबै प्रश्नहरूको उत्तर दिइसकिएको छ। के नतिजा हेर्न परीक्षा बुझाउनुहुन्छ?"
                        }
                    } else {
                        if (unansweredCount > 0) {
                            "You have $unansweredCount unanswered question(s). Submit the test anyway?"
                        } else {
                            "All questions are answered. Submit test and view results?"
                        }
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSubmitMockConfirm = false
                        onFinishQuiz()
                    },
                    modifier = Modifier.testTag("confirm_submit_mock_test"),
                ) {
                    Text(Strings.submitTest(language))
                }
            },
            dismissButton = {
                TextButton(onClick = { showSubmitMockConfirm = false }) {
                    Text(if (language == AppLanguage.NE) "समीक्षा गर्नुहोस्" else "Review")
                }
            },
        )
    }

    if (showNavigatorSheet) {
        ModalBottomSheet(
            onDismissRequest = { showNavigatorSheet = false },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = if (language == AppLanguage.NE) {
                        "प्रश्न नेभिगेटर (${quizState.answeredCount}/${quizState.totalCount} उत्तर दिइएको)"
                    } else {
                        "Question Navigator (${quizState.answeredCount}/${quizState.totalCount} answered)"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 52.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp),
                ) {
                    itemsIndexed(quizState.questions) { index, q ->
                        val isCurrent = index == quizState.currentIndex
                        val isAnswered = q.questionId in quizState.selectedOptions
                        val bg = when {
                            isCurrent -> MaterialTheme.colorScheme.primary
                            isAnswered -> EmeraldSuccess.copy(alpha = 0.2f)
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        }
                        val fg = when {
                            isCurrent -> MaterialTheme.colorScheme.onPrimary
                            isAnswered -> EmeraldSuccess
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                        Surface(
                            onClick = {
                                onJumpToQuestion(index)
                                showNavigatorSheet = false
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = bg,
                            border = if (isCurrent) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "${index + 1}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = fg,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (quizState.isFinished) {
        QuizResultScreen(
            quizState = quizState,
            language = language,
            onToggleLanguage = onToggleLanguage,
            onRetryIncorrect = onRetryIncorrect,
            onExitQuiz = onExitQuiz,
            onBuildShareText = onBuildShareText,
        )
        return
    }

    val currentQuestion = quizState.currentQuestion ?: return
    val isBookmarked = progressMap[currentQuestion.questionId]?.isBookmarked == true
    val selectedOption = quizState.selectedOptions[currentQuestion.questionId]
    val isSubmitted = !quizState.isMockTest && currentQuestion.questionId in quizState.submittedIds

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(
                        onClick = { showExitDialog = true },
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .testTag("exit_quiz_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = Strings.exitQuiz(language),
                        )
                    }
                },
                title = {
                    Column {
                        Text(
                            text = if (language == AppLanguage.NE) quizState.titleNe else quizState.titleEn,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = Strings.questionOf(quizState.currentIndex + 1, quizState.totalCount, language),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            val timerSec = if (quizState.isMockTest) quizState.remainingSeconds else quizState.elapsedSeconds
                            val timerColor = if (quizState.isMockTest && timerSec < 120) CoralError else MaterialTheme.colorScheme.primary
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Timer,
                                    contentDescription = null,
                                    tint = timerColor,
                                    modifier = Modifier.size(13.dp),
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = formatSeconds(timerSec),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = timerColor,
                                )
                            }
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showNavigatorSheet = true },
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .testTag("question_navigator_button"),
                    ) {
                        Icon(Icons.Rounded.GridView, contentDescription = "Question palette")
                    }
                    IconButton(
                        onClick = { onToggleBookmark(currentQuestion) },
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .testTag("bookmark_question_button"),
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = "Bookmark question",
                            tint = if (isBookmarked) AmberWarning else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    LanguageTogglePill(
                        language = language,
                        onClick = onToggleLanguage,
                        modifier = Modifier.padding(end = 6.dp),
                    )
                }
            )
        },
        bottomBar = {
            Surface(
                tonalElevation = 3.dp,
                shadowElevation = 6.dp,
                color = MaterialTheme.colorScheme.surface,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedButton(
                        onClick = onPreviousQuestion,
                        enabled = quizState.currentIndex > 0,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("previous_question_button"),
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(Strings.previousQuestion(language))
                    }

                    if (!quizState.isMockTest && !isSubmitted) {
                        Button(
                            onClick = onSubmitAnswer,
                            enabled = selectedOption != null,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("submit_answer_button"),
                        ) {
                            Text(Strings.submitAnswer(language), fontWeight = FontWeight.Bold)
                        }
                    } else if (quizState.currentIndex < quizState.totalCount - 1) {
                        Button(
                            onClick = onNextQuestion,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("next_question_button"),
                        ) {
                            Text(Strings.nextQuestion(language), fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                    } else {
                        Button(
                            onClick = {
                                if (quizState.isMockTest) showSubmitMockConfirm = true else onFinishQuiz()
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("finish_quiz_button"),
                        ) {
                            Text(
                                text = if (quizState.isMockTest) Strings.submitTest(language) else Strings.finishQuiz(language),
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item {
                    val progressRatio = if (quizState.totalCount > 0) {
                        (quizState.currentIndex + 1).toFloat() / quizState.totalCount
                    } else 0f
                    AnimatedLinearProgress(progress = progressRatio)
                }

                // Metadata Header Card
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primaryContainer,
                            ) {
                                Text(
                                    text = "Ch ${currentQuestion.chapterId}: ${currentQuestion.chapterName(language)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                            BloomBadge(level = currentQuestion.bloom(), language = language)
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                            ) {
                                Text(
                                    text = "${currentQuestion.difficultyLevel.replaceFirstChar { it.uppercase() }} • ${currentQuestion.questionType.replaceFirstChar { it.uppercase() }}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }

                        if (currentQuestion.realLifeContext.isNotBlank() &&
                            !currentQuestion.realLifeContext.equals("General", ignoreCase = true)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Public,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(15.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "${Strings.contextLabel(language)}: ${currentQuestion.realLifeContext}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    )
                                }
                            }
                        }
                    }
                }

                // Question Text Card
                item {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = currentQuestion.questionText(language),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(18.dp),
                        )
                    }
                }

                // Options A, B, C, D
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf("A", "B", "C", "D").forEach { optKey ->
                            val isSelected = selectedOption == optKey
                            val isCorrectOpt = currentQuestion.correctAnswer.equals(optKey, ignoreCase = true)

                            val borderColor = when {
                                isSubmitted && isCorrectOpt -> EmeraldSuccess
                                isSubmitted && isSelected && !isCorrectOpt -> CoralError
                                isSelected -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.outlineVariant
                            }
                            val containerColor = when {
                                isSubmitted && isCorrectOpt -> EmeraldSuccess.copy(alpha = 0.13f)
                                isSubmitted && isSelected && !isCorrectOpt -> CoralError.copy(alpha = 0.12f)
                                isSelected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                                else -> MaterialTheme.colorScheme.surface
                            }

                            Surface(
                                onClick = { onSelectOption(optKey) },
                                enabled = !isSubmitted,
                                shape = MaterialTheme.shapes.medium,
                                color = containerColor,
                                border = BorderStroke(if (isSelected || (isSubmitted && isCorrectOpt)) 2.dp else 1.dp, borderColor),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                    .testTag("option_$optKey"),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(32.dp)
                                            .background(
                                                color = when {
                                                    isSubmitted && isCorrectOpt -> EmeraldSuccess
                                                    isSubmitted && isSelected && !isCorrectOpt -> CoralError
                                                    isSelected -> MaterialTheme.colorScheme.primary
                                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                                },
                                                shape = CircleShape,
                                            )
                                    ) {
                                        Text(
                                            text = optKey,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected || (isSubmitted && isCorrectOpt)) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }

                                    Text(
                                        text = currentQuestion.optionText(optKey, language),
                                        style = MaterialTheme.typography.bodyLarge,
                                        modifier = Modifier.weight(1f),
                                    )

                                    if (isSubmitted && isCorrectOpt) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = "Correct option",
                                            tint = EmeraldSuccess,
                                        )
                                    } else if (isSubmitted && isSelected && !isCorrectOpt) {
                                        Icon(
                                            imageVector = Icons.Rounded.Cancel,
                                            contentDescription = "Incorrect selection",
                                            tint = CoralError,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Feedback + Bilingual Scientific Explanation after submission (Practice modes)
                item {
                    AnimatedVisibility(visible = isSubmitted, enter = fadeIn()) {
                        val wasCorrect = selectedOption?.equals(currentQuestion.correctAnswer, ignoreCase = true) == true
                        val bannerColor = if (wasCorrect) EmeraldSuccess else CoralError
                        Card(
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(containerColor = bannerColor.copy(alpha = 0.09f)),
                            border = BorderStroke(1.5.dp, bannerColor.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("explanation_card"),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(
                                        imageVector = if (wasCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                                        contentDescription = null,
                                        tint = bannerColor,
                                    )
                                    Text(
                                        text = if (wasCorrect) {
                                            Strings.correctFeedback(language)
                                        } else {
                                            Strings.incorrectFeedback(currentQuestion.correctAnswer, language)
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = bannerColor,
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lightbulb,
                                        contentDescription = null,
                                        tint = AmberWarning,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(
                                        text = Strings.explanationTitle(language),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }

                                Text(
                                    text = currentQuestion.explanation(language),
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            }
                        }
                    }
                }

                if (quizState.isMockTest) {
                    item {
                        OutlinedButton(
                            onClick = { showSubmitMockConfirm = true },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("mock_submit_early_button"),
                        ) {
                            Text(Strings.submitTest(language))
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuizResultScreen(
    quizState: QuizUiState,
    language: AppLanguage,
    onToggleLanguage: () -> Unit,
    onRetryIncorrect: () -> Unit,
    onExitQuiz: () -> Unit,
    onBuildShareText: () -> String,
) {
    val context = LocalContext.current
    val hasIncorrect = quizState.correctCount < quizState.totalCount

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (language == AppLanguage.NE) "परीक्षा नतिजा" else "Quiz Results",
                        fontWeight = FontWeight.Bold,
                    )
                },
                actions = {
                    LanguageTogglePill(
                        language = language,
                        onClick = onToggleLanguage,
                        modifier = Modifier.padding(end = 8.dp),
                    )
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item {
                    val accent = when {
                        quizState.scorePercent >= 75 -> EmeraldSuccess
                        quizState.scorePercent >= 50 -> AmberWarning
                        else -> CoralError
                    }
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = if (language == AppLanguage.NE) quizState.titleNe else quizState.titleEn,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "${quizState.scorePercent}%",
                                style = MaterialTheme.typography.displaySmall,
                                fontWeight = FontWeight.Bold,
                                color = accent,
                            )
                            Text(
                                text = if (language == AppLanguage.NE) {
                                    "${quizState.correctCount} / ${quizState.totalCount} सही • समय: ${formatSeconds(quizState.elapsedSeconds)}"
                                } else {
                                    "${quizState.correctCount} / ${quizState.totalCount} Correct • Time: ${formatSeconds(quizState.elapsedSeconds)}"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                if (hasIncorrect) {
                                    Button(
                                        onClick = onRetryIncorrect,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("retry_incorrect_button"),
                                    ) {
                                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(Strings.retryIncorrect(language), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                                FilledTonalButton(
                                    onClick = {
                                        shareText(context, Strings.appTitle(language), onBuildShareText())
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f).testTag("share_quiz_result_button"),
                                ) {
                                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(Strings.shareResults(language), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }

                            OutlinedButton(
                                onClick = onExitQuiz,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("back_to_dashboard_button"),
                            ) {
                                Text(if (language == AppLanguage.NE) "ड्यासबोर्डमा फर्कनुहोस्" else "Back to Dashboard")
                            }
                        }
                    }
                }

                // Chapter-wise breakdown
                if (quizState.chapterBreakdown.size > 1) {
                    item {
                        Text(
                            text = if (language == AppLanguage.NE) "अध्यायगत नतिजा" else "Chapter-wise Breakdown",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    itemsIndexed(quizState.chapterBreakdown) { _, summary ->
                        val ch = CurriculumCatalog.getChapter(summary.chapterId)
                        val pct = if (summary.total > 0) ((summary.correct * 100f) / summary.total).toInt() else 0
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
                                        text = "Ch ${summary.chapterId}: ${ch?.title(language).orEmpty()}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Text(
                                        text = "${summary.correct}/${summary.total} ($pct%)",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                AnimatedLinearProgress(progress = pct / 100f)
                            }
                        }
                    }
                }

                // Detailed Answer Review
                item {
                    Text(
                        text = if (language == AppLanguage.NE) "सबै प्रश्न र व्याख्या समीक्षा" else "Answer Review & Explanations",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }

                itemsIndexed(quizState.questions, key = { _, q -> q.questionId }) { index, q ->
                    val chosen = quizState.selectedOptions[q.questionId]
                    val isRight = chosen?.equals(q.correctAnswer, ignoreCase = true) == true
                    val statusColor = if (isRight) EmeraldSuccess else CoralError

                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.4f)),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = if (isRight) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                                    contentDescription = null,
                                    tint = statusColor,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = "Q${index + 1} • Ch ${q.chapterId}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = statusColor,
                                )
                                Spacer(modifier = Modifier.weight(1f))
                                BloomBadge(level = q.bloom(), language = language)
                            }
                            Text(
                                text = q.questionText(language),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = if (language == AppLanguage.NE) {
                                    "तपाईंको उत्तर: ${chosen ?: "छुटाइएको"} • सही उत्तर: ${q.correctAnswer} (${q.optionText(q.correctAnswer, language)})"
                                } else {
                                    "Your answer: ${chosen ?: "Unanswered"} • Correct: ${q.correctAnswer} (${q.optionText(q.correctAnswer, language)})"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = statusColor,
                                fontWeight = FontWeight.Medium,
                            )
                            Text(
                                text = q.explanation(language),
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

private fun formatSeconds(totalSeconds: Int): String {
    val mins = totalSeconds / 60
    val secs = totalSeconds % 60
    return "%02d:%02d".format(mins, secs)
}
