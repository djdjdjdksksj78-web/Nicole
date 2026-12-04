package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AdventEntry
import com.example.data.model.ContentType
import com.example.data.model.PlaylistTrack
import com.example.data.model.UserPreferences
import com.example.ui.theme.BlushPink
import com.example.ui.theme.CaveatFontFamily
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CreamPaper
import com.example.ui.theme.DeepGold
import com.example.ui.theme.DeepRose
import com.example.ui.theme.EspressoRose
import com.example.ui.theme.MarbleBase
import com.example.ui.theme.PastelPink
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.RoseGold
import com.example.ui.theme.SoftGold
import com.example.ui.theme.SoftRose
import com.example.ui.theme.VelvetBerry
import com.example.ui.theme.WarmIvory
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun DayContentHost(
    entry: AdventEntry,
    preferences: UserPreferences,
    onSaveDay4Response: (String) -> Unit,
    onAddWhatIfQuestion: (String) -> Unit,
    onUpdateWhatIfNote: (String, String) -> Unit,
    onSaveCustomTrackLink: (String, String) -> Unit,
    onCloseFinale: () -> Unit
) {
    val reducedMotion = preferences.reducedMotion
    when (entry.contentType) {
        ContentType.LETTER -> LetterPaperView(entry = entry, reducedMotion = reducedMotion)
        ContentType.POLAROID_PHOTO -> PolaroidPhotoView(entry = entry, reducedMotion = reducedMotion)
        ContentType.PLAYLIST -> PlaylistView(
            entry = entry,
            customLinks = preferences.customTrackLinks,
            onSaveCustomLink = onSaveCustomTrackLink
        )
        ContentType.QUESTION -> {
            if (entry.dayNumber == 4) {
                Day4QuestionView(
                    entry = entry,
                    savedAnswer = preferences.day4Response,
                    onSaveAnswer = onSaveDay4Response
                )
            } else {
                Day17WhatIfsView(
                    entry = entry,
                    questions = preferences.day17Questions,
                    onAddQuestion = onAddWhatIfQuestion,
                    onUpdateNote = onUpdateWhatIfNote
                )
            }
        }
        ContentType.ANIMATED_CARDS -> AnimatedCardsView(entry = entry, reducedMotion = reducedMotion)
        ContentType.REASONS_LIST -> ReasonsListView(entry = entry, reducedMotion = reducedMotion)
        ContentType.CHRISTMAS_EVE -> ChristmasFestiveView(entry = entry, reducedMotion = reducedMotion)
        ContentType.TIME_CAPSULE -> TimeCapsuleEnvelopeView(entry = entry, reducedMotion = reducedMotion)
        ContentType.NEW_YEARS_EVE -> NewYearsEveView(entry = entry, reducedMotion = reducedMotion)
        ContentType.FINALE -> Jan1FinaleView(
            entry = entry,
            reducedMotion = reducedMotion,
            onCloseFinale = onCloseFinale
        )
    }
}

@Composable
fun LetterPaperView(
    entry: AdventEntry,
    reducedMotion: Boolean
) {
    var unfolded by remember { mutableStateOf(reducedMotion) }
    LaunchedEffect(entry.dayNumber) {
        if (!reducedMotion) {
            delay(80L)
            unfolded = true
        }
    }

    val unfoldScale by animateFloatAsState(
        targetValue = if (unfolded) 1f else 0.92f,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 240f),
        label = "paperUnfold"
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleY = unfoldScale
                scaleX = 0.97f + 0.03f * unfoldScale
            }
            .shadow(12.dp, RoundedCornerShape(18.dp), ambientColor = RoseGold),
        shape = RoundedCornerShape(18.dp),
        color = CreamPaper,
        border = BorderStroke(1.5.dp, RoseGold.copy(alpha = 0.5f))
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Subtle stationery lined paper rules
            Canvas(modifier = Modifier.matchParentSize()) {
                val lineSpacing = 34.dp.toPx()
                var y = 84.dp.toPx()
                while (y < size.height - 20f) {
                    drawLine(
                        color = BlushPink.copy(alpha = 0.35f),
                        start = Offset(20.dp.toPx(), y),
                        end = Offset(size.width - 20.dp.toPx(), y),
                        strokeWidth = 1f
                    )
                    y += lineSpacing
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    color = PastelPink,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, RoseGold.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = "${entry.dateLabel} • Day ${entry.dayNumber}",
                        style = MaterialTheme.typography.labelLarge,
                        color = DeepRose,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = entry.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = EspressoRose,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = entry.message,
                    fontFamily = CaveatFontFamily,
                    fontSize = 24.sp,
                    lineHeight = 34.sp,
                    color = EspressoRose,
                    textAlign = TextAlign.Start,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(22.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Favorite,
                        contentDescription = null,
                        tint = DeepRose,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Always yours",
                        style = MaterialTheme.typography.labelLarge,
                        color = VelvetBerry
                    )
                }
            }
        }
    }
}

