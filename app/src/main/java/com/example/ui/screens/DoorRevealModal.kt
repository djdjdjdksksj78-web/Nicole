package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AdventEntry
import com.example.data.model.UserPreferences
import com.example.ui.components.drawDoorPattern
import com.example.ui.theme.BlushPink
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CreamPaper
import com.example.ui.theme.DeepRose
import com.example.ui.theme.EspressoRose
import com.example.ui.theme.PlayfairDisplayFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * 3D Compartment Opening Modal:
 * 1. Dims background.
 * 2. Zooms toward the compartment.
 * 3. Swings the patterned door open in 3D while emitting a warm pink & golden glow.
 * 4. Reveals the day's tailored content presentation.
 * 5. Animates back cleanly on Close or system Back.
 */
@Composable
fun DoorRevealModal(
    entry: AdventEntry,
    preferences: UserPreferences,
    onMarkOpened: (Int) -> Unit,
    onSaveDay4Response: (String) -> Unit,
    onAddWhatIfQuestion: (String) -> Unit,
    onUpdateWhatIfNote: (String, String) -> Unit,
    onSaveCustomTrackLink: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    val reducedMotion = preferences.reducedMotion
    val scope = rememberCoroutineScope()

    val scrimAlpha = remember { Animatable(0f) }
    val zoomScale = remember { Animatable(0.76f) }
    val doorSwing = remember { Animatable(0f) }
    var showContent by remember { mutableStateOf(false) }
    var isClosing by remember { mutableStateOf(false) }

    fun triggerClose() {
        if (isClosing) return
        isClosing = true
        scope.launch {
            if (reducedMotion) {
                onDismiss()
            } else {
                showContent = false
                launch { doorSwing.animateTo(0f, tween(240)) }
                launch { zoomScale.animateTo(0.82f, tween(240)) }
                scrimAlpha.animateTo(0f, tween(240))
                onDismiss()
            }
        }
    }

    BackHandler(onBack = ::triggerClose)

    LaunchedEffect(entry.dayNumber) {
        onMarkOpened(entry.dayNumber)
        if (reducedMotion) {
            scrimAlpha.snapTo(0.72f)
            zoomScale.snapTo(1f)
            doorSwing.snapTo(1f)
            showContent = true
        } else {
            launch { scrimAlpha.animateTo(0.72f, tween(260)) }
            launch { zoomScale.animateTo(1f, tween(340, easing = FastOutSlowInEasing)) }
            delay(180L)
            doorSwing.animateTo(1f, tween(520, easing = FastOutSlowInEasing))
            showContent = true
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(EspressoRose.copy(alpha = scrimAlpha.value))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            )
            .systemBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        // Warm pink & golden glow behind the opened door
        Canvas(modifier = Modifier.fillMaxSize()) {
            val glowStrength = doorSwing.value
            if (glowStrength > 0f) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            ChampagneGold.copy(alpha = 0.55f * glowStrength),
                            BlushPink.copy(alpha = 0.35f * glowStrength),
                            Color.Transparent
                        ),
                        center = center,
                        radius = size.minDimension * 0.65f
                    ),
                    radius = size.minDimension * 0.65f,
                    center = center
                )
            }
        }

        // Phase 1: 3D Door Swinging Open
        if (!showContent) {
            Box(
                modifier = Modifier
                    .size(width = 240.dp, height = 280.dp)
                    .graphicsLayer {
                        scaleX = zoomScale.value
                        scaleY = zoomScale.value
                    },
                contentAlignment = Alignment.Center
            ) {
                // Glowing interior cavity
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.radialGradient(
                                listOf(ChampagneGold, BlushPink)
                            )
                        )
                )

                // Swinging 3D door leaf hinged on left edge
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            rotationY = -108f * doorSwing.value
                            transformOrigin = TransformOrigin(0f, 0.5f)
                            cameraDistance = 14f * density
                            alpha = (1f - (doorSwing.value - 0.72f).coerceAtLeast(0f) * 3.5f)
                                .coerceIn(0f, 1f)
                        }
                        .clip(RoundedCornerShape(18.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawDoorPattern(
                            pattern = entry.placement.pattern,
                            dayNumber = entry.dayNumber,
                            isLocked = false
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = CreamPaper,
                        modifier = Modifier.size(64.dp),
                        shadowElevation = 4.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "${entry.dayNumber}",
                                fontFamily = PlayfairDisplayFontFamily,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold,
                                color = DeepRose
                            )
                        }
                    }
                }
            }
        }

        // Phase 2: Revealed Day Content + Close button
        AnimatedVisibility(
            visible = showContent,
            enter = fadeIn(tween(260)) + scaleIn(initialScale = 0.92f, animationSpec = tween(280)),
            exit = fadeOut(tween(180)) + scaleOut(targetScale = 0.92f, animationSpec = tween(180))
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 540.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = CreamPaper.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "Day ${entry.dayNumber} of 28",
                            style = MaterialTheme.typography.labelLarge,
                            color = DeepRose,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }

                    IconButton(
                        onClick = ::triggerClose,
                        modifier = Modifier
                            .size(48.dp)
                            .background(CreamPaper, CircleShape)
                            .testTag("close_door_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close compartment",
                            tint = EspressoRose
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                ) {
                    DayContentHost(
                        entry = entry,
                        preferences = preferences,
                        onSaveDay4Response = onSaveDay4Response,
                        onAddWhatIfQuestion = onAddWhatIfQuestion,
                        onUpdateWhatIfNote = onUpdateWhatIfNote,
                        onSaveCustomTrackLink = onSaveCustomTrackLink,
                        onCloseFinale = ::triggerClose
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}
