package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.QuestionEntity
import com.example.data.local.QuestionProgressEntity
import com.example.data.local.QuizSessionEntity
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.preferences.UserSettings
import com.example.data.repository.ContentPackStatus
import com.example.data.repository.OverallAnalytics
import com.example.data.repository.QuestionSeeder
import com.example.data.repository.ScienceRepository
import com.example.model.AppLanguage
import com.example.model.BloomLevel
import com.example.model.CurriculumCatalog
import com.example.util.NetworkMonitor
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class QuizMode(val key: String, val labelEn: String, val labelNe: String) {
    CHAPTER("CHAPTER", "Chapter Practice", "अध्याय अभ्यास"),
    BLOOM("BLOOM", "Bloom's Level Practice", "ब्लूम तह अभ्यास"),
    RANDOM("RANDOM", "Random Quiz", "अनियमित क्विज"),
    MOCK_TEST("MOCK_TEST", "SEE Full Mock Test", "SEE नमुना परीक्षा"),
    BOOKMARK_REVIEW("BOOKMARK_REVIEW", "Bookmarked Revision", "बुकमार्क समीक्षा"),
    INCORRECT_REVIEW("INCORRECT_REVIEW", "Incorrect Questions", "गलत प्रश्न अभ्यास");

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.NE) labelNe else labelEn
}

data class ChapterScoreSummary(
    val chapterId: Int,
    val total: Int,
    val correct: Int,
)

