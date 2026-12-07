package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.model.AppLanguage
import com.example.ui.MainViewModel
import com.example.ui.components.SeeTopAppBar
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.ChaptersScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PracticeHubScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.RevisionScreen
import com.example.ui.theme.SeeScienceTheme
import com.example.util.Strings

private object Routes {
    const val HOME = "home"
    const val CHAPTERS = "chapters"
    const val PRACTICE = "practice"
    const val ANALYTICS = "analytics"
    const val REVISION = "revision"
    const val QUIZ = "quiz"
}

private data class NavTab(
    val route: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val labelProvider: (AppLanguage) -> String,
    val testTag: String,
)

private val TopTabs = listOf(
    NavTab(Routes.HOME, Icons.Rounded.Home, Icons.Outlined.Home, Strings::navHome, "nav_home"),
    NavTab(Routes.CHAPTERS, Icons.Rounded.MenuBook, Icons.Outlined.MenuBook, Strings::navChapters, "nav_chapters"),
    NavTab(Routes.PRACTICE, Icons.Rounded.Quiz, Icons.Outlined.Quiz, Strings::navPractice, "nav_practice"),
    NavTab(Routes.ANALYTICS, Icons.Rounded.Analytics, Icons.Outlined.Analytics, Strings::navAnalytics, "nav_analytics"),
    NavTab(Routes.REVISION, Icons.Rounded.Bookmark, Icons.Outlined.BookmarkBorder, Strings::navRevision, "nav_revision"),
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: MainViewModel = viewModel()
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val useDarkTheme = settings.darkModeOverride ?: systemDark

            SeeScienceTheme(
                darkTheme = useDarkTheme,
                isNepali = settings.language == AppLanguage.NE,
            ) {
                SeeScienceApp(
                    viewModel = viewModel,
                    useDarkTheme = useDarkTheme,
                )
            }
        }
    }
}

@Composable
fun SeeScienceApp(
    viewModel: MainViewModel,
    useDarkTheme: Boolean,
) {
    val navController = rememberNavController()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val analytics by viewModel.analytics.collectAsStateWithLifecycle()
    val packStatus by viewModel.packStatus.collectAsStateWithLifecycle()
    val isSeeding by viewModel.isSeeding.collectAsStateWithLifecycle()
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val quizState by viewModel.quizState.collectAsStateWithLifecycle()
    val allQuestions by viewModel.allQuestions.collectAsStateWithLifecycle()
    val allProgress by viewModel.allProgress.collectAsStateWithLifecycle()
    val bannerMessage by viewModel.statusBannerMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(bannerMessage) {
        if (!bannerMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(bannerMessage!!)
            viewModel.clearBannerMessage()
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: Routes.HOME
    val showChrome = currentRoute != Routes.QUIZ

    val progressMap = remember(allProgress) { allProgress.associateBy { it.questionId } }
    val lang = settings.language

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun openQuizScreen() {
        navController.navigate(Routes.QUIZ) {
            launchSingleTop = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                if (showChrome) {
                    SeeTopAppBar(
                        title = Strings.appTitle(lang),
                        language = lang,
                        isOnline = isOnline,
                        isDarkTheme = useDarkTheme,
                        onToggleLanguage = viewModel::toggleLanguage,
                        onToggleTheme = { viewModel.setDarkMode(!useDarkTheme) },
                    )
                }
            },
            bottomBar = {
                if (showChrome && !useNavigationRail) {
                    NavigationBar {
                        TopTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.labelProvider(lang),
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.labelProvider(lang),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                                modifier = Modifier.testTag(tab.testTag),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (showChrome && useNavigationRail) {
                    NavigationRail(modifier = Modifier.fillMaxHeight()) {
                        TopTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.labelProvider(lang),
                                    )
                                },
                                label = { Text(tab.labelProvider(lang)) },
                                modifier = Modifier.testTag(tab.testTag),
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = Routes.HOME,
                    modifier = Modifier.fillMaxSize(),
                ) {
                    composable(Routes.HOME) {
                        HomeScreen(
                            settings = settings,
                            analytics = analytics,
                            packStatus = packStatus,
                            isSeeding = isSeeding,
                            onContinueLearning = { chapterId ->
                                viewModel.startChapterQuiz(chapterId, null, ::openQuizScreen)
                            },
                            onNavigateChapters = { navigateToTab(Routes.CHAPTERS) },
                            onNavigatePractice = { navigateToTab(Routes.PRACTICE) },
                            onNavigateAnalytics = { navigateToTab(Routes.ANALYTICS) },
                            onNavigateRevision = { navigateToTab(Routes.REVISION) },
                            onAdjustDailyGoal = viewModel::setDailyGoal,
                            onRefreshOfflinePack = viewModel::refreshOfflinePack,
                        )
                    }

                    composable(Routes.CHAPTERS) {
                        ChaptersScreen(
                            language = lang,
                            chapterStats = analytics.chapterStats,
                            onStartChapter = { chapterId, bloom ->
                                viewModel.startChapterQuiz(chapterId, bloom, ::openQuizScreen)
                            },
                        )
                    }

                    composable(Routes.PRACTICE) {
                        PracticeHubScreen(
                            language = lang,
                            bloomStats = analytics.bloomStats,
                            onStartBloomQuiz = { bloom, count ->
                                viewModel.startBloomQuiz(bloom, count, ::openQuizScreen)
                            },
                            onStartRandomQuiz = { count, chapterId ->
                                viewModel.startRandomQuiz(count, chapterId, ::openQuizScreen)
                            },
                            onStartMockTest = { count, mins ->
                                viewModel.startMockTest(count, mins, ::openQuizScreen)
                            },
                        )
                    }

                    composable(Routes.ANALYTICS) {
                        AnalyticsScreen(
                            language = lang,
                            analytics = analytics,
                            onPracticeChapterBloom = { chapterId, bloom ->
                                viewModel.startChapterQuiz(chapterId, bloom, ::openQuizScreen)
                            },
                            onBuildShareSummary = { viewModel.buildShareSummary(lang) },
                            onResetProgress = viewModel::resetAllProgress,
                        )
                    }

                    composable(Routes.REVISION) {
                        RevisionScreen(
                            language = lang,
                            allQuestions = allQuestions,
                            allProgress = allProgress,
                            onToggleBookmark = viewModel::toggleBookmark,
                            onPracticeBookmarked = { viewModel.startBookmarkedQuiz(::openQuizScreen) },
                            onPracticeIncorrect = { viewModel.startIncorrectReviewQuiz(::openQuizScreen) },
                            onPreviewQuestion = { q ->
                                viewModel.startSingleQuestionPreview(q, ::openQuizScreen)
                            },
                        )
                    }

                    composable(Routes.QUIZ) {
                        QuizScreen(
                            quizState = quizState,
                            language = lang,
                            progressMap = progressMap,
                            onToggleLanguage = viewModel::toggleLanguage,
                            onSelectOption = viewModel::selectOption,
                            onSubmitAnswer = viewModel::submitCurrentAnswer,
                            onNextQuestion = viewModel::nextQuestion,
                            onPreviousQuestion = viewModel::previousQuestion,
                            onJumpToQuestion = viewModel::goToQuestion,
                            onToggleBookmark = viewModel::toggleBookmark,
                            onFinishQuiz = viewModel::finishQuiz,
                            onRetryIncorrect = viewModel::retryIncorrectFromQuiz,
                            onExitQuiz = {
                                viewModel.exitQuiz()
                                navController.popBackStack()
                            },
                            onBuildShareText = { viewModel.buildShareSummary(lang) },
                        )
                    }
                }
            }
        }
    }
}
