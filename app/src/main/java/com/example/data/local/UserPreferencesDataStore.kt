package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.userPrefsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "deutsch_a1_user_prefs",
)

data class UserStatsPreferences(
    val totalXp: Int = 0,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val bestArenaCombo: Int = 0,
    val lastStudyEpochDay: Long = -1L,
    val learnerName: String = "Learner",
    val dailyGoalXp: Int = 100,
    val ttsSpeechRate: Float = 0.95f,
)

class UserPreferencesDataStore(private val context: Context) {

    private object Keys {
        val TOTAL_XP = intPreferencesKey("total_xp")
        val CURRENT_STREAK = intPreferencesKey("current_streak")
        val BEST_STREAK = intPreferencesKey("best_streak")
        val BEST_ARENA_COMBO = intPreferencesKey("best_arena_combo")
        val LAST_STUDY_EPOCH_DAY = longPreferencesKey("last_study_epoch_day")
        val LEARNER_NAME = stringPreferencesKey("learner_name")
        val DAILY_GOAL_XP = intPreferencesKey("daily_goal_xp")
        val TTS_SPEECH_RATE = floatPreferencesKey("tts_speech_rate")
    }

    val userStatsFlow: Flow<UserStatsPreferences> = context.userPrefsDataStore.data.map { prefs ->
        val rawName = prefs[Keys.LEARNER_NAME]
        val normalizedName = if (rawName.isNullOrBlank() || rawName == "Lernender") "Learner" else rawName
        UserStatsPreferences(
            totalXp = prefs[Keys.TOTAL_XP] ?: 0,
            currentStreak = prefs[Keys.CURRENT_STREAK] ?: 0,
            bestStreak = prefs[Keys.BEST_STREAK] ?: 0,
            bestArenaCombo = prefs[Keys.BEST_ARENA_COMBO] ?: 0,
            lastStudyEpochDay = prefs[Keys.LAST_STUDY_EPOCH_DAY] ?: -1L,
            learnerName = normalizedName,
            dailyGoalXp = prefs[Keys.DAILY_GOAL_XP] ?: 100,
            ttsSpeechRate = prefs[Keys.TTS_SPEECH_RATE] ?: 0.95f,
        )
    }

    suspend fun recordLearningActivity(xpDelta: Int, comboAchieved: Int = 0) {
        val todayEpochDay = System.currentTimeMillis() / 86_400_000L
        context.userPrefsDataStore.edit { prefs ->
            val currentXp = prefs[Keys.TOTAL_XP] ?: 0
            prefs[Keys.TOTAL_XP] = (currentXp + xpDelta).coerceAtLeast(0)

            val lastDay = prefs[Keys.LAST_STUDY_EPOCH_DAY] ?: -1L
            val prevStreak = prefs[Keys.CURRENT_STREAK] ?: 0
            val newStreak = when {
                lastDay < 0L -> 1
                todayEpochDay == lastDay -> prevStreak.coerceAtLeast(1)
                todayEpochDay == lastDay + 1L -> prevStreak + 1
                else -> 1
            }
            prefs[Keys.CURRENT_STREAK] = newStreak
            prefs[Keys.LAST_STUDY_EPOCH_DAY] = todayEpochDay

            val prevBestStreak = prefs[Keys.BEST_STREAK] ?: 0
            if (newStreak > prevBestStreak) {
                prefs[Keys.BEST_STREAK] = newStreak
            }

            val prevBestCombo = prefs[Keys.BEST_ARENA_COMBO] ?: 0
            if (comboAchieved > prevBestCombo) {
                prefs[Keys.BEST_ARENA_COMBO] = comboAchieved
            }
        }
    }

    suspend fun updateProfileSettings(learnerName: String, dailyGoalXp: Int, ttsSpeechRate: Float) {
        context.userPrefsDataStore.edit { prefs ->
            prefs[Keys.LEARNER_NAME] = learnerName.trim().ifEmpty { "Learner" }
            prefs[Keys.DAILY_GOAL_XP] = dailyGoalXp.coerceIn(30, 500)
            prefs[Keys.TTS_SPEECH_RATE] = ttsSpeechRate.coerceIn(0.65f, 1.3f)
        }
    }

    suspend fun resetAll() {
        context.userPrefsDataStore.edit { prefs ->
            prefs.clear()
        }
    }
}