@Composable
fun PolaroidPhotoView(
    entry: AdventEntry,
    reducedMotion: Boolean
) {
    val tilt by animateFloatAsState(
        targetValue = if (reducedMotion) 0f else -1.8f,
        animationSpec = spring(dampingRatio = 0.7f),
        label = "polaroidTilt"
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "${entry.dateLabel} • ${entry.title}",
            style = MaterialTheme.typography.titleLarge,
            color = CreamPaper,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(14.dp))

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .rotate(tilt)
                .shadow(18.dp, RoundedCornerShape(8.dp)),
            color = Color.White,
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, BlushPink.copy(alpha = 0.45f))
        ) {
            Column(
                modifier = Modifier.padding(
                    start = 16.dp,
                    end = 16.dp,
                    top = 16.dp,
                    bottom = 24.dp
                ),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(0.85f)
                        .clip(RoundedCornerShape(4.dp))
                        .background(MarbleBase)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.nicole_favorite_photo),
                        contentDescription = "Favorite stolen photograph of Nicole",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = entry.message,
                    fontFamily = CaveatFontFamily,
                    fontSize = 23.sp,
                    lineHeight = 30.sp,
                    color = EspressoRose,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun PlaylistView(
    entry: AdventEntry,
    customLinks: Map<String, String>,
    onSaveCustomLink: (String, String) -> Unit
) {
    val context = LocalContext.current
    var editingTrack by remember { mutableStateOf<PlaylistTrack?>(null) }
    var editedUrl by remember { mutableStateOf("") }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = CreamPaper,
        border = BorderStroke(1.5.dp, RoseGold.copy(alpha = 0.55f))
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "${entry.dateLabel} • ${entry.title}",
                style = MaterialTheme.typography.titleLarge,
                color = EspressoRose,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = entry.message,
                style = MaterialTheme.typography.bodyMedium,
                color = VelvetBerry,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))

            entry.playlistTracks.forEach { track ->
                val activeUrl = customLinks[track.id] ?: track.defaultUrl
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .testTag("playlist_card_${track.id}"),
                    shape = RoundedCornerShape(16.dp),
                    color = PastelPink.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, RoseGold.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(DeepRose, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.MusicNote,
                                contentDescription = null,
                                tint = ChampagneGold
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = track.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = EspressoRose
                            )
                            Text(
                                text = track.artist,
                                style = MaterialTheme.typography.bodyMedium,
                                color = VelvetBerry
                            )
                        }

                        IconButton(
                            onClick = {
                                editingTrack = track
                                editedUrl = activeUrl
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = "Edit link for ${track.title}",
                                tint = VelvetBerry
                            )
                        }

                        IconButton(
                            onClick = {
                                val opened = runCatching {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(activeUrl))
                                    context.startActivity(intent)
                                }.isSuccess
                                if (!opened) {
                                    Toast.makeText(
                                        context,
                                        "Could not open track link",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                contentDescription = "Open ${track.title}",
                                tint = DeepRose
                            )
                        }
                    }
                }
            }
        }
    }

    editingTrack?.let { track ->
        AlertDialog(
            onDismissRequest = { editingTrack = null },
            title = { Text("Edit Link • ${track.title}") },
            text = {
                OutlinedTextField(
                    value = editedUrl,
                    onValueChange = { editedUrl = it },
                    label = { Text("Music URL") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSaveCustomLink(track.id, editedUrl)
                        editingTrack = null
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingTrack = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun Day4QuestionView(
    entry: AdventEntry,
    savedAnswer: String,
    onSaveAnswer: (String) -> Unit
) {
    var draft by rememberSaveable(entry.dayNumber) { mutableStateOf(savedAnswer) }
    var justSaved by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        LetterPaperView(entry = entry, reducedMotion = false)

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = CreamPaper,
            border = BorderStroke(1.dp, RoseGold.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Your Answer (Optional)",
                    style = MaterialTheme.typography.titleMedium,
                    color = EspressoRose
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = draft,
                    onValueChange = {
                        draft = it
                        justSaved = false
                    },
                    placeholder = { Text("Write your answer here, baby...") },
                    minLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = DeepRose,
                        unfocusedBorderColor = BlushPink
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("day4_answer_input")
                )
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = {
                        onSaveAnswer(draft)
                        justSaved = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DeepRose),
                    modifier = Modifier.align(Alignment.End)
                ) {
                    if (justSaved) {
                        Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Saved")
                    } else {
                        Text("Save Answer")
                    }
                }
            }
        }
    }
}

@Composable
fun Day17WhatIfsView(
    entry: AdventEntry,
    questions: List<com.example.data.model.WhatIfQuestion>,
    onAddQuestion: (String) -> Unit,
    onUpdateNote: (String, String) -> Unit
) {
    var newQuestion by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        LetterPaperView(entry = entry, reducedMotion = false)

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = CreamPaper,
            border = BorderStroke(1.dp, RoseGold.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Our What-Ifs Q&A",
                    style = MaterialTheme.typography.titleMedium,
                    color = EspressoRose
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = newQuestion,
                        onValueChange = { newQuestion = it },
                        placeholder = { Text("Ask a What If question...") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = DeepRose,
                            unfocusedBorderColor = BlushPink
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("day17_question_input")
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            if (newQuestion.isNotBlank()) {
                                onAddQuestion(newQuestion)
                                newQuestion = ""
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .background(DeepRose, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Add question",
                            tint = Color.White
                        )
                    }
                }

                if (questions.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    questions.forEach { item ->
                        var noteDraft by remember(item.id, item.note) { mutableStateOf(item.note) }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 5.dp),
                            color = PastelPink.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "Q: ${item.question}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = EspressoRose
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedTextField(
                                    value = noteDraft,
                                    onValueChange = {
                                        noteDraft = it
                                        onUpdateNote(item.id, it)
                                    },
                                    placeholder = { Text("Add our answer or note...") },
                                    singleLine = false,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AnimatedCardsView(
    entry: AdventEntry,
    reducedMotion: Boolean
) {
    var visibleCount by remember(entry.dayNumber) {
        mutableIntStateOf(if (reducedMotion) entry.cardItems.size else 0)
    }

    LaunchedEffect(entry.dayNumber, reducedMotion) {
        if (!reducedMotion) {
            for (i in 1..entry.cardItems.size) {
                delay(240L)
                visibleCount = i
            }
        }
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = CreamPaper,
        border = BorderStroke(1.5.dp, RoseGold.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "${entry.dateLabel} • ${entry.title}",
                style = MaterialTheme.typography.titleLarge,
                color = EspressoRose,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(14.dp))

            entry.cardItems.forEachIndexed { index, text ->
                AnimatedVisibility(
                    visible = index < visibleCount,
                    enter = fadeIn(tween(320)) + slideInVertically(
                        initialOffsetY = { it / 2 },
                        animationSpec = spring(dampingRatio = 0.78f)
                    )
                ) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = if (index % 2 == 0) PastelPink else ChampagneGold.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, RoseGold.copy(alpha = 0.45f)),
                        shadowElevation = 2.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Favorite,
                                contentDescription = null,
                                tint = DeepRose,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = text,
                                fontFamily = CaveatFontFamily,
                                fontSize = 22.sp,
                                lineHeight = 28.sp,
                                color = EspressoRose
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReasonsListView(
    entry: AdventEntry,
    reducedMotion: Boolean
) {
    var revealedCount by rememberSaveable(entry.dayNumber) {
        mutableIntStateOf(if (reducedMotion) entry.cardItems.size else 1)
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = CreamPaper,
        border = BorderStroke(1.5.dp, RoseGold.copy(alpha = 0.55f))
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "${entry.dateLabel} • ${entry.title}",
                style = MaterialTheme.typography.titleLarge,
                color = EspressoRose,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(12.dp))

            entry.cardItems.forEachIndexed { index, reason ->
                AnimatedVisibility(
                    visible = index < revealedCount,
                    enter = fadeIn() + expandVertically()
                ) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = PastelPink.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, BlushPink)
                    ) {
                        Text(
                            text = reason,
                            fontFamily = CaveatFontFamily,
                            fontSize = 22.sp,
                            lineHeight = 28.sp,
                            color = EspressoRose,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }
            }

            if (revealedCount < entry.cardItems.size) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { revealedCount = (revealedCount + 1).coerceAtMost(entry.cardItems.size) },
                        colors = ButtonDefaults.buttonColors(containerColor = DeepRose),
                        modifier = Modifier.testTag("reveal_next_reason_button")
                    ) {
                        Text("Reveal Next (${revealedCount}/${entry.cardItems.size})")
                    }
                    OutlinedButton(
                        onClick = { revealedCount = entry.cardItems.size }
                    ) {
                        Text("Reveal All", color = DeepRose)
                    }
                }
            }
        }
    }
}

@Composable
fun ChristmasFestiveView(
    entry: AdventEntry,
    reducedMotion: Boolean
) {
    val transition = rememberInfiniteTransition(label = "xmasLights")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "twinkle"
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Twinkling Christmas string lights
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
        ) {
            val path = Path().apply {
                moveTo(0f, 10f)
                quadraticTo(size.width / 2f, 28f, size.width, 10f)
            }
            drawPath(
                path = path,
                color = EspressoRose.copy(alpha = 0.55f),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f)
            )
            val bulbColors = listOf(SoftRose, ChampagneGold, Color(0xFFA5D6A7), SoftGold)
            for (i in 1..7) {
                val t = i / 8f
                val bx = size.width * t
                val by = 10f + 16f * sin(t * PI).toFloat()
                val glow = if (reducedMotion) 0.8f else {
                    if ((i % 2 == 0) == (phase > 0.5f)) 1f else 0.35f
                }
                val color = bulbColors[i % bulbColors.size]
                drawCircle(
                    color = color.copy(alpha = glow * 0.45f),
                    radius = 18f,
                    center = Offset(bx, by + 10f)
                )
                drawCircle(
                    color = color.copy(alpha = glow),
                    radius = 7f,
                    center = Offset(bx, by + 10f)
                )
            }
        }

        LetterPaperView(entry = entry, reducedMotion = reducedMotion)
    }
}

