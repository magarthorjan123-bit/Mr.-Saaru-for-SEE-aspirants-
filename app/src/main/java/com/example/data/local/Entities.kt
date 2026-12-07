package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.model.AppLanguage
import com.example.model.BloomLevel
import com.example.model.QuestionJson

@Entity(
    tableName = "questions",
    indices = [
        Index(value = ["chapterId"]),
        Index(value = ["bloomLevel"]),
        Index(value = ["difficultyLevel"]),
    ]
)
data class QuestionEntity(
    @PrimaryKey val questionId: String,
    val chapterId: Int,
    val chapterNameNe: String,
    val chapterNameEn: String,
    val bloomLevel: String,
    val questionNe: String,
    val questionEn: String,
    val optionANe: String,
    val optionAEn: String,
    val optionBNe: String,
    val optionBEn: String,
    val optionCNe: String,
    val optionCEn: String,
    val optionDNe: String,
    val optionDEn: String,
    val correctAnswer: String,
    val explanationNe: String,
    val explanationEn: String,
    val questionType: String,
    val difficultyLevel: String,
    val realLifeContext: String,
    val sourceOrCurriculumReference: String,
) {
    fun bloom(): BloomLevel = BloomLevel.fromKey(bloomLevel)
    fun chapterName(lang: AppLanguage): String = if (lang == AppLanguage.NE) chapterNameNe else chapterNameEn
    fun questionText(lang: AppLanguage): String = if (lang == AppLanguage.NE) questionNe else questionEn
    fun explanation(lang: AppLanguage): String = if (lang == AppLanguage.NE) explanationNe else explanationEn

    fun optionText(optionKey: String, lang: AppLanguage): String = when (optionKey.uppercase()) {
        "A" -> if (lang == AppLanguage.NE) optionANe else optionAEn
        "B" -> if (lang == AppLanguage.NE) optionBNe else optionBEn
        "C" -> if (lang == AppLanguage.NE) optionCNe else optionCEn
        else -> if (lang == AppLanguage.NE) optionDNe else optionDEn
    }
}

fun QuestionJson.toEntity(): QuestionEntity = QuestionEntity(
    questionId = questionId,
    chapterId = chapterId,
    chapterNameNe = chapterNameNe,
    chapterNameEn = chapterNameEn,
    bloomLevel = bloomLevel.lowercase(),
    questionNe = questionNe,
    questionEn = questionEn,
    optionANe = optionANe,
    optionAEn = optionAEn,
    optionBNe = optionBNe,
    optionBEn = optionBEn,
    optionCNe = optionCNe,
    optionCEn = optionCEn,
    optionDNe = optionDNe,
    optionDEn = optionDEn,
    correctAnswer = correctAnswer.uppercase(),
    explanationNe = explanationNe,
    explanationEn = explanationEn,
    questionType = questionType,
    difficultyLevel = difficultyLevel.lowercase(),
    realLifeContext = realLifeContext,
    sourceOrCurriculumReference = sourceOrCurriculumReference,
)

@Entity(tableName = "question_progress")
data class QuestionProgressEntity(
    @PrimaryKey val questionId: String,
    val chapterId: Int,
    val bloomLevel: String,
    val isBookmarked: Boolean = false,
    val attempts: Int = 0,
    val correctAttempts: Int = 0,
    val lastAttemptCorrect: Boolean? = null,
    val lastSelectedOption: String? = null,
    val lastAttemptAt: Long = 0L,
)

@Entity(tableName = "quiz_sessions")
data class QuizSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val mode: String, // CHAPTER, BLOOM, RANDOM, MOCK_TEST, BOOKMARK_REVIEW, INCORRECT_REVIEW
    val chapterId: Int? = null,
    val bloomFilter: String? = null,
    val totalQuestions: Int,
    val correctCount: Int,
    val scorePercent: Int,
    val durationSeconds: Int,
    val timestamp: Long = System.currentTimeMillis(),
    val chapterBreakdownJson: String = "",
)

@Entity(tableName = "daily_progress")
data class DailyProgressEntity(
    @PrimaryKey val dateKey: String, // yyyy-MM-dd
    val questionsAttempted: Int = 0,
    val correctAnswers: Int = 0,
)
