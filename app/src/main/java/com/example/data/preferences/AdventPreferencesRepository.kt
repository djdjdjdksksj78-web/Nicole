package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.UserPreferences
import com.example.data.model.WhatIfQuestion
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.adventDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "nicole_advent_prefs"
)

/**
 * Persists opened compartment progress, login state, interactive responses,
 * editable playlist links, and visual/audio preferences locally via DataStore.
 */
class AdventPreferencesRepository(private val context: Context) {

    private object Keys {
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val REMEMBER_LOGIN = booleanPreferencesKey("remember_login")
        val HAS_OPENED_GIFT_INTRO = booleanPreferencesKey("has_opened_gift_intro")
        val OPENED_DAYS = stringSetPreferencesKey("opened_days")
        val DAY4_RESPONSE = stringPreferencesKey("day4_response")
        val DAY17_QUESTIONS = stringPreferencesKey("day17_questions_v1")
        val CUSTOM_TRACK_LINKS = stringPreferencesKey("custom_track_links_v1")
        val SNOWFALL_ENABLED = booleanPreferencesKey("snowfall_enabled")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
        val MUSIC_ENABLED = booleanPreferencesKey("music_enabled")
        val SOUND_EFFECTS_ENABLED = booleanPreferencesKey("sound_effects_enabled")
        val DEV_PREVIEW_ENABLED = booleanPreferencesKey("dev_preview_enabled")
        val DEV_SIMULATED_DAY = intPreferencesKey("dev_simulated_day")
    }

    val preferencesFlow: Flow<UserPreferences> = context.adventDataStore.data.map { prefs ->
        UserPreferences(
            isLoggedIn = prefs[Keys.IS_LOGGED_IN] ?: false,
            rememberLogin = prefs[Keys.REMEMBER_LOGIN] ?: true,
            hasOpenedGiftIntro = prefs[Keys.HAS_OPENED_GIFT_INTRO] ?: false,
            openedDays = (prefs[Keys.OPENED_DAYS] ?: emptySet())
                .mapNotNull { it.toIntOrNull() }
                .toSet(),
            day4Response = prefs[Keys.DAY4_RESPONSE] ?: "",
            day17Questions = decodeQuestions(prefs[Keys.DAY17_QUESTIONS] ?: ""),
            customTrackLinks = decodeTrackLinks(prefs[Keys.CUSTOM_TRACK_LINKS] ?: ""),
            snowfallEnabled = prefs[Keys.SNOWFALL_ENABLED] ?: true,
            reducedMotion = prefs[Keys.REDUCED_MOTION] ?: false,
            musicEnabled = prefs[Keys.MUSIC_ENABLED] ?: false,
            soundEffectsEnabled = prefs[Keys.SOUND_EFFECTS_ENABLED] ?: true,
            developerPreviewEnabled = prefs[Keys.DEV_PREVIEW_ENABLED] ?: false,
            developerSimulatedUnlockedDay = prefs[Keys.DEV_SIMULATED_DAY]
        )
    }

    suspend fun setLoggedIn(loggedIn: Boolean, rememberLogin: Boolean) {
        context.adventDataStore.edit { prefs ->
            prefs[Keys.IS_LOGGED_IN] = loggedIn
            prefs[Keys.REMEMBER_LOGIN] = rememberLogin
        }
    }

    suspend fun logout() {
        context.adventDataStore.edit { prefs ->
            prefs[Keys.IS_LOGGED_IN] = false
        }
    }

    suspend fun clearSessionIfNotRemembered() {
        context.adventDataStore.edit { prefs ->
            val remember = prefs[Keys.REMEMBER_LOGIN] ?: true
            if (!remember) {
                prefs[Keys.IS_LOGGED_IN] = false
            }
        }
    }

    suspend fun markGiftIntroOpened() {
        context.adventDataStore.edit { prefs ->
            prefs[Keys.HAS_OPENED_GIFT_INTRO] = true
        }
    }

    suspend fun markDayOpened(dayNumber: Int) {
        context.adventDataStore.edit { prefs ->
            val current = prefs[Keys.OPENED_DAYS] ?: emptySet()
            prefs[Keys.OPENED_DAYS] = current + dayNumber.toString()
        }
    }

