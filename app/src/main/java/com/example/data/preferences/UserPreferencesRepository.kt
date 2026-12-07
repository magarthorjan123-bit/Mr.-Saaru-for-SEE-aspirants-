package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "see_science_prefs")

data class UserSettings(
    val language: AppLanguage = AppLanguage.EN,
    val darkModeOverride: Boolean? = null,
    val dailyGoal: Int = 20,
    val lastChapterId: Int = 1,
    val seededContentVersion: Int = 0,
    val lastSyncTimestamp: Long = 0L,
)

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val DARK_MODE_SET = booleanPreferencesKey("dark_mode_set")
        val DARK_MODE_VALUE = booleanPreferencesKey("dark_mode_value")
        val DAILY_GOAL = intPreferencesKey("daily_goal")
        val LAST_CHAPTER_ID = intPreferencesKey("last_chapter_id")
        val SEEDED_CONTENT_VERSION = intPreferencesKey("seeded_content_version")
        val LAST_SYNC_TIMESTAMP = longPreferencesKey("last_sync_timestamp")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        val langCode = prefs[Keys.LANGUAGE] ?: AppLanguage.EN.code
        val darkOverride = if (prefs[Keys.DARK_MODE_SET] == true) {
            prefs[Keys.DARK_MODE_VALUE] ?: false
        } else {
            null
        }
        UserSettings(
            language = if (langCode == AppLanguage.NE.code) AppLanguage.NE else AppLanguage.EN,
            darkModeOverride = darkOverride,
            dailyGoal = prefs[Keys.DAILY_GOAL] ?: 20,
            lastChapterId = prefs[Keys.LAST_CHAPTER_ID] ?: 1,
            seededContentVersion = prefs[Keys.SEEDED_CONTENT_VERSION] ?: 0,
            lastSyncTimestamp = prefs[Keys.LAST_SYNC_TIMESTAMP] ?: 0L,
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setDarkMode(enabled: Boolean?) {
        context.dataStore.edit { prefs ->
            if (enabled == null) {
                prefs[Keys.DARK_MODE_SET] = false
            } else {
                prefs[Keys.DARK_MODE_SET] = true
                prefs[Keys.DARK_MODE_VALUE] = enabled
            }
        }
    }

    suspend fun setLastChapterId(chapterId: Int) {
        context.dataStore.edit { it[Keys.LAST_CHAPTER_ID] = chapterId }
    }

    suspend fun setDailyGoal(goal: Int) {
        context.dataStore.edit { it[Keys.DAILY_GOAL] = goal.coerceIn(5, 100) }
    }

    suspend fun markContentSeeded(version: Int, timestamp: Long = System.currentTimeMillis()) {
        context.dataStore.edit {
            it[Keys.SEEDED_CONTENT_VERSION] = version
            it[Keys.LAST_SYNC_TIMESTAMP] = timestamp
        }
    }

    suspend fun resetLearningState() {
        context.dataStore.edit {
            it[Keys.LAST_CHAPTER_ID] = 1
        }
    }
}
