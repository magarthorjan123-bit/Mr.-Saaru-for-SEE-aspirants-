package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.local.AppDatabase
import com.example.data.local.DailyProgressEntity
import com.example.data.local.QuestionEntity
import com.example.data.local.QuestionProgressEntity
import com.example.data.local.QuizSessionEntity
import com.example.data.preferences.UserPreferencesRepository
import com.example.model.AppLanguage
import com.example.model.BloomLevel
import com.example.model.ChapterInfo
import com.example.model.CurriculumCatalog
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ChapterStat(
    val chapter: ChapterInfo,
    val totalQuestions: Int,
    val attemptedUnique: Int,
    val masteredCount: Int,
    val totalAttempts: Int,
    val correctAttempts: Int,
    val accuracyPercent: Int,
    val progressPercent: Int,
)

data class BloomStat(
    val level: BloomLevel,
    val totalQuestions: Int,
    val attemptedUnique: Int,
    val totalAttempts: Int,
    val correctAttempts: Int,
    val accuracyPercent: Int,
)

data class StudyRecommendation(
    val chapterId: Int,
    val bloomLevel: BloomLevel?,
    val messageEn: String,
    val messageNe: String,
)

data class OverallAnalytics(
    val totalQuestions: Int = 760,
    val totalChapters: Int = 19,
    val attemptedUnique: Int = 0,
    val masteredUnique: Int = 0,
    val totalAttempts: Int = 0,
    val correctAttempts: Int = 0,
    val incorrectAttempts: Int = 0,
    val averageScorePercent: Int = 0,
    val overallProgressPercent: Int = 0,
    val todayAttempted: Int = 0,
    val todayCorrect: Int = 0,
    val chapterStats: List<ChapterStat> = emptyList(),
    val bloomStats: List<BloomStat> = emptyList(),
    val weakChapters: List<ChapterStat> = emptyList(),
    val strongChapters: List<ChapterStat> = emptyList(),
    val recommendations: List<StudyRecommendation> = emptyList(),
    val quizHistory: List<QuizSessionEntity> = emptyList(),
    val recentDailyProgress: List<DailyProgressEntity> = emptyList(),
    val bookmarkedCount: Int = 0,
    val incorrectCount: Int = 0,
)