data class QuizUiState(
    val isActive: Boolean = false,
    val mode: QuizMode = QuizMode.CHAPTER,
    val chapterId: Int? = null,
    val bloomFilter: BloomLevel? = null,
    val titleEn: String = "",
    val titleNe: String = "",
    val questions: List<QuestionEntity> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOptions: Map<String, String> = emptyMap(),
    val submittedIds: Set<String> = emptySet(),
    val isMockTest: Boolean = false,
    val mockDurationSeconds: Int = 0,
    val remainingSeconds: Int = 0,
    val elapsedSeconds: Int = 0,
    val isFinished: Boolean = false,
    val chapterBreakdown: List<ChapterScoreSummary> = emptyList(),
) {
    val currentQuestion: QuestionEntity? get() = questions.getOrNull(currentIndex)
    val totalCount: Int get() = questions.size
    val answeredCount: Int get() = selectedOptions.size
    val correctCount: Int
        get() = questions.count { q ->
            selectedOptions[q.questionId]?.equals(q.correctAnswer, ignoreCase = true) == true
        }
    val scorePercent: Int
        get() = if (questions.isEmpty()) 0 else ((correctCount * 100.0) / questions.size).toInt()
}

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getInstance(application)
    private val prefs = UserPreferencesRepository(application)
    private val seeder = QuestionSeeder(application, database, prefs)
    private val repository = ScienceRepository(database, prefs)
    private val networkMonitor = NetworkMonitor(application)

    val settings: StateFlow<UserSettings> = prefs.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UserSettings()
    )

    val analytics: StateFlow<OverallAnalytics> = repository.analyticsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = OverallAnalytics()
    )

    val allQuestions: StateFlow<List<QuestionEntity>> = repository.allQuestionsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allProgress: StateFlow<List<QuestionProgressEntity>> = repository.allProgressFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val isOnline: StateFlow<Boolean> = networkMonitor.isOnlineFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )

    private val _packStatus = MutableStateFlow(
        ContentPackStatus(0, 0, 0, 0L, isComplete = false)
    )
    val packStatus: StateFlow<ContentPackStatus> = _packStatus.asStateFlow()

    private val _isSeeding = MutableStateFlow(true)
    val isSeeding: StateFlow<Boolean> = _isSeeding.asStateFlow()

    private val _quizState = MutableStateFlow(QuizUiState())
    val quizState: StateFlow<QuizUiState> = _quizState.asStateFlow()

    private val _statusBannerMessage = MutableStateFlow<String?>(null)
    val statusBannerMessage: StateFlow<String?> = _statusBannerMessage.asStateFlow()

    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            _isSeeding.value = true
            _packStatus.value = seeder.ensureSeeded(forceReload = false)
            _isSeeding.value = false
        }
    }

    fun toggleLanguage() {
        viewModelScope.launch {
            prefs.setLanguage(settings.value.language.toggled())
        }
    }

    fun setDarkMode(dark: Boolean?) {
        viewModelScope.launch {
            prefs.setDarkMode(dark)
        }
    }

    fun setDailyGoal(goal: Int) {
        viewModelScope.launch {
            prefs.setDailyGoal(goal)
        }
    }

    fun refreshOfflinePack() {
        viewModelScope.launch {
            _isSeeding.value = true
            val status = seeder.ensureSeeded(forceReload = true)
            _packStatus.value = status
            _isSeeding.value = false
            val lang = settings.value.language
            _statusBannerMessage.value = if (lang == AppLanguage.NE) {
                "अफलाइन प्याक अद्यावधिक भयो: ${status.chaptersLoaded}/१९ अध्याय (${status.totalQuestions} प्रश्न)"
            } else {
                "Offline pack verified: ${status.chaptersLoaded}/19 chapters (${status.totalQuestions} MCQs)"
            }
        }
    }

    fun clearBannerMessage() {
        _statusBannerMessage.value = null
    }

    fun toggleBookmark(question: QuestionEntity) {
        viewModelScope.launch {
            repository.toggleBookmark(question)
        }
    }

    fun startChapterQuiz(chapterId: Int, bloomLevel: BloomLevel? = null, onStarted: () -> Unit) {
        viewModelScope.launch {
            val questions = repository.getChapterQuestions(chapterId, bloomLevel)
            if (questions.isEmpty()) return@launch
            val chapter = CurriculumCatalog.getChapter(chapterId)
            val bloomSuffixEn = bloomLevel?.let { " • ${it.shortEn}" } ?: ""
            val bloomSuffixNe = bloomLevel?.let { " • ${it.shortNe}" } ?: ""
            launchQuiz(
                mode = QuizMode.CHAPTER,
                chapterId = chapterId,
                bloomFilter = bloomLevel,
                titleEn = "Ch $chapterId: ${chapter?.titleEn.orEmpty()}$bloomSuffixEn",
                titleNe = "अध्याय $chapterId: ${chapter?.titleNe.orEmpty()}$bloomSuffixNe",
                questions = questions,
                isMock = false,
                durationSeconds = 0,
            )
            onStarted()
        }
    }

    fun startBloomQuiz(bloomLevel: BloomLevel, count: Int = 20, onStarted: () -> Unit) {
        viewModelScope.launch {
            val questions = repository.getBloomQuestions(bloomLevel, limit = count)
            if (questions.isEmpty()) return@launch
            launchQuiz(
                mode = QuizMode.BLOOM,
                chapterId = null,
                bloomFilter = bloomLevel,
                titleEn = "${bloomLevel.labelEn} Practice",
                titleNe = "${bloomLevel.labelNe} अभ्यास",
                questions = questions,
                isMock = false,
                durationSeconds = 0,
            )
            onStarted()
        }
    }

    fun startRandomQuiz(count: Int, chapterId: Int? = null, onStarted: () -> Unit) {
        viewModelScope.launch {
            val questions = repository.getRandomQuizQuestions(count, chapterId)
            if (questions.isEmpty()) return@launch
            val ch = chapterId?.let { CurriculumCatalog.getChapter(it) }
            launchQuiz(
                mode = QuizMode.RANDOM,
                chapterId = chapterId,
                bloomFilter = null,
                titleEn = if (ch != null) "Random Quiz • Ch ${ch.id}" else "Random Mixed Quiz ($count)",
                titleNe = if (ch != null) "अनियमित क्विज • अध्याय ${ch.id}" else "अनियमित मिश्रित क्विज ($count)",
                questions = questions,
                isMock = false,
                durationSeconds = 0,
            )
            onStarted()
        }
    }

    fun startMockTest(questionCount: Int, durationMinutes: Int, onStarted: () -> Unit) {
        viewModelScope.launch {
            val questions = repository.getMockTestQuestions(questionCount)
            if (questions.isEmpty()) return@launch
            val totalSeconds = durationMinutes * 60
            launchQuiz(
                mode = QuizMode.MOCK_TEST,
                chapterId = null,
                bloomFilter = null,
                titleEn = "Full SEE Mock Test ($questionCount Qs)",
                titleNe = "पूर्ण SEE नमुना परीक्षा ($questionCount प्रश्न)",
                questions = questions,
                isMock = true,
                durationSeconds = totalSeconds,
            )
            onStarted()
        }
    }

    fun startBookmarkedQuiz(onStarted: () -> Unit) {
        viewModelScope.launch {
            val questions = repository.getBookmarkedQuestions()
            if (questions.isEmpty()) return@launch
            launchQuiz(
                mode = QuizMode.BOOKMARK_REVIEW,
                chapterId = null,
                bloomFilter = null,
                titleEn = "Bookmarked Questions (${questions.size})",
                titleNe = "बुकमार्क गरिएका प्रश्नहरू (${questions.size})",
                questions = questions,
                isMock = false,
                durationSeconds = 0,
            )
            onStarted()
        }
    }

    fun startIncorrectReviewQuiz(onStarted: () -> Unit) {
        viewModelScope.launch {
            val questions = repository.getIncorrectQuestions()
            if (questions.isEmpty()) return@launch
            launchQuiz(
                mode = QuizMode.INCORRECT_REVIEW,
                chapterId = null,
                bloomFilter = null,
                titleEn = "Incorrect Questions Retry (${questions.size})",
                titleNe = "गलत प्रश्नहरूको पुनः अभ्यास (${questions.size})",
                questions = questions,
                isMock = false,
                durationSeconds = 0,
            )
            onStarted()
        }
    }

    fun startSingleQuestionPreview(question: QuestionEntity, onStarted: () -> Unit) {
        launchQuiz(
            mode = QuizMode.CHAPTER,
            chapterId = question.chapterId,
            bloomFilter = question.bloom(),
            titleEn = "Ch ${question.chapterId}: ${question.chapterNameEn}",
            titleNe = "अध्याय ${question.chapterId}: ${question.chapterNameNe}",
            questions = listOf(question),
            isMock = false,
            durationSeconds = 0,
        )
        onStarted()
    }

    private fun launchQuiz(
        mode: QuizMode,
        chapterId: Int?,
        bloomFilter: BloomLevel?,
        titleEn: String,
        titleNe: String,
        questions: List<QuestionEntity>,
        isMock: Boolean,
        durationSeconds: Int,
    ) {
        timerJob?.cancel()
        _quizState.value = QuizUiState(
            isActive = true,
            mode = mode,
            chapterId = chapterId,
            bloomFilter = bloomFilter,
            titleEn = titleEn,
            titleNe = titleNe,
            questions = questions,
            currentIndex = 0,
            selectedOptions = emptyMap(),
            submittedIds = emptySet(),
            isMockTest = isMock,
            mockDurationSeconds = durationSeconds,
            remainingSeconds = durationSeconds,
            elapsedSeconds = 0,
            isFinished = false,
        )
        startTimer(isMock)
    }

    private fun startTimer(isMock: Boolean) {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val state = _quizState.value
                if (!state.isActive || state.isFinished) break
                if (isMock) {
                    val nextRem = (state.remainingSeconds - 1).coerceAtLeast(0)
                    _quizState.update {
                        it.copy(
                            remainingSeconds = nextRem,
                            elapsedSeconds = it.elapsedSeconds + 1,
                        )
                    }
                    if (nextRem == 0) {
                        finishQuiz()
                        break
                    }
                } else {
                    _quizState.update { it.copy(elapsedSeconds = it.elapsedSeconds + 1) }
                }
            }
        }
    }

    fun selectOption(optionKey: String) {
        val state = _quizState.value
        val current = state.currentQuestion ?: return
        // In immediate-feedback mode, lock selection once submitted
        if (!state.isMockTest && current.questionId in state.submittedIds) return
        _quizState.update {
            it.copy(selectedOptions = it.selectedOptions + (current.questionId to optionKey))
        }
    }

    fun submitCurrentAnswer() {
        val state = _quizState.value
        val current = state.currentQuestion ?: return
        val selected = state.selectedOptions[current.questionId] ?: return
        if (current.questionId in state.submittedIds) return

        _quizState.update {
            it.copy(submittedIds = it.submittedIds + current.questionId)
        }
        viewModelScope.launch {
            repository.recordAnswer(current, selected)
        }
    }

    fun goToQuestion(index: Int) {
        val state = _quizState.value
        if (index in state.questions.indices) {
            _quizState.update { it.copy(currentIndex = index) }
        }
    }

    fun nextQuestion() {
        val state = _quizState.value
        if (state.currentIndex < state.questions.lastIndex) {
            _quizState.update { it.copy(currentIndex = it.currentIndex + 1) }
        }
    }

    fun previousQuestion() {
        val state = _quizState.value
        if (state.currentIndex > 0) {
            _quizState.update { it.copy(currentIndex = it.currentIndex - 1) }
        }
    }

    fun finishQuiz() {
        val state = _quizState.value
        if (!state.isActive || state.isFinished) return
        timerJob?.cancel()

        viewModelScope.launch {
            // For Mock Test mode, record all answered questions upon completion
            if (state.isMockTest) {
                state.questions.forEach { q ->
                    val chosen = state.selectedOptions[q.questionId]
                    if (chosen != null) {
                        repository.recordAnswer(q, chosen)
                    }
                }
            } else {
                // Record any unsubmitted selected answers if user finishes directly
                state.questions.forEach { q ->
                    val chosen = state.selectedOptions[q.questionId]
                    if (chosen != null && q.questionId !in state.submittedIds) {
                        repository.recordAnswer(q, chosen)
                    }
                }
            }

            val breakdown = state.questions
                .groupBy { it.chapterId }
                .entries
                .sortedBy { it.key }
                .map { (chId, qs) ->
                    val correct = qs.count { q ->
                        state.selectedOptions[q.questionId]?.equals(q.correctAnswer, ignoreCase = true) == true
                    }
                    ChapterScoreSummary(chapterId = chId, total = qs.size, correct = correct)
                }

            val breakdownString = breakdown.joinToString(",") { "${it.chapterId}:${it.correct}/${it.total}" }
            val finalCorrect = state.correctCount
            val finalTotal = state.totalCount
            val pct = if (finalTotal > 0) ((finalCorrect * 100.0) / finalTotal).toInt() else 0

            repository.saveQuizSession(
                QuizSessionEntity(
                    mode = state.mode.key,
                    chapterId = state.chapterId,
                    bloomFilter = state.bloomFilter?.key,
                    totalQuestions = finalTotal,
                    correctCount = finalCorrect,
                    scorePercent = pct,
                    durationSeconds = state.elapsedSeconds,
                    chapterBreakdownJson = breakdownString,
                )
            )

            _quizState.update {
                it.copy(
                    isFinished = true,
                    submittedIds = it.questions.map { q -> q.questionId }.toSet(),
                    chapterBreakdown = breakdown,
                )
            }
        }
    }

    fun retryIncorrectFromQuiz() {
        val state = _quizState.value
        val incorrect = state.questions.filter { q ->
            val sel = state.selectedOptions[q.questionId]
            sel == null || !sel.equals(q.correctAnswer, ignoreCase = true)
        }
        if (incorrect.isEmpty()) return
        launchQuiz(
            mode = QuizMode.INCORRECT_REVIEW,
            chapterId = state.chapterId,
            bloomFilter = state.bloomFilter,
            titleEn = "Retry Incorrect (${incorrect.size} Qs)",
            titleNe = "गलत प्रश्न पुनः अभ्यास (${incorrect.size} प्रश्न)",
            questions = incorrect,
            isMock = false,
            durationSeconds = 0,
        )
    }

    fun exitQuiz() {
        timerJob?.cancel()
        _quizState.value = QuizUiState()
    }

    fun resetAllProgress() {
        viewModelScope.launch {
            repository.resetAllProgress()
            val lang = settings.value.language
            _statusBannerMessage.value = if (lang == AppLanguage.NE) {
                "सबै सिकाइ प्रगति रिसेट गरियो।"
            } else {
                "All learning progress has been reset."
            }
        }
    }

    fun buildShareSummary(lang: AppLanguage): String {
        val q = _quizState.value
        if (q.isActive && q.isFinished) {
            val title = if (lang == AppLanguage.NE) q.titleNe else q.titleEn
            val lines = buildString {
                appendLine(if (lang == AppLanguage.NE) "SEE विज्ञान मास्टर - परीक्षा नतिजा" else "SEE Science Master - Quiz Result")
                appendLine(title)
                appendLine(
                    if (lang == AppLanguage.NE) {
                        "अङ्क: ${q.correctCount}/${q.totalCount} (${q.scorePercent}%)"
                    } else {
                        "Score: ${q.correctCount}/${q.totalCount} (${q.scorePercent}%)"
                    }
                )
                if (q.chapterBreakdown.isNotEmpty()) {
                    appendLine()
                    appendLine(if (lang == AppLanguage.NE) "अध्यायगत विवरण:" else "Chapter-wise Breakdown:")
                    q.chapterBreakdown.forEach { ch ->
                        val chInfo = CurriculumCatalog.getChapter(ch.chapterId)
                        val chName = chInfo?.title(lang) ?: "Ch ${ch.chapterId}"
                        appendLine("- Ch ${ch.chapterId} ($chName): ${ch.correct}/${ch.total}")
                    }
                }
            }
            return lines
        }

        val a = analytics.value
        return if (lang == AppLanguage.NE) {
            "SEE विज्ञान मास्टर प्रगति: प्रयास ${a.totalAttempts}, सही ${a.correctAttempts}, औसत ${a.averageScorePercent}%, समग्र प्रगति ${a.overallProgressPercent}% (${a.attemptedUnique}/${a.totalQuestions} प्रश्न)।"
        } else {
            "SEE Science Master Progress: Attempted ${a.totalAttempts}, Correct ${a.correctAttempts}, Avg Score ${a.averageScorePercent}%, Overall Mastery ${a.overallProgressPercent}% (${a.attemptedUnique}/${a.totalQuestions} MCQs)."
        }
    }
}
