package com.example.ui.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.data.model.AdventEntry
import com.example.ui.AdventUiState
import com.example.ui.AdventViewModel
import com.example.ui.screens.AdventCalendarScreen
import com.example.ui.screens.DoorRevealModal
import com.example.ui.screens.GiftIntroScreen
import com.example.ui.screens.LoadingScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.SettingsScreen

object AdventRoutes {
    const val LOGIN = "login"
    const val GIFT_INTRO = "gift_intro"
    const val CALENDAR = "calendar"
    const val SETTINGS = "settings"
}

@Composable
fun AdventAppHost(
    uiState: AdventUiState,
    viewModel: AdventViewModel
) {
    when (uiState) {
        AdventUiState.Loading -> LoadingScreen()
        is AdventUiState.Ready -> ReadyNavGraph(state = uiState, viewModel = viewModel)
    }
}

@Composable
private fun ReadyNavGraph(
    state: AdventUiState.Ready,
    viewModel: AdventViewModel
) {
    val navController = rememberNavController()
    var activeEntry by remember { mutableStateOf<AdventEntry?>(null) }

    val startDestination = remember(state.preferences.isLoggedIn, state.preferences.hasOpenedGiftIntro) {
        when {
            !state.preferences.isLoggedIn -> AdventRoutes.LOGIN
            !state.preferences.hasOpenedGiftIntro -> AdventRoutes.GIFT_INTRO
            else -> AdventRoutes.CALENDAR
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = startDestination,
            enterTransition = { fadeIn() },
            exitTransition = { fadeOut() }
        ) {
            composable(AdventRoutes.LOGIN) {
                LoginScreen(
                    initialRememberMe = state.preferences.rememberLogin,
                    errorMessage = state.loginError,
                    snowfallEnabled = state.preferences.snowfallEnabled,
                    reducedMotion = state.preferences.reducedMotion,
                    onClearError = { viewModel.clearLoginError() },
                    onLoginAttempt = { user, pass, remember ->
                        val success = viewModel.attemptLogin(user, pass, remember)
                        if (success) {
                            navController.navigate(AdventRoutes.GIFT_INTRO) {
                                popUpTo(AdventRoutes.LOGIN) { inclusive = true }
                            }
                        }
                    }
                )
            }

            composable(AdventRoutes.GIFT_INTRO) {
                GiftIntroScreen(
                    snowfallEnabled = state.preferences.snowfallEnabled,
                    reducedMotion = state.preferences.reducedMotion,
                    onGiftOpened = {
                        viewModel.markGiftIntroOpened()
                        navController.navigate(AdventRoutes.CALENDAR) {
                            popUpTo(AdventRoutes.GIFT_INTRO) { inclusive = true }
                        }
                    }
                )
            }

            composable(AdventRoutes.CALENDAR) {
                AdventCalendarScreen(
                    state = state,
                    onSelectEntry = { entry -> activeEntry = entry },
                    onLockedTap = { viewModel.playLockedFeedback() },
                    onToggleMusic = { enabled -> viewModel.setMusicEnabled(enabled) },
                    onOpenSettings = { navController.navigate(AdventRoutes.SETTINGS) }
                )
            }

            composable(AdventRoutes.SETTINGS) {
                SettingsScreen(
                    state = state,
                    onBack = { navController.popBackStack() },
                    onToggleSnowfall = { viewModel.setSnowfallEnabled(it) },
                    onToggleReducedMotion = { viewModel.setReducedMotion(it) },
                    onToggleMusic = { viewModel.setMusicEnabled(it) },
                    onToggleSfx = { viewModel.setSoundEffectsEnabled(it) },
                    onRefreshDate = { viewModel.refreshDateAndTimezone() },
                    onSetDeveloperPreview = { enabled, day ->
                        viewModel.setDeveloperPreview(enabled, day)
                    },
                    onReplayGiftIntro = {
                        navController.navigate(AdventRoutes.GIFT_INTRO) {
                            popUpTo(AdventRoutes.CALENDAR) { inclusive = true }
                        }
                    },
                    onResetProgress = { viewModel.resetProgress() },
                    onLogout = {
                        activeEntry = null
                        viewModel.logout()
                        navController.navigate(AdventRoutes.LOGIN) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
        }

        activeEntry?.let { entry ->
            DoorRevealModal(
                entry = entry,
                preferences = state.preferences,
                onMarkOpened = { day -> viewModel.markDayOpened(day) },
                onSaveDay4Response = { viewModel.saveDay4Response(it) },
                onAddWhatIfQuestion = { viewModel.addWhatIfQuestion(it) },
                onUpdateWhatIfNote = { id, note -> viewModel.updateWhatIfNote(id, note) },
                onSaveCustomTrackLink = { id, url -> viewModel.saveCustomTrackLink(id, url) },
                onDismiss = { activeEntry = null }
            )
        }
    }
}
