package com.example.love.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "love_settings")

data class NotificationPrefs(
    val rituals: Boolean = true,
    val dailyQuestion: Boolean = true,
    val dates: Boolean = true,
    val news: Boolean = false
)

data class ProfilePrefs(
    val displayName: String = "",
    val about: String = "",
    val funFact: String = "",
    val avatarEmoji: String = ""
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val ONBOARDING_SEEN = booleanPreferencesKey("onboarding_seen")
        val NOTIFY_RITUALS = booleanPreferencesKey("notify_rituals")
        val NOTIFY_DAILY_QUESTION = booleanPreferencesKey("notify_daily_question")
        val NOTIFY_DATES = booleanPreferencesKey("notify_dates")
        val NOTIFY_NEWS = booleanPreferencesKey("notify_news")
        val PROFILE_NAME = stringPreferencesKey("profile_name")
        val PROFILE_ABOUT = stringPreferencesKey("profile_about")
        val PROFILE_FUN_FACT = stringPreferencesKey("profile_fun_fact")
        val PROFILE_AVATAR_EMOJI = stringPreferencesKey("profile_avatar_emoji")
        val DAILY_QUESTION_INDEX = intPreferencesKey("daily_question_index")
    }

    val onboardingSeen: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.ONBOARDING_SEEN] ?: false
    }

    val notificationPrefs: Flow<NotificationPrefs> = context.dataStore.data.map { prefs ->
        NotificationPrefs(
            rituals = prefs[Keys.NOTIFY_RITUALS] ?: true,
            dailyQuestion = prefs[Keys.NOTIFY_DAILY_QUESTION] ?: true,
            dates = prefs[Keys.NOTIFY_DATES] ?: true,
            news = prefs[Keys.NOTIFY_NEWS] ?: false
        )
    }

    val profilePrefs: Flow<ProfilePrefs> = context.dataStore.data.map { prefs ->
        ProfilePrefs(
            displayName = prefs[Keys.PROFILE_NAME] ?: "",
            about = prefs[Keys.PROFILE_ABOUT] ?: "",
            funFact = prefs[Keys.PROFILE_FUN_FACT] ?: "",
            avatarEmoji = prefs[Keys.PROFILE_AVATAR_EMOJI] ?: ""
        )
    }

    val dailyQuestionIndex: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[Keys.DAILY_QUESTION_INDEX] ?: 0
    }

    suspend fun setOnboardingSeen(seen: Boolean) {
        context.dataStore.edit { it[Keys.ONBOARDING_SEEN] = seen }
    }

    suspend fun updateNotificationPrefs(block: (NotificationPrefs) -> NotificationPrefs) {
        context.dataStore.edit { prefs ->
            val current = NotificationPrefs(
                rituals = prefs[Keys.NOTIFY_RITUALS] ?: true,
                dailyQuestion = prefs[Keys.NOTIFY_DAILY_QUESTION] ?: true,
                dates = prefs[Keys.NOTIFY_DATES] ?: true,
                news = prefs[Keys.NOTIFY_NEWS] ?: false
            )
            val next = block(current)
            prefs[Keys.NOTIFY_RITUALS] = next.rituals
            prefs[Keys.NOTIFY_DAILY_QUESTION] = next.dailyQuestion
            prefs[Keys.NOTIFY_DATES] = next.dates
            prefs[Keys.NOTIFY_NEWS] = next.news
        }
    }

    suspend fun setNotificationPrefs(prefs: NotificationPrefs) {
        context.dataStore.edit {
            it[Keys.NOTIFY_RITUALS] = prefs.rituals
            it[Keys.NOTIFY_DAILY_QUESTION] = prefs.dailyQuestion
            it[Keys.NOTIFY_DATES] = prefs.dates
            it[Keys.NOTIFY_NEWS] = prefs.news
        }
    }

    suspend fun setProfilePrefs(prefs: ProfilePrefs) {
        context.dataStore.edit {
            it[Keys.PROFILE_NAME] = prefs.displayName
            it[Keys.PROFILE_ABOUT] = prefs.about
            it[Keys.PROFILE_FUN_FACT] = prefs.funFact
            it[Keys.PROFILE_AVATAR_EMOJI] = prefs.avatarEmoji
        }
    }

    suspend fun setDailyQuestionIndex(index: Int) {
        context.dataStore.edit { it[Keys.DAILY_QUESTION_INDEX] = index }
    }
}
