package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.DeveloperMode
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.AdventUiState
import com.example.ui.components.pinkMarbleSurface
import com.example.ui.theme.BlushPink
import com.example.ui.theme.CreamPaper
import com.example.ui.theme.DeepRose
import com.example.ui.theme.ErrorRose
import com.example.ui.theme.EspressoRose
import com.example.ui.theme.PastelPink
import com.example.ui.theme.RoseGold
import com.example.ui.theme.SoftRose
import com.example.ui.theme.VelvetBerry
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    state: AdventUiState.Ready,
    onBack: () -> Unit,
    onToggleSnowfall: (Boolean) -> Unit,
    onToggleReducedMotion: (Boolean) -> Unit,
    onToggleMusic: (Boolean) -> Unit,
    onToggleSfx: (Boolean) -> Unit,
    onRefreshDate: () -> Unit,
    onSetDeveloperPreview: (Boolean, Int?) -> Unit,
    onReplayGiftIntro: () -> Unit,
    onResetProgress: () -> Unit,
    onLogout: () -> Unit
) {
    val prefs = state.preferences
    var showResetConfirm by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pinkMarbleSurface(seed = 31, intensity = 0.8f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("settings_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to calendar",
                        tint = EspressoRose
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.settings_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = EspressoRose
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Atmosphere & Audio Card
            SettingsSectionCard(title = "Atmosphere & Sound") {
                SettingSwitchRow(
                    icon = Icons.Filled.MusicNote,
                    title = "Background Music",
                    subtitle = "Gentle music-box lullaby",
                    checked = prefs.musicEnabled,
                    onCheckedChange = onToggleMusic,
                    tag = "setting_music_switch"
                )
                HorizontalDivider(color = BlushPink.copy(alpha = 0.5f))
                SettingSwitchRow(
                    icon = Icons.Filled.NotificationsActive,
                    title = "Sound Effects",
                    subtitle = "Chimes when opening compartments",
                    checked = prefs.soundEffectsEnabled,
                    onCheckedChange = onToggleSfx,
                    tag = "setting_sfx_switch"
                )
                HorizontalDivider(color = BlushPink.copy(alpha = 0.5f))
                SettingSwitchRow(
                    icon = Icons.Filled.AcUnit,
                    title = "Snowfall",
                    subtitle = "Soft winter snowfall overlay",
                    checked = prefs.snowfallEnabled,
                    onCheckedChange = onToggleSnowfall,
                    tag = "setting_snowfall_switch"
                )
                HorizontalDivider(color = BlushPink.copy(alpha = 0.5f))
                SettingSwitchRow(
                    icon = Icons.Filled.AccessibilityNew,
                    title = "Reduced Motion",
                    subtitle = "Minimize animations and particles",
                    checked = prefs.reducedMotion,
                    onCheckedChange = onToggleReducedMotion,
                    tag = "setting_reduced_motion_switch"
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Date & Time Verification Card
            SettingsSectionCard(title = "Daily Date Verification") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.CalendarToday, contentDescription = null, tint = DeepRose)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = state.currentDateLabel,
                            style = MaterialTheme.typography.titleMedium,
                            color = EspressoRose
                        )
                        Text(
                            text = "Timezone: ${state.currentTimeZoneId} • Unlocked up to Day ${state.maxUnlockedDay}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = VelvetBerry
                        )
                    }
                    IconButton(onClick = onRefreshDate) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "Recheck system date",
                            tint = DeepRose
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Unlocks sequentially from Dec 5, 2026 (Day 1) to Jan 1, 2027 (Day 28) using your device's system date and local timezone. Offline mode relies on the phone's clock.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = VelvetBerry.copy(alpha = 0.8f)
                )
            }

            // Debug-only Developer Preview Mode (compiled out in release builds)
            if (state.isDebugBuild) {
                Spacer(modifier = Modifier.height(14.dp))
                SettingsSectionCard(title = "Developer Preview Mode (Debug Only)") {
                    SettingSwitchRow(
                        icon = Icons.Filled.DeveloperMode,
                        title = "Enable Preview Mode",
                        subtitle = "Unlock all 28 doors or test a specific day",
                        checked = prefs.developerPreviewEnabled,
                        onCheckedChange = { enabled ->
                            onSetDeveloperPreview(enabled, prefs.developerSimulatedUnlockedDay ?: 28)
                        },
                        tag = "setting_dev_preview_switch"
                    )
                    if (prefs.developerPreviewEnabled) {
                        val sliderVal = (prefs.developerSimulatedUnlockedDay ?: 28).toFloat()
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Simulated unlocked day: Day ${sliderVal.roundToInt()} of 28",
                            style = MaterialTheme.typography.labelLarge,
                            color = DeepRose
                        )
                        Slider(
                            value = sliderVal,
                            onValueChange = {
                                onSetDeveloperPreview(true, it.roundToInt().coerceIn(0, 28))
                            },
                            valueRange = 0f..28f,
                            steps = 27,
                            colors = SliderDefaults.colors(
                                thumbColor = DeepRose,
                                activeTrackColor = DeepRose,
                                inactiveTrackColor = BlushPink
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Keepsake Actions & Account
            SettingsSectionCard(title = "Keepsake & Account") {
                OutlinedButton(
                    onClick = onReplayGiftIntro,
                    border = BorderStroke(1.dp, RoseGold),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.CardGiftcard, contentDescription = null, tint = DeepRose)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Replay \"A Little Gift For You\"", color = EspressoRose)
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = { showResetConfirm = true },
                    border = BorderStroke(1.dp, BlushPink),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Restore, contentDescription = null, tint = VelvetBerry)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Reset Opened Doors (${prefs.openedDays.size}/28)", color = VelvetBerry)
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onLogout,
                    colors = ButtonDefaults.buttonColors(containerColor = DeepRose),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("logout_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Log Out", color = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Reset Opened Doors?") },
            text = { Text("This will fold all opened Advent doors closed again on this device. Your saved notes and playlist links will be kept.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onResetProgress()
                        showResetConfirm = false
                    }
                ) {
                    Text("Reset", color = ErrorRose)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier
            .widthIn(max = 560.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = CreamPaper.copy(alpha = 0.95f),
        border = BorderStroke(1.dp, RoseGold.copy(alpha = 0.45f)),
        shadowElevation = 4.dp
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = DeepRose
            )
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun SettingSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = SoftRose)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = EspressoRose)
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = VelvetBerry.copy(alpha = 0.8f))
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = DeepRose,
                uncheckedThumbColor = DeepRose,
                uncheckedTrackColor = PastelPink
            ),
            modifier = Modifier.testTag(tag)
        )
    }
}