@Composable
fun TimeCapsuleEnvelopeView(
    entry: AdventEntry,
    reducedMotion: Boolean
) {
    var envelopeOpened by rememberSaveable(entry.dayNumber) { mutableStateOf(false) }
    val flapAnim by animateFloatAsState(
        targetValue = if (envelopeOpened) 1f else 0f,
        animationSpec = if (reducedMotion) tween(0) else spring(dampingRatio = 0.72f, stiffness = 180f),
        label = "envelopeFlap"
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (!envelopeOpened) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(16.dp, RoundedCornerShape(20.dp)),
                shape = RoundedCornerShape(20.dp),
                color = BlushPink,
                border = BorderStroke(1.5.dp, RoseGold)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "${entry.dateLabel} • ${entry.title}",
                        style = MaterialTheme.typography.titleLarge,
                        color = EspressoRose,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(PastelPink)
                            .border(1.dp, RoseGold, RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            // Envelope fold lines
                            val flapPath = Path().apply {
                                moveTo(0f, 0f)
                                lineTo(size.width / 2f, size.height * (0.58f - 0.35f * flapAnim))
                                lineTo(size.width, 0f)
                                close()
                            }
                            drawPath(
                                path = flapPath,
                                color = SoftRose.copy(alpha = 0.35f)
                            )
                            drawLine(
                                color = RoseGold,
                                start = Offset(0f, size.height),
                                end = Offset(size.width / 2f, size.height * 0.45f),
                                strokeWidth = 2.5f
                            )
                            drawLine(
                                color = RoseGold,
                                start = Offset(size.width, size.height),
                                end = Offset(size.width / 2f, size.height * 0.45f),
                                strokeWidth = 2.5f
                            )
                        }

                        // Wax Heart Seal
                        Surface(
                            modifier = Modifier.size(62.dp),
                            shape = CircleShape,
                            color = DeepRose,
                            border = BorderStroke(2.dp, SoftGold),
                            shadowElevation = 6.dp
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Favorite,
                                    contentDescription = "Wax seal",
                                    tint = ChampagneGold,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Button(
                        onClick = { envelopeOpened = true },
                        colors = ButtonDefaults.buttonColors(containerColor = DeepRose),
                        modifier = Modifier.testTag("open_time_capsule_button")
                    ) {
                        Icon(Icons.Filled.MailOutline, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Break Seal & Open Capsule")
                    }
                }
            }
        } else {
            AnimatedVisibility(
                visible = true,
                enter = fadeIn() + slideInVertically { it / 3 }
            ) {
                LetterPaperView(entry = entry, reducedMotion = reducedMotion)
            }
        }
    }
}

