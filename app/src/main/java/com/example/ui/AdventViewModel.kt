package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.audio.GiftAudioController
import com.example.data.auth.LocalAuthVerifier
import com.example.data.date.DateVerificationEngine
import com.example.data.model.AdventEntry
import com.example.data.model.DoorState
import com.example.data.model.UserPreferences
import com.example.data.model.WhatIfQuestion
import com.example.data.preferences.AdventPreferencesRepository
import com.example.data.source.AdventCalendarDataSource
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.TimeZone
import java.util.UUID

sealed interface AdventUiState {
    data object Loading : AdventUiState
    data class Ready(
        val preferences: UserPreferences,
        val entries: List<AdventEntry>,
        val maxUnlockedDay: Int,
        val currentDateLabel: String,
        val currentTimeZoneId: String,
        val nextUnlockCountdown: String,
        val nextLockedDay: AdventEntry?,
        val isDebugBuild: Boolean,
        val loginError: String? = null
    ) : AdventUiState {
        fun doorState(entry: AdventEntry): DoorState {
            return DateVerificationEngine.resolveDoorState(
                entry = entry,
                openedDays = preferences.openedDays,
                maxUnlockedDay = maxUnlockedDay
            )
        }
    }
}

class AdventViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository = AdventPreferencesRepository(application.applicationContext)
    val audioController = GiftAudioController()

    private val nowMillisFlow = MutableStateFlow(System.currentTimeMillis())
    private val timeZoneFlow = MutableStateFlow(TimeZone.getDefault())
    private val loginErrorFlow = MutableStateFlow<String?>(null)
    private val initialLoadingFlow = MutableStateFlow(true)

    val uiState: StateFlow<AdventUiState> = combine(
        repository.preferencesFlow,
        nowMillisFlow,
        timeZoneFlow,
        loginErrorFlow,
        initialLoadingFlow
    ) { prefs, nowMillis, tz, loginError, isLoading ->
        if (isLoading) {
            AdventUiState.Loading
        } else {
            val effectiveMaxDay = DateVerificationEngine.effectiveUnlockedDay(
                nowMillis = nowMillis,
                timeZone = tz,
                isDebugBuild = BuildConfig.DEBUG,
                developerPreviewEnabled = prefs.developerPreviewEnabled,
                simulatedDay = prefs.developerSimulatedUnlockedDay
            )
            val nextLocked = AdventCalendarDataSource.entries.firstOrNull {
                it.dayNumber > effectiveMaxDay
            }
            val countdown = nextLocked?.let {
                val ms = DateVerificationEngine.millisUntilDayUnlocks(
                    targetDay = it.dayNumber,
                    nowMillis = nowMillis,
                    timeZone = tz
                )
                DateVerificationEngine.formatCountdown(ms)
            } ?: "All 28 days unlocked"

            audioController.updateSettings(
                musicEnabled = prefs.musicEnabled && prefs.isLoggedIn,
                soundEffectsEnabled = prefs.soundEffectsEnabled
            )

            AdventUiState.Ready(
                preferences = prefs,
                entries = AdventCalendarDataSource.entries,
                maxUnlockedDay = effectiveMaxDay,
                currentDateLabel = DateVerificationEngine.formatCurrentDeviceDate(nowMillis, tz),
                currentTimeZoneId = tz.id,
                nextUnlockCountdown = countdown,
                nextLockedDay = nextLocked,
                isDebugBuild = BuildConfig.DEBUG,
                loginError = loginError
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AdventUiState.Loading
    )

    init {
        viewModelScope.launch {
            repository.clearSessionIfNotRemembered()
            // Brief graceful reveal for the keepsake loading screen
            delay(850L)
            initialLoadingFlow.value = false
        }
        // Periodic ticker so midnight rollovers and countdowns stay accurate while open
        viewModelScope.launch {
            while (true) {
                delay(30_000L)
                refreshDateAndTimezone()
            }
        }
    }

    fun refreshDateAndTimezone() {
        nowMillisFlow.value = System.currentTimeMillis()
        timeZoneFlow.value = TimeZone.getDefault()
    }

    fun onForegroundChanged(isForeground: Boolean) {
        audioController.setForeground(isForeground)
        if (isForeground) {
            refreshDateAndTimezone()
        }
    }

    fun attemptLogin(username: String, password: String, rememberMe: Boolean): Boolean {
        val valid = LocalAuthVerifier.verify(username, password)
        if (valid) {
            loginErrorFlow.value = null
            viewModelScope.launch {
                repository.setLoggedIn(loggedIn = true, rememberLogin = rememberMe)
            }
            audioController.playGiftUnwrapSparkle()
        } else {
            loginErrorFlow.value = "Incorrect username or password. Please try again, baby."
            audioController.playLockedTap()
        }
        return valid
    }

    fun clearLoginError() {
        loginErrorFlow.value = null
    }

    fun markGiftIntroOpened() {
        audioController.playGiftUnwrapSparkle()
        viewModelScope.launch {
            repository.markGiftIntroOpened()
        }
    }

    fun markDayOpened(dayNumber: Int) {
        audioController.playDoorOpenChime()
        viewModelScope.launch {
            repository.markDayOpened(dayNumber)
        }
    }

    fun playLockedFeedback() {
        audioController.playLockedTap()
    }

    fun saveDay4Response(response: String) {
        viewModelScope.launch {
            repository.saveDay4Response(response)
        }
    }

    fun addWhatIfQuestion(questionText: String) {
        val trimmed = questionText.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            repository.addWhatIfQuestion(
                WhatIfQuestion(
                    id = UUID.randomUUID().toString(),
                    question = trimmed
                )
            )
        }
    }

    fun updateWhatIfNote(id: String, note: String) {
        viewModelScope.launch {
            repository.updateWhatIfNote(id, note)
        }
    }

    fun saveCustomTrackLink(trackId: String, url: String) {
        viewModelScope.launch {
            repository.saveCustomTrackLink(trackId, url)
        }
    }

    fun setSnowfallEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setSnowfallEnabled(enabled) }
    }

    fun setReducedMotion(enabled: Boolean) {
        viewModelScope.launch { repository.setReducedMotion(enabled) }
    }

    fun setMusicEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setMusicEnabled(enabled) }
    }

    fun setSoundEffectsEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setSoundEffectsEnabled(enabled) }
    }

    fun setDeveloperPreview(enabled: Boolean, simulatedDay: Int? = null) {
        if (!BuildConfig.DEBUG) return
        viewModelScope.launch {
            repository.setDeveloperPreview(enabled, simulatedDay)
        }
    }

    fun resetProgress() {
        viewModelScope.launch {
            repository.resetOpenedProgress()
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            audioController.updateSettings(musicEnabled = false, soundEffectsEnabled = true)
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioController.release()
    }

    companion object {
        fun factory(application: Application): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                    return AdventViewModel(application) as T
                }
            }
    }
}
