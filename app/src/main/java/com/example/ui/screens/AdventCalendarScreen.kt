package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.date.DateVerificationEngine
import com.example.data.model.AdventEntry
import com.example.data.model.DoorState
import com.example.data.source.AdventCalendarDataSource
import com.example.ui.AdventUiState
import com.example.ui.components.FloatingBokehParticles
import com.example.ui.components.SnowfallOverlay
import com.example.ui.components.drawDoorPattern
import com.example.ui.components.pinkMarbleSurface
import com.example.ui.theme.BlushPink
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CreamPaper
import com.example.ui.theme.DeepGold
import com.example.ui.theme.DeepRose
import com.example.ui.theme.EspressoRose
import com.example.ui.theme.LockedMist
import com.example.ui.theme.MarbleVeinDeep
import com.example.ui.theme.PastelPink
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.RoseGold
import com.example.ui.theme.SoftGold
import com.example.ui.theme.SoftRose
import com.example.ui.theme.TrayRecess
import com.example.ui.theme.TrayShadow
import com.example.ui.theme.VelvetBerry
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun AdventCalendarScreen(
    state: AdventUiState.Ready,
    onSelectEntry: (AdventEntry) -> Unit,
    onLockedTap: (AdventEntry) -> Unit,
    onToggleMusic: (Boolean) -> Unit,
    onOpenSettings: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val prefs = state.preferences
    val openedCount = prefs.openedDays.size

    Scaffold(
        containerColor = Color.Transparent,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pinkMarbleSurface(seed = 5, intensity = 0.85f)
        ) {
            FloatingBokehParticles(reducedMotion = prefs.reducedMotion)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(bottom = innerPadding.calculateBottomPadding())
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header bar
                Row(
                    modifier = Modifier
                        .widthIn(max = 580.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.calendar_header_title),
                            style = MaterialTheme.typography.headlineMedium,
                            color = EspressoRose
                        )
                        Text(
                            text = "${state.currentDateLabel} • $openedCount / 28 Opened",
                            style = MaterialTheme.typography.bodyMedium,
                            color = VelvetBerry.copy(alpha = 0.85f)
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { onToggleMusic(!prefs.musicEnabled) },
                            modifier = Modifier.testTag("music_toggle_button")
                        ) {
                            Icon(
                                imageVector = if (prefs.musicEnabled) Icons.Filled.MusicNote else Icons.Filled.MusicOff,
                                contentDescription = if (prefs.musicEnabled) "Pause background music" else "Play background music",
                                tint = if (prefs.musicEnabled) DeepRose else VelvetBerry
                            )
                        }

                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier.testTag("settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Settings,
                                contentDescription = "Open Settings",
                                tint = VelvetBerry
                            )
                        }
                    }
                }

                // Countdown / Preview indicator pill
                Row(
                    modifier = Modifier
                        .widthIn(max = 580.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = CreamPaper.copy(alpha = 0.88f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, RoseGold.copy(alpha = 0.45f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = state.nextLockedDay?.let {
                                    "Next unlock: ${it.dateLabel}"
                                } ?: "All 28 keepsakes unlocked",
                                style = MaterialTheme.typography.labelLarge,
                                color = VelvetBerry
                            )
                            Text(
                                text = state.nextUnlockCountdown,
                                style = MaterialTheme.typography.labelLarge,
                                color = DeepRose
                            )
                        }
                    }

                    AnimatedVisibility(
                        visible = state.isDebugBuild && prefs.developerPreviewEnabled,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        Surface(
                            color = DeepRose,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.testTag("preview_mode_badge")
                        ) {
                            Text(
                                text = "PREVIEW",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Physical 3D Pink Marble Hinged Keepsake Box
                BoxWithConstraints(
                    modifier = Modifier
                        .widthIn(max = 560.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                        .navigationBarsPadding()
                ) {
                    val outerBoxWidth = maxWidth

                    // Outer Hinged Marble Case with Foil Flaps look
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(
                                elevation = 22.dp,
                                shape = RoundedCornerShape(24.dp),
                                ambientColor = TrayShadow,
                                spotColor = TrayShadow
                            ),
                        shape = RoundedCornerShape(24.dp),
                        color = TrayRecess,
                        border = BorderStroke(2.5.dp, RoseGold.copy(alpha = 0.7f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            MarbleVeinDeep.copy(alpha = 0.45f),
                                            TrayRecess,
                                            TrayShadow.copy(alpha = 0.38f)
                                        )
                                    )
                                )
                                .padding(10.dp)
                        ) {
                            // Top hinged flap accent bar (echoing the folded pink marble lid)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 6.dp, bottomEnd = 6.dp))
                                    .pinkMarbleSurface(seed = 99, intensity = 0.95f)
                                    .border(
                                        1.dp,
                                        SoftGold.copy(alpha = 0.6f),
                                        RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 6.dp, bottomEnd = 6.dp)
                                    )
                                    .padding(vertical = 10.dp, horizontal = 14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "❄",
                                        color = DeepGold,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = "28 DAYS FOR NICOLE • DEC 5 – JAN 1",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            letterSpacing = 1.6.sp,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = VelvetBerry,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = "❄",
                                        color = DeepGold,
                                        fontSize = 14.sp
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Recessed inner compartment tray
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(TrayShadow.copy(alpha = 0.52f))
                                    .padding(6.dp)
                            ) {
                                val trayWidthDp = outerBoxWidth - 32.dp
                                AdventMosaicBox(
                                    entries = state.entries,
                                    resolveState = { entry -> state.doorState(entry) },
                                    reducedMotion = prefs.reducedMotion,
                                    availableWidthPx = with(LocalDensity.current) { trayWidthDp.toPx() },
                                    onDoorClick = { entry, doorState ->
                                        if (doorState == DoorState.LOCKED) {
                                            onLockedTap(entry)
                                            val remainingMs = DateVerificationEngine.millisUntilDayUnlocks(entry.dayNumber)
                                            val countdownStr = DateVerificationEngine.formatCountdown(remainingMs)
                                            coroutineScope.launch {
                                                snackbarHostState.currentSnackbarData?.dismiss()
                                                snackbarHostState.showSnackbar(
                                                    "Day ${entry.dayNumber} (${entry.dateLabel}) unlocks in $countdownStr"
                                                )
                                            }
                                        } else {
                                            onSelectEntry(entry)
                                        }
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }

            SnowfallOverlay(
                enabled = prefs.snowfallEnabled,
                reducedMotion = prefs.reducedMotion
            )
        }
    }
}

@Composable
private fun AdventMosaicBox(
    entries: List<AdventEntry>,
    resolveState: (AdventEntry) -> DoorState,
    reducedMotion: Boolean,
    availableWidthPx: Float,
    onDoorClick: (AdventEntry, DoorState) -> Unit
) {
    val cols = AdventCalendarDataSource.MOSAIC_COLUMNS
    val rows = AdventCalendarDataSource.MOSAIC_ROWS
    val density = LocalDensity.current
    val gapPx = with(density) { 5.dp.toPx() }.roundToInt()

    Layout(
        content = {
            entries.forEach { entry ->
                val state = resolveState(entry)
                AdventDoorTile(
                    entry = entry,
                    doorState = state,
                    reducedMotion = reducedMotion,
                    onClick = { onDoorClick(entry, state) }
                )
            }
        }
    ) { measurables, constraints ->
        val totalWidth = if (constraints.maxWidth != Constraints.Infinity) {
            constraints.maxWidth
        } else {
            availableWidthPx.roundToInt().coerceAtLeast(300)
        }

        val cellW = ((totalWidth - gapPx * (cols - 1)).toFloat() / cols).coerceAtLeast(48f)
        val cellH = (cellW * 1.12f).coerceAtLeast(54f)

        val placeables = measurables.mapIndexed { index, measurable ->
            val p = entries[index].placement
            val w = (p.colSpan * cellW + (p.colSpan - 1) * gapPx).roundToInt()
            val h = (p.rowSpan * cellH + (p.rowSpan - 1) * gapPx).roundToInt()
            measurable.measure(Constraints.fixed(w, h))
        }

        val totalHeight = (rows * cellH + (rows - 1) * gapPx).roundToInt()
        layout(totalWidth, totalHeight) {
            placeables.forEachIndexed { index, placeable ->
                val p = entries[index].placement
                val x = (p.col * (cellW + gapPx)).roundToInt()
                val y = (p.row * (cellH + gapPx)).roundToInt()
                placeable.placeRelative(x, y)
            }
        }
    }
}

@Composable
private fun AdventDoorTile(
    entry: AdventEntry,
    doorState: DoorState,
    reducedMotion: Boolean,
    onClick: () -> Unit
) {
    val isAvailable = doorState == DoorState.AVAILABLE
    val isOpened = doorState == DoorState.OPENED
    val isLocked = doorState == DoorState.LOCKED

    val pulseTransition = rememberInfiniteTransition(label = "doorGlow${entry.dayNumber}")
    val availableGlow by pulseTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowBorder"
    )

    val borderColor = when {
        isAvailable && !reducedMotion -> SoftGold.copy(alpha = availableGlow)
        isAvailable -> SoftGold
        isOpened -> RoseGold.copy(alpha = 0.85f)
        else -> BlushPink.copy(alpha = 0.45f)
    }
    val borderWidth = if (isAvailable) 2.dp else 1.dp

    val stateLabel = when (doorState) {
        DoorState.LOCKED -> "Locked until ${entry.dateLabel}"
        DoorState.AVAILABLE -> "Available to open, ${entry.dateLabel}"
        DoorState.OPENED -> "Opened, ${entry.dateLabel}"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .shadow(
                elevation = if (isOpened) 2.dp else 6.dp,
                shape = RoundedCornerShape(8.dp),
                ambientColor = TrayShadow,
                spotColor = TrayShadow
            )
            .clip(RoundedCornerShape(8.dp))
            .border(borderWidth, borderColor, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .semantics {
                contentDescription = "Day ${entry.dayNumber}, ${entry.dateLabel}, $stateLabel"
            }
            .testTag("advent_door_${entry.dayNumber}")
    ) {
        // Custom drawn physical cardboard pattern
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawDoorPattern(
                pattern = entry.placement.pattern,
                dayNumber = entry.dayNumber,
                isLocked = isLocked
            )

            // 3D top-left bevel highlight & bottom-right edge shadow
            drawLine(
                color = Color.White.copy(alpha = if (isLocked) 0.35f else 0.65f),
                start = Offset(0f, 1.5f),
                end = Offset(size.width, 1.5f),
                strokeWidth = 2.5f
            )
            drawLine(
                color = TrayShadow.copy(alpha = 0.32f),
                start = Offset(0f, size.height - 1.5f),
                end = Offset(size.width, size.height - 1.5f),
                strokeWidth = 3f
            )

            // Frosted veil when locked or warm gold glaze when opened
            if (isLocked) {
                drawRect(color = LockedMist.copy(alpha = 0.24f))
            } else if (isOpened) {
                drawRect(color = ChampagneGold.copy(alpha = 0.16f))
            }
        }

        // Door number presentation
        if (entry.placement.badgeOnMarbleDirectly) {
            // Tall centerpiece marble door (like #24 in reference photo)
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "${entry.dayNumber}",
                    fontFamily = PlayfairDisplayFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 30.sp,
                    color = if (isLocked) DeepRose.copy(alpha = 0.65f) else DeepRose
                )
                Text(
                    text = "JAN 1",
                    style = MaterialTheme.typography.labelSmall,
                    color = DeepGold,
                    fontSize = 9.sp
                )
            }
        } else {
            // Cream circular medallion with thin blush/rose-gold ring
            val badgeSize = if (entry.placement.colSpan >= 2 || entry.placement.rowSpan >= 2) 38.dp else 30.dp
            Surface(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(badgeSize),
                shape = CircleShape,
                color = CreamPaper.copy(alpha = if (isLocked) 0.84f else 0.96f),
                border = BorderStroke(1.2.dp, if (isAvailable) DeepGold else SoftRose.copy(alpha = 0.65f)),
                shadowElevation = 2.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "${entry.dayNumber}",
                        fontFamily = PlayfairDisplayFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = if (badgeSize >= 38.dp) 16.sp else 13.sp,
                        color = if (isLocked) VelvetBerry.copy(alpha = 0.65f) else DeepRose
                    )
                }
            }
        }

        // Subtle status corner indicator
        when (doorState) {
            DoorState.LOCKED -> {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .size(16.dp)
                        .background(CreamPaper.copy(alpha = 0.8f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = null,
                        tint = VelvetBerry.copy(alpha = 0.65f),
                        modifier = Modifier.size(10.dp)
                    )
                }
            }
            DoorState.OPENED -> {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .size(16.dp)
                        .background(SoftGold, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(11.dp)
                    )
                }
            }
            DoorState.AVAILABLE -> {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .size(16.dp)
                        .background(DeepRose, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = ChampagneGold,
                        modifier = Modifier.size(10.dp)
                    )
                }
            }
        }
    }
}