    suspend fun resetOpenedProgress() {
        context.adventDataStore.edit { prefs ->
            prefs[Keys.OPENED_DAYS] = emptySet()
            prefs[Keys.HAS_OPENED_GIFT_INTRO] = false
        }
    }

    suspend fun saveDay4Response(response: String) {
        context.adventDataStore.edit { prefs ->
            prefs[Keys.DAY4_RESPONSE] = response
        }
    }

    suspend fun addWhatIfQuestion(question: WhatIfQuestion) {
        context.adventDataStore.edit { prefs ->
            val list = decodeQuestions(prefs[Keys.DAY17_QUESTIONS] ?: "").toMutableList()
            list.add(0, question)
            prefs[Keys.DAY17_QUESTIONS] = encodeQuestions(list)
        }
    }

    suspend fun updateWhatIfNote(id: String, note: String) {
        context.adventDataStore.edit { prefs ->
            val list = decodeQuestions(prefs[Keys.DAY17_QUESTIONS] ?: "").map {
                if (it.id == id) it.copy(note = note) else it
            }
            prefs[Keys.DAY17_QUESTIONS] = encodeQuestions(list)
        }
    }

    suspend fun saveCustomTrackLink(trackId: String, url: String) {
        context.adventDataStore.edit { prefs ->
            val current = decodeTrackLinks(prefs[Keys.CUSTOM_TRACK_LINKS] ?: "").toMutableMap()
            if (url.isBlank()) {
                current.remove(trackId)
            } else {
                current[trackId] = url.trim()
            }
            prefs[Keys.CUSTOM_TRACK_LINKS] = encodeTrackLinks(current)
        }
    }

    suspend fun setSnowfallEnabled(enabled: Boolean) {
        context.adventDataStore.edit { it[Keys.SNOWFALL_ENABLED] = enabled }
    }

    suspend fun setReducedMotion(enabled: Boolean) {
        context.adventDataStore.edit { it[Keys.REDUCED_MOTION] = enabled }
    }

    suspend fun setMusicEnabled(enabled: Boolean) {
        context.adventDataStore.edit { it[Keys.MUSIC_ENABLED] = enabled }
    }

    suspend fun setSoundEffectsEnabled(enabled: Boolean) {
        context.adventDataStore.edit { it[Keys.SOUND_EFFECTS_ENABLED] = enabled }
    }

    suspend fun setDeveloperPreview(enabled: Boolean, simulatedDay: Int? = null) {
        context.adventDataStore.edit { prefs ->
            prefs[Keys.DEV_PREVIEW_ENABLED] = enabled
            if (simulatedDay != null) {
                prefs[Keys.DEV_SIMULATED_DAY] = simulatedDay
            } else {
                prefs.remove(Keys.DEV_SIMULATED_DAY)
            }
        }
    }

    private fun encodeQuestions(items: List<WhatIfQuestion>): String {
        return items.joinToString("\n§\n") { item ->
            "${escapeField(item.id)}|${escapeField(item.question)}|${escapeField(item.note)}"
        }
    }

    private fun decodeQuestions(raw: String): List<WhatIfQuestion> {
        if (raw.isBlank()) return emptyList()
        return raw.split("\n§\n").mapNotNull { entry ->
            val parts = entry.split("|")
            if (parts.size >= 2) {
                WhatIfQuestion(
                    id = unescapeField(parts[0]),
                    question = unescapeField(parts[1]),
                    note = if (parts.size >= 3) unescapeField(parts[2]) else ""
                )
            } else null
        }
    }

    private fun encodeTrackLinks(map: Map<String, String>): String {
        return map.entries.joinToString("\n§\n") { (k, v) ->
            "${escapeField(k)}|${escapeField(v)}"
        }
    }

    private fun decodeTrackLinks(raw: String): Map<String, String> {
        if (raw.isBlank()) return emptyMap()
        return raw.split("\n§\n").mapNotNull { entry ->
            val parts = entry.split("|")
            if (parts.size == 2) unescapeField(parts[0]) to unescapeField(parts[1]) else null
        }.toMap()
    }

    private fun escapeField(value: String): String =
        value.replace("\\", "\\\\").replace("|", "\\p").replace("§", "\\s")

    private fun unescapeField(value: String): String =
        value.replace("\\s", "§").replace("\\p", "|").replace("\\\\", "\\")
}