@Composable
fun NewYearsEveView(
    entry: AdventEntry,
    reducedMotion: Boolean
) {
    val transition = rememberInfiniteTransition(label = "nyeSpark")
    val shimmer by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "nyePhase"
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = Color(0xFF2D1623),
        border = BorderStroke(1.5.dp, SoftGold)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val rng = Random(1231)
                for (i in 0 until 24) {
                    val x = rng.nextFloat() * size.width
                    val baseY = rng.nextFloat() * size.height
                    val y = if (reducedMotion) baseY else (baseY - shimmer * 40f + size.height) % size.height
                    drawCircle(
                        color = (if (i % 2 == 0) ChampagneGold else BlushPink).copy(alpha = 0.55f),
                        radius = 2f + rng.nextFloat() * 3.5f,
                        center = Offset(x, y)
                    )
                }
            }

            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "✦ 2026 • NEW YEAR'S EVE ✦",
                    style = MaterialTheme.typography.labelLarge,
                    color = ChampagneGold,
                    letterSpacing = 2.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                LetterPaperView(entry = entry, reducedMotion = reducedMotion)
            }
        }
    }
}

private data class FireworkBurst(
    val cx: Float,
    val cy: Float,
    val phaseOffset: Float,
    val primaryColor: Color
)

private data class ConfettiPiece(
    val x: Float,
    val startY: Float,
    val speed: Float,
    val color: Color,
    val size: Float
)

