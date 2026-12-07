package com.example.data.repository

import android.content.Context
import com.example.data.local.AppDatabase
import com.example.data.local.QuestionEntity
import com.example.data.local.toEntity
import com.example.data.preferences.UserPreferencesRepository
import com.example.model.QuestionJson
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

data class ContentPackStatus(
    val totalQuestions: Int,
    val chaptersLoaded: Int,
    val contentVersion: Int,
    val lastUpdatedMillis: Long,
    val isComplete: Boolean,
)

class QuestionSeeder(
    private val context: Context,
    private val database: AppDatabase,
    private val prefs: UserPreferencesRepository,
) {
    companion object {
        const val CURRENT_CONTENT_VERSION = 1
        const val EXPECTED_CHAPTER_COUNT = 19
        const val MIN_QUESTIONS_PER_CHAPTER = 40
    }

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val listType = Types.newParameterizedType(List::class.java, QuestionJson::class.java)
    private val adapter = moshi.adapter<List<QuestionJson>>(listType)

    suspend fun ensureSeeded(forceReload: Boolean = false): ContentPackStatus = withContext(Dispatchers.IO) {
        val currentSettings = prefs.settingsFlow.first()
        val existingCount = database.questionDao().getQuestionCount()

        if (!forceReload &&
            currentSettings.seededContentVersion >= CURRENT_CONTENT_VERSION &&
            existingCount >= EXPECTED_CHAPTER_COUNT * MIN_QUESTIONS_PER_CHAPTER
        ) {
            return@withContext buildStatus(existingCount, currentSettings.seededContentVersion, currentSettings.lastSyncTimestamp)
        }

        val allEntities = mutableListOf<QuestionEntity>()
        for (chapterId in 1..EXPECTED_CHAPTER_COUNT) {
            val fileName = "questions/ch%02d.json".format(chapterId)
            val jsonText = context.assets.open(fileName).bufferedReader().use { it.readText() }
            val parsed = adapter.fromJson(jsonText).orEmpty()
            allEntities.addAll(parsed.map { it.toEntity() })
        }

        if (allEntities.isNotEmpty()) {
            database.questionDao().insertAll(allEntities)
            val now = System.currentTimeMillis()
            prefs.markContentSeeded(CURRENT_CONTENT_VERSION, now)
            return@withContext buildStatus(allEntities.size, CURRENT_CONTENT_VERSION, now)
        }

        buildStatus(existingCount, currentSettings.seededContentVersion, currentSettings.lastSyncTimestamp)
    }

    private suspend fun buildStatus(
        totalCount: Int,
        version: Int,
        lastSync: Long,
    ): ContentPackStatus {
        var chaptersComplete = 0
        for (id in 1..EXPECTED_CHAPTER_COUNT) {
            if (database.questionDao().getChapterQuestionCount(id) >= MIN_QUESTIONS_PER_CHAPTER) {
                chaptersComplete++
            }
        }
        return ContentPackStatus(
            totalQuestions = totalCount,
            chaptersLoaded = chaptersComplete,
            contentVersion = version,
            lastUpdatedMillis = lastSync,
            isComplete = chaptersComplete == EXPECTED_CHAPTER_COUNT &&
                totalCount >= EXPECTED_CHAPTER_COUNT * MIN_QUESTIONS_PER_CHAPTER,
        )
    }
}
