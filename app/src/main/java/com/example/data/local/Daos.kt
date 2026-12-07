package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface QuestionDao {
    @Query("SELECT * FROM questions ORDER BY chapterId ASC, questionId ASC")
    fun observeAllQuestions(): Flow<List<QuestionEntity>>

    @Query("SELECT COUNT(*) FROM questions")
    suspend fun getQuestionCount(): Int

    @Query("SELECT COUNT(*) FROM questions WHERE chapterId = :chapterId")
    suspend fun getChapterQuestionCount(chapterId: Int): Int

    @Query("SELECT * FROM questions WHERE chapterId = :chapterId ORDER BY questionId ASC")
    suspend fun getQuestionsByChapter(chapterId: Int): List<QuestionEntity>

    @Query("SELECT * FROM questions WHERE chapterId = :chapterId AND bloomLevel = :bloomLevel ORDER BY questionId ASC")
    suspend fun getQuestionsByChapterAndBloom(chapterId: Int, bloomLevel: String): List<QuestionEntity>

    @Query("SELECT * FROM questions WHERE bloomLevel = :bloomLevel ORDER BY chapterId ASC, questionId ASC")
    suspend fun getQuestionsByBloom(bloomLevel: String): List<QuestionEntity>

    @Query("SELECT * FROM questions ORDER BY chapterId ASC, questionId ASC")
    suspend fun getAllQuestionsOnce(): List<QuestionEntity>

    @Query("SELECT * FROM questions WHERE questionId IN (:ids)")
    suspend fun getQuestionsByIds(ids: List<String>): List<QuestionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(questions: List<QuestionEntity>)
}

@Dao
interface ProgressDao {
    @Query("SELECT * FROM question_progress")
    fun observeAllProgress(): Flow<List<QuestionProgressEntity>>

    @Query("SELECT * FROM question_progress WHERE questionId = :questionId")
    suspend fun getProgress(questionId: String): QuestionProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(progress: QuestionProgressEntity)

    @Query("SELECT * FROM question_progress WHERE isBookmarked = 1 ORDER BY lastAttemptAt DESC")
    fun observeBookmarkedProgress(): Flow<List<QuestionProgressEntity>>

    @Query("SELECT * FROM question_progress WHERE lastAttemptCorrect = 0 ORDER BY lastAttemptAt DESC")
    fun observeIncorrectProgress(): Flow<List<QuestionProgressEntity>>

    @Query("DELETE FROM question_progress")
    suspend fun clearAllProgress()
}

@Dao
interface QuizSessionDao {
    @Query("SELECT * FROM quiz_sessions ORDER BY timestamp DESC")
    fun observeAllSessions(): Flow<List<QuizSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: QuizSessionEntity)

    @Query("DELETE FROM quiz_sessions")
    suspend fun clearAllSessions()
}

@Dao
interface DailyProgressDao {
    @Query("SELECT * FROM daily_progress WHERE dateKey = :dateKey")
    fun observeDailyProgress(dateKey: String): Flow<DailyProgressEntity?>

    @Query("SELECT * FROM daily_progress WHERE dateKey = :dateKey")
    suspend fun getDailyProgress(dateKey: String): DailyProgressEntity?

    @Query("SELECT * FROM daily_progress ORDER BY dateKey DESC LIMIT 14")
    fun observeRecentDailyProgress(): Flow<List<DailyProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyProgress(daily: DailyProgressEntity)

    @Query("DELETE FROM daily_progress")
    suspend fun clearAllDailyProgress()
}