class ScienceRepository(
    private val database: AppDatabase,
    private val prefs: UserPreferencesRepository,
) {
    private val questionDao = database.questionDao()
    private val progressDao = database.progressDao()
    private val sessionDao = database.quizSessionDao()
    private val dailyDao = database.dailyProgressDao()

    fun todayDateKey(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date())
    }

    val allQuestionsFlow: Flow<List<QuestionEntity>> = questionDao.observeAllQuestions()
    val allProgressFlow: Flow<List<QuestionProgressEntity>> = progressDao.observeAllProgress()

    val analyticsFlow: Flow<OverallAnalytics> = combine(
        questionDao.observeAllQuestions(),
        progressDao.observeAllProgress(),
        sessionDao.observeAllSessions(),
        dailyDao.observeRecentDailyProgress(),
    ) { questions, progressList, sessions, dailyList ->
        computeAnalytics(questions, progressList, sessions, dailyList)
    }

    private fun computeAnalytics(
        questions: List<QuestionEntity>,
        progressList: List<QuestionProgressEntity>,
        sessions: List<QuizSessionEntity>,
        dailyList: List<DailyProgressEntity>,
    ): OverallAnalytics {
        val progressById = progressList.associateBy { it.questionId }
        val questionsByChapter = questions.groupBy { it.chapterId }

        val chapterStats = CurriculumCatalog.chapters.map { chapter ->
            val chQuestions = questionsByChapter[chapter.id].orEmpty()
            val chProgress = chQuestions.mapNotNull { progressById[it.questionId] }
            val attemptedUnique = chProgress.count { it.attempts > 0 }
            val masteredCount = chProgress.count { it.lastAttemptCorrect == true }
            val attemptsSum = chProgress.sumOf { it.attempts }
            val correctSum = chProgress.sumOf { it.correctAttempts }
            val accuracy = if (attemptsSum > 0) ((correctSum * 100.0) / attemptsSum).toInt() else 0
            val progressPct = if (chQuestions.isNotEmpty()) ((masteredCount * 100.0) / chQuestions.size).toInt() else 0

            ChapterStat(
                chapter = chapter,
                totalQuestions = chQuestions.size,
                attemptedUnique = attemptedUnique,
                masteredCount = masteredCount,
                totalAttempts = attemptsSum,
                correctAttempts = correctSum,
                accuracyPercent = accuracy,
                progressPercent = progressPct,
            )
        }

        val questionsByBloom = questions.groupBy { it.bloom() }
        val bloomStats = BloomLevel.entries.map { level ->
            val bQuestions = questionsByBloom[level].orEmpty()
            val bProgress = bQuestions.mapNotNull { progressById[it.questionId] }
            val attemptedUnique = bProgress.count { it.attempts > 0 }
            val attemptsSum = bProgress.sumOf { it.attempts }
            val correctSum = bProgress.sumOf { it.correctAttempts }
            val accuracy = if (attemptsSum > 0) ((correctSum * 100.0) / attemptsSum).toInt() else 0
            BloomStat(
                level = level,
                totalQuestions = bQuestions.size,
                attemptedUnique = attemptedUnique,
                totalAttempts = attemptsSum,
                correctAttempts = correctSum,
                accuracyPercent = accuracy,
            )
        }

        val attemptedUnique = progressList.count { it.attempts > 0 }
        val masteredUnique = progressList.count { it.lastAttemptCorrect == true }
        val totalAttempts = progressList.sumOf { it.attempts }
        val correctAttempts = progressList.sumOf { it.correctAttempts }
        val incorrectAttempts = (totalAttempts - correctAttempts).coerceAtLeast(0)
        val avgScore = if (totalAttempts > 0) ((correctAttempts * 100.0) / totalAttempts).toInt() else 0
        val totalQ = questions.size
        val overallProgress = if (totalQ > 0) ((attemptedUnique * 100.0) / totalQ).toInt() else 0

        val todayKey = todayDateKey()
        val todayEntry = dailyList.firstOrNull { it.dateKey == todayKey }

        val weakChapters = chapterStats
            .filter { it.totalAttempts >= 3 && it.accuracyPercent < 60 }
            .sortedBy { it.accuracyPercent }

        val strongChapters = chapterStats
            .filter { it.totalAttempts >= 3 && it.accuracyPercent >= 75 }
            .sortedByDescending { it.accuracyPercent }

        val recommendations = buildRecommendations(questions, progressById, chapterStats, bloomStats)

        val bookmarkedCount = progressList.count { it.isBookmarked }
        val incorrectCount = progressList.count { it.lastAttemptCorrect == false }

        return OverallAnalytics(
            totalQuestions = totalQ,
            totalChapters = CurriculumCatalog.chapters.size,
            attemptedUnique = attemptedUnique,
            masteredUnique = masteredUnique,
            totalAttempts = totalAttempts,
            correctAttempts = correctAttempts,
            incorrectAttempts = incorrectAttempts,
            averageScorePercent = avgScore,
            overallProgressPercent = overallProgress,
            todayAttempted = todayEntry?.questionsAttempted ?: 0,
            todayCorrect = todayEntry?.correctAnswers ?: 0,
            chapterStats = chapterStats,
            bloomStats = bloomStats,
            weakChapters = weakChapters,
            strongChapters = strongChapters,
            recommendations = recommendations,
            quizHistory = sessions,
            recentDailyProgress = dailyList,
            bookmarkedCount = bookmarkedCount,
            incorrectCount = incorrectCount,
        )
    }

    private fun buildRecommendations(
        questions: List<QuestionEntity>,
        progressById: Map<String, QuestionProgressEntity>,
        chapterStats: List<ChapterStat>,
        bloomStats: List<BloomStat>,
    ): List<StudyRecommendation> {
        val recs = mutableListOf<StudyRecommendation>()
        val progressWithChapterBloom = questions.mapNotNull { q ->
            val p = progressById[q.questionId]
            if (p != null && p.attempts > 0) q to p else null
        }

        // Find weakest (chapter, bloom) pair with >= 2 attempts and < 65% accuracy
        val grouped = progressWithChapterBloom.groupBy { it.first.chapterId to it.first.bloom() }
        val weakestPairs = grouped.mapNotNull { (key, pairs) ->
            val attempts = pairs.sumOf { it.second.attempts }
            val correct = pairs.sumOf { it.second.correctAttempts }
            val acc = if (attempts > 0) (correct * 100.0) / attempts else 100.0
            if (attempts >= 2 && acc < 65.0) Triple(key.first, key.second, acc) else null
        }.sortedBy { it.third }

        weakestPairs.take(3).forEach { (chapterId, bloom, _) ->
            val ch = CurriculumCatalog.getChapter(chapterId)
            if (ch != null) {
                recs.add(
                    StudyRecommendation(
                        chapterId = chapterId,
                        bloomLevel = bloom,
                        messageEn = "You need more practice in ${bloom.shortLabel(AppLanguage.EN)}-level questions in Chapter ${ch.id}: ${ch.titleEn}.",
                        messageNe = "तपाईंले अध्याय ${ch.id} (${ch.titleNe}) का ${bloom.shortLabel(AppLanguage.NE)} तहका प्रश्नहरूमा थप अभ्यास गर्न आवश्यक छ।",
                    )
                )
            }
        }

        if (recs.isEmpty()) {
            val unattemptedChapter = chapterStats.firstOrNull { it.attemptedUnique == 0 }
            if (unattemptedChapter != null) {
                val ch = unattemptedChapter.chapter
                recs.add(
                    StudyRecommendation(
                        chapterId = ch.id,
                        bloomLevel = null,
                        messageEn = "Start exploring Chapter ${ch.id}: ${ch.titleEn} (${unattemptedChapter.totalQuestions} MCQs waiting).",
                        messageNe = "अध्याय ${ch.id}: ${ch.titleNe} अभ्यास गर्न सुरु गर्नुहोस् (${unattemptedChapter.totalQuestions} प्रश्नहरू उपलब्ध छन्)।",
                    )
                )
            } else {
                val weakestBloom = bloomStats.filter { it.totalAttempts > 0 }.minByOrNull { it.accuracyPercent }
                if (weakestBloom != null) {
                    recs.add(
                        StudyRecommendation(
                            chapterId = 1,
                            bloomLevel = weakestBloom.level,
                            messageEn = "Sharpen your ${weakestBloom.level.labelEn} skills across all 19 chapters.",
                            messageNe = "सबै १९ अध्यायमा ${weakestBloom.level.labelNe} सीप अझ सुदृढ बनाउनुहोस्।",
                        )
                    )
                }
            }
        }
        return recs
    }

    suspend fun getChapterQuestions(chapterId: Int, bloomLevel: BloomLevel? = null): List<QuestionEntity> {
        return if (bloomLevel == null) {
            questionDao.getQuestionsByChapter(chapterId)
        } else {
            questionDao.getQuestionsByChapterAndBloom(chapterId, bloomLevel.key)
        }
    }

    suspend fun getBloomQuestions(bloomLevel: BloomLevel, limit: Int? = null): List<QuestionEntity> {
        val all = questionDao.getQuestionsByBloom(bloomLevel.key).shuffled()
        return if (limit != null) all.take(limit) else all
    }

    suspend fun getRandomQuizQuestions(count: Int, chapterId: Int? = null): List<QuestionEntity> {
        val pool = if (chapterId != null) {
            questionDao.getQuestionsByChapter(chapterId)
        } else {
            questionDao.getAllQuestionsOnce()
        }
        return pool.shuffled().distinctBy { it.questionId }.take(count)
    }

    suspend fun getMockTestQuestions(totalCount: Int = 50): List<QuestionEntity> {
        // Balanced stratified draw across all 19 chapters
        val perChapterBase = (totalCount / 19).coerceAtLeast(1)
        val selected = mutableListOf<QuestionEntity>()
        val remainingPool = mutableListOf<QuestionEntity>()

        for (chapterId in 1..19) {
            val chQuestions = questionDao.getQuestionsByChapter(chapterId).shuffled()
            selected.addAll(chQuestions.take(perChapterBase))
            remainingPool.addAll(chQuestions.drop(perChapterBase))
        }

        if (selected.size < totalCount) {
            selected.addAll(remainingPool.shuffled().take(totalCount - selected.size))
        }
        return selected.distinctBy { it.questionId }.take(totalCount).shuffled()
    }

    suspend fun getBookmarkedQuestions(): List<QuestionEntity> {
        val allProgress = database.progressDao().getBookmarkedIdsOnce()
        return if (allProgress.isEmpty()) emptyList() else questionDao.getQuestionsByIds(allProgress)
    }

    suspend fun getIncorrectQuestions(): List<QuestionEntity> {
        val incorrectIds = database.progressDao().getIncorrectIdsOnce()
        return if (incorrectIds.isEmpty()) emptyList() else questionDao.getQuestionsByIds(incorrectIds)
    }

    suspend fun toggleBookmark(question: QuestionEntity) {
        val existing = progressDao.getProgress(question.questionId)
        val updated = if (existing == null) {
            QuestionProgressEntity(
                questionId = question.questionId,
                chapterId = question.chapterId,
                bloomLevel = question.bloomLevel,
                isBookmarked = true,
            )
        } else {
            existing.copy(isBookmarked = !existing.isBookmarked)
        }
        progressDao.upsertProgress(updated)
    }

    suspend fun recordAnswer(question: QuestionEntity, selectedOption: String): Boolean {
        val isCorrect = selectedOption.equals(question.correctAnswer, ignoreCase = true)
        val now = System.currentTimeMillis()
        val todayKey = todayDateKey()

        database.withTransaction {
            val existing = progressDao.getProgress(question.questionId)
            val updated = if (existing == null) {
                QuestionProgressEntity(
                    questionId = question.questionId,
                    chapterId = question.chapterId,
                    bloomLevel = question.bloomLevel,
                    isBookmarked = false,
                    attempts = 1,
                    correctAttempts = if (isCorrect) 1 else 0,
                    lastAttemptCorrect = isCorrect,
                    lastSelectedOption = selectedOption.uppercase(),
                    lastAttemptAt = now,
                )
            } else {
                existing.copy(
                    attempts = existing.attempts + 1,
                    correctAttempts = existing.correctAttempts + if (isCorrect) 1 else 0,
                    lastAttemptCorrect = isCorrect,
                    lastSelectedOption = selectedOption.uppercase(),
                    lastAttemptAt = now,
                )
            }
            progressDao.upsertProgress(updated)

            val daily = dailyDao.getDailyProgress(todayKey)
            val updatedDaily = if (daily == null) {
                DailyProgressEntity(
                    dateKey = todayKey,
                    questionsAttempted = 1,
                    correctAnswers = if (isCorrect) 1 else 0,
                )
            } else {
                daily.copy(
                    questionsAttempted = daily.questionsAttempted + 1,
                    correctAnswers = daily.correctAnswers + if (isCorrect) 1 else 0,
                )
            }
            dailyDao.upsertDailyProgress(updatedDaily)
        }
        prefs.setLastChapterId(question.chapterId)
        return isCorrect
    }

    suspend fun saveQuizSession(session: QuizSessionEntity) {
        sessionDao.insertSession(session)
    }

    suspend fun resetAllProgress() {
        database.withTransaction {
            progressDao.clearAllProgress()
            sessionDao.clearAllSessions()
            dailyDao.clearAllDailyProgress()
        }
        prefs.resetLearningState()
    }
}

private suspend fun com.example.data.local.ProgressDao.getBookmarkedIdsOnce(): List<String> {
    return observeBookmarkedProgress().firstOrNull().orEmpty().map { it.questionId }
}

private suspend fun com.example.data.local.ProgressDao.getIncorrectIdsOnce(): List<String> {
    return observeIncorrectProgress().firstOrNull().orEmpty().map { it.questionId }
}