@Composable
fun Jan1FinaleView(
    entry: AdventEntry,
    reducedMotion: Boolean,
    onCloseFinale: () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "jan1Finale")
    val animPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "fireworksPhase"
    )

    val bursts = remember {
        listOf(
            FireworkBurst(0.22f, 0.16f, 0.0f, ChampagneGold),
            FireworkBurst(0.78f, 0.18f, 0.33f, BlushPink),
            FireworkBurst(0.50f, 0.12f, 0.66f, SoftGold)
        )
    }

    val confetti = remember {
        val rng = Random(20270101)
        List(36) {
            ConfettiPiece(
                x = rng.nextFloat(),
                startY = rng.nextFloat(),
                speed = 0.4f + rng.nextFloat() * 0.7f,
                color = listOf(SoftGold, ChampagneGold, BlushPink, SoftRose, CreamPaper)[it % 5],
                size = 5f + rng.nextFloat() * 6f
            )
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(24.dp, RoundedCornerShape(26.dp)),
        shape = RoundedCornerShape(26.dp),
        color = Color(0xFF331526),
        border = BorderStroke(2.dp, SoftGold)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Fireworks + Confetti Canvas
            Canvas(modifier = Modifier.matchParentSize()) {
                val effectivePhase = if (reducedMotion) 0.45f else animPhase
                bursts.forEach { burst ->
                    val localT = (effectivePhase + burst.phaseOffset) % 1f
                    val origin = Offset(burst.cx * size.width, burst.cy * size.height)
                    val maxRadius = size.width * 0.28f
                    val alpha = (1f - localT).coerceIn(0f, 1f)

                    // Glowing firework halo
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(burst.primaryColor.copy(alpha = alpha * 0.4f), Color.Transparent),
                            center = origin,
                            radius = maxRadius * localT.coerceAtLeast(0.15f)
                        ),
                        radius = maxRadius * localT.coerceAtLeast(0.15f),
                        center = origin
                    )

                    for (ray in 0 until 14) {
                        val angle = (ray * (360.0 / 14.0)) * PI / 180.0
                        val r = maxRadius * localT
                        val px = origin.x + (cos(angle) * r).toFloat()
                        val py = origin.y + (sin(angle) * r).toFloat()
                        drawCircle(
                            color = burst.primaryColor.copy(alpha = alpha),
                            radius = 3.6f * (1f - localT * 0.4f),
                            center = Offset(px, py)
                        )
                    }
                }

                // Confetti rain
                confetti.forEach { piece ->
                    val cy = ((piece.startY + effectivePhase * piece.speed) % 1f) * size.height
                    drawCircle(
                        color = piece.color.copy(alpha = 0.75f),
                        radius = piece.size,
                        center = Offset(piece.x * size.width, cy)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = ChampagneGold,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "HAPPY NEW YEAR 2027",
                        style = MaterialTheme.typography.labelLarge,
                        color = ChampagneGold,
                        letterSpacing = 2.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = ChampagneGold,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Day 28 • Grand Finale",
                    fontFamily = PlayfairDisplayFontFamily,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = CreamPaper
                )

                Spacer(modifier = Modifier.height(16.dp))

                LetterPaperView(entry = entry, reducedMotion = reducedMotion)

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = onCloseFinale,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ChampagneGold,
                        contentColor = EspressoRose
                    ),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("finale_close_button")
                ) {
                    Text(
                        text = "Keep This Memory Forever",
                        style = MaterialTheme.typography.titleMedium,
                        color = EspressoRose
                    )
                }
            }
        }
    }
}
